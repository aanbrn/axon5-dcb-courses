// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import io.kotest.assertions.withClue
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
 * - No production source calls the JDK's random UUID factory, which returns version 4 UUIDs. A call of it would bring
 *   back an identifier that the one generator does not produce.
 * - No production source other than `Version7UuidGenerator.kt` imports a package of the Java UUID Generator (JUG), so
 *   the kernel's default generator stays the only one.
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

        withClue("the production scope of the backend lacks a file that the identifier rules name") {
            names shouldContainAll listOf(GENERATOR_FILE, DEFAULT_GENERATOR_FILE, FACTORY_FILE)
        }
    }

    @Test
    fun `no backend production source calls the JDK's random UUID factory`() {
        val violations = production.flatMap { file ->
            randomUuidCallsIn(file.text).map { "${ArchitectureScopes.relativePath(file.path)}: '$it'" }
        }

        violations shouldBe emptyList()
    }

    @Test
    fun `no backend production source other than the default generator imports the Java UUID Generator`() {
        val violations =
            production
                .filter { it.nameWithExtension != DEFAULT_GENERATOR_FILE }
                .flatMap { file ->
                    jugImportsIn(file.text).map { "${ArchitectureScopes.relativePath(file.path)}: '$it'" }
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
    fun `a call of the random UUID factory is found, and a comment, a string and a similar name are not`() {
        val source =
            """
            package probe

            // UUID.randomUUID()
            val text = "java.util.UUID.randomUUID()"

            fun call() = java.util.UUID.randomUUID()

            fun imported() = randomUUID()

            fun similar() = Generator.randomUuids()
            """
                .trimIndent()

        randomUuidCallsIn(source) shouldHaveSize 2
    }

    @Test
    fun `an import of the Java UUID Generator is found, and a comment and a string are not`() {
        val source =
            """
            package probe

            import com.fasterxml.uuid.Generators
            import com.fasterxml.uuid.impl.TimeBasedEpochGenerator
            import java.util.UUID

            // import com.fasterxml.uuid.NoArgGenerator
            val text = "import com.fasterxml.uuid.Other"
            """
                .trimIndent()

        jugImportsIn(source) shouldHaveSize 2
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

            val anonymous = object : IdentifierFactory() {}

            class Holder(val factory: IdentifierFactory) {
                val instance = IdentifierFactory.getInstance()
                val project = UuidGeneratorIdentifierFactory()
            }
            """
                .trimIndent()

        identifierFactorySubclassesIn(source) shouldHaveSize PROBED_SUBCLASSES
    }

    private fun randomUuidCallsIn(source: String): List<String> =
        RANDOM_UUID_CALL.findAll(KotlinCodeView.of(source)).map { it.value.trim() }.toList()

    private fun jugImportsIn(source: String): List<String> =
        JUG_IMPORT.findAll(KotlinCodeView.of(source)).map { it.value.trim() }.toList()

    private fun identifierFactorySubclassesIn(source: String): List<String> =
        IDENTIFIER_FACTORY_SUPERTYPE.findAll(KotlinCodeView.of(source)).map { it.value.trim() }.toList()

    private companion object {
        const val GENERATOR_FILE = "UuidGenerator.kt"
        const val DEFAULT_GENERATOR_FILE = "Version7UuidGenerator.kt"
        const val FACTORY_FILE = "UuidGeneratorIdentifierFactory.kt"
        const val PROBED_SUBCLASSES = 4
        const val FACTORY_CLASS = "io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory"

        /** A call of `randomUUID`, qualified or imported. */
        val RANDOM_UUID_CALL = Regex("\\brandomUUID\\s*\\(")

        /** An import of a package of the Java UUID Generator, at the start of a line. */
        val JUG_IMPORT = Regex("(?m)^[ \\t]*import\\s+com\\.fasterxml\\.uuid\\b[^\\n]*")

        /**
         * A constructor call of `IdentifierFactory` or of a class whose name ends with it in the supertype position,
         * that is after a colon or a comma, which is the only place such a call can stand for a subclass.
         */
        val IDENTIFIER_FACTORY_SUPERTYPE = Regex("[:,]\\s*[\\w.]*IdentifierFactory\\s*\\(")
    }
}
