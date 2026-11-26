// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.IdempotencyRejection
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import io.github.aanbrn.courses.contracts.kernel.Tags
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.commandhandling.GenericCommandResultMessage
import org.axonframework.messaging.core.DelayedMessageStream
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageHandlerInterceptor
import org.axonframework.messaging.core.MessageHandlerInterceptorChain
import org.axonframework.messaging.core.MessageStream
import org.axonframework.messaging.core.MessageTypeResolver
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag

/**
 * Makes every state-changing command safely repeatable, inside the DCB decision of the command (D-07 to D-12).
 *
 * The interceptor runs in the unit of work of the command, before its handler, and does this:
 * 1. It reads the [IdempotencyKey] from the command metadata. A missing or malformed key fails the command as a
 *    technical error, never as a business rejection (D-12): the BFF guarantees a key.
 * 2. It sources the events tagged `idempotency=<key>` through the event store transaction of the same unit of work.
 *    Sourcing in the transaction of the command adds the key criterion to the criteria of the append, so the key is
 *    part of the consistency boundary of the decision: two commands with one key that run at the same time cannot both
 *    append, because the second append conflicts with the first, and its retry then finds the first events here.
 * 3. No event of the key means a first use, and the command proceeds to its handler.
 * 4. Events of the key whose fingerprint equals the fingerprint of this command mean a resend: the command is answered
 *    with the success of its result type, the handler is not called, and nothing is appended (D-07). Only a success is
 *    restored. A command that a business rule rejected appended nothing, so a resend finds no events and is decided
 *    afresh (D-08).
 * 5. Events of the key with another fingerprint mean that the key was used for another command or payload: the command
 *    is answered with the rejection `idempotency-key-reused` of its own result type, and nothing is appended (D-09).
 *
 * The fingerprint is read from the first event the key criterion returns; every event of one command carries the same
 * one (see [IdempotencyMetadataProvider]). The tag of the key is added to every event by `KotlinTagResolver`.
 *
 * @param eventStore the event store whose transaction the check sources through
 * @param messageTypeResolver resolves the message type of a restored outcome the way the handlers' results are resolved
 * @param commandTypes the state-changing commands whose outcomes can be restored, found by their message type name
 * @param outcomes restores the success and the rejection of a command from its sealed result type
 */
class IdempotencyInterceptor(
    private val eventStore: EventStore,
    private val messageTypeResolver: MessageTypeResolver,
    commandTypes: Collection<Class<*>> = STATE_CHANGING_COMMANDS,
    private val outcomes: CommandOutcomes = CommandOutcomes(),
) : MessageHandlerInterceptor<CommandMessage> {

    private val commandTypesByName: Map<String, Class<*>> = commandTypes.associateBy {
        messageTypeResolver.resolveOrThrow(it).qualifiedName().fullName()
    }

    /**
     * Answers a resend of [message] from the events of its key, or lets the command proceed.
     *
     * @param message the command being handled
     * @param context the unit of work of the command
     * @param interceptorChain the rest of the handling, which includes the handler
     * @return the result of the handler, the restored outcome of a resend, or a failure for a missing or malformed key
     */
    override fun interceptOnHandle(
        message: CommandMessage,
        context: ProcessingContext,
        interceptorChain: MessageHandlerInterceptorChain<CommandMessage>,
    ): MessageStream<*> {
        val key = runCatching {
            keyOf(message)
        }
            .getOrElse {
                return MessageStream.failed<Message>(it)
            }
        // The transaction keeps the context it was first asked for and tags every event of the unit of work with it.
        // This
        // check asks first, before the handler adds the command to the context, so it adds the command itself: without
        // it `KotlinTagResolver` finds no command and no event would carry the tag of the key.
        val firstUse =
            eventStore
                .transaction(Message.addToContext(context, message))
                .source(
                    SourcingCondition.conditionFor(
                        EventCriteria.havingTags(Tag.of(Tags.IDEMPOTENCY, key.toString())),
                    ),
                )
                .reduce(FirstUse.NONE) { first, entry ->
                    if (first != null && first.used) first
                    else FirstUse(entry.message().metadata()[MetadataKeys.COMMAND_FINGERPRINT])
                }
        return DelayedMessageStream.create(
            firstUse.thenApply { use -> answer(use ?: FirstUse.NONE, message, context, interceptorChain) },
        )
    }

    private fun keyOf(message: CommandMessage): IdempotencyKey {
        val text =
            requireNotNull(message.metadata()[MetadataKeys.IDEMPOTENCY_KEY]) {
                "The command ${message.type().name()} carries no ${MetadataKeys.IDEMPOTENCY_KEY} metadata"
            }
        return IdempotencyKey.parse(text)
    }

    private fun answer(
        firstUse: FirstUse,
        message: CommandMessage,
        context: ProcessingContext,
        interceptorChain: MessageHandlerInterceptorChain<CommandMessage>,
    ): MessageStream<Message> =
        when {
            !firstUse.used -> interceptorChain.proceed(message, context).cast()
            firstUse.fingerprint == null ->
                error("An event tagged with the key of ${message.type().name()} carries no fingerprint")
            firstUse.fingerprint == fingerprintOf(message) -> resultOf(outcomes.success(commandTypeOf(message)))
            else -> resultOf(outcomes.rejected(commandTypeOf(message), IdempotencyRejection.IDEMPOTENCY_KEY_REUSED))
        }

    private fun resultOf(outcome: Any): MessageStream<Message> =
        MessageStream.just(GenericCommandResultMessage(messageTypeResolver.resolveOrThrow(outcome), outcome)).cast()

    /**
     * The class of the command, from its payload when that is the command itself and from its message type name when it
     * is the bytes of a command that arrived over Axon Server.
     */
    private fun commandTypeOf(message: CommandMessage): Class<*> =
        message.payloadType().takeIf { StateChangingCommand::class.java.isAssignableFrom(it) }
            ?: commandTypesByName[message.type().qualifiedName().fullName()]
            ?: error("No state-changing command is known by the message type ${message.type().name()}")

    /**
     * What the events of a key say about its first use: [NONE] when no event holds the key, otherwise the fingerprint
     * of the first event, which is `null` when that event holds none.
     */
    private class FirstUse(val fingerprint: String?, val used: Boolean = true) {
        companion object {
            val NONE = FirstUse(null, used = false)
        }
    }
}
