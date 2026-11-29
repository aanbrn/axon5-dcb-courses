// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import java.util.concurrent.ScheduledExecutorService
import java.util.random.RandomGenerator
import org.axonframework.common.infra.ComponentDescriptor
import org.axonframework.common.infra.DescribableComponent
import org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageStream
import org.axonframework.messaging.core.retry.AsyncRetryScheduler
import org.axonframework.messaging.core.retry.FilteringRetryPolicy
import org.axonframework.messaging.core.retry.MaxAttemptsPolicy
import org.axonframework.messaging.core.retry.RetryScheduler
import org.axonframework.messaging.core.unitofwork.ProcessingContext

/**
 * The order of the retrying command bus among the command bus decorators.
 *
 * A lower order is applied closer to the bus that handles the command. The distributed command bus has order
 * `Int.MIN_VALUE + 50`, so the retry sits below it and wraps the local handling segment. That is the only place where
 * the retry sees the real [AppendEventsTransactionRejectedException]: a retry on the dispatching side, where Axon
 * registers its own at `Int.MIN_VALUE + 1000`, receives a remote error that carries only the text of the original. A
 * policy there that checks the type never matches, and one that matches the text does, but it depends on the wording of
 * a message, and the remote error it would see already carries the store's text; ADR-0024 keeps the retry here for
 * these two reasons.
 *
 * Register the retrying bus as a decorator at this order, and never register a [RetryScheduler] component, because that
 * adds Axon's own dispatch-side retry on top.
 */
// UPSTREAM: UP-0003 A remote DCB conflict reaches the dispatcher without its type; retry on the handling side instead.
const val CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10

/**
 * Creates the scheduler that retries a command whose append conflicted, and nothing else.
 *
 * A DCB conflict means that another decision appended an event this decision's criteria match, so the decision has to
 * run again on fresh events. Axon classifies the conflict as non-transient and never retries it by default, hence the
 * filter on the cause chain. Any other failure, including a business failure or a lost connection, is reported at once.
 * Retries are bounded by [ConflictRetryProperties.maxRetries] and spaced by [FullJitterRetryPolicy], so that contenders
 * of the same race back off apart instead of together. When the retries run out, the caller gets a
 * [CommandOverloadedException] instead of the store's own exception, see [OverloadTranslatingRetryScheduler].
 *
 * `maxRetries` counts retries, which is how Axon's `MaxAttemptsPolicy` reads its bound: a command is dispatched at most
 * `maxRetries + 1` times, and the conflict of the last attempt is reported to the caller.
 *
 * @param executor runs the delayed retries; the caller owns it and shuts it down with the application
 * @param properties the bound and the back-off of the retries
 * @param random the source of the jitter; a test passes a seeded generator
 * @return the scheduler for a retrying command bus
 */
fun conflictRetryScheduler(
    executor: ScheduledExecutorService,
    properties: ConflictRetryProperties = ConflictRetryProperties(),
    random: RandomGenerator = CurrentThreadRandom,
): RetryScheduler =
    OverloadTranslatingRetryScheduler(
        AsyncRetryScheduler(
            MaxAttemptsPolicy(
                FilteringRetryPolicy(FullJitterRetryPolicy(properties.base, properties.cap, random), ::isConflict),
                properties.maxRetries,
            ),
            executor,
        ),
        properties.maxRetries,
    )

/**
 * Turns the conflict that a retry gave up on into a [CommandOverloadedException], and leaves every other failure alone.
 *
 * The conflict is logged here at `WARNING` with the failure attached, and the overload is built from the attempt count
 * only. It has no cause on purpose: the connector would copy the store's text into the error it sends to the caller and
 * would classify the overload as non-transient by the store's exception. The store failure stays in this service's log.
 *
 * The delegate's stream fails with a conflict only when its policy stopped retrying, because it consumes the failures
 * it retries. So a conflict that reaches this scheduler's stream means the bound of [maxRetries] is exhausted, and the
 * command was dispatched `maxRetries + 1` times. A failure that is not a conflict was never retried and keeps its type,
 * so that a business failure or a lost connection reaches the caller as it is.
 *
 * @param delegate the scheduler that retries and gives up
 * @param maxRetries the bound the delegate retries up to, which fixes the attempt count of the overload
 */
// UPSTREAM: UP-0019 A cause would carry the store's text and a non-transient code; build the overload without one.
class OverloadTranslatingRetryScheduler(private val delegate: RetryScheduler, private val maxRetries: Int) :
    RetryScheduler, DescribableComponent {
    /**
     * Schedules the retry through the delegate and translates the failure of an exhausted one.
     *
     * @param M the type of the command message
     * @param R the type of the result message
     * @param message the command to dispatch again
     * @param processingContext the context of the dispatch, if any
     * @param cause the failure of the attempt that has just failed
     * @param dispatcher dispatches the command again
     * @return the stream of the retried command, which fails with an overload when the conflicts outlast the bound
     */
    override fun <M : Message, R : Message> scheduleRetry(
        message: M,
        processingContext: ProcessingContext?,
        cause: Throwable,
        dispatcher: RetryScheduler.Dispatcher<M, R>,
    ): MessageStream<R> =
        delegate.scheduleRetry(message, processingContext, cause, dispatcher).onErrorContinue { failure ->
            if (isConflict(failure)) {
                val attempts = maxRetries + 1
                LOGGER.log(
                    System.Logger.Level.WARNING,
                    "Command ${message.type()} kept conflicting and ran out of retries after $attempts attempts",
                    failure,
                )
                MessageStream.failed(CommandOverloadedException(attempts))
            } else {
                MessageStream.failed(failure)
            }
        }

    override fun describeTo(descriptor: ComponentDescriptor) {
        descriptor.describeWrapperOf(delegate)
        descriptor.describeProperty("maxRetries", maxRetries)
    }

    private companion object {
        private val LOGGER: System.Logger = System.getLogger(OverloadTranslatingRetryScheduler::class.java.name)
    }
}

/** Whether a DCB conflict, the only failure worth another dispatch, is in the cause chain of [failure]. */
private fun isConflict(failure: Throwable): Boolean =
    generateSequence(failure) { it.cause }.any { it is AppendEventsTransactionRejectedException }
