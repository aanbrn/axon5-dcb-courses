// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome

/** The sections that every record needs, whatever its status. */
internal val SECTIONS =
    listOf(
        "Symptom",
        "Minimal reproduction",
        "Root cause",
        "Workaround",
        "Removal criteria",
        "How to verify removal",
    )

/** The section that a record past `open` needs in addition to [SECTIONS]; an `open` record may omit it. */
internal const val PRIOR_REPORTS = "Prior reports"

private val DEFAULTS: Map<String, String?> =
    linkedMapOf(
        "id" to "\"UP-0001\"",
        "product" to "\"axon\"",
        "product-version" to "\"5.4.2\"",
        "status" to "open",
        "workaround" to "true",
        "upstream" to "[]",
        "reported" to "null",
        "updated" to "\"2026-11-22\"",
    )

/**
 * A valid record whose front matter values are the raw YAML text of [changes] over the defaults; a null value drops the
 * key. The first line of the body is the title heading, and every section of [sections], by default the required ones
 * and Prior reports, has one line of text except [emptySection].
 */
internal fun record(
    vararg changes: Pair<String, String?>,
    title: String = "UP-0001: Capture hook",
    sections: List<String> = SECTIONS + PRIOR_REPORTS,
    workaround: String? = null,
    emptySection: String? = null,
): String {
    val values =
        (DEFAULTS + changes.toList() + listOfNotNull(workaround?.let { "workaround" to it })).filterValues {
            it != null
        }
    val front = values.entries.joinToString(separator = "\n") { "${it.key}: ${it.value}" }
    val body =
        sections.joinToString(separator = "\n") { name ->
            if (name == emptySection) "## $name\n"
            else
                """
                ## $name

                Text for $name.

                """
                    .trimIndent()
        }
    return listOf("---", front, "---", "", "# $title", "", body).joinToString("\n")
}

/** Proves that a changed front matter key, status or marker fails the check in a run of [task], before [task] runs. */
internal fun failsOnAnotherFormat(task: String, projectDir: Path) {
    val valid = record("status" to "fixed-upstream")
    val marker = "// UPSTREAM: UP-0001 workaround\n"
    listOf(
            Triple("another key", valid.replace("status:", "state:"), marker),
            Triple("another status", valid.replace("fixed-upstream", "fixed"), marker),
            Triple("another marker", valid, marker.replace("UPSTREAM:", "UPSTREAM")),
        )
        .forEach { (name, record, source) ->
            val fixture = GradleFixture.governance(projectDir)
            fixture.file("docs/upstream/0001-a.md", record)
            fixture.file("src/A.kt", source)

            withClue(name) {
                val result = fixture.runAndFail(task)
                result.task(":checkUpstreamRecords")?.outcome shouldBe TaskOutcome.FAILED
                result.task(":$task") shouldBe null
            }
        }
}
