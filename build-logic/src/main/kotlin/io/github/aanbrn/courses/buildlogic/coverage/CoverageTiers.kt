// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

import java.io.File
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.w3c.dom.Element

/**
 * The coverage policy of the backend (TEST-08, D-32): which classes form the high tier, which classes are excluded, and
 * the line and branch bounds of both scopes.
 *
 * Two scopes are measured. The whole backend is every class of the aggregated Kover report that is not excluded. The
 * high tier is the decision logic and the correctness mechanisms inside it: the command slices, decision capture,
 * conflict retry, idempotency, the tag resolver and the valid-by-construction kernel types.
 *
 * Kover 0.9.11 cannot give a verification rule a class filter of its own, so the whole-backend bounds are enforced by
 * Kover's own `koverVerify` and the high tier by [CoverageTiersCheck], which reads the same XML report. Both read the
 * constants of this object, so the two enforcers cannot drift apart.
 *
 * Rules that cannot be bent:
 * - Exclusions always win. A class that matches a pattern of [EXCLUDED_CLASSES] is outside both scopes even when it
 *   also matches a pattern of [HIGH_TIER_CLASSES].
 * - Exclusions are by package or class pattern only and each has its reason in [EXCLUDED_CLASSES]; no exclusion
 *   annotation exists anywhere.
 * - The bounds only move up. A first measurement may justify raising one, never lowering one.
 * - A scope without an executed line fails the check instead of passing vacuously.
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

    /**
     * The class patterns of the high tier, in the syntax of Kover class filters: fully qualified JVM class names in
     * which `*` stands for any characters and `?` for one.
     */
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

    /**
     * The excluded class patterns, each with the reason it is excluded, in the syntax of [HIGH_TIER_CLASSES]. Kover
     * removes them from its own reports and [CoverageTiersCheck] removes them again before it counts, so an exclusion
     * holds even for a report that was produced without the filter.
     */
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

    /** Whether [className], written with dots or slashes, matches one of the Kover class [patterns]. */
    fun matchesAny(className: String, patterns: Iterable<String>): Boolean {
        val dotted = className.replace('/', '.')
        return patterns.any { glob(it).matches(dotted) }
    }

    private fun glob(pattern: String): Regex =
        Regex(
            pattern
                .map { character ->
                    when (character) {
                        '*' -> ".*"
                        '?' -> "."
                        else -> Regex.escape(character.toString())
                    }
                }
                .joinToString(separator = ""),
        )

    /**
     * Reads the Kover XML report in [report] (the JaCoCo XML format: one `class` element per class, each with its own
     * `LINE` and `BRANCH` counters).
     */
    fun readClasses(report: File): List<ClassCoverage> {
        val factory =
            DocumentBuilderFactory.newInstance().apply {
                setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
                setFeature("http://xml.org/sax/features/external-general-entities", false)
                setFeature("http://xml.org/sax/features/external-parameter-entities", false)
                setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            }
        val classes = factory.newDocumentBuilder().parse(report).getElementsByTagName("class")
        return (0 until classes.length).map { index ->
            val element = classes.item(index) as Element
            ClassCoverage(
                name = element.getAttribute("name").replace('/', '.'),
                lines = element.counter("LINE"),
                branches = element.counter("BRANCH"),
            )
        }
    }

    /**
     * Measures both scopes of [classes]: the whole backend first and the high tier second. Exclusions are applied
     * first, so a class that matches both an exclusion and a tier pattern counts toward neither scope.
     */
    fun measure(classes: List<ClassCoverage>): List<ScopeCoverage> {
        val backend = classes.filterNot { matchesAny(it.name, EXCLUDED_CLASSES.keys) }
        val highTier = backend.filter { matchesAny(it.name, HIGH_TIER_CLASSES) }
        return listOf(
            ScopeCoverage("Whole backend", backend.sumLines(), backend.sumBranches(), ALL_LINE, ALL_BRANCH),
            ScopeCoverage("High tier", highTier.sumLines(), highTier.sumBranches(), HIGH_LINE, HIGH_BRANCH),
        )
    }

    /** The Markdown table of [scopes], aligned the way Prettier formats a table, so that it renders as written. */
    fun summaryTable(scopes: List<ScopeCoverage>): String {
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

    /** The violations of [scopes], one message per breached bound or empty scope, empty when every bound holds. */
    fun violations(scopes: List<ScopeCoverage>): List<String> = scopes.flatMap { scope ->
        if (scope.lines.covered == 0L) {
            listOf("${scope.name}: the report has no executed line, so no coverage can be verified.")
        } else {
            listOfNotNull(
                scope.lines.violation(scope.name, "line", scope.lineBound),
                scope.branches.violation(scope.name, "branch", scope.branchBound),
            )
        }
    }

    private fun Ratio.violation(scope: String, unit: String, bound: Int): String? =
        if (meets(bound)) null else "$scope: $unit coverage ${describePercent()} is below the bound of $bound %."

    private fun Element.counter(type: String): Ratio {
        val children = childNodes
        return (0 until children.length)
            .map { children.item(it) }
            .filterIsInstance<Element>()
            .firstOrNull { it.tagName == "counter" && it.getAttribute("type") == type }
            ?.let { Ratio(covered = it.getAttribute("covered").toLong(), missed = it.getAttribute("missed").toLong()) }
            ?: Ratio(covered = 0, missed = 0)
    }

    private fun List<ClassCoverage>.sumLines(): Ratio = fold(Ratio(0, 0)) { sum, next -> sum + next.lines }

    private fun List<ClassCoverage>.sumBranches(): Ratio = fold(Ratio(0, 0)) { sum, next -> sum + next.branches }
}

/**
 * A count of covered and missed units, lines or branches.
 *
 * @property covered the units that a test executed.
 * @property missed the units that no test executed.
 */
data class Ratio(val covered: Long, val missed: Long) {
    /** The sum of this count and [other]. */
    operator fun plus(other: Ratio): Ratio = Ratio(covered + other.covered, missed + other.missed)

    /** Whether at least [bound] percent are covered; a count of nothing meets every bound. */
    fun meets(bound: Int): Boolean = covered * PERCENT >= bound.toLong() * (covered + missed)

    /** The covered share in percent with one decimal, rounded down so that it never overstates, or `n/a` when empty. */
    fun describePercent(): String {
        val total = covered + missed
        return if (total == 0L) {
            "n/a"
        } else {
            val tenths = covered * PERMILLE / total
            "${tenths / TENTHS}.${tenths % TENTHS} %"
        }
    }

    /** The percentage followed by the covered and the total count, for the summary table. */
    fun describe(): String = "${describePercent()} (${covered}/${covered + missed})"

    private companion object {
        const val PERCENT = 100L
        const val TENTHS = 10L
        const val PERMILLE = 1000L
    }
}

/**
 * The line and branch counts of one class of the report.
 *
 * @property name the fully qualified class name, written with dots.
 * @property lines the line counts of the class.
 * @property branches the branch counts of the class.
 */
data class ClassCoverage(val name: String, val lines: Ratio, val branches: Ratio)

/**
 * The measured coverage of one scope together with its bounds.
 *
 * @property name the name of the scope as the summary table shows it.
 * @property lines the line counts of the scope.
 * @property branches the branch counts of the scope.
 * @property lineBound the minimum line coverage in percent.
 * @property branchBound the minimum branch coverage in percent.
 */
data class ScopeCoverage(
    val name: String,
    val lines: Ratio,
    val branches: Ratio,
    val lineBound: Int,
    val branchBound: Int,
)

/**
 * Fails the build when the high tier or the whole backend is below its line or branch bound in the Kover XML report,
 * and when a scope has no executed line at all.
 *
 * It exists next to `koverVerify` because a Kover verification rule cannot carry a class filter in Kover 0.9.11, so the
 * high tier could not be a rule. The failure message names every breached scope and bound.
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
            CoverageTiers.violations(CoverageTiers.measure(CoverageTiers.readClasses(xmlReport.get().asFile)))
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(violations.joinToString(separator = "") { "$it\n" })
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Coverage bounds are not met (the bounds only move up, D-32):\n" +
                    violations.joinToString(separator = "\n") { "  $it" },
            )
        }
    }
}

/**
 * Writes the coverage summary table of the Kover XML report as Markdown, for the job summary of CI.
 *
 * The table lists the whole backend first and the high tier second, each with line then branch coverage. The task never
 * fails on coverage; `koverVerify` and [CoverageTiersCheck] do.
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
        val scopes = CoverageTiers.measure(CoverageTiers.readClasses(xmlReport.get().asFile))
        summary.get().asFile.apply {
            parentFile.mkdirs()
            writeText(CoverageTiers.summaryTable(scopes))
        }
    }
}
