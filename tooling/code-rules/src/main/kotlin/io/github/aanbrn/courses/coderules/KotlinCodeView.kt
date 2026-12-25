// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import org.jetbrains.kotlin.lexer.KotlinLexer
import org.jetbrains.kotlin.lexer.KtTokens

/**
 * A view of Kotlin source text in which comments and the contents of literals cannot be mistaken for code.
 *
 * A rule that searches source text for a call shape must not see a shape that only appears in documentation, in a
 * string, or in test data. Removing comments with a regular expression is not enough, because the text of a literal
 * decides what is a comment: a URL string holds two slashes, which start a line comment that hides the rest of its
 * line, and a glob string holds a slash followed by a star, which starts a block comment that hides everything up to
 * the next block comment terminator anywhere in the file. [of] therefore reads the text with the lexer of the Kotlin
 * compiler, which needs no compiler environment, and decides by the token alone what stays:
 * - a comment is masked: a line, block, documentation or script shebang comment;
 * - the content of a literal is masked: the text and the escapes of a string or raw string, a short template with its
 *   dollar signs and its name, and what a character literal holds between its apostrophes;
 * - everything else stays verbatim: the quotes of a literal, the run of dollar signs before the opening quote, the
 *   braces and the code of a long template, a name in backticks and all other code.
 */
object KotlinCodeView {
    /** The tokens that are masked as a whole. */
    private val MASKED_TOKENS =
        setOf(
            KtTokens.EOL_COMMENT,
            KtTokens.BLOCK_COMMENT,
            KtTokens.DOC_COMMENT,
            KtTokens.SHEBANG_COMMENT,
            KtTokens.REGULAR_STRING_PART,
            KtTokens.ESCAPE_SEQUENCE,
            KtTokens.SHORT_TEMPLATE_ENTRY_START,
        )

    /**
     * Masks the comments and literal contents of [source].
     *
     * Every character of a comment and of the content of a string, raw string or character literal becomes a space,
     * except line breaks. The delimiters of a literal, the code of a long template and all other code stay verbatim.
     * The result therefore has the length of [source], and every offset and line number of the result matches the
     * source. A comment or literal that is not terminated is masked to where the lexer ends it.
     *
     * @param source the Kotlin source text
     * @return the masked copy of [source]
     */
    fun of(source: String): String {
        val view = source.toCharArray()
        val lexer = KotlinLexer()
        // The lexer takes a carriage return for a bad character, because the compiler removes it before it lexes.
        lexer.start(source.replace('\r', ' '))
        var afterShortTemplateStart = false
        while (lexer.tokenType != null) {
            val token = lexer.tokenType
            val masked =
                when {
                    // The token after the dollar signs of a short template is its name, which belongs to the literal.
                    afterShortTemplateStart || token in MASKED_TOKENS -> lexer.tokenStart until lexer.tokenEnd
                    token == KtTokens.CHARACTER_LITERAL -> contentOfCharacter(source, lexer.tokenStart, lexer.tokenEnd)
                    else -> IntRange.EMPTY
                }
            for (index in masked) {
                if (view[index] != '\n' && view[index] != '\r') view[index] = ' '
            }
            afterShortTemplateStart = token == KtTokens.SHORT_TEMPLATE_ENTRY_START
            lexer.advance()
        }
        return String(view)
    }

    /** What the character literal from [start] to [end] holds; an unterminated one has no closing apostrophe. */
    private fun contentOfCharacter(source: String, start: Int, end: Int): IntRange {
        val closed = end - start > 1 && source[end - 1] == '\''
        return start + 1 until if (closed) end - 1 else end
    }
}
