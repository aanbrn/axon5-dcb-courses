// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.alphanumeric
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.choice
import io.kotest.property.arbitrary.cyrillic
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.katakana
import io.kotest.property.arbitrary.of
import io.kotest.property.arbitrary.printableAscii
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

/**
 * Property tests of the student name rules: trimmed, 1 to 100 Unicode code points, no control character and no
 * invisible, unassigned or lone surrogate code point, the same code points that a course name refuses.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class StudentNameTest {

    @Test
    fun `every trimmed text of one to one hundred code points without control characters is a name`() {
        runBlocking<Unit> {
            checkAll(Arb.validNameText()) { text ->
                StudentName(text).value shouldBe text
                StudentName.of(text).value shouldBe text
            }
        }
    }

    @Test
    fun `a name of exactly one hundred code points is accepted although it needs more than one hundred characters`() {
        val supplementary = String(Character.toChars(GRINNING_FACE)).repeat(StudentName.MAX_LENGTH)

        StudentName(supplementary).value shouldBe supplementary
        (supplementary.length > StudentName.MAX_LENGTH) shouldBe true
    }

    @Test
    fun `a text of one hundred and one code points is rejected`() {
        runBlocking<Unit> {
            checkAll(Arb.string(StudentName.MAX_LENGTH + 1, Codepoint.alphanumeric())) { text ->
                shouldThrow<IllegalArgumentException> { StudentName(text) }
                shouldThrow<IllegalArgumentException> { StudentName.of(text) }
            }
        }
    }

    @Test
    fun `blank text is rejected, because trimming leaves nothing`() {
        runBlocking<Unit> {
            checkAll(Arb.string(0..MAX_BLANK_LENGTH, BLANK_CHARACTERS)) { text ->
                shouldThrow<IllegalArgumentException> { StudentName.of(text) }
            }
        }
    }

    @Test
    fun `a control character inside the text is rejected, a tab and a NUL included`() {
        runBlocking<Unit> {
            checkAll(Arb.textWithControlCharacter()) { text ->
                shouldThrow<IllegalArgumentException> { StudentName(text) }
                shouldThrow<IllegalArgumentException> { StudentName.of(text) }
            }
        }
        shouldThrow<IllegalArgumentException> { StudentName.of("Ada\tLovelace") }
        shouldThrow<IllegalArgumentException> { StudentName.of("Ada\u0000Lovelace") }
    }

    @Test
    fun `a format character inside the text is rejected, a zero-width space and a right-to-left override included`() {
        runBlocking<Unit> {
            checkAll(Arb.textWithFormatCharacter()) { text ->
                shouldThrow<IllegalArgumentException> { StudentName(text) }
                shouldThrow<IllegalArgumentException> { StudentName.of(text) }
            }
        }
        shouldThrow<IllegalArgumentException> { StudentName.of("\u200B") }
        shouldThrow<IllegalArgumentException> { StudentName.of("Ada\u202ELovelace") }
        shouldThrow<IllegalArgumentException> { StudentName.of("\uFEFFAda") }
    }

    @Test
    fun `an ignorable code point outside the format category is rejected alone, inside a name and at its end`() {
        IgnorableSamples.IGNORABLE.forEach { codePoint ->
            val text = String(Character.toChars(codePoint))
            listOf(text, "Ada${text}Lovelace", "Ada Lovelace$text").forEach { name ->
                withClue(name.codePoints().toArray().joinToString(" ") { "U+%04X".format(Locale.ROOT, it) }) {
                    shouldThrow<IllegalArgumentException> { StudentName.of(name) }.message.orEmpty() shouldContain
                        "control, invisible, unassigned or malformed characters"
                }
            }
        }
    }

    @Test
    fun `the code points next to each assigned ignorable range stay valid`() {
        IgnorableSamples.NEIGHBOURS.forEach { codePoint ->
            val name = "Ada${String(Character.toChars(codePoint))}Lovelace"

            StudentName.of(name).value shouldBe name
        }
    }

    @Test
    fun `a student name refuses a code point exactly when a course name refuses it`() {
        val disagreements =
            (0..Character.MAX_CODE_POINT).filter { codePoint ->
                val text = "Ma${String(Character.toChars(codePoint))}th"
                runCatching { StudentName(text) }.isSuccess != runCatching { CourseName(text) }.isSuccess
            }

        disagreements shouldBe emptyList()
    }

    @Test
    fun `of trims the surrounding whitespace and keeps the inner whitespace as typed`() {
        StudentName.of("  Ada  Lovelace ").value shouldBe "Ada  Lovelace"
    }

    @Test
    fun `the constructor refuses untrimmed text instead of trimming it`() {
        shouldThrow<IllegalArgumentException> { StudentName(" Ada") }
        shouldThrow<IllegalArgumentException> { StudentName("Ada ") }
    }

    private companion object {
        const val GRINNING_FACE = 0x1F600
        const val MAX_BLANK_LENGTH = 50
        const val BLANK_CHARACTERS = " \t\n\r"
        const val MAX_SIDE_LENGTH = 20
        const val FIRST_C0_CONTROL = 0
        const val LAST_C0_CONTROL = 31
        const val DELETE = 127
        const val LAST_C1_CONTROL = 159
        val FORMAT_CHARACTERS = listOf(0x200B, 0x200C, 0x200D, 0x2060, 0xFEFF, 0x202A, 0x202E, 0x2066, 0x2069)

        /** Printable ASCII, Cyrillic and Katakana text that survives trimming, so that [StudentName] takes it as is. */
        fun Arb.Companion.validNameText(): Arb<String> =
            Arb.string(
                    1..StudentName.MAX_LENGTH,
                    Arb.choice(Codepoint.printableAscii(), Codepoint.cyrillic(), Codepoint.katakana()),
                )
                .filter { it == it.trim() }

        /** Text with one ISO control character between two non-empty alphanumeric parts, so that trimming keeps it. */
        fun Arb.Companion.textWithControlCharacter(): Arb<String> {
            val side = Arb.string(1..MAX_SIDE_LENGTH, Codepoint.alphanumeric())
            val control = Arb.of(listOf(FIRST_C0_CONTROL..LAST_C0_CONTROL, DELETE..LAST_C1_CONTROL).flatten())
            return Arb.bind(side, control, side) { before, code, after ->
                before + String(Character.toChars(code)) + after
            }
        }

        /** Text with one format character between two non-empty alphanumeric parts. */
        fun Arb.Companion.textWithFormatCharacter(): Arb<String> {
            val side = Arb.string(1..MAX_SIDE_LENGTH, Codepoint.alphanumeric())
            return Arb.bind(side, Arb.of(FORMAT_CHARACTERS), side) { before, code, after ->
                before + String(Character.toChars(code)) + after
            }
        }
    }
}
