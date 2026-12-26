// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Writes the coverage summary table of the Kover XML report as Markdown, for the job summary of CI.
 *
 * The table lists each scope with line then branch coverage. The task never fails on coverage.
 */
@CacheableTask
abstract class CoverageSummary : DefaultTask() {

    /** The aggregated Kover XML report. */
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val xmlReport: RegularFileProperty

    /** The Markdown file the table is written to. */
    @get:OutputFile abstract val summary: RegularFileProperty

    /** Writes the table. */
    @TaskAction
    fun write() {
        val scopes = CoverageMeasurement.measure(KoverXmlReport.readClasses(xmlReport.get().asFile))
        summary.get().asFile.apply {
            parentFile.mkdirs()
            writeText(summaryTable(scopes))
        }
    }

    /** The Markdown table of [scopes], aligned the way Prettier formats a table, so that it renders as written. */
    private fun summaryTable(scopes: List<ScopeCoverage>): String {
        val header = listOf("Scope", "Line coverage", "Line bound", "Branch coverage", "Branch bound")
        val rows = scopes.map { scope ->
            listOf(
                scope.name,
                scope.lines.describe(),
                "${scope.lineBound} %",
                scope.branches.describe(),
                "${scope.branchBound} %",
            )
        }
        val widths = header.indices.map { column -> (rows + listOf(header)).maxOf { it[column].length } }

        fun line(cells: List<String>): String =
            cells
                .mapIndexed { column, cell ->
                    if (column == 0) cell.padEnd(widths[column]) else cell.padStart(widths[column])
                }
                .joinToString(separator = " | ", prefix = "| ", postfix = " |")

        val delimiter =
            widths
                .mapIndexed { column, width ->
                    if (column == 0) "-".repeat(width) else "-".repeat(width - 1) + ":"
                }
                .joinToString(separator = " | ", prefix = "| ", postfix = " |")
        return (listOf(line(header), delimiter) + rows.map(::line)).joinToString(separator = "\n", postfix = "\n")
    }
}
