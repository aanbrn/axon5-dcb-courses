// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import io.github.aanbrn.courses.contracts.commands.CommandOverloaded
import org.axonframework.messaging.commandhandling.CommandExecutionException

/**
 * The failure of a command whose append conflicted until the retries ran out.
 *
 * It replaces the store's own `AppendEventsTransactionRejectedException`, which is a detail of the event store, with a
 * typed error of the command service: the dispatcher reads [CommandOverloaded] from the details and answers with a
 * transient error (D-34). The message names the attempt count and nothing the store said, so that no store text reaches
 * a caller, and the store's exception stays on the cause for the logs of this service.
 *
 * It is deliberately not an `AxonNonTransientException`. Axon maps such an exception to a non-transient error code, and
 * a dispatcher would then treat the overload as final, although the same command can succeed a moment later, once the
 * contention has passed.
 *
 * @param attempts how many times the command was dispatched before the retries ran out
 * @param cause the conflict of the last attempt
 */
class CommandOverloadedException(
    attempts: Int,
    cause: Throwable,
) : CommandExecutionException(overloadMessage(attempts), cause, CommandOverloaded(attempts))

private fun overloadMessage(attempts: Int) =
    "The command was dispatched $attempts times and kept conflicting with concurrent decisions."
