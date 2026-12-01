// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import java.util.ServiceLoader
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
 *
 * ### Substitution
 *
 * The default is [Version7UuidGenerator], which returns RFC 9562 version 7 UUIDs. Another variant replaces it without a
 * change to any caller: it is a public class with a no-argument constructor that keeps both contracts above, registered
 * by one line in `META-INF/services/io.github.aanbrn.courses.contracts.kernel.UuidGenerator` on the runtime classpath.
 * The variant is selected once, at first use, and stays the generator of the process for its whole life.
 *
 * The selection goes through [ServiceLoader], as Axon selects its `IdentifierFactory`, because the callers are
 * companion functions and Axon's static factory, so there is no injection point for explicit wiring. A [ServiceLoader]
 * needs no mutable global either: a process cannot switch generators between two identifiers, so the order of
 * [timeOrdered] holds. Two differences from Axon are deliberate:
 * - the lookup uses the class loader of this interface instead of the thread context class loader, so the result does
 *   not depend on which thread asks first (under the Spring Boot launcher a common-pool thread carries another context
 *   class loader);
 * - more than one registration fails instead of logging a warning, because a silent first-wins would let classpath
 *   order decide every identifier.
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

    /** Selects the generator of the process. */
    companion object {
        /** The generator of the process: the registered variant, or the UUIDv7 default when there is none. */
        val instance: UuidGenerator by lazy {
            select(ServiceLoader.load(UuidGenerator::class.java, UuidGenerator::class.java.classLoader))
        }

        /**
         * Chooses the generator among the registered variants.
         *
         * @param registered the variants found on the classpath
         * @return the default when there is none, else the one variant
         * @throws IllegalStateException when more than one variant is registered
         */
        internal fun select(registered: Iterable<UuidGenerator>): UuidGenerator {
            val variants = registered.toList()
            check(variants.size <= 1) {
                "At most one UuidGenerator may be registered, found ${variants.joinToString { it.javaClass.name }}"
            }
            return variants.singleOrNull() ?: Version7UuidGenerator
        }
    }
}
