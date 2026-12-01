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
 * 16.0, the version of JDK 25, so these tests fail when the JDK moves to another version or when a sample stops
 * matching the Unicode data of the JDK.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class IgnorableCodePointsTest {

    @Test
    fun `the JDK implements no Unicode version after 16, the source of the written-out ignorable code points`() {
        withClue(
            "U+088F, a code point that Unicode 17.0 assigns, is assigned: the JDK moved to a newer Unicode version. " +
                "Re-derive the default-ignorable ranges outside Cf in IgnorableCodePoints.kt and in IgnorableSamples " +
                "from DerivedCoreProperties.txt of that version, then move this check to a code point of the next one",
        ) {
            Character.isDefined(UNICODE_17_CODE_POINT) shouldBe false
        }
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
        /** U+088F ARABIC LETTER NOON WITH RING ABOVE, assigned by Unicode 17.0. */
        const val UNICODE_17_CODE_POINT = 0x088F

        fun Int.toCodePointNotation(): String = "U+%04X".format(Locale.ROOT, this)
    }
}
