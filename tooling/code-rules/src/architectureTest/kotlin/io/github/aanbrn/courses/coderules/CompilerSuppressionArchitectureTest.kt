// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import com.lemonappdev.konsist.api.verify.assertTrue
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.io.path.readText
import org.junit.jupiter.api.Test

/**
 * No source suppresses a Kotlin compiler diagnostic (quick task 261127-vvk).
 *
 * Quick task 261127-va6 measured that no gate reports a compiler-diagnostic suppression that has gone stale: Qodana,
 * the compiler with `allWarningsAsErrors` and detekt all stay silent. Such a suppression can therefore outlive its
 * cause and hide the next real diagnostic at the same spot, so the project forbids them instead of trying to detect
 * redundancy. The rule fails on any `@Suppress`, `@file:Suppress` or `@kotlin.Suppress`, with any use-site target,
 * whose string-literal id names a compiler diagnostic. It scans two scopes: every Kotlin source below a `src` directory
 * of the repository (the backend, tooling and build-logic modules, every test suite and the functional tests), and
 * every Kotlin script (the root and module build scripts, the settings scripts, the precompiled script plugins of
 * build-logic and the CI init scripts), which Konsist does not collect and the build hands over to
 * `ArchitectureScopes.kotlinScripts`.
 *
 * Which ids count follows the K2 frontend of Kotlin 2.5.0, which reads only string-literal arguments of
 * `kotlin.Suppress`, keeps the catch-all keys `warnings`, `infos` and `errors` as written and upper-cases every other
 * id with the root locale before it compares the id with a diagnostic name. A diagnostic name is therefore matched in
 * any letter case. Of the 1206 diagnostic names of the K2 containers, four have no underscore: `DEPRECATION`,
 * `REDECLARATION`, `SYNTAX` and `UNSUPPORTED`. The rule treats as a compiler id snake case in any letter case, a single
 * all-capitals word other than `ALL` (IntelliJ's suppress-everything id), those four names in any letter case, and the
 * three catch-all keys. IntelliJ, detekt and ktlint ids do not match: they are PascalCase, lower-case words that no
 * diagnostic is named after (`unused`), or prefixed (`detekt:MagicNumber`, `ktlint:standard:max-line-length`).
 *
 * A real exception goes into [ALLOWED] as an entry of one path and one id with a reason that says why the diagnostic
 * cannot be fixed. The entry admits only that suppression, and an entry that no longer matches a suppression fails the
 * rule. The annotations are read through [SuppressAnnotation] from the syntax tree of the compiler, a script with the
 * grammar of a script, so an array form such as `@file:[Suppress(...)]` counts and an annotation that only appears in a
 * comment or a string, such as this KDoc, is not a suppression.
 */
class CompilerSuppressionArchitectureTest {
    @Test
    fun `no Kotlin source suppresses a compiler diagnostic`() {
        ArchitectureScopes.kotlinSources().files.assertTrue(strict = true) { file ->
            val violations = violationsIn(ArchitectureScopes.relativePath(file.path), file.text)
            violations.forEach { addFailureReason(it) }
            violations.isEmpty()
        }
    }

    @Test
    fun `no Kotlin script suppresses a compiler diagnostic`() {
        val scripts = ArchitectureScopes.kotlinScripts()

        val violations = scripts.flatMap { script ->
            violationsIn(ArchitectureScopes.relativePath(script.toString()), script.readText())
        }

        withClue("no Kotlin script was found") { scripts.shouldNotBeEmpty() }
        violations.shouldBeEmpty()
    }

    @Test
    fun `every allowlist entry names a suppression that still exists`() {
        val found =
            ArchitectureScopes.kotlinSources().files.flatMap { file ->
                foundIn(ArchitectureScopes.relativePath(file.path), file.text)
            } +
                ArchitectureScopes.kotlinScripts().flatMap { script ->
                    foundIn(ArchitectureScopes.relativePath(script.toString()), script.readText())
                }

        val stale = ALLOWED.filter { (val path, val id) ->
            found.none { (val foundPath = path, val foundId = id) -> foundPath == path && foundId == id }
        }

        withClue("the allowlist holds an entry that matches no suppression") { stale.shouldBeEmpty() }
    }

    @Test
    fun `a suppression of a compiler diagnostic is reported with its path, line and id`() {
        val source =
            """
            package fixture

            @Suppress("UNCHECKED_CAST")
            val x = 1

            """
                .trimIndent()
        val fileLevel =
            """
            @file:Suppress("TooGenericExceptionCaught", "unchecked_cast")
            val y = 2

            """
                .trimIndent()

        val violations = violationsIn("fixture/Sample.kt", source, emptyList())
        val fileViolations = violationsIn("fixture/Sample.kt", fileLevel, emptyList())

        violations shouldHaveSize 1
        violations.single() shouldContain "fixture/Sample.kt:3"
        violations.single() shouldContain "UNCHECKED_CAST"
        fileViolations shouldHaveSize 1
        fileViolations.single() shouldContain "unchecked_cast"
        fileViolations.single() shouldNotContain "TooGenericExceptionCaught"
    }

    @Test
    fun `a suppression in an array form is reported`() {
        val declaration =
            """
            @[Suppress("UNCHECKED_CAST")]
            val x = 1
            """
                .trimIndent()
        val fileLevel =
            """
            @file:[Suppress("UNCHECKED_CAST")]
            val y = 2
            """
                .trimIndent()

        violationsIn("fixture/Sample.kt", declaration, emptyList()) shouldHaveSize 1
        violationsIn("fixture/Sample.kt", fileLevel, emptyList()) shouldHaveSize 1
    }

    @Test
    fun `an annotated expression in an argument of a top-level call is reported in a script`() {
        val source =
            """
            val names = listOf("a")
            names.forEach { name -> @Suppress("UNCHECKED_CAST") (name as String) }
            """
                .trimIndent()

        val violations = violationsIn("fixture/sample.gradle.kts", source, emptyList())

        violations shouldHaveSize 1
        violations.single() shouldContain "fixture/sample.gradle.kts:2"
    }

    @Test
    fun `a compiler diagnostic id is recognised in every spelling the compiler accepts`() {
        listOf(
                "UNCHECKED_CAST",
                "UNUSED_PARAMETER",
                "unchecked_cast",
                "Unchecked_Cast",
                " UNCHECKED_CAST ",
                "DEPRECATION",
                "deprecation",
                "Redeclaration",
                "SYNTAX",
                "UNSUPPORTED",
                "warnings",
                "infos",
                "errors",
            )
            .forEach { id -> withClue(id) { isCompilerDiagnosticId(id) shouldBe true } }
    }

    @Test
    fun `IntelliJ, detekt and ktlint ids are not compiler diagnostic ids`() {
        listOf(
                "TooGenericExceptionCaught",
                "MatchingDeclarationName",
                "SwallowedException",
                "UnstableApiUsage",
                "ConvertCallChainIntoSequence",
                "RedundantVisibilityModifier",
                "SpellCheckingInspection",
                "unused",
                "ALL",
                "all",
                "detekt:MagicNumber",
                "detekt.style.MagicNumber",
                "ktlint:standard:max-line-length",
            )
            .forEach { id -> withClue(id) { isCompilerDiagnosticId(id) shouldBe false } }
    }

    @Test
    fun `a compiler id in a comment or a string literal is not a suppression`() {
        val source =
            """
            // @Suppress("UNCHECKED_CAST")
            /** @Suppress("UNCHECKED_CAST") */
            val text = "@Suppress(\"UNCHECKED_CAST\")"

            """
                .trimIndent()

        violationsIn("fixture/Sample.kt", source, emptyList()).shouldBeEmpty()
    }

    @Test
    fun `an allowlist entry admits only the suppression it names`() {
        val source =
            """
            @Suppress("UNCHECKED_CAST")
            val x = 1

            """
                .trimIndent()
        val admitting =
            AllowedCompilerSuppression("fixture/Sample.kt", "UNCHECKED_CAST", "The cast is checked by a contract.")
        val otherPath =
            AllowedCompilerSuppression("fixture/Other.kt", "UNCHECKED_CAST", "The cast is checked by a contract.")
        val otherId =
            AllowedCompilerSuppression("fixture/Sample.kt", "UNUSED_PARAMETER", "The parameter is an override.")

        violationsIn("fixture/Sample.kt", source, listOf(admitting)).shouldBeEmpty()
        violationsIn("fixture/Sample.kt", source, listOf(otherPath)) shouldHaveSize 1
        violationsIn("fixture/Sample.kt", source, listOf(otherId)) shouldHaveSize 1
    }

    @Test
    fun `an allowlist entry without a reason is rejected`() {
        shouldThrow<IllegalArgumentException> { AllowedCompilerSuppression("fixture/Sample.kt", "UNCHECKED_CAST", " ") }
    }

    /** A compiler-diagnostic id that one `@Suppress` annotation of [path] names on [line]. */
    private data class FoundSuppression(val path: String, val line: Int, val id: String)

    /**
     * An exception to the rule: the suppression of [id] in the file at [path].
     *
     * @property path the repository-relative path of the file, with `/` separators
     * @property id the id exactly as it is written in the annotation
     * @property reason why the diagnostic cannot be fixed; never blank
     */
    private data class AllowedCompilerSuppression(val path: String, val id: String, val reason: String) {
        init {
            require(reason.isNotBlank()) { "The allowlist entry for $path and $id needs a reason." }
        }
    }

    /** The compiler-diagnostic suppressions of [source], the text of the file at [path]. */
    private fun foundIn(path: String, source: String): List<FoundSuppression> =
        SuppressAnnotation.findIn(source, script = path.endsWith(".kts")).flatMap { (val line, val ids) ->
            ids.filter(::isCompilerDiagnosticId).map { id -> FoundSuppression(path, line, id) }
        }

    /** The messages for the compiler-diagnostic suppressions of [source] that no entry of [allowed] admits. */
    private fun violationsIn(
        path: String,
        source: String,
        allowed: List<AllowedCompilerSuppression> = ALLOWED,
    ): List<String> =
        foundIn(path, source)
            .filterNot { (val foundPath = path, val foundId = id) ->
                allowed.any { (val allowedPath = path, val allowedId = id) ->
                    allowedPath == foundPath && allowedId == foundId
                }
            }
            .map { (val foundPath = path, val line, val id) ->
                "$foundPath:$line: @Suppress(\"$id\") suppresses a Kotlin compiler diagnostic; " +
                    "fix the code, or allow it with a reason in CompilerSuppressionArchitectureTest.ALLOWED"
            }

    private companion object {
        /**
         * The exceptions to the rule. An entry is the exception for one suppression in one file and must state why the
         * diagnostic cannot be fixed. The list is empty: no suppression of a compiler diagnostic exists.
         */
        val ALLOWED: List<AllowedCompilerSuppression> = emptyList()

        /** The suppression keys that the K2 frontend keeps as written instead of upper-casing them. */
        val CATCH_ALL_KEYS: Set<String> = setOf("warnings", "infos", "errors")

        /** The four diagnostic names of the K2 containers of Kotlin 2.5.0 that have no underscore. */
        val SINGLE_WORD_DIAGNOSTICS: Set<String> = setOf("DEPRECATION", "REDECLARATION", "SYNTAX", "UNSUPPORTED")

        /** IntelliJ's suppress-everything id, which is no compiler diagnostic although it is a capitals word. */
        const val SUPPRESS_ALL = "ALL"

        /** Letters and digits joined by one or more underscores: the shape of every multi-word diagnostic name. */
        val SNAKE_CASE = Regex("[A-Za-z0-9]+(?:_+[A-Za-z0-9]+)+")

        /** A word of capitals only, of two or more characters. */
        val CAPITALS_WORD = Regex("[A-Z]{2,}")

        /** A word of letters only. */
        val LETTERS_WORD = Regex("[A-Za-z]+")

        /**
         * Whether the compiler would match [id], the text of a suppression argument, with a diagnostic name.
         *
         * The id is trimmed first. It counts as a diagnostic in the spellings that the class KDoc lists.
         */
        fun isCompilerDiagnosticId(id: String): Boolean {
            val trimmed = id.trim()
            return trimmed in CATCH_ALL_KEYS ||
                SNAKE_CASE.matches(trimmed) ||
                (CAPITALS_WORD.matches(trimmed) && trimmed != SUPPRESS_ALL) ||
                (LETTERS_WORD.matches(trimmed) && trimmed.uppercase() in SINGLE_WORD_DIAGNOSTICS)
        }
    }
}
