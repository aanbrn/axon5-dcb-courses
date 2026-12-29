// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves `checkClaudeGovernanceSettings` rejects `.claude/settings.json` and governed path lists that are malformed or
 * empty instead of passing vacuously.
 */
class ClaudeSettingsGovernanceCheckInputShapeFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private fun fixture(settings: String, paths: String = GOVERNED): GradleFixture =
        GradleFixture.governance(projectDir).apply { writeSettingsAndPaths(settings, paths) }

    @Test
    fun `settings without permissions ask fail`() {
        val noPermissions = fixture("{}\n").runAndFail(TASK).output
        noPermissions shouldContain "permissions.ask is missing or empty"

        val noAsk = fixture("""{"permissions": {"allow": ["Bash(ls)"]}}""").runAndFail(TASK).output
        noAsk shouldContain "permissions.ask is missing or empty"
    }

    @Test
    fun `an empty ask array fails`() {
        val output = fixture(settings()).runAndFail(TASK).output

        output shouldContain "permissions.ask is missing or empty"
    }

    @Test
    fun `an ask value that is not a list fails`() {
        val output = fixture("""{"permissions": {"ask": "Edit(/mise.toml)"}}""").runAndFail(TASK).output

        output shouldContain "permissions.ask is not a list"
    }

    @Test
    fun `a rule that is not a string fails`() {
        val withNumber = settings(*EXPECTED).replace("]", ", 7]")

        val output = fixture(withNumber).runAndFail(TASK).output

        output shouldContain "permissions.ask contains a value that is not a string: 7"
    }

    @Test
    fun `an empty governed path list fails instead of passing vacuously`() {
        val output = fixture(settings(*EXPECTED), paths = "\n\n").runAndFail(TASK).output

        output shouldContain Regex("lists no governed path: .*governance/governed-paths.txt")
    }

    @Test
    fun `a malformed governed path list fails naming every line and the reason`() {
        val paths = listOf("mise.toml", "\u00a0.mcp.json", "mise\t.toml").joinToString("\n")

        val output = fixture(settings(*EXPECTED), paths).runAndFail(TASK).output

        val reason = "entry contains a character outside printable ASCII"
        output shouldContain
            Regex("governance/governed-paths.txt line 2: $reason\\s.*governance/governed-paths.txt line 3: $reason")
        output shouldNotContain "missing:"
    }

    @Test
    fun `settings that are not valid JSON fail`() {
        val output = fixture("{ not json").runAndFail(TASK).output

        output shouldContain "settings.json is not valid JSON"
    }

    private companion object {
        const val TASK = "checkClaudeGovernanceSettings"
        const val GOVERNED = ".mcp.json\nmise.toml\n"
        val EXPECTED = arrayOf("Edit(/.mcp.json)", "Edit(/mise.toml)", CONFIG_SET_RULE)

        /** Settings with the [rules] and without hooks: every case here fails on the shape of its input. */
        fun settings(vararg rules: String): String = claudeSettings(rules.toList(), hooks = null)
    }
}
