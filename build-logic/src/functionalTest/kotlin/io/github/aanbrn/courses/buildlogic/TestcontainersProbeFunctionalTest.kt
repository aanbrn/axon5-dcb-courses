// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import io.kotest.assertions.withClue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves with the real build script of `:doctor` what environment the task `testcontainersProbe` gives the probe. A
 * stand-in for the probe prints the variables, so the test needs no Docker engine.
 */
class TestcontainersProbeFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `the probe gets the pinned Ryuk image and the environment of its own run`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.copyFromRepo("tooling/doctor/build.gradle.kts")
        fixture.file(
            "tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt",
            """
            ${GradleFixture.HEADER}
            package io.github.aanbrn.courses.doctor

            /** Prints the variables that the task sets and inherits. */
            fun main() {
                println("ryuk=" + System.getenv("TESTCONTAINERS_RYUK_CONTAINER_IMAGE"))
                println("path=" + System.getenv("PATH"))
            }
            """
                .trimIndent() + "\n",
        )
        fixture.include(":tooling:doctor")

        val first = fixture.run(PROBE).output

        withClue(first) {
            first shouldContain Regex("ryuk=testcontainers/ryuk:.+@sha256:")
            first shouldNotContain "exported-later"
        }

        val path = listOf(System.getenv("PATH"), projectDir.resolve("exported-later")).joinToString(File.pathSeparator)
        val second = fixture.run(PROBE, path = path).output

        withClue(second) { second shouldContain "exported-later" }
    }

    private companion object {
        const val PROBE = ":tooling:doctor:testcontainersProbe"
    }
}
