// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.detekt

import org.gradle.api.GradleException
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

/**
 * The rules of detekt and the suppression ids each of them honours, read from the `default-detekt-config.yml` that
 * `detekt-core` ships.
 *
 * Which ids count is decided by detekt's own catalogue, so a detekt upgrade needs no list maintained here. An id is a
 * detekt id when [accepts] returns a non-empty set. An id that IntelliJ and detekt both honour (`unused`,
 * `RedundantVisibilityModifier`, `ALL`) is a detekt id by design: it must silence a detekt finding where it stands.
 *
 * The file is read line by line instead of through a YAML library, which is enough for its fixed shape: a key at indent
 * 0 opens a rule set, a PascalCase key at indent 2 is a rule of that set, and a line at indent 4 that starts with
 * `aliases:` lists the aliases of the preceding rule. The name of a rule set may contain a hyphen, as in
 * `standard-library`. The keys `config` and `console-reports` are no rule sets and have no PascalCase children, so they
 * hold no rules.
 */
internal class DetektRuleCatalogue private constructor(private val rules: List<CatalogueRule>) {
    /** The number of rules in the catalogue. */
    val size: Int
        get() = rules.size

    /**
     * The rules that a suppression id names, the way detekt matches ids: the surrounding whitespace and one leading
     * `detekt.` or `detekt:` are removed, then `ALL`, `all` and `All` name every rule, and a rule id, a rule id behind
     * its rule set (`<ruleSet>.<rule>` or `<ruleSet>:<rule>`) or an alias names the rules it belongs to.
     *
     * @param id the content of a string literal of a suppression annotation
     * @return [ALL_RULES] alone for a catch-all id, the ids of the named rules, or an empty set when the id is not a
     *   detekt id
     */
    fun accepts(id: String): Set<String> {
        val trimmed = id.trim()
        val bare = PREFIXES.firstOrNull { trimmed.startsWith(it) }?.let { trimmed.removePrefix(it) } ?: trimmed
        return if (bare in CATCH_ALL) {
            setOf(ALL_RULES)
        } else {
            rules.filter { it.honours(bare) }.mapTo(sortedSetOf()) { it.id }
        }
    }

    /** One rule: its [ruleSet], its [id] and its [aliases]. */
    private class CatalogueRule(val ruleSet: String, val id: String, val aliases: Set<String>) {
        fun honours(candidate: String): Boolean =
            candidate == id || candidate == "$ruleSet.$id" || candidate == "$ruleSet:$id" || candidate in aliases
    }

    /** Reads the catalogue from the text of `default-detekt-config.yml`. */
    companion object {
        /** The marker `accepts` returns for a catch-all id. */
        const val ALL_RULES = "*"

        /** The name of the resource in the `detekt-core` jar. */
        const val RESOURCE = "default-detekt-config.yml"

        private val CATCH_ALL = setOf("ALL", "all", "All")
        private val PREFIXES = listOf("detekt.", "detekt:")
        private const val MINIMUM_RULES = 100
        private const val RULE_INDENT = 2
        private const val ALIAS_INDENT = 4
        private val RULE_KEY = Regex("^[A-Z][A-Za-z0-9]*:")
        private val RULE_SET_KEY = Regex("^[a-z][a-z-]*:")
        private val ALIAS_ENTRY = Regex("'([^']+)'")

        /**
         * Parses the catalogue.
         *
         * @param text the text of `default-detekt-config.yml`
         * @return the catalogue
         * @throws GradleException when the text yields fewer than 100 rules or lacks
         *   `exceptions.TooGenericExceptionCaught`, so that a format change of a future detekt version fails the build
         *   instead of passing it silently
         */
        fun parse(text: String): DetektRuleCatalogue {
            val rules = mutableListOf<CatalogueRule>()
            var ruleSet = ""
            var rule: String? = null
            var aliases = emptySet<String>()

            fun flush() {
                rule?.let { rules += CatalogueRule(ruleSet, it, aliases) }
                rule = null
                aliases = emptySet()
            }
            for (line in text.lines()) {
                val indent = line.length - line.trimStart().length
                val content = line.trim()
                when {
                    content.isEmpty() || content.startsWith("#") -> Unit
                    indent == 0 && RULE_SET_KEY.containsMatchIn(content) -> {
                        flush()
                        ruleSet = content.substringBefore(':')
                    }
                    indent == RULE_INDENT && RULE_KEY.containsMatchIn(content) -> {
                        flush()
                        rule = content.substringBefore(':')
                    }
                    indent == ALIAS_INDENT && content.startsWith("aliases:") && rule != null ->
                        aliases = ALIAS_ENTRY.findAll(content).map { it.groupValues[1] }.toSet()
                }
            }
            flush()
            return DetektRuleCatalogue(rules).also(::verify)
        }

        private fun verify(catalogue: DetektRuleCatalogue) {
            val plausible =
                catalogue.size >= MINIMUM_RULES &&
                    catalogue.rules.any { it.ruleSet == "exceptions" && it.id == "TooGenericExceptionCaught" }
            if (!plausible) {
                throw GradleException(
                    "The detekt rule catalogue read from $RESOURCE is implausible: ${catalogue.size} rules, or " +
                        "exceptions.TooGenericExceptionCaught is missing. The file format may have changed in a new " +
                        "detekt version; the stale-suppression gate refuses to guess.",
                )
            }
        }
    }
}
