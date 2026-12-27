// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.ExcludedDirectories
import io.github.aanbrn.courses.buildlogic.ExecutableOnPath
import io.github.aanbrn.courses.buildlogic.diagrams.CheckDiagrams
import io.github.aanbrn.courses.buildlogic.diagrams.DiagramVariant
import io.github.aanbrn.courses.buildlogic.diagrams.RenderDiagrams

plugins { base }

val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()

// Documentation diagrams are Mermaid sources (`.mmd`) rendered to a light and a dark SVG by the `mermaid-cli` image of
// the catalog, pinned by tag and digest (D-36). `renderDiagrams` runs Docker on demand and is not part of `check`;
// `checkDiagrams` needs no Docker and fails `check` when a source, an SVG or the pinned image no longer agree with the
// stamp of the committed SVGs. `docker` is resolved from the build's `PATH` through `ExecutableOnPath`, like `node`,
// and absent when Docker is not installed, which fails only `renderDiagrams`, with a hint.
val docsDirectory = layout.projectDirectory.dir("docs")
val diagramSourcePattern = "**/*.${DiagramVariant.SOURCE_EXTENSION}"
val diagramSources = docsDirectory.asFileTree.matching { include(diagramSourcePattern) }
val diagramFileTree =
    docsDirectory.asFileTree.matching {
        include(diagramSourcePattern)
        include(DiagramVariant.entries.map { "**/*${it.fileNameEnding}" })
        exclude(ExcludedDirectories.PATTERNS)
    }

val renderDiagrams =
    tasks.register<RenderDiagrams>("renderDiagrams") {
        group = "documentation"
        description =
            "Renders every docs/**/*.mmd to a light and a dark SVG with the pinned mermaid-cli image (Docker)."
        sources.from(diagramSources)
        image.set(libs.versions.image.mermaid.cli)
        docker.set(providers.of(ExecutableOnPath::class.java) { parameters.executableName.set("docker") })
    }

val checkDiagrams =
    tasks.register<CheckDiagrams>("checkDiagrams") {
        group = "verification"
        description = "Fails when a committed diagram SVG differs from its .mmd source or the pinned renderer image."
        diagramFiles.from(diagramFileTree)
        image.set(libs.versions.image.mermaid.cli)
        report.set(layout.buildDirectory.file("reports/diagrams/check-diagrams.txt"))
        // Rendering rewrites the SVGs this task reads; when both are requested, the check sees the fresh files.
        mustRunAfter(renderDiagrams)
    }

tasks.named("check") { dependsOn(checkDiagrams) }
