// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.testfixtures

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Proves the rule of ADR-0058 that test fixtures are consumed only by tests, through `checkTestFixtures`. */
class TestFixturesCheckFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `the test configurations consume test fixtures freely and an unchanged rerun is up to date`() {
        val fixture = GradleFixture.testSuites(projectDir)
        fixture.include(":allowed")
        fixture.file(
            "allowed/build.gradle.kts",
            """
            ${GradleFixture.HEADER}
            plugins {
                id("courses.test-suites")
                `java-test-fixtures`
            }

            dependencies {
                implementation(project(":lib"))
                testImplementation(testFixtures(project(":lib")))
                componentTestImplementation(testFixtures(project(":lib")))
                integrationTestImplementation(testFixtures(project(":lib")))
                testFixturesImplementation(testFixtures(project(":lib")))
            }
            """
                .trimIndent() + "\n",
        )
        fixture.file("allowed/src/main/kotlin/allowed/Main.kt", documentedClass("Main"))
        fixture.file("allowed/src/testFixtures/kotlin/allowed/Helper.kt", documentedClass("Helper"))

        val first = fixture.run(":lib:checkTestFixtures", ":allowed:checkTestFixtures")
        val second = fixture.run(":lib:checkTestFixtures", ":allowed:checkTestFixtures")

        withClue(first.output) {
            first.task(":lib:checkTestFixtures")?.outcome shouldBeIn GradleFixture.PASSED
            first.task(":allowed:checkTestFixtures")?.outcome shouldBeIn GradleFixture.PASSED
        }
        withClue(second.output) {
            second.task(":lib:checkTestFixtures")?.outcome shouldBeIn UNCHANGED
            second.task(":allowed:checkTestFixtures")?.outcome shouldBeIn UNCHANGED
        }
    }

    @Test
    fun `every production spelling fails naming the classpath, the edge and the capability`() {
        val fixture = GradleFixture.testSuites(projectDir)
        val consumers =
            mapOf(
                "via-implementation" to "implementation(testFixtures(project(\":lib\")))",
                "via-api" to "api(testFixtures(project(\":lib\")))",
                "via-compile-only" to "compileOnly(testFixtures(project(\":lib\")))",
                "via-runtime-only" to "runtimeOnly(testFixtures(project(\":lib\")))",
                "via-capability" to
                    """
                    implementation(project(":lib")) {
                        capabilities { requireCapability("fixture:lib-test-fixtures") }
                    }
                    """
                        .trimIndent(),
                "transitive" to "implementation(project(\":via-api\"))",
            )
        consumers.forEach { (name, declaration) ->
            fixture.include(":$name")
            fixture.file("$name/build.gradle.kts", consumerScript(declaration))
        }

        val result = fixture.runAndFail("checkTestFixtures", "--continue")

        withClue(result.output) {
            result.task(":lib:checkTestFixtures")?.outcome shouldBe TaskOutcome.SUCCESS
            consumers.keys.forEach { name ->
                result.task(":$name:checkTestFixtures")?.outcome shouldBe TaskOutcome.FAILED
            }
            result.output shouldContain "compileClasspath: project ':via-implementation' -> project ':lib' ("
            result.output shouldContain "compileClasspath: project ':via-compile-only' -> project ':lib' ("
            result.output shouldContain "runtimeClasspath: project ':via-runtime-only' -> project ':lib' ("
            result.output shouldContain "project ':via-capability' -> project ':lib' ("
            result.output shouldContain "lib-test-fixtures)"
            result.output shouldContain "test fixtures problem(s) in :transitive"
        }
    }

    @Test
    fun `test fixtures without any main code fail`() {
        val fixture = GradleFixture.testSuites(projectDir)
        check(projectDir.resolve("lib/src/main").toFile().deleteRecursively()) { "lib/src/main was not deleted" }

        val result = fixture.runAndFail(":lib:checkTestFixtures")

        withClue(result.output) {
            result.output shouldContain ":lib: testFixtures holds code but main holds none"
            result.output shouldContain "See docs/adr/0058-test-fixtures-hold-only-test-helpers.md."
        }
    }

    private fun consumerScript(declaration: String): String =
        """
        ${GradleFixture.HEADER}
        plugins { id("courses.test-suites") }

        dependencies {
            ${declaration.replace("\n", "\n    ")}
        }
        """
            .trimIndent() + "\n"

    private fun documentedClass(className: String): String =
        """
        ${GradleFixture.HEADER}
        package allowed

        /** A documented public class. */
        class $className
        """
            .trimIndent() + "\n"

    private companion object {
        val UNCHANGED = setOf(TaskOutcome.UP_TO_DATE, TaskOutcome.FROM_CACHE)
    }
}
