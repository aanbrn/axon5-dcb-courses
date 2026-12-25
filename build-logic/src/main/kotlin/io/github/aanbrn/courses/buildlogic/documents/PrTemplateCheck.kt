// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import groovy.json.JsonException
import groovy.json.JsonSlurper
import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when the pull request template drifts from the `/gsd-ship` pull request body.
 *
 * `/gsd-ship` writes the pull request body with five core sections followed by the sections that are enabled in
 * `ship.pr_body_sections` of `.planning/config.json`. The template must start with exactly those `##` headings, in that
 * order, so that manual and bot pull requests have the same structure as generated ones. Headings after them, such as
 * the checklist, are allowed. [MarkdownOutline] decides what a heading is.
 */
@CacheableTask
abstract class PrTemplateCheck : DefaultTask() {

    /** The GSD configuration, `.planning/config.json`, that lists the configured body sections. */
    @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE) abstract val config: RegularFileProperty

    /** The pull request template, `.github/PULL_REQUEST_TEMPLATE.md`. */
    @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE) abstract val template: RegularFileProperty

    /** The file the list of problems is written to; empty when the template matches. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Compares the headings of [template] with the headings `/gsd-ship` produces. */
    @TaskAction
    fun check() {
        val expected = CORE_HEADINGS + configuredHeadings(config.get().asFile)
        val actual =
            MarkdownOutline.headings(template.get().asFile.readLines(), startLine = 1)
                .filter { it.level == 2 }
                .map { it.text }
        val problems =
            if (actual.take(expected.size) == expected) {
                emptyList()
            } else {
                buildList {
                    expected.filterNot { it in actual }.mapTo(this) { "missing heading: ## $it" }
                    add("expected: ${expected.joinToString()}")
                    add("actual:   ${actual.joinToString()}")
                }
            }
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(
                problems.joinToString(
                    separator = "\n",
                    postfix = if (problems.isEmpty()) "" else "\n",
                ),
            )
        }
        if (problems.isNotEmpty()) {
            throw GradleException(failureMessage(problems))
        }
    }

    private fun failureMessage(problems: List<String>): String = buildString {
        appendLine("$TEMPLATE_PATH does not match the /gsd-ship pull request body:")
        problems.forEach { appendLine("  $it") }
        appendLine()
        append(
            "The template starts with the core headings, then every ship.pr_body_sections " +
                "heading of $CONFIG_PATH whose enabled flag is not false, in config order.",
        )
    }

    private fun configuredHeadings(file: File): List<String> {
        val root =
            try {
                JsonSlurper().parse(file)
            } catch (e: JsonException) {
                throw GradleException("${file.name} is not valid JSON: ${e.message}", e)
            }
        val sections = ((root as? Map<*, *>)?.get("ship") as? Map<*, *>)?.get("pr_body_sections")
        return (sections as? List<*>).orEmpty().mapNotNull { section ->
            val entry = section as? Map<*, *> ?: return@mapNotNull null
            val heading = entry["heading"] as? String
            when {
                entry["enabled"] == false -> null
                heading == null ->
                    throw GradleException(
                        "A ship.pr_body_sections entry in ${file.name} has no heading.",
                    )
                else -> heading.trim()
            }
        }
    }

    private companion object {
        const val CONFIG_PATH = ".planning/config.json"
        const val TEMPLATE_PATH = ".github/PULL_REQUEST_TEMPLATE.md"

        /** The sections `/gsd-ship` always writes, in order. */
        val CORE_HEADINGS = listOf("Summary", "Changes", "Requirements Addressed", "Verification", "Key Decisions")
    }
}
