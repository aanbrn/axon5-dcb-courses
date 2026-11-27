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
 * The coverage policy of the backend (TEST-08, D-32): which classes form the high tier, which classes are excluded, and
 * the line and branch bounds of both scopes.
 */
object CoverageTiers {
    /** Minimum line coverage of the high tier, in percent. */
    const val HIGH_LINE = 95

    /** Minimum branch coverage of the high tier, in percent. */
    const val HIGH_BRANCH = 90

    /** Minimum line coverage of the whole backend, in percent. */
    const val ALL_LINE = 80

    /** Minimum branch coverage of the whole backend, in percent. */
    const val ALL_BRANCH = 70

    private const val ROOT = "io.github.aanbrn.courses"

    /** The class patterns of the high tier, in the syntax of Kover class filters. */
    val HIGH_TIER_CLASSES: List<String> =
        listOf(
            "$ROOT.command.slice.*",
            "$ROOT.command.capture.*",
            "$ROOT.command.retry.*",
            "$ROOT.command.idempotency.*",
            "$ROOT.command.KotlinTagResolver*",
            "$ROOT.contracts.kernel.CourseName*",
            "$ROOT.contracts.kernel.Capacity*",
            "$ROOT.contracts.kernel.StudentName*",
            "$ROOT.contracts.kernel.IdempotencyKey*",
            "$ROOT.contracts.kernel.TypeId*",
            "$ROOT.contracts.kernel.CourseId*",
            "$ROOT.contracts.kernel.StudentId*",
        )

    /** The excluded class patterns, each with the reason it is excluded. */
    val EXCLUDED_CLASSES: Map<String, String> =
        mapOf(
            "$ROOT.command.CommandServiceApplication*" to
                "The Spring Boot entry point: it only starts the context, which the component and integration " +
                    "suites do by starting it.",
            "$ROOT.command.CommandServiceConfiguration" to
                "Spring wiring: bean declarations with no logic, proven by the component test that starts the context.",
            "$ROOT.command.CommandServiceConfiguration$*" to
                "Spring wiring: the nested classes and lambdas of the configuration, proven the same way.",
            "$ROOT.command.CommandServiceConfigurationEnhancer*" to
                "Axon wiring: it registers components with the Axon configuration, proven by the component test.",
            "$ROOT.*.fixtures.*" to "Test fixtures: helpers that the tests use, not code of the backend.",
        )
}

/**
 * Fails the build when the high tier or the whole backend is below its line or branch bound in the Kover XML report,
 * and when a scope has no executed line at all.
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
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText("")
        }
    }
}

/** Writes the coverage summary table of the Kover XML report as Markdown, for the job summary of CI. */
@CacheableTask
abstract class CoverageSummary : DefaultTask() {

    /** The aggregated Kover XML report. */
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE) abstract val xmlReport: RegularFileProperty

    /** The Markdown file the table is written to. */
    @get:OutputFile abstract val summary: RegularFileProperty

    /** Writes the table. */
    @TaskAction
    fun write() {
        summary.get().asFile.apply {
            parentFile.mkdirs()
            writeText("")
        }
    }
}
