// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import java.math.BigInteger
import java.util.UUID

/*
 * Reads of the fields of an RFC 9562 version 7 UUID that the specification tests of the kernel share: the 48-bit Unix
 * millisecond timestamp, the 74 random bits and the question whether one UUID is the counter step of another.
 */

internal const val UUID_VERSION_7 = 7
internal const val IETF_VARIANT = 2

private const val TIMESTAMP_SHIFT = 16
private const val RAND_A_MASK = 0xFFFL
private const val RAND_B_MASK = 0x3FFF_FFFF_FFFF_FFFFL
private const val RAND_B_BITS = 62
private const val MAX_DRAWS = 10_000_000

/** The Unix time in milliseconds that the UUID carries in its first 48 bits. */
internal val UUID.unixMillis: Long
    get() = mostSignificantBits ushr TIMESTAMP_SHIFT

/** The 74 random bits of the UUID (the 12 after the version and the 62 after the variant), read as one number. */
internal val UUID.randomBits: BigInteger
    get() =
        BigInteger.valueOf(mostSignificantBits and RAND_A_MASK)
            .shiftLeft(RAND_B_BITS)
            .or(BigInteger.valueOf(leastSignificantBits and RAND_B_MASK))

/**
 * Whether one UUID is the counter step of the other, that is whether their random bits differ by exactly one.
 *
 * A counter step of a seen UUID is the next valid UUID of the same millisecond, so it is derivable from the seen one.
 */
internal infix fun UUID.isCounterStepOf(other: UUID): Boolean = (randomBits - other.randomBits).abs() == BigInteger.ONE

/**
 * Draws UUIDs one after another until [wanted] pairs of neighbours that share a millisecond timestamp have been seen.
 *
 * @param wanted the number of same-millisecond neighbours to collect
 * @param generate draws the next UUID
 * @return the neighbours, each pair in the order it was drawn
 * @throws IllegalStateException when the generator is too slow to share a millisecond within the draw limit
 */
internal fun sameMillisecondNeighbours(wanted: Int, generate: () -> UUID): List<Pair<UUID, UUID>> {
    val pairs = mutableListOf<Pair<UUID, UUID>>()
    var previous = generate()
    var draws = 0
    while (pairs.size < wanted) {
        check(draws++ < MAX_DRAWS) { "Only ${pairs.size} of $wanted same-millisecond pairs in $MAX_DRAWS draws" }
        val next = generate()
        if (next.unixMillis == previous.unixMillis) pairs += previous to next
        previous = next
    }
    return pairs
}
