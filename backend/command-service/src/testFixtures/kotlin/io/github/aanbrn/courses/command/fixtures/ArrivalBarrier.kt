// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.fixtures

import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicInteger

/**
 * Completes once [parties] callers have arrived, without blocking any of them, and stays complete.
 *
 * It is the barrier of [AppendBarrier] and of [CommandServiceTestApplication.submitDecision]. A blocking latch would
 * hold a handler thread, and with more attempts than handler threads the threads that wait could be the ones that must
 * complete the sourcing of the attempts that have not arrived yet. Callers after the first [parties] pass at once, so
 * the retries that follow the first round run unhindered.
 *
 * @param parties the number of attempts to hold back, normally the number of concurrent commands
 */
class ArrivalBarrier(private val parties: Int) {
    private val arrived = AtomicInteger()
    private val released = CompletableFuture<Unit>()

    /** Registers one arrival and returns the future that completes when [parties] have arrived. */
    fun arrive(): CompletableFuture<Unit> {
        if (arrived.incrementAndGet() == parties) released.complete(Unit)
        return released
    }
}
