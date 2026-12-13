// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import java.nio.file.Files
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

private const val GATE_REGION = "region DetektCompilerErrorGate"
private const val GATE_SOURCE =
    "src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt"
private const val BUILD_SCRIPT = "build.gradle.kts"

/** The packages that Gradle Kotlin scripts import by default and that the gate class uses. */
private val GRADLE_DEFAULT_IMPORT_PACKAGES = setOf("org.gradle.api", "org.gradle.api.logging", "org.gradle.api.tasks")

/**
 * The code of the region `DetektCompilerErrorGate` of [file], without blank lines and comments, trimmed.
 *
 * Fails with a message that names [file] when the region is missing, appears more than once or has no end.
 */
private fun gateRegion(file: Path): List<String> {
    val lines = Files.readAllLines(file)
    val starts = lines.indices.filter { lines[it].trim() == "// $GATE_REGION" }
    check(starts.size == 1) { "$file must hold exactly one line '// $GATE_REGION', but holds ${starts.size}." }
    val end = lines.indices.firstOrNull { it > starts.single() && lines[it].trim() == "// endregion" }
    checkNotNull(end) { "The region $GATE_REGION of $file has no '// endregion' line." }
    return lines
        .subList(starts.single() + 1, end)
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("//") && !it.startsWith("/*") && !it.startsWith("*") }
}

/** The text of [file] without the lines of its region `DetektCompilerErrorGate`. */
private fun textOutsideRegion(file: Path): String {
    val lines = Files.readAllLines(file)
    val start = lines.indexOfFirst { it.trim() == "// $GATE_REGION" }
    val end = lines.indexOfFirst { it.trim() == "// endregion" }
    return (lines.take(start) + lines.drop(end + 1)).joinToString("\n")
}

/** Proves each quality gate fails the build on a violation instead of passing silently. */
class QualityGatesFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `an undocumented public class fails detekt`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.file(
            "lib/src/main/kotlin/fixture/Undocumented.kt",
            """
                ${GradleFixture.HEADER}
                package fixture

                class Undocumented

                """
                .trimIndent(),
        )

        val result = fixture.runAndFail(":lib:detektMain")

        result.task(":lib:detektMain")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "UndocumentedPublicClass"
    }

    @Test
    fun `a compiler error in detekt's analysis fails detekt`() {
        val fixture = GradleFixture.standard(projectDir)
        // The directory is analysed by detekt only; the Kotlin compile never sees it, so the unresolved type below is
        // an error of detekt's analysis and no other task can fail first.
        fixture.file(
            "lib/build.gradle.kts",
            """
                ${GradleFixture.HEADER}
                plugins { id("courses.kotlin-library") }

                tasks.named<SourceTask>("detektMain") { source("src/detektOnly/kotlin") }

                """
                .trimIndent(),
        )
        fixture.file(
            "lib/src/detektOnly/kotlin/fixture/Unresolved.kt",
            """
                ${GradleFixture.HEADER}
                package fixture

                /** A value whose declared type exists nowhere. */
                internal val missing: MissingType? = null

                """
                .trimIndent(),
        )

        val result = fixture.runAndFail(":lib:detektMain")

        result.task(":lib:detektMain")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "detekt reported 1 compiler error in the analysis of :lib:detektMain"
    }

    @Test
    fun `build-logic's own detekt gate is the convention's gate`() {
        val buildLogic =
            Path.of(checkNotNull(System.getProperty("buildLogic")) { "System property 'buildLogic' is not set" })
        val original = buildLogic.resolve(GATE_SOURCE)
        val script = buildLogic.resolve(BUILD_SCRIPT)

        val originalRegion = gateRegion(original)
        val scriptRegion = gateRegion(script)

        withClue(
            "The region $GATE_REGION of $BUILD_SCRIPT differs from the one in $GATE_SOURCE; change both together.",
        ) {
            scriptRegion shouldBe originalRegion
        }
        withClue("$BUILD_SCRIPT must attach the gate to the detekt tasks of build-logic outside the region.") {
            textOutsideRegion(script) shouldContain "DetektCompilerErrorGate.attachTo("
        }
        // The copy has no imports of its own, so it may name only what a Gradle Kotlin script imports by default.
        val imports =
            Files.readAllLines(original).filter { it.startsWith("import ") }.map { it.removePrefix("import ") }
        withClue(
            "$GATE_SOURCE may import only default imports of Gradle Kotlin scripts, or the copy would not compile.",
        ) {
            imports.filterNot { it.substringBeforeLast('.') in GRADLE_DEFAULT_IMPORT_PACKAGES } shouldBe emptyList()
        }
    }

    @Test
    fun `a finding that only type resolution reports fails check`() {
        val fixture = GradleFixture.standard(projectDir)
        // A rule the plain detekt task cannot report, because it needs the type of the formatted receiver.
        fixture.file(
            "lib/src/main/kotlin/fixture/Padded.kt",
            """
                ${GradleFixture.HEADER}
                package fixture

                /**
                 * Formats [number] with four digits.
                 *
                 * @param number the number to format.
                 * @return the four-digit text.
                 */
                fun padded(number: Int): String = "%04d".format(number)

                """
                .trimIndent(),
        )

        val result = fixture.runAndFail(":lib:check")

        result.task(":lib:detektMain")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "ImplicitDefaultLocale"
    }

    @Test
    fun `the plain detekt task has no sources of its own`() {
        val fixture = GradleFixture.standard(projectDir)

        val result = fixture.run(":lib:detekt")

        result.task(":lib:detekt")?.outcome shouldBe TaskOutcome.NO_SOURCE
    }

    @Test
    fun `a KDoc link to a missing symbol fails Dokka`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.file(
            "lib/src/main/kotlin/fixture/Linked.kt",
            """
                ${GradleFixture.HEADER}
                package fixture


                """
                .trimIndent() + "/** Points at [MissingSymbol], which does not exist. */\nclass Linked\n",
        )

        val result = fixture.runAndFail(":lib:dokkaGeneratePublicationHtml")

        result.task(":lib:dokkaGeneratePublicationHtml")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "MissingSymbol"
    }

    @Test
    fun `an unformatted Kotlin file fails spotlessCheck and spotlessApply fixes it`() {
        val fixture = GradleFixture.standard(projectDir)
        // Normalises the scaffolding, so that the failure below is caused by the messy file only.
        fixture.run("spotlessApply")
        fixture.run("spotlessCheck")
        fixture.file(
            "lib/src/main/kotlin/fixture/Messy.kt",
            """
                ${GradleFixture.HEADER}
                package fixture


                """
                .trimIndent() + "/** A documented public class. */\nclass   Messy( val   name : String )\n",
        )

        val failed = fixture.runAndFail("spotlessCheck")
        failed.output shouldContain "Messy.kt"

        fixture.run("spotlessApply")
        fixture.run("spotlessCheck")
        fixture.read("lib/src/main/kotlin/fixture/Messy.kt") shouldContain "class Messy(val name: String)"
    }

    @Test
    fun `a Kotlin file without the SPDX header fails spotlessCheck and spotlessApply adds it`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.run("spotlessApply")
        fixture.run("spotlessCheck")
        fixture.file(
            "lib/src/main/kotlin/fixture/Headerless.kt",
            """
            package fixture

            /** A documented public class. */
            class Headerless

            """
                .trimIndent(),
        )

        val failed = fixture.runAndFail("spotlessCheck")
        failed.output shouldContain "Headerless.kt"

        fixture.run("spotlessApply")
        fixture.read("lib/src/main/kotlin/fixture/Headerless.kt") shouldStartWith GradleFixture.HEADER
    }
}
