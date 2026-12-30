// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import java.io.File
import org.gradle.api.GradleException

/**
 * Writes [problems] to [report], one per line, and then fails as [failOnProblems] does. Without a problem the report is
 * empty.
 *
 * @param problems one line of text for each problem, in the order in which the report lists them
 * @param report the output file of the task that found the problems
 * @param summary the first line of the failure
 * @param hint how to fix the problems, the last paragraph of the failure, or `null` when [summary] says enough
 * @throws GradleException when there is a problem
 */
internal fun reportProblems(problems: List<String>, report: File, summary: String, hint: String? = null) {
    report.parentFile.mkdirs()
    report.writeText(problems.joinToString(separator = "") { "$it\n" })
    failOnProblems(problems, summary, hint)
}

/**
 * Fails with all [problems] at once: [summary], each problem indented on a line of its own, and [hint] after an empty
 * line. Without a problem it does nothing.
 *
 * @param problems one line of text for each problem
 * @param summary the first line of the failure
 * @param hint how to fix the problems, the last paragraph of the failure, or `null` when [summary] says enough
 * @throws GradleException when there is a problem
 */
internal fun failOnProblems(problems: List<String>, summary: String, hint: String? = null) {
    if (problems.isNotEmpty()) {
        val lines = buildList {
            add(summary)
            problems.mapTo(this) { "  $it" }
            hint?.let { add("\n$it") }
        }
        throw GradleException(lines.joinToString(separator = "\n"))
    }
}
