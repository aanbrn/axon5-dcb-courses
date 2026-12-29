// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import io.github.aanbrn.courses.architecture.catalogue.RuleCatalogue
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.github.aanbrn.courses.coderules.KotlinCodeView
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * A rule tag puts a test into the catalogue of the business rules (TEST-15, D-31): the `@Tag` names the requirement,
 * and the catalogue lists the test under it by its name, so the name is prose in business language.
 *
 * - Every test function of a decision test carries at least one requirement tag, on the function or on an enclosing
 *   class. The decision tests are the test classes of the slice packages, the sub-packages of `command.slice`, with the
 *   cases of the entity ID resolver of a slice, and the race, narrow-boundary, overload and idempotency tests of the
 *   command service, at every suite level. The root `command.slice` package belongs to no slice and holds shared
 *   helpers, such as the event names. Its tests are infrastructure tests: they carry no tag, so the catalogue shows
 *   only the tests that prove a rule.
 * - Every test function of a decision test and every `@Nested` class that encloses one has a backticked prose name.
 *
 * The rules name classes that must be in scope, so an empty or mislocated scope fails instead of passing every rule
 * vacuously. The probe tests run each rule over a synthetic source that violates it.
 */
class RuleTagArchitectureTest {
    private val decisionClasses: List<KoClassDeclaration> =
        ArchitectureScopes.backendTests()
            .slice { ArchitectureScopes.relativePath(it.path).startsWith("${BackendScopes.COMMAND_SERVICE_ROOT}/") }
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
        val unnamed = decisionTests.filterNot(::isNamedInProse).map { "${it.path}: ${it.label} is not named in prose" }

        unnamed shouldBe emptyList()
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

        functions.filterNot(::isNamedInProse).map { it.name } shouldBe listOf("camelCaseName", "a prose name inside")
    }

    private fun isDecisionTest(declaration: KoClassDeclaration): Boolean =
        declaration.containingFile.packagee?.name?.startsWith("${BackendScopes.SLICE_PACKAGE}.") == true ||
            DECISION_CLASS_NAME.matches(declaration.name)

    /**
     * Whether the function and every class around it, except the top-level one, have a backticked name. The source is
     * read through `KotlinCodeView`, so a name in a comment is never taken for the declared one.
     */
    private fun isNamedInProse(test: RuleCatalogue.TestFunction): Boolean {
        val classes =
            generateSequence(test.declaration.containingDeclaration as? KoClassDeclaration) {
                it.containingDeclaration as? KoClassDeclaration
            }
        return startsWithBacktick(FUNCTION_NAME_START, test.declaration.text) &&
            classes.toList().dropLast(1).all { startsWithBacktick(CLASS_NAME_START, it.text) }
    }

    private fun startsWithBacktick(pattern: Regex, declarationText: String): Boolean =
        pattern.find(KotlinCodeView.of(declarationText))?.groupValues?.get(1) == BACKTICK

    private fun probeFunctions(directory: Path, testSource: String): List<RuleCatalogue.TestFunction> {
        val tests = directory.resolve("src/test/kotlin").createDirectories()
        tests.resolve("ProbeTest.kt").writeText(testSource)
        val scope = Konsist.scopeFromExternalDirectory(tests.toString())
        return RuleCatalogue.testFunctions(scope.classes(includeNested = false))
    }

    private companion object {
        val FUNCTION_NAME_START = Regex("""\bfun\s+(?:<[^>\n]*>\s*)?(.)""")
        val CLASS_NAME_START = Regex("""\bclass\s+(.)""")
        const val BACKTICK = "`"

        /** The decision tests outside the slice packages: race, narrow-boundary, overload and idempotency tests. */
        val DECISION_CLASS_NAME = Regex("""(.*(Race|NarrowBoundaries|Overload).*)|(Idempotency.*)""")
    }
}
