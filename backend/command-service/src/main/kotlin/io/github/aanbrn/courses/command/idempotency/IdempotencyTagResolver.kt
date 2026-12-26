// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.Tags
import org.axonframework.eventsourcing.eventstore.TagResolver
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.Tag

/**
 * Tags every event that a command with an idempotency key appends with that key, `idempotency=<key>`, on top of the
 * tags of the resolver it decorates (D-10).
 *
 * The check of [IdempotencyInterceptor] sources the events of a key by this tag, so the key is part of the consistency
 * boundary of the decision. Without the tag the check would find nothing, silently, and a resent command would be
 * decided again.
 *
 * The key is read from the command that the unit of work handles, never from another message: an event that is appended
 * while an event is handled does not inherit the key of that event, and an event published without a unit of work, such
 * as a decision record, gets no key.
 *
 * @param delegate resolves every other tag of an event
 */
class IdempotencyTagResolver(private val delegate: TagResolver) : TagResolver by delegate {

    /**
     * Resolves the tags of [event] and adds the key of the command that is handled in [context].
     *
     * The key is added on every call and outside the delegate, because Axon's default form of this method ignores the
     * message in the context and caches the tags of an event for the unit of work.
     *
     * @param event the event to tag
     * @param context the unit of work in which the event is appended, or `null` for an event published outside one
     * @return the tags of the delegate, plus `idempotency=<key>` when the unit of work handles a command with a key
     */
    override fun resolve(event: EventMessage, context: ProcessingContext?): Set<Tag> {
        val tags = delegate.resolve(event, context)
        val command = context?.let { Message.fromContext(it) } as? CommandMessage
        val key = command?.metadata()?.get(MetadataKeys.IDEMPOTENCY_KEY)
        return if (key == null) tags else tags + Tag.of(Tags.IDEMPOTENCY, key)
    }
}
