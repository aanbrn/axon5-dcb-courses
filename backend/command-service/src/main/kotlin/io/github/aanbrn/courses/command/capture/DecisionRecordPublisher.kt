// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.contracts.events.diagnostics.AppendedEvent
import io.github.aanbrn.courses.contracts.events.diagnostics.AppendedTag
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionOutcomes
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import java.time.Duration
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import org.axonframework.common.configuration.Configuration
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.messaging.core.MessageTypeResolver
import org.axonframework.messaging.eventhandling.GenericEventMessage

/**
 * Publishes the [DecisionRecord] of every command attempt as a [DecisionRecorded] event, without ever delaying or
 * failing a command (DEMO-01; D-01, D-02).
 *
 * ### Best effort, by design
 *
 * [record] runs on the thread that handles a command, when its unit of work ends. It therefore only maps the record and
 * offers it to a bounded queue, and returns at once. One daemon thread, `decision-record-publisher`, takes the records
 * in batches and appends each batch with a single call. A full queue drops the record and counts it, a failed append
 * logs the size of the batch and the type of the failure, never a payload, and counts the records it lost, and neither
 * ever reaches the caller. The journal of decisions is therefore allowed to lose records under overload or while the
 * store is away, and a decision is never allowed to wait for it (D-01). Records of one command reach the journal in the
 * order their attempts finished, because one worker drains one FIFO queue.
 *
 * ### Outside the unit of work
 *
 * The batch is published with `EventStore.publish(null, batch)`: there is no processing context, so the event is
 * appended with no condition and no idempotency tag, and [DecisionCaptureEngine] passes an append without a context
 * through uncaptured. The record of a decision is therefore never recorded itself, and the diagnostic event can never
 * widen the boundary of a domain decision: it has the one tag `decision`, in the diagnostics namespace.
 *
 * ### Lazy lookups
 *
 * The capture decorator resolves the [DecisionRecorder] when the storage engine is built, and the event store needs
 * that engine. A publisher that took the store in its constructor would make a cycle, so the store and the type
 * resolver are looked up on the first publication (see [forConfiguration]).
 *
 * ### Skipped records
 *
 * A record with no command identifier or no command type belongs to no command, for example a test that seeds events in
 * a unit of work of its own. It is skipped: the diagnostic event is tagged with the command identifier, so it would
 * have no identity.
 *
 * A record holds the record core only. Event payloads, sourced events and the conflicting event are not stored.
 *
 * @param eventStore returns the store to publish to; called by the worker thread for every batch
 * @param messageTypeResolver returns the resolver that names the type of the published events; called for every batch
 * @param capacity the number of records that wait for publication; one more is dropped
 * @param batchSize the most records appended with one call
 * @param shutdownTimeout how long [close] lets the worker drain the queue before it interrupts the worker
 */
class DecisionRecordPublisher(
    private val eventStore: () -> EventStore,
    private val messageTypeResolver: () -> MessageTypeResolver,
    capacity: Int = DEFAULT_CAPACITY,
    private val batchSize: Int = DEFAULT_BATCH_SIZE,
    private val shutdownTimeout: Duration = SHUTDOWN_TIMEOUT,
) : DecisionRecorder, AutoCloseable {

    init {
        require(capacity > 0) { "The capacity must be positive, but is $capacity" }
        require(batchSize > 0) { "The batch size must be positive, but is $batchSize" }
    }

    private val queue = ArrayBlockingQueue<DecisionRecorded>(capacity)
    private val accepting = AtomicBoolean(true)
    private val published = AtomicLong()
    private val dropped = AtomicLong()
    private val failed = AtomicLong()

    // Last, so that the worker never sees a half-built publisher.
    private val worker =
        Thread(::drain, WORKER_NAME).apply {
            isDaemon = true
            start()
        }

    /**
     * Queues the record for publication, or drops it when the queue is full or the publisher is closed.
     *
     * It never blocks and never throws, so a command is never delayed or failed by it.
     *
     * @param record the record of one finished attempt
     */
    override fun record(record: DecisionRecord) {
        val event = record.toEvent() ?: return
        if (accepting.get() && queue.offer(event)) return
        val total = dropped.incrementAndGet()
        if (total % DROP_LOG_INTERVAL == 1L) {
            LOGGER.log(System.Logger.Level.WARNING, "Decision records dropped so far: $total")
        }
    }

    /** The number of records that were appended to the event store. */
    fun publishedCount(): Long = published.get()

    /** The number of records dropped because the queue was full or the publisher was closed. */
    fun droppedCount(): Long = dropped.get()

    /** The number of records lost because the append that carried them failed. */
    fun failedCount(): Long = failed.get()

    /**
     * Stops accepting records, lets the worker publish what is queued for at most the shutdown timeout, and then
     * interrupts it.
     */
    override fun close() {
        accepting.set(false)
        worker.join(shutdownTimeout.toMillis())
        if (worker.isAlive) worker.interrupt()
    }

    private fun drain() {
        try {
            while (true) {
                val first = queue.poll(POLL_INTERVAL_MILLIS, TimeUnit.MILLISECONDS)
                if (first == null) {
                    if (!accepting.get()) return
                    continue
                }
                val batch = ArrayList<DecisionRecorded>(batchSize).apply { add(first) }
                queue.drainTo(batch, batchSize - 1)
                publish(batch)
            }
        } catch (_: InterruptedException) {
            // The interrupt of close() ends the worker; keep the flag for whoever runs it.
            Thread.currentThread().interrupt()
        }
    }

    @Suppress("TooGenericExceptionCaught") // A failed append must never end the worker, whatever the cause is.
    private fun publish(batch: List<DecisionRecorded>) {
        try {
            val resolver = messageTypeResolver()
            val messages = batch.map { GenericEventMessage(resolver.resolveOrThrow(it), it) }
            eventStore().publish(null, messages).get()
            published.addAndGet(batch.size.toLong())
        } catch (interrupted: InterruptedException) {
            failed.addAndGet(batch.size.toLong())
            throw interrupted
        } catch (failure: Exception) {
            failed.addAndGet(batch.size.toLong())
            val type = (failure as? ExecutionException)?.cause?.javaClass ?: failure.javaClass
            LOGGER.log(
                System.Logger.Level.ERROR,
                "Publishing ${batch.size} decision records failed with ${type.name}; the records are lost",
            )
        }
    }

    /** Factories and defaults of the publisher. */
    companion object {
        /** The default number of records that wait for publication. */
        const val DEFAULT_CAPACITY = 10_000

        /** The default most records appended with one call. */
        const val DEFAULT_BATCH_SIZE = 100

        /** The default time [close] lets the worker drain the queue. */
        val SHUTDOWN_TIMEOUT: Duration = Duration.ofSeconds(5)

        private const val WORKER_NAME = "decision-record-publisher"
        private const val POLL_INTERVAL_MILLIS = 100L
        private const val DROP_LOG_INTERVAL = 1_000L
        private val LOGGER: System.Logger = System.getLogger(DecisionRecordPublisher::class.java.name)

        /**
         * Creates a publisher that resolves the event store and the message type resolver from [configuration] when it
         * first publishes, so that it can be the recorder that the storage engine of the same configuration needs.
         *
         * @param configuration the Axon configuration the publisher belongs to
         * @return the started publisher, which the caller closes with the configuration
         */
        fun forConfiguration(configuration: Configuration): DecisionRecordPublisher =
            DecisionRecordPublisher(
                eventStore = { configuration.getComponent(EventStore::class.java) },
                messageTypeResolver = { configuration.getComponent(MessageTypeResolver::class.java) },
            )
    }
}

/** Maps the record core to the diagnostic event; `null` for an attempt that belongs to no command. */
private fun DecisionRecord.toEvent(): DecisionRecorded? =
    if (commandId == null || commandType == null) {
        null
    } else {
        DecisionRecorded(
            commandId = commandId,
            commandType = commandType,
            attempt = attempt,
            sourcingCriteria = sourcingCriteria,
            knowledgeMarker = knowledgeMarker,
            appendCriteria = appendCriteria,
            appendMarker = consistencyMarker,
            outcome =
                when (outcome) {
                    is DecisionRecord.Outcome.Committed -> DecisionOutcomes.COMMITTED
                    DecisionRecord.Outcome.NothingAppended -> DecisionOutcomes.NOTHING_APPENDED
                    is DecisionRecord.Outcome.Conflict -> DecisionOutcomes.CONFLICT
                    is DecisionRecord.Outcome.Failed -> DecisionOutcomes.FAILED
                },
            rejectionCode = rejectionCode,
            markerAfterCommit = (outcome as? DecisionRecord.Outcome.Committed)?.markerAfterCommit,
            failureType = (outcome as? DecisionRecord.Outcome.Failed)?.reason?.substringBefore(':'),
            appendedEvents = appendedEvents.map { it.toAppendedEvent() },
        )
    }

private fun RecordedEvent.toAppendedEvent(): AppendedEvent =
    AppendedEvent(
        type = type,
        tags =
            tags.sortedWith(compareBy({ it.key }, { it.value })).map { (val key, val value) ->
                AppendedTag(key, value)
            },
    )
