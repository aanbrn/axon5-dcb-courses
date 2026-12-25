// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * The display name of a student.
 *
 * A name is valid by construction (ADR-0022): it keeps the rule of [requireValidName], with [MAX_LENGTH] as its limit.
 * Use [of] to turn text from a caller into a name: it trims, while the constructor refuses an untrimmed value.
 *
 * @property value the name text
 * @throws IllegalArgumentException if [value] breaks the rule of a valid name
 */
@JvmInline
value class StudentName(val value: String) {

    init {
        requireValidName(value, MAX_LENGTH, "student name")
    }

    /** @return the name text */
    override fun toString(): String = value

    /** Factory of [StudentName]. */
    companion object {
        /**
         * The longest name, in Unicode code points. It is a limit of its own: a student name is not unique, so this
         * limit bounds no key.
         */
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
