// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.Konsist
import io.github.aanbrn.courses.architecture.catalogue.RejectionCatalogue
import io.github.aanbrn.courses.architecture.catalogue.Requirement
import io.github.aanbrn.courses.architecture.catalogue.RequirementSection
import io.github.aanbrn.courses.architecture.catalogue.RuleCatalogue
import io.github.aanbrn.courses.architecture.catalogue.generatedPages
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeLessThan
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
 * tests that prove each code and published as a committed page that cannot drift (D-34, TEST-15). The business rules
 * are traced the same way: every test that proves a requirement carries its ID as a `@Tag` (D-31).
 *
 * - Every `RejectionCode("…")` literal of the contracts is unique across all modules and is lower-case kebab-case.
 * - Every code of the catalogue is referenced by at least one test, so a rule is never documented without a proof
 *   (T-03-41).
 * - The committed page `docs/catalogues/rejection-codes.md` equals the text that `./gradlew generateCatalogues`
 *   produces now, so the page is regenerated whenever a code, its rule or its tests change. The generator fails when
 *   the KDoc of `RejectionCode` does not say how stable a code is.
 *
 * - The committed page `docs/catalogues/business-rules.md` equals the text that the generator produces now and lists
 *   each requirement with the tests tagged with it. The generator fails on a tag that names no requirement of
 *   `.planning/REQUIREMENTS.md` and on a catalogue without any tagged test.
 * - A requirement ID in a tag has the form of `Requirements.ID_FORMAT` and exists in `REQUIREMENTS.md` with the same
 *   case.
 * - A domain requirement (COURSE, STUD, SUBS, XFER, WAIT, IDEM) that is marked complete has at least one tagged test.
 *
 * The rules read the sources of the contracts and the tests of the backend. The scope sanity checks name codes that
 * must be found, so an empty or mislocated scope fails instead of passing every rule vacuously.
 */
class CatalogueArchitectureTest {
    private val contracts = ArchitectureScopes.contractsProduction()
    private val literals = RejectionCatalogue.literals(contracts)

    @Test
    fun `the scopes of the catalogue find the codes and the tests of the walking skeleton`() {
        literals.map { it.code } shouldContain "course-full"
        literals.map { it.code } shouldContain "idempotency-key-reused"
        ArchitectureScopes.backendTests().files.shouldNotBeEmpty()
    }

    @Test
    fun `every rejection code is declared once`() {
        val duplicates =
            literals
                .groupBy { it.code }
                .filterValues { it.size > 1 }
                .map { [code, all] ->
                    "$code is declared ${all.size} times: ${all.joinToString { it.location }}"
                }

        duplicates shouldBe emptyList()
    }

    @Test
    fun `every rejection code is lower-case kebab-case`() {
        val malformed =
            literals.filterNot { KEBAB_CASE.matches(it.code) }.map { (val code, val location) -> "$code at $location" }

        malformed shouldBe emptyList()
    }

    @Test
    fun `every rejection code is referenced by at least one test`() {
        val rejections = RejectionCatalogue.rejections(contracts, ArchitectureScopes.backendTests())
        val untested =
            rejections
                .filter { it.tests.isEmpty() }
                .map { (val code, val constant) -> "$code ($constant) is referenced by no test" }

        // The catalogue must hold every code of the contracts, or the rule below would pass vacuously.
        rejections.map { it.code }.toSet() shouldBe literals.map { it.code }.toSet()
        untested shouldBe emptyList()
    }

    @Test
    fun `every rejection code states its rule`() {
        val unexplained =
            RejectionCatalogue.rejections(contracts, ArchitectureScopes.backendTests())
                .filter { it.rule.isBlank() }
                .map { (val code, val constant) -> "$code ($constant) has no KDoc sentence that states its rule" }

        unexplained shouldBe emptyList()
    }

    @Test
    fun `a code that no test references is listed with no test`(@TempDir directory: Path) {
        val rejections =
            probeRejections(
                directory,
                testSource =
                    """
                    package probe

                    class ProbeTest

                    """
                        .trimIndent(),
            )
        val page = RejectionCatalogue.render("A code is stable.", rejections, technical = emptyList())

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

    @Test
    fun `the committed business rules page equals the generated page`() {
        val committed = ArchitectureScopes.repositoryRoot.resolve("docs/catalogues/business-rules.md").readText()

        committed shouldBe generatedPages().getValue("business-rules.md")
    }

    @Test
    fun `the generated business rules page begins with the note that it is generated`() {
        generatedPages().getValue("business-rules.md") shouldStartWith
            "<!-- Generated by ./gradlew generateCatalogues; do not edit by hand. -->"
    }

    @Test
    fun `the business rules page lists a requirement with the tests tagged with it and their level and file`() {
        val page = generatedPages().getValue("business-rules.md")

        page shouldContain "`IDEM-04`"
        page shouldContain "unit: [TypeIdVectorsTest: "
        page shouldContain "](../../backend/contracts/kernel/src/test/kotlin/"
        page shouldContain "integration: [SubscribeRaceIntegrationTest: "
        page shouldContain "<!-- vale off -->"
        page shouldContain "<!-- vale on -->"
    }

    @Test
    fun `every tag of the backend tests names a requirement of the requirements file`() {
        val requirements = RuleCatalogue.requirementSections().flatMap { it.requirements }
        val tagged = RuleCatalogue.taggedTests(ArchitectureScopes.backendTests())

        requirements.map { it.id } shouldContain "SUBS-05"
        tagged.shouldNotBeEmpty()
        RuleCatalogue.unknownTags(tagged, requirements) shouldBe emptyList()
    }

    @Test
    fun `every domain requirement that is marked complete has a tagged test`() {
        val requirements = RuleCatalogue.requirementSections().flatMap { it.requirements }
        val tagged = RuleCatalogue.taggedTests(ArchitectureScopes.backendTests())

        requirements.single { it.id == "IDEM-04" }.complete shouldBe true
        RuleCatalogue.untestedCompleteRequirements(requirements, tagged).map {
            "${it.id} is marked complete and has no tagged test"
        } shouldBe emptyList()
    }

    @Test
    fun `a tag with an unknown or wrongly cased ID fails with the file and the tag`(@TempDir directory: Path) {
        val tagged =
            probeTagged(
                directory,
                """
                package probe

                class ProbeTest {
                    @Test
                    @Tag("SUBS-05")
                    fun `a known rule`() {}

                    @Test
                    @Tag("subs-05")
                    fun `a lower-case rule`() {}

                    @Test
                    @Tag("SUBS-5")
                    fun `a one-number rule`() {}

                    @Test
                    @Tag("NOPE-01")
                    fun `an unknown rule`() {}
                }
                """
                    .trimIndent(),
            )

        val problems =
            RuleCatalogue.unknownTags(tagged, listOf(Requirement("SUBS-05", complete = true, text = "Capacity")))

        problems.size shouldBe UNKNOWN_PROBE_TAGS
        problems.forEach { it shouldContain "ProbeTest.kt" }
        problems.joinToString("\n") shouldContain "'subs-05'"
        problems.joinToString("\n") shouldContain "'SUBS-5'"
        problems.joinToString("\n") shouldContain "'NOPE-01'"
    }

    @Test
    fun `a domain requirement marked complete without a tagged test fails naming the ID`(@TempDir directory: Path) {
        val tagged =
            probeTagged(
                directory,
                """
                package probe

                class ProbeTest {
                    @Test
                    @Tag("SUBS-05")
                    fun `a known rule`() {}
                }
                """
                    .trimIndent(),
            )
        val requirements =
            listOf(
                Requirement("SUBS-05", complete = true, text = "Capacity"),
                Requirement("SUBS-06", complete = true, text = "Unsubscribe"),
                Requirement("WAIT-01", complete = false, text = "Waiting list"),
                Requirement("INFRA-01", complete = true, text = "Build"),
            )

        RuleCatalogue.untestedCompleteRequirements(requirements, tagged).map { it.id } shouldBe listOf("SUBS-06")
    }

    @Test
    fun `a tag on a nested class applies to its functions and the page groups tests by section`(
        @TempDir directory: Path,
    ) {
        val tagged =
            probeTagged(
                directory,
                """
                package probe

                class ProbeTest {
                    @Nested
                    @Tag("SUBS-05")
                    inner class `the last seat` {
                        @Test
                        fun `goes to one student`() {}
                    }

                    @Test
                    @Tag("COURSE-01")
                    @Tag("SUBS-05")
                    fun `a course is created`() {}
                }
                """
                    .trimIndent(),
            )

        tagged.map { (val tag, val label) -> tag to label } shouldContainExactlyInAnyOrder
            listOf(
                "SUBS-05" to "ProbeTest > the last seat: goes to one student",
                "COURSE-01" to "ProbeTest: a course is created",
                "SUBS-05" to "ProbeTest: a course is created",
            )
        val page =
            RuleCatalogue.render(
                listOf(
                    RequirementSection("Courses", listOf(Requirement("COURSE-01", complete = false, text = "Create"))),
                    RequirementSection(
                        "Subscriptions",
                        listOf(Requirement("SUBS-05", complete = false, text = "Seat")),
                    ),
                ),
                tagged,
            )

        page.indexOf("## Courses") shouldBeGreaterThanOrEqual 0
        page.indexOf("## Courses") shouldBeLessThan page.indexOf("## Subscriptions")
        page shouldContain "`SUBS-05`"
        page shouldContain "unit: [ProbeTest > the last seat: goes to one student]"
    }

    @Test
    fun `an empty catalogue fails the generator`() {
        val sections = listOf(RequirementSection("Courses", listOf(Requirement("COURSE-01", false, "Create"))))

        shouldThrow<IllegalArgumentException> { RuleCatalogue.render(sections, emptyList()) }
    }

    @Test
    fun `a tag that names no requirement fails the generator`(@TempDir directory: Path) {
        val tagged =
            probeTagged(
                directory,
                """
                package probe

                class ProbeTest {
                    @Test
                    @Tag("subs-05")
                    fun `a rule`() {}
                }

                """
                    .trimIndent(),
            )
        val sections = listOf(RequirementSection("Subscriptions", listOf(Requirement("SUBS-05", false, "Seat"))))

        shouldThrow<IllegalArgumentException> { RuleCatalogue.render(sections, tagged) }.message.orEmpty() shouldContain
            "subs-05"
    }

    @Test
    fun `a rejection code class that promises nothing about its codes fails the generator`(@TempDir directory: Path) {
        listOf(
                "no KDoc" to "",
                "one paragraph" to "/** The code of a rejection. */",
                "another second paragraph" to
                    """
                    /**
                     * The code of a rejection.
                     *
                     * It is a regular class.
                     */
                    """
                        .trimIndent(),
            )
            .forEach { [case, kdoc] ->
                val sources = directory.resolve(case).createDirectories()
                sources.resolve("RejectionCode.kt").writeText("$kdoc\nclass RejectionCode")
                val contracts = Konsist.scopeFromExternalDirectory(sources.toString())

                withClue(case) {
                    shouldThrow<IllegalArgumentException> { RejectionCatalogue.stability(contracts) }
                        .message
                        .orEmpty() shouldContain "RejectionCode"
                }
            }
    }

    /** Reads the tagged tests of a probe test file that holds [testSource], placed in a `src/test/kotlin` directory. */
    private fun probeTagged(directory: Path, testSource: String): List<RuleCatalogue.TaggedTest> {
        val tests = directory.resolve("src/test/kotlin").createDirectories()
        tests.resolve("ProbeTest.kt").writeText(testSource)
        return RuleCatalogue.taggedTests(Konsist.scopeFromExternalDirectory(tests.toString()))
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

        /** The number of probe tags that name no requirement in the probe of the unknown-tag rule. */
        const val UNKNOWN_PROBE_TAGS = 3
    }
}
