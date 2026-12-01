// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.comparables.shouldBeBetween
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import java.time.Duration
import java.util.SplittableRandom
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.retry.RetryPolicy
import org.junit.jupiter.api.Test

/**
 * The delay between the retries of a conflicting command: uniform in `[0, min(cap, base * 2^n)]`, deterministic for a
 * seeded random generator, and bounded by validated properties. The random generator is injected, so no test depends on
 * timing.
 */
class FullJitterRetryPolicyTest {
    private val message = GenericCommandMessage(MessageType("retry-test"), "payload")

    private fun delayAfter(policy: RetryPolicy, failures: Int): RetryPolicy.Outcome {
        val previous = List(failures) { arrayOf<Class<out Throwable>>(IllegalStateException::class.java) }
        return policy.defineFor(message, IllegalStateException("conflict"), previous)
    }

    @Test
    fun `the delay stays within zero and the capped exponential ceiling for any base, cap and failure count`() {
        runBlocking {
            checkAll(Arb.long(1L..MAX_BASE_MILLIS), Arb.long(0L..CAP_SPAN_MILLIS), Arb.int(0..MAX_FAILURES)) {
                base,
                capSpan,
                failures ->
                val cap = base + capSpan
                val policy =
                    FullJitterRetryPolicy(
                        Duration.ofMillis(base),
                        Duration.ofMillis(cap),
                        SplittableRandom(failures.toLong()),
                    )

                val outcome = delayAfter(policy, failures)

                val ceiling = minOf(cap, base shl failures.coerceAtMost(FullJitterRetryPolicy.MAX_SHIFT))
                outcome.shouldReschedule() shouldBe true
                outcome.rescheduleIntervalTimeUnit() shouldBe TimeUnit.MILLISECONDS
                outcome.rescheduleInterval().shouldBeBetween(0L, ceiling)
            }
        }
    }

    @Test
    fun `the ceiling equals the cap after many failures without overflowing the shift`() {
        val cap = Duration.ofMillis(CAP_MILLIS)
        val maxDelay =
            (0 until SAMPLES).maxOf { seed ->
                val policy = FullJitterRetryPolicy(Duration.ofMillis(BASE_MILLIS), cap, SplittableRandom(seed.toLong()))
                delayAfter(policy, MAX_FAILURES).rescheduleInterval()
            }

        maxDelay.shouldBeBetween(CAP_MILLIS / 2, CAP_MILLIS)
    }

    @Test
    fun `two policies with the same seed produce the same delay sequence`() {
        fun sequence(seed: Long): List<Long> {
            val policy =
                FullJitterRetryPolicy(
                    Duration.ofMillis(BASE_MILLIS),
                    Duration.ofMillis(CAP_MILLIS),
                    SplittableRandom(seed),
                )
            return (0..MAX_FAILURES).map { delayAfter(policy, it).rescheduleInterval() }
        }

        sequence(SEED) shouldBe sequence(SEED)
    }

    @Test
    fun `a policy with a base below one millisecond is rejected and names the base`() {
        val failure =
            shouldThrow<IllegalArgumentException> {
                FullJitterRetryPolicy(Duration.ZERO, Duration.ofMillis(CAP_MILLIS), SplittableRandom(SEED))
            }

        failure.message.orEmpty() shouldContain "at least 1 ms"
    }

    @Test
    fun `a policy with a cap below its base is rejected and names both`() {
        val failure =
            shouldThrow<IllegalArgumentException> {
                FullJitterRetryPolicy(Duration.ofMillis(BASE_MILLIS), Duration.ofMillis(BASE_MILLIS - 1))
            }

        failure.message.orEmpty() shouldContain "must not be below its base"
    }

    @Test
    fun `the default random draws a delay within the ceiling on any thread`() {
        val policy = FullJitterRetryPolicy(Duration.ofMillis(BASE_MILLIS), Duration.ofMillis(CAP_MILLIS))

        repeat(SAMPLES) { delayAfter(policy, it % MAX_FAILURES).rescheduleInterval().shouldBeBetween(0L, CAP_MILLIS) }
    }

    @Test
    fun `the default random draws below a bound and without one from the thread that asks`() {
        repeat(SAMPLES) { CurrentThreadRandom.nextLong(CAP_MILLIS).shouldBeBetween(0L, CAP_MILLIS - 1) }

        CurrentThreadRandom.nextLong() shouldNotBe CurrentThreadRandom.nextLong()
    }

    @Test
    fun `the default properties are a base of 5 ms, a cap of 250 ms and 25 retries`() {
        val defaults = ConflictRetryProperties()

        defaults.base shouldBe Duration.ofMillis(5)
        defaults.cap shouldBe Duration.ofMillis(250)
        defaults.maxRetries shouldBe 25
    }

    @Test
    fun `a base of zero is rejected`() {
        shouldThrow<IllegalArgumentException> { ConflictRetryProperties(base = Duration.ZERO) }
    }

    @Test
    fun `a cap below the base is rejected`() {
        shouldThrow<IllegalArgumentException> {
            ConflictRetryProperties(base = Duration.ofMillis(10), cap = Duration.ofMillis(9))
        }
    }

    @Test
    fun `a negative retry bound is rejected`() {
        shouldThrow<IllegalArgumentException> { ConflictRetryProperties(maxRetries = -1) }
    }

    private companion object {
        const val MAX_BASE_MILLIS = 50L
        const val CAP_SPAN_MILLIS = 950L
        const val MAX_FAILURES = 40
        const val BASE_MILLIS = 5L
        const val CAP_MILLIS = 250L
        const val SAMPLES = 200
        const val SEED = 42L
    }
}
