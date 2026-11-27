// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.Konsist
import io.github.aanbrn.courses.architecture.catalogue.RejectionCatalogue
import io.github.aanbrn.courses.architecture.catalogue.generatedPages
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.readText
import kotlin.io.path.writeText
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * The rejection codes are a one-way public contract (D-17), so the set of them is unique, well-formed, traced to the
 * tests that prove each code and published as a committed page that cannot drift (D-34, TEST-15).
 *
 * - Every `RejectionCode("…")` literal of the contracts is unique across all modules and is lower-case kebab-case.
 * - Every code of the catalogue is referenced by at least one test, so a rule is never documented without a proof
 *   (T-03-41).
 * - The committed page `docs/catalogues/rejection-codes.md` equals the text that `./gradlew generateCatalogues`
 *   produces now, so the page is regenerated whenever a code, its rule or its tests change.
 *
 * The rules read the sources of the contracts and the tests of the backend. The scope sanity checks name codes that
 * must be found, so an empty or mislocated scope fails instead of passing every rule vacuously.
 */
class CatalogueArchitectureTest {
    private val contracts = RejectionCatalogue.productionContracts()
    private val literals = RejectionCatalogue.literals(contracts)

    @Test
    fun `the scopes of the catalogue find the codes and the tests of the walking skeleton`() {
        literals.map { it.code } shouldContain "course-full"
        literals.map { it.code } shouldContain "idempotency-key-reused"
        RejectionCatalogue.backendTests().files.shouldNotBeEmpty()
    }

    @Test
    fun `every rejection code is declared once`() {
        val duplicates =
            literals
                .groupBy { it.code }
                .filterValues { it.size > 1 }
                .map { (code, all) ->
                    "$code is declared ${all.size} times: ${all.joinToString { it.location }}"
                }

        duplicates shouldBe emptyList()
    }

    @Test
    fun `every rejection code is lower-case kebab-case`() {
        val malformed = literals.filterNot { KEBAB_CASE.matches(it.code) }.map { "${it.code} at ${it.location}" }

        malformed shouldBe emptyList()
    }

    @Test
    fun `every rejection code is referenced by at least one test`() {
        val rejections = RejectionCatalogue.rejections(contracts, RejectionCatalogue.backendTests())
        val untested =
            rejections.filter { it.tests.isEmpty() }.map { "${it.code} (${it.constant}) is referenced by no test" }

        // The catalogue must hold every code of the contracts, or the rule below would pass vacuously.
        rejections.map { it.code }.toSet() shouldBe literals.map { it.code }.toSet()
        untested shouldBe emptyList()
    }

    @Test
    fun `every rejection code states its rule`() {
        val unexplained =
            RejectionCatalogue.rejections(contracts, RejectionCatalogue.backendTests())
                .filter { it.rule.isBlank() }
                .map { "${it.code} (${it.constant}) has no KDoc sentence that states its rule" }

        unexplained shouldBe emptyList()
    }

    @Test
    fun `a code that no test references is listed with no test`(@TempDir directory: Path) {
        val rejections = probeRejections(directory, testSource = "package probe\n\nclass ProbeTest\n")
        val page = RejectionCatalogue.render(rejections, technical = emptyList())

        rejections.map { it.code } shouldBe listOf("no-seat")
        rejections.single().rule shouldBe "The probe has no seat left."
        rejections.single().command shouldBe "Probe"
        rejections.single().tests shouldBe emptyList()
        page shouldContain "`no-seat`"
        page shouldContain "| no test"
    }

    @Test
    fun `a test that names the constant, directly or through a helper, is listed for the code`(
        @TempDir directory: Path,
    ) {
        val rejections =
            probeRejections(
                directory,
                testSource =
                    """
                    package probe

                    class ProbeTest {
                        @Test
                        fun `the probe is full`() {
                            check(ProbeRejection.NO_SEAT.value.isNotEmpty())
                        }

                        @Test
                        fun `the probe is full through a helper`() {
                            check(FULL.value.isNotEmpty())
                        }

                        @Test
                        fun `the probe never mentions the constant but ProbeRejection.NO_SEAT in its name`() {
                            // ProbeRejection.NO_SEAT in a comment and in a string do not count.
                            check("ProbeRejection.NO_SEAT".isNotEmpty())
                        }

                        private companion object {
                            val FULL = ProbeRejection.NO_SEAT
                        }
                    }
                    """
                        .trimIndent(),
            )

        rejections.single().tests shouldBe
            listOf("ProbeTest: the probe is full", "ProbeTest: the probe is full through a helper")
    }

    @Test
    fun `the technical overload code is listed apart from the rejection codes`() {
        val technical = RejectionCatalogue.technicalCodes(contracts)

        technical.map { it.code } shouldBe listOf("command-overloaded")
        literals.map { it.code }.contains("command-overloaded") shouldBe false
    }

    @Test
    fun `the committed rejection codes page equals the generated page`() {
        val committed = ArchitectureScopes.repositoryRoot.resolve("docs/catalogues/rejection-codes.md").readText()

        committed shouldBe generatedPages().getValue("rejection-codes.md")
    }

    @Test
    fun `the generated page begins with the note that it is generated`() {
        generatedPages().getValue("rejection-codes.md") shouldStartWith
            "<!-- Generated by ./gradlew generateCatalogues; do not edit by hand. -->"
    }

    /** Reads the catalogue of a one-command probe whose test file holds [testSource]. */
    private fun probeRejections(directory: Path, testSource: String): List<RejectionCatalogue.RejectionEntry> {
        val sources = directory.resolve("contracts").createDirectories()
        sources
            .resolve("Probe.kt")
            .writeText(
                """
                package probe

                @Command(name = "Probe")
                class Probe

                object ProbeRejection {
                    /** The probe has no seat left. Further words are not part of the rule. */
                    val NO_SEAT: RejectionCode = RejectionCode("no-seat")
                }
                """
                    .trimIndent(),
            )
        val tests = directory.resolve("tests").createDirectories()
        tests.resolve("ProbeTest.kt").writeText(testSource)
        return RejectionCatalogue.rejections(
            Konsist.scopeFromExternalDirectory(sources.toString()),
            Konsist.scopeFromExternalDirectory(tests.toString()),
        )
    }

    private companion object {
        /** The format of a rejection code, the same as the check in the `RejectionCode` constructor. */
        val KEBAB_CASE = Regex("^[a-z][a-z0-9]*(-[a-z0-9]+)*$")
    }
}
