// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/** Skeleton for the RED step: compiles, but neither normalises nor validates yet. */
fun normalizeCourseName(text: String): String = text

/** Skeleton for the RED step. */
@JvmInline
value class CourseName(val value: String) {

    /** The uniqueness key. */
    val normalized: String
        get() = normalizeCourseName(value)

    /** @return the name text */
    override fun toString(): String = value

    /** Factory of [CourseName]. */
    companion object {
        /** The longest name, in Unicode code points. */
        const val MAX_LENGTH: Int = 100

        /**
         * Creates a name from caller text.
         *
         * @param raw the text as the caller wrote it
         * @return the name
         */
        fun of(raw: String): CourseName = CourseName(raw)
    }
}
