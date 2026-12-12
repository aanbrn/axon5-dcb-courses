// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.tngtech.archunit.core.domain.AccessTarget
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.domain.JavaCodeUnit
import com.tngtech.archunit.core.importer.ClassFileImporter
import io.github.aanbrn.courses.architecture.identifierprobes.ALIAS_PROBES_FILE
import io.github.aanbrn.courses.architecture.identifierprobes.AliasedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.AnnotatedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.AnonymousAsDefault
import io.github.aanbrn.courses.architecture.identifierprobes.AnonymousInProperty
import io.github.aanbrn.courses.architecture.identifierprobes.DerivedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.HoldsFactory
import io.github.aanbrn.courses.architecture.identifierprobes.IDENTIFIER_FACTORY_PROBES_FILE
import io.github.aanbrn.courses.architecture.identifierprobes.ImportedJugUse
import io.github.aanbrn.courses.architecture.identifierprobes.JacksonUse
import io.github.aanbrn.courses.architecture.identifierprobes.NamedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.QUALIFIED_PROBES_FILE
import io.github.aanbrn.courses.architecture.identifierprobes.QualifiedFactory
import io.github.aanbrn.courses.architecture.identifierprobes.QualifiedJugUse
import io.github.aanbrn.courses.architecture.identifierprobes.RenamedJugUse
import io.github.aanbrn.courses.architecture.identifierprobes.SeededFactory
import io.github.aanbrn.courses.architecture.identifierprobes.UUID_FACTORY_PROBES_FILE
import io.github.aanbrn.courses.architecture.identifierprobes.anonymousAsArgument
import io.github.aanbrn.courses.architecture.identifierprobes.anonymousInLambda
import io.github.aanbrn.courses.architecture.identifierprobes.companionInVariable
import io.github.aanbrn.courses.architecture.identifierprobes.importedCompanion
import io.github.aanbrn.courses.architecture.identifierprobes.importedFunction
import io.github.aanbrn.courses.architecture.identifierprobes.importedMember
import io.github.aanbrn.courses.architecture.identifierprobes.inDefaultValue
import io.github.aanbrn.courses.architecture.identifierprobes.inLambda
import io.github.aanbrn.courses.architecture.identifierprobes.instantiates
import io.github.aanbrn.courses.architecture.identifierprobes.jdkDecoding
import io.github.aanbrn.courses.architecture.identifierprobes.jdkRawBits
import io.github.aanbrn.courses.architecture.identifierprobes.kotlinFromLongs
import io.github.aanbrn.courses.architecture.identifierprobes.kotlinNil
import io.github.aanbrn.courses.architecture.identifierprobes.kotlinParse
import io.github.aanbrn.courses.architecture.identifierprobes.kotlinRandom
import io.github.aanbrn.courses.architecture.identifierprobes.kotlinV4
import io.github.aanbrn.courses.architecture.identifierprobes.kotlinV7
import io.github.aanbrn.courses.architecture.identifierprobes.kotlinV7At
import io.github.aanbrn.courses.architecture.identifierprobes.methodReference
import io.github.aanbrn.courses.architecture.identifierprobes.nameBased
import io.github.aanbrn.courses.architecture.identifierprobes.namesTheCall
import io.github.aanbrn.courses.architecture.identifierprobes.qualifiedRandomUuid
import io.github.aanbrn.courses.architecture.identifierprobes.randomUuids
import io.github.aanbrn.courses.architecture.identifierprobes.readsProperty
import io.github.aanbrn.courses.architecture.identifierprobes.receiverScope
import io.github.aanbrn.courses.architecture.identifierprobes.renamedClass
import io.github.aanbrn.courses.architecture.identifierprobes.renamedCompanion
import io.github.aanbrn.courses.architecture.identifierprobes.renamedDecoding
import io.github.aanbrn.courses.architecture.identifierprobes.returnsInstance
import io.github.aanbrn.courses.architecture.identifierprobes.supplierReference
import io.github.aanbrn.courses.architecture.identifierprobes.throughTypealias
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainAll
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
 * The rules read the compiled `main` classes of every backend module with ArchUnit, not their source text. The compiler
 * has resolved import aliases, typealiases, receiver scopes such as `with(Uuid)`, default values and anonymous objects
 * before a rule looks at them, so every spelling of a call or a subclass reaches it as the same owner, method and
 * superclass chain. The build script of this module lists the modules (`backendProductionClasses`) and hands their
 * class directories to the suite, and the scope test fails when a backend module with `main` Kotlin sources is missing
 * from that list. Test sources and test fixtures are out of the scope: they keep their seeded generators. Java sources
 * are covered like Kotlin sources, because the rules read class files.
 * - No production class calls a UUID factory other than the default generator, and none takes one as a method
 *   reference. The rule is an allowlist: it reports every method of `java.util.UUID` that returns a `UUID` except
 *   `fromString`, and every method of `kotlin.uuid.Uuid.Companion` that returns a `Uuid` except the decoders (names
 *   that start with `parse` or `from`) and the `NIL` constant. A factory that a later JDK or Kotlin release adds is
 *   therefore reported until someone allows it explicitly, instead of passing unseen. A UUID that is built from raw
 *   bits (`UUID(msb, lsb)`, which decoding needs) is no factory call and stays with review.
 * - No production class other than the ones compiled from the kernel's `Version7UuidGenerator.kt` depends on a class of
 *   the Java UUID Generator (`com.fasterxml.uuid`). The exemption is the source file name together with the package, so
 *   a renamed file loses it loudly, and the kernel's default generator stays the only one.
 * - Exactly one production class extends Axon's `IdentifierFactory`, and it is
 *   `io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory`. A subclass is found whatever its spelling:
 *   named, nested, local or anonymous, direct or through `DefaultIdentifierFactory` or a typealias, in an argument, a
 *   default value or a lambda. A second subclass could be registered too, and Axon would let the classpath order decide
 *   every message identifier.
 *
 * A report names the declaration that holds a violation, which is a function, a property holder or a class. A violation
 * in the initializer of a top-level property has no name of its own in the class file, so it is named by the file class
 * that holds the property.
 *
 * Every rule has compiled probes in the `identifierprobes` package of this source set, and each probe test asserts the
 * exact list of reported declarations, built from Kotlin references to the probes, including the forms that must not be
 * reported. A probe test that compared only a number of matches would pass when one shape stopped matching and another
 * started (IN-20). What stays with review: reflection or method handles that look a factory up by name, a UUID built
 * from raw bits, and the identifiers that third-party code generates, which the author put out of scope in ADR-0025.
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
    fun `no backend production class uses a UUID factory other than the default generator`() {
        uuidFactoryUses(productionClasses) shouldBe emptyList()
    }

    @Test
    fun `no backend production class other than the default generator depends on the Java UUID Generator`() {
        jugDependencies(productionClasses) shouldBe emptyList()
    }

    @Test
    fun `the default generator is the only production file that depends on the Java UUID Generator`() {
        val files =
            productionClasses
                .filter { dependsOnJug(it) }
                .map { "${it.packageName}/${it.source.flatMap { source -> source.fileName }.orElse("?")}" }
                .toSet()

        withClue("the exemption of the Java UUID Generator rule names a file that no class compiles from") {
            files shouldBe setOf("$DEFAULT_GENERATOR_PACKAGE/$DEFAULT_GENERATOR_FILE")
        }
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
    fun `a call or a reference of a UUID factory is reported by its declaration, and a decoding, raw bits and a name are not`() {
        val reported =
            uuidFactoryUses(ClassFileImporter().importPackages(PROBE_PACKAGE)).map { it.substringBefore(" -> ") }

        val expected =
            listOf(
                    "$QUALIFIED_PROBES_FILE.${::qualifiedRandomUuid.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::methodReference.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::supplierReference.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::nameBased.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::kotlinRandom.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::kotlinV4.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::kotlinV7.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::kotlinV7At.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::receiverScope.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::throughTypealias.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::companionInVariable.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::inLambda.name}",
                    "$UUID_FACTORY_PROBES_FILE.${::inDefaultValue.name}",
                    // The initializer of the top-level property `inPropertyInitializer` is named by the file class, and
                    // `readsProperty`, which only reads it, is a negative probe.
                    UUID_FACTORY_PROBES_FILE,
                    "$ALIAS_PROBES_FILE.${::importedFunction.name}",
                    "$ALIAS_PROBES_FILE.${::renamedClass.name}",
                    "$ALIAS_PROBES_FILE.${::importedCompanion.name}",
                    "$ALIAS_PROBES_FILE.${::renamedCompanion.name}",
                    "$ALIAS_PROBES_FILE.${::importedMember.name}",
                )
                .sorted()
        // The negative probes are referenced so that a rename breaks the compilation and not the meaning of the test.
        val notReported =
            listOf(
                "$UUID_FACTORY_PROBES_FILE.${::jdkDecoding.name}",
                "$UUID_FACTORY_PROBES_FILE.${::jdkRawBits.name}",
                "$UUID_FACTORY_PROBES_FILE.${::kotlinParse.name}",
                "$UUID_FACTORY_PROBES_FILE.${::kotlinFromLongs.name}",
                "$UUID_FACTORY_PROBES_FILE.${::kotlinNil.name}",
                "$UUID_FACTORY_PROBES_FILE.${::namesTheCall.name}",
                "$UUID_FACTORY_PROBES_FILE.${::randomUuids.name}",
                "$UUID_FACTORY_PROBES_FILE.${::readsProperty.name}",
                "$ALIAS_PROBES_FILE.${::renamedDecoding.name}",
            )

        reported shouldBe expected
        reported.intersect(notReported.toSet()) shouldBe emptySet()
    }

    @Test
    fun `a class that depends on the Java UUID Generator is reported, and a Jackson class and the default generator are not`() {
        val reported =
            jugDependencies(ClassFileImporter().importPackages(PROBE_PACKAGE))
                .map { it.substringBefore(" -> ") }
                .distinct()

        val expected =
            listOf(ImportedJugUse::class.java.name, QualifiedJugUse::class.java.name, RenamedJugUse::class.java.name)
                .sorted()
        val notReported = listOf(JacksonUse::class.java.name)

        reported shouldBe expected
        reported.intersect(notReported.toSet()) shouldBe emptySet()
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
     * there. The part of a function name after the first `$` is dropped, because the Kotlin compiler adds it to a
     * synthetic function: `$default` for default arguments, `$lambda$N` for the body of a lambda and `$name` for the
     * adapter of a callable reference.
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
            else -> "${owner.name}.${unit.name.substringBefore(SYNTHETIC_MARKER)}"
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

    /**
     * Every call and every method reference from a class to a UUID factory, one line `origin -> owner.method` each. A
     * factory is a method of `java.util.UUID` that returns a `UUID`, other than `fromString`, or a method of
     * `kotlin.uuid.Uuid.Companion` that returns a `Uuid`, other than the decoders (`parse...` and `from...`) and the
     * `NIL` constant.
     */
    private fun uuidFactoryUses(classes: JavaClasses): List<String> =
        classes
            .asSequence()
            .flatMap { javaClass ->
                javaClass.methodCallsFromSelf.asSequence().map { MethodUse(it.origin, it.target) } +
                    javaClass.methodReferencesFromSelf.asSequence().map { MethodUse(it.origin, it.target) }
            }
            .filter { it.isUuidFactory() }
            .map { "${declarationOf(it.origin)} -> ${it.owner}.${it.name}" }
            .distinct()
            .sorted()
            .toList()

    /**
     * Every dependency of a class on a class of the Java UUID Generator, one line `origin -> target` each, except the
     * classes that are compiled from the default generator's source file.
     */
    private fun jugDependencies(classes: JavaClasses): List<String> =
        classes
            .filterNot { isDefaultGenerator(it) }
            .flatMap { javaClass ->
                javaClass.directDependenciesFromSelf
                    .filter { isJugClass(it.targetClass) }
                    .map { "${declarationOf(javaClass)} -> ${it.targetClass.name}" }
            }
            .distinct()
            .sorted()

    private fun dependsOnJug(javaClass: JavaClass): Boolean =
        javaClass.directDependenciesFromSelf.any { isJugClass(it.targetClass) }

    private fun isJugClass(javaClass: JavaClass): Boolean =
        javaClass.packageName == JUG_PACKAGE || javaClass.packageName.startsWith("$JUG_PACKAGE.")

    /** The exemption of the Java UUID Generator rule: the source file name together with the package. */
    private fun isDefaultGenerator(javaClass: JavaClass): Boolean =
        javaClass.packageName == DEFAULT_GENERATOR_PACKAGE &&
            javaClass.source.flatMap { it.fileName }.orElse(null) == DEFAULT_GENERATOR_FILE

    /** A method that a class calls or takes as a reference, read from the compiled target. */
    private class MethodUse(val origin: JavaCodeUnit, target: AccessTarget.CodeUnitAccessTarget) {
        val owner: String = target.owner.name
        val name: String = target.name
        private val returnType: String = target.rawReturnType.name

        fun isUuidFactory(): Boolean =
            when (owner) {
                JAVA_UUID -> returnType == JAVA_UUID && name != "fromString"
                KOTLIN_UUID_COMPANION ->
                    returnType == KOTLIN_UUID &&
                        !name.startsWith("parse") &&
                        !name.startsWith("from") &&
                        name != "getNIL"
                else -> false
            }
    }

    private companion object {
        const val DEFAULT_GENERATOR_PACKAGE = "io.github.aanbrn.courses.contracts.kernel"
        const val DEFAULT_GENERATOR_FILE = "Version7UuidGenerator.kt"
        const val JUG_PACKAGE = "com.fasterxml.uuid"
        const val JAVA_UUID = "java.util.UUID"
        const val KOTLIN_UUID = "kotlin.uuid.Uuid"
        const val KOTLIN_UUID_COMPANION = $$"kotlin.uuid.Uuid$Companion"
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
        const val SYNTHETIC_MARKER = '$'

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
    }
}
