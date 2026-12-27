// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves `remindUpstreamRemoval` runs with every check of the records and names each record that is fixed upstream
 * while its workaround remains.
 */
class RemindUpstreamRemovalFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `every run names a record that is fixed upstream while its workaround remains`() {
        val fixture = GradleFixture.governance(projectDir)
        fixture.file("docs/upstream/0001-a.md", record("status" to "fixed-upstream"))
        fixture.file("docs/upstream/0002-b.md", record("id" to "\"UP-0002\"", title = "UP-0002: B"))
        fixture.file(
            "docs/upstream/0003-c.md",
            record("id" to "\"UP-0003\"", "status" to "fixed-upstream", workaround = "false", title = "UP-0003: C"),
        )
        fixture.file("src/A.kt", "// UPSTREAM: UP-0001 workaround\n// UPSTREAM: UP-0002 workaround\n")
        fixture.run("checkUpstreamRecords")

        val second = fixture.run("checkUpstreamRecords")

        second.task(":checkUpstreamRecords")?.outcome shouldBe TaskOutcome.UP_TO_DATE
        second.output shouldContain
            "UP-0001 is fixed upstream, but its workaround is still in the code. " +
                "Remove it when the Removal criteria in docs/upstream/0001-a.md hold."
        second.output shouldNotContain "UP-0002 is fixed"
        second.output shouldNotContain "UP-0003 is fixed"
    }

    @Test
    fun `a record or a marker in another format fails the run instead of dropping its reminder`() {
        failsOnAnotherFormat("remindUpstreamRemoval", projectDir)
    }
}
