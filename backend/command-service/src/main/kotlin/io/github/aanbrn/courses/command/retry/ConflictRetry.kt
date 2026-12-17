// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import java.util.concurrent.CompletableFuture
import java.util.concurrent.ScheduledExecutorService
import java.util.random.RandomGenerator
import org.axonframework.common.FutureUtils
import org.axonframework.common.infra.ComponentDescriptor
import org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException
import org.axonframework.messaging.commandhandling.CommandBus
import org.axonframework.messaging.commandhandling.CommandHandler
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.commandhandling.CommandResultMessage
import org.axonframework.messaging.core.QualifiedName
import org.axonframework.messaging.core.retry.FilteringRetryPolicy
import org.axonframework.messaging.core.retry.MaxAttemptsPolicy
import org.axonframework.messaging.core.retry.RetryPolicy
import org.axonframework.messaging.core.retry.RetryScheduler
import org.axonframework.messaging.core.unitofwork.ProcessingContext

/**
 * The order of the conflict retry among the command bus decorators.
 *
 * A lower order is applied closer to the bus that handles the command. The distributed command bus has order
 * `Int.MIN_VALUE + 50`, so the retry sits below it and wraps the local handling segment. That is the only place where
 * the retry sees the real [AppendEventsTransactionRejectedException]: a retry on the dispatching side, where Axon
 * registers its own at `Int.MIN_VALUE + 1000`, receives a remote error that carries only the text of the original. A
 * policy there that checks the type never matches, and one that matches the text does, but it depends on the wording of
 * a message, and the remote error it would see already carries the store's text; ADR-0024 keeps the retry here for
 * these two reasons.
 *
 * Register the [ConflictRetryingCommandBus] as a decorator at this order, and never register a [RetryScheduler]
 * component, because that adds Axon's own dispatch-side retry on top.
 */
// UPSTREAM: UP-0003 A remote DCB conflict reaches the dispatcher without its type; retry on the handling side instead.
const val CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10

/**
 * Creates the policy that retries a command whose append conflicted, and nothing else.
 *
 * A DCB conflict means that another decision appended an event this decision's criteria match, so the decision has to
 * run again on fresh events. Axon classifies the conflict as non-transient and never retries it by default, hence the
 * filter on the cause chain. Any other failure, including a business failure or a lost connection, is reported at once.
 * Retries are bounded by [ConflictRetryProperties.maxRetries] and spaced by [FullJitterRetryPolicy], so that contenders
 * of the same race back off apart instead of together.
 *
 * `maxRetries` counts retries, which is how Axon's `MaxAttemptsPolicy` reads its bound: a command is dispatched at most
 * `maxRetries + 1` times, and the conflict of the last attempt is reported to the caller as a
 * [CommandOverloadedException], see [ConflictRetryingCommandBus].
 *
 * @param properties the bound and the back-off of the retries
 * @param random the source of the jitter; a test passes a seeded generator
 * @return the policy for a [ConflictRetryingCommandBus]
 */
fun conflictRetryPolicy(
    properties: ConflictRetryProperties = ConflictRetryProperties(),
    random: RandomGenerator = CurrentThreadRandom,
): RetryPolicy =
    MaxAttemptsPolicy(
        FilteringRetryPolicy(FullJitterRetryPolicy(properties.base, properties.cap, random), ::isConflict),
        properties.maxRetries,
    )

/**
 * Dispatches a command again after each failure that [policy] retries, and turns the conflict it stops retrying into a
 * [CommandOverloadedException].
 *
 * After a failed attempt the policy decides, given the failure and the cause classes of the attempts before it, as it
 * does for Axon's `AsyncRetryScheduler`. When it reschedules, the same command message is dispatched to [delegate]
 * again after the delay, on [executor], so a retry keeps the command id and the idempotency key, and the context of the
 * first dispatch. When it stops, a conflict is logged here at `WARNING` with the store's exception attached and
 * replaced by an overload built from the number of attempts, and any other failure, such as a business failure or a
 * lost connection, reaches the caller as it is. A failure that [delegate] throws instead of returning counts like a
 * returned one, so that no retry ends without completing its command. When [executor] rejects a retry because it is
 * shutting down, the caller receives the rejection instead of waiting for a retry that never runs.
 *
 * The overload has no cause on purpose: the connector would copy the store's text into the error it sends to the caller
 * and would classify the overload as non-transient by the store's exception. The store failure stays in this service's
 * log.
 *
 * This decorator takes the place of Axon's `RetryingCommandBus` with an `AsyncRetryScheduler`, because that scheduler
 * never completes a retry whose dispatch throws, so the command's future waits for good. Upstream fixed that only for
 * Axon Framework 5.5.0. Before 5.4.3 the bus could also lose a retried result in its nested message streams, when a
 * retry completed on the executor while the dispatching thread was still reading. This decorator composes
 * [CompletableFuture]s only and builds no message stream. The same policy is kept, so the switch back changes no retry
 * decision.
 *
 * @param delegate the bus that handles the command, below the retry
 * @param policy decides after each failed attempt whether and when the command is dispatched again, see
 *   [conflictRetryPolicy]
 * @param executor runs the delayed retries; the caller owns it and shuts it down with the application
 */
// UPSTREAM: UP-0021 5.4.3 fixed the lost retry result; restoring Axon's retry chain waits for the UP-0026 fix.
class ConflictRetryingCommandBus(
    private val delegate: CommandBus,
    private val policy: RetryPolicy,
    private val executor: ScheduledExecutorService,
) : CommandBus {

    /**
     * Subscribes [handler] to the bus below the retry.
     *
     * @param name the name of the commands that [handler] handles
     * @param handler the handler to subscribe
     * @return this decorator, so that further subscriptions go through it
     */
    override fun subscribe(name: QualifiedName, handler: CommandHandler): CommandBus {
        delegate.subscribe(name, handler)
        return this
    }

    /**
     * Dispatches [command] and dispatches it again after each failure that [policy] retries.
     *
     * @param command the command to dispatch
     * @param processingContext the context of the dispatch, if any, which every retry receives as well
     * @return the result of the first attempt that succeeds, or else the failure of the last attempt: an overload for a
     *   conflict, any other failure as it is
     */
    override fun dispatch(
        command: CommandMessage,
        processingContext: ProcessingContext?,
    ): CompletableFuture<CommandResultMessage> = attempt(command, processingContext, emptyList())

    override fun describeTo(descriptor: ComponentDescriptor) {
        descriptor.describeWrapperOf(delegate)
        descriptor.describeProperty("retryPolicy", policy)
        descriptor.describeProperty("executor", executor)
    }

    /** Dispatches [command] once; [failures] are the cause classes of the attempts that failed before this one. */
    // UPSTREAM: UP-0026 Axon's AsyncRetryScheduler hangs when a retry's dispatch throws; count a throw as a failure.
    private fun attempt(
        command: CommandMessage,
        context: ProcessingContext?,
        failures: List<Array<Class<out Throwable>>>,
    ): CompletableFuture<CommandResultMessage> =
        FutureUtils.runFailing { delegate.dispatch(command, context) }
            .exceptionallyCompose { failure -> afterFailure(command, context, FutureUtils.unwrap(failure), failures) }

    /** Schedules the next attempt after [failure] when [policy] says so, and fails with the final failure otherwise. */
    private fun afterFailure(
        command: CommandMessage,
        context: ProcessingContext?,
        failure: Throwable,
        failures: List<Array<Class<out Throwable>>>,
    ): CompletableFuture<CommandResultMessage> {
        val outcome = policy.defineFor(command, failure, failures)
        if (!outcome.shouldReschedule()) {
            return CompletableFuture.failedFuture(finalFailure(command, failure, failures.size + 1))
        }
        val history = failures.plusElement(causeClasses(failure))
        val retried = CompletableFuture<CommandResultMessage>()
        // A rejected retry throws here, and the future of this attempt fails with the rejection.
        executor.schedule(
            { relay(attempt(command, context, history), retried) },
            outcome.rescheduleInterval(),
            outcome.rescheduleIntervalTimeUnit(),
        )
        return retried
    }

    /**
     * The failure the caller receives once [policy] stops after [attempts] dispatches: an overload for a conflict,
     * logged with the store's exception, and any other failure as it is.
     */
    // UPSTREAM: UP-0003 The connector sends the cause chain's text and transience; build the overload without a cause.
    private fun finalFailure(command: CommandMessage, failure: Throwable, attempts: Int): Throwable {
        if (!isConflict(failure)) {
            return failure
        }
        LOGGER.log(
            System.Logger.Level.WARNING,
            "Command ${command.type()} kept conflicting and ran out of retries after $attempts attempts",
            failure,
        )
        return CommandOverloadedException(attempts)
    }

    private companion object {
        private val LOGGER: System.Logger = System.getLogger(ConflictRetryingCommandBus::class.java.name)
    }
}

/** Completes [target] with the outcome of [source], without the `CompletionException` that a dependent stage adds. */
private fun <T> relay(source: CompletableFuture<T>, target: CompletableFuture<T>) {
    source.whenComplete { result: T?, failure: Throwable? ->
        if (failure == null) target.complete(result) else target.completeExceptionally(FutureUtils.unwrap(failure))
    }
}

/** The classes of [failure] and of its causes, outermost first: the history entry that Axon's retry policies read. */
private fun causeClasses(failure: Throwable): Array<Class<out Throwable>> {
    val classes: List<Class<out Throwable>> = generateSequence(failure) { it.cause }.map { it.javaClass }.toList()
    return classes.toTypedArray()
}

/** Whether a DCB conflict, the only failure worth another dispatch, is in the cause chain of [failure]. */
private fun isConflict(failure: Throwable): Boolean =
    generateSequence(failure) { it.cause }.any { it is AppendEventsTransactionRejectedException }
