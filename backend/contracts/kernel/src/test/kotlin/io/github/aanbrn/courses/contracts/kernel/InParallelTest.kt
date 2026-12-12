// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.github.aanbrn.courses.contracts.kernel.fixtures.inParallel
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration.Companion.seconds
import org.junit.jupiter.api.Test

/**
 * Specification of the `inParallel` fixture on the paths that its callers rarely take: the interrupt of the calling
 * thread, the failure of one task while another waits, several failures, the deadline of the whole call and the
 * validation of its arguments.
 *
 * A test addresses a task by its index, which is the order of submission. The pool of `inParallel` starts one thread
 * per task, and the factory of the pool numbers its threads in the order they are created, so the name of a thread
 * carries the index of the task it runs first.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class InParallelTest {

    @Test
    fun `a task that fails while an earlier task waits for ever fails the call with its own exception`() {
        val thrown =
            shouldThrow<IllegalStateException> {
                inParallel(TASKS_OF_TWO, timeout = LONG_TIMEOUT) {
                    if (taskIndex() == 0) Thread.sleep(BLOCKED_MILLIS) else error("task 1 failed")
                }
            }

        thrown.message shouldBe "task 1 failed"
    }

    /**
     * The call fails with the first failure in time and carries the later one as suppressed. Task 1 fails first and
     * task 0 fails second, so the order of the failures is not the order of the indexes.
     *
     * Every interleaving of the two threads gives the same outcome, and no step waits for a time:
     * 1. Task 1 fails only after task 0 is inside its body, which the two latches settle. Until task 1 fails, no task
     *    has failed, this test interrupts no thread and the deadline is far away, so the call has not shut the pool
     *    down and nothing can interrupt either task before that.
     * 2. Task 0 fails only after thread 1 has ended: `isAlive` is false after the join, and the end of a thread
     *    happens-before another thread sees it ended (JLS 17.4.4). The future of task 1 is in the completion queue
     *    before its thread ends, so the failure of task 1 is the first entry of the queue, and the only one when the
     *    call takes it.
     * 3. Thread 1 ends only after the call has taken that failure and shut the pool down, so the shutdown always
     *    interrupts task 0 while it waits for that end. The wait ignores the interrupt, so task 0 still ends with its
     *    own failure, which the call attaches as suppressed once the pool has ended.
     */
    @Test
    fun `when two tasks fail the call fails with the first failure in time and carries the other as suppressed`() {
        val firstFailingThread = AtomicReference<Thread>()
        val firstFailingEntered = CountDownLatch(1)
        val secondFailingEntered = CountDownLatch(1)
        val thrown =
            shouldThrow<IllegalStateException> {
                inParallel(TASKS_OF_TWO, timeout = LONG_TIMEOUT) {
                    if (taskIndex() == 1) {
                        firstFailingThread.set(Thread.currentThread())
                        firstFailingEntered.countDown()
                        secondFailingEntered.await()
                        error("failed first")
                    } else {
                        // The later failure belongs to the lower index, so an order by index would report it first. It
                        // would also wait for task 0, which waits for the end of thread 1, so it would end with a
                        // TimeoutException. After the count-down below, no wait that the shutdown can interrupt may
                        // come before the failure.
                        firstFailingEntered.await()
                        val firstThread = firstFailingThread.get()
                        secondFailingEntered.countDown()
                        joinUninterruptibly(firstThread)
                        error("failed second")
                    }
                }
            }

        thrown.message shouldBe "failed first"
        thrown.suppressed.map { it.message } shouldBe listOf("failed second")
    }

    @Test
    fun `a call whose tasks miss the deadline fails and says how many tasks and which did not finish`() {
        val thrown =
            shouldThrow<TimeoutException> {
                inParallel(TASKS_OF_THREE, timeout = SHORT_TIMEOUT) {
                    if (taskIndex() == 0) 0 else Thread.sleep(BLOCKED_MILLIS)
                }
            }

        thrown.message.shouldContain("2 of 3 tasks did not finish within 2s")
        thrown.message.shouldContain("task indexes [1, 2]")
    }

    @Test
    fun `no wait restarts the clock, so a second task that ends after the timeout fails the call`() {
        val thrown =
            shouldThrow<TimeoutException> {
                inParallel(TASKS_OF_TWO, timeout = DEADLINE) {
                    // The first task ends at 2 s and the second at 4 s, and the deadline is at 3 s. A wait that starts
                    // again when the first result arrives would give the second task until 5 s.
                    if (taskIndex() == 0) Thread.sleep(DEADLINE_FIRST_MILLIS) else Thread.sleep(DEADLINE_SECOND_MILLIS)
                }
            }

        thrown.message.shouldMatch(Regex("1 of 2 tasks did not finish within 3s.*task indexes \\[1].*"))
    }

    @Test
    fun `results arrive in thread order when every task ends within the timeout`() {
        val results = inParallel(TASKS_OF_THREE, timeout = LONG_TIMEOUT) { taskIndex() }

        results shouldBe listOf(0, 1, 2)
    }

    @Test
    fun `a number of threads or a timeout that is not positive is refused with a message that names the value`() {
        shouldThrow<IllegalArgumentException> { inParallel(0) { 1 } }.message shouldBe
            "threads must be positive but was 0"
        shouldThrow<IllegalArgumentException> { inParallel(-2) { 1 } }.message shouldBe
            "threads must be positive but was -2"
        shouldThrow<IllegalArgumentException> { inParallel(1, timeout = 0.seconds) { 1 } }.message shouldBe
            "timeout must be positive but was 0s"
        shouldThrow<IllegalArgumentException> { inParallel(1, timeout = (-1).seconds) { 1 } }.message shouldBe
            "timeout must be positive but was -1s"
    }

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

    /**
     * The index of the task that runs on the current thread, read from the name `pool-N-thread-M` of the pool thread.
     */
    private fun taskIndex(): Int = Thread.currentThread().name.substringAfterLast('-').toInt() - 1

    /**
     * Waits until [thread] has ended. The shutdown that follows the first failure of the call interrupts the waiting
     * task, and the wait has to end only when the thread has ended, so it joins again after an interrupt. `isAlive`
     * turning false happens-before the code after the loop (JLS 17.4.4). The interrupt is given back at the end, so the
     * pool still sees it.
     */
    private fun joinUninterruptibly(thread: Thread) {
        var interrupted = false
        while (thread.isAlive) {
            try {
                thread.join()
            } catch (_: InterruptedException) {
                interrupted = true
            }
        }
        if (interrupted) Thread.currentThread().interrupt()
    }

    private companion object {
        const val THREADS = 4
        const val TASKS_OF_TWO = 2
        const val TASKS_OF_THREE = 3
        const val BLOCKED_MILLIS = 60_000L
        const val JOIN_SECONDS = 30L
        // A task that has to end before a deadline ends at least 1 s before it. The second task of the deadline test
        // ends 1 s after its deadline and 1 s before the end of a restarted wait, so a runner that starts a thread or
        // reads the clock up to 1 s late changes neither the outcome of the test nor its power to catch a restarted
        // clock.
        const val DEADLINE_FIRST_MILLIS = 2_000L
        const val DEADLINE_SECOND_MILLIS = 4_000L
        val SHORT_TIMEOUT = 2.seconds
        val DEADLINE = 3.seconds
        val LONG_TIMEOUT = 30.seconds
    }
}
