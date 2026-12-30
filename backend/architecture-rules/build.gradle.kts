// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.ExcludedDirectories

plugins { id("courses.architecture-tests") }

// A resolvable configuration for the class directories of the backend modules. The dependencies are not transitive and
// ask for the `classes` variant of the runtime elements, so only the `main` classes of each listed module arrive, and
// no third-party artifact and no test-fixtures variant. The rules of ADR-0025 read what the compiler produced, so
// every spelling of a call has been resolved before they look at it.
val backendProductionClasses: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.CLASSES))
    }
}

dependencies {
    // `BackendScopes` and the catalogue generator in `main` use Konsist.
    implementation(libs.konsist)

    // The generator in `main` calls `ArchitectureScopes` and `KotlinCodeView`, and `generateCatalogues` runs on the
    // `main` runtime classpath. `compileOnly` plus `runtimeOnly` instead of `implementation` keeps the module off the
    // compile classpath of the unit tests, which do not name it (D-21). The rules of the `architectureTest` suite
    // need their own declaration, because a registered suite sees only the `api` dependencies of `main`.
    compileOnly(project(":code-rules"))
    runtimeOnly(project(":code-rules"))
    architectureTestImplementation(project(":code-rules"))

    // The identifier rules read compiled classes with ArchUnit (ADR-0025). The probes subclass `IdentifierFactory`, and
    // ArchUnit follows the superclass chain of `DefaultIdentifierFactory` through the classpath.
    architectureTestImplementation(libs.archunit)
    architectureTestImplementation(libs.axon.common)
    // The probes of the Java UUID Generator rule use its classes and a Jackson annotation as the negative case.
    architectureTestImplementation(libs.java.uuid.generator)
    architectureTestImplementation(libs.jackson.annotations)

    // The production classes of the backend modules. Every module of the list is named here, because a dependency on a
    // module is the only way to make Gradle build it before the rules run. `IdentifierArchitectureTest` fails and names
    // the module when a backend module with `main` Kotlin sources is missing from this list.
    backendProductionClasses(project(":contracts-kernel"))
    backendProductionClasses(project(":contracts-events"))
    backendProductionClasses(project(":contracts-commands"))
    backendProductionClasses(project(":contracts-queries"))
    backendProductionClasses(project(":serialization-jackson"))
    backendProductionClasses(project(":test-support"))
    backendProductionClasses(project(":command-service"))
}

// The runtime classpath that ships: the jars of the backend modules listed above and of every library that they bring.
// `:test-support` ships nowhere. `RuntimeClasspathArchitectureTest` looks for test libraries in these jars. The list is
// read when the classpath is resolved, so a module that a later block adds is in it too. The name does not end in
// `RuntimeClasspath`, because `courses.licences` puts every configuration with that ending into the SBOM of the module.
val shippedLibraries: Configuration =
    configurations.create("shippedLibraries") {
        isCanBeConsumed = false
        isCanBeResolved = true
        attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME)) }
        dependencies.addAllLater(
            provider { backendProductionClasses.dependencies.filter { it.name != "test-support" } },
        )
    }

/**
 * Hands [files] to the test JVM as the system property [property]. Gradle calls it when the test task runs, so the
 * files are resolved then and never at configuration time, and the `@Classpath` input builds the listed modules first
 * and re-runs the rules when a class or a library changes. A plain `systemProperty` would stringify the collection
 * instead of resolving it.
 */
class ClasspathProperty(@get:Input val property: String, @get:Classpath val files: FileCollection) :
    CommandLineArgumentProvider {
    override fun asArguments(): List<String> = listOf("-D$property=" + files.files.joinToString(File.pathSeparator))
}

tasks.named<Test>("architectureTest") {
    description =
        "Runs the Konsist rules over the sources of the repository, the ArchUnit identifier rules over the " +
            "compiled backend production classes and the test library rule over the runtime classpath that ships."
    jvmArgumentProviders.add(
        ClasspathProperty(
            "courses.backendProductionClasses",
            files(backendProductionClasses, sourceSets.main.get().output.classesDirs),
        ),
    )
    jvmArgumentProviders.add(ClasspathProperty("courses.shippedRuntimeClasspath", shippedLibraries))
}

// The catalogues (D-17, D-34, TEST-15) are Markdown pages that the generator in `main` derives from the Kotlin sources
// and writes below `docs/catalogues`. The pages are committed, and `CatalogueArchitectureTest` fails `check` when a
// committed page differs from what the generator produces now, so this task is the fix command and is not a
// dependency of `check`.
val cataloguesDirectory: Directory = layout.settingsDirectory.dir("docs/catalogues")

tasks.register<JavaExec>("generateCatalogues") {
    group = "documentation"
    description = "Writes the generated catalogue pages below docs/catalogues from the contracts and the tests."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.aanbrn.courses.architecture.catalogue.GenerateCataloguesKt"
    // Konsist finds the sources by walking up from the working directory to the repository root.
    workingDir = layout.settingsDirectory.asFile
    args(cataloguesDirectory.asFile.path)
    // The generator reads the Kotlin sources of the backend and the requirement list that the business-rule
    // catalogue needs. The classpath of the generator itself is an input of the task already.
    inputs
        .files(
            fileTree(layout.settingsDirectory) {
                include("backend/**/src/**/*.kt")
                exclude(ExcludedDirectories.PATTERNS)
            },
            layout.settingsDirectory.file(".planning/REQUIREMENTS.md"),
        )
        .withPropertyName("catalogueSources")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(cataloguesDirectory).withPropertyName("catalogues")
    // INFRA-10: a new task is cacheable, with declared inputs and outputs.
    outputs.cacheIf { true }
}
