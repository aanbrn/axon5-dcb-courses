// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtAnnotationEntry
import org.jetbrains.kotlin.psi.KtStringTemplateExpression

/**
 * One `@Suppress` annotation of a Kotlin source text, with its position and the string-literal ids of its arguments.
 *
 * The suppression rules share this parser. It reads the syntax tree of the Kotlin compiler front end, so an annotation
 * that only appears in a comment or in a string is not found, and an annotation is found wherever it stands: on a
 * declaration, a file, an expression, a local declaration or a type, on its own or in an array form such as `@[...]`
 * and `@file:[...]`. The annotation may carry a use-site target (`@file:Suppress`) or the qualified name
 * (`@kotlin.Suppress`). `SuppressWarnings`, which detekt also honours, is a match only when [findIn] is asked for it.
 *
 * @property start the offset of the `@` in the source text, which is the `@` of the group for an array form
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
        private val NAMES = setOf("Suppress", "kotlin.Suppress")

        private val NAMES_WITH_WARNINGS = NAMES + setOf("SuppressWarnings", "java.lang.SuppressWarnings")

        /**
         * Finds the `@Suppress` annotations of [source], and the `@SuppressWarnings` annotations too when
         * [includeSuppressWarnings] is set.
         *
         * @param source the Kotlin source text
         * @param includeSuppressWarnings whether `@SuppressWarnings` and `@java.lang.SuppressWarnings` are found as
         *   well; off by default, which keeps the rules that name only `@Suppress` unchanged
         * @param script whether the text is a `.kts` script, which the compiler reads with a different grammar
         * @return the annotations in source order, each with the ids of its string-literal arguments
         */
        fun findIn(
            source: String,
            includeSuppressWarnings: Boolean = false,
            script: Boolean = false,
        ): List<SuppressAnnotation> {
            val names = if (includeSuppressWarnings) NAMES_WITH_WARNINGS else NAMES
            val file = KotlinSourceParser.parse(source, script)
            return PsiTreeUtil.findChildrenOfType(file, KtAnnotationEntry::class.java).mapNotNull {
                read(source, it, names)
            }
        }

        /** The annotation that [entry] is, or `null` when its name is none of [names]. */
        private fun read(source: String, entry: KtAnnotationEntry, names: Set<String>): SuppressAnnotation? {
            val name = entry.typeReference?.text
            if (name == null || name !in names) return null
            // The entries of an array form carry no `@` of their own, so it is the one of the group around them.
            val start = (entry.atSymbol ?: entry.parent).textRange.startOffset
            val line = 1 + source.take(start).count { it == '\n' }
            return SuppressAnnotation(start, entry.textRange.endOffset - 1, line, idsIn(source, entry), name)
        }

        /** The content of each closed string literal of the argument list of [entry], as [source] writes it. */
        private fun idsIn(source: String, entry: KtAnnotationEntry): List<String> {
            val arguments = entry.valueArgumentList ?: return emptyList()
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
                .mapNotNull { literal -> contentOf(source, literal) }
        }

        /** What stands between the quotes of [literal], or `null` when it is not closed. */
        private fun contentOf(source: String, literal: KtStringTemplateExpression): String? {
            val open = literal.node.findChildByType(KtTokens.OPEN_QUOTE)
            val close = literal.node.findChildByType(KtTokens.CLOSING_QUOTE)
            if (open == null || close == null) return null
            return source.substring(open.textRange.endOffset, close.startOffset)
        }
    }
}
