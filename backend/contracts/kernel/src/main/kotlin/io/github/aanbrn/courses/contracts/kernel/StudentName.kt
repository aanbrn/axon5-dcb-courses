// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * The display name of a student.
 *
 * A name is valid by construction: it is already trimmed, holds 1 to [MAX_LENGTH] Unicode code points and contains no
 * control character and no ignorable code point, under the same rule as [CourseName]: no format character, no other
 * default-ignorable code point such as a variation selector or a Hangul filler, no unassigned code point and no
 * surrogate code point without its other half. Use [of] to turn text from a caller into a name; the constructor does
 * not trim, it refuses.
 *
 * @property value the name text
 * @throws IllegalArgumentException if [value] is untrimmed, empty, longer than [MAX_LENGTH] code points or holds a
 *   control character or an ignorable code point
 */
@JvmInline
value class StudentName(val value: String) {

    init {
        require(value == value.trim()) { "A student name must not start or end with whitespace" }
        require(value.codePointCount(0, value.length) in 1..MAX_LENGTH) {
            "A student name must hold 1 to $MAX_LENGTH characters"
        }
        require(value.codePoints().noneMatch(::isRefusedInName)) {
            "A student name must not contain control, invisible, unassigned or malformed characters"
        }
    }

    /** @return the name text */
    override fun toString(): String = value

    /** Factory of [StudentName]. */
    companion object {
        /** The longest name, in Unicode code points. */
        const val MAX_LENGTH: Int = 100

        /**
         * Creates a name from caller text, after trimming surrounding whitespace.
         *
         * @param raw the text as the caller wrote it
         * @return the name over the trimmed text
         * @throws IllegalArgumentException if the trimmed text breaks a rule of [StudentName]
         */
        fun of(raw: String): StudentName = StudentName(raw.trim())
    }
}
