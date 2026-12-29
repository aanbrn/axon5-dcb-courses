// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.unsubscribestudent

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceFixture
import io.github.aanbrn.courses.command.fixtures.shouldHaveAppended
import io.github.aanbrn.courses.command.slice.resolvePayload
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentRejection
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.events.StudentUnsubscribed
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.axonframework.extension.kotlin.test.whenever
import org.axonframework.modelling.EntityIdResolutionException
import org.axonframework.test.fixture.AxonTestFixture
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The specification of unsubscribe-student (SUBS-06) as given-when-then decisions on the production wiring.
 *
 * The decision uses the narrowest boundary there is: the subscription events of exactly one course and one student,
 * both tags in one criterion. It cannot conflict with another student's subscription or with the same student's other
 * courses, and it answers `not-subscribed` for everything else, an unknown student or an unknown course included
 * (D-18). Those two cases assert that code and not existence, so they prove SUBS-06 only; the existence rules are
 * proven by the `student-not-found` and `course-not-found` cases of the subscribe specification, together with the seat
 * that a given-up subscription frees.
 *
 * Every command is sent with an idempotency key in its metadata, the way the BFF does.
 *
 * The last two cases call the key resolver of the slice directly: it builds the key from its own command, and it
 * refuses any other payload, so a command routed to the wrong slice fails instead of loading the wrong decision.
 */
class UnsubscribeStudentTest {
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
    @Tag("SUBS-06")
    fun `a subscribed student unsubscribes and the event is tagged with the course and the student`() {
        val course = CourseId.random()
        val student = StudentId.random()

        unsubscribing(course, student, StudentSubscribed(course, student))
            .resultMessagePayload(UnsubscribeStudentResult.Unsubscribed)
            .events(StudentUnsubscribed(course, student))

        recorder.shouldHaveAppended(
            STUDENT_UNSUBSCRIBED_TYPE,
            Tags.COURSE to course.toString(),
            Tags.STUDENT to student.toString(),
        )
    }

    @Test
    @Tag("SUBS-06")
    fun `a student who never subscribed is not subscribed and nothing is appended`() {
        val course = CourseId.random()
        val student = StudentId.random()

        unsubscribing(course, student, StudentRegistered(student, "Ada Lovelace"), created(course))
            .resultMessagePayload(notSubscribed())
            .noEvents()

        (val appendedEvents, val outcome) = decisionOfUnsubscription()
        outcome shouldBe DecisionRecord.Outcome.NothingAppended
        appendedEvents.shouldBeEmpty()
    }

    @Test
    @Tag("SUBS-06")
    fun `a student who unsubscribed already is not subscribed any more`() {
        val course = CourseId.random()
        val student = StudentId.random()

        unsubscribing(course, student, StudentSubscribed(course, student), StudentUnsubscribed(course, student))
            .resultMessagePayload(notSubscribed())
            .noEvents()
    }

    @Test
    @Tag("SUBS-06")
    fun `a student who subscribed again after unsubscribing can unsubscribe once more`() {
        val course = CourseId.random()
        val student = StudentId.random()

        unsubscribing(
                course,
                student,
                StudentSubscribed(course, student),
                StudentUnsubscribed(course, student),
                StudentSubscribed(course, student),
            )
            .resultMessagePayload(UnsubscribeStudentResult.Unsubscribed)
            .events(StudentUnsubscribed(course, student))
    }

    @Test
    @Tag("SUBS-06")
    fun `with no events at all an unknown student is not subscribed`() {
        unsubscribing(CourseId.random(), StudentId.random()).resultMessagePayload(notSubscribed()).noEvents()
    }

    @Test
    @Tag("SUBS-06")
    fun `a registered student of an unknown course is not subscribed`() {
        val student = StudentId.random()

        unsubscribing(CourseId.random(), student, StudentRegistered(student, "Grace Hopper"))
            .resultMessagePayload(notSubscribed())
            .noEvents()
    }

    @Test
    @Tag("SUBS-06")
    fun `subscriptions of the same student to other courses and of other students to the same course are outside`() {
        val course = CourseId.random()
        val student = StudentId.random()
        val otherCourse = CourseId.random()
        val otherStudent = StudentId.random()

        unsubscribing(
                course,
                student,
                StudentSubscribed(course, student),
                StudentSubscribed(otherCourse, student),
                StudentSubscribed(course, otherStudent),
                StudentUnsubscribed(otherCourse, student),
            )
            .resultMessagePayload(UnsubscribeStudentResult.Unsubscribed)
            .events(StudentUnsubscribed(course, student))

        val seen = decisionOfUnsubscription().sourcedEvents
        seen.size shouldBe 1
        val payload = seen.joinToString { it.payload.orEmpty() }
        payload shouldNotContain otherCourse.toString()
        payload shouldNotContain otherStudent.toString()
    }

    @Test
    @Tag("SUBS-06")
    fun `the decision sources one criterion that holds both tags, restricted to the two subscription events`() {
        val course = CourseId.random()
        val student = StudentId.random()

        unsubscribing(course, student, StudentSubscribed(course, student))
            .resultMessagePayload(UnsubscribeStudentResult.Unsubscribed)

        // One source call, so one criterion: both tags sit in it, and it names no event type of another fact. The
        // idempotency mechanism adds a criterion of its own to every decision, hence containment and not equality.
        val sourced = decisionOfUnsubscription().sourcingCriteria.joinToString()
        sourced shouldContain Tags.COURSE
        sourced shouldContain course.toString()
        sourced shouldContain Tags.STUDENT
        sourced shouldContain student.toString()
        sourced shouldContain STUDENT_SUBSCRIBED_NAME
        sourced shouldContain STUDENT_UNSUBSCRIBED_NAME
        sourced shouldNotContain COURSE_CREATED_NAME
        sourced shouldNotContain STUDENT_REGISTERED_NAME
    }

    @Test
    @Tag("SUBS-06")
    fun `the key of an unsubscription is its course and its student`() {
        val course = CourseId.random()
        val student = StudentId.random()

        val key = EnrolmentKeyResolver().resolvePayload(UnsubscribeStudent(course, student))

        key shouldBe EnrolmentKey(course, student)
    }

    @Test
    @Tag("SUBS-06")
    fun `the unsubscription resolver refuses another payload and names it`() {
        val failure =
            shouldThrow<EntityIdResolutionException> { EnrolmentKeyResolver().resolvePayload("a plain string") }

        failure.message.orEmpty() shouldContain "UnsubscribeStudent"
        failure.message.orEmpty() shouldContain "java.lang.String"
    }

    private fun unsubscribing(course: CourseId, student: StudentId, vararg history: Any) =
        fixture
            .given()
            .let { given -> if (history.isEmpty()) given else given.events(history.toList()) }
            .whenever()
            .command(UnsubscribeStudent(course, student), CommandServiceFixture.keyed())
            .then()
            .success()

    private fun created(course: CourseId) = CourseCreated(course, "Event Modeling", "event modeling", 5)

    private fun notSubscribed() = UnsubscribeStudentResult.Rejected(UnsubscribeStudentRejection.NOT_SUBSCRIBED)

    private fun decisionOfUnsubscription(): DecisionRecord =
        recorder.records.last { it.commandType == UNSUBSCRIBE_STUDENT_TYPE }

    private companion object {
        const val COURSE_CREATED_NAME = "courses.CourseCreated"
        const val STUDENT_REGISTERED_NAME = "courses.StudentRegistered"
        const val STUDENT_SUBSCRIBED_NAME = "courses.StudentSubscribed"
        const val STUDENT_UNSUBSCRIBED_NAME = "courses.StudentUnsubscribed"
        const val STUDENT_UNSUBSCRIBED_TYPE = "$STUDENT_UNSUBSCRIBED_NAME#1"
        const val UNSUBSCRIBE_STUDENT_TYPE = "courses.UnsubscribeStudent"
    }
}
