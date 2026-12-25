// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import java.text.Normalizer
import java.util.Locale

/** One or more characters the Unicode standard calls white space, including the ones NFKC leaves behind. */
private val WHITESPACE_RUN = Regex("(?U)\\s+")

/**
 * Produces the uniqueness key of a course name: the one definition of "the same name" (ADR-0039).
 *
 * The code points for which [isIgnorableCodePoint] holds are dropped first, so that a name with an invisible character
 * is the same name as the one without it. Dropping them before the NFKC step keeps the function idempotent: one between
 * a letter and a combining mark, or between two Hangul jamo, blocks their composition, so text that lost it after NFKC
 * would no longer be NFKC. The text is then normalised to Unicode NFKC, lower-cased with [Locale.ROOT], so that the
 * outcome never depends on the default locale of the JVM, and normalised to NFKC again. ICU4J full case folding is
 * deliberately not used (ADR-0039). Lower-casing comes after the first NFKC because NFKC turns some compatibility
 * characters, such as the modifier letter capital C U+A7F2, into capital letters. The second NFKC is needed because
 * lower-casing NFKC text does not always give NFKC text: the dotted capital I U+0130 becomes `i` and a combining dot
 * above, which NFKC moves behind a following mark below, and a letter with a mark such as `h` with a line below has a
 * precomposed form only in lower case. Without it, a capital spelling and the lower-case spelling would be two names,
 * and the function would not be idempotent. Last, every run of white space becomes one space and surrounding white
 * space is removed. The collapse comes before the trim, so a white space character that only the collapse recognises,
 * such as the next-line character U+0085, cannot leave a space at an edge and the function stays idempotent. The
 * function does not check that the text is a valid name ([requireValidName]): it keeps a control character, and a white
 * space control such as the tab collapses into one space like any other white space.
 *
 * The decision that rejects a taken name and the `course-name` tag that records it must both use this function, and
 * nothing else may produce the value. It is **one-way** once a value is persisted: Axon Server matches tag values
 * exactly, so changing this function, or the code points it drops, silently breaks the uniqueness of every course
 * created before the change. A different definition needs a migration, not an edit.
 *
 * @param text the name as written, in any Unicode form
 * @return the normalised name
 */
fun normalizeCourseName(text: String): String {
    val visible = text.codePoints().filter { !isIgnorableCodePoint(it) }.toArray()
    val compatible = Normalizer.normalize(String(visible, 0, visible.size), Normalizer.Form.NFKC)
    return Normalizer.normalize(compatible.lowercase(Locale.ROOT), Normalizer.Form.NFKC)
        .replace(WHITESPACE_RUN, " ")
        .trim()
}

/**
 * The display name of a course.
 *
 * A name is valid by construction (ADR-0022): it keeps the rule of [requireValidName], with [MAX_LENGTH] as its limit.
 * The display form is kept as written; two names are the same course name when their [normalized] forms are equal. Use
 * [of] to turn text from a caller into a name: it trims, while the constructor refuses an untrimmed value.
 *
 * @property value the name text in its display form
 * @throws IllegalArgumentException if [value] breaks the rule of a valid name
 */
@JvmInline
value class CourseName(val value: String) {

    init {
        requireValidName(value, MAX_LENGTH, "course name")
    }

    /** The uniqueness key of this name, as defined by [normalizeCourseName]. */
    val normalized: String
        get() = normalizeCourseName(value)

    /** @return the name text in its display form */
    override fun toString(): String = value

    /** Factory of [CourseName]. */
    companion object {
        /**
         * The longest name, in Unicode code points. It is a limit of its own, because it also bounds the length of the
         * uniqueness key that [normalizeCourseName] makes.
         */
        const val MAX_LENGTH: Int = 100

        /**
         * Creates a name from caller text, after trimming surrounding whitespace.
         *
         * @param raw the text as the caller wrote it
         * @return the name over the trimmed text
         * @throws IllegalArgumentException if the trimmed text breaks a rule of [CourseName]
         */
        fun of(raw: String): CourseName = CourseName(raw.trim())
    }
}
