// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel.fixtures

import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Runs [task] in each of [threads] threads, all released at once behind a latch, and returns their results in thread
 * order.
 *
 * The latch makes the threads start their work together, so a test of a concurrent draw sees real contention and not
 * the staggered start of a pool that is still being filled. An exception of a task is rethrown by this call itself, not
 * wrapped in an [ExecutionException]. The pool is shut down before the call returns and the call waits up to 30 seconds
 * for its threads to end, so no thread of an earlier call is still working when the next test starts. A task has to
 * finish, or react to the interrupt that stops it, within that time. A call that has not failed fails itself when a
 * thread survives; a call that has failed rethrows its own exception and reports the surviving thread as a suppressed
 * [IllegalStateException] of it. A task whose result is still missing 60 seconds after the call began to wait for it
 * fails the call with a [java.util.concurrent.TimeoutException], so a deadlock fails the test and does not hang the
 * build. When the calling thread is interrupted during the final wait for the threads, after every result is in, the
 * call returns the results and leaves the interrupt flag set, and does not report a surviving thread.
 *
 * @param T the result type of a task
 * @param threads the number of threads, and so the number of results
 * @param task the work of one thread
 * @return the results of the tasks, one per thread
 */
fun <T> inParallel(threads: Int, task: () -> T): List<T> {
    val pool = Executors.newFixedThreadPool(threads)
    var failure: Throwable? = null
    var succeeded = false
    var interrupted = false
    val values =
        try {
            val start = CountDownLatch(1)
            val results =
                List(threads) {
                    pool.submit(
                        Callable {
                            start.await()
                            task()
                        },
                    )
                }
            start.countDown()
            results.map { it.get(TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS) }.also { succeeded = true }
        } catch (e: ExecutionException) {
            failure = e.cause ?: e
            null
        } catch (e: TimeoutException) {
            failure = e
            null
        } catch (e: InterruptedException) {
            // The flag stays clear until the wait below is over, because a set flag ends awaitTermination at once.
            interrupted = true
            failure = e
            null
        } finally {
            pool.shutdownNow()
            val terminated =
                try {
                    pool.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)
                } catch (_: InterruptedException) {
                    interrupted = true
                    // The wait was cut short, so it is unknown whether a thread survives.
                    null
                }
            if (interrupted) Thread.currentThread().interrupt()
            // A failed call keeps its own exception and carries the stuck pool as a suppressed one.
            if (terminated == false) {
                failure?.addSuppressed(IllegalStateException("A task ignored the shutdown of the pool"))
                check(!succeeded) { "A task ignored the shutdown of the pool" }
            }
        }
    return values ?: throw checkNotNull(failure)
}

private const val TASK_TIMEOUT_SECONDS = 60L

private const val TERMINATION_SECONDS = 30L
