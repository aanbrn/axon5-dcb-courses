// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.detekt

import groovy.json.JsonSlurper
import io.github.aanbrn.courses.buildlogic.qodana.childElements
import io.github.aanbrn.courses.buildlogic.qodana.parseSecurely
import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when a suppression of a detekt rule no longer silences a finding of that rule.
 *
 * It reads the [manifest] that [StaleSuppressionVariants] wrote and the checkstyle report of the detekt run over the
 * variants. Every variant has one suppression id switched off, so a suppression is still needed exactly when detekt
 * reports at least one finding in its variant whose rule the id accepts. A suppression without such a finding is
 * reported as `path:line: @Suppress("id") suppresses nothing; ...`, sorted by path, line and id, so the report is
 * identical on every run.
 */
@CacheableTask
abstract class StaleSuppressionCheck : DefaultTask() {

    /** The manifest of the variants. */
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val manifest: RegularFileProperty

    /** The checkstyle report of the detekt run over the variants; it does not exist when that run had no sources. */
    @get:InputFiles @get:PathSensitive(PathSensitivity.NONE) abstract val detektReport: ConfigurableFileCollection

    /** The name of the Kotlin compilation, which names the directory the variant paths of the report contain. */
    @get:Input abstract val compilation: Property<String>

    /** The file the sorted findings are written to; empty when there are none. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Matches every variant against the report and fails with all stale suppressions. */
    @TaskAction
    fun check() {
        val entries = readManifest()
        val reportFile = detektReport.files.singleOrNull()?.takeIf { it.isFile }
        if (entries.isNotEmpty() && reportFile == null) {
            throw GradleException(
                "The manifest lists ${entries.size} suppression(s) of detekt rules, but the detekt run over their " +
                    "variants wrote no report. The stale-suppression gate refuses to pass without evidence.",
            )
        }
        val found = reportFile?.let { findingsByVariant(it) }.orEmpty()
        val stale =
            entries
                .filterNot { entry -> found[entry.index].orEmpty().any { entry.accepts(it) } }
                .sortedWith(compareBy({ it.path }, { it.line }, { it.id }))
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(stale.joinToString(separator = "") { it.render() + "\n" })
        }
        if (stale.isNotEmpty()) {
            throw GradleException(failureMessage(stale))
        }
    }

    private fun readManifest(): List<Entry> {
        val root = JsonSlurper().parse(manifest.get().asFile) as Map<*, *>
        return (root["variants"] as List<*>).map { raw ->
            val entry = raw as Map<*, *>
            Entry(
                index = (entry["index"] as Number).toInt(),
                path = entry["path"] as String,
                line = (entry["line"] as Number).toInt(),
                annotation = entry["annotation"] as String,
                id = entry["id"] as String,
                accepts = (entry["accepts"] as List<*>).map { it as String }.toSet(),
            )
        }
    }

    /** The rule ids that detekt reported, per variant index, with the `detekt.` prefix removed. */
    private fun findingsByVariant(file: File): Map<Int, Set<String>> {
        val marker = Regex("staleSuppressions/${Regex.escape(compilation.get())}/variants/(\\d+)/")
        val result = mutableMapOf<Int, MutableSet<String>>()
        parseSecurely(file, file.name).childElements().forEach { fileElement ->
            val variant = marker.find(fileElement.getAttribute("name").replace('\\', '/'))?.groupValues?.get(1)
            if (variant != null) {
                fileElement.childElements().forEach { error ->
                    result.getOrPut(variant.toInt()) { mutableSetOf() } +=
                        error.getAttribute("source").removePrefix("detekt.")
                }
            }
        }
        return result
    }

    private fun failureMessage(stale: List<Entry>): String = buildString {
        appendLine("${stale.size} suppression(s) of detekt rules no longer silence a finding:")
        stale.forEach { appendLine("  ${it.render()}") }
        appendLine()
        append(
            "Remove the suppression. If an outer suppression already covers the finding, the inner one is " +
                "redundant. A rule that the shared configuration turns off or excludes for the path never reports, " +
                "so its suppression is stale too.",
        )
    }

    /** One suppression id of the manifest: [accepts] holds the rule ids it names, or `*` for every rule. */
    private class Entry(
        val index: Int,
        val path: String,
        val line: Int,
        val annotation: String,
        val id: String,
        val accepts: Set<String>,
    ) {
        fun accepts(rule: String): Boolean = DetektRuleCatalogue.ALL_RULES in accepts || rule in accepts

        fun render(): String {
            val rules = if (DetektRuleCatalogue.ALL_RULES in accepts) "any" else accepts.sorted().joinToString(", ")
            return "$path:$line: @$annotation(\"$id\") suppresses nothing; detekt reports no $rules finding here"
        }
    }
}
