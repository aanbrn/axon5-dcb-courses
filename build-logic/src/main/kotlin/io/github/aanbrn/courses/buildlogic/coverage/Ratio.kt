// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

/**
 * A count of covered and missed units, lines or branches.
 *
 * @property covered the units that a test executed.
 * @property missed the units that no test executed.
 */
internal data class Ratio(val covered: Long, val missed: Long) {
    /** The sum of this count and [other]. */
    operator fun plus(other: Ratio): Ratio = Ratio(covered + other.covered, missed + other.missed)

    /** Whether at least [bound] percent are covered; a count of nothing meets every bound. */
    fun meets(bound: Int): Boolean = covered * PERCENT >= bound.toLong() * (covered + missed)

    /** The covered share in percent with one decimal, rounded down so that it never overstates, or `n/a` when empty. */
    fun describePercent(): String {
        val total = covered + missed
        return if (total == 0L) {
            "n/a"
        } else {
            val tenths = covered * PERMILLE / total
            "${tenths / TENTHS}.${tenths % TENTHS} %"
        }
    }

    /** The percentage followed by the covered and the total count, for the summary table. */
    fun describe(): String = "${describePercent()} (${covered}/${covered + missed})"

    private companion object {
        const val PERCENT = 100L
        const val TENTHS = 10L
        const val PERMILLE = 1000L
    }
}
