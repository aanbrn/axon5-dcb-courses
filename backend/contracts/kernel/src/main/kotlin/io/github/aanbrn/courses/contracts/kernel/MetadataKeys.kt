// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * The names of the metadata entries that command service messages carry.
 *
 * Metadata is part of the message contract between the BFF, the command service and the stored events, so a key is
 * written once here and never as a string literal elsewhere.
 */
object MetadataKeys {
    /** The [IdempotencyKey] of a command, as canonical text; sent with every state-changing command. */
    const val IDEMPOTENCY_KEY = "idempotencyKey"

    /** The fingerprint of the command payload a key was first used with, to find a key reused with another payload. */
    const val COMMAND_FINGERPRINT = "commandFingerprint"

    /** The identifier of the command message, which every retry of the command keeps. */
    const val COMMAND_ID = "commandId"

    /** The 1-based number of the attempt of a command that produced a message. */
    const val ATTEMPT = "attempt"
}
