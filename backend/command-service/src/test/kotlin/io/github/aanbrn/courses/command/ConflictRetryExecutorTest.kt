// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.kotest.matchers.shouldBe
import java.util.concurrent.CompletableFuture
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * The executor that runs delayed retries of conflicting commands must not strand a retry when the application stops:
 * the retrying command bus completes the result of a retried command only when the retry runs.
 */
class ConflictRetryExecutorTest {

    @Test
    fun `closing runs a retry that is scheduled but not yet due instead of dropping it`() {
        val retries = ConflictRetryExecutor()
        val result = CompletableFuture<String>()
        retries.executor.schedule({ result.complete("retried") }, RETRY_DELAY_MILLIS, TimeUnit.MILLISECONDS)

        retries.close()

        result.isDone shouldBe true
        result.get() shouldBe "retried"
    }

    @Test
    fun `closing stops the threads and accepts no new retry`() {
        val retries = ConflictRetryExecutor()

        retries.close()

        retries.executor.isTerminated shouldBe true
        assertThrows<RejectedExecutionException> { retries.executor.schedule({}, 1, TimeUnit.MILLISECONDS) }
    }

    private companion object {
        const val RETRY_DELAY_MILLIS = 150L
    }
}
