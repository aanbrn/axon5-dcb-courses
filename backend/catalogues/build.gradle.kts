// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.ExcludedDirectories

plugins { id("courses.architecture-tests") }

dependencies {
    // The generator in `main` finds and reads the Kotlin sources with Konsist.
    implementation(libs.konsist)

    // The generator in `main` calls `ArchitectureScopes` and `KotlinCodeView`, and `generateCatalogues` runs on the
    // `main` runtime classpath. `compileOnly` plus `runtimeOnly` instead of `implementation` keeps the module off the
    // compile classpath of the unit tests, which do not name it (D-21). The `architectureTest` suite needs its own
    // declaration, because a registered suite sees only the `api` dependencies of `main`.
    compileOnly(project(":code-rules"))
    runtimeOnly(project(":code-rules"))
    architectureTestImplementation(project(":code-rules"))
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
    mainClass = "io.github.aanbrn.courses.catalogues.GenerateCataloguesKt"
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
