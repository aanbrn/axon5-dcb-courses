// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

/**
 * Finds the headings of Markdown lines and alone decides what a heading is.
 *
 * Only level-1 (`# `) and level-2 (`## `) headings count, and only outside code fences, so an example block may show a
 * heading without it being mistaken for a section. A fence opens on a line that starts, after its indentation, with at
 * least three backticks or three tildes; its fence string is the whole run of that character. It closes only on a line
 * that starts with the same fence string, so a tilde line inside a backtick fence, or the other way round, is content.
 *
 * Headings inside HTML comments do not count either. A comment opens on a line that starts, after its indentation, with
 * `<!--`, and it ends with the first line that holds `-->`, its opening line included. Fence lines inside a comment and
 * comment lines inside a fence mean nothing.
 */
internal object MarkdownOutline {
    private const val FENCE_LENGTH = 3
    private const val COMMENT_START = "<!--"
    private const val COMMENT_END = "-->"

    /**
     * A level-1 or level-2 heading with its [text], its 1-based file [line] and its count of non-blank [content] lines.
     */
    class Heading(val level: Int, val text: String, val line: Int, val content: Int)

    /**
     * The level-1 and level-2 headings of [lines] outside code fences and HTML comments, in order.
     *
     * The text of a heading is its line without the marker and without blanks around it. Its content is the number of
     * non-blank lines below it up to the next heading, counting the lines of fences and comments.
     *
     * @param lines the Markdown lines to read
     * @param startLine the 1-based file line of the first of [lines]
     * @return the headings found
     */
    fun headings(lines: List<String>, startLine: Int): List<Heading> {
        val found = mutableListOf<OpenHeading>()
        var fence: String? = null
        var inComment = false
        lines.forEachIndexed { index, raw ->
            val line = startLine + index
            val text = raw.trimEnd()
            val open = fence
            when {
                open != null -> if (text.trimStart().startsWith(open)) fence = null
                inComment || text.trimStart().startsWith(COMMENT_START) -> inComment = COMMENT_END !in text
                else -> {
                    fence = fenceOpenedBy(text)
                    if (fence == null) headingOf(text, line)?.let(found::add)
                }
            }
            if (text.isNotBlank() && found.isNotEmpty() && found.last().line != line) found.last().content++
        }
        return found.map { Heading(it.level, it.text, it.line, it.content) }
    }

    private fun fenceOpenedBy(text: String): String? {
        val trimmed = text.trimStart()
        val marker = trimmed.firstOrNull()?.takeIf { it == '`' || it == '~' } ?: return null
        return trimmed.takeWhile { it == marker }.takeIf { it.length >= FENCE_LENGTH }
    }

    private fun headingOf(text: String, line: Int): OpenHeading? =
        when {
            text.startsWith("# ") -> OpenHeading(1, text.removePrefix("# ").trim(), line)
            text.startsWith("## ") -> OpenHeading(2, text.removePrefix("## ").trim(), line)
            else -> null
        }

    /** A heading whose content is still being counted. */
    private class OpenHeading(val level: Int, val text: String, val line: Int) {
        var content = 0
    }
}
