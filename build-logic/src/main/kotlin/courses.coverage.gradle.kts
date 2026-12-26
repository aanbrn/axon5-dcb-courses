// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.coverage.CoverageSummary
import io.github.aanbrn.courses.buildlogic.coverage.CoverageTiers
import io.github.aanbrn.courses.buildlogic.coverage.CoverageTiersCheck
import kotlinx.kover.gradle.plugin.dsl.AggregationType
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

// Backend coverage (TEST-08, D-32). Applied to the root project, which merges the Kover reports of the backend modules
// (`kover(project(...))` in the root build script) over every test level (ADR-0010), as `courses.test-suites`
// instruments every `Test` task.
//
// `CoverageTiers` is the coverage policy: the two scopes, the whole backend and the high tier, with their bounds, class
// patterns and exclusions, and the rules for changing them. This plugin applies it. `koverVerify` enforces the whole
// backend and `checkCoverageTiers` enforces both scopes from the same XML report; both read the bounds from
// `CoverageTiers` and both run in `check`.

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
