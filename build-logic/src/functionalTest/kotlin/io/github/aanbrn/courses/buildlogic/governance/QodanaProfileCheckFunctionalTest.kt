// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.string.shouldContain
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Proves `checkQodanaProfile` pins the committed Qodana profile and entry-point list to the ADR-0018 policy. */
class QodanaProfileCheckFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private val fixture by lazy { GradleFixture.governance(projectDir) }

    private val profile = ".qodana/profiles/courses.xml"
    private val entryPoints = ".qodana/entry-points.xml"

    /** Copies the two committed files into the fixture, so each test mutates the real files. */
    private fun committedFiles() {
        fixture.copyFromRepo(profile)
        fixture.copyFromRepo(entryPoints)
    }

    private fun mutate(path: String, from: String, to: String) {
        val current = fixture.read(path)
        check(current.contains(from)) { "$path does not contain the text to replace: $from" }
        fixture.file(path, current.replace(from, to))
    }

    private fun failureOutput(): String = fixture.runAndFail("checkQodanaProfile").output

    @Test
    fun `the committed files pass`() {
        committedFiles()

        fixture.run("checkQodanaProfile").task(":checkQodanaProfile")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `an extra inspection tool fails and names the tool`() {
        committedFiles()
        mutate(
            profile,
            "</profile>",
            "<inspection_tool class=\"UnusedSymbol\" enabled=\"false\" level=\"WARNING\" " +
                "enabled_by_default=\"false\" />\n</profile>",
        )

        failureOutput() shouldContain "UnusedSymbol"
    }

    @Test
    fun `a changed option value fails and names the tool and the option`() {
        committedFiles()
        mutate(profile, "name=\"runVisitors\" value=\"true\"", "name=\"runVisitors\" value=\"false\"")

        failureOutput() shouldContain "Annotator.runVisitors"
    }

    @Test
    fun `a missing option fails and names the tool and the option`() {
        committedFiles()
        mutate(profile, "    <option name=\"runVisitors\" value=\"true\" />\n", "")

        failureOutput() shouldContain "Annotator.runVisitors"
    }

    @Test
    fun `an extra option fails and names the tool and the option`() {
        committedFiles()
        mutate(
            profile,
            "name=\"runVisitors\" value=\"true\" />",
            "name=\"runVisitors\" value=\"true\" />\n<option name=\"extra\" value=\"true\" />",
        )

        failureOutput() shouldContain "Annotator.extra"
    }

    @Test
    fun `a changed level fails and names the tool and the attribute`() {
        committedFiles()
        mutate(
            profile,
            "class=\"Annotator\" enabled=\"true\" level=\"ERROR\"",
            "class=\"Annotator\" enabled=\"true\" level=\"WEAK WARNING\"",
        )

        val output = failureOutput()

        output shouldContain "Annotator"
        output shouldContain "level"
    }

    @Test
    fun `a disabled tool fails and names the tool and the attribute`() {
        committedFiles()
        mutate(profile, "class=\"Annotator\" enabled=\"true\"", "class=\"Annotator\" enabled=\"false\"")

        val output = failureOutput()

        output shouldContain "Annotator"
        output shouldContain "enabled"
    }

    @Test
    fun `a tool that is not enabled by default fails and names the attribute`() {
        committedFiles()
        mutate(
            profile,
            "level=\"ERROR\" enabled_by_default=\"true\"",
            "level=\"ERROR\" enabled_by_default=\"false\"",
        )

        failureOutput() shouldContain "enabled_by_default"
    }

    @Test
    fun `a changed profile name fails`() {
        committedFiles()
        mutate(profile, "value=\"courses\"", "value=\"other\"")

        failureOutput() shouldContain "other"
    }

    @Test
    fun `an unknown root element fails`() {
        committedFiles()
        fixture.file(profile, "<component name=\"InspectionProjectProfileManager\" />\n")

        failureOutput() shouldContain "root element"
    }

    @Test
    fun `an added entry point fails and names the annotation`() {
        committedFiles()
        mutate(
            entryPoints,
            "<list size=\"2\">",
            "<list size=\"3\">\n<item index=\"2\" class=\"java.lang.String\" " +
                "itemvalue=\"org.springframework.stereotype.Component\" />",
        )

        failureOutput() shouldContain "org.springframework.stereotype.Component"
    }

    @Test
    fun `an Axon entry point fails and says the plugin covers Axon`() {
        committedFiles()
        val handler = "org.axonframework.messaging.commandhandling.annotation.CommandHandler"
        mutate(
            entryPoints,
            "<list size=\"2\">",
            "<list size=\"3\">\n<item index=\"2\" class=\"java.lang.String\" itemvalue=\"$handler\" />",
        )

        val output = failureOutput()

        output shouldContain handler
        output shouldContain "plugin"
    }

    @Test
    fun `a removed entry point fails and names the annotation`() {
        committedFiles()
        mutate(
            entryPoints,
            "<item index=\"1\" class=\"java.lang.String\" " +
                "itemvalue=\"org.springframework.test.context.DynamicPropertySource\" />",
            "",
        )
        mutate(entryPoints, "<list size=\"2\">", "<list size=\"1\">")

        failureOutput() shouldContain "org.springframework.test.context.DynamicPropertySource"
    }

    @Test
    fun `a wildcard pattern fails and names the pattern`() {
        committedFiles()
        mutate(
            entryPoints,
            "itemvalue=\"org.springframework.context.annotation.Bean\"",
            "itemvalue=\"org.springframework.*\"",
        )

        failureOutput() shouldContain "org.springframework.*"
    }

    @Test
    fun `a size that differs from the item count fails`() {
        committedFiles()
        mutate(entryPoints, "<list size=\"2\">", "<list size=\"3\">")

        failureOutput() shouldContain "size"
    }

    @Test
    fun `a DOCTYPE declaration in the profile is rejected`() {
        committedFiles()
        fixture.file(
            profile,
            "<!DOCTYPE profile [<!ENTITY secret SYSTEM \"file:///etc/hosts\">]>\n" + fixture.read(profile),
        )

        failureOutput() shouldContain "DOCTYPE"
    }

    @Test
    fun `a DOCTYPE declaration in the entry points is rejected`() {
        committedFiles()
        fixture.file(
            entryPoints,
            "<!DOCTYPE project [<!ENTITY secret SYSTEM \"file:///etc/hosts\">]>\n" + fixture.read(entryPoints),
        )

        failureOutput() shouldContain "DOCTYPE"
    }

    @Test
    fun `a missing profile fails naming its path`() {
        fixture.copyFromRepo(entryPoints)

        failureOutput() shouldContain ".qodana/profiles/courses.xml is missing"
    }

    @Test
    fun `a missing entry-point list fails naming its path`() {
        fixture.copyFromRepo(profile)

        failureOutput() shouldContain ".qodana/entry-points.xml is missing"
    }

    @Test
    fun `a second run with unchanged inputs is up to date and a later mutation is still caught`() {
        committedFiles()
        fixture.run("checkQodanaProfile")

        val second = fixture.run("checkQodanaProfile").task(":checkQodanaProfile")?.outcome

        withClue("second run outcome") {
            listOf(TaskOutcome.UP_TO_DATE, TaskOutcome.FROM_CACHE) shouldContain second
        }
        mutate(profile, "name=\"runVisitors\" value=\"true\"", "name=\"runVisitors\" value=\"false\"")
        failureOutput() shouldContain "Annotator.runVisitors"
    }
}
