// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue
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
 * A KDoc or block comment is no reason, and neither is a comment further away or an empty `//`. The rule reads the
 * source text through [KotlinCodeView], so an `@Suppress` that only appears in a comment or in a string, such as this
 * KDoc, is not a suppression and a `//` inside a string is not a comment. It covers every source set of the backend and
 * tooling modules.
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

    /** The 1-based line numbers of the `@Suppress` annotations of [source] that carry no reason comment. */
    private fun unexplainedSuppressions(source: String): List<Int> {
        val masked = KotlinCodeView.of(source)
        val lines = Lines(source, masked)
        return SUPPRESS.findAll(masked)
            .map { match -> match.range.first to closingOffset(masked, match.range.last) }
            .filterNot { (start, end) ->
                lines.hasReasonAfter(end) || lines.isReasonLine(lines.lineOf(start) - 1)
            }
            .map { (start, _) -> lines.lineOf(start) + 1 }
            .toList()
    }

    /** The offset of the closing parenthesis of the annotation that ends its name at [nameEnd], or of its name. */
    private fun closingOffset(masked: String, nameEnd: Int): Int {
        var position = nameEnd + 1
        while (position < masked.length && masked[position].isWhitespace()) position++
        if (position >= masked.length || masked[position] != '(') return nameEnd
        var depth = 0
        while (position < masked.length) {
            when (masked[position]) {
                '(' -> depth++
                ')' -> if (--depth == 0) return position
            }
            position++
        }
        return masked.length - 1
    }

    /**
     * The lines of a source text beside its masked view, in which every comment and literal content is blank.
     *
     * @property source the source text
     * @property masked the text with the same length and line breaks, where only code is left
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

    private companion object {
        /** The annotation `@Suppress`, with or without a use-site target such as `file:`. */
        val SUPPRESS = Regex("@(?:[a-z]+:)?(?:kotlin\\.)?Suppress\\b")
    }
}
