// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import java.time.Duration
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.TimeUnit
import java.util.random.RandomGenerator
import org.axonframework.common.infra.ComponentDescriptor
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.retry.RetryPolicy

/**
 * Spaces the retries of a conflicting command with capped full jitter.
 *
 * The delay before retry `n` (counted from 0) is drawn uniformly from `[0, min(cap, base * 2^n)]` milliseconds.
 * Contenders that lost the same race would, with a fixed or a plain exponential delay, wake up at the same moments and
 * conflict again, round after round. Drawing from the whole interval instead of adding a small random term to a fixed
 * delay is what spreads them out: each contender picks its own moment, so far fewer of them collide in any round. The
 * interval grows with every failure, so a heavier contention gets a wider spread, and the cap keeps the longest wait,
 * and with it the latency a caller can see, bounded. This is the "full jitter" variant of exponential back-off.
 *
 * The random generator is a parameter, so that a test can seed it and assert the delays without depending on timing.
 * The policy never stops a retry, so compose it with a `MaxAttemptsPolicy` to bound the retries and a
 * `FilteringRetryPolicy` to select the failures.
 *
 * @param base the ceiling of the delay before the first retry, which doubles with each further one
 * @param cap the ceiling of the delay once the doubling has reached it
 * @param random the source of the jitter; the default draws from the [ThreadLocalRandom] of the calling thread
 */
class FullJitterRetryPolicy(
    private val base: Duration,
    private val cap: Duration,
    private val random: RandomGenerator = CurrentThreadRandom,
) : RetryPolicy {
    private val baseMillis = base.toMillis()
    private val capMillis = cap.toMillis()

    init {
        require(baseMillis > 0) { "The base of the back-off must be at least 1 ms, but was $base." }
        require(capMillis >= baseMillis) { "The cap of the back-off ($cap) must not be below its base ($base)." }
    }

    /**
     * Reschedules the command after a random delay below the ceiling of the retry that is about to run.
     *
     * @param message the command that failed
     * @param failure the failure of the last attempt
     * @param previousFailures the failures of the attempts before the last one, so that its size is the index of the
     *   retry that is about to run
     * @return an outcome that reschedules the command in `[0, min(cap, base * 2^n)]` milliseconds
     */
    override fun defineFor(
        message: Message,
        failure: Throwable,
        previousFailures: List<Array<Class<out Throwable>>>,
    ): RetryPolicy.Outcome =
        RetryPolicy.Outcome.rescheduleIn(
            random.nextLong(ceilingAfter(previousFailures.size) + 1),
            TimeUnit.MILLISECONDS,
        )

    /** The largest delay in milliseconds after [failures] earlier failures, without ever overflowing the shift. */
    private fun ceilingAfter(failures: Int): Long {
        val shift = failures.coerceAtMost(MAX_SHIFT)
        // `base * 2^shift > cap` is decided by the division, so that the product is never formed.
        return if (baseMillis > capMillis shr shift) capMillis else baseMillis shl shift
    }

    override fun describeTo(descriptor: ComponentDescriptor) {
        descriptor.describeProperty("base", base)
        descriptor.describeProperty("cap", cap)
    }

    /** The constants of the policy. */
    companion object {
        /** The doubling stops after this many failures: `2^20` ms is more than 17 minutes, far above any sane cap. */
        const val MAX_SHIFT = 20
    }
}

/**
 * A [RandomGenerator] that draws from the [ThreadLocalRandom] of whichever thread calls it.
 *
 * The retry runs on the threads of the retry executor, not on the one that built the policy, and a `ThreadLocalRandom`
 * obtained once must not be shared across threads. Looking it up on every draw keeps the default free of contention and
 * correct on any thread.
 */
internal object CurrentThreadRandom : RandomGenerator {
    override fun nextLong(): Long = ThreadLocalRandom.current().nextLong()

    override fun nextLong(bound: Long): Long = ThreadLocalRandom.current().nextLong(bound)
}
