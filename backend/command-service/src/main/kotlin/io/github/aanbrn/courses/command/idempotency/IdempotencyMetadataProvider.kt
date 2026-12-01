// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.correlation.CorrelationDataProvider

/**
 * Stamps the idempotency key and the fingerprint of a command into every event that the command appends (D-09).
 *
 * Axon asks a correlation data provider for the data of the message that a unit of work handles, and merges it into
 * every message that the unit of work dispatches, events included. The key is copied as it was sent, the fingerprint is
 * [fingerprintOf] the command, and a later command that reuses the key reads the fingerprint back from the first event
 * of the key (see [IdempotencyInterceptor]).
 *
 * Only a command that carries the key gets the data; any other message, and a command without a key, gets none, so
 * events of other origins never look like the outcome of a keyed command.
 */
class IdempotencyMetadataProvider : CorrelationDataProvider {

    /**
     * The data to merge into the messages dispatched while [message] is handled.
     *
     * @param message the message the unit of work handles
     * @return the key and the fingerprint of a keyed command, otherwise nothing
     */
    override fun correlationDataFor(message: Message): Map<String, String> =
        if (message is CommandMessage) dataOf(message) else emptyMap()

    private fun dataOf(command: CommandMessage): Map<String, String> {
        val key = command.metadata()[MetadataKeys.IDEMPOTENCY_KEY] ?: return emptyMap()
        return mapOf(MetadataKeys.IDEMPOTENCY_KEY to key, MetadataKeys.COMMAND_FINGERPRINT to fingerprintOf(command))
    }
}
