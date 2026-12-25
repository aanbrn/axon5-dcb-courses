// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.matchers.shouldBe
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.awaitility.Awaitility.await
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * The reference from an event to its decision record (D-04): every event a command appends names the record of the
 * attempt that committed it through the metadata `commandId` and `attempt`, without carrying the record, and the event
 * that publishes a record names none.
 *
 * It runs the real command slices over an in-memory event store, with no container. Contention is made certain by an
 * `AppendBarrier`, so the retried attempt of a conflicting command is a certainty and not a matter of timing.
 */
class DecisionReferenceTest {
    private val recorder = CollectingDecisionRecorder()
    private val barrier = AtomicReference<ArrivalBarrier?>()
    private lateinit var application: CommandServiceTestApplication
    private lateinit var pool: ExecutorService

    @BeforeEach
    fun startApplication() {
        application = CommandServiceTestApplication.inMemory(recorder, appendBarrier = { barrier.get() })
        pool = Executors.newFixedThreadPool(CONTENDERS)
    }

    @AfterEach
    fun stopApplication() {
        pool.shutdownNow()
        application.close()
    }

    @Test
    fun `an event of the first attempt names its command and attempt 1`() {
        val student = StudentId.random()

        register(student) shouldBe RegisterStudentResult.Registered

        val record = recorder.committed().single()
        val event = eventsOf(Tag.of(Tags.STUDENT, student.toString())).single()
        event.metadata()[MetadataKeys.COMMAND_ID] shouldBe record.commandId
        event.metadata()[MetadataKeys.ATTEMPT] shouldBe "1"
    }

    @Test
    fun `the winner of two interleaved creations names attempt 1 and the retried loser records attempt 2`() {
        val results = createConcurrently()

        results.count { it == CreateCourseResult.Created } shouldBe 1
        val winner = recorder.committed().single()
        val winnerEvent = eventsOf(Tag.of(Tags.COURSE_NAME, NORMALIZED_NAME)).single()
        winnerEvent.metadata()[MetadataKeys.COMMAND_ID] shouldBe winner.commandId
        winnerEvent.metadata()[MetadataKeys.ATTEMPT] shouldBe "1"
        val commandId = recorder.conflicts().single().commandId.orEmpty()
        val retried = recorder.ofCommand(commandId).single { it.attempt == 2 }
        retried.outcome shouldBe DecisionRecord.Outcome.NothingAppended
    }

    @Test
    fun `a decision record event carries no command metadata and no idempotency tag`() {
        application.close()
        application =
            CommandServiceTestApplication.inMemory(recorderFactory = { DecisionRecordPublisher.forConfiguration(it) })
        val student = StudentId.random()
        val key = IdempotencyKey.random()
        register(student, key) shouldBe RegisterStudentResult.Registered

        await().atMost(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS).until { decisionRecords().isNotEmpty() }
        val published = decisionRecords().single()
        published.metadata()[MetadataKeys.IDEMPOTENCY_KEY] shouldBe null
        published.metadata()[MetadataKeys.COMMAND_ID] shouldBe null
        eventsOf(Tag.of(Tags.IDEMPOTENCY, key.toString())).map { it.type().name() } shouldBe listOf(STUDENT_REGISTERED)
    }

    private fun decisionRecords(): List<EventMessage> =
        eventsOf(EventCriteria.havingAnyTag()).filter { it.type().name() == DECISION_RECORDED }

    private fun register(student: StudentId, key: IdempotencyKey = IdempotencyKey.random()) =
        application.send(
            RegisterStudent(student, StudentName.of("Ada Lovelace")),
            RegisterStudentResult::class.java,
            key,
        )

    /** Creates [CONTENDERS] courses with different IDs and the one name [NAME], with their first appends held. */
    private fun createConcurrently(): List<CreateCourseResult> {
        recorder.clear()
        barrier.set(ArrivalBarrier(CONTENDERS))
        return List(CONTENDERS) {
                CompletableFuture.supplyAsync(
                    {
                        application.send(
                            CreateCourse(CourseId.random(), CourseName.of(NAME), Capacity(CAPACITY)),
                            CreateCourseResult::class.java,
                        )
                    },
                    pool,
                )
            }
            .map { it.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }
    }

    private fun eventsOf(tag: Tag): List<EventMessage> = eventsOf(EventCriteria.havingTags(tag))

    /** Sources the events that match [criteria] in a unit of work of its own, the way a projection reads them. */
    private fun eventsOf(criteria: EventCriteria): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult { context ->
                application.eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(criteria))
                    .reduce(emptyList<EventMessage>()) { events, entry -> events.orEmpty() + entry.message() }
                    .thenApply { events -> events.orEmpty() }
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private companion object {
        const val CONTENDERS = 2
        const val CAPACITY = 5
        const val TIMEOUT_SECONDS = 30L
        const val AWAIT_TIMEOUT_SECONDS = 10L
        const val NAME = "Event Modeling"
        const val NORMALIZED_NAME = "event modeling"
        const val DECISION_RECORDED = "courses-diagnostics.DecisionRecorded"
        const val STUDENT_REGISTERED = "courses.StudentRegistered"
    }
}
