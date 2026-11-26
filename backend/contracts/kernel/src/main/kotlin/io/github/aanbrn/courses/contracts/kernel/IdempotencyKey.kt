// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import java.util.UUID

/** RED stub: compiles, behaves wrongly, so that the tests fail on their assertions. */
@JvmInline
value class IdempotencyKey(val value: UUID) {
    override fun toString(): String = ""

    companion object {
        fun random(): IdempotencyKey = IdempotencyKey(UUID(0, 0))

        fun parse(text: String): IdempotencyKey = IdempotencyKey(UUID(0, 0))
    }
}
