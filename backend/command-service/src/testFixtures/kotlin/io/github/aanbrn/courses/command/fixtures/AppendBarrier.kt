// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.fixtures

import io.github.aanbrn.courses.command.CommandServiceConfigurationEnhancer
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import org.axonframework.common.infra.ComponentDescriptor
import org.axonframework.eventsourcing.eventstore.AppendCondition
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.EventStorageEngine.AppendTransaction
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TaggedEventMessage
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageStream
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.eventhandling.EventMessage

/**
 * The decoration order of [AppendBarrier]: right outside the decision capture, so that the capture stays adjacent to
 * the real engine and records exactly what the store sees.
 */
const val APPEND_BARRIER_ORDER: Int = CommandServiceConfigurationEnhancer.CAPTURE_DECORATION_ORDER + 1

/**
 * Holds the first append attempt of every command at an [ArrivalBarrier], so that concurrent real decisions all decide
 * on the same events and the conflicts of a test are certain instead of depending on timing (D-32).
 *
 * The barrier sits where the decision is finished and the store has not yet been asked: the handler has sourced its
 * model, decided and queued its events, and the unit of work is about to append them with the condition of that
 * sourcing. A decision that waits here has seen everything that was stored before the first round arrived, and when the
 * round is released one append commits and the others conflict. The retries that follow a conflict re-dispatch the same
 * command message, so they carry a command identifier that has arrived before and pass at once. An append without a
 * command in its unit of work, or while the supplier has no barrier, is delegated unhindered.
 *
 * The wait is a composed future, never a blocked thread, as [ArrivalBarrier] requires.
 *
 * This is test infrastructure and decorates Axon's `@Internal` [EventStorageEngine], as the decision capture does. No
 * `UPSTREAM` marker is attached, because this class works around no defect and carries no upstream record: it lives in
 * the `testFixtures` source set, which production sources cannot see, and only [CommandServiceTestApplication]
 * registers it, when a test passes a barrier.
 *
 * @param delegate the engine whose appends are held back; the decision capture, or the engine under it
 * @param barrier supplies the barrier of the current round, or `null` when appends are not to be held; it is asked for
 *   every first attempt of a command, so a test can replace the barrier between rounds
 */
class AppendBarrier(private val delegate: EventStorageEngine, private val barrier: () -> ArrivalBarrier?) :
    EventStorageEngine by delegate {

    private val arrivedCommands = ConcurrentHashMap.newKeySet<String>()

    /**
     * Appends [events] through the delegate, after the first attempt of the command of [context] has been held until
     * every party of the barrier has arrived.
     *
     * @param condition the condition the store checks the append against
     * @param context the unit of work that appends, or `null` outside one
     * @param events the events to append, with their tags
     * @return the transaction of the delegate, completed after the barrier released this attempt
     */
    override fun appendEvents(
        condition: AppendCondition,
        context: ProcessingContext?,
        events: List<TaggedEventMessage<*>>,
    ): CompletableFuture<AppendTransaction<*>> {
        val held = firstArrival(context)
        return if (held == null) {
            delegate.appendEvents(condition, context, events)
        } else {
            held.thenCompose { delegate.appendEvents(condition, context, events) }
        }
    }

    /**
     * Appends [events] through this decorator's holding [appendEvents] overload.
     *
     * It must not forward to the delegate: the delegate's own `vararg` overload calls the delegate's `List` overload,
     * so an append through it would pass the barrier unseen.
     *
     * @param condition the condition the store checks the append against
     * @param context the unit of work that appends, or `null` outside one
     * @param events the events to append, with their tags
     * @return the transaction of the holding overload
     */
    override fun appendEvents(
        condition: AppendCondition,
        context: ProcessingContext?,
        vararg events: TaggedEventMessage<*>,
    ): CompletableFuture<AppendTransaction<*>> = appendEvents(condition, context, events.asList())

    /**
     * Sources [condition] through the delegate. Kotlin delegation does not forward Java default methods, so this
     * overload is forwarded explicitly; sourcing is never held.
     *
     * @param condition what to source
     * @return the stream of the delegate, untouched
     */
    override fun source(condition: SourcingCondition): MessageStream<EventMessage> = delegate.source(condition)

    /**
     * Describes this engine as a wrapper of its delegate, the way Axon's own decorators do.
     *
     * @param descriptor receives the description
     */
    override fun describeTo(descriptor: ComponentDescriptor) {
        descriptor.describeWrapperOf(delegate)
    }

    /**
     * Registers the arrival of the command in [context] at the barrier, when it is the first attempt of that command.
     *
     * @return the future that completes when the barrier of this round is released, or `null` when the append is not
     *   held: no unit of work, no command in it, no barrier, or a retry of a command that arrived before
     */
    private fun firstArrival(context: ProcessingContext?): CompletableFuture<*>? {
        val commandId = context?.let { Message.fromContext(it) }?.identifier()
        val current = if (commandId == null) null else barrier()
        return if (commandId != null && current != null && arrivedCommands.add(commandId)) current.arrive() else null
    }
}
