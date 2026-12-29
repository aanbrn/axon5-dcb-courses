// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.formatting

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves that the formatters wrap at the project's 120-column limit: a line of exactly 120 columns is kept, and a line
 * of 121 columns is wrapped. It covers ktfmt for Kotlin and KTS, Prettier for JSON, YAML and Markdown and taplo for
 * TOML, each with the configuration committed in this repository, and the copy of the limit in `.editorconfig`.
 */
class LineWidthFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `Kotlin and KTS lines of 120 columns are kept and lines of 121 columns are wrapped`() {
        val fixture = GradleFixture.standard(projectDir)
        val header =
            """
            ${GradleFixture.HEADER}
            package fixture

            /** A documented public class. */

            """
                .trimIndent()

        fixture.assertWidthBoundary(
            formats = listOf("Kotlin", "KotlinGradle"),
            kept =
                mapOf(
                    "lib/src/main/kotlin/fixture/Kept.kt" to
                        header + lineOfWidth("class Kept(val first: String, val ", ": String)", MAX_WIDTH) + "\n",
                    "data/KeptScript.kts" to
                        "${GradleFixture.HEADER}\n" +
                            lineOfWidth("""val kept = listOf("a", """", "\")", MAX_WIDTH) +
                            "\n",
                ),
            wrapped =
                mapOf(
                    "lib/src/main/kotlin/fixture/Wrapped.kt" to
                        header +
                            lineOfWidth(
                                "class Wrapped(val first: String, val ",
                                ": String)",
                                MAX_WIDTH + 1,
                            ) +
                            "\n",
                    "data/WrappedScript.kts" to
                        "${GradleFixture.HEADER}\n" +
                            lineOfWidth("""val wrapped = listOf("a", """", "\")", MAX_WIDTH + 1) +
                            "\n",
                ),
        )
    }

    @Test
    fun `JSON, YAML and Markdown lines of 120 columns are kept and lines of 121 columns are wrapped`() {
        fun json(width: Int) = lineOfWidth("""["a", """", "\"]", width) + "\n"
        fun yaml(width: Int) = lineOfWidth("items: [a, ", "]", width) + "\n"
        // Prettier keeps the line breaks of prose, so the width shows in a code block.
        fun markdown(width: Int) = "```json\n${json(width)}```\n"

        GradleFixture.standard(projectDir)
            .assertWidthBoundary(
                formats = listOf("Prettier"),
                kept =
                    mapOf(
                        "data/kept.json" to json(MAX_WIDTH),
                        "data/kept.yaml" to yaml(MAX_WIDTH),
                        "data/kept.md" to markdown(MAX_WIDTH),
                    ),
                wrapped =
                    mapOf(
                        "data/wrapped.json" to json(MAX_WIDTH + 1),
                        "data/wrapped.yaml" to yaml(MAX_WIDTH + 1),
                        "data/wrapped.md" to markdown(MAX_WIDTH + 1),
                    ),
            )
    }

    @Test
    fun `TOML lines of 120 columns are kept and lines of 121 columns are wrapped`() {
        GradleFixture.standard(projectDir)
            .assertWidthBoundary(
                formats = listOf("Toml"),
                kept = mapOf("data/kept.toml" to lineOfWidth("""items = ["a", """", "\"]", MAX_WIDTH) + "\n"),
                wrapped = mapOf("data/wrapped.toml" to lineOfWidth("""items = ["a", """", "\"]", MAX_WIDTH + 1) + "\n"),
            )
    }

    @Test
    fun `an editorconfig without exactly the project's line width fails the check and apply restores it`() {
        val fixture = GradleFixture.standard(projectDir)
        val committed = fixture.read(".editorconfig")
        val entry = "max_line_length = $MAX_WIDTH\n"
        committed shouldContain "\n[*]\n$entry"
        fixture.run("spotlessEditorConfigCheck")

        mapOf(
                "another value" to committed.replace(entry, "max_line_length = 100\n"),
                "no entry" to committed.replace(entry, ""),
                "an indented second entry" to committed + "  max_line_length = 100\n",
                "a second entry in capitals" to committed + "MAX_LINE_LENGTH=100\n",
                "a second entry with a colon" to committed + "max_line_length: 100\n",
            )
            .forEach { (drift, content) ->
                withClue(drift) {
                    fixture.file(".editorconfig", content)
                    fixture.runAndFail("spotlessEditorConfigCheck").output shouldContain ".editorconfig"
                    fixture.run("spotlessEditorConfigApply")
                    fixture.read(".editorconfig") shouldBe committed
                }
            }
    }
}

private const val MAX_WIDTH = 120

/** A line of exactly [width] characters: [prefix], then the letter `b` as padding, then [suffix]. */
private fun lineOfWidth(prefix: String, suffix: String, width: Int): String {
    val padding = width - prefix.length - suffix.length
    require(padding > 0) { "A width of $width leaves no room between '$prefix' and '$suffix'." }
    return (prefix + "b".repeat(padding) + suffix).also { it.length shouldBe width }
}

/**
 * Formats the fixture with the Spotless [formats] (for example `Kotlin`) and checks the width boundary: every [kept]
 * file (path to content) is untouched, and every [wrapped] file is reported, rewritten onto more lines of at most
 * [MAX_WIDTH] columns, and then passes the check.
 */
private fun GradleFixture.assertWidthBoundary(
    formats: List<String>,
    kept: Map<String, String>,
    wrapped: Map<String, String>,
) {
    val applyTasks = formats.map { "spotless${it}Apply" }.toTypedArray()
    val checkTasks = formats.map { "spotless${it}Check" }.toTypedArray()
    // Normalises the scaffolding, so that the failure below is caused by the width files only.
    run(*applyTasks)
    (kept + wrapped).forEach { (path, content) -> file(path, content) }

    val failed = runAndFail("--continue", *checkTasks)
    wrapped.keys.forEach { failed.output shouldContain it.substringAfterLast('/') }
    kept.keys.forEach { failed.output shouldNotContain it.substringAfterLast('/') }

    run(*applyTasks)

    kept.forEach { (path, content) -> read(path) shouldBe content }
    wrapped.forEach { (path, content) ->
        val formatted = read(path).lines()
        formatted.size shouldBeGreaterThan content.lines().size
        formatted.forEach { it.length shouldBeLessThanOrEqual MAX_WIDTH }
    }
    val passed = run(*checkTasks)
    checkTasks.forEach { passed.task(":$it")?.outcome shouldBeIn GradleFixture.PASSED }
}
