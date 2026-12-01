// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

/**
 * One `@Suppress` annotation of a Kotlin source text, with its position and the string-literal ids of its arguments.
 *
 * The suppression rules share this parser. It finds annotations in the [KotlinCodeView] of the text, so an annotation
 * that only appears in a comment or in a string is not found. The annotation may carry a use-site target
 * (`@file:Suppress`) or the qualified name (`@kotlin.Suppress`). `SuppressWarnings`, which detekt also honours, is a
 * match only when [findIn] is asked for it.
 *
 * @property start the offset of the `@` in the source text
 * @property end the offset of the closing parenthesis of the argument list, or of the last character of the name when
 *   the annotation has no argument list
 * @property line the 1-based line of the `@`
 * @property ids the contents of the string-literal arguments, in source order and as written
 * @property name the annotation name as written, without the `@` and the use-site target: `Suppress`,
 *   `kotlin.Suppress`, `SuppressWarnings` or `java.lang.SuppressWarnings`
 */
data class SuppressAnnotation(
    val start: Int,
    val end: Int,
    val line: Int,
    val ids: List<String>,
    val name: String = "Suppress",
) {
    /** The search of a source text for `@Suppress` annotations. */
    companion object {
        /** The annotation name, with or without a use-site target such as `file:` and the `kotlin.` qualifier. */
        private val NAME = Regex("@(?:[a-z]+:)?(?<name>(?:kotlin\\.)?Suppress)\\b")

        /**
         * Like [NAME], and also `SuppressWarnings` with or without the `java.lang.` qualifier. The longer name is
         * listed before `Suppress`, and the word boundary keeps a still longer name out.
         */
        private val NAME_WITH_WARNINGS =
            Regex("@(?:[a-z]+:)?(?<name>kotlin\\.Suppress|java\\.lang\\.SuppressWarnings|SuppressWarnings|Suppress)\\b")

        /**
         * A literal in the masked view, which keeps only the delimiters of a literal: three quotes or one quote around
         * characters that are not quotes. The raw form is tried first, so an empty string is not read as the start of a
         * raw one.
         */
        private val LITERAL = Regex("\"\"\"[^\"]*\"\"\"|\"[^\"]*\"")

        private const val RAW_DELIMITER_LENGTH = 3

        /**
         * Finds the `@Suppress` annotations of [source], and the `@SuppressWarnings` annotations too when
         * [includeSuppressWarnings] is set.
         *
         * @param source the Kotlin source text
         * @param includeSuppressWarnings whether `@SuppressWarnings` and `@java.lang.SuppressWarnings` are found as
         *   well; off by default, which keeps the rules that name only `@Suppress` unchanged
         * @return the annotations in source order, each with the ids of its string-literal arguments
         */
        fun findIn(source: String, includeSuppressWarnings: Boolean = false): List<SuppressAnnotation> {
            val masked = KotlinCodeView.of(source)
            val pattern = if (includeSuppressWarnings) NAME_WITH_WARNINGS else NAME
            return pattern.findAll(masked).map { match -> read(source, masked, match) }.toList()
        }

        private fun read(source: String, masked: String, match: MatchResult): SuppressAnnotation {
            val start = match.range.first
            val name = checkNotNull(match.groups["name"]).value
            val line = 1 + source.take(start).count { it == '\n' }
            val open = (match.range.last + 1 until masked.length).firstOrNull { !masked[it].isWhitespace() }
            if (open == null || masked[open] != '(') {
                return SuppressAnnotation(start, match.range.last, line, emptyList(), name)
            }
            val close = closingParenthesis(masked, open)
            return SuppressAnnotation(start, close, line, idsIn(source, masked, open, close), name)
        }

        /**
         * The offset of the parenthesis that matches the one at [open], or of the last character if it never closes.
         */
        private fun closingParenthesis(masked: String, open: Int): Int {
            var depth = 0
            val close =
                (open until masked.length).firstOrNull { index ->
                    if (masked[index] == '(') depth++ else if (masked[index] == ')') depth--
                    depth == 0
                }
            return close ?: (masked.length - 1)
        }

        /** The text of each literal between [open] and [close], read from [source] between the kept delimiters. */
        private fun idsIn(source: String, masked: String, open: Int, close: Int): List<String> =
            LITERAL.findAll(masked.substring(open, close + 1))
                .map { literal ->
                    val delimiter = if (literal.value.startsWith("\"\"\"")) RAW_DELIMITER_LENGTH else 1
                    source.substring(open + literal.range.first + delimiter, open + literal.range.last + 1 - delimiter)
                }
                .toList()
    }
}
