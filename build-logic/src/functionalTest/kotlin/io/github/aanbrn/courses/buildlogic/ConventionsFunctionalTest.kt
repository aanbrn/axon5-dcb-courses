// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Proves the build conventions behave under the configuration cache and isolated projects. */
class ConventionsFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `a second run reuses the configuration cache`() {
        val fixture = GradleFixture.standard(projectDir)

        fixture.run(":lib:build").output shouldNotContain REUSING
        fixture.run(":lib:build").output shouldContain REUSING
    }

    @Test
    fun `editing the java-version file invalidates the configuration cache`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.run(":lib:build")

        fixture.file(".java-version", "25\n\n")
        val output = fixture.run(":lib:build").output

        output shouldNotContain REUSING
        output shouldContain ".java-version"
    }

    @Test
    fun `a java-version file that is not a numeric JDK major version fails the build with its text`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.file(".java-version", "temurin-25\n")

        val output = fixture.runAndFail(":lib:build").output

        output shouldContain ".java-version must hold a numeric JDK major version, but it holds 'temurin-25'"
    }

    @Test
    fun `a module without dependencies gets the platform on implementation exactly once`() {
        val fixture = GradleFixture.standard(projectDir)

        val output = fixture.run(":lib:dependencies", "--configuration", "implementation").output

        withClue(output) { PLATFORM.findAll(output).count() shouldBe 1 }
    }

    @Test
    fun `a module without dependencies gets the platform on testImplementation exactly once`() {
        val fixture = GradleFixture.standard(projectDir)

        val output = fixture.run(":lib:dependencies", "--configuration", "testImplementation").output

        withClue(output) { PLATFORM.findAll(output).count() shouldBe 1 }
    }

    @Test
    fun `a default fixture applies the conventions from the frozen plugin-under-test jar`() {
        // Gradle loads an injected jar from a copy in its transforms cache, so the fixture prints the SHA-256 of the
        // jar the applied plugin class came from, and the builds it includes, which must be none.
        val fixture = GradleFixture.standard(projectDir)
        fixture.file(
            "build.gradle.kts",
            """
            ${GradleFixture.HEADER}
            plugins { id("courses.formatting") }

            val codeSource =
                checkNotNull(plugins.findPlugin("courses.formatting")).javaClass.protectionDomain.codeSource
            val jar = java.nio.file.Files.readAllBytes(java.nio.file.Path.of(codeSource.location.toURI()))
            val digest = java.security.MessageDigest.getInstance("SHA-256").digest(jar)
            println("PLUGIN-SHA256 " + java.util.HexFormat.of().formatHex(digest))
            println("INCLUDED-BUILDS [" + gradle.includedBuilds.joinToString(" ") { it.name } + "]")
            """
                .trimIndent() + "\n",
        )
        val snapshot = checkNotNull(System.getProperty("pluginClasspath")).split(File.pathSeparator).first()

        val output = fixture.run("help", "--task", "verifyNodeVersion").output

        output shouldContain "verifyNodeVersion"
        output shouldContain "INCLUDED-BUILDS []"
        snapshot shouldEndWith "/plugin-under-test/build-logic.jar"
        output shouldContain "PLUGIN-SHA256 ${sha256(Path.of(snapshot))}"
    }

    private fun sha256(file: Path): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)))

    private companion object {
        const val REUSING = "Reusing configuration cache."
        // Gradle prints the dependency as `project platform` or `project :platform`.
        val PLATFORM = Regex("project :?platform")
    }
}
