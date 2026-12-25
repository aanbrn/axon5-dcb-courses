// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.detekt

import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtAnnotationEntry
import org.jetbrains.kotlin.psi.KtStringTemplateEntryWithExpression
import org.jetbrains.kotlin.psi.KtStringTemplateExpression

/**
 * One string-literal argument of a suppression annotation.
 *
 * @property annotation the annotation name as written, without the `@` and the use-site target: `Suppress`,
 *   `kotlin.Suppress`, `SuppressWarnings` or `java.lang.SuppressWarnings`
 * @property id the content of the literal as written
 * @property line the 1-based line of the `@` that opens the annotation, which is the `@` of the group for an array form
 * @property start the offset of the first character of the literal content in the source text
 * @property end the offset behind the last character of the literal content in the source text
 */
internal data class SuppressedId(
    val annotation: String,
    val id: String,
    val line: Int,
    val start: Int,
    val end: Int,
)

/**
 * The search of a Kotlin source text for the string-literal ids of its suppression annotations.
 *
 * It reads the syntax tree of the compiler front end, so an annotation that only appears in a comment or in a string is
 * not found, and an annotation is found wherever it stands: on a declaration, a file, an expression, a local
 * declaration or a type, on its own or in an array form such as `@[...]` and `@file:[...]`. Each id carries the offsets
 * of its literal, because the stale-suppression generator changes exactly that one.
 */
internal object SuppressionSites {
    private val NAMES = setOf("Suppress", "kotlin.Suppress", "SuppressWarnings", "java.lang.SuppressWarnings")

    /**
     * Tells whether [source] can hold a site. Each name of a suppression annotation contains the text `Suppress`, so a
     * source without that text has none and needs no parse.
     *
     * @param source the Kotlin source text
     * @return `false` when [findIn] would find nothing
     */
    fun mayHold(source: String): Boolean = "Suppress" in source

    /**
     * Finds the string-literal ids of every suppression annotation of [source], without templates.
     *
     * @param source the Kotlin source text
     * @param script whether the text is a `.kts` script
     * @param parser the parser that reads the text
     * @return the ids in source order
     */
    fun findIn(source: String, script: Boolean, parser: KotlinSourceParser.Session): List<SuppressedId> =
        PsiTreeUtil.findChildrenOfType(parser.parse(source, script), KtAnnotationEntry::class.java).flatMap {
            idsOf(source, it)
        }

    private fun idsOf(source: String, entry: KtAnnotationEntry): List<SuppressedId> {
        val annotation = entry.typeReference?.text
        val arguments = entry.valueArgumentList
        if (annotation == null || annotation !in NAMES || arguments == null) return emptyList()
        // The entries of an array form carry no `@` of their own, so it is the one of the group around them.
        val at = (entry.atSymbol ?: entry.parent).textRange.startOffset
        val line = 1 + source.take(at).count { it == '\n' }
        // A literal inside another literal is part of that literal's template, not an argument of the annotation.
        return PsiTreeUtil.findChildrenOfType(arguments, KtStringTemplateExpression::class.java)
            .filter {
                PsiTreeUtil.getParentOfType(
                    it,
                    KtStringTemplateExpression::class.java,
                    true,
                    KtAnnotationEntry::class.java,
                ) == null
            }
            .mapNotNull { literal -> suppressedId(source, annotation, line, literal) }
    }

    /** The id that [literal] holds, or `null` when it has a template or is not closed. */
    private fun suppressedId(
        source: String,
        annotation: String,
        line: Int,
        literal: KtStringTemplateExpression,
    ): SuppressedId? {
        val open = literal.node.findChildByType(KtTokens.OPEN_QUOTE)
        val close = literal.node.findChildByType(KtTokens.CLOSING_QUOTE)
        if (open == null || close == null || literal.entries.any { it is KtStringTemplateEntryWithExpression }) {
            return null
        }
        val start = open.textRange.endOffset
        val end = close.startOffset
        return SuppressedId(annotation, source.substring(start, end), line, start, end)
    }
}
