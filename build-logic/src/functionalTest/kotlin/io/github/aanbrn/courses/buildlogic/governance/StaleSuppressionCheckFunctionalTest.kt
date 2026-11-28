// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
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
        fixture.file(
            "lib/src/main/kotlin/fixture/Catching.kt",
            """
            $HEADER
            package fixture

            /** Catches broadly. */
            class Catching {
                /** Runs [action] and returns whether it completed. */
                @Suppress("TooGenericExceptionCaught")
                fun completes(action: () -> Unit): Boolean =
                    try {
                        action()
                        true
                    } catch (_: Exception) {
                        false
                    }
            }
            """
                .trimIndent() + "\n",
        )

        val result = fixture.run(":lib:checkStaleSuppressions")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.SUCCESS
        result.task(":lib:detektStaleSuppressionMain")?.outcome shouldBe TaskOutcome.SUCCESS
        fixture.read("lib/build/reports/staleSuppressions/main.txt") shouldBe ""
    }

    @Test
    fun `a suppression that silences nothing fails the check naming its path line and id`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.file(
            "lib/src/main/kotlin/fixture/Calm.kt",
            """
            $HEADER
            package fixture

            /** Never catches. */
            class Calm {
                /** Returns one. */
                @Suppress("TooGenericExceptionCaught")
                fun one(): Int = 1
            }
            """
                .trimIndent() + "\n",
        )

        val result = fixture.runAndFail(":lib:checkStaleSuppressions")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.FAILED
        result.output shouldContain "lib/src/main/kotlin/fixture/Calm.kt:7: @Suppress(\"TooGenericExceptionCaught\")"
    }

    @Test
    fun `every form of a needed detekt id passes and an IntelliJ id or a mention is ignored`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.file(
            "lib/src/main/kotlin/fixture/Forms.kt",
            """
            $HEADER
            package fixture

            /**
             * Needed suppressions in every form. A mention such as @Suppress("TooGenericExceptionCaught") in
             * documentation is not a suppression.
             */
            class Forms {
                /** The text of a mention in a string. */
                val mention: String = "@Suppress(\"TooGenericExceptionCaught\")"

                /** Runs [action] and returns whether it completed. */
                @Suppress("detekt:TooGenericExceptionCaught")
                fun prefixed(action: () -> Unit): Boolean =
                    try {
                        action()
                        true
                    } catch (_: Exception) {
                        false
                    }

                /** Runs [action] and returns whether it completed. */
                @Suppress("exceptions.TooGenericExceptionCaught")
                fun qualified(action: () -> Unit): Boolean =
                    try {
                        action()
                        true
                    } catch (_: Exception) {
                        false
                    }

                /** Returns one, with a suppression that only IntelliJ knows. */
                @Suppress("UnstableApiUsage")
                fun one(): Int = 1

                @Suppress("unused")
                private fun unusedHelper(): Int = 1
            }
            """
                .trimIndent() + "\n",
        )
        fixture.file(
            "lib/src/main/kotlin/fixture/Matching.kt",
            """
            $HEADER
            @file:Suppress("MatchingDeclarationName")

            package fixture

            /** The only declaration of a file that has another name. */
            class Other
            """
                .trimIndent() + "\n",
        )

        val result = fixture.run(":lib:checkStaleSuppressions")

        result.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.SUCCESS
        Regex("\"index\"").findAll(fixture.read("lib/build/staleSuppressions/main/manifest.json")).count() shouldBe 4

        val rerun = fixture.run(":lib:checkStaleSuppressions")

        rerun.task(":lib:detektStaleSuppressionMain")?.outcome shouldBe TaskOutcome.UP_TO_DATE
        rerun.task(":lib:checkStaleSuppressionsMain")?.outcome shouldBe TaskOutcome.UP_TO_DATE
    }

    @Test
    fun `every kind of stale suppression is reported and a needed one next to it is not`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.file(
            "lib/src/main/kotlin/fixture/Mixed.kt",
            """
            $HEADER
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
            """
                .trimIndent() + "\n",
        )
        fixture.file(
            "lib/src/main/kotlin/fixture/TwoSites.kt",
            """
            $HEADER
            package fixture

            /** One needed and one stale suppression of the same rule in one file. */
            class TwoSites {
                /** Runs [action] and returns whether it completed. */
                @Suppress("TooGenericExceptionCaught")
                fun needed(action: () -> Unit): Boolean =
                    try {
                        action()
                        true
                    } catch (_: Exception) {
                        false
                    }

                /** Returns one. */
                @Suppress("TooGenericExceptionCaught") // stale
                fun one(): Int = 1
            }
            """
                .trimIndent() + "\n",
        )
        fixture.file(
            "lib/src/main/kotlin/fixture/Stale.kt",
            """
            $HEADER
            @file:Suppress("MatchingDeclarationName")

            package fixture

            /** A declaration that matches the name of its file. */
            class Stale
            """
                .trimIndent() + "\n",
        )
        fixture.file(
            "lib/src/main/kotlin/fixture/Inactive.kt",
            """
            $HEADER
            package fixture

            /** A rule that detekt turns off by default. */
            class Inactive {
                /** Returns one. */
                @Suppress("RedundantVisibilityModifier")
                public fun one(): Int = 1
            }
            """
                .trimIndent() + "\n",
        )
        fixture.file(
            "lib/src/main/kotlin/fixture/Legacy.kt",
            """
            $HEADER
            package fixture

            /** The Java annotation, which detekt also honours. */
            class Legacy {
                /** Returns one. */
                @SuppressWarnings("TooGenericExceptionCaught")
                fun one(): Int = 1
            }
            """
                .trimIndent() + "\n",
        )
        fixture.file(
            "lib/src/test/kotlin/fixture/Excluded.kt",
            """
            $HEADER
            package fixture

            /** A test helper in a source set where the shared configuration turns the rule off. */
            class Excluded {
                @Suppress("UndocumentedPublicFunction")
                fun one(): Int = 1
            }
            """
                .trimIndent() + "\n",
        )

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

    /** The `path:line: @Annotation("id")` part of each stale suppression the verifier of [compilation] reported. */
    private fun reported(fixture: GradleFixture, compilation: String): List<String> =
        fixture
            .read("lib/build/reports/staleSuppressions/$compilation.txt")
            .lines()
            .filter { it.isNotBlank() }
            .map { it.substringBefore(" suppresses nothing") }

    private companion object {
        const val HEADER = GradleFixture.HEADER
    }
}
