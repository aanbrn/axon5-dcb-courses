// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.correlation.CorrelationDataProvider

/**
 * Stamps the identity of a command and the number of its attempt into every event that the command appends, so that an
 * event names the decision record that decided it without carrying that record (D-04, SC4).
 *
 * Axon asks a correlation data provider for the data of the message that a unit of work handles, once when the handling
 * starts, and merges it into every message that the unit of work dispatches, events included. At that moment the
 * attempt that handles the command is running, so its number is [AttemptCounter.peek], and the capture advances the
 * counter only when that attempt ends. The event of a committed attempt therefore carries the number that the record of
 * the same attempt gets, and the record is found by `commandId` and `attempt` (the event `DecisionRecorded` carries
 * them as its own fields, and is not stamped, because it is published outside any command).
 *
 * Only a command gets the data; any other message gets none, so events of other origins never look like the outcome of
 * a command.
 *
 * @param attempts the counter that the [DecisionCaptureEngine] advances, which this provider only reads
 */
class DecisionReferenceProvider(private val attempts: AttemptCounter) : CorrelationDataProvider {

    /**
     * The data to merge into the messages dispatched while [message] is handled.
     *
     * @param message the message the unit of work handles
     * @return the identifier of a command and the number of its running attempt, otherwise nothing
     */
    override fun correlationDataFor(message: Message): Map<String, String> =
        if (message is CommandMessage) {
            val commandId = message.identifier()
            mapOf(MetadataKeys.COMMAND_ID to commandId, MetadataKeys.ATTEMPT to attempts.peek(commandId).toString())
        } else {
            emptyMap()
        }
}
