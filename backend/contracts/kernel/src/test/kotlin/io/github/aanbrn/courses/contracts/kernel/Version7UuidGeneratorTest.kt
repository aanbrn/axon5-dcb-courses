// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.matchers.collections.shouldBeStrictlyIncreasing
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.shouldBe
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * Specification of the default UUID generator: both operations return RFC 9562 version 7 UUIDs, the time-ordered one
 * increases strictly and is derivable from its predecessor, the unguessable one is not.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
@Tag("IDEM-04")
class Version7UuidGeneratorTest {

    @Test
    fun `a time-ordered UUID is version 7 with the IETF variant and carries the current Unix time`() {
        val (uuid, window) = drawnWithin { Version7UuidGenerator.timeOrdered() }

        uuid.version() shouldBe UUID_VERSION_7
        uuid.variant() shouldBe IETF_VARIANT
        uuid.unixMillis shouldBeInRange window
    }

    @Test
    fun `time-ordered UUIDs increase strictly in each of eight threads that draw them at once and are all distinct`() {
        val perThread = inParallel { List(DRAWS_PER_THREAD) { Version7UuidGenerator.timeOrdered().toString() } }

        perThread.forEach { it.shouldBeStrictlyIncreasing() }
        perThread.flatten().toSet() shouldHaveSize THREADS * DRAWS_PER_THREAD
    }

    @Test
    fun `time-ordered UUIDs keep increasing when the wall clock steps backwards`() {
        val readings = ArrayDeque(listOf(CLOCK_START, CLOCK_START, CLOCK_START - 1, CLOCK_START - 500, CLOCK_START + 1))
        val source = MonotonicVersion7Source { readings.removeFirst() }

        val drawn = List(readings.size) { source.next() }

        drawn.map { it.toString() }.shouldBeStrictlyIncreasing()
        drawn.map { it.unixMillis } shouldBe listOf(CLOCK_START, CLOCK_START, CLOCK_START, CLOCK_START, CLOCK_START + 1)
    }

    @Test
    fun `time-ordered UUIDs of eight threads increase in the order of the draws although the clock jumps about`() {
        val tickets = AtomicLong()
        val lastTicket = ThreadLocal<Long>()
        // The clock is read under the lock of the source, so the ticket taken here is the position of the draw.
        val source = MonotonicVersion7Source {
            val ticket = tickets.getAndIncrement()
            lastTicket.set(ticket)
            CLOCK_START + ticket / CLOCK_STEP_DIVISOR - ticket * CLOCK_JITTER % CLOCK_JITTER_RANGE
        }

        val ticketed = inParallel { List(DRAWS_PER_THREAD) { source.next() to lastTicket.get() } }.flatten()

        ticketed.sortedBy { it.second }.map { it.first.toString() }.shouldBeStrictlyIncreasing()
    }

    @Test
    fun `time-ordered UUIDs of one millisecond are counter steps of each other, which is why a key never uses them`() {
        val neighbours = sameMillisecondNeighbours(NEIGHBOUR_PAIRS) { Version7UuidGenerator.timeOrdered() }

        neighbours.forEach { (first, second) -> (second isCounterStepOf first) shouldBe true }
    }

    @Test
    fun `an unguessable UUID is version 7 with the IETF variant and carries the current Unix time`() {
        val (uuid, window) = drawnWithin { Version7UuidGenerator.unguessable() }

        uuid.version() shouldBe UUID_VERSION_7
        uuid.variant() shouldBe IETF_VARIANT
        uuid.unixMillis shouldBeInRange window
    }

    @Test
    fun `unguessable UUIDs of one millisecond are never counter steps of each other`() {
        val neighbours = sameMillisecondNeighbours(NEIGHBOUR_PAIRS) { Version7UuidGenerator.unguessable() }

        neighbours.forEach { (first, second) -> (second isCounterStepOf first) shouldBe false }
    }

    @Test
    fun `one hundred thousand unguessable UUIDs drawn by eight threads at once are pairwise distinct`() {
        val drawn = inParallel { List(DISTINCT_DRAWS / THREADS) { Version7UuidGenerator.unguessable() } }.flatten()

        drawn shouldHaveSize DISTINCT_DRAWS
        drawn.toSet() shouldHaveSize DISTINCT_DRAWS
    }

    /** Draws one UUID and returns it with the closed range of Unix milliseconds that the clock read during the draw. */
    private fun drawnWithin(draw: () -> UUID): Pair<UUID, LongRange> {
        val before = System.currentTimeMillis()
        val uuid = draw()
        val after = System.currentTimeMillis()
        return uuid to before..after
    }

    /** Runs [task] in each of [THREADS] threads, all released at once behind a latch, and returns their results. */
    private fun <T> inParallel(task: () -> T): List<T> {
        val pool = Executors.newFixedThreadPool(THREADS)
        try {
            val start = CountDownLatch(1)
            val results =
                List(THREADS) {
                    pool.submit(
                        Callable {
                            start.await()
                            task()
                        },
                    )
                }
            start.countDown()
            return results.map { it.get() }
        } finally {
            pool.shutdownNow()
        }
    }

    private companion object {
        const val THREADS = 8
        const val DRAWS_PER_THREAD = 5_000
        const val DISTINCT_DRAWS = 100_000
        const val NEIGHBOUR_PAIRS = 300
        const val CLOCK_START = 1_700_000_000_000L
        const val CLOCK_STEP_DIVISOR = 64L
        const val CLOCK_JITTER = 7_919L
        const val CLOCK_JITTER_RANGE = 50L
    }
}
