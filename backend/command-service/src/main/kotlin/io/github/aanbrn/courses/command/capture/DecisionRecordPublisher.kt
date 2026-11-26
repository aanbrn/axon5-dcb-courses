// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import org.axonframework.common.configuration.Configuration
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.messaging.core.MessageTypeResolver

/** The red-phase skeleton of the publisher: it has the final shape and does nothing yet. */
class DecisionRecordPublisher(
    private val eventStore: () -> EventStore,
    private val messageTypeResolver: () -> MessageTypeResolver,
    capacity: Int = DEFAULT_CAPACITY,
    batchSize: Int = DEFAULT_BATCH_SIZE,
    shutdownTimeout: java.time.Duration = SHUTDOWN_TIMEOUT,
) : DecisionRecorder, AutoCloseable {

    override fun record(record: DecisionRecord) = Unit

    /** Number of records published. */
    fun publishedCount(): Long = 0

    /** Number of records dropped. */
    fun droppedCount(): Long = 0

    /** Number of records lost to a failed publish. */
    fun failedCount(): Long = 0

    override fun close() = Unit

    companion object {
        const val DEFAULT_CAPACITY = 10_000
        const val DEFAULT_BATCH_SIZE = 100
        val SHUTDOWN_TIMEOUT: java.time.Duration = java.time.Duration.ofSeconds(5)

        fun forConfiguration(configuration: Configuration): DecisionRecordPublisher =
            DecisionRecordPublisher(
                { configuration.getComponent(EventStore::class.java) },
                { configuration.getComponent(MessageTypeResolver::class.java) },
            )
    }
}
