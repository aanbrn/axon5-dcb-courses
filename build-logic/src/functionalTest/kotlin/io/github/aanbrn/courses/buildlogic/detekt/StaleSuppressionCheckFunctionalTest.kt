// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.detekt

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.nio.file.Path
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves that `checkStaleSuppressions` keeps a suppression of a detekt rule only while detekt still reports a finding
 * of that rule where it stands.
 */
class StaleSuppressionCheckFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `a suppression that silences a real finding passes`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.source(
            "lib/src/main/kotlin/fixture/Catching.kt",
            """
            package fixture

            /** Catches broadly. */
            class Catching {
                /** Runs [action] and wraps its failure. */
                @Suppress("TooGenericExceptionCaught")
                fun completes(action: () -> Unit) {
                    try {
                        action()
                    } catch (e: Exception) {
                        throw IllegalStateException("The action failed.", e)
                    }
                }
            }
            """,
        )

        val result = fixture.run(":lib:checkStaleSuppressions")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.SUCCESS
        result.task(":lib:detektStaleSuppressionMain")?.outcome shouldBe TaskOutcome.SUCCESS
        fixture.read("lib/build/reports/staleSuppressions/main.txt") shouldBe ""
        result.output shouldNotContain "[TooGenericExceptionCaught]"
    }

    @Test
    fun `a suppression that silences nothing fails the check naming its path line and id`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.source(
            "lib/src/main/kotlin/fixture/Calm.kt",
            """
            package fixture

            /** Never catches. */
            class Calm {
                /** Returns [value] plus one. */
                @Suppress("TooGenericExceptionCaught")
                fun next(value: Int): Int = value + 1
            }
            """,
        )

        val result = fixture.runAndFail(":lib:checkStaleSuppressions")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "lib/src/main/kotlin/fixture/Calm.kt:7: @Suppress(\"TooGenericExceptionCaught\")"
    }

    @Test
    fun `every form of a needed detekt id passes and an IntelliJ id or a mention is ignored`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.writeNeededForms()

        val result = fixture.run(":lib:checkStaleSuppressions")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.SUCCESS
        Regex("\"index\"").findAll(fixture.read("lib/build/staleSuppressions/main/manifest.json")).count() shouldBe
            NEEDED_FORM_VARIANTS

        val rerun = fixture.run(":lib:checkStaleSuppressions")

        rerun.task(":lib:detektStaleSuppressionMain")?.outcome shouldBe TaskOutcome.UP_TO_DATE
        rerun.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.UP_TO_DATE
    }

    @Test
    fun `every kind of stale suppression is reported and a needed one next to it is not`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.writeStaleCases()

        val result = fixture.runAndFail(":lib:checkStaleSuppressions", "--continue")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.FAILED
        result.task(":lib:checkStaleSuppressionsTest")?.outcome shouldBe TaskOutcome.FAILED
        reported(fixture, "main") + reported(fixture, "test") shouldContainExactlyInAnyOrder
            listOf(
                "lib/src/main/kotlin/fixture/Mixed.kt:7: @Suppress(\"SwallowedException\")",
                "lib/src/main/kotlin/fixture/TwoSites.kt:17: @Suppress(\"TooGenericExceptionCaught\")",
                "lib/src/main/kotlin/fixture/Stale.kt:2: @Suppress(\"MatchingDeclarationName\")",
                "lib/src/main/kotlin/fixture/Inactive.kt:7: @Suppress(\"RedundantVisibilityModifier\")",
                "lib/src/main/kotlin/fixture/Legacy.kt:7: @SuppressWarnings(\"TooGenericExceptionCaught\")",
                "lib/src/main/kotlin/fixture/Grouped.kt:7: @Suppress(\"TooGenericExceptionCaught\")",
                "lib/src/main/kotlin/fixture/Grouped.kt:11: @Suppress(\"style\")",
                "lib/src/main/kotlin/fixture/Grouped.kt:15: @kotlin.Suppress(\"TooGenericExceptionCaught\")",
                "lib/src/test/kotlin/fixture/Excluded.kt:6: @Suppress(\"UndocumentedPublicFunction\")",
            )
    }

    @Test
    fun `a module without a detekt suppression runs no extra analysis`() {
        val fixture = GradleFixture.standard(projectDir)

        val result = fixture.run(":lib:checkStaleSuppressions")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.SUCCESS
        result.task(":lib:detektStaleSuppressionMain")?.outcome shouldBe TaskOutcome.NO_SOURCE
        result.task(":lib:detektStaleSuppressionTest")?.outcome shouldBe TaskOutcome.NO_SOURCE
    }

    @Test
    fun `check depends on the gate of every compilation`() {
        val fixture = GradleFixture.standard(projectDir)

        val result = fixture.run(":lib:check", "--dry-run")

        result.output shouldContain ":lib:checkStaleSuppressions SKIPPED"
        result.output shouldContain ":lib:checkStaleSuppressionsMain SKIPPED"
        result.output shouldContain ":lib:checkStaleSuppressionsTest SKIPPED"
    }

    /** Writes `path` below the fixture root, behind the SPDX header every Kotlin file starts with. */
    private fun GradleFixture.source(path: String, body: String) {
        file(path, "$HEADER\n" + body.trimIndent() + "\n")
    }

    /** Writes sources whose suppressions each silence a real finding or are no detekt suppression. */
    private fun GradleFixture.writeNeededForms() {
        source(
            "lib/src/main/kotlin/fixture/Forms.kt",
            """
            package fixture

            /**
             * Needed suppressions in every form. A mention such as @Suppress("TooGenericExceptionCaught") in
             * documentation is not a suppression.
             */
            class Forms {
                /** The text of a mention in a string. */
                val mention: String = "@Suppress(\"TooGenericExceptionCaught\")"

                /** Runs [action] and wraps its failure. */
                @Suppress("detekt:TooGenericExceptionCaught")
                fun prefixed(action: () -> Unit) {
                    try {
                        action()
                    } catch (e: Exception) {
                        throw IllegalStateException("The action failed.", e)
                    }
                }

                /** Runs [action] and wraps its failure. */
                @Suppress("exceptions.TooGenericExceptionCaught")
                fun qualified(action: () -> Unit) {
                    try {
                        action()
                    } catch (e: Exception) {
                        throw IllegalStateException("The action failed.", e)
                    }
                }

                /** Returns [value] plus one, with a suppression that only IntelliJ knows. */
                @Suppress("UnstableApiUsage")
                fun next(value: Int): Int = value + 1

                @Suppress("unused")
                private fun unusedHelper(value: Int): Int = value + 1
            }
            """,
        )
        writeNeededWrappedForms()
        source(
            "lib/src/main/kotlin/fixture/Matching.kt",
            """
            @file:Suppress("MatchingDeclarationName")

            package fixture

            /** The only declaration of a file that has another name. */
            class Other
            """,
        )
    }

    /**
     * Writes needed suppressions in array forms and under a rule-set id, next to mentions in a multi-dollar string, in
     * a nested comment and after a backticked name with an apostrophe.
     */
    private fun GradleFixture.writeNeededWrappedForms() {
        source(
            "lib/src/main/kotlin/fixture/Wrapped.kt",
            """
            package fixture

            /** Needed suppressions that need the parser of the compiler. */
            class Wrapped {
                /** Runs [action] and wraps its failure. */
                @[Suppress("TooGenericExceptionCaught")]
                fun grouped(action: () -> Unit) {
                    try {
                        action()
                    } catch (e: Exception) {
                        throw IllegalStateException("The action failed.", e)
                    }
                }

                /** Runs [action] and wraps its failure. */
                @Suppress("exceptions")
                fun ruleSet(action: () -> Unit) {
                    try {
                        action()
                    } catch (e: Exception) {
                        throw IllegalStateException("The action failed.", e)
                    }
                }

                /** A mention in a multi-dollar string. */
                val template: String = $$"A $ before @Suppress(\"TooGenericExceptionCaught\")"

                /* A nested /* comment with @Suppress("TooGenericExceptionCaught") */ that goes on. */

                /** Returns [value]. */
                @Suppress("FunctionNaming")
                fun `keeps the author's value`(value: Int): Int = value // @Suppress("TooGenericExceptionCaught")
            }
            """,
        )
        source(
            "lib/src/main/kotlin/fixture/Grouping.kt",
            """
            @file:[Suppress("MatchingDeclarationName")]

            package fixture

            /** The only declaration of a file that has another name, under an array form. */
            class Another
            """,
        )
    }

    /** Writes sources with one kind of stale suppression each, next to one needed suppression. */
    private fun GradleFixture.writeStaleCases() {
        source(
            "lib/src/main/kotlin/fixture/Mixed.kt",
            """
            package fixture

            /** Rethrows what it catches. */
            class Mixed {
                /** Runs [action] and rethrows its failure. */
                @Suppress("TooGenericExceptionCaught", "SwallowedException") // mixed
                fun rethrows(action: () -> Unit) {
                    try {
                        action()
                    } catch (e: Exception) {
                        throw IllegalStateException(e)
                    }
                }
            }
            """,
        )
        source(
            "lib/src/main/kotlin/fixture/TwoSites.kt",
            """
            package fixture

            /** One needed and one stale suppression of the same rule in one file. */
            class TwoSites {
                /** Runs [action] and wraps its failure. */
                @Suppress("TooGenericExceptionCaught")
                fun needed(action: () -> Unit) {
                    try {
                        action()
                    } catch (e: Exception) {
                        throw IllegalStateException("The action failed.", e)
                    }
                }

                /** Returns [value] plus one. */
                @Suppress("TooGenericExceptionCaught") // stale
                fun next(value: Int): Int = value + 1
            }
            """,
        )
        writeInactiveCases()
        writeFormCases()
    }

    /** Writes stale suppressions in an array form, under a rule-set id and in a named array. */
    private fun GradleFixture.writeFormCases() {
        source(
            "lib/src/main/kotlin/fixture/Grouped.kt",
            """
            package fixture

            /** Stale suppressions in three more forms. */
            class Grouped {
                /** Returns [value] plus one. */
                @[Suppress("TooGenericExceptionCaught")]
                fun grouped(value: Int): Int = value + 1

                /** Returns [value] plus one. */
                @Suppress("style")
                fun ruleSet(value: Int): Int = value + 1

                /** Returns [value] plus one. */
                @kotlin.Suppress(names = ["TooGenericExceptionCaught"])
                fun named(value: Int): Int = value + 1
            }
            """,
        )
    }

    /** Writes the stale suppressions of a matching file name, an inactive rule and an excluded rule. */
    private fun GradleFixture.writeInactiveCases() {
        source(
            "lib/src/main/kotlin/fixture/Stale.kt",
            """
            @file:Suppress("MatchingDeclarationName")

            package fixture

            /** A declaration that matches the name of its file. */
            class Stale
            """,
        )
        source(
            "lib/src/main/kotlin/fixture/Inactive.kt",
            """
            package fixture

            /** A rule that detekt turns off by default. */
            class Inactive {
                /** Returns [value] plus one. */
                @Suppress("RedundantVisibilityModifier")
                public fun next(value: Int): Int = value + 1
            }
            """,
        )
        source(
            "lib/src/main/kotlin/fixture/Legacy.kt",
            """
            package fixture

            /** The Java annotation, which detekt also honours. */
            class Legacy {
                /** Returns [value] plus one. */
                @SuppressWarnings("TooGenericExceptionCaught")
                fun next(value: Int): Int = value + 1
            }
            """,
        )
        source(
            "lib/src/test/kotlin/fixture/Excluded.kt",
            """
            package fixture

            /** A test helper in a source set where the shared configuration turns the rule off. */
            class Excluded {
                @Suppress("UndocumentedPublicFunction")
                fun next(value: Int): Int = value + 1
            }
            """,
        )
    }

    /** The `path:line: @Annotation("id")` part of each stale suppression the verifier of [compilation] reported. */
    private fun reported(fixture: GradleFixture, compilation: String): List<String> =
        fixture
            .read("lib/build/reports/staleSuppressions/$compilation.txt")
            .lines()
            .filter { it.isNotBlank() }
            .map { it.substringBefore(" suppresses nothing") }

    private companion object {
        const val HEADER = GradleFixture.HEADER
        const val NEEDED_FORM_VARIANTS = 8
    }
}
