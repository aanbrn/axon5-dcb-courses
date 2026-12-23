// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.detekt

import groovy.json.JsonOutput
import java.io.File
import java.nio.file.Path
import java.util.zip.ZipFile
import javax.inject.Inject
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
import org.gradle.workers.ClassLoaderWorkerSpec
import org.gradle.workers.WorkAction
import org.gradle.workers.WorkParameters
import org.gradle.workers.WorkerExecutor

/**
 * Writes one mutated copy of a Kotlin file for every detekt suppression id in a compilation, so that detekt itself can
 * decide whether the suppression is still needed.
 *
 * A suppression that no longer silences anything is invisible to detekt, which drops suppressed findings before any
 * extension can see them. Each variant is the file with exactly one id literal prefixed by `-`, which names no rule or
 * alias; a finding that detekt reports in the variant is a finding the suppression was hiding. The task writes variant
 * `<n>` below the [variantsDirectory] at the module-relative path of the file, so `src/<set>/kotlin/...` is kept and
 * the `excludes` globs of the shared detekt configuration match the variant as they match the original. Which ids count
 * is decided by the catalogue of `default-detekt-config.yml`, which the task finds in the jar of [detektClasspath] that
 * holds it (see [DetektRuleCatalogue]).
 *
 * The suppressions are found with the parser of the Kotlin compiler, so the work runs in a class loader of its own that
 * holds [compilerClasspath]; the task itself never touches a class of the compiler.
 *
 * The [manifest] lists, per variant, the repository-relative path, the line, the annotation, the id as written and the
 * rules the id accepts, in path-then-offset order, so that the output is identical on every run. Without a detekt id
 * the variants directory stays empty and the detekt task that reads it has no sources.
 */
@CacheableTask
abstract class StaleSuppressionVariants @Inject constructor(private val workerExecutor: WorkerExecutor) :
    DefaultTask() {

    /** The Kotlin sources of the compilation, as the detekt task of the compilation analyses them. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val sources: ConfigurableFileCollection

    /** The detekt classpath, in which one jar holds the rule catalogue. */
    @get:Classpath abstract val detektClasspath: ConfigurableFileCollection

    /** The Kotlin compiler front end and what it needs, which the worker loads to parse the sources. */
    @get:Classpath abstract val compilerClasspath: ConfigurableFileCollection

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

    /** Writes the variants and the manifest in an isolated worker. */
    @TaskAction
    fun generate() {
        // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
        val queue =
            workerExecutor.classLoaderIsolation(
                fun ClassLoaderWorkerSpec.() {
                    classpath.from(compilerClasspath)
                },
            )
        // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
        queue.submit(
            WriteStaleSuppressionVariants::class.java,
            fun StaleSuppressionWork.() {
                sources.from(this@StaleSuppressionVariants.sources)
                detektClasspath.from(this@StaleSuppressionVariants.detektClasspath)
                modulePath.set(this@StaleSuppressionVariants.modulePath)
                moduleDirectory.set(this@StaleSuppressionVariants.moduleDirectory)
                variantsDirectory.set(this@StaleSuppressionVariants.variantsDirectory)
                manifest.set(this@StaleSuppressionVariants.manifest)
            },
        )
    }
}

/** What the worker needs from [StaleSuppressionVariants]; each property is the one of the same name of the task. */
internal interface StaleSuppressionWork : WorkParameters {
    /** The Kotlin sources of the compilation. */
    val sources: ConfigurableFileCollection

    /** The detekt classpath. */
    val detektClasspath: ConfigurableFileCollection

    /** The module directory relative to the repository root. */
    val modulePath: Property<String>

    /** The module directory. */
    val moduleDirectory: DirectoryProperty

    /** The directory that receives the variants. */
    val variantsDirectory: DirectoryProperty

    /** The manifest of the variants. */
    val manifest: RegularFileProperty
}

/** Writes the variants and the manifest of one compilation, in a class loader that holds the compiler. */
internal abstract class WriteStaleSuppressionVariants : WorkAction<StaleSuppressionWork> {
    override fun execute() {
        val variants = parameters.variantsDirectory.get().asFile.also { it.deleteRecursively() }.apply { mkdirs() }
        val module = parameters.moduleDirectory.get().asFile.toPath().toAbsolutePath().normalize()
        val files =
            parameters.sources.asFileTree.files
                .filter { it.extension == "kt" || it.extension == "kts" }
                .map { SourceFile(it, module.relativize(it.toPath().toAbsolutePath().normalize())) }
                .sortedBy { it.relative.toString() }
        val entries = writeVariants(variants, files)
        parameters.manifest.get().asFile.apply {
            parentFile.mkdirs()
            writeText(JsonOutput.prettyPrint(JsonOutput.toJson(mapOf("variants" to entries))) + "\n")
        }
    }

    /** Writes a variant for every detekt id of [files] below [variants] and returns their manifest entries. */
    private fun writeVariants(variants: File, files: List<SourceFile>): List<Map<String, Any>> {
        val catalogue = DetektRuleCatalogue.parse(readCatalogue())
        val candidates = files.mapNotNull { file ->
            file.file.readText().takeIf(SuppressionSites::mayHold)?.let { file to it }
        }
        // Setting the compiler up is the costly part, so a compilation without a candidate does not do it.
        if (candidates.isEmpty()) return emptyList()
        val entries = mutableListOf<Map<String, Any>>()
        KotlinSourceParser.use { parser ->
            for ((file, text) in candidates) {
                for (literal in SuppressionSites.findIn(text, file.file.extension == "kts", parser)) {
                    val accepted = catalogue.accepts(literal.id)
                    if (accepted.isEmpty()) continue
                    val index = entries.size
                    writeVariant(variants, index, file.relative, text, literal)
                    entries += entry(index, file.relative, literal, accepted)
                }
            }
        }
        return entries
    }

    private fun entry(index: Int, relative: Path, literal: SuppressedId, accepted: Set<String>): Map<String, Any> {
        val path = listOf(parameters.modulePath.get(), relative.toString().replace(File.separatorChar, '/'))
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
        val holders = parameters.detektClasspath.files.filter { it.isFile && holdsCatalogue(it) }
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
