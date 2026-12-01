// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import java.util.Locale
import org.junit.jupiter.api.Test

/**
 * Guards the written-out default-ignorable code points of `IgnorableCodePoints.kt` and of [IgnorableSamples].
 *
 * The JDK has no predicate for the Unicode property `Default_Ignorable_Code_Point`, and the property has no stability
 * guarantee: a new Unicode version may add code points to it, as Unicode 14.0 added U+180F. Both lists hold Unicode
 * 16.0, the version of JDK 25, so these tests fail when the JDK moves to another version, when a sample stops matching
 * the Unicode data of the JDK or when the production predicate and the samples disagree on any code point.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class IgnorableCodePointsTest {

    @Test
    fun `the JDK implements no Unicode version after 16, the source of the written-out ignorable code points`() {
        withClue(
            "U+088F, a code point that Unicode 17.0 assigns, is assigned: the JDK moved to a newer Unicode version. " +
                "Re-derive the default-ignorable ranges outside Cf in IgnorableCodePoints.kt and in IgnorableSamples " +
                "from DerivedCoreProperties.txt of that version. Before the JDK moves, also check that no character " +
                "assigned in Unicode 16.0 changes its lower case (Locale.ROOT) or its NFKC form in that version: " +
                "Unicode guarantees stable NFKC forms but not stable lower-case mappings, and a change of either " +
                "changes the persisted course-name keys and needs a migration. Then move these checks to code points " +
                "of the new version and of the next one",
        ) {
            Character.isDefined(UNICODE_17_CODE_POINT) shouldBe false
        }
    }

    @Test
    fun `the JDK implements no Unicode version before 16, the source of the written-out ignorable code points`() {
        withClue(
            "U+0897, a code point that Unicode 16.0 assigns, is unassigned: the JDK implements an older Unicode " +
                "version than the written-out default-ignorable ranges of IgnorableCodePoints.kt and IgnorableSamples",
        ) {
            Character.isDefined(UNICODE_16_CODE_POINT) shouldBe true
        }
    }

    @Test
    fun `over every code point, the kernel refuses and drops exactly what the samples refuse`() {
        val disagreements =
            (0..Character.MAX_CODE_POINT)
                .filter { codePoint ->
                    val refused = !IgnorableSamples.isAllowedInName(codePoint)
                    val control = Character.getType(codePoint) == Character.CONTROL.toInt()
                    isRefusedInName(codePoint) != refused || isIgnorableCodePoint(codePoint) != (refused && !control)
                }
                .map { it.toCodePointNotation() }

        disagreements.shouldBeEmpty()
    }

    @Test
    fun `every assigned default-ignorable sample is assigned and outside the format category`() {
        IgnorableSamples.ASSIGNED_DEFAULT_IGNORABLES.flatten()
            .filter { !Character.isDefined(it) || Character.getType(it) == Character.FORMAT.toInt() }
            .map { it.toCodePointNotation() }
            .shouldBeEmpty()
    }

    @Test
    fun `every reserved default-ignorable sample and every other unassigned sample is unassigned`() {
        (IgnorableSamples.RESERVED_DEFAULT_IGNORABLES.flatten() + IgnorableSamples.OTHER_UNASSIGNED)
            .filter { Character.isDefined(it) }
            .map { it.toCodePointNotation() }
            .shouldBeEmpty()
    }

    @Test
    fun `every surrogate sample is a surrogate and every neighbour and blank-looking sample is allowed in a name`() {
        IgnorableSamples.SURROGATES.filter { Character.getType(it) != Character.SURROGATE.toInt() }.shouldBeEmpty()
        (IgnorableSamples.NEIGHBOURS + IgnorableSamples.BLANK_LOOKING)
            .filter { !IgnorableSamples.isAllowedInName(it) }
            .map { it.toCodePointNotation() }
            .shouldBeEmpty()
    }

    private companion object {
        /** U+0897 ARABIC PEPET, assigned by Unicode 16.0. */
        const val UNICODE_16_CODE_POINT = 0x0897

        /** U+088F ARABIC LETTER NOON WITH RING ABOVE, assigned by Unicode 17.0. */
        const val UNICODE_17_CODE_POINT = 0x088F

        fun Int.toCodePointNotation(): String = "U+%04X".format(Locale.ROOT, this)
    }
}
