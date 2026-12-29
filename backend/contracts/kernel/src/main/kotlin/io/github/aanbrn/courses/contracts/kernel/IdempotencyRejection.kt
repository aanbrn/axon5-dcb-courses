// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * The rejection code that every state-changing command can answer with when its [IdempotencyKey] is reused (D-09).
 *
 * A key names one intent. When a command arrives with a key that an earlier command already used, and the payload
 * differs from the first one, the command is not decided again and not answered with the first outcome: it is rejected
 * with this code, in the `Rejected` case of the result type of that command (D-17). The code is declared once here,
 * because it belongs to no single command, so that the uniqueness of the codes of the catalogue holds.
 */
object IdempotencyRejection {
    /** The key was first used with a different command or a different payload (IDEM-01). */
    val IDEMPOTENCY_KEY_REUSED: RejectionCode = RejectionCode("idempotency-key-reused")
}
