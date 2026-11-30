// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import java.util.UUID

/**
 * The one source of the UUIDs that project code generates.
 *
 * Entity IDs and idempotency keys read from [instance], and Axon draws its message identifiers from it too, through the
 * project's `IdentifierFactory` in the services (ADR-0025). The two operations are named for what the caller needs, not
 * for how the UUID is made: [timeOrdered] for identifiers whose order by creation helps and which are no secret, and
 * [unguessable] for identifiers that must not be derivable from one another.
 *
 * This interface imports nothing from Axon, so the dependency points from Axon's factory to this interface and never
 * back (Phase 2 D-04).
 */
interface UuidGenerator {

    /**
     * Generates a UUID that sorts after every UUID this operation returned before in the process.
     *
     * The neighbours of such a UUID are derivable from it, so it is never a secret. Its users are entity IDs and
     * message identifiers. An implementation is thread-safe and its UUIDs are unique within the process.
     *
     * @return a new UUID that orders by creation time
     */
    fun timeOrdered(): UUID

    /**
     * Generates a UUID whose random bits come from a cryptographically strong source on every call, so no UUID it
     * returns can be derived from another.
     *
     * Its users are idempotency keys, whose global scope is accepted because of this (AR-03-03). An implementation is
     * thread-safe and its UUIDs are unique within the process.
     *
     * @return a new UUID that reveals no other UUID
     */
    fun unguessable(): UUID

    /** Holds the generator of the process. */
    companion object {
        /** The generator of the process, which is the UUIDv7 default. */
        val instance: UuidGenerator = Version7UuidGenerator
    }
}
