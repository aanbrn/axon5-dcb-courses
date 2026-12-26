// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves `exportUpstreamRecords` writes what the records that are not settled say, and nothing when the check of the
 * records fails.
 */
class ExportUpstreamRecordsFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `the export holds what a record says with the text of its removal criteria`() {
        val fixture = GradleFixture.governance(projectDir)
        val criteria =
            """
            A release with the fix.

            ```text
            ## no heading
            ```
            """
                .trimIndent()
        fixture.file(
            "docs/upstream/0001-a.md",
            record(workaround = "false").replace("Text for Removal criteria.", criteria),
        )

        fixture.run(TASK)

        fixture.read("build/reports/governance/upstream-records.json") shouldBe
            """
            [
                {
                    "id": "UP-0001",
                    "title": "Capture hook",
                    "product": "axon",
                    "status": "open",
                    "path": "docs/upstream/0001-a.md",
                    "removalCriteria": "A release with the fix.\n\n```text\n## no heading\n```"
                }
            ]

            """
                .trimIndent()
    }

    @Test
    fun `the export leaves out only the records with a settled status`() {
        val fixture = GradleFixture.governance(projectDir)
        val statuses = listOf("open", "reported", "fixed-upstream", "workaround-removed", "wont-fix")
        statuses.forEachIndexed { index, status ->
            val id = "UP-000${index + 1}"
            fixture.file(
                "docs/upstream/000${index + 1}-a.md",
                record(
                    "id" to "\"$id\"",
                    "status" to status,
                    "upstream" to "[\"https://example.com/1\"]",
                    "reported" to "\"2026-11-22\"",
                    workaround = "false",
                    title = "$id: A",
                ),
            )
        }

        fixture.run(TASK)

        val json = fixture.read("build/reports/governance/upstream-records.json")
        statuses.filter { "\"$it\"" in json } shouldBe listOf("open", "reported", "fixed-upstream")
    }

    @Test
    fun `a record or a marker in another format fails the export instead of missing from it`() {
        failsOnAnotherFormat(TASK, projectDir)
    }

    private companion object {
        const val TASK = "exportUpstreamRecords"
    }
}
