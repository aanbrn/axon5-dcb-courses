// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.diagrams

import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when a committed diagram SVG has drifted from its Mermaid source (D-36), without Docker.
 *
 * Every source in [diagramFiles] must have the SVG of each [DiagramVariant] beside it, and each SVG must start with a
 * [DiagramStamp] that still holds. The check reports:
 * - a variant that is missing;
 * - an SVG whose first line is not a stamp;
 * - an SVG whose content differs from the hash in its stamp, which means someone edited it by hand;
 * - an SVG rendered from an older version of its source;
 * - an SVG rendered with another image than the [image] the catalog pins now;
 * - an SVG that has no source.
 *
 * Every problem of every diagram is reported before the build fails, one line each as `path: reason`, sorted by path,
 * so one run shows the whole fix. The fix of all but the last is `./gradlew renderDiagrams`.
 */
@CacheableTask
abstract class CheckDiagrams @Inject constructor(private val layout: ProjectLayout) : DefaultTask() {

    /** The Mermaid sources and the SVG files of every [DiagramVariant], a file tree under `docs`. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val diagramFiles: ConfigurableFileCollection

    /** The full reference, tag and digest, of the `mermaid-cli` image the catalog pins now. */
    @get:Input abstract val image: Property<String>

    /** The file the problems are written to, one per line; empty when every diagram is fresh. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Checks every diagram and fails with all problems. */
    @TaskAction
    fun check() {
        val files = diagramFiles.files
        val sources = files.filter { it.extension == DiagramVariant.SOURCE_EXTENSION }
        val problems = (sources.flatMap { sourceProblems(it) } + files.mapNotNull { orphanProblem(it) }).sorted()
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(problems.joinToString(separator = "") { "$it\n" })
        }
        if (problems.isNotEmpty()) {
            throw GradleException(failureMessage(problems))
        }
    }

    /** The problems of the variants of one [source]. */
    private fun sourceProblems(source: File): List<String> {
        val sourceSha256 = DiagramStamp.sha256(source.readBytes())
        return DiagramVariant.entries.flatMap { variant ->
            val svg = variant.fileFor(source)
            if (svg.isFile) svgProblems(source, sourceSha256, svg) else listOf("${relative(svg)}: missing; $FIX")
        }
    }

    /** The problems of one existing [svg] that was rendered from [source], whose hash is [sourceSha256]. */
    private fun svgProblems(source: File, sourceSha256: String, svg: File): List<String> {
        val path = relative(svg)
        val parts = DiagramStamp.split(svg.readBytes())
        return if (parts == null) {
            listOf("$path: does not start with a diagram stamp; $FIX")
        } else {
            listOfNotNull(
                "$path: content was edited after rendering (its SHA-256 differs from the stamp); $FIX"
                    .takeIf { parts.contentSha256 != parts.stamp.svgSha256 },
                "$path: rendered from an older ${relative(source)}; $FIX"
                    .takeIf { parts.stamp.sourceSha256 != sourceSha256 },
                "$path: rendered with ${parts.stamp.image} but the catalog pins ${image.get()}; $FIX"
                    .takeIf { parts.stamp.image != image.get() },
            )
        }
    }

    /** The problem of [file] when it is a rendered SVG without a source, or null. */
    private fun orphanProblem(file: File): String? {
        val source = DiagramVariant.of(file)?.sourceOf(file)
        return if (source == null || source.isFile) {
            null
        } else {
            "${relative(file)}: has no source ${relative(source)}; delete it or restore the source"
        }
    }

    private fun relative(file: File): String =
        layout.projectDirectory.asFile.toPath().relativize(file.toPath()).joinToString("/")

    private fun failureMessage(problems: List<String>): String = buildString {
        appendLine("${problems.size} diagram problem(s):")
        problems.forEach { appendLine("  $it") }
        appendLine()
        append(
            "Committed diagram SVGs are generated from their .mmd sources by the pinned mermaid-cli image (D-36). " +
                "Run ./gradlew renderDiagrams, which needs Docker, and commit the changed SVGs; never edit one by hand.",
        )
    }

    private companion object {
        const val FIX = "run ./gradlew renderDiagrams"
    }
}
