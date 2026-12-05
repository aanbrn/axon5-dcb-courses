// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

/**
 * [MarkdownTable] must render what Prettier would write, character for character, so that the format check of the
 * repository never rewrites a generated page and the drift check never sees a difference between the generated text and
 * the formatted file (RESEARCH Pitfall 8).
 *
 * The expectations were produced by running Prettier 3 with the `.prettierrc.yaml` of the repository over equivalent
 * hand-written tables.
 */
class MarkdownTableTest {
    @Test
    fun `columns of different widths are padded to their widest cell and the separator fills the width`() {
        val table =
            MarkdownTable.render(
                header = listOf("Code", "Command"),
                rows = listOf(listOf("`course-full`", "`SubscribeStudent`"), listOf("`a`", "`C`")),
            )

        table shouldBe
            listOf(
                    "| Code          | Command            |",
                    "| ------------- | ------------------ |",
                    "| `course-full` | `SubscribeStudent` |",
                    "| `a`           | `C`                |",
                )
                .joinToString("\n")
    }

    @Test
    fun `a column never gets a separator shorter than three dashes`() {
        val table = MarkdownTable.render(header = listOf("A"), rows = listOf(listOf("b")))

        table shouldBe listOf("| A   |", "| --- |", "| b   |").joinToString("\n")
    }

    @Test
    fun `backticks and break tags stay verbatim`() {
        val table =
            MarkdownTable.render(
                header = listOf("Code", "Tests"),
                rows = listOf(listOf("`x`", "`A: first`<br>`B: second`")),
            )

        table shouldBe
            listOf(
                    "| Code | Tests                     |",
                    "| ---- | ------------------------- |",
                    "| `x`  | `A: first`<br>`B: second` |",
                )
                .joinToString("\n")
    }

    @Test
    fun `text outside ASCII is padded by display width, wide characters counting twice`() {
        val table =
            MarkdownTable.render(
                header = listOf("Name", "Note"),
                rows = listOf(listOf("日本", "e"), listOf("Привет — мир", "ü")),
            )

        table shouldBe
            listOf(
                    "| Name         | Note |",
                    "| ------------ | ---- |",
                    "| 日本         | e    |",
                    "| Привет — мир | ü    |",
                )
                .joinToString("\n")
    }

    @Test
    fun `a pipe inside a cell is escaped so that it does not start a new column`() {
        val table = MarkdownTable.render(header = listOf("Rule"), rows = listOf(listOf("a|b")))

        table shouldContain "| a\\|b |"
    }

    @Test
    fun `a row with a different number of cells than the header is refused`() {
        shouldThrow<IllegalArgumentException> {
            MarkdownTable.render(header = listOf("A", "B"), rows = listOf(listOf("only one")))
        }
    }
}
