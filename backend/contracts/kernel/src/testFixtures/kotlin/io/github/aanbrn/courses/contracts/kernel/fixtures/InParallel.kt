// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel.fixtures

import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

/**
 * Runs [task] in each of [threads] threads, all released at once behind a latch, and returns their results in thread
 * order.
 *
 * The latch makes the threads start their work together, so a test of a concurrent draw sees real contention and not
 * the staggered start of a pool that is still being filled. An exception of a task is rethrown by this call. The pool
 * is shut down before the call returns.
 *
 * @param threads the number of threads, and so the number of results
 * @param task the work of one thread
 * @return the results of the tasks, one per thread
 */
fun <T> inParallel(threads: Int, task: () -> T): List<T> {
    val pool = Executors.newFixedThreadPool(threads)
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
        return results.map { it.get() }
    } finally {
        pool.shutdownNow()
    }
}
