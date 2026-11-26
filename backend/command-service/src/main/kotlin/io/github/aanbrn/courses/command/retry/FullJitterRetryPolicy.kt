// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import java.time.Duration
import java.util.random.RandomGenerator
import org.axonframework.common.infra.ComponentDescriptor
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.retry.RetryPolicy

class FullJitterRetryPolicy(
    private val base: Duration,
    private val cap: Duration,
    private val random: RandomGenerator,
) : RetryPolicy {
    override fun defineFor(
        message: Message,
        failure: Throwable,
        previousFailures: List<Array<Class<out Throwable>>>,
    ): RetryPolicy.Outcome = RetryPolicy.Outcome.doNotReschedule()

    override fun describeTo(descriptor: ComponentDescriptor) {
        descriptor.describeProperty("base", base)
    }

    companion object {
        const val MAX_SHIFT = 20
    }
}
