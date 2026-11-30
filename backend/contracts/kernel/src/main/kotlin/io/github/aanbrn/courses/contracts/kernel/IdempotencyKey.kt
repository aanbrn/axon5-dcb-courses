// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import java.util.UUID

/**
 * The key that makes a state-changing command safely repeatable.
 *
 * A client generates one key per user intent and sends it with the command; the command service recognises a repeat of
 * the same key and answers it without deciding again. The key is a UUID, and its text is always the canonical
 * lower-case form, so one key never turns into two different tag values in the event store. [parse] accepts any
 * canonical lower-case UUID, because clients generate keys (D-12) and a key derived from a triggering event (Phase 10)
 * is computed, not generated.
 *
 * The scope of a key is global in version 1. A later user scope adds a second tag instead of changing the value of this
 * key.
 *
 * @property value the UUID of the key
 */
@JvmInline
value class IdempotencyKey(val value: UUID) {

    /** @return the canonical lower-case UUID text, which is what the key is sent and tagged as */
    override fun toString(): String = value.toString()

    /** Factory and parse API of [IdempotencyKey]. */
    companion object {
        /**
         * Generates a new key over an unguessable UUID of the project's [UuidGenerator].
         *
         * The scope of a key is global (D-11), so no caller may derive another caller's key from its own: the random
         * bits of every key are drawn fresh from a cryptographically strong source (AR-03-03).
         *
         * @return a new, unique key
         */
        fun random(): IdempotencyKey = IdempotencyKey(UuidGenerator.instance.unguessable())

        /**
         * Parses the canonical text of a key.
         *
         * Only the canonical lower-case UUID text is a key. Upper-case letters, braces and short forms are refused, so
         * that two spellings of one UUID cannot become two keys.
         *
         * @param text the key text, such as `0b9f3a54-6f8e-4a66-93a1-5d2d7f6a1c10`
         * @return the key the text stands for
         * @throws IllegalArgumentException when [text] is not the canonical lower-case text of a UUID
         */
        fun parse(text: String): IdempotencyKey {
            val uuid = UUID.fromString(text)
            require(uuid.toString() == text) { "An idempotency key must be a canonical lower-case UUID, got '$text'" }
            return IdempotencyKey(uuid)
        }
    }
}
