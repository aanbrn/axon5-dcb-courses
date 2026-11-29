// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import io.github.aanbrn.courses.contracts.commands.CommandOverloaded
import org.axonframework.messaging.core.HandlerExecutionException

/**
 * The failure of a command whose append conflicted until the retries ran out.
 *
 * It replaces the store's own `AppendEventsTransactionRejectedException`, which is a detail of the event store, with a
 * typed error of the command service: the dispatcher reads [CommandOverloaded] from the details and answers with a
 * transient error (D-34).
 *
 * It has no cause, so that nothing the store said crosses the Axon Server hop. The connector copies the message of the
 * failure and of every cause into the error it sends, so a cause would carry Axon Server's conflict text to the caller.
 * It also classifies the error by walking the cause chain, so a non-transient cause, as the store's exception is, would
 * turn the error code into the non-transient one. The message names the attempt count and nothing else. The store's
 * exception is logged by [OverloadTranslatingRetryScheduler] and the decision record of the attempt records the
 * conflict, so the failure stays inside the command service. It extends [HandlerExecutionException], the base of
 * `CommandExecutionException` that carries the details, because the constructors of `CommandExecutionException` require
 * a cause; the dispatcher still receives a `CommandExecutionException` that the connector rebuilds with the same
 * details.
 *
 * It is deliberately not an `AxonNonTransientException`, for the same reason: a dispatcher would treat the overload as
 * final, although the same command can succeed a moment later, once the contention has passed.
 *
 * @param attempts how many times the command was dispatched before the retries ran out
 */
// UPSTREAM: UP-0018 CommandExecutionException requires a non-null cause; extend its base until it accepts none.
// UPSTREAM: UP-0003 The connector sends the cause chain's messages and transience; keep the overload causeless.
class CommandOverloadedException(attempts: Int) :
    HandlerExecutionException(overloadMessage(attempts), null, CommandOverloaded(attempts))

private fun overloadMessage(attempts: Int) =
    "The command was dispatched $attempts times and kept conflicting with concurrent decisions."
