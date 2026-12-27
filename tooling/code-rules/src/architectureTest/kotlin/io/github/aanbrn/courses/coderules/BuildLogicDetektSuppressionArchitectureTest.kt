// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.io.path.readText
import org.junit.jupiter.api.Test

/**
 * No source or script under `build-logic/` suppresses a detekt rule (quick task 261128-j6u).
 *
 * Every Kotlin module checks its detekt suppressions with `checkStaleSuppressions`, which applies the task classes of
 * build-logic. build-logic's own build script cannot apply task classes from build-logic's `main`, so that gate cannot
 * run on build-logic itself, and a suppression of a detekt rule there could go stale without any gate noticing. The
 * project therefore forbids such suppressions under `build-logic/` instead of trying to detect their staleness. The
 * rule scans two scopes below `build-logic/`: every Kotlin source (`main` and `functionalTest`) and every Kotlin script
 * (the build and settings scripts and the precompiled script plugins), which Konsist does not collect and the build
 * hands over to `ArchitectureScopes.kotlinScripts`. Both scopes must be non-empty, so a moved directory cannot turn the
 * rule into a pass over nothing.
 *
 * Which ids count is decided by detekt's own catalogue, `default-detekt-config.yml` of the `detekt-core` jar on the
 * runtime classpath of this suite (see the build script of `:code-rules`): a rule id, an alias of a rule, a rule-set
 * id, the rule-set qualified forms `<ruleSet>.<rule>` and `<ruleSet>:<rule>`, any of these behind a `detekt.` or
 * `detekt:` prefix in any letter case, and the catch-all ids `ALL`, `all` and `All`. The matching follows
 * `dev/detekt/core/suppressors/Suppressions.kt` of detekt-core; the rule also reads a trimmed id, a qualified
 * annotation name and a named array, which detekt does not honour, because build-logic has no use for them either. An
 * id that IntelliJ and detekt both honour (`unused`, `RedundantVisibilityModifier`, `ALL`) is a detekt id: it has to
 * silence a detekt finding where it stands, so a finding that only IntelliJ reports is fixed in the code. An id that
 * only IntelliJ knows (`UnstableApiUsage`, `ConvertCallChainIntoSequence`) is none of this rule's business. The
 * catalogue reader fails closed: a missing resource, fewer than 100 rules or no `exceptions.TooGenericExceptionCaught`
 * fails the rule. It is the twin of `DetektRuleCatalogue` in build-logic, which this module cannot depend on.
 *
 * The rule recognises `@Suppress`, `@kotlin.Suppress`, `@SuppressWarnings` and `@java.lang.SuppressWarnings`, with any
 * use-site target and in an array form. The build scripts of the backend and tooling modules and the scripts below
 * `scripts/` are not analysed by detekt at all, so a detekt id there never takes effect; they stay outside both this
 * rule and the module gate, and nobody should write such an id there.
 *
 * A real exception goes into [ALLOWED] as an entry of one path and one id with a reason. The entry admits only that
 * suppression, and an entry that no longer matches a suppression fails the rule. The annotations are read through
 * [SuppressAnnotation] from the syntax tree of the compiler, a script with the grammar of a script, so an annotation
 * that only appears in a comment or a string, such as this KDoc, is not a suppression.
 */
class BuildLogicDetektSuppressionArchitectureTest {
    @Test
    fun `no Kotlin source of build-logic suppresses a detekt rule`() {
        val sources = buildLogicSources()

        val violations = sources.flatMap { [path, text] -> violationsIn(path, text) }

        withClue("no Kotlin source below build-logic was found") { sources.shouldNotBeEmpty() }
        violations.shouldBeEmpty()
    }

    @Test
    fun `no Kotlin script of build-logic suppresses a detekt rule`() {
        val scripts = buildLogicScripts()

        val violations = scripts.flatMap { [path, text] -> violationsIn(path, text) }

        withClue("no Kotlin script below build-logic was found") { scripts.shouldNotBeEmpty() }
        violations.shouldBeEmpty()
    }

    @Test
    fun `every allowlist entry names a suppression that still exists`() {
        val found = (buildLogicSources() + buildLogicScripts()).flatMap { [path, text] -> foundIn(path, text) }

        val stale = ALLOWED.filter { (val path, val id) ->
            found.none { (val foundPath = path, val foundId = id) -> foundPath == path && foundId == id }
        }

        withClue("the allowlist holds an entry that matches no suppression") { stale.shouldBeEmpty() }
    }

    @Test
    fun `a suppression of a detekt rule is reported with its path, line and id`() {
        val source =
            """
            package fixture

            @Suppress("TooGenericExceptionCaught")
            fun f() = 1

            """
                .trimIndent()

        val violations = violationsIn("build-logic/src/main/kotlin/Sample.kt", source, emptyList())

        violations shouldHaveSize 1
        violations.single() shouldContain "build-logic/src/main/kotlin/Sample.kt:3"
        violations.single() shouldContain "@Suppress(\"TooGenericExceptionCaught\")"
        violations.single() shouldContain "checkStaleSuppressions cannot verify"
    }

    @Test
    fun `a detekt suppression in an array form is reported`() {
        val declaration =
            """
            @[Suppress("MagicNumber")]
            val x = 1
            """
                .trimIndent()
        val fileLevel =
            """
            @file:[Suppress("MagicNumber")]
            val y = 2
            """
                .trimIndent()

        violationsIn("build-logic/Sample.kt", declaration, emptyList()) shouldHaveSize 1
        violationsIn("build-logic/Sample.kt", fileLevel, emptyList()) shouldHaveSize 1
    }

    @Test
    fun `a detekt id is recognised in every form and every annotation`() {
        val ids =
            listOf(
                "TooGenericExceptionCaught",
                "unused",
                "exceptions.TooGenericExceptionCaught",
                "exceptions:TooGenericExceptionCaught",
                "detekt:TooGenericExceptionCaught",
                "detekt.TooGenericExceptionCaught",
                "detekt.exceptions.TooGenericExceptionCaught",
                "Detekt:MagicNumber",
                "style",
                " TooGenericExceptionCaught ",
                "RedundantVisibilityModifier",
                "ALL",
                "all",
                "All",
            )
        val annotations = listOf("@Suppress", "@file:Suppress", "@SuppressWarnings", "@java.lang.SuppressWarnings")

        for (annotation in annotations) {
            for (id in ids) {
                val source =
                    """
                    $annotation("$id")
                    val x = 1

                    """
                        .trimIndent()
                withClue("$annotation($id)") {
                    violationsIn("build-logic/Sample.kt", source, emptyList()) shouldHaveSize 1
                }
            }
        }
    }

    @Test
    fun `an id that only IntelliJ knows is not a detekt id`() {
        val ids = listOf("UnstableApiUsage", "ConvertCallChainIntoSequence", "SpellCheckingInspection")

        ids.forEach { id ->
            val source =
                """
                @Suppress("$id")
                val x = 1

                """
                    .trimIndent()
            withClue(id) { violationsIn("build-logic/Sample.kt", source, emptyList()).shouldBeEmpty() }
        }
    }

    @Test
    fun `a detekt id in a comment or a string literal is not a suppression`() {
        val source =
            """
            // @Suppress("TooGenericExceptionCaught")
            /** @Suppress("TooGenericExceptionCaught") */
            val text = "@Suppress(\"TooGenericExceptionCaught\")"

            """
                .trimIndent()

        violationsIn("build-logic/Sample.kt", source, emptyList()).shouldBeEmpty()
    }

    @Test
    fun `the catalogue loads from the test classpath and follows detekt`() {
        val catalogue = Catalogue.load()

        catalogue.size shouldBeGreaterThanOrEqual MINIMUM_RULES
        catalogue.ruleSetOf("TooGenericExceptionCaught") shouldBe "exceptions"
        catalogue.accepts("unused") shouldContain "UnusedPrivateFunction"
        catalogue.accepts("style") shouldContain "MagicNumber"
        catalogue.accepts("ALL").shouldNotBeEmpty()
        catalogue.accepts("UnstableApiUsage").shouldBeEmpty()
    }

    @Test
    fun `an implausible catalogue is refused`() {
        shouldThrow<IllegalStateException> { Catalogue.parse("comments:\n  active: true\n") }
    }

    @Test
    fun `an allowlist entry admits only the suppression it names`() {
        val source =
            """
            @Suppress("TooGenericExceptionCaught")
            val x = 1

            """
                .trimIndent()
        val path = "build-logic/Sample.kt"
        val admitting = AllowedDetektSuppression(path, "TooGenericExceptionCaught", "The catch is the contract.")
        val otherPath = AllowedDetektSuppression("build-logic/Other.kt", "TooGenericExceptionCaught", "A reason.")
        val otherId = AllowedDetektSuppression(path, "SwallowedException", "A reason.")

        violationsIn(path, source, listOf(admitting)).shouldBeEmpty()
        violationsIn(path, source, listOf(otherPath)) shouldHaveSize 1
        violationsIn(path, source, listOf(otherId)) shouldHaveSize 1
    }

    @Test
    fun `an allowlist entry without a reason is rejected`() {
        shouldThrow<IllegalArgumentException> { AllowedDetektSuppression("build-logic/Sample.kt", "ALL", " ") }
    }

    @Test
    fun `the message names the allowlist and not a compiler diagnostic`() {
        val source =
            """
            @Suppress("ALL")
            val x = 1

            """
                .trimIndent()

        val violation = violationsIn("build-logic/Sample.kt", source, emptyList()).single()

        violation shouldContain "BuildLogicDetektSuppressionArchitectureTest.ALLOWED"
        violation shouldNotContain "compiler"
    }

    /** A detekt-rule suppression that one annotation of [path] names on [line]. */
    private data class FoundSuppression(val path: String, val line: Int, val annotation: String, val id: String)

    /**
     * An exception to the rule: the suppression of [id] in the file at [path].
     *
     * @property path the repository-relative path of the file, with `/` separators
     * @property id the id exactly as it is written in the annotation
     * @property reason why the suppression is needed and cannot be avoided; never blank
     */
    private data class AllowedDetektSuppression(val path: String, val id: String, val reason: String) {
        init {
            require(reason.isNotBlank()) { "The allowlist entry for $path and $id needs a reason." }
        }
    }

    /** The paths and texts of the Kotlin sources below `build-logic/`. */
    private fun buildLogicSources(): List<Pair<String, String>> =
        ArchitectureScopes.kotlinSources()
            .files
            .map { ArchitectureScopes.relativePath(it.path) to it.text }
            .filter { [path, _] -> path.startsWith(BUILD_LOGIC) }

    /** The paths and texts of the Kotlin scripts below `build-logic/`. */
    private fun buildLogicScripts(): List<Pair<String, String>> =
        ArchitectureScopes.kotlinScripts()
            .map { ArchitectureScopes.relativePath(it.toString()) to it.readText() }
            .filter { [path, _] -> path.startsWith(BUILD_LOGIC) }

    /** The detekt-rule suppressions of [source], the text of the file at [path]. */
    private fun foundIn(path: String, source: String): List<FoundSuppression> =
        SuppressAnnotation.findIn(source, includeSuppressWarnings = true, script = path.endsWith(".kts")).flatMap {
            (val line, val ids, val name) ->
            ids.filter { id -> CATALOGUE.accepts(id).isNotEmpty() }.map { id -> FoundSuppression(path, line, name, id) }
        }

    /** The messages for the detekt-rule suppressions of [source] that no entry of [allowed] admits. */
    private fun violationsIn(
        path: String,
        source: String,
        allowed: List<AllowedDetektSuppression> = ALLOWED,
    ): List<String> =
        foundIn(path, source)
            .filterNot { (val foundPath = path, val foundId = id) ->
                allowed.any { (val allowedPath = path, val allowedId = id) ->
                    allowedPath == foundPath && allowedId == foundId
                }
            }
            .map { (val foundPath = path, val line, val annotation, val id) ->
                "$foundPath:$line: @$annotation(\"$id\") suppresses a detekt rule in " +
                    "build-logic, which checkStaleSuppressions cannot verify; fix the code, or allow it with a " +
                    "reason in BuildLogicDetektSuppressionArchitectureTest.ALLOWED"
            }

    /**
     * The rules of detekt and the ids each honours, read from `default-detekt-config.yml`.
     *
     * The file is read line by line: a key at indent 0 opens a rule set, a PascalCase key at indent 2 is a rule of it,
     * and a line at indent 4 that starts with `aliases:` lists the aliases of the preceding rule.
     */
    private class Catalogue(private val rules: List<Rule>) {
        /** One rule of a rule set, with its aliases. */
        class Rule(val ruleSet: String, val id: String, val aliases: Set<String>)

        val size: Int
            get() = rules.size

        fun ruleSetOf(rule: String): String? = rules.firstOrNull { it.id == rule }?.ruleSet

        /** The rule ids that a suppression [id] names, [CATCH_ALL_MARKER] for a catch-all id, or none. */
        fun accepts(id: String): Set<String> {
            val bare = id.trim().replace(PREFIX, "")
            if (bare in CATCH_ALL) return setOf(CATCH_ALL_MARKER)
            return rules
                .filter { rule ->
                    bare == rule.id ||
                        bare == rule.ruleSet ||
                        bare == "${rule.ruleSet}.${rule.id}" ||
                        bare == "${rule.ruleSet}:${rule.id}" ||
                        bare in rule.aliases
                }
                .mapTo(sortedSetOf()) { it.id }
        }

        companion object {
            private val CATCH_ALL = setOf("ALL", "all", "All")
            private val PREFIX = Regex("detekt[.:]", RegexOption.IGNORE_CASE)
            private const val RULE_INDENT = 2
            private const val ALIAS_INDENT = 4
            private val RULE_KEY = Regex("^[A-Z][A-Za-z0-9]*:")
            private val RULE_SET_KEY = Regex("^[a-z][a-z-]*:")
            private val ALIAS_ENTRY = Regex("'([^']+)'")

            /** Reads the catalogue from the `detekt-core` jar on the classpath, and fails when it is not there. */
            fun load(): Catalogue {
                val resource =
                    checkNotNull(Catalogue::class.java.classLoader.getResource(RESOURCE)) {
                        "$RESOURCE is not on the test classpath; the build script of :code-rules must add detekt-core."
                    }
                return parse(resource.readText())
            }

            /** Parses [text], and fails when the result is implausible. */
            fun parse(text: String): Catalogue {
                val rules = mutableListOf<Rule>()
                var ruleSet = ""
                var rule: String? = null
                var aliases = emptySet<String>()

                fun flush() {
                    rule?.let { rules += Rule(ruleSet, it, aliases) }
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
                return Catalogue(rules).also(::verify)
            }

            private fun verify(catalogue: Catalogue) {
                val plausible =
                    catalogue.size >= MINIMUM_RULES && catalogue.ruleSetOf("TooGenericExceptionCaught") == "exceptions"
                check(plausible) {
                    "The detekt rule catalogue is implausible: ${catalogue.size} rules, or " +
                        "exceptions.TooGenericExceptionCaught is missing. The file format may have changed."
                }
            }
        }
    }

    private companion object {
        /**
         * The exceptions to the rule. An entry is the exception for one suppression in one file and must state why the
         * suppression is needed. The list is empty: build-logic holds no suppression of a detekt rule.
         */
        val ALLOWED: List<AllowedDetektSuppression> = emptyList()

        const val BUILD_LOGIC = "build-logic/"
        const val RESOURCE = "default-detekt-config.yml"
        const val CATCH_ALL_MARKER = "*"
        const val MINIMUM_RULES = 100

        /** The catalogue of the detekt version this build runs, read once. */
        val CATALOGUE: Catalogue by lazy { Catalogue.load() }
    }
}
