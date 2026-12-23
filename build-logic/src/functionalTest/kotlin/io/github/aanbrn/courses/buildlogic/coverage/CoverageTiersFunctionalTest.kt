// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves the tier check and the summary of the aggregated coverage report (TEST-08, D-32) on fixture XML reports: a
 * report above every bound passes and is summarised with the whole backend first, a high tier below a bound fails and
 * names the tier and the bound, a report without an executed line of a scope fails instead of passing vacuously, and a
 * class that matches both a tier pattern and an exclusion counts toward neither.
 *
 * The fixture build applies the real `courses.coverage` convention and registers the two task types on a report file of
 * its own, so no module has to be built and measured.
 */
class CoverageTiersFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private val fixture by lazy {
        GradleFixture(projectDir).apply {
            file(
                "build.gradle.kts",
                """
                ${GradleFixture.HEADER}
                import io.github.aanbrn.courses.buildlogic.coverage.CoverageSummary
                import io.github.aanbrn.courses.buildlogic.coverage.CoverageTiersCheck

                plugins { id("courses.coverage") }

                tasks.register<CoverageTiersCheck>("tiers") {
                    xmlReport.set(layout.projectDirectory.file("report.xml"))
                    report.set(layout.buildDirectory.file("tiers.txt"))
                }

                tasks.register<CoverageSummary>("summary") {
                    xmlReport.set(layout.projectDirectory.file("report.xml"))
                    summary.set(layout.buildDirectory.file("summary.md"))
                }
                """
                    .trimIndent() + "\n",
            )
        }
    }

    @Test
    fun `a report above every bound passes and its summary lists the whole backend first and the high tier second`() {
        fixture.file(
            REPORT,
            report(
                Clazz(SLICE, lines = 98 to 2, branches = 95 to 5),
                Clazz(OTHER, lines = 85 to 15, branches = 75 to 25),
            ),
        )

        val result = fixture.run(TIERS, SUMMARY)

        result.task(":$TIERS")?.outcome shouldBe TaskOutcome.SUCCESS
        fixture.read("build/tiers.txt") shouldBe ""
        val rows = fixture.read("build/summary.md").lines().filter { it.startsWith("| ") && !it.startsWith("| -") }
        rows.map { it.substringAfter("| ").substringBefore(" ") } shouldBe listOf("Scope", "Whole", "High")
        rows[1] shouldContain "91.5 % (183/200)"
        rows[1] shouldContain "85.0 % (170/200)"
        rows[2] shouldContain "98.0 % (98/100)"
        rows[2] shouldContain "95.0 % (95/100)"
    }

    @Test
    fun `the summary table is aligned the way Prettier formats a table`() {
        fixture.file(REPORT, report(Clazz(SLICE, lines = 98 to 2, branches = 95 to 5)))

        fixture.run(SUMMARY)

        val table = fixture.read("build/summary.md").lines().filter { it.isNotEmpty() }
        table.map { it.length }.distinct().size shouldBe 1
        table[1] shouldContain "| ---"
        table[1] shouldContain "-: |"
    }

    @Test
    fun `a high tier at 94 percent of its lines fails and names the tier and the bound`() {
        fixture.file(
            REPORT,
            report(
                Clazz(SLICE, lines = 94 to 6, branches = 95 to 5),
                Clazz(OTHER, lines = 100 to 0, branches = 100 to 0),
            ),
        )

        val result = fixture.runAndFail(TIERS)

        result.task(":$TIERS")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "High tier: line coverage 94.0 % is below the bound of 95 %"
        result.output shouldNotContain "Whole backend:"
    }

    @Test
    fun `a high tier below its branch bound fails and names the unit`() {
        fixture.file(REPORT, report(Clazz(SLICE, lines = 99 to 1, branches = 89 to 11)))

        val result = fixture.runAndFail(TIERS)

        result.output shouldContain "High tier: branch coverage 89.0 % is below the bound of 90 %"
    }

    @Test
    fun `a whole backend below its bound fails even when the high tier holds`() {
        fixture.file(
            REPORT,
            report(
                Clazz(SLICE, lines = 100 to 0, branches = 100 to 0),
                Clazz(OTHER, lines = 50 to 50, branches = 50 to 50),
            ),
        )

        val result = fixture.runAndFail(TIERS)

        result.output shouldContain "Whole backend: line coverage 75.0 % is below the bound of 80 %"
        result.output shouldNotContain "branch coverage"
    }

    @Test
    fun `a report with no executed line of the high tier fails instead of passing vacuously`() {
        fixture.file(REPORT, report(Clazz(OTHER, lines = 90 to 10, branches = 90 to 10)))

        val result = fixture.runAndFail(TIERS)

        result.output shouldContain "High tier: the report has no executed line"
    }

    @Test
    fun `an empty report fails for the whole backend too`() {
        fixture.file(REPORT, report())

        val result = fixture.runAndFail(TIERS)

        result.output shouldContain "Whole backend: the report has no executed line"
        result.output shouldContain "High tier: the report has no executed line"
    }

    @Test
    fun `a report that declares a DOCTYPE is rejected`() {
        // Every class meets every bound, so only the DOCTYPE can fail the check.
        fixture.file(
            REPORT,
            """
            <!DOCTYPE report [<!ENTITY secret SYSTEM "file:///etc/hosts">]>

            """
                .trimIndent() +
                report(
                    Clazz(SLICE, lines = 98 to 2, branches = 95 to 5),
                    Clazz(OTHER, lines = 85 to 15, branches = 75 to 25),
                ),
        )

        val result = fixture.runAndFail(TIERS)

        result.task(":$TIERS")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "declares a DOCTYPE"
    }

    @Test
    fun `a class that matches a tier pattern and an exclusion counts toward neither scope`() {
        // The fixture class is in a slice package, so a tier pattern matches it, and in a fixtures package, so an
        // exclusion matches it. Counted, its 100 missed lines would pull the high tier far below its bound.
        fixture.file(
            REPORT,
            report(
                Clazz(SLICE, lines = 99 to 1, branches = 95 to 5),
                Clazz(EXCLUDED_SLICE, lines = 0 to 100, branches = 0 to 50),
            ),
        )

        val result = fixture.run(TIERS, SUMMARY)

        result.task(":$TIERS")?.outcome shouldBe TaskOutcome.SUCCESS
        val table = fixture.read("build/summary.md")
        table shouldContain "99.0 % (99/100)"
        table shouldNotContain "(99/200)"
    }

    @Test
    fun `the convention registers the aggregated tasks and runs the tier check in check`() {
        val result = fixture.run("tasks", "--all")

        result.output shouldContain "checkCoverageTiers"
        result.output shouldContain "coverageSummary"
        fixture.run("check", "--dry-run").output shouldContain ":checkCoverageTiers SKIPPED"
    }

    /** One class of a fixture report with its covered and missed line and branch counts, as `covered to missed`. */
    private data class Clazz(val name: String, val lines: Pair<Int, Int>, val branches: Pair<Int, Int>)

    private fun report(vararg classes: Clazz): String =
        classes.joinToString(
            separator = "\n",
            prefix =
                """
                <report name="fixture">

                """
                    .trimIndent(),
            postfix = "\n</report>\n",
        ) { clazz ->
            """
            <package name="${clazz.name.substringBeforeLast('/')}">
            <class name="${clazz.name}" sourcefilename="Fixture.kt">
            <counter type="LINE" missed="${clazz.lines.second}" covered="${clazz.lines.first}"/>
            <counter type="BRANCH" missed="${clazz.branches.second}" covered="${clazz.branches.first}"/>
            </class>
            </package>
            """
                .trimIndent()
        }

    private companion object {
        const val REPORT = "report.xml"
        const val TIERS = "tiers"
        const val SUMMARY = "summary"
        const val SLICE = "io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice"
        const val OTHER = "io/github/aanbrn/courses/serialization/CoursesJsonModule"
        const val EXCLUDED_SLICE = "io/github/aanbrn/courses/command/slice/fixtures/SliceFixture"
    }
}
