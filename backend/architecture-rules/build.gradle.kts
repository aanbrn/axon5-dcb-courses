// SPDX-License-Identifier: MIT
plugins { id("courses.architecture-tests") }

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
}

// The catalogues (D-17, D-34, TEST-15) are Markdown pages that the generator in `main` derives from the Kotlin sources
// and writes below `docs/catalogues`. The pages are committed, and `CatalogueArchitectureTest` fails `check` when a
// committed page differs from what the generator produces now, so this task is the fix command and is not a
// dependency of `check`.
//
// The root directory through the isolated-projects view, the same way `courses.architecture-tests` reads root files.
// Gradle still marks `Project.isolated` @Incubating; a Gradle upgrade that changes it fails this build in its Renovate
// pull request.
@Suppress("UnstableApiUsage") val rootDirectory: Directory = isolated.rootProject.projectDirectory

val cataloguesDirectory: Directory = rootDirectory.dir("docs/catalogues")

tasks.register<JavaExec>("generateCatalogues") {
    group = "documentation"
    description = "Writes the generated catalogue pages below docs/catalogues from the contracts and the tests."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "io.github.aanbrn.courses.architecture.catalogue.GenerateCataloguesKt"
    // Konsist finds the sources by walking up from the working directory to the repository root.
    workingDir = rootDirectory.asFile
    args(cataloguesDirectory.asFile.path)
    // The generator reads the Kotlin sources of the backend and the requirement list that the business-rule
    // catalogue needs. The classpath of the generator itself is an input of the task already.
    inputs
        .files(
            fileTree(rootDirectory) {
                include("backend/**/src/**/*.kt", ".planning/REQUIREMENTS.md")
                exclude("**/build/**")
            },
        )
        .withPropertyName("catalogueSources")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(cataloguesDirectory).withPropertyName("catalogues")
    // INFRA-10: a new task is cacheable, with declared inputs and outputs.
    outputs.cacheIf { true }
}
