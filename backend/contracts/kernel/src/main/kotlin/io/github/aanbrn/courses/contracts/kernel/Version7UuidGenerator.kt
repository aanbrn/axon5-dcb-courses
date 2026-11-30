// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import com.fasterxml.uuid.Generators
import java.util.UUID

/**
 * The default [UuidGenerator]: RFC 9562 version 7 UUIDs from both operations.
 *
 * A version 7 UUID holds a 48-bit Unix millisecond timestamp, the version, the variant and 74 random bits. The two
 * operations differ in how they fill the random bits:
 * - [timeOrdered] draws the 74 bits once per millisecond and counts upwards within it, so the UUIDs of a process
 *   increase strictly (RFC 9562 section 6.2, monotonicity);
 * - [unguessable] draws fresh bits from a shared `SecureRandom` on every call, so no UUID reveals another (RFC 9562
 *   section 6.9, unguessability).
 *
 * Both generators below are thread-safe and shared by the whole process. The JUG types stay inside this file, so the
 * public API of the kernel exposes `java.util.UUID` only.
 *
 * JUG reads the clock before it takes its own lock, so two threads that draw at once can swap the order of their
 * timestamps and break the count within a millisecond. [timeOrdered] therefore reads the clock and counts under one
 * lock of its own, which keeps its contract: a UUID sorts after every UUID drawn before it, in every thread. The lock
 * is held for microseconds. [unguessable] promises no order, so it needs no such lock.
 */
internal object Version7UuidGenerator : UuidGenerator {
    private val timeOrderedGenerator = Generators.timeBasedEpochGenerator()
    private val unguessableGenerator = Generators.timeBasedEpochRandomGenerator()

    override fun timeOrdered(): UUID = synchronized(timeOrderedGenerator) { timeOrderedGenerator.generate() }

    override fun unguessable(): UUID = unguessableGenerator.generate()
}
