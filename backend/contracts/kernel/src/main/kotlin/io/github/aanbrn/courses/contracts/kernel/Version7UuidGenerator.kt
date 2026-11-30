// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import com.fasterxml.uuid.Generators
import java.util.UUID

/**
 * The default [UuidGenerator]: RFC 9562 version 7 UUIDs from both operations.
 *
 * A version 7 UUID holds a 48-bit Unix millisecond timestamp, the version, the variant and 74 random bits. The two
 * operations differ in how they fill the random bits:
 * - [timeOrdered] draws the random bits once per millisecond, 73 of them usable because JUG clears one for the carry of
 *   the counter, and counts upwards within it, so the UUIDs of a process increase strictly (RFC 9562 section 6.2,
 *   monotonicity);
 * - [unguessable] draws fresh bits from a shared `SecureRandom` on every call, so no UUID reveals another (RFC 9562
 *   section 6.9, unguessability).
 *
 * Both generators below are thread-safe and shared by the whole process. The JUG types stay inside this file, so the
 * public API of the kernel exposes `java.util.UUID` only.
 *
 * JUG reads the clock before it takes its own lock, so two threads that draw at once can swap the order of their
 * timestamps and break the count within a millisecond. JUG also restarts the count with older bits when the wall clock
 * steps backwards (an NTP step, a VM resume). [timeOrdered] therefore reads the clock and counts under one lock of its
 * own and never lets the timestamp it hands to JUG go back, which keeps its contract: a UUID sorts after every UUID
 * drawn before it, in every thread, whatever the wall clock does. A clock reading that jumps forward stays, so later
 * UUIDs carry that timestamp until the clock catches up. The lock is held for microseconds. [unguessable] promises no
 * order, so it needs no such lock of its own.
 */
internal object Version7UuidGenerator : UuidGenerator {
    private val timeOrderedSource = MonotonicVersion7Source(System::currentTimeMillis)
    private val unguessableGenerator = Generators.timeBasedEpochRandomGenerator()

    override fun timeOrdered(): UUID = timeOrderedSource.next()

    override fun unguessable(): UUID = unguessableGenerator.generate()
}

/**
 * Draws version 7 UUIDs that never go back in time: the timestamp of a UUID is the larger of the clock reading and the
 * timestamp of the UUID before it, and JUG counts upwards while the timestamp stands still.
 *
 * @param currentMillis the wall clock in Unix milliseconds; it may step backwards
 */
internal class MonotonicVersion7Source(private val currentMillis: () -> Long) {
    private val generator = Generators.timeBasedEpochGenerator()
    private val lock = Any()
    private var lastMillis = Long.MIN_VALUE // guarded by lock

    /** Returns a UUID that sorts after every UUID this source returned before, in every thread. */
    fun next(): UUID =
        synchronized(lock) {
            lastMillis = maxOf(currentMillis(), lastMillis)
            generator.construct(lastMillis)
        }
}
