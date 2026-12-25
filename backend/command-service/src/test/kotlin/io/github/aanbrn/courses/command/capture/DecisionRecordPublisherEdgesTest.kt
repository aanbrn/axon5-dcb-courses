// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionOutcomes
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.lang.reflect.Proxy
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import org.awaitility.Awaitility.await
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.messaging.core.ClassBasedMessageTypeResolver
import org.axonframework.messaging.eventhandling.EventMessage
import org.junit.jupiter.api.Test

/**
 * The edges of [DecisionRecordPublisher] that no command run reaches: what it refuses to be built with, which attempts
 * it never publishes, what it does with a record once it is closed, how every outcome is named in the event, and that a
 * publish that fails for any reason is counted and never thrown at the thread that records. The publisher gets a store
 * of its own that keeps what it is given, so each test reads the published events back and polls for them.
 */
class DecisionRecordPublisherEdgesTest {
    private val published = CopyOnWriteArrayList<DecisionRecorded>()

    @Test
    fun `a capacity that is not positive is refused and named`() {
        listOf(0, -1).forEach { capacity ->
            val failure = shouldThrow<IllegalArgumentException> { publisher(capacity = capacity) }

            failure.message.orEmpty() shouldContain "The capacity must be positive, but is $capacity"
        }
    }

    @Test
    fun `a batch size that is not positive is refused and named`() {
        listOf(0, -1).forEach { batchSize ->
            val failure = shouldThrow<IllegalArgumentException> { publisher(batchSize = batchSize) }

            failure.message.orEmpty() shouldContain "The batch size must be positive, but is $batchSize"
        }
    }

    @Test
    fun `an attempt that belongs to no command is neither published nor counted as dropped`() {
        publisher().use { publisher ->
            publisher.record(attempt().copy(commandId = null))
            publisher.record(attempt().copy(commandType = null))
            publisher.record(attempt().copy(commandId = "kept"))

            await().atMost(TIMEOUT).until { publisher.publishedCount() == 1L }
            published.map { it.commandId } shouldContainExactly listOf("kept")
            publisher.droppedCount() shouldBe 0
            publisher.failedCount() shouldBe 0
        }
    }

    @Test
    fun `a closed publisher drops every record it is given and counts each one`() {
        val closed = publisher()
        closed.close()

        closed.record(attempt())
        closed.record(attempt())
        closed.record(attempt())

        closed.droppedCount() shouldBe 3
        closed.publishedCount() shouldBe 0
        published.size shouldBe 0
    }

    @Test
    fun `every outcome is published under its own name, and only a failure carries a failure type`() {
        publisher().use { publisher ->
            publisher.record(attempt().copy(commandId = "committed", outcome = DecisionRecord.Outcome.Committed("m-1")))
            publisher.record(attempt().copy(commandId = "nothing", outcome = DecisionRecord.Outcome.NothingAppended))
            publisher.record(attempt().copy(commandId = "conflict", outcome = DecisionRecord.Outcome.Conflict(null)))
            publisher.record(
                attempt()
                    .copy(commandId = "failed", outcome = DecisionRecord.Outcome.Failed("IllegalStateException", "no")),
            )

            await().atMost(TIMEOUT).until { publisher.publishedCount() == OUTCOMES }
            val byCommand = published.associateBy { it.commandId }
            byCommand.getValue("committed").outcome shouldBe DecisionOutcomes.COMMITTED
            byCommand.getValue("committed").markerAfterCommit shouldBe "m-1"
            byCommand.getValue("committed").failureType.shouldBeNull()
            byCommand.getValue("nothing").outcome shouldBe DecisionOutcomes.NOTHING_APPENDED
            byCommand.getValue("nothing").markerAfterCommit.shouldBeNull()
            byCommand.getValue("conflict").outcome shouldBe DecisionOutcomes.CONFLICT
            byCommand.getValue("conflict").failureType.shouldBeNull()
            byCommand.getValue("failed").outcome shouldBe DecisionOutcomes.FAILED
            byCommand.getValue("failed").failureType shouldBe "IllegalStateException"
        }
    }

    @Test
    fun `a publish that fails outside the future of the store is counted and the publisher keeps accepting records`() {
        val calls = CopyOnWriteArrayList<Int>()
        DecisionRecordPublisher(
                eventStore = { storeKeeping(calls) },
                messageTypeResolver = { error("no message type resolver yet") },
                batchSize = 1,
            )
            .use { failing ->
                failing.record(attempt().copy(commandId = "first"))
                failing.record(attempt().copy(commandId = "second"))

                await().atMost(TIMEOUT).until { failing.failedCount() == 2L }
                failing.publishedCount() shouldBe 0
                failing.droppedCount() shouldBe 0
                calls.size shouldBe 0
            }
    }

    private fun publisher(capacity: Int = 16, batchSize: Int = 4): DecisionRecordPublisher =
        DecisionRecordPublisher(
            eventStore = { storeKeeping(CopyOnWriteArrayList()) },
            messageTypeResolver = { ClassBasedMessageTypeResolver() },
            capacity = capacity,
            batchSize = batchSize,
            shutdownTimeout = Duration.ofMillis(SHUTDOWN_MILLIS),
        )

    /** A store that keeps the decision records it is asked to publish and records the size of every batch. */
    private fun storeKeeping(batches: MutableList<Int>): EventStore =
        Proxy.newProxyInstance(EventStore::class.java.classLoader, arrayOf(EventStore::class.java)) { _, method, args ->
            when (method.name) {
                "publish" -> {
                    val messages = args[1] as List<*>
                    batches += messages.size
                    messages.forEach { published += (it as EventMessage).payload() as DecisionRecorded }
                    CompletableFuture.completedFuture(Unit)
                }
                "toString" -> "StoreKeeping"
                else -> error("The publisher must only publish, but it called ${method.name}")
            }
        } as EventStore

    private fun attempt(): DecisionRecord =
        DecisionRecord(
            commandId = "command",
            commandType = "courses.RegisterStudent",
            attempt = 1,
            sourcingCriteria = listOf("student=student_01"),
            sourcedEvents = emptyList(),
            appendCriteria = null,
            consistencyMarker = null,
            knowledgeMarker = "marker",
            appendedEvents = emptyList(),
            outcome = DecisionRecord.Outcome.NothingAppended,
        )

    private companion object {
        val TIMEOUT: Duration = Duration.ofSeconds(10)
        const val SHUTDOWN_MILLIS = 100L
        const val OUTCOMES = 4L
    }
}
