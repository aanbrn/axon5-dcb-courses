// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * No production source declares a function with a backticked name (TEST-15), because prose names belong to test sources
 * only.
 *
 * The rule reads the `main` source set of every backend, tooling and build-logic module. It searches the source text
 * through [KotlinCodeView], so a declaration that only appears in a comment or in a string is no violation.
 */
class ProductionFunctionNamingArchitectureTest {
    @Test
    fun `no production source declares a function with a backticked name`() {
        val production =
            ArchitectureScopes.kotlinSources().files.filter {
                ArchitectureScopes.sourceSetOf(it.path) == ArchitectureScopes.PRODUCTION_SOURCE_SET
            }
        val violations = production.flatMap { file ->
            backtickedFunctionNames(file.text).map { "${ArchitectureScopes.relativePath(file.path)}: $it" }
        }

        production.shouldNotBeEmpty()
        violations shouldBe emptyList()
    }

    @Test
    fun `a backticked function name in a production source is found, and a comment or a string is not`() {
        val source =
            """
            package probe

            // fun `in a comment`() {}
            val text = "fun `in a string`() {}"

            fun `declared in prose`() {}

            fun <T> List<T>.`an extension in prose`() {}

            fun ordinary() {}
            """
                .trimIndent()

        backtickedFunctionNames(source) shouldBe listOf("declared in prose", "an extension in prose")
    }

    /** The backticked function names that [source] declares, without backticks, comments and literals ignored. */
    private fun backtickedFunctionNames(source: String): List<String> =
        BACKTICKED_FUNCTION.findAll(KotlinCodeView.of(source)).map { it.groupValues[1] }.toList()

    private companion object {
        val BACKTICKED_FUNCTION = Regex("""\bfun\s+(?:<[^>\n]*>\s*)?(?:[\w.?<>, ]+\.)?`([^`\n]+)`""")
    }
}
