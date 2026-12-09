// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.eventhandling.gateway.EventAppender
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * The core of the decision record: the position a decision's knowledge ends at, also when it appended nothing, and the
 * rejection code that reaches the record through the processing context.
 *
 * The decisions run over an in-memory event store, with no container. The record core is persisted by the publisher of
 * a later plan, so these tests pin exactly the values it will store.
 */
class DecisionRecordCoreTest {
    private val recorder = CollectingDecisionRecorder()
    private lateinit var application: CommandServiceTestApplication

    @BeforeEach
    fun startApplication() {
        application = CommandServiceTestApplication.inMemory(recorder)
    }

    @AfterEach
    fun stopApplication() {
        application.close()
    }

    @Test
    fun `a rejected registration records the position its knowledge ends at although it appended nothing`() {
        val student = StudentId.random()
        register(student) shouldBe RegisterStudentResult.Registered
        recorder.clear()

        register(student) shouldBe RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)

        (val appendCriteria, val consistencyMarker, val knowledgeMarker, val outcome) = recorder.records.single()
        outcome shouldBe DecisionRecord.Outcome.NothingAppended
        appendCriteria shouldBe null
        consistencyMarker shouldBe null
        knowledgeMarker shouldNotBe null
    }

    @Test
    fun `a committed registration records a knowledge marker equal to the marker of its append condition`() {
        register(StudentId.random()) shouldBe RegisterStudentResult.Registered

        (val consistencyMarker, val knowledgeMarker) = recorder.committed().single()
        knowledgeMarker shouldNotBe null
        consistencyMarker shouldBe knowledgeMarker
    }

    @Test
    fun `a decision that sources twice records the lowest of the two markers it saw`() {
        val student = StudentId.random()
        decide(student, sourceCalls = 1)
        val markerBefore = recorder.records.single().knowledgeMarker
        recorder.clear()

        decide(student, sourceCalls = 2, betweenSources = ::appendUnrelatedEvent)
        val twoSources = recorder.records.single { it.sourcingCriteria.size == 2 }
        decide(student, sourceCalls = 1)
        val markerAfter = recorder.records.last().knowledgeMarker

        markerBefore shouldNotBe markerAfter
        twoSources.knowledgeMarker shouldBe markerBefore
    }

    @Test
    fun `the rejection code in the processing context is carried by the record`() {
        decide(
            StudentId.random(),
            sourceCalls = 1,
            prepare = { it.putResource(DecisionCaptureKeys.REJECTION_CODE, REJECTION_CODE) },
        )

        (val outcome, val rejectionCode) = recorder.records.single()
        outcome.shouldBeInstanceOf<DecisionRecord.Outcome.NothingAppended>()
        rejectionCode shouldBe REJECTION_CODE
    }

    @Test
    fun `a decision whose processing context holds no rejection code records none`() {
        decide(StudentId.random(), sourceCalls = 1)

        recorder.records.single().rejectionCode shouldBe null
    }

    @Test
    fun `a committed registration records no rejection code`() {
        register(StudentId.random()) shouldBe RegisterStudentResult.Registered

        recorder.committed().single().rejectionCode shouldBe null
    }

    private fun register(student: StudentId): RegisterStudentResult =
        application.send(RegisterStudent(student, StudentName.of("Ada Lovelace")), RegisterStudentResult::class.java)

    /** Runs a decision that only sources the events of [student] [sourceCalls] times and appends nothing. */
    private fun decide(
        student: StudentId,
        sourceCalls: Int,
        betweenSources: () -> Unit = {},
        prepare: (ProcessingContext) -> Unit = {},
    ) {
        val criteria = EventCriteria.havingTags(Tag.of(Tags.STUDENT, student.toString()))
        application.unitOfWorkFactory
            .create()
            .executeWithResult { context ->
                prepare(context)
                var sourced: CompletableFuture<Int?> = CompletableFuture.completedFuture(0)
                repeat(sourceCalls) { call ->
                    sourced = sourced.thenCompose {
                        if (call > 0) betweenSources()
                        application.eventStore
                            .transaction(context)
                            .source(SourcingCondition.conditionFor(criteria))
                            .reduce(0) { count, _ -> (count ?: 0) + 1 }
                    }
                }
                sourced.thenApply {}
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }

    /** Appends an event of another student in its own unit of work, which moves the head of the store. */
    private fun appendUnrelatedEvent() {
        application.unitOfWorkFactory
            .create()
            .executeWithResult { context ->
                EventAppender.forContext(context).append(StudentRegistered(StudentId.random(), "Grace Hopper"))
                CompletableFuture.completedFuture(Unit)
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }

    private companion object {
        const val TIMEOUT_SECONDS = 30L
        const val REJECTION_CODE = "student-already-registered"
    }
}
