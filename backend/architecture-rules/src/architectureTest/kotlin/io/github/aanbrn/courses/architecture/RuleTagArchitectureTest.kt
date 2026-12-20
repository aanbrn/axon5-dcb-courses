// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import io.github.aanbrn.courses.architecture.catalogue.RuleCatalogue
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Tests read as a business specification (TEST-15, D-31): the tests that prove a business rule carry the ID of the
 * requirement as a `@Tag`, and the tests of the decisions are named in business language.
 *
 * - Every test function of a decision test carries at least one requirement tag, on the function or on an enclosing
 *   class. The decision tests are the test classes of the slice packages, the sub-packages of `command.slice`, and the
 *   race, narrow-boundary, overload and idempotency tests of the command service, at every suite level. The root
 *   `command.slice` package belongs to no slice and holds shared helpers, such as the event names. Its tests, the test
 *   of the entity ID resolvers of the slices included, are infrastructure tests: they carry no tag, so the catalogue
 *   shows only the tests that prove a rule.
 * - Every test function of a decision test and every `@Nested` class that encloses one has a backticked prose name.
 * - No production source declares a function with a backticked name: prose names belong to test sources only.
 *
 * The rules name classes that must be in scope, so an empty or mislocated scope fails instead of passing every rule
 * vacuously. The probe tests run each rule over a synthetic source that violates it.
 */
class RuleTagArchitectureTest {
    private val decisionClasses: List<KoClassDeclaration> =
        ArchitectureScopes.backend()
            .slice { file ->
                file.path.contains("/${BackendScopes.COMMAND_SERVICE_ROOT}/") &&
                    ArchitectureScopes.sourceSetOf(file.path) in TEST_SOURCE_SETS
            }
            .classes(includeNested = false)
            .filter { declaration ->
                RuleCatalogue.testFunctions(listOf(declaration)).isNotEmpty() && isDecisionTest(declaration)
            }

    private val decisionTests = RuleCatalogue.testFunctions(decisionClasses)

    @Test
    fun `the scope finds the decision tests of every suite level`() {
        val names = decisionClasses.map { it.name }

        names shouldContain "SubscribeStudentTest"
        names shouldContain "UnsubscribeStudentTest"
        names shouldContain "CreateCourseTest"
        names shouldContain "RegisterStudentTest"
        names shouldContain "IdempotencyTest"
        names shouldContain "SubscribeRaceIntegrationTest"
        names shouldContain "NarrowBoundariesIntegrationTest"
        names shouldContain "OverloadIntegrationTest"
        names shouldContain "IdempotencyIntegrationTest"
        decisionTests.map { it.level }.toSet() shouldBe setOf("unit", "integration")
    }

    @Test
    fun `every decision test carries at least one requirement tag`() {
        val untagged = decisionTests.filter { it.tags.isEmpty() }.map { "${it.path}: ${it.label} carries no @Tag" }

        decisionTests.shouldNotBeEmpty()
        untagged shouldBe emptyList()
    }

    @Test
    fun `every decision test and every nested class of one has a backticked prose name`() {
        val unnamed =
            decisionTests
                .filterNot { (val proseName, val nestedProseNames) -> proseName && nestedProseNames }
                .map { "${it.path}: ${it.label} is not named in prose" }

        unnamed shouldBe emptyList()
    }

    @Test
    fun `no production source declares a function with a backticked name`() {
        val production =
            ArchitectureScopes.kotlinSources().files.filter {
                ArchitectureScopes.sourceSetOf(it.path) == ArchitectureScopes.PRODUCTION_SOURCE_SET
            }
        val violations = production.flatMap { file ->
            RuleCatalogue.backtickedFunctionNames(file.text).map {
                "${ArchitectureScopes.relativePath(file.path)}: $it"
            }
        }

        production.shouldNotBeEmpty()
        violations shouldBe emptyList()
    }

    @Test
    fun `a decision test class without any requirement tag fails the rule`(@TempDir directory: Path) {
        val functions =
            probeFunctions(
                directory,
                """
                package probe

                class ProbeTest {
                    @Test
                    @Tag("SUBS-05")
                    fun `a tagged rule`() {}

                    @Test
                    fun `an untagged rule`() {}
                }
                """
                    .trimIndent(),
            )

        functions.filter { it.tags.isEmpty() }.map { it.name } shouldBe listOf("an untagged rule")
    }

    @Test
    fun `a function without a backticked name and a nested class without one fail the rule`(@TempDir directory: Path) {
        val functions =
            probeFunctions(
                directory,
                """
                package probe

                class ProbeTest {
                    @Test
                    fun `a prose name`() {}

                    @Test
                    fun camelCaseName() {}

                    @Nested
                    inner class NestedWithoutProse {
                        @Test
                        fun `a prose name inside`() {}
                    }
                }
                """
                    .trimIndent(),
            )

        functions
            .filterNot { (val proseName, val nestedProseNames) -> proseName && nestedProseNames }
            .map { it.name } shouldBe listOf("camelCaseName", "a prose name inside")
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

        RuleCatalogue.backtickedFunctionNames(source) shouldBe listOf("declared in prose", "an extension in prose")
    }

    private fun isDecisionTest(declaration: KoClassDeclaration): Boolean =
        declaration.containingFile.packagee?.name?.startsWith("${BackendScopes.SLICE_PACKAGE}.") == true ||
            DECISION_CLASS_NAME.matches(declaration.name)

    private fun probeFunctions(directory: Path, testSource: String): List<RuleCatalogue.TestFunction> {
        val tests = directory.resolve("src/test/kotlin").createDirectories()
        tests.resolve("ProbeTest.kt").writeText(testSource)
        val scope = Konsist.scopeFromExternalDirectory(tests.toString())
        return RuleCatalogue.testFunctions(scope.classes(includeNested = false))
    }

    private companion object {
        val TEST_SOURCE_SETS = setOf("test", "componentTest", "integrationTest")

        /** The decision tests outside the slice packages: race, narrow-boundary, overload and idempotency tests. */
        val DECISION_CLASS_NAME = Regex("""(.*(Race|NarrowBoundaries|Overload).*)|(Idempotency.*)""")
    }
}
