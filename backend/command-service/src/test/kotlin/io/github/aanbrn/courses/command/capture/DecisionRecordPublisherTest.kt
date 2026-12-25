// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.events.diagnostics.AppendedTag
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionOutcomes
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import java.lang.reflect.Proxy
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.awaitility.Awaitility.await
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.messaging.core.ClassBasedMessageTypeResolver
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventhandling.gateway.EventAppender
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Publishing the decision record of every command attempt as a `DecisionRecorded` event (DEMO-01; D-01, D-02).
 *
 * The first five tests run the publisher the way the service does: it is the recorder of a command service over an
 * in-memory event store, so a real command is captured, mapped, queued and appended outside its unit of work. They read
 * the records back the way Phase 4 will, by the `decision` tag, and assert that no domain criterion sees them. The last
 * two tests give the publisher a store of their own, to prove that a store that never answers or always fails neither
 * blocks nor breaks the thread that records. Records arrive eventually, so the tests poll with Awaitility.
 */
class DecisionRecordPublisherTest {
    private val domainRecords = CollectingDecisionRecorder()
    private lateinit var publisher: DecisionRecordPublisher
    private lateinit var application: CommandServiceTestApplication

    @BeforeEach
    fun startApplication() {
        application =
            CommandServiceTestApplication.inMemory(
                recorderFactory = { configuration ->
                    DecisionRecordPublisher.forConfiguration(configuration)
                        .also { publisher = it }
                        .alongside(domainRecords)
                },
            )
    }

    @AfterEach
    fun stopApplication() {
        application.close()
    }

    @Test
    fun `a committed registration publishes one record with its outcome, attempt and appended event`() {
        val student = StudentId.random()

        register(student) shouldBe RegisterStudentResult.Registered

        val commandId = domainRecords.committed().single().commandId.shouldNotBeNull()
        with(awaitRecords(commandId, count = 1).single()) {
            this.commandId shouldBe commandId
            commandType shouldBe "courses.RegisterStudent"
            attempt shouldBe 1
            outcome shouldBe DecisionOutcomes.COMMITTED
            markerAfterCommit.shouldNotBeNull()
            rejectionCode.shouldBeNull()
            failureType.shouldBeNull()
            (val type, val tags) = appendedEvents.single()
            type shouldBe "courses.StudentRegistered#1"
            tags shouldContain AppendedTag(Tags.STUDENT, student.toString())
        }
    }

    @Test
    fun `a rejected registration publishes a nothing-appended record that says what the decision knew`() {
        val student = StudentId.random()
        register(student) shouldBe RegisterStudentResult.Registered
        domainRecords.clear()

        register(student) shouldBe RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)

        val commandId = domainRecords.records.single().commandId.shouldNotBeNull()
        (val knowledgeMarker, val outcome, val markerAfterCommit, val appendedEvents) =
            awaitRecords(commandId, count = 1).single()
        outcome shouldBe DecisionOutcomes.NOTHING_APPENDED
        knowledgeMarker.shouldNotBeNull()
        appendedEvents shouldHaveSize 0
        markerAfterCommit.shouldBeNull()
    }

    @Test
    fun `events appended outside a command publish no record`() {
        application.unitOfWorkFactory
            .create()
            .executeWithResult { context ->
                EventAppender.forContext(context).append(StudentRegistered(StudentId.random(), "Seeded Student"))
                CompletableFuture.completedFuture(Unit)
            }
            .get(TIMEOUT.seconds, TimeUnit.SECONDS)

        await().atMost(TIMEOUT).until { domainRecords.records.size == 1 }
        domainRecords.records.single().commandId.shouldBeNull()
        await().during(SETTLE).atMost(TIMEOUT).until { publisher.counts() == Counts() }
    }

    @Test
    fun `a published record is invisible to a domain criterion`() {
        val student = StudentId.random()
        register(student) shouldBe RegisterStudentResult.Registered
        val commandId = domainRecords.committed().single().commandId.shouldNotBeNull()
        awaitRecords(commandId, count = 1)

        val seenByTheStudentCriterion = eventsTagged(Tag.of(Tags.STUDENT, student.toString()))

        seenByTheStudentCriterion.map { it.type().qualifiedName().fullName() } shouldContainExactly
            listOf("courses.StudentRegistered")
    }

    @Test
    fun `two attempts of one command publish two records with one decision tag, in the order they finished`() {
        val commandId = UUID.randomUUID().toString()

        publisher.record(attempt(commandId, attempt = 1))
        publisher.record(attempt(commandId, attempt = 2))

        awaitRecords(commandId, count = 2).map { it.attempt } shouldContainExactly listOf(1, 2)
    }

    @Test
    fun `a conflict, a failure and a rejection are published by type and code, never with event content`() {
        val typed = "Ada Lovelace"
        val seen = RecordedEvent("courses.StudentRegistered#1", """{"name":"$typed"}""")
        val conflict = UUID.randomUUID().toString()
        val failure = UUID.randomUUID().toString()
        val rejection = UUID.randomUUID().toString()

        publisher.record(
            attempt(conflict, attempt = 1)
                .copy(sourcedEvents = listOf(seen), outcome = DecisionRecord.Outcome.Conflict(seen)),
        )
        publisher.record(
            attempt(failure, attempt = 1)
                .copy(
                    sourcedEvents = listOf(seen),
                    outcome = DecisionRecord.Outcome.Failed("IllegalStateException", "$typed is not welcome"),
                ),
        )
        publisher.record(attempt(rejection, attempt = 1).copy(rejectionCode = "course-full"))

        val conflicted = awaitRecords(conflict, count = 1).single()
        conflicted.outcome shouldBe DecisionOutcomes.CONFLICT
        val failed = awaitRecords(failure, count = 1).single()
        failed.outcome shouldBe DecisionOutcomes.FAILED
        failed.failureType shouldBe "IllegalStateException"
        val rejected = awaitRecords(rejection, count = 1).single()
        rejected.outcome shouldBe DecisionOutcomes.NOTHING_APPENDED
        rejected.rejectionCode shouldBe "course-full"
        listOf(conflicted, failed, rejected).map { it.toString() }.forEach { it shouldNotContain typed }
    }

    @Test
    fun `a record that finds the queue full is dropped and counted, and record returns at once`() {
        val published = CountDownLatch(1)
        val store = storeAnsweringWith(published) { CompletableFuture() }
        DecisionRecordPublisher(
                eventStore = { store },
                messageTypeResolver = { ClassBasedMessageTypeResolver() },
                capacity = 2,
                batchSize = 1,
                shutdownTimeout = Duration.ofMillis(100),
            )
            .use { stuck ->
                stuck.record(attempt(UUID.randomUUID().toString(), attempt = 1))
                // The worker holds the first record in a publish that never completes, so the queue is empty again.
                published.await(TIMEOUT.seconds, TimeUnit.SECONDS) shouldBe true

                assertTimeoutPreemptively(Duration.ofSeconds(1)) {
                    repeat(3) { stuck.record(attempt(UUID.randomUUID().toString(), attempt = 1)) }
                }

                stuck.droppedCount() shouldBe 1
                stuck.publishedCount() shouldBe 0
            }
    }

    @Test
    fun `a publish that fails is counted and the publisher keeps accepting records`() {
        val published = CountDownLatch(2)
        val store =
            storeAnsweringWith(published) { CompletableFuture.failedFuture(IllegalStateException("store down")) }
        DecisionRecordPublisher(
                eventStore = { store },
                messageTypeResolver = { ClassBasedMessageTypeResolver() },
                batchSize = 1,
            )
            .use { failing ->
                failing.record(attempt(UUID.randomUUID().toString(), attempt = 1))
                failing.record(attempt(UUID.randomUUID().toString(), attempt = 1))

                published.await(TIMEOUT.seconds, TimeUnit.SECONDS) shouldBe true
                await().atMost(TIMEOUT).until { failing.failedCount() == 2L }
                failing.publishedCount() shouldBe 0
                failing.droppedCount() shouldBe 0
            }
    }

    private fun register(student: StudentId): RegisterStudentResult =
        application.send(RegisterStudent(student, StudentName.of("Ada Lovelace")), RegisterStudentResult::class.java)

    /** Waits until [count] records of the command are in the store and returns them in the order the store has them. */
    private fun awaitRecords(commandId: String, count: Int): List<DecisionRecorded> {
        var found = emptyList<DecisionRecorded>()
        await().atMost(TIMEOUT).until {
            found = eventsTagged(Tag.of(Tags.DECISION, commandId)).map(::decisionRecordedOf)
            found.size >= count
        }
        return found
    }

    private fun decisionRecordedOf(event: EventMessage): DecisionRecorded =
        checkNotNull(event.payloadAs(DecisionRecorded::class.java, application.messageConverter))

    /** Sources every event with [tag] in a unit of work of its own, the way a decision or a projection reads. */
    private fun eventsTagged(tag: Tag): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(EventCriteria.havingTags(tag)))
                    .reduce(emptyList<EventMessage>()) { events, entry ->
                        val message = entry.message()
                        if (message is TerminalEventMessage) events.orEmpty() else events.orEmpty() + message
                    }
                    .thenApply { events -> events.orEmpty() }
            }
            .get(TIMEOUT.seconds, TimeUnit.SECONDS)

    private fun attempt(commandId: String, attempt: Int): DecisionRecord =
        DecisionRecord(
            commandId = commandId,
            commandType = "courses.RegisterStudent",
            attempt = attempt,
            sourcingCriteria = listOf("student=student_01"),
            sourcedEvents = emptyList(),
            appendCriteria = null,
            consistencyMarker = null,
            knowledgeMarker = "marker-$attempt",
            appendedEvents = emptyList(),
            outcome = DecisionRecord.Outcome.NothingAppended,
        )

    /**
     * An event store that counts down [published] on every publish and answers with the future [answer] makes. The
     * future is typed [Unit] because neither answer in these tests ever completes with a value, and the publisher only
     * waits on the future and never reads it.
     */
    private fun storeAnsweringWith(published: CountDownLatch, answer: () -> CompletableFuture<Unit>): EventStore =
        Proxy.newProxyInstance(EventStore::class.java.classLoader, arrayOf(EventStore::class.java)) { _, method, _ ->
            when (method.name) {
                "publish" -> {
                    published.countDown()
                    answer()
                }
                "toString" -> "StoreAnsweringWith"
                else -> error("The publisher must only publish, but it called ${method.name}")
            }
        } as EventStore

    private fun DecisionRecordPublisher.counts() = Counts(publishedCount(), droppedCount(), failedCount())

    private data class Counts(val published: Long = 0, val dropped: Long = 0, val failed: Long = 0)

    /** Sends every record to this recorder and to [other], and closes this recorder with the application. */
    private fun DecisionRecordPublisher.alongside(other: DecisionRecorder): DecisionRecorder =
        object : DecisionRecorder, AutoCloseable {
            override fun record(record: DecisionRecord) {
                other.record(record)
                this@alongside.record(record)
            }

            override fun close() = this@alongside.close()
        }

    private companion object {
        val TIMEOUT: Duration = Duration.ofSeconds(30)
        val SETTLE: Duration = Duration.ofMillis(300)
    }
}
