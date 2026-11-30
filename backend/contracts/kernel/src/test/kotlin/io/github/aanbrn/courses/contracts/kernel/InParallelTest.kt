// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.github.aanbrn.courses.contracts.kernel.fixtures.inParallel
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Test

/**
 * Specification of the `inParallel` fixture on the path that its callers rarely take: the interrupt of the calling
 * thread.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class InParallelTest {

    @Test
    fun `a call that is interrupted waits for its threads, rethrows the interrupt and keeps the interrupt flag`() {
        val started = CountDownLatch(THREADS)
        val ended = AtomicInteger()
        val endedWhenTheCallReturned = AtomicInteger(-1)
        val thrown = AtomicReference<Throwable>()
        val flagRestored = AtomicBoolean()
        val caller = Thread {
            thrown.set(
                runCatching {
                    inParallel(THREADS) {
                        started.countDown()
                        try {
                            Thread.sleep(BLOCKED_MILLIS)
                        } finally {
                            ended.incrementAndGet()
                        }
                    }
                }
                    .exceptionOrNull(),
            )
            endedWhenTheCallReturned.set(ended.get())
            flagRestored.set(Thread.currentThread().isInterrupted)
        }
        caller.start()

        started.await(JOIN_SECONDS, TimeUnit.SECONDS).shouldBeTrue()
        caller.interrupt()
        caller.join(TimeUnit.SECONDS.toMillis(JOIN_SECONDS))

        caller.isAlive shouldBe false
        thrown.get().shouldBeInstanceOf<InterruptedException>().suppressed.toList().shouldBeEmpty()
        endedWhenTheCallReturned.get() shouldBe THREADS
        flagRestored.get().shouldBeTrue()
    }

    private companion object {
        const val THREADS = 4
        const val BLOCKED_MILLIS = 60_000L
        const val JOIN_SECONDS = 30L
    }
}
