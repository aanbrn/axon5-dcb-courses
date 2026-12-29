// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.capture.DecisionRecordPublisher
import io.github.aanbrn.courses.command.capture.DecisionRecorder
import io.github.aanbrn.courses.command.capture.RecordedEvent
import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentRejection
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentResult
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.events.StudentUnsubscribed
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionOutcomes
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.longs.shouldBeGreaterThan
import io.kotest.matchers.longs.shouldBeGreaterThanOrEqual
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.awaitility.Awaitility.await
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventhandling.processing.streaming.token.GlobalSequenceTrackingToken
import org.axonframework.messaging.eventhandling.processing.streaming.token.TrackingToken
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag as DcbTag
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Proves, on a real Axon Server, that the decision record of every command attempt is readable from the journal
 * (DEMO-01; D-06 items 1, 3 and 5), and that what a decision knew can be reconstructed from the store afterwards.
 *
 * The application publishes the records through the production `DecisionRecordPublisher`, composed with a
 * `CollectingDecisionRecorder` that keeps the same records in memory. The collecting recorder is the reference for what
 * a decision saw, and the journal is what the test reads back, the way Phase 4 and Phase 11 will. Records reach the
 * journal eventually, so the tests poll with Awaitility. Every test uses fresh IDs and names, and the store is never
 * purged (D-16).
 *
 * ### Position versus marker
 *
 * Phase 11 reconstructs the boundary of a rejected decision by sourcing its criteria from the start of the store and
 * keeping what the decision knew, because a `SourcingCondition` has a start position and no end. Two numbers take part,
 * and they are easy to confuse by one. The `knowledgeMarker` of a record is a `GlobalIndexConsistencyMarker` that Axon
 * Server reports at the end of a source stream, and a sourced entry carries a `GlobalSequenceTrackingToken` whose index
 * is the sequence of the event plus one. Observed on Axon Server 2026.1: the marker equals the token of the newest
 * event of the store at the moment the decision sourced, which is the number of events stored then. An event was
 * therefore known to the decision exactly when its token is at most the marker (`token <= marker`), and every event
 * appended afterwards has a token above it. The sequence of an event, its token minus one, is not on the scale of the
 * marker: comparing the sequence with the marker would count the first event beyond the knowledge as known. The
 * reconstruction test pins the convention against the journal entry that was the newest event when its decision
 * sourced.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DecisionRecordIntegrationTest {
    private val domainRecords = CollectingDecisionRecorder()
    private val barrier = AtomicReference<ArrivalBarrier?>()
    private lateinit var application: CommandServiceTestApplication
    private lateinit var pool: ExecutorService

    @BeforeAll
    fun startApplication() {
        application =
            CommandServiceTestApplication.onAxonServer(
                AxonServerEnvironment.address,
                recorderFactory = { configuration ->
                    JournalAndMemory(DecisionRecordPublisher.forConfiguration(configuration), domainRecords)
                },
                appendBarrier = { barrier.get() },
            )
        pool = Executors.newFixedThreadPool(CONTENDERS)
    }

    @AfterAll
    fun stopApplication() {
        pool.shutdownNow()
        application.close()
    }

    @Test
    fun `a committed command leaves a committed record in the journal`() {
        val student = StudentId.random()
        domainRecords.clear()

        register(student) shouldBe RegisterStudentResult.Registered

        val commandId = domainRecords.committed().single().commandId.shouldNotBeNull()
        with(awaitRecords(commandId, count = 1).single()) {
            commandType shouldBe "courses.RegisterStudent"
            attempt shouldBe 1
            outcome shouldBe DecisionOutcomes.COMMITTED
            markerAfterCommit.shouldNotBeNull()
            rejectionCode.shouldBeNull()
            appendedEvents.single().type shouldBe "courses.StudentRegistered#1"
        }
    }

    @Test
    fun `a rejected command leaves a nothing-appended record with its code and knowledge marker`() {
        val student = StudentId.random()
        register(student) shouldBe RegisterStudentResult.Registered
        domainRecords.clear()

        register(student) shouldBe RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)

        val commandId = domainRecords.records.single().commandId.shouldNotBeNull()
        with(awaitRecords(commandId, count = 1).single()) {
            outcome shouldBe DecisionOutcomes.NOTHING_APPENDED
            rejectionCode shouldBe "student-already-registered"
            knowledgeMarker.shouldNotBeNull()
            appendedEvents shouldHaveSize 0
            markerAfterCommit.shouldBeNull()
            sourcingCriteria.joinToString() shouldContain student.toString()
        }
    }

    @Test
    fun `a conflicting attempt leaves a conflict record, and its retry leaves the next attempt in the journal`() {
        val name = "Event Modeling ${CourseId.random()}"
        domainRecords.clear()
        barrier.set(ArrivalBarrier(CONFLICTING))

        val results =
            try {
                List(CONFLICTING) { createCourse(name) }.map { it.get(TIMEOUT.seconds, TimeUnit.SECONDS) }
            } finally {
                barrier.set(null)
            }

        results.count { it == CreateCourseResult.Created } shouldBe 1
        results.count { it == CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN) } shouldBe
            CONFLICTING - 1
        val conflicted = domainRecords.conflicts().single().commandId.shouldNotBeNull()
        val retried = awaitRecords(conflicted, count = 2)
        retried.map { it.attempt } shouldContainExactly listOf(1, 2)
        retried.map { it.outcome } shouldContainExactly
            listOf(DecisionOutcomes.CONFLICT, DecisionOutcomes.NOTHING_APPENDED)
        retried.last().rejectionCode shouldBe "course-name-taken"
        val winner = domainRecords.committed().single().commandId.shouldNotBeNull()
        awaitRecords(winner, count = 1).single().outcome shouldBe DecisionOutcomes.COMMITTED
    }

    @Test
    fun `no course criterion and no student criterion ever returns a decision record`() {
        val course = CourseId.random()
        val student = StudentId.random()
        domainRecords.clear()
        register(student) shouldBe RegisterStudentResult.Registered
        createCourse("Domain Modeling ${CourseId.random()}", course).get(TIMEOUT.seconds, TimeUnit.SECONDS) shouldBe
            CreateCourseResult.Created
        send(SubscribeStudent(course, student), SubscribeStudentResult::class.java) shouldBe
            SubscribeStudentResult.Subscribed
        domainRecords.committed().map { it.commandId.shouldNotBeNull() }.forEach { awaitRecords(it, count = 1) }

        val onTheCourse = eventsTagged(DcbTag.of(Tags.COURSE, course.toString()))
        val onTheStudent = eventsTagged(DcbTag.of(Tags.STUDENT, student.toString()))

        onTheCourse.map { it.type().qualifiedName().localName() } shouldContainExactly
            listOf("CourseCreated", "StudentSubscribed")
        onTheStudent.map { it.type().qualifiedName().localName() } shouldContainExactly
            listOf("StudentRegistered", "StudentSubscribed")
        (onTheCourse + onTheStudent).none { it.type().qualifiedName() == eventName<DecisionRecorded>() } shouldBe true
    }

    @Test
    fun `sourcing the criteria of a rejected decision from the start and keeping its knowledge reproduces what it saw`() {
        val course = CourseId.random()
        val student = StudentId.random()
        send(
            CreateCourse(course, CourseName.of("Aggregates ${CourseId.random()}"), Capacity(CAPACITY)),
            CreateCourseResult::class.java,
        ) shouldBe CreateCourseResult.Created
        register(student) shouldBe RegisterStudentResult.Registered
        send(SubscribeStudent(course, student), SubscribeStudentResult::class.java) shouldBe
            SubscribeStudentResult.Subscribed
        send(UnsubscribeStudent(course, student), UnsubscribeStudentResult::class.java) shouldBe
            UnsubscribeStudentResult.Unsubscribed
        // The journal entry of the last command is the newest event of the store, so the decision below sources right
        // behind it and the marker it reports is the token of that entry.
        val previous = domainRecords.records.last().commandId.shouldNotBeNull()
        awaitRecords(previous, count = 1)
        val newestToken = sourceFromStart(EventCriteria.havingTags(DcbTag.of(Tags.DECISION, previous))).single().token
        domainRecords.clear()

        send(UnsubscribeStudent(course, student), UnsubscribeStudentResult::class.java) shouldBe
            UnsubscribeStudentResult.Rejected(UnsubscribeStudentRejection.NOT_SUBSCRIBED)

        (val commandId, val sourcedEvents, val decidedMarker = knowledgeMarker) = domainRecords.records.single()
        val knowledgeMarker = decidedMarker.shouldNotBeNull()
        awaitRecords(commandId.shouldNotBeNull(), count = 1).single().knowledgeMarker shouldBe knowledgeMarker
        sourcedEvents.map { it.type } shouldContainExactly
            listOf("courses.StudentSubscribed#1", "courses.StudentUnsubscribed#1")
        // The student subscribes again after the decision: an event of the same criteria beyond what it knew.
        send(SubscribeStudent(course, student), SubscribeStudentResult::class.java) shouldBe
            SubscribeStudentResult.Subscribed

        val stored = sourceFromStart(pairCriteria(course, student))
        stored shouldHaveSize SUBSCRIPTIONS_OF_THE_PAIR
        val marker = positionOf(knowledgeMarker)
        // The convention: an event was known to the decision when its token, the sequence plus one, is at most the
        // marker. The marker is the token of the newest event that existed when the decision sourced, so it is not
        // below the token of the entry that was the newest one, and every event appended later has a token above it.
        marker shouldBeGreaterThanOrEqual newestToken
        stored.last().token shouldBeGreaterThan marker
        stored.filter { it.token <= marker }.map { it.event } shouldContainExactly sourcedEvents
    }

    private fun register(student: StudentId): RegisterStudentResult =
        send(RegisterStudent(student, StudentName.of("Ada Lovelace")), RegisterStudentResult::class.java)

    private fun createCourse(
        name: String,
        course: CourseId = CourseId.random(),
    ): CompletableFuture<CreateCourseResult> =
        CompletableFuture.supplyAsync(
            {
                send(
                    CreateCourse(course, CourseName.of(name), Capacity(CAPACITY)),
                    CreateCourseResult::class.java,
                )
            },
            pool,
        )

    private fun <R : Any> send(command: Any, resultType: Class<R>): R =
        application.send(command, resultType, IdempotencyKey.random())

    /**
     * Waits until [count] records of the command are in the journal and returns them in the order the store has them.
     */
    private fun awaitRecords(commandId: String, count: Int): List<DecisionRecorded> {
        var found = emptyList<DecisionRecorded>()
        await().atMost(TIMEOUT).until {
            found = eventsTagged(DcbTag.of(Tags.DECISION, commandId)).map(::decisionRecordedOf)
            found.size >= count
        }
        return found
    }

    private fun decisionRecordedOf(event: EventMessage): DecisionRecorded =
        checkNotNull(event.payloadAs(DecisionRecorded::class.java, application.messageConverter))

    /** Sources every event with [tag] in a unit of work of its own, the way a decision or a projection reads. */
    private fun eventsTagged(tag: DcbTag): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(EventCriteria.havingTags(tag)))
                    .reduce<List<EventMessage>>(emptyList()) { events, entry ->
                        val message = entry.message()
                        if (message is TerminalEventMessage) events.orEmpty() else events.orEmpty() + message
                    }
                    .thenApply { it.orEmpty() }
            }
            .get(TIMEOUT.seconds, TimeUnit.SECONDS)

    /**
     * The criteria that the unsubscription of one pair sources: both tags of the pair and the two subscription types.
     */
    private fun pairCriteria(course: CourseId, student: StudentId): EventCriteria =
        EventCriteria.havingTags(DcbTag.of(Tags.COURSE, course.toString()), DcbTag.of(Tags.STUDENT, student.toString()))
            .andBeingOneOfTypes(eventName<StudentSubscribed>(), eventName<StudentUnsubscribed>())

    /** What the store delivers for [criteria] from its first event: each event with the token it carries. */
    private fun sourceFromStart(criteria: EventCriteria): List<SourcedEvent> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<SourcedEvent>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(criteria))
                    .reduce<List<SourcedEvent>>(emptyList()) { sourced, entry ->
                        val message = entry.message()
                        val token = entry.getResource(TrackingToken.RESOURCE_KEY)
                        if (message is TerminalEventMessage || token !is GlobalSequenceTrackingToken) {
                            sourced.orEmpty()
                        } else {
                            sourced.orEmpty() + SourcedEvent(token.globalIndex, describe(message))
                        }
                    }
                    .thenApply { it.orEmpty() }
            }
            .get(TIMEOUT.seconds, TimeUnit.SECONDS)

    private fun describe(message: EventMessage): RecordedEvent =
        RecordedEvent(
            type = message.type().toString(),
            payload =
                String(
                    checkNotNull(message.payloadAs(ByteArray::class.java, application.messageConverter)),
                    Charsets.UTF_8,
                ),
        )

    /**
     * The position inside the text of a `GlobalIndexConsistencyMarker`, such as
     * `GlobalIndexConsistencyMarker{position=7}`.
     */
    private fun positionOf(marker: String): Long =
        checkNotNull(MARKER_POSITION.find(marker)) { "Not a global index marker: $marker" }.groupValues[1].toLong()

    /** An event of the store with the index of the token it was delivered with, which is its sequence plus one. */
    private data class SourcedEvent(val token: Long, val event: RecordedEvent)

    /** Sends every record to the journal and to memory, and closes the journal publisher with the application. */
    private class JournalAndMemory(private val journal: DecisionRecordPublisher, private val memory: DecisionRecorder) :
        DecisionRecorder, AutoCloseable {
        override fun record(record: DecisionRecord) {
            memory.record(record)
            journal.record(record)
        }

        override fun close() = journal.close()
    }

    private companion object {
        const val CONTENDERS = 2
        const val CONFLICTING = 2
        const val CAPACITY = 5

        /** A subscription, an unsubscription and the subscription that follows the rejected decision. */
        const val SUBSCRIPTIONS_OF_THE_PAIR = 3
        val TIMEOUT: Duration = Duration.ofSeconds(60)
        val MARKER_POSITION = Regex("""position=(\d+)""")
    }
}
