// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.detekt

import org.gradle.api.GradleException

/**
 * The rules of detekt and the suppression ids each of them honours, read from the `default-detekt-config.yml` that
 * `detekt-core` ships.
 *
 * Which ids count is decided by detekt's own catalogue, so a detekt upgrade needs no list maintained here. An id is a
 * detekt id when [accepts] returns a non-empty set. An id that IntelliJ and detekt both honour (`unused`,
 * `RedundantVisibilityModifier`, `ALL`) is a detekt id by design: it must silence a detekt finding where it stands.
 *
 * The matching follows `dev/detekt/core/suppressors/Suppressions.kt` of detekt-core. The gate reads more than detekt on
 * purpose: [accepts] trims an id, and [SuppressionSites] also reads a qualified annotation name, such as
 * `kotlin.Suppress`, and a named array. detekt honours none of these, so such a suppression silences nothing: either
 * the detekt task reports the finding it was meant to hide, or the stale-suppression gate reports it stale.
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
     * The rules that a suppression id names, the way detekt matches ids: the surrounding whitespace and each `detekt.`
     * or `detekt:` in any letter case are removed, then `ALL`, `all` and `All` name every rule, a rule-set id names
     * every rule of its set, and a rule id, a rule id behind its rule set (`<ruleSet>.<rule>` or `<ruleSet>:<rule>`) or
     * an alias names the rules it belongs to.
     *
     * @param id the content of a string literal of a suppression annotation
     * @return [ALL_RULES] alone for a catch-all id, the ids of the named rules, or an empty set when the id is not a
     *   detekt id
     */
    fun accepts(id: String): Set<String> {
        val bare = id.trim().replace(PREFIX, "")
        return if (bare in CATCH_ALL) {
            setOf(ALL_RULES)
        } else {
            rules.filter { it.honours(bare) }.mapTo(sortedSetOf()) { it.id }
        }
    }

    /** One rule: its [ruleSet], its [id] and its [aliases]. */
    private class CatalogueRule(val ruleSet: String, val id: String, val aliases: Set<String>) {
        fun honours(candidate: String): Boolean =
            candidate == id ||
                candidate == ruleSet ||
                candidate == "$ruleSet.$id" ||
                candidate == "$ruleSet:$id" ||
                candidate in aliases
    }

    /** Reads the catalogue from the text of `default-detekt-config.yml`. */
    companion object {
        /** The marker `accepts` returns for a catch-all id. */
        const val ALL_RULES = "*"

        /** The name of the resource in the `detekt-core` jar. */
        const val RESOURCE = "default-detekt-config.yml"

        private val CATCH_ALL = setOf("ALL", "all", "All")
        private val PREFIX = Regex("detekt[.:]", RegexOption.IGNORE_CASE)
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
