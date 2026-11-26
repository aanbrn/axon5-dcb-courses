// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import java.text.Normalizer
import java.util.Locale

/** One or more characters the Unicode standard calls white space, including the ones NFKC leaves behind. */
private val WHITESPACE_RUN = Regex("(?U)\\s+")

/**
 * Produces the uniqueness key of a course name: the one definition of "the same name" (D-13).
 *
 * The text is normalised to Unicode NFKC, every run of white space becomes one space, surrounding white space is
 * removed, and the result is lower-cased with [Locale.ROOT], so that the outcome never depends on the default locale of
 * the JVM. ICU4J full case folding is deliberately not used (D-13). The collapse comes before the trim, so a white
 * space character that only the collapse recognises, such as the next-line character U+0085, cannot leave a space at an
 * edge and the function stays idempotent.
 *
 * The decision that rejects a taken name and the `course-name` tag that records it must both use this function, and
 * nothing else may produce the value. It is **one-way** once a value is persisted: Axon Server matches tag values
 * exactly, so changing this function silently breaks the uniqueness of every course created before the change. A
 * different definition needs a migration, not an edit.
 *
 * @param text the name as written, in any Unicode form
 * @return the normalised name
 */
fun normalizeCourseName(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFKC).replace(WHITESPACE_RUN, " ").trim().lowercase(Locale.ROOT)

/**
 * The display name of a course.
 *
 * A name is valid by construction (D-14, D-15): it is already trimmed, holds 1 to [MAX_LENGTH] Unicode code points,
 * counted after trimming, and contains no control character. The display form is kept as written; two names are the
 * same course name when their [normalized] forms are equal. Use [of] to turn text from a caller into a name; the
 * constructor does not trim, it refuses.
 *
 * @property value the name text in its display form
 * @throws IllegalArgumentException if [value] is untrimmed, empty, longer than [MAX_LENGTH] code points or holds a
 *   control character
 */
@JvmInline
value class CourseName(val value: String) {

    init {
        require(value == value.trim()) { "A course name must not start or end with whitespace" }
        require(value.codePointCount(0, value.length) in 1..MAX_LENGTH) {
            "A course name must hold 1 to $MAX_LENGTH characters"
        }
        require(value.codePoints().noneMatch { Character.getType(it) == Character.CONTROL.toInt() }) {
            "A course name must not contain control characters"
        }
    }

    /** The uniqueness key of this name, as defined by [normalizeCourseName]. */
    val normalized: String
        get() = normalizeCourseName(value)

    /** @return the name text in its display form */
    override fun toString(): String = value

    /** Factory of [CourseName]. */
    companion object {
        /** The longest name, in Unicode code points. */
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
