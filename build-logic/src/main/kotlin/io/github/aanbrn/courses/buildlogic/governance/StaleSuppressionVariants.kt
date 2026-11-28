// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import groovy.json.JsonOutput
import java.io.File
import java.nio.file.Path
import java.util.zip.ZipFile
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Writes one mutated copy of a Kotlin file for every detekt suppression id in a compilation, so that detekt itself can
 * decide whether the suppression is still needed.
 *
 * A suppression that no longer silences anything is invisible to detekt, which drops suppressed findings before any
 * extension can see them. Each variant is the file with exactly one id literal prefixed by `-`, which names no rule or
 * alias; a finding that detekt reports in the variant is a finding the suppression was hiding. The task writes variant
 * `<n>` below the [variantsDirectory] at the module-relative path of the file, so `src/<set>/kotlin/...` is kept and
 * the `excludes` globs of the shared detekt configuration match the variant as they match the original. Which ids count
 * is decided by the catalogue of `default-detekt-config.yml`, which this task finds in the jar of [detektClasspath]
 * that holds it (see [DetektRuleCatalogue]).
 *
 * The [manifest] lists, per variant, the repository-relative path, the line, the annotation, the id as written and the
 * rules the id accepts, in path-then-offset order, so that the output is identical on every run. Without a detekt id
 * the variants directory stays empty and the detekt task that reads it has no sources.
 */
@CacheableTask
abstract class StaleSuppressionVariants : DefaultTask() {

    /** The Kotlin sources of the compilation, as the detekt task of the compilation analyses them. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val sources: ConfigurableFileCollection

    /** The detekt classpath, in which one jar holds the rule catalogue. */
    @get:Classpath abstract val detektClasspath: ConfigurableFileCollection

    /** The module directory relative to the repository root, empty for the root project; used in messages. */
    @get:Input abstract val modulePath: Property<String>

    /** The source directories of the compilation relative to the module directory, sorted. */
    @get:Input abstract val sourceRoots: ListProperty<String>

    /** The module directory, which source paths are made relative to; an absolute path, so never an input. */
    @get:Internal abstract val moduleDirectory: DirectoryProperty

    /** The directory that receives the variants, one numbered subdirectory each. */
    @get:OutputDirectory abstract val variantsDirectory: DirectoryProperty

    /** The JSON manifest of the variants, outside [variantsDirectory] so that detekt does not analyse it. */
    @get:OutputFile abstract val manifest: RegularFileProperty

    /** Writes the variants and the manifest. */
    @TaskAction
    fun generate() {
        val variants = variantsDirectory.get().asFile.also { it.deleteRecursively() }.apply { mkdirs() }
        val module = moduleDirectory.get().asFile.toPath().toAbsolutePath().normalize()
        val files =
            sources.asFileTree.files
                .filter { it.extension == "kt" || it.extension == "kts" }
                .map { SourceFile(it, module.relativize(it.toPath().toAbsolutePath().normalize())) }
                .sortedBy { it.relative.toString() }
        val catalogue = DetektRuleCatalogue.parse(readCatalogue())
        val entries = mutableListOf<Map<String, Any>>()
        for (file in files) {
            val text = file.file.readText()
            for (literal in SuppressionSites.findIn(text)) {
                val accepted = catalogue.accepts(literal.id)
                if (accepted.isEmpty()) continue
                val index = entries.size
                writeVariant(variants, index, file.relative, text, literal)
                entries += entry(index, file.relative, literal, accepted)
            }
        }
        manifest.get().asFile.apply {
            parentFile.mkdirs()
            writeText(JsonOutput.prettyPrint(JsonOutput.toJson(mapOf("variants" to entries))) + "\n")
        }
    }

    private fun entry(index: Int, relative: Path, literal: SuppressedId, accepted: Set<String>): Map<String, Any> {
        val path = listOf(modulePath.get(), relative.toString().replace(File.separatorChar, '/'))
        return linkedMapOf(
            "index" to index,
            "path" to path.filter { it.isNotEmpty() }.joinToString("/"),
            "line" to literal.line,
            "annotation" to literal.annotation,
            "id" to literal.id,
            "accepts" to accepted.toList(),
        )
    }

    /** Writes variant [index], rejecting a target that is not below [variants]. */
    private fun writeVariant(variants: File, index: Int, relative: Path, text: String, literal: SuppressedId) {
        val root = variants.toPath().resolve(index.toString()).normalize()
        val target = root.resolve(relative).normalize()
        if (!target.startsWith(root)) {
            throw GradleException(
                "The source $relative is not below the module directory, so its variant would leave the variants " +
                    "directory; the stale-suppression gate refuses to write it.",
            )
        }
        target.parent.toFile().mkdirs()
        val mutated = text.substring(0, literal.start) + "-" + text.substring(literal.start)
        target.toFile().writeText(mutated)
    }

    private fun readCatalogue(): String {
        val holders = detektClasspath.files.filter { it.isFile && holdsCatalogue(it) }
        if (holders.size != 1) {
            throw GradleException(
                "Expected exactly one jar on the detekt classpath that holds ${DetektRuleCatalogue.RESOURCE}, found " +
                    "${holders.size}: ${holders.joinToString { it.name }}.",
            )
        }
        return ZipFile(holders.single()).use { zip ->
            zip.getInputStream(zip.getEntry(DetektRuleCatalogue.RESOURCE)).bufferedReader().readText()
        }
    }

    private fun holdsCatalogue(jar: File): Boolean = runCatching {
        ZipFile(jar).use { it.getEntry(DetektRuleCatalogue.RESOURCE) != null }
    }
        .getOrDefault(false)

    /** A source [file] and its path [relative] to the module directory. */
    private class SourceFile(val file: File, val relative: Path)
}
