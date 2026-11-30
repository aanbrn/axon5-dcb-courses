// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel.fixtures

import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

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
 * build.
 *
 * @param threads the number of threads, and so the number of results
 * @param task the work of one thread
 * @return the results of the tasks, one per thread
 */
fun <T> inParallel(threads: Int, task: () -> T): List<T> {
    val pool = Executors.newFixedThreadPool(threads)
    var failure: Throwable? = null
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
        return results.map { it.get(TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS) }
    } catch (e: ExecutionException) {
        failure = e.cause ?: e
        throw failure
    } catch (e: Throwable) {
        failure = e
        throw e
    } finally {
        pool.shutdownNow()
        val terminated =
            try {
                pool.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                false
            }
        // A failed call keeps its own exception and carries the stuck pool as a suppressed one.
        if (failure == null) {
            check(terminated) { "A task ignored the shutdown of the pool" }
        } else if (!terminated) {
            failure.addSuppressed(IllegalStateException("A task ignored the shutdown of the pool"))
        }
    }
}

private const val TASK_TIMEOUT_SECONDS = 60L

private const val TERMINATION_SECONDS = 30L
