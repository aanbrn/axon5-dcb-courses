// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * The default-ignorable code points (Unicode property `Default_Ignorable_Code_Point`) that Unicode 16.0, the Unicode
 * version of JDK 25, assigns outside the format category `Cf`, written out from its `DerivedCoreProperties.txt`.
 *
 * The JDK has no predicate for the property, neither in [Character] nor in `java.util.regex`. The rest of the property
 * is the category `Cf` and code points that Unicode 16.0 reserves, which [isIgnorableCodePoint] covers by category. The
 * property has no stability guarantee (Unicode 14.0 added U+180F), so this list is derived again from the data of the
 * new version whenever the JDK moves to another Unicode version; `IgnorableCodePointsTest` fails when that happens.
 */
private val ASSIGNED_DEFAULT_IGNORABLES: List<IntRange> =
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

/**
 * Whether [codePoint] is ignorable: a code point that formats the text around it or renders as nothing instead of
 * standing for a character of a name, or that stands for no character the JDK knows. A name must not hold one, and
 * [normalizeCourseName] drops it, so the validity rule and the uniqueness key agree. It is
 * - a format character (category `Cf`), such as the zero-width space U+200B, the byte order mark U+FEFF or the
 *   bidirectional overrides U+202A to U+202E. Most show nothing; the few that show a sign, such as the Arabic number
 *   sign U+0600, which spans the digits after it, are refused with the rest of the category;
 * - another default-ignorable code point that Unicode 16.0 assigns: the combining grapheme joiner U+034F, the Hangul
 *   fillers, the Khmer inherent vowels U+17B4 and U+17B5, and the variation selectors, the Mongolian free variation
 *   selectors included;
 * - a code point that the Unicode version of the JDK leaves unassigned (category `Cn`), which covers the reserved
 *   default-ignorable code points and the noncharacters; or
 * - a surrogate code point, which encodes no character on its own and appears in [String.codePoints] only when the
 *   other half of its pair is missing.
 *
 * Neither `trim` nor the white space collapse treats any of them as white space, and NFKC keeps all of them but two
 * Hangul fillers, which it turns into a third one, so an invisible one would make two spellings of a name look alike
 * but differ, or a name look blank. The rule follows the PRECIS framework (RFC 8264) in disallowing default-ignorable
 * and unassigned code points in a free-form string. Refusing unassigned code points also means that a JDK upgrade
 * cannot change a valid key by assigning a code point the key holds, as Unicode promises nothing about an unassigned
 * code point. For an assigned character, Unicode guarantees that its NFKC form stays stable but not its lower-case
 * mapping: Unicode 5.0 gave the capital A with stroke U+023A, assigned in Unicode 4.1, a lower-case mapping. So before
 * the JDK moves to another Unicode version, the lower-case mappings and the NFKC forms of the characters assigned
 * before are checked for changes, as `IgnorableCodePointsTest` demands.
 */
internal fun isIgnorableCodePoint(codePoint: Int): Boolean =
    when (Character.getType(codePoint)) {
        Character.FORMAT.toInt(),
        Character.UNASSIGNED.toInt(),
        Character.SURROGATE.toInt() -> true
        else -> ASSIGNED_DEFAULT_IGNORABLES.any { codePoint in it }
    }

/**
 * Whether a name refuses [codePoint]: a control character (category `Cc`) or an [ignorable][isIgnorableCodePoint] code
 * point. [CourseName] and [StudentName] share this one rule.
 */
internal fun isRefusedInName(codePoint: Int): Boolean =
    Character.getType(codePoint) == Character.CONTROL.toInt() || isIgnorableCodePoint(codePoint)
