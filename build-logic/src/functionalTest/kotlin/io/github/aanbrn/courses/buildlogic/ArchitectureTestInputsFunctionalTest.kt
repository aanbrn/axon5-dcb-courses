// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Path
import kotlin.io.path.invariantSeparatorsPathString
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves that the files which the architecture rules read outside their own module are inputs of the `architectureTest`
 * task, so that a cached green result never survives an edit that breaks a rule.
 *
 * Every run passes `--no-build-cache`, so that no result of an earlier build stands in for a run: the outcome says
 * whether Gradle considers the inputs of the task unchanged (up to date) or changed (executed).
 */
class ArchitectureTestInputsFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `editing a Kotlin source outside the module runs the architecture tests again`() {
        assertRunsAgainAfterEdit(
            path = "other/src/main/kotlin/other/Other.kt",
            before = "package other",
            after = "package other.edited",
        )
    }

    @Test
    fun `editing a data file outside the module runs the architecture tests again`() {
        assertRunsAgainAfterEdit(
            path = ".planning/REQUIREMENTS.md",
            before = "# Requirements",
            after = "# Edited requirements",
        )
    }

    @Test
    fun `editing a Kotlin script outside the module runs the architecture tests again`() {
        assertRunsAgainAfterEdit(path = "other/probe.gradle.kts", before = "// before", after = "// after")
    }

    @Test
    fun `the rules get the Kotlin scripts outside hidden, build and profiler directories`() {
        val fixture =
            fixtureWithArchitectureTest(
                """java.io.File("scripts.txt").writeText(System.getProperty("courses.kotlinScripts").orEmpty())""",
            )
        listOf("other", ".claude/worktrees/agent", ".hidden", "other/build", "gradle-user-home", "profile-out-2")
            .forEach { fixture.file("$it/probe.gradle.kts", "// probe") }

        fixture.architectureTest() shouldBe TaskOutcome.SUCCESS

        val root = projectDir.toRealPath()
        fixture
            .read("lib/scripts.txt")
            .split(File.pathSeparator)
            .filter { it.isNotEmpty() }
            .map { root.relativize(Path.of(it).toRealPath()).invariantSeparatorsPathString }
            .sorted() shouldBe
            listOf(
                "build.gradle.kts",
                "lib/build.gradle.kts",
                "other/probe.gradle.kts",
                "platform/build.gradle.kts",
                "settings.gradle.kts",
            )
    }

    private fun assertRunsAgainAfterEdit(path: String, before: String, after: String) {
        val fixture = fixtureWithArchitectureTest()
        fixture.file(path, before)
        withClue("the first run of the architecture tests, with $path in place") {
            fixture.architectureTest() shouldBe TaskOutcome.SUCCESS
        }
        withClue("a second run without an edit of $path") {
            fixture.architectureTest() shouldBe TaskOutcome.UP_TO_DATE
        }

        fixture.file(path, after)

        withClue("the run after an edit of $path, which must be an input of the task") {
            fixture.architectureTest() shouldBe TaskOutcome.SUCCESS
        }
    }

    private fun fixtureWithArchitectureTest(probe: String = "check(true)"): GradleFixture =
        GradleFixture.testSuites(projectDir).apply {
            file(
                "lib/build.gradle.kts",
                read("lib/build.gradle.kts")
                    .replace("id(\"courses.test-suites\")", "id(\"courses.architecture-tests\")"),
            )
            addTest("architectureTest", "InputsProbeTest", "the architecture suite runs", probe)
        }

    private fun GradleFixture.architectureTest(): TaskOutcome {
        val result = run(":lib:architectureTest", "--no-build-cache")
        return checkNotNull(result.task(":lib:architectureTest")) { "the build did not schedule :lib:architectureTest" }
            .outcome
    }
}
