// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

import io.github.aanbrn.courses.buildlogic.reportProblems
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when the high tier or the whole backend is below its line or branch bound in the Kover XML report,
 * and when a scope has no executed line at all, so that an empty report never passes.
 *
 * It exists next to `koverVerify` because a Kover verification rule cannot carry a class filter, so the high tier could
 * not be a rule. The failure message names every breached scope and bound.
 */
@CacheableTask
abstract class CoverageTiersCheck : DefaultTask() {

    /** The aggregated Kover XML report. */
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val xmlReport: RegularFileProperty

    /** The file the violations are written to; empty when every bound holds. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Measures both scopes and fails with every violation. */
    @TaskAction
    fun check() {
        val violations =
            CoverageMeasurement.measure(KoverXmlReport.readClasses(xmlReport.get().asFile)).flatMap(::violationsOf)
        reportProblems(
            violations,
            report.get().asFile,
            summary = "Coverage bounds are not met (the bounds only move up, D-32):",
        )
    }

    private fun violationsOf(scope: ScopeCoverage): List<String> =
        if (scope.lines.covered == 0L) {
            listOf("${scope.name}: the report has no executed line, so no coverage can be verified.")
        } else {
            listOfNotNull(
                scope.lines.violation(scope.name, "line", scope.lineBound),
                scope.branches.violation(scope.name, "branch", scope.branchBound),
            )
        }

    private fun Ratio.violation(scope: String, unit: String, bound: Int): String? =
        if (meets(bound)) null else "$scope: $unit coverage ${describePercent()} is below the bound of $bound %."
}
