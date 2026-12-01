// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * The number of students a course can hold.
 *
 * A capacity is valid by construction (D-14, D-15): it lies between [MIN] and [MAX], so a course that cannot hold a
 * single student or an absurd number of them cannot be described.
 *
 * @property value the number of seats
 * @throws IllegalArgumentException if [value] is outside `MIN..MAX`
 */
@JvmInline
value class Capacity(val value: Int) {

    init {
        require(value in MIN..MAX) { "A capacity must be between $MIN and $MAX" }
    }

    /** @return the number of seats as text */
    override fun toString(): String = value.toString()

    /** Bounds of [Capacity]. */
    companion object {
        /** The smallest capacity. */
        const val MIN: Int = 1

        /** The largest capacity. */
        const val MAX: Int = 1000
    }
}
