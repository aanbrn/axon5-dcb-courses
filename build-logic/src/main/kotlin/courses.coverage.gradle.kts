// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.coverage.CoverageSummary
import io.github.aanbrn.courses.buildlogic.coverage.CoverageTiers
import io.github.aanbrn.courses.buildlogic.coverage.CoverageTiersCheck
import kotlinx.kover.gradle.plugin.dsl.AggregationType
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

// Backend coverage (TEST-08, D-32). Applied to the root project, which merges the Kover reports of the backend modules
// (`kover(project(...))` in the root build script) over every suite of every module: `test`, `componentTest` and
// `integrationTest` all feed one report, as `courses.test-suites` instruments every `Test` task.
//
// What is measured. Two scopes, with bounds that live in `CoverageTiers` and only move up:
//   whole backend  every class of the report that is not excluded: at least 80 % of lines and 70 % of branches
//   high tier      the decision logic and the correctness mechanisms (command slices, decision capture, conflict
//                  retry, idempotency, the tag resolver and the valid-by-construction kernel types and IDs): at least
//                  95 % of lines and 90 % of branches
// A Kover verification rule carries no class filter of its own in Kover 0.9.11, so Kover's `koverVerify` enforces the
// whole backend and `checkCoverageTiers` enforces both scopes from the same XML report, which is how the high tier is
// enforced at all. Both read the bounds from `CoverageTiers` and both run in `check`.
//
// Exclusions are by package or class pattern only, listed with their reason in `CoverageTiers.EXCLUDED_CLASSES`, and
// that list is the only place they exist. In short: the Spring Boot entry point, the Spring and Axon wiring classes
// (proven by the component test that starts the context) and the test-fixture packages. No exclusion annotation exists,
// so code cannot opt itself out of the gate. Exclusions win over the tier patterns: a class matched by both is outside
// both scopes (`CoverageTiers.measure`).
//
// Thresholds only move up. A first measurement may justify a higher bound; a lower one needs a new decision, not an
// edit here. Coverage is never bought with tests that execute code without asserting its behaviour.

plugins {
    base
    id("org.jetbrains.kotlinx.kover")
}

val koverXml = layout.buildDirectory.file("reports/kover/report.xml")
val summaryFile = layout.buildDirectory.file("reports/kover/summary.md")
val tierFile = layout.buildDirectory.file("reports/kover/tier-check.txt")

kover {
    reports {
        filters { excludes { classes(CoverageTiers.EXCLUDED_CLASSES.keys) } }
        total {
            xml { xmlFile.set(koverXml) }
            html { htmlDir.set(layout.buildDirectory.dir("reports/kover/html")) }
            verify {
                rule("whole backend") {
                    bound {
                        minValue = CoverageTiers.ALL_LINE
                        coverageUnits = CoverageUnit.LINE
                        aggregationForGroup = AggregationType.COVERED_PERCENTAGE
                    }
                    bound {
                        minValue = CoverageTiers.ALL_BRANCH
                        coverageUnits = CoverageUnit.BRANCH
                        aggregationForGroup = AggregationType.COVERED_PERCENTAGE
                    }
                }
            }
        }
    }
}

val coverageSummary =
    tasks.register<CoverageSummary>("coverageSummary") {
        group = "verification"
        description = "Writes the backend and high-tier coverage table of the aggregated Kover report as Markdown."
        xmlReport.set(koverXml)
        summary.set(summaryFile)
        dependsOn(tasks.named("koverXmlReport"))
    }

val checkCoverageTiers =
    tasks.register<CoverageTiersCheck>("checkCoverageTiers") {
        group = "verification"
        description = "Fails when the high tier or the whole backend is below its coverage bounds in the Kover report."
        xmlReport.set(koverXml)
        report.set(tierFile)
        dependsOn(tasks.named("koverXmlReport"))
        // The whole-backend rule of Kover reports first, with the rule that failed, and this check adds the high tier.
        mustRunAfter(tasks.named("koverVerify"))
    }

tasks.named("check") { dependsOn(checkCoverageTiers) }
