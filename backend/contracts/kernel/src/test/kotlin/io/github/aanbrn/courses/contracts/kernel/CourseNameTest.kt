// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.of
import io.kotest.property.arbitrary.printableAscii
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

/**
 * Tests of the course name and of the one function that defines the uniqueness key (ADR-0022, ADR-0039).
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class CourseNameTest {

    @Test
    fun `normalisation trims, collapses inner whitespace and lower-cases`() {
        normalizeCourseName("  Event   Modeling ") shouldBe "event modeling"
    }

    @Test
    fun `normalisation folds full-width letters to their plain form`() {
        normalizeCourseName("ＥＶＥＮＴ Modeling") shouldBe "event modeling"
    }

    @Test
    fun `a non-breaking space between words becomes one space`() {
        normalizeCourseName("Event Modeling") shouldBe "event modeling"
        normalizeCourseName("Event  \t　 Modeling") shouldBe "event modeling"
    }

    @Test
    fun `normalisation expands compatibility forms`() {
        normalizeCourseName("ﬁne Arts") shouldBe "fine arts"
    }

    @Test
    fun `a next-line character at the edge is removed and idempotence holds`() {
        val once = normalizeCourseName("a\u0085")

        once shouldBe "a"
        normalizeCourseName(once) shouldBe once
    }

    @Test
    fun `lower casing does not depend on the default locale`() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))

            normalizeCourseName("TITLE") shouldBe "title"
            normalizeCourseName("İSTANBUL") shouldBe "i̇stanbul"
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun `normalisation is idempotent for every generated string`() {
        runBlocking<Unit> {
            checkAll(ANY_TEXT) { text ->
                normalizeCourseName(normalizeCourseName(text)) shouldBe normalizeCourseName(text)
            }
        }
    }

    @Test
    fun `surrounding whitespace never changes the normalised form of a valid name`() {
        runBlocking<Unit> {
            checkAll(VALID_RAW_NAME) { raw ->
                CourseName.of(" $raw ").normalized shouldBe CourseName.of(raw).normalized
            }
        }
    }

    @Test
    fun `an upper-cased ASCII name has the same normalised form`() {
        runBlocking<Unit> {
            checkAll(Arb.string(1..MAX_PROPERTY_LENGTH, Codepoint.printableAscii()).filter { it.isNotBlank() }) { raw ->
                CourseName.of(raw.uppercase(Locale.ROOT)).normalized shouldBe CourseName.of(raw).normalized
            }
        }
    }

    @Test
    fun `the normalised form of a name is the output of the kernel function`() {
        runBlocking<Unit> {
            checkAll(VALID_RAW_NAME) { raw -> CourseName.of(raw).normalized shouldBe normalizeCourseName(raw.trim()) }
        }
    }

    @Test
    fun `a name keeps its display form`() {
        val name = CourseName.of("  Event   Modeling  ")

        name.value shouldBe "Event   Modeling"
        name.toString() shouldBe "Event   Modeling"
        name.normalized shouldBe "event modeling"
    }

    @Test
    fun `a blank name cannot be constructed`() {
        listOf("", " ", "   ", "\t", " ", "　").forEach { blank ->
            shouldThrow<IllegalArgumentException> { CourseName.of(blank) }
        }
    }

    @Test
    fun `the constructor refuses an untrimmed name instead of repairing it`() {
        shouldThrow<IllegalArgumentException> { CourseName(" Event Modeling") }.message.orEmpty() shouldContain
            "whitespace"
        shouldThrow<IllegalArgumentException> { CourseName("Event Modeling ") }
    }

    @Test
    fun `a name of one code point is accepted`() {
        CourseName.of("a").value shouldBe "a"
    }

    @Test
    fun `a name of one hundred code points is accepted and one hundred and one are not`() {
        CourseName.of("a".repeat(CourseName.MAX_LENGTH)).value.length shouldBe CourseName.MAX_LENGTH
        CourseName.of(" " + "a".repeat(CourseName.MAX_LENGTH) + " ").value.length shouldBe CourseName.MAX_LENGTH

        shouldThrow<IllegalArgumentException> { CourseName.of("a".repeat(CourseName.MAX_LENGTH + 1)) }
    }

    @Test
    fun `supplementary code points count once`() {
        val emoji = "😀"

        CourseName.of(emoji.repeat(CourseName.MAX_LENGTH)).value.length shouldBe CourseName.MAX_LENGTH * 2
        shouldThrow<IllegalArgumentException> { CourseName.of(emoji.repeat(CourseName.MAX_LENGTH + 1)) }
    }

    @Test
    fun `a control character anywhere in a name is rejected`() {
        listOf("a\u0000b", "a\tb", "a\nb", "a\u0085b", "a\u007Fb", "\u0001a").forEach { text ->
            shouldThrow<IllegalArgumentException> { CourseName.of(text) }
        }
        shouldThrow<IllegalArgumentException> { CourseName("a\u0000b") }.message.orEmpty() shouldContain "control"
    }

    @Test
    fun `a format character anywhere in a name is rejected, so an invisible character cannot make a second spelling`() {
        listOf("Ma\u200Bth", "Math\u2060", "\uFEFFMath", "a\u202Eb", "a\u202Ab", "a\u2066b", "a\u200Db", "a\u00ADb")
            .forEach { text -> shouldThrow<IllegalArgumentException> { CourseName.of(text) } }
        shouldThrow<IllegalArgumentException> { CourseName("Ma\u200Bth") }.message.orEmpty() shouldContain "invisible"
    }

    @Test
    fun `an ignorable code point outside the format category is rejected alone, inside a name and at its end`() {
        IgnorableSamples.IGNORABLE.forEach { codePoint ->
            val text = codePoint.toText()
            listOf(text, "Ma${text}th", "Math$text").forEach { name ->
                withClue(name.toCodePointNotation()) {
                    shouldThrow<IllegalArgumentException> { CourseName.of(name) }.message.orEmpty() shouldContain
                        "A course name must not contain control, invisible, unassigned or malformed characters"
                }
            }
        }
    }

    @Test
    fun `normalisation drops every ignorable code point, so a name with one equals the name without it`() {
        IgnorableSamples.IGNORABLE.forEach { codePoint ->
            val text = codePoint.toText()
            withClue(text.toCodePointNotation()) {
                normalizeCourseName("Math$text") shouldBe "math"
                normalizeCourseName("Ma${text}th") shouldBe "math"
                normalizeCourseName(text) shouldBe ""
            }
        }
    }

    @Test
    fun `an ignorable code point before a combining mark or a vowel jamo does not change the normalised form`() {
        normalizeCourseName("e\u034F\u0301") shouldBe normalizeCourseName("\u00E9")
        normalizeCourseName("e\uFE0F\u0301") shouldBe normalizeCourseName("\u00E9")
        normalizeCourseName("\u1100\u1160\u1161").toCodePointNotation() shouldBe "U+AC00"
    }

    @Test
    fun `the code points next to each assigned ignorable range stay valid and stay in the normalised form`() {
        IgnorableSamples.NEIGHBOURS.forEach { codePoint ->
            val name = "Ma${codePoint.toText()}th"
            withClue(name.toCodePointNotation()) {
                CourseName.of(name).value shouldBe name
                normalizeCourseName(name) shouldNotBe "math"
            }
        }
    }

    @Test
    fun `an emoji or an ideograph with a variation selector is rejected, and the same text without it is a name`() {
        shouldThrow<IllegalArgumentException> { CourseName.of("I \u2764\uFE0F Kotlin") }
        CourseName.of("I \u2764 Kotlin").normalized shouldBe "i \u2764 kotlin"
        shouldThrow<IllegalArgumentException> { CourseName.of("\u845B\uDB40\uDD00\u98FE") }
        CourseName.of("\u845B\u98FE").normalized shouldBe "\u845B\u98FE"
    }

    @Test
    fun `a blank-looking character that is not default-ignorable stays a valid name, a limit that ADR-0022 accepts`() {
        IgnorableSamples.BLANK_LOOKING.forEach { codePoint ->
            val text = codePoint.toText()
            CourseName.of(text).normalized shouldBe text
        }
    }

    @Test
    fun `for every code point but a control character, a name refuses it exactly when the normalised form drops it`() {
        val disagreements =
            allCodePoints()
                .filter { Character.getType(it) != Character.CONTROL.toInt() }
                .filter { codePoint ->
                    val text = "Ma${codePoint.toText()}th"
                    runCatching { CourseName(text) }.isFailure != (normalizeCourseName(text) == "math")
                }
                .map { it.toText().toCodePointNotation() }
                .toList()

        disagreements shouldBe emptyList()
    }

    @Test
    fun `a name made only of an invisible character is rejected`() {
        listOf("\u200B", "\u200B\u200B", "\uFEFF", "\u2060").forEach { text ->
            shouldThrow<IllegalArgumentException> { CourseName.of(text) }
        }
    }

    @Test
    fun `normalisation drops format characters, so a name with an invisible character equals the one without it`() {
        normalizeCourseName("Ma\u200Bth") shouldBe normalizeCourseName("Math")
        normalizeCourseName("\uFEFFMath\u200D") shouldBe "math"
        normalizeCourseName("a\u202E b") shouldBe "a b"
        normalizeCourseName("\u200B") shouldBe ""
    }

    @Test
    fun `a format character between a base letter and a combining mark does not change the normalised form`() {
        normalizeCourseName("e\u200B\u0301") shouldBe normalizeCourseName("\u00E9")
    }

    @Test
    fun `a compatibility character that NFKC turns into a capital letter is lower-cased`() {
        normalizeCourseName("\uA7F2") shouldBe "c"
        normalizeCourseName("\u1D2C") shouldBe "a"
        normalizeCourseName("\u03D2").toCodePointNotation() shouldBe "U+03C5"
    }

    @Test
    fun `a capital spelling is the same name where only the lower case has a precomposed letter`() {
        mapOf(
                "H\u0331" to "\u1E96",
                "J\u030C" to "\u01F0",
                "T\u0308" to "\u1E97",
                "W\u030A" to "\u1E98",
                "Y\u030A" to "\u1E99",
                "\u0386\u0345" to "\u1FB4",
            )
            .forEach { [capital, lower] ->
                normalizeCourseName(capital).toCodePointNotation() shouldBe lower.toCodePointNotation()
                normalizeCourseName(lower).toCodePointNotation() shouldBe lower.toCodePointNotation()
            }
    }

    @Test
    fun `the dotted capital I lower-cases to marks in canonical order, whatever the class of the mark after it`() {
        mapOf(
                "\u0130" to "U+0069 U+0307",
                "\u0130\u0334" to "U+0069 U+0334 U+0307",
                "\u0130\u0316" to "U+0069 U+0316 U+0307",
                "\u0130\u0301" to "U+0069 U+0307 U+0301",
                "\u0130\u0345" to "U+0069 U+0307 U+0345",
            )
            .forEach { [text, normalized] -> normalizeCourseName(text).toCodePointNotation() shouldBe normalized }
    }

    @Test
    fun `every capital followed by every non-spacing mark is idempotent and the same name in lower case`() {
        val capitals = allCodePoints().filter { it.toText().run { lowercase(Locale.ROOT) != this } }.toList()
        val marks = allCodePoints().filter { Character.getType(it) == Character.NON_SPACING_MARK.toInt() }.toList()
        val changedAgain = mutableListOf<String>()
        val unlikeLowerCase = mutableListOf<String>()

        capitals.forEach { capital ->
            val lowerCase = capital.toText().lowercase(Locale.ROOT)
            marks.forEach { mark ->
                val text = capital.toText() + mark.toText()
                val key = normalizeCourseName(text)
                if (normalizeCourseName(key) != key) changedAgain += text.toCodePointNotation()
                if (capital != CAPITAL_LUNATE_SIGMA_SYMBOL && normalizeCourseName(lowerCase + mark.toText()) != key) {
                    unlikeLowerCase += text.toCodePointNotation()
                }
            }
        }

        changedAgain shouldBe emptyList()
        unlikeLowerCase shouldBe emptyList()
    }

    @Test
    fun `the longest name is one hundred code points`() {
        CourseName.MAX_LENGTH shouldBe MAX_NAME_LENGTH
    }

    private companion object {
        const val MAX_NAME_LENGTH = 100
        const val MAX_PROPERTY_LENGTH = 60
        const val MAX_CODE_POINTS = 20

        /**
         * The Greek capital lunate sigma symbol U+03F9, the one capital whose spelling and lower-case spelling stay two
         * names. NFKC turns it into the capital sigma, which lower-cases to `σ`, while its lower case U+03F2 becomes
         * the final sigma `ς` under NFKC. Lower casing is not case folding, a limit that ADR-0039 accepts.
         */
        const val CAPITAL_LUNATE_SIGMA_SYMBOL = 0x03F9

        /**
         * Code points that are likely to break a naive normalisation: spaces of every kind, case and form quirks, and
         * invisible, unassigned and lone surrogate code points.
         */
        val TRICKY_CODE_POINTS =
            listOf(
                0x0020,
                0x00A0,
                0x2003,
                0x2028,
                0x3000,
                0x0085,
                0x0009,
                0x001F,
                0x0130,
                0x03A3,
                0x03C2,
                0xFB01,
                0xFF21,
                0x1E9E,
                0x2126,
                0x0345,
                0x0307,
                0x0323,
                0x0316,
                0x0331,
                0x0386,
                0x200B,
                0xFEFF,
                0x202E,
                0x1F600,
                0x034F,
                0x1160,
                0x3164,
                0xFE0F,
                0xE0100,
                0x0378,
                0xD800,
                0xDC00,
            )

        val ANY_CODE_POINT: Arb<Int> =
            Arb.choice(
                Arb.int(0..Character.MAX_CODE_POINT).filter {
                    it !in Character.MIN_SURROGATE.code..Character.MAX_SURROGATE.code
                },
                Arb.of(TRICKY_CODE_POINTS),
                Arb.int(0x20..0x7E),
            )

        val ANY_TEXT: Arb<String> = Arb.list(ANY_CODE_POINT, 0..MAX_CODE_POINTS).map { it.toText() }

        /** Raw text a caller could send for a valid name: no refused code point, not blank after trimming. */
        val VALID_RAW_NAME: Arb<String> =
            Arb.list(ANY_CODE_POINT.filter(IgnorableSamples::isAllowedInName), 1..MAX_CODE_POINTS)
                .map { it.toText() }
                .filter { it.trim().isNotEmpty() }

        fun Int.toText(): String = Character.toString(this)

        fun List<Int>.toText(): String = joinToString("") { it.toText() }

        fun String.toCodePointNotation(): String =
            codePoints().toArray().joinToString(" ") { "U+%04X".format(Locale.ROOT, it) }

        fun allCodePoints(): Sequence<Int> = (0..Character.MAX_CODE_POINT).asSequence()
    }
}
