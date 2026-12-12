// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel.fixtures

import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorCompletionService
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Runs [task] in each of [threads] threads, all released at once behind a latch, and returns their results in thread
 * order.
 *
 * The latch makes the threads start their work together, so a test of a concurrent draw sees real contention and not
 * the staggered start of a pool that is still being filled. The call waits for the tasks in the order in which they
 * end, so it does not matter which task is slow. An exception of a task is rethrown by this call itself, not wrapped in
 * an [ExecutionException]. The call fails with the first failure in time, and every other failure of a task becomes a
 * suppressed exception of it, in the order in which the tasks failed. The exception that a task gets from the interrupt
 * of the shutdown is the expected end of a task that was still working and is not reported.
 *
 * The [timeout] is one deadline for the whole call, measured from the moment the tasks are released, so every task has
 * to finish within it, and a task that ends late cannot be saved by the tasks before it. A call whose tasks miss the
 * deadline fails with a [TimeoutException] that says how many of the tasks did not finish and which, by index, so a
 * deadlock fails the test and does not hang the build. When a task fails while another task is blocked, the call fails
 * at once with the failure and does not wait for the deadline.
 *
 * The pool is shut down before the call returns and the call waits up to 30 seconds for its threads to end, so no
 * thread of an earlier call is still working when the next test starts. A task has to react to the interrupt that stops
 * it within that time. A call that has not failed fails itself when a thread survives; a call that has failed rethrows
 * its own exception and reports the surviving thread as a suppressed [IllegalStateException] of it. When the calling
 * thread is interrupted during the final wait for the threads, after every result is in, the call returns the results
 * and leaves the interrupt flag set, and does not report a surviving thread.
 *
 * @param T the result type of a task
 * @param threads the number of threads, and so the number of results; it has to be positive
 * @param timeout the time in which every task has to finish; it has to be positive
 * @param task the work of one thread
 * @return the results of the tasks, one per thread
 * @throws IllegalArgumentException when [threads] or [timeout] is not positive
 */
fun <T> inParallel(threads: Int, timeout: Duration = DEFAULT_TIMEOUT, task: () -> T): List<T> {
    require(threads > 0) { "threads must be positive but was $threads" }
    require(timeout.isPositive()) { "timeout must be positive but was $timeout" }
    val pool = Executors.newFixedThreadPool(threads)
    val completion = ExecutorCompletionService<T>(pool)
    var outcome: Outcome<T>? = null
    try {
        outcome = awaitInCompletionOrder(completion, threads, timeout, task)
    } finally {
        // The flag stays clear until the wait below is over, because a set flag ends awaitTermination at once.
        pool.shutdownNow()
        var interrupted = outcome is Outcome.Failed && outcome.interrupted
        val terminated =
            try {
                pool.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)
            } catch (_: InterruptedException) {
                interrupted = true
                // The wait was cut short, so it is unknown whether a thread survives.
                null
            }
        if (interrupted) Thread.currentThread().interrupt()
        // A failed call keeps its own exception and carries the other failures and the stuck pool as suppressed ones.
        val failure = (outcome as? Outcome.Failed)?.failure
        if (failure != null) failuresLeftIn(completion).forEach(failure::addSuppressed)
        if (terminated == false) {
            failure?.addSuppressed(IllegalStateException("A task ignored the shutdown of the pool"))
            check(outcome !is Outcome.Done) { "A task ignored the shutdown of the pool" }
        }
    }
    return when (val result = outcome) {
        is Outcome.Done -> result.values
        is Outcome.Failed -> throw result.failure
    }
}

/** How a call ended: with the results of its tasks, or with the failure that it reports. */
private sealed interface Outcome<out T> {
    class Done<T>(val values: List<T>) : Outcome<T>

    /** [interrupted] tells that the calling thread was interrupted, so the call gives the flag back at its end. */
    class Failed(val failure: Throwable, val interrupted: Boolean = false) : Outcome<Nothing>
}

/**
 * Releases the tasks and collects their results in the order in which they end, until all are in, one fails, the single
 * deadline passes or the calling thread is interrupted.
 */
private fun <T> awaitInCompletionOrder(
    completion: ExecutorCompletionService<T>,
    threads: Int,
    timeout: Duration,
    task: () -> T,
): Outcome<T> {
    val start = CountDownLatch(1)
    val futures =
        List(threads) {
            completion.submit(
                Callable {
                    start.await()
                    task()
                },
            )
        }
    start.countDown()
    val deadline = System.nanoTime() + timeout.inWholeNanoseconds
    val finished = ArrayList<IndexedValue<T>>(threads)
    var failed: Outcome.Failed? = null
    try {
        while (failed == null && finished.size < threads) {
            val next = completion.poll((deadline - System.nanoTime()).coerceAtLeast(0), TimeUnit.NANOSECONDS)
            if (next != null) {
                finished += IndexedValue(futures.indexOf(next), next.get())
            } else {
                failed = missedDeadline(futures, threads, timeout)
            }
        }
    } catch (e: ExecutionException) {
        failed = Outcome.Failed(e.cause ?: e)
    } catch (e: InterruptedException) {
        failed = Outcome.Failed(e, interrupted = true)
    }
    return failed ?: Outcome.Done(finished.sortedBy { it.index }.map { it.value })
}

/**
 * The failure of a call whose tasks did not all finish by the deadline, or `null` when every task has finished after
 * all: a task may end between the poll and this look, and then the next poll takes its result.
 */
private fun missedDeadline(futures: List<Future<*>>, threads: Int, timeout: Duration): Outcome.Failed? {
    val unfinished = futures.indices.filterNot { futures[it].isDone }
    return if (unfinished.isEmpty()) {
        null
    } else {
        Outcome.Failed(
            TimeoutException(
                "${unfinished.size} of $threads tasks did not finish within $timeout (task indexes $unfinished)",
            ),
        )
    }
}

/**
 * The failures of the tasks that ended after the call stopped waiting, in the order in which they ended. The
 * [InterruptedException] that the shutdown causes in a task that was still working is left out.
 */
private fun <T> failuresLeftIn(completion: ExecutorCompletionService<T>): List<Throwable> = buildList {
    while (true) {
        val future = completion.poll() ?: break
        try {
            future.get()
        } catch (e: ExecutionException) {
            val cause = e.cause ?: e
            if (cause !is InterruptedException) add(cause)
        }
    }
}

private val DEFAULT_TIMEOUT = 60.seconds

private const val TERMINATION_SECONDS = 30L
