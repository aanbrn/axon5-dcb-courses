// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import java.io.File
import org.gradle.api.GradleException

/** One violation that a check of numbered records found: [message] about [path], on [line] when it is positive. */
internal class RecordProblem(val path: String, val line: Int, val message: String) {
    private fun render(): String = if (line > 0) "$path:$line: $message" else "$path: $message"

    /** Reports the problems of a check. */
    companion object {
        /**
         * Writes [problems] to [report] as `path:line: message`, or `path: message` for a whole file, sorted by path,
         * line and message, so that the report is deterministic, and fails with all of them. Without a problem the
         * report is empty.
         *
         * @param problems every violation of every file, in any order.
         * @param report the file that holds the sorted problems.
         * @param kind what the checked records are, for the first line of the failure.
         * @param hint how to write a valid record, the last paragraph of the failure.
         * @throws GradleException when there is a problem.
         */
        fun failOn(problems: List<RecordProblem>, report: File, kind: String, hint: String) {
            val lines = problems.sortedWith(compareBy({ it.path }, { it.line }, { it.message })).map { it.render() }
            report.parentFile.mkdirs()
            report.writeText(lines.joinToString(separator = "") { it + "\n" })
            if (lines.isNotEmpty()) {
                throw GradleException(
                    buildString {
                        appendLine("${lines.size} $kind problem(s), also written to ${report.path}:")
                        lines.forEach { appendLine("  $it") }
                        appendLine()
                        append(hint)
                    },
                )
            }
        }
    }
}
