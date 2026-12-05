// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.github.aanbrn.courses.coderules.KotlinCodeView
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * One generator and one identifier factory serve the backend (UAT gap G-03-114, ADR-0025): the kernel's `UuidGenerator`
 * is the one source of UUIDs, and the one `IdentifierFactory` of the services lets Axon draw its message identifiers
 * from it.
 *
 * The rules read the production source set (`main`) of every backend module. Test sources and test fixtures are out of
 * their scope: they keep their seeded generators. Comments and the contents of literals are masked by [KotlinCodeView]
 * first, so documentation that names a forbidden call, such as the KDoc of the factory itself, is not a violation.
 * - No production source uses a UUID factory other than the default generator: the JDK's `randomUUID` (called or taken
 *   as a method reference) and its `nameUUIDFromBytes`, which make version 4 and version 3 UUIDs, or Kotlin's
 *   `Uuid.random`, `Uuid.generateV4` and the `Uuid.generateV7` family, or an import or a `typealias` of
 *   `kotlin.uuid.Uuid` under another name. A use of one would bring back an identifier that the one generator does not
 *   produce. The rule reads the Kotlin files only and names factories, so a UUID that is built from raw bits
 *   (`UUID(msb, lsb)`, which decoding needs) and a Java source file are left to review.
 * - No production source other than the kernel's `Version7UuidGenerator.kt`, which is exempt by its path and not by its
 *   file name, names a package of the Java UUID Generator (JUG), in an import or fully qualified, so the kernel's
 *   default generator stays the only one.
 * - Exactly one production class extends Axon's `IdentifierFactory`, and it is
 *   `io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory`. A second subclass could be registered too, and
 *   Axon would let the classpath order decide every message identifier.
 *
 * The rules name the files that must be in scope, so an empty or mislocated scope fails instead of passing every rule
 * vacuously. The probe tests run each rule over a synthetic source.
 */
class IdentifierArchitectureTest {
    private val production: List<KoFileDeclaration> =
        ArchitectureScopes.backend().files.filter {
            ArchitectureScopes.sourceSetOf(it.path) == ArchitectureScopes.PRODUCTION_SOURCE_SET
        }

    @Test
    fun `the scope finds the generator, its default and the identifier factory`() {
        val names = production.map { it.nameWithExtension }
        val paths = production.map { ArchitectureScopes.relativePath(it.path) }

        withClue("the production scope of the backend lacks a file that the identifier rules name") {
            names shouldContainAll listOf(GENERATOR_FILE, FACTORY_FILE)
            paths shouldContain DEFAULT_GENERATOR_PATH
        }
    }

    @Test
    fun `no backend production source uses a UUID factory other than the default generator`() {
        val violations = production.flatMap { file ->
            randomUuidCallsIn(file.text).map { "${ArchitectureScopes.relativePath(file.path)}: '$it'" }
        }

        violations shouldBe emptyList()
    }

    @Test
    fun `no backend production source other than the default generator names the Java UUID Generator`() {
        val violations =
            production
                .filter { ArchitectureScopes.relativePath(it.path) != DEFAULT_GENERATOR_PATH }
                .flatMap { file ->
                    jugReferencesIn(file.text).map { "${ArchitectureScopes.relativePath(file.path)}: '$it'" }
                }

        violations shouldBe emptyList()
    }

    @Test
    fun `exactly one backend production class extends Axon's IdentifierFactory, and it is the project factory`() {
        val subclasses = production.filter { identifierFactorySubclassesIn(it.text).isNotEmpty() }
        val factory = production.single { it.nameWithExtension == FACTORY_FILE }

        subclasses.map { ArchitectureScopes.relativePath(it.path) } shouldBe
            listOf(ArchitectureScopes.relativePath(factory.path))
        identifierFactorySubclassesIn(factory.text) shouldHaveSize 1
        "${factory.packagee?.name}.${factory.classes().single().name}" shouldBe FACTORY_CLASS
    }

    @Test
    fun `a use of a UUID factory other than the default generator is found, and a comment, a string and a similar name are not`() {
        val source =
            """
            package probe

            import kotlin.uuid.Uuid.Companion.generateV4
            import kotlin.uuid.Uuid as Id
            import kotlin.uuid.Uuid.Companion as U

            typealias Alias = Uuid

            // UUID.randomUUID()
            val text = "java.util.UUID.randomUUID()"

            fun call() = java.util.UUID.randomUUID()

            fun imported() = randomUUID()

            val reference = UUID::randomUUID

            fun kotlinRandom() = kotlin.uuid.Uuid.random()

            fun kotlinV4() = Uuid.generateV4()

            fun kotlinV7() = Uuid.generateV7()

            fun kotlinV7At() = Uuid.generateV7NonMonotonicAt(now)

            fun companionRandom() = Uuid.Companion.random()

            fun nameBased() = UUID.nameUUIDFromBytes(ByteArray(0))

            fun similar() = Generator.randomUuids()

            fun otherUuid() = Uuid.parse("00000000-0000-7000-8000-000000000000")
            """
                .trimIndent()

        randomUuidCallsIn(source) shouldHaveSize PROBED_UUID_FACTORIES
    }

    @Test
    fun `an import or a qualified use of the Java UUID Generator is found, and a comment and a string are not`() {
        val source =
            """
            package probe

            import com.fasterxml.uuid.Generators
            import com.fasterxml.uuid.impl.TimeBasedEpochGenerator
            import java.util.UUID

            val qualified = com.fasterxml.uuid.Generators.randomBasedGenerator().generate()

            val jackson = com.fasterxml.jackson.databind.ObjectMapper()

            // import com.fasterxml.uuid.NoArgGenerator
            val text = "import com.fasterxml.uuid.Other"
            """
                .trimIndent()

        jugReferencesIn(source) shouldHaveSize PROBED_JUG_REFERENCES
    }

    @Test
    fun `a subclass of IdentifierFactory is found, an anonymous one too, and a use of the type is not`() {
        val source =
            """
            package probe

            // class InComment : IdentifierFactory()
            class Named : IdentifierFactory()

            class Qualified : org.axonframework.common.IdentifierFactory()

            class Derived : DefaultIdentifierFactory()

            class Seeded(val seed: Long = 1L) : IdentifierFactory()

            class Annotated(@Named(name = "x") val value: Int) : IdentifierFactory()

            val anonymous = object : IdentifierFactory() {}

            class Holder(val factory: IdentifierFactory) {
                val instance = IdentifierFactory.getInstance()
                val project = UuidGeneratorIdentifierFactory()
            }

            class Clocked(val clock: Clock = Clock.systemUTC()) : IdentifierFactory()

            class Defaulted(val factory: IdentifierFactory = UuidGeneratorIdentifierFactory())

            val list = listOf(first, UuidGeneratorIdentifierFactory())

            val registered = register(Named::class, UuidGeneratorIdentifierFactory())
            """
                .trimIndent()

        identifierFactorySubclassesIn(source) shouldHaveSize PROBED_SUBCLASSES
    }

    private fun randomUuidCallsIn(source: String): List<String> =
        RANDOM_UUID_CALL.findAll(KotlinCodeView.of(source)).map { it.value.trim() }.toList()

    private fun jugReferencesIn(source: String): List<String> =
        JUG_REFERENCE.findAll(KotlinCodeView.of(source)).map { it.value.trim() }.toList()

    private fun identifierFactorySubclassesIn(source: String): List<String> =
        IDENTIFIER_FACTORY_SUPERTYPE.findAll(withoutArguments(KotlinCodeView.of(source)))
            .map { it.value.trim() }
            .toList()

    /**
     * Empties every outermost parenthesised group of the masked [code] and drops whatever is nested in it, tracking the
     * depth so a call inside a default value or an annotation argument is emptied with its group. A default value or an
     * annotation argument in a header cannot hide the supertype list from [IDENTIFIER_FACTORY_SUPERTYPE]: `=` and `{`
     * inside a parameter list no longer stop the header scan, and the arguments of an ordinary call are not seen.
     */
    private fun withoutArguments(code: String): String {
        val result = StringBuilder(code.length)
        var depth = 0
        for (char in code) {
            when {
                char == '(' -> {
                    if (depth == 0) result.append(char)
                    depth++
                }
                char == ')' && depth > 0 -> {
                    depth--
                    if (depth == 0) result.append(char)
                }
                depth == 0 -> result.append(char)
            }
        }
        return result.toString()
    }

    private companion object {
        const val GENERATOR_FILE = "UuidGenerator.kt"
        const val DEFAULT_GENERATOR_PATH =
            "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt"
        const val FACTORY_FILE = "UuidGeneratorIdentifierFactory.kt"
        const val PROBED_SUBCLASSES = 7
        const val PROBED_UUID_FACTORIES = 13
        const val PROBED_JUG_REFERENCES = 3
        const val FACTORY_CLASS = "io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory"

        /**
         * A name that makes a UUID outside the default generator: the JDK's `randomUUID` (a call, an import or a method
         * reference) and `nameUUIDFromBytes`, and Kotlin's `Uuid.random`, `Uuid.generateV4` and every
         * `Uuid.generateV7...` function (such as `generateV7NonMonotonicAt`), with or without the `Companion` segment,
         * so the import `kotlin.uuid.Uuid.Companion.random` is found too, and an import of `kotlin.uuid.Uuid` or
         * `Uuid.Companion` under another name or a `typealias` of `Uuid`, which would hide those calls behind the
         * alias. A UUID that a later change needs from another factory must be allowed explicitly, not left unmatched.
         */
        val RANDOM_UUID_CALL =
            Regex(
                "\\brandomUUID\\b|\\bnameUUIDFromBytes\\b" +
                    "|\\bUuid\\s*\\.\\s*(?:Companion\\s*\\.\\s*)?(?:random|generateV4|generateV7\\w*)\\b" +
                    "|\\bkotlin\\s*\\.\\s*uuid\\s*\\.\\s*Uuid(?:\\s*\\.\\s*Companion)?\\s+as\\b" +
                    "|\\btypealias\\b[^=\\n]*=\\s*(?:kotlin\\s*\\.\\s*uuid\\s*\\.\\s*)?Uuid\\b",
            )

        /** A reference to a package of the Java UUID Generator, in an import or fully qualified. */
        val JUG_REFERENCE = Regex("\\bcom\\s*\\.\\s*fasterxml\\s*\\.\\s*uuid\\b")

        /**
         * A constructor call of `IdentifierFactory` or of a class whose name ends with it in the supertype list of a
         * `class` or `object` header, that is after a colon or a comma that follows the keyword before any body brace
         * or initializer. The rule runs over the code with its outermost parenthesised groups emptied (see
         * `withoutArguments`), so a parameter with a default value or an annotation argument in the header does not
         * hide the supertype list. A comma in the argument list of an ordinary call is not a supertype position, so
         * `listOf(first, UuidGeneratorIdentifierFactory())` is not counted, and neither is `Foo::class` followed by
         * such an argument. The rule matches names, not resolved types, so a `typealias` is not followed.
         */
        val IDENTIFIER_FACTORY_SUPERTYPE =
            Regex("(?<!::)\\b(?:class|object)\\b[^{=]*?[:,]\\s*[\\w.]*IdentifierFactory\\s*\\(")
    }
}
