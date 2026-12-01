// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * Code points on both sides of the rule that a name holds no ignorable code point, transcribed by hand from the Unicode
 * Character Database 16.0 (`DerivedCoreProperties.txt`, property `Default_Ignorable_Code_Point`), the Unicode version
 * of JDK 25.
 *
 * The tests read these lists instead of the production predicate, so a code point that the production list loses or
 * gains fails a test. [IgnorableCodePointsTest] checks the lists against the Unicode data of the JDK and, over every
 * code point, against the production predicate.
 */
internal object IgnorableSamples {

    /** The default-ignorable code points outside the format category `Cf` that Unicode 16.0 assigns. */
    val ASSIGNED_DEFAULT_IGNORABLES: List<IntRange> =
        listOf(
            0x034F..0x034F, // COMBINING GRAPHEME JOINER
            0x115F..0x1160, // HANGUL CHOSEONG FILLER, HANGUL JUNGSEONG FILLER
            0x17B4..0x17B5, // KHMER VOWEL INHERENT AQ, KHMER VOWEL INHERENT AA
            0x180B..0x180D, // MONGOLIAN FREE VARIATION SELECTOR ONE to THREE
            0x180F..0x180F, // MONGOLIAN FREE VARIATION SELECTOR FOUR
            0x3164..0x3164, // HANGUL FILLER
            0xFE00..0xFE0F, // VARIATION SELECTOR-1 to VARIATION SELECTOR-16
            0xFFA0..0xFFA0, // HALFWIDTH HANGUL FILLER
            0xE0100..0xE01EF, // VARIATION SELECTOR-17 to VARIATION SELECTOR-256
        )

    /** The default-ignorable code points that Unicode 16.0 reserves; a name refuses them as unassigned code points. */
    val RESERVED_DEFAULT_IGNORABLES: List<IntRange> =
        listOf(0x2065..0x2065, 0xFFF0..0xFFF8, 0xE0000..0xE0000, 0xE0002..0xE001F, 0xE0080..0xE00FF, 0xE01F0..0xE0FFF)

    /** Unassigned code points that are not default-ignorable: a reserved Greek slot and noncharacters. */
    val OTHER_UNASSIGNED: List<Int> = listOf(0x0378, 0xFDD0, 0xFFFE, 0xFFFF, 0x1FFFF, Character.MAX_CODE_POINT)

    /** The ends of the high and the low surrogate ranges, each of which encodes no character when it stands alone. */
    val SURROGATES: List<Int> = listOf(0xD800, 0xDBFF, 0xDC00, 0xDFFF)

    /** The assigned, visible code point right before and right after each assigned default-ignorable range. */
    val NEIGHBOURS: List<Int> =
        listOf(
            0x034E,
            0x0350,
            0x115E,
            0x1161,
            0x17B3,
            0x17B6,
            0x180A,
            0x1810,
            0x3163,
            0x3165,
            0xFDFF,
            0xFE10,
            0xFF9F,
            0xFFA1,
        )

    /**
     * Code points that look blank but are neither default-ignorable nor white space: BRAILLE PATTERN BLANK, MUSICAL
     * SYMBOL NULL NOTEHEAD and KHITAN SMALL SCRIPT FILLER. A name may hold them, a limit that ADR-0022 accepts.
     */
    val BLANK_LOOKING: List<Int> = listOf(0x2800, 0x1D159, 0x16FE4)

    /** The first and the last code point of every default-ignorable range outside `Cf`, assigned or reserved. */
    val DEFAULT_IGNORABLE_ENDS: List<Int> =
        (ASSIGNED_DEFAULT_IGNORABLES + RESERVED_DEFAULT_IGNORABLES).flatMap { listOf(it.first, it.last) }.distinct()

    /** Every sample that a name refuses and the uniqueness key drops, apart from the format characters. */
    val IGNORABLE: List<Int> = buildList {
        addAll(DEFAULT_IGNORABLE_ENDS)
        addAll(OTHER_UNASSIGNED)
        addAll(SURROGATES)
    }

    /**
     * Whether a name may hold [codePoint], decided from the lists above and the Unicode data of the JDK, independently
     * of the production predicate: not a control or format character, assigned, not a surrogate and not one of the
     * assigned default-ignorable code points.
     */
    fun isAllowedInName(codePoint: Int): Boolean =
        Character.getType(codePoint).toByte() !in REFUSED_CATEGORIES &&
            ASSIGNED_DEFAULT_IGNORABLES.none { codePoint in it }

    private val REFUSED_CATEGORIES: Set<Byte> =
        setOf(Character.CONTROL, Character.FORMAT, Character.UNASSIGNED, Character.SURROGATE)
}
