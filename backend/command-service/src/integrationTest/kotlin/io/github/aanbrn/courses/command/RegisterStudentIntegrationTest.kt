// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.capture.RecordedTag
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * The tracer of the command service on a real Axon Server (STUD-01): a client-generated student ID registers once
 * through the production wiring, a duplicate is a typed rejection, and the append carries the DCB condition of the
 * decision.
 *
 * The command travels the whole production path: the command gateway, the decision model sourced by `student=<TypeID>`
 * restricted to `StudentRegistered`, the tag resolver, the decision capture and the conditional append on Axon Server.
 * Every test registers fresh student IDs and the store is never purged, so the tests are repeatable against the same
 * server and do not see each other's events.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RegisterStudentIntegrationTest {
    private val recorder = CollectingDecisionRecorder()
    private lateinit var application: CommandServiceTestApplication

    @BeforeAll
    fun startApplication() {
        application = CommandServiceTestApplication.onAxonServer(AxonServerEnvironment.address, recorder)
    }

    @AfterAll
    fun stopApplication() {
        application.close()
    }

    @BeforeEach
    fun forgetEarlierRecords() {
        recorder.clear()
    }

    @Test
    @Tag("STUD-01")
    fun `a new student is registered and the event carries the student tag and a consistency condition`() {
        val student = StudentId.random()

        register(student, "Ada Lovelace") shouldBe RegisterStudentResult.Registered

        val record = recorder.committed().single()
        val event = record.appendedEvents.single()
        event.type shouldBe STUDENT_REGISTERED_TYPE
        event.tags.filterNot { it.key == IDEMPOTENCY_TAG_KEY }.toSet() shouldBe
            setOf(RecordedTag(Tags.STUDENT, student.toString()))
        record.appendCriteria.orEmpty() shouldContain Tags.STUDENT
        record.appendCriteria.orEmpty() shouldContain student.toString()
        (record.consistencyMarker != null) shouldBe true
    }

    @Test
    @Tag("STUD-01")
    fun `registering the same student again is rejected as a value and appends nothing`() {
        val student = StudentId.random()
        register(student, "Grace Hopper") shouldBe RegisterStudentResult.Registered
        recorder.clear()

        register(student, "Grace Hopper") shouldBe
            RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)

        val record = recorder.records.single()
        record.outcome shouldBe DecisionRecord.Outcome.NothingAppended
        record.appendedEvents.shouldBeEmpty()
    }

    @Test
    @Tag("STUD-01")
    fun `a second student registers while another exists and neither decision sees the other event`() {
        val first = StudentId.random()
        val second = StudentId.random()
        register(first, "Edsger Dijkstra") shouldBe RegisterStudentResult.Registered
        recorder.clear()

        register(second, "Barbara Liskov") shouldBe RegisterStudentResult.Registered

        val record = recorder.committed().single()
        record.sourcedEvents.none { it.payload.orEmpty().contains(first.toString()) } shouldBe true
        record.sourcedEvents.shouldBeEmpty()
    }

    private fun register(student: StudentId, name: String): RegisterStudentResult =
        application.send(RegisterStudent(student, StudentName.of(name)), RegisterStudentResult::class.java)

    private companion object {
        const val STUDENT_REGISTERED_TYPE = "courses.StudentRegistered#1"
        const val IDEMPOTENCY_TAG_KEY = "idempotency"
    }
}
