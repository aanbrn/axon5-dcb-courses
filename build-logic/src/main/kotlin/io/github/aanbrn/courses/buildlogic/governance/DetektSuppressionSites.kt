// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import org.gradle.api.GradleException

/**
 * A view of Kotlin source text in which comments and the contents of literals cannot be mistaken for code.
 *
 * This is a behaviour-identical port of `KotlinCodeView` of `tooling/code-rules`. It is duplicated on purpose:
 * build-logic is a separate included build that cannot depend on `tooling/code-rules`, and tooling must not depend on
 * build-logic. Both copies track the lexical state the way the Kotlin compiler does, because the text of a literal
 * decides what is a comment: a URL string holds two slashes, which start a line comment that hides the rest of its
 * line, and a glob string holds a slash followed by a star, which starts a block comment.
 * - a line comment runs to the end of the line, and a block comment to its matching terminator; block comments nest;
 * - a string ends at the next unescaped quote; a raw string (three quotes) has no escapes and ends at the last three
 *   quotes of a run of quotes;
 * - a string or raw string may carry a run of dollar signs before its opening quote, which sets how many dollar signs
 *   open a template; only a template body is code, and it may contain further strings and comments;
 * - a character literal ends at its closing apostrophe, with backslash escapes, and never spans a line;
 * - a backtick identifier is code and is copied unchanged to its closing backtick on the same line.
 */
internal object KotlinCodeMask {
    private const val RAW_DELIMITER_LENGTH = 3

    /**
     * Masks the comments and literal contents of [source].
     *
     * Every character of a comment and of the content of a string, raw string or character literal becomes a space,
     * except line breaks. The delimiters of a literal, the code of a template and all other code stay verbatim. The
     * result therefore has the length of [source], and every offset and line number of the result matches the source. A
     * comment or literal that is not terminated is masked to the end of the text.
     *
     * @param source the Kotlin source text
     * @return the masked copy of [source]
     */
    fun of(source: String): String = Scanner(Masked(source)).scan()

    private class Scanner(private val text: Masked) {
        private val source = text.source
        private var position by text::position

        fun scan(): String {
            scanCode(inTemplate = false)
            return text.toString()
        }

        /** Scans code; in a template body, returns after the brace that closes the template. */
        private fun scanCode(inTemplate: Boolean) {
            var depth = 0
            while (position < source.length && !(inTemplate && depth < 0)) {
                when {
                    source.startsWith("//", position) -> maskLineComment()
                    source.startsWith("/*", position) -> maskBlockComment()
                    source[position] == '`' -> skipBacktickIdentifier()
                    source[position] == '\'' -> maskCharLiteral()
                    source[position] == '"' || source[position] == '$' -> scanQuoteOrDollar()
                    source[position] == '{' -> {
                        depth++
                        position++
                    }
                    source[position] == '}' -> {
                        depth--
                        position++
                    }
                    else -> position++
                }
            }
        }

        private fun maskLineComment() {
            while (position < source.length && source[position] != '\n') text.mask(position++)
        }

        private fun maskBlockComment() {
            var depth = 0
            do {
                when {
                    source.startsWith("/*", position) -> {
                        depth++
                        text.maskRange(position, 2)
                    }
                    source.startsWith("*/", position) -> {
                        depth--
                        text.maskRange(position, 2)
                    }
                    else -> text.maskRange(position, 1)
                }
            } while (depth > 0 && position < source.length)
        }

        private fun skipBacktickIdentifier() {
            position++
            while (position < source.length && source[position] != '\n') {
                if (source[position++] == '`') return
            }
        }

        private fun maskCharLiteral() {
            position++
            while (position < source.length && source[position] != '\n' && source[position] != '\'') {
                if (source[position] == '\\') text.maskRange(position, 1)
                text.maskRange(position, 1)
            }
            if (position < source.length && source[position] == '\'') position++
        }

        /** At a quote or at a run of `$`: a run of `$` that is not followed by a quote is code and is skipped. */
        private fun scanQuoteOrDollar() {
            val dollars = text.runLength('$')
            val quote = position + dollars
            position = quote
            if (quote < source.length && source[quote] == '"') scanString(maxOf(dollars, 1))
        }

        private fun scanString(prefix: Int) {
            val raw = source.startsWith("\"\"\"", position)
            position += if (raw) RAW_DELIMITER_LENGTH else 1
            var closed = false
            while (position < source.length && !closed) {
                when {
                    source[position] == '\\' && !raw -> text.maskRange(position, 2)
                    source[position] == '"' -> closed = closeQuotes(raw)
                    source[position] == '$' -> scanDollars(prefix)
                    else -> text.maskRange(position, 1)
                }
            }
        }

        /** Returns whether the quotes at the position end the literal. */
        private fun closeQuotes(raw: Boolean): Boolean {
            if (!raw) {
                position++
                return true
            }
            val quotes = text.runLength('"')
            val closes = quotes >= RAW_DELIMITER_LENGTH
            val content = if (closes) quotes - RAW_DELIMITER_LENGTH else quotes
            text.maskRange(position, content)
            position += quotes - content
            return closes
        }

        /** At a run of `$` in a literal: a template when [prefix] or more of them precede a brace, else content. */
        private fun scanDollars(prefix: Int) {
            val dollars = text.runLength('$')
            val brace = position + dollars
            val opensTemplate = dollars >= prefix && brace < source.length && source[brace] == '{'
            if (opensTemplate) {
                text.maskRange(position, dollars - prefix)
                position = brace + 1
                scanCode(inTemplate = true)
            } else {
                text.maskRange(position, dollars)
            }
        }
    }

    /** The source text, a masked copy of it and the position of the scan. */
    private class Masked(val source: String) {
        private val view = source.toCharArray()
        var position = 0

        /** The number of consecutive [char] at the position. */
        fun runLength(char: Char): Int {
            var end = position
            while (end < source.length && source[end] == char) end++
            return end - position
        }

        /** Masks up to [count] characters from [start] and moves the position behind them. */
        fun maskRange(start: Int, count: Int) {
            val end = minOf(start + count, source.length)
            for (index in start until end) mask(index)
            position = maxOf(position, end)
        }

        fun mask(index: Int) {
            if (source[index] != '\n' && source[index] != '\r') view[index] = ' '
        }

        override fun toString(): String = String(view)
    }
}

/**
 * One string-literal argument of a suppression annotation.
 *
 * @property annotation the annotation name as written, without the `@` and the use-site target: `Suppress`,
 *   `kotlin.Suppress`, `SuppressWarnings` or `java.lang.SuppressWarnings`
 * @property id the content of the literal as written
 * @property line the 1-based line of the annotation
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
 * It looks in the [KotlinCodeMask] view of the text, so an annotation that only appears in a comment or in a string is
 * not found. It is the offset-carrying twin of `SuppressAnnotation` of `tooling/code-rules`: the stale-suppression
 * generator needs the position of each literal to change exactly that one.
 */
internal object SuppressionSites {
    /**
     * An annotation name that detekt honours, with an optional lower-case use-site target (`file:`). The longer
     * `SuppressWarnings` is listed before `Suppress`, and the word boundary keeps a longer name out.
     */
    private val NAME =
        Regex("""@(?:[a-z]+:)?(?<name>kotlin\.Suppress|java\.lang\.SuppressWarnings|SuppressWarnings|Suppress)\b""")

    /**
     * A literal in the masked view, which keeps only the delimiters of a literal. The raw form is tried first, so an
     * empty string is not read as the start of a raw one.
     */
    private val LITERAL = Regex(""""{3}[^"]*"{3}|"[^"]*"""")

    private const val RAW_DELIMITER_LENGTH = 3

    /**
     * Finds the string-literal ids of every suppression annotation of [source], without templates.
     *
     * @param source the Kotlin source text
     * @return the ids in source order
     */
    fun findIn(source: String): List<SuppressedId> {
        val masked = KotlinCodeMask.of(source)
        return NAME.findAll(masked).flatMap { match -> idsOf(source, masked, match) }.toList()
    }

    private fun idsOf(source: String, masked: String, match: MatchResult): Sequence<SuppressedId> {
        val open = (match.range.last + 1 until masked.length).firstOrNull { !masked[it].isWhitespace() }
        if (open == null || masked[open] != '(') return emptySequence()
        val close = closingParenthesis(masked, open)
        val line = 1 + source.take(match.range.first).count { it == '\n' }
        val annotation = checkNotNull(match.groups["name"]).value
        return LITERAL.findAll(masked.substring(open, close + 1)).mapNotNull { literal ->
            val delimiter = if (literal.value.startsWith("\"\"\"")) RAW_DELIMITER_LENGTH else 1
            val start = open + literal.range.first + delimiter
            val end = open + literal.range.last + 1 - delimiter
            val id = source.substring(start, end)
            if ('$' in id) null else SuppressedId(annotation, id, line, start, end)
        }
    }

    /** The offset of the parenthesis that matches the one at [open], or of the last character if it never closes. */
    private fun closingParenthesis(masked: String, open: Int): Int {
        var depth = 0
        val close =
            (open until masked.length).firstOrNull { index ->
                if (masked[index] == '(') depth++ else if (masked[index] == ')') depth--
                depth == 0
            }
        return close ?: (masked.length - 1)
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
