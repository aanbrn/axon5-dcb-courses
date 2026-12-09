// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.registerstudent

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceFixture
import io.github.aanbrn.courses.command.fixtures.shouldHaveAppended
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.axonframework.extension.kotlin.test.whenever
import org.axonframework.test.fixture.AxonTestFixture
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The specification of register-student (STUD-01) as given-when-then decisions on the production wiring.
 *
 * The decision of a registration sources only the registrations of the student it registers, so the events of another
 * student never reach it. The tests read as business rules: a new student is registered, a known student is refused,
 * and a registered student of another ID does not stand in the way. They assert the tags of the appended event and the
 * boundary of the decision through the decision record, because the recorded messages of the fixture hold no tags.
 *
 * Every test sends an idempotency key in the command metadata, the way the BFF does; the key mechanism itself is
 * specified by its own tests.
 */
class RegisterStudentTest {
    private val recorder = CollectingDecisionRecorder()
    private lateinit var fixture: AxonTestFixture

    @BeforeEach
    fun startFixture() {
        fixture = CommandServiceFixture.create(recorder)
    }

    @AfterEach
    fun stopFixture() {
        fixture.stop()
    }

    @Test
    @Tag("STUD-01")
    fun `a new student is registered and the event is tagged with the student only`() {
        val student = StudentId.random()

        fixture
            .whenever()
            .command(RegisterStudent(student, StudentName.of("Ada Lovelace")), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(RegisterStudentResult.Registered)
            .events(StudentRegistered(student, "Ada Lovelace"))

        recorder.shouldHaveAppended(STUDENT_REGISTERED_TYPE, Tags.STUDENT to student.toString())
    }

    @Test
    @Tag("STUD-01")
    fun `a student that is already registered is rejected and nothing is appended`() {
        val student = StudentId.random()

        fixture
            .given()
            .event(StudentRegistered(student, "Grace Hopper"))
            .whenever()
            .command(RegisterStudent(student, StudentName.of("Grace Hopper")), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED))
            .noEvents()

        (val appendedEvents, val outcome) = decisionOfRegistration()
        outcome shouldBe DecisionRecord.Outcome.NothingAppended
        appendedEvents.shouldBeEmpty()
    }

    @Test
    @Tag("STUD-01")
    fun `a student registers while another student is registered, because that event is outside the boundary`() {
        val registered = StudentId.random()
        val newcomer = StudentId.random()

        fixture
            .given()
            .event(StudentRegistered(registered, "Edsger Dijkstra"))
            .whenever()
            .command(RegisterStudent(newcomer, StudentName.of("Barbara Liskov")), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(RegisterStudentResult.Registered)
            .events(StudentRegistered(newcomer, "Barbara Liskov"))

        recorder.shouldHaveAppended(STUDENT_REGISTERED_TYPE, Tags.STUDENT to newcomer.toString())
        decisionOfRegistration().sourcedEvents.shouldBeEmpty()
    }

    @Test
    @Tag("STUD-01")
    fun `the decision sources the registrations of the student and nothing else`() {
        val student = StudentId.random()

        fixture
            .whenever()
            .command(RegisterStudent(student, StudentName.of("Alan Turing")), CommandServiceFixture.keyed())
            .then()
            .success()

        // Containment, not equality: the idempotency mechanism adds a criterion of its own to every decision.
        val sourced = decisionOfRegistration().sourcingCriteria.joinToString()
        sourced shouldContain Tags.STUDENT
        sourced shouldContain student.toString()
        sourced shouldContain STUDENT_REGISTERED_NAME
    }

    private fun decisionOfRegistration(): DecisionRecord =
        recorder.records.last { it.commandType == REGISTER_STUDENT_TYPE }

    private companion object {
        const val STUDENT_REGISTERED_NAME = "courses.StudentRegistered"
        const val STUDENT_REGISTERED_TYPE = "$STUDENT_REGISTERED_NAME#1"
        const val REGISTER_STUDENT_TYPE = "courses.RegisterStudent"
    }
}
