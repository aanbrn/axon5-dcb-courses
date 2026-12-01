// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import java.time.Duration
import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * The settings of the retry of conflicting commands, bound from the prefix `courses.command.retry`.
 *
 * A command whose append conflicts is dispatched again on the handling side, up to [maxRetries] times, after a random
 * delay that [FullJitterRetryPolicy] draws from `[0, min(cap, base * 2^n)]`. When the retries run out, the caller gets
 * a `CommandOverloadedException` instead of the store's own error.
 *
 * The defaults come from this derivation: the conflicts a command suffers are bounded by the commits that land on its
 * criteria while it retries, which is at most `min(contenders - 1, capacity)` in a race for the last seats, because a
 * rejection appends nothing and so cannot conflict with anyone. A base of 5 ms, a cap of 250 ms and 25 retries leave a
 * wide margin over a 40-way race at a capacity of 10 and keep the worst-case wait near 6 seconds. The 40-way test of
 * plan 03-17 against Axon Server is the proof of these numbers, not this derivation (D-33).
 *
 * The invalid combinations fail when the properties are bound, so that a misconfigured service stops at startup.
 *
 * @property base the ceiling of the delay before the first retry, at least 1 ms
 * @property cap the ceiling of the delay once the doubling has reached it, not below [base]
 * @property maxRetries the number of retries after the first dispatch, so that a command is dispatched at most
 *   `maxRetries + 1` times; zero turns the retry off and reports the first conflict as an overload
 */
@ConfigurationProperties("courses.command.retry")
data class ConflictRetryProperties(
    val base: Duration = Duration.ofMillis(DEFAULT_BASE_MILLIS),
    val cap: Duration = Duration.ofMillis(DEFAULT_CAP_MILLIS),
    val maxRetries: Int = DEFAULT_MAX_RETRIES,
) {
    init {
        require(base.toMillis() > 0) { "courses.command.retry.base must be at least 1 ms, but was $base." }
        require(cap >= base) {
            "courses.command.retry.cap ($cap) must not be below courses.command.retry.base ($base)."
        }
        require(maxRetries >= 0) { "courses.command.retry.max-retries must not be negative, but was $maxRetries." }
    }

    private companion object {
        const val DEFAULT_BASE_MILLIS = 5L
        const val DEFAULT_CAP_MILLIS = 250L
        const val DEFAULT_MAX_RETRIES = 25
    }
}
