// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.domain.JavaCodeUnit
import com.tngtech.archunit.core.importer.ClassFileImporter
import io.github.aanbrn.courses.architecture.identifierprobes.AliasedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.AnnotatedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.AnonymousAsDefault
import io.github.aanbrn.courses.architecture.identifierprobes.AnonymousInProperty
import io.github.aanbrn.courses.architecture.identifierprobes.DerivedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.HoldsFactory
import io.github.aanbrn.courses.architecture.identifierprobes.IDENTIFIER_FACTORY_PROBES_FILE
import io.github.aanbrn.courses.architecture.identifierprobes.NamedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.QualifiedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.SeededFactory
import io.github.aanbrn.courses.architecture.identifierprobes.anonymousAsArgument
import io.github.aanbrn.courses.architecture.identifierprobes.anonymousInLambda
import io.github.aanbrn.courses.architecture.identifierprobes.instantiates
import io.github.aanbrn.courses.architecture.identifierprobes.returnsInstance
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.github.aanbrn.courses.coderules.KotlinCodeView
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.invariantSeparatorsPathString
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
 *   `io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory`. The rule reads the compiled `main` classes of
 *   the backend modules with ArchUnit, so a subclass is found whatever its spelling: named, nested, local or anonymous,
 *   direct or through `DefaultIdentifierFactory` or a typealias, in an argument, a default value or a lambda. A second
 *   subclass could be registered too, and Axon would let the classpath order decide every message identifier.
 *
 * The scope test names the classes and the modules that must be among the imported ones, so an empty or mislocated
 * scope fails instead of passing every rule vacuously. The probe test of the subclass rule imports compiled probes and
 * asserts which declarations the rule reports. The two source rules above still read masked source text until they move
 * to compiled classes too.
 */
class IdentifierArchitectureTest {
    private val production: List<KoFileDeclaration> =
        ArchitectureScopes.backend().files.filter {
            ArchitectureScopes.sourceSetOf(it.path) == ArchitectureScopes.PRODUCTION_SOURCE_SET
        }

    @Test
    fun `the imported classes hold the generator, its default, the project factory and every backend module`() {
        val names = productionClasses.map { it.name }
        val importedModules = productionClasses.mapNotNull { moduleDirectoryOf(it) }.toSet()
        val sourceModules =
            production.map { ArchitectureScopes.relativePath(it.path).substringBefore(MAIN_SOURCE_DIRECTORY) }.toSet()

        withClue("the imported classes lack a class that the identifier rules name") {
            names shouldContainAll listOf(GENERATOR_CLASS, DEFAULT_GENERATOR_CLASS, FACTORY_CLASS)
        }
        withClue(
            "a backend module with `main` Kotlin sources has no class among the imported ones: add it to " +
                "`backendProductionClasses` in backend/architecture-rules/build.gradle.kts",
        ) {
            (sourceModules - importedModules) shouldBe emptySet()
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
        withClue(
            "a backend production class besides the project factory extends IdentifierFactory; a subclass that sits in " +
                "a top-level property is named by the file class that holds the property",
        ) {
            identifierFactorySubclasses(productionClasses) shouldBe listOf(FACTORY_CLASS)
        }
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
    fun `a subclass of IdentifierFactory is reported by its declaration, an anonymous one too, and a use of the type is not`() {
        val reported = identifierFactorySubclasses(ClassFileImporter().importPackages(PROBE_PACKAGE))

        val expected =
            listOf(
                    NamedFactory::class.java.name,
                    QualifiedFactory::class.java.name,
                    DerivedFactory::class.java.name,
                    SeededFactory::class.java.name,
                    AnnotatedFactory::class.java.name,
                    AliasedFactory::class.java.name,
                    AnonymousInProperty::class.java.name,
                    AnonymousAsDefault::class.java.name,
                    "$IDENTIFIER_FACTORY_PROBES_FILE.${::anonymousAsArgument.name}",
                    "$IDENTIFIER_FACTORY_PROBES_FILE.${::anonymousInLambda.name}",
                )
                .sorted()
        // The negative probes are referenced so that a rename breaks the compilation and not the meaning of the test.
        val notReported =
            listOf(HoldsFactory::class.java.name, "$IDENTIFIER_FACTORY_PROBES_FILE.${::returnsInstance.name}") +
                "$IDENTIFIER_FACTORY_PROBES_FILE.${::instantiates.name}"

        reported shouldBe expected
        reported.intersect(notReported.toSet()) shouldBe emptySet()
    }

    /**
     * Every class that is assignable to Axon's `IdentifierFactory`, named by its declaration: the class name of a named
     * class, and for a local or anonymous class the declaration that encloses it (see [declarationOf]).
     */
    private fun identifierFactorySubclasses(classes: JavaClasses): List<String> =
        classes
            .filter { it.isAssignableTo(IDENTIFIER_FACTORY) && it.name != IDENTIFIER_FACTORY }
            .map { declarationOf(it) }
            .sorted()

    /**
     * The declaration that a class stands for in a report. A named class stands for itself. A local or anonymous class
     * stands for the declaration that encloses it, so the report names the function, property holder or lambda owner
     * that a reader has to change, and not a name such as `Probes$1`. A constructor or an initializer stands for its
     * class, because the compiler puts the initializers of properties and the default values of constructor parameters
     * there. The suffixes that the Kotlin compiler adds to a synthetic function (`$default` for default arguments,
     * `$lambda$N` for the body of a lambda) are dropped.
     */
    private fun declarationOf(javaClass: JavaClass): String =
        when {
            !javaClass.isAnonymousClass && !javaClass.isLocalClass -> javaClass.name
            javaClass.enclosingCodeUnit.isPresent -> declarationOf(javaClass.enclosingCodeUnit.get())
            javaClass.enclosingClass.isPresent -> declarationOf(javaClass.enclosingClass.get())
            else -> javaClass.name
        }

    private fun declarationOf(unit: JavaCodeUnit): String {
        val owner = unit.owner
        return when {
            owner.isAnonymousClass || owner.isLocalClass -> declarationOf(owner)
            unit.name == CONSTRUCTOR_NAME || unit.name == STATIC_INITIALIZER_NAME -> owner.name
            else -> "${owner.name}.${SYNTHETIC_SUFFIX.replace(unit.name, "")}"
        }
    }

    /** The module directory, relative to the repository root, of the build output that holds a class. */
    private fun moduleDirectoryOf(javaClass: JavaClass): String? =
        javaClass.source
            .map { it.uri }
            .filter { it.scheme == "file" }
            .map {
                ArchitectureScopes.relativePath(
                    Paths.get(it).invariantSeparatorsPathString.substringBefore(BUILD_DIRECTORY),
                )
            }
            .orElse(null)

    private fun randomUuidCallsIn(source: String): List<String> =
        RANDOM_UUID_CALL.findAll(KotlinCodeView.of(source)).map { it.value.trim() }.toList()

    private fun jugReferencesIn(source: String): List<String> =
        JUG_REFERENCE.findAll(KotlinCodeView.of(source)).map { it.value.trim() }.toList()

    private companion object {
        const val DEFAULT_GENERATOR_PATH =
            "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt"
        const val PROBED_UUID_FACTORIES = 13
        const val PROBED_JUG_REFERENCES = 3
        const val FACTORY_CLASS = "io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory"
        const val GENERATOR_CLASS = "io.github.aanbrn.courses.contracts.kernel.UuidGenerator"
        const val DEFAULT_GENERATOR_CLASS = "io.github.aanbrn.courses.contracts.kernel.Version7UuidGenerator"
        const val IDENTIFIER_FACTORY = "org.axonframework.common.IdentifierFactory"
        const val PROBE_PACKAGE = "io.github.aanbrn.courses.architecture.identifierprobes"
        const val MAIN_SOURCE_DIRECTORY = "/src/main/kotlin/"
        const val BUILD_DIRECTORY = "/build/"
        const val CONSTRUCTOR_NAME = "<init>"
        const val STATIC_INITIALIZER_NAME = "<clinit>"
        const val CLASSES_PROPERTY = "courses.backendProductionClasses"

        /**
         * The suffixes that the Kotlin compiler adds to the name of a synthetic function: defaults and lambda bodies.
         */
        val SYNTHETIC_SUFFIX = Regex("""([$]default|[$]lambda([$]\d+)*)[$]""")

        /**
         * The compiled `main` classes of every backend module, imported once for all rules. The build script of this
         * module resolves their class directories and hands them over in [CLASSES_PROPERTY].
         */
        val productionClasses: JavaClasses by lazy {
            val value =
                checkNotNull(System.getProperty(CLASSES_PROPERTY)) {
                    "the system property $CLASSES_PROPERTY is not set: the backend production classes come from " +
                        "backend/architecture-rules/build.gradle.kts"
                }
            ClassFileImporter()
                .importPaths(value.split(File.pathSeparator).filter { it.isNotBlank() }.map { Path.of(it) })
        }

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
                """\brandomUUID\b|\bnameUUIDFromBytes\b""" +
                    """|\bUuid\s*\.\s*(?:Companion\s*\.\s*)?(?:random|generateV4|generateV7\w*)\b""" +
                    """|\bkotlin\s*\.\s*uuid\s*\.\s*Uuid(?:\s*\.\s*Companion)?\s+as\b""" +
                    """|\btypealias\b[^=\n]*=\s*(?:kotlin\s*\.\s*uuid\s*\.\s*)?Uuid\b""",
            )

        /** A reference to a package of the Java UUID Generator, in an import or fully qualified. */
        val JUG_REFERENCE = Regex("""\bcom\s*\.\s*fasterxml\s*\.\s*uuid\b""")
    }
}
