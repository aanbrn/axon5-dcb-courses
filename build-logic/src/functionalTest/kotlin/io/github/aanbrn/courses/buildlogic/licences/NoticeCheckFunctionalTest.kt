// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.licences

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Proves `checkNotice` keeps `NOTICE` mirroring every exception of the licence policy (CICD-09, D-31). */
class NoticeCheckFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private fun fixture(notice: String, vararg artifacts: String): GradleFixture =
        GradleFixture.governance(projectDir).apply {
            val exceptions =
                artifacts.joinToString(",") {
                    """{ "artifact": "$it", "license": "Vendor Terms", "reason": "Justified in the test." }"""
                }
            file("governance/dependency-licences.json", """{ "allowed": [], "exceptions": [$exceptions] }""")
            file("NOTICE", notice)
        }

    @Test
    fun `a NOTICE that names every exception artifact and the Axoniq terms passes`() {
        val notice = notice("`io.axoniq:connector`", "`io.axoniq.framework:server`")

        val result = fixture(notice, "io.axoniq:connector", "io.axoniq.framework:server").run(TASK)

        result.task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `an exception artifact missing from NOTICE fails naming it`() {
        val output =
            fixture(notice("`io.axoniq:connector`"), "io.axoniq:connector", "io.axoniq:other").runAndFail(TASK).output

        output shouldContain "missing from NOTICE: io.axoniq:other"
        output shouldNotContain "missing from NOTICE: io.axoniq:connector"
    }

    @Test
    fun `an artifact that only extends the name of an exception artifact does not count as a mention`() {
        val output = fixture(notice("`io.axoniq:connector-extra`"), "io.axoniq:connector").runAndFail(TASK).output

        output shouldContain "missing from NOTICE: io.axoniq:connector"
    }

    @Test
    fun `an artifact followed by sentence punctuation counts as a mention`() {
        val result = fixture(notice("The connector is `io.axoniq:connector`."), "io.axoniq:connector").run(TASK)

        result.task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `a NOTICE without the Axoniq terms URL fails even when no exception exists`() {
        val output = fixture("Third-party components\n").runAndFail(TASK).output

        output shouldContain "missing from NOTICE: $TERMS_URL"
    }

    @Test
    fun `a policy that breaks a rule of its format fails even when NOTICE names the artifact`() {
        val fixture = fixture(notice("`io.axoniq:connector`"))
        fixture.file(
            "governance/dependency-licences.json",
            """{ "allowed": [], "exceptions": [{ "artifact": "io.axoniq:connector", "license": "Vendor Terms" }] }""",
        )

        val output = fixture.runAndFail(TASK).output

        output shouldContain "exception 'io.axoniq:connector' needs a written reason"
    }

    @Test
    fun `every problem stands in the report and in the failure, which ends with the way to fix them`() {
        val fixture = fixture(notice("`io.axoniq:connector`"), "io.axoniq:one", "io.axoniq:two")

        val output = fixture.runAndFail(TASK).output

        fixture.read("build/reports/governance/notice.txt") shouldBe
            "missing from NOTICE: io.axoniq:one\nmissing from NOTICE: io.axoniq:two\n"
        output shouldContain
            listOf(
                    "NOTICE does not mirror governance/dependency-licences.json:",
                    "  missing from NOTICE: io.axoniq:one",
                    "  missing from NOTICE: io.axoniq:two",
                    "",
                    "List every exception artifact under the Axoniq Framework terms",
                )
                .joinToString("\n")
    }

    private fun notice(vararg mentions: String): String =
        """
            Third-party components

            Axoniq Framework terms: $TERMS_URL


            """
            .trimIndent() + mentions.joinToString("\n") + "\n"

    private companion object {
        const val TASK = "checkNotice"
        const val TERMS_URL = "https://www.axoniq.io/legal/terms-of-service"
    }
}
