// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * Skeleton for the RED step: compiles, but does not validate yet.
 *
 * @property value the number of seats
 */
@JvmInline
value class Capacity(val value: Int) {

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
