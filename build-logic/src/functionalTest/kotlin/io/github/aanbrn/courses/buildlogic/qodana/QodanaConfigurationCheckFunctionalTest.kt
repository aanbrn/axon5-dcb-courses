// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.qodana

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves `checkQodanaConfiguration` pins the committed Qodana profile, entry-point list and `qodana.yaml` exclude list
 * to the ADR-0018 policy, and the build directories of the exclude list to the projects and included builds.
 */
class QodanaConfigurationCheckFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private val fixture by lazy { GradleFixture.governance(projectDir) }

    private val profile = ".qodana/profiles/courses.xml"
    private val entryPoints = ".qodana/entry-points.xml"
    private val config = "qodana.yaml"
    private val settings = "settings.gradle.kts"

    /** Copies the three committed files into the fixture, `qodana.yaml` with the exclude list of [copyConfig]. */
    private fun committedFiles() {
        fixture.copyFromRepo(profile)
        fixture.copyFromRepo(entryPoints)
        copyConfig()
    }

    /**
     * Copies the committed `qodana.yaml` with an exclude list of the fixture's own, because the list names the build
     * directories of the build that holds it, and the fixture starts with a root project only.
     */
    private fun copyConfig() {
        fixture.copyFromRepo(config)
        val excludes =
            listOf(
                    "exclude:",
                    "  - name: All",
                    "    paths:",
                    "      - build",
                    "      - .gradle",
                    "      - .kotlin",
                    "  - name: EditorConfigOptionRedundancy",
                    "    paths:",
                    "      - .editorconfig",
                )
                .joinToString("\n", postfix = "\n")
        fixture.file(config, fixture.read(config).substringBefore("exclude:\n") + excludes)
    }

    /** Adds [statements] to the end of the fixture's settings script. */
    private fun extendSettings(statements: String) {
        fixture.file(settings, fixture.read(settings) + statements.trimIndent())
    }

    private fun mutate(path: String, from: String, to: String) {
        val current = fixture.read(path)
        check(current.contains(from)) { "$path does not contain the text to replace: $from" }
        fixture.file(path, current.replace(from, to))
    }

    private fun failureOutput(): String = fixture.runAndFail("checkQodanaConfiguration").output

    @Test
    fun `the committed files pass`() {
        committedFiles()

        fixture.run("checkQodanaConfiguration").task(":checkQodanaConfiguration")?.outcome shouldBeIn
            GradleFixture.PASSED
    }

    @Test
    fun `an extra inspection tool fails and names the tool`() {
        committedFiles()
        mutate(
            profile,
            "</profile>",
            """
            <inspection_tool class="UnusedSymbol" enabled="false" level="WARNING" enabled_by_default="false" />
            </profile>
            """
                .trimIndent(),
        )

        failureOutput() shouldContain "UnusedSymbol"
    }

    @Test
    fun `a changed option value fails and names the tool and the option`() {
        committedFiles()
        mutate(profile, """name="runVisitors" value="true"""", """name="runVisitors" value="false"""")

        failureOutput() shouldContain "Annotator.runVisitors"
    }

    @Test
    fun `a missing option fails and names the tool and the option`() {
        committedFiles()
        mutate(profile, """    <option name="runVisitors" value="true" />""" + "\n", "")

        failureOutput() shouldContain "Annotator.runVisitors"
    }

    @Test
    fun `an extra option fails and names the tool and the option`() {
        committedFiles()
        mutate(
            profile,
            """name="runVisitors" value="true" />""",
            """
            name="runVisitors" value="true" />
            <option name="extra" value="true" />
            """
                .trimIndent(),
        )

        failureOutput() shouldContain "Annotator.extra"
    }

    @Test
    fun `a changed level fails and names the tool and the attribute`() {
        committedFiles()
        mutate(
            profile,
            """class="Annotator" enabled="true" level="ERROR"""",
            """class="Annotator" enabled="true" level="WEAK WARNING"""",
        )

        val output = failureOutput()

        output shouldContain "Annotator"
        output shouldContain "level"
    }

    @Test
    fun `switching off a tool the policy keeps on fails and names the tool and the attribute`() {
        committedFiles()
        mutate(profile, """class="Annotator" enabled="true"""", """class="Annotator" enabled="false"""")

        val output = failureOutput()

        output shouldContain "Annotator"
        output shouldContain "enabled"
    }

    @Test
    fun `switching LatestMinorVersion back on fails and names the tool and the attribute`() {
        committedFiles()
        mutate(
            profile,
            """class="LatestMinorVersion" enabled="false"""",
            """class="LatestMinorVersion" enabled="true"""",
        )

        val output = failureOutput()

        output shouldContain "LatestMinorVersion"
        output shouldContain "enabled"
    }

    @Test
    fun `LatestMinorVersion enabled by default fails and names the attribute`() {
        committedFiles()
        mutate(
            profile,
            """level="WARNING" enabled_by_default="false"""",
            """level="WARNING" enabled_by_default="true"""",
        )

        val output = failureOutput()

        output shouldContain "LatestMinorVersion"
        output shouldContain "enabled_by_default"
    }

    @Test
    fun `a removed LatestMinorVersion element fails and names the tool as missing`() {
        committedFiles()
        mutate(
            profile,
            """  <inspection_tool class="LatestMinorVersion" enabled="false" level="WARNING" """ +
                """enabled_by_default="false" />""" +
                "\n",
            "",
        )

        failureOutput() shouldContain "inspection tool `LatestMinorVersion` is missing"
    }

    @Test
    fun `a tool that is not enabled by default fails and names the attribute`() {
        committedFiles()
        mutate(
            profile,
            """level="ERROR" enabled_by_default="true"""",
            """level="ERROR" enabled_by_default="false"""",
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
        fixture.file(
            profile,
            """
            <component name="InspectionProjectProfileManager" />

            """
                .trimIndent(),
        )

        failureOutput() shouldContain "root element"
    }

    @Test
    fun `an added entry point fails and names the annotation`() {
        committedFiles()
        mutate(
            entryPoints,
            "<list size=\"2\">",
            """
            <list size="3">
            <item index="2" class="java.lang.String" itemvalue="org.springframework.stereotype.Component" />
            """
                .trimIndent(),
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
            """
                <list size="3">
                <item index="2" class="java.lang.String" itemvalue="$handler" />
                """
                .trimIndent(),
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
            """<item index="1" class="java.lang.String" """ +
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
            """
            <!DOCTYPE profile [<!ENTITY secret SYSTEM "file:///etc/hosts">]>

            """
                .trimIndent() + fixture.read(profile),
        )

        failureOutput() shouldContain "DOCTYPE"
    }

    @Test
    fun `a DOCTYPE declaration in the entry points is rejected`() {
        committedFiles()
        fixture.file(
            entryPoints,
            """
            <!DOCTYPE project [<!ENTITY secret SYSTEM "file:///etc/hosts">]>

            """
                .trimIndent() + fixture.read(entryPoints),
        )

        failureOutput() shouldContain "DOCTYPE"
    }

    @Test
    fun `a missing profile fails naming its path`() {
        fixture.copyFromRepo(entryPoints)
        copyConfig()

        failureOutput() shouldContain ".qodana/profiles/courses.xml is missing"
    }

    @Test
    fun `a missing entry-point list fails naming its path`() {
        fixture.copyFromRepo(profile)
        copyConfig()

        failureOutput() shouldContain ".qodana/entry-points.xml is missing"
    }

    @Test
    fun `a missing qodana yaml fails naming its path`() {
        fixture.copyFromRepo(profile)
        fixture.copyFromRepo(entryPoints)

        failureOutput() shouldContain "qodana.yaml is missing"
    }

    @Test
    fun `an exclude for a new inspection fails and names the inspection`() {
        committedFiles()
        mutate(
            config,
            "      - .editorconfig\n",
            listOf(
                    "      - .editorconfig",
                    "  - name: UnusedSymbol",
                    "    paths:",
                    "      - backend/command-service/src",
                )
                .joinToString("\n", postfix = "\n"),
        )

        failureOutput() shouldContain "UnusedSymbol"
    }

    @Test
    fun `a removed exclude fails and names the inspection as missing`() {
        committedFiles()
        val redundancyExclude =
            listOf("  - name: EditorConfigOptionRedundancy", "    paths:", "      - .editorconfig")
                .joinToString("\n", postfix = "\n")
        mutate(config, redundancyExclude, "")

        failureOutput() shouldContain "`EditorConfigOptionRedundancy` is missing"
    }

    @Test
    fun `an added excluded path fails and names the path`() {
        committedFiles()
        mutate(config, "      - .kotlin\n", "      - .kotlin\n      - backend/extra/build\n")

        failureOutput() shouldContain "backend/extra/build"
    }

    @Test
    fun `a removed excluded path fails and names the path as missing`() {
        committedFiles()
        mutate(config, "      - .gradle\n", "")

        failureOutput() shouldContain "exclude `All` must cover `.gradle`"
    }

    @Test
    fun `a new project fails until qodana yaml lists its build directory`() {
        committedFiles()
        fixture.file("backend/orders/build.gradle.kts", GradleFixture.HEADER + "\n")
        extendSettings(
            """
            include(":order-service")

            project(":order-service").projectDir = file("backend/orders")

            """,
        )

        failureOutput() shouldContain "exclude `All` must cover `backend/orders/build`"

        mutate(config, "      - build\n", "      - build\n      - backend/orders/build\n")
        fixture.run("checkQodanaConfiguration").task(":checkQodanaConfiguration")?.outcome shouldBeIn
            GradleFixture.PASSED
    }

    @Test
    fun `a new included build fails until qodana yaml lists its build and cache directories`() {
        committedFiles()
        fixture.file("tools/settings.gradle.kts", GradleFixture.HEADER + "\n")
        extendSettings(
            """
            includeBuild("tools")

            """,
        )

        val output = failureOutput()

        output shouldContain "exclude `All` must cover `tools/build`"
        output shouldContain "exclude `All` must cover `tools/.gradle`"
        output shouldContain "exclude `All` must cover `tools/.kotlin`"

        val listed = listOf("build", "tools/build", "tools/.gradle", "tools/.kotlin")
        mutate(config, "      - build\n", listed.joinToString("") { "      - $it\n" })
        fixture.run("checkQodanaConfiguration").task(":checkQodanaConfiguration")?.outcome shouldBeIn
            GradleFixture.PASSED
    }

    @Test
    fun `a glob path fails and says that only directory prefixes work`() {
        committedFiles()
        mutate(config, "      - .kotlin\n", "      - .kotlin\n      - backend/**/build\n")

        val output = failureOutput()

        output shouldContain "glob"
        output shouldContain "directory prefixes"
    }

    @Test
    fun `an exclude without paths fails and says it excludes the inspection everywhere`() {
        committedFiles()
        mutate(config, "    paths:\n      - .editorconfig\n", "")

        failureOutput() shouldContain "whole project"
    }

    @Test
    fun `a duplicate exclude name fails and names the inspection`() {
        committedFiles()
        mutate(
            config,
            "      - .editorconfig\n",
            listOf(
                    "      - .editorconfig",
                    "  - name: EditorConfigOptionRedundancy",
                    "    paths:",
                    "      - .editorconfig",
                )
                .joinToString("\n", postfix = "\n"),
        )

        failureOutput() shouldContain "`EditorConfigOptionRedundancy` is declared more than once"
    }

    @Test
    fun `a YAML anchor fails naming the line and never echoing the text`() {
        committedFiles()
        mutate(config, "    paths:\n      - .editorconfig\n", "    paths: &secretAnchor\n      - .editorconfig\n")

        val output = failureOutput()

        output shouldMatch Regex("(?s).*qodana\\.yaml:\\d+: unsupported form.*")
        output shouldNotContain "secretAnchor"
    }

    @Test
    fun `a flow list fails naming the line and never echoing the text`() {
        committedFiles()
        mutate(config, "    paths:\n      - .editorconfig\n", "    paths: [secretPath]\n")

        val output = failureOutput()

        output shouldMatch Regex("(?s).*qodana\\.yaml:\\d+: unsupported form.*")
        output shouldNotContain "secretPath"
    }

    @Test
    fun `a second run with unchanged inputs is up to date and a later mutation is still caught`() {
        committedFiles()
        fixture.run("checkQodanaConfiguration")

        val second = fixture.run("checkQodanaConfiguration").task(":checkQodanaConfiguration")?.outcome

        withClue("second run outcome") {
            listOf(TaskOutcome.UP_TO_DATE, TaskOutcome.FROM_CACHE) shouldContain second
        }
        mutate(profile, """name="runVisitors" value="true"""", """name="runVisitors" value="false"""")
        failureOutput() shouldContain "Annotator.runVisitors"
    }
}
