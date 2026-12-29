// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Files
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves `checkClaudeGovernanceSettings` keeps the Claude Code ask rules in `.claude/settings.json` in sync with the
 * governed paths: one `Edit(/<path>)` rule per path, plus `Bash(*config-set*)`. Every fixture also registers the
 * governance hooks, which `ClaudeSettingsGovernanceCheckHooksFunctionalTest` covers.
 */
class ClaudeSettingsGovernanceCheckFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private fun fixture(
        settings: String = settings(*EXPECTED.toTypedArray()),
        paths: String = GOVERNED,
    ): GradleFixture =
        GradleFixture.governance(projectDir).apply {
            writeSettingsAndPaths(settings, paths)
            writeHookScripts()
        }

    @Test
    fun `settings with an edit rule for every governed path and the config-set rule pass`() {
        val result = fixture().run(TASK)

        result.task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `a governed path without a rule fails naming the missing rule`() {
        val without = settings(*(EXPECTED - "Edit(/mise.lock)").toTypedArray())

        val output = fixture(without).runAndFail(TASK).output

        output shouldContain "missing: Edit(/mise.lock)"
        output shouldNotContain "duplicated:"
    }

    @Test
    fun `a missing config-set rule fails naming it`() {
        val without = settings(*(EXPECTED - CONFIG_SET).toTypedArray())

        val output = fixture(without).runAndFail(TASK).output

        output shouldContain "missing: $CONFIG_SET"
    }

    @Test
    fun `a duplicated rule fails naming the duplicate`() {
        val duplicated = settings(*(EXPECTED + "Edit(/.mcp.json)").toTypedArray())

        val output = fixture(duplicated).runAndFail(TASK).output

        output shouldContain "duplicated: Edit(/.mcp.json)"
        output shouldNotContain "missing:"
    }

    @Test
    fun `the order of the rules does not matter`() {
        val reversed = settings(*EXPECTED.reversed().toTypedArray())

        val result = fixture(reversed).run(TASK)

        result.task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `additional ask rules and other permission lists are allowed`() {
        val permissions =
            mapOf("ask" to EXPECTED + "Bash(rm *)", "allow" to listOf("Bash(ls)"), "deny" to listOf("Read(/.env)"))
        val extended = json(mapOf("permissions" to permissions, "hooks" to hooksSetting()))

        val result = fixture(extended).run(TASK)

        result.task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `a governed path added to the list without a rule fails`() {
        val extended = GOVERNED + "docs/adr/**\n"

        val output = fixture(paths = extended).runAndFail(TASK).output

        output shouldContain "missing: Edit(/docs/adr/**)"
    }

    @Test
    fun `blank lines and surrounding whitespace in the governed paths are ignored`() {
        val leadingPadding = listOf("", "  .mcp.json  ", "", "").joinToString("\n")
        val padded = leadingPadding + GOVERNED.replace(".mcp.json\n", "") + "\n\n"

        val result = fixture(paths = padded).run(TASK)

        result.task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `a governed path listed twice expects one rule`() {
        val twice = "$GOVERNED  mise.lock\n"

        fixture(paths = twice).run(TASK).task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED

        val duplicated = settings(*(EXPECTED + "Edit(/mise.lock)").toTypedArray())
        fixture(duplicated, twice).runAndFail(TASK).output shouldContain "duplicated: Edit(/mise.lock)"
    }

    @Test
    fun `a library that gives no answer fails instead of governing nothing`() {
        val fixture = fixture()
        val library = fixture.read(GOVERNED_PATHS_LIBRARY)
        fixture.run(TASK)

        mapOf(
                "" to "governed_globs: command not found",
                "governed_globs() { return 3; }" to "$GOVERNED_PATHS_LIBRARY gave no answer, exit value 3",
                "governed_globs() { :; }" to "$GOVERNED_PATHS_LIBRARY gave no answer, exit value 0",
                "governed_globs() { echo mise.toml; return 1; }" to
                    "$GOVERNED_PATHS_LIBRARY gave no answer, exit value 1",
                "$library\nunset -f first_governed_glob" to "hook script $EDIT_HOOK is not a governed path",
            )
            .forEach { (broken, problem) ->
                fixture.file(GOVERNED_PATHS_LIBRARY, "$broken\n")

                fixture.runAndFail(TASK).output shouldContain problem
            }
    }

    @Test
    fun `a matcher that answers nothing governs no path`() {
        val fixture =
            fixture(
                settings = settings(*(EXPECTED - HOOK_SCRIPTS_RULE).toTypedArray()),
                paths = GOVERNED.replace("$HOOK_SCRIPTS_ENTRY\n", ""),
            )
        val library = fixture.read(GOVERNED_PATHS_LIBRARY)
        fixture.file(GOVERNED_PATHS_LIBRARY, "$library\nfirst_governed_glob() { :; }\n")

        fixture.runAndFail(TASK).output shouldContain "hook script $EDIT_HOOK is not a governed path"
    }

    @Test
    fun `without bash, the library or the list the check fails`() {
        val fixture = fixture()

        fixture.runAndFailWithout("bash", TASK, "--rerun").output shouldContain "bash was not found on the PATH"

        listOf(GOVERNED_PATHS_LIBRARY, "governance/governed-paths.txt").forEach {
            Files.delete(projectDir.resolve(it))

            fixture.runAndFail(TASK).output shouldContain "$it' which doesn't exist"
        }
    }

    @Test
    fun `a second run with unchanged inputs is up to date and a drift is still reported`() {
        val fixture = fixture()
        fixture.run(TASK)

        val second = fixture.run(TASK).task(":$TASK")?.outcome

        withClue("second run outcome") {
            listOf(TaskOutcome.UP_TO_DATE, TaskOutcome.FROM_CACHE) shouldContain second
        }
        fixture.file(".claude/settings.json", settings(*(EXPECTED - CONFIG_SET).toTypedArray()))
        fixture.runAndFail(TASK).output shouldContain "missing: $CONFIG_SET"
    }

    private companion object {
        const val TASK = "checkClaudeGovernanceSettings"
        const val CONFIG_SET = CONFIG_SET_RULE

        val GOVERNED =
            """
            .planning/config.json
            .claude/settings.json
            .mcp.json
            .github/**
            mise.toml
            mise.lock
            scripts/governance/**
            """
                .trimIndent() + "\n"

        val EXPECTED =
            listOf(
                "Edit(/.planning/config.json)",
                "Edit(/.claude/settings.json)",
                "Edit(/.mcp.json)",
                "Edit(/.github/**)",
                "Edit(/mise.toml)",
                "Edit(/mise.lock)",
                HOOK_SCRIPTS_RULE,
                CONFIG_SET,
            )

        fun settings(vararg rules: String): String = claudeSettings(rules.toList())
    }
}
