// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * Every `@Suppress` explains itself (ROADMAP cross-cutting conventions, RESEARCH Pitfall 10): a suppression without a
 * reason is a silenced warning that nobody can judge later.
 *
 * A reason is a line comment in one of exactly two places:
 * - a `//` comment on the line where the annotation closes, after its closing parenthesis, for example
 *   `@Suppress("TooGenericExceptionCaught") // A failed append must never end the worker.`;
 * - a `//` comment line directly above the line that opens the annotation.
 *
 * A KDoc or block comment is no reason, and neither is a comment further away or an empty `//`. The rule finds the
 * annotations with [SuppressAnnotation], which reads the syntax tree of the compiler, so an array form such as
 * `@[Suppress(...)]` counts and an `@Suppress` that only appears in a comment or in a string, such as this KDoc, is not
 * a suppression. It tells a comment from the content of a string through [KotlinCodeView], so a `//` inside a string is
 * not a comment. It covers every source set of the backend and tooling modules.
 */
class SuppressReasonArchitectureTest {
    private val sourceFiles: List<KoFileDeclaration> =
        ArchitectureScopes.backend().files + ArchitectureScopes.tooling().files

    @Test
    fun `every Suppress annotation carries a reason comment`() {
        sourceFiles.assertTrue(strict = true) { file ->
            val unexplained = unexplainedSuppressions(file.text)
            unexplained.forEach { line ->
                addFailureReason(
                    "${file.name}.kt:$line: @Suppress has no reason comment on its closing line or above it",
                )
            }
            unexplained.isEmpty()
        }
    }

    @Test
    fun `an array form without a reason comment is reported with its line`() {
        val declaration =
            """
            val a = 1
            @[Suppress("A")]
            val x = 1
            """
                .trimIndent()
        val fileLevel =
            """
            @file:[Suppress("A")]
            """
                .trimIndent()

        unexplainedSuppressions(declaration) shouldBe listOf(2)
        unexplainedSuppressions(fileLevel) shouldBe listOf(1)
    }

    @Test
    fun `an array form with a reason comment after the group is accepted`() {
        val source =
            """
            @[Suppress("A")] // The reason.
            val x = 1
            """
                .trimIndent()

        unexplainedSuppressions(source).shouldBeEmpty()
    }

    /** The 1-based line numbers of the `@Suppress` annotations of [source] that carry no reason comment. */
    private fun unexplainedSuppressions(source: String): List<Int> {
        val lines = Lines(source, KotlinCodeView.of(source))
        return SuppressAnnotation.findIn(source)
            .filterNot { (val start, val end) ->
                lines.hasReasonAfter(end) || lines.isReasonLine(lines.lineOf(start) - 1)
            }
            .map { annotation -> annotation.line }
    }

    /**
     * The lines of a source text beside its masked view, which has the same length and line breaks as the source and in
     * which every comment and the content of every literal is blank, so only code is left.
     */
    private class Lines(private val source: String, private val masked: String) {
        private val starts: List<Int> = listOf(0) + source.indices.filter { source[it] == '\n' }.map { it + 1 }

        /** The 0-based line that holds [offset]. */
        fun lineOf(offset: Int): Int = starts.indexOfLast { it <= offset }

        /** Whether a `//` comment with text follows [offset] on its line. */
        fun hasReasonAfter(offset: Int): Boolean {
            val end = lineEnd(lineOf(offset))
            return (offset + 1 until end).any { index ->
                source.startsWith("//", index) &&
                    masked.substring(index, end).isBlank() &&
                    source.substring(index + 2, end).isNotBlank()
            }
        }

        /** Whether the 0-based [line] consists of a `//` comment with text and nothing else. */
        fun isReasonLine(line: Int): Boolean {
            if (line < 0) return false
            val text = source.substring(starts[line], lineEnd(line)).trim()
            return text.startsWith("//") &&
                text.removePrefix("//").isNotBlank() &&
                masked.substring(starts[line], lineEnd(line)).isBlank()
        }

        private fun lineEnd(line: Int): Int =
            (if (line + 1 < starts.size) starts[line + 1] - 1 else source.length).coerceAtLeast(starts[line])
    }
}
