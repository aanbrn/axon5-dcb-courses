// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.subscribestudent

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceFixture
import io.github.aanbrn.courses.command.fixtures.shouldHaveAppended
import io.github.aanbrn.courses.command.slice.resolvePayload
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentRejection
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.events.StudentUnsubscribed
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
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
 * The specification of subscribe-student (SUBS-01, SUBS-02, SUBS-03, SUBS-05, SUBS-06, STUD-02, COURSE-07) as
 * given-when-then decisions on the production wiring.
 *
 * One decision spans one course and one student. It rejects in the fixed order of D-16: the student is unknown, the
 * course is unknown, the student already holds a seat, the student holds [MAX_COURSES_PER_STUDENT] seats, the course is
 * full. The tests read as business rules, and every test carries the requirement of the rule it asserts: a
 * `student-not-found` outcome proves STUD-02 and a `course-not-found` outcome proves COURSE-07, the two requirements
 * D-31 split out of one.
 *
 * The boundary is tested at its edges: a course one seat short of full and a full course, a student with two courses
 * and a student with three, a seat that was given up, and events of other courses and students that must stay outside
 * the boundary. Every command is sent with an idempotency key in its metadata, the way the BFF does.
 *
 * The last two cases call the key resolver of the slice directly: it builds the key from its own command, and it
 * refuses any other payload, so a command routed to the wrong slice fails instead of loading the wrong decision.
 */
class SubscribeStudentTest {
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
    @Tag("SUBS-01")
    fun `a registered student subscribes to an existing course with a free seat and the event is tagged with both`() {
        val student = StudentId.random()
        val course = CourseId.random()

        fixture
            .given()
            .events(registered(student), created(course, capacity = 2))
            .whenever()
            .command(SubscribeStudent(course, student), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(SubscribeStudentResult.Subscribed)
            .events(StudentSubscribed(course, student))

        recorder.shouldHaveAppended(
            STUDENT_SUBSCRIBED_TYPE,
            Tags.COURSE to course.toString(),
            Tags.STUDENT to student.toString(),
        )
    }

    @Test
    @Tag("SUBS-01")
    fun `a course with one seat left accepts one more student`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(course, student, registered(student), created(course, capacity = 2), subscribed(course))
            .resultMessagePayload(SubscribeStudentResult.Subscribed)
            .events(StudentSubscribed(course, student))
    }

    @Test
    @Tag("STUD-02")
    fun `with no events at all the student is unknown and nothing is appended`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(course, student)
            .resultMessagePayload(rejected(SubscribeStudentRejection.STUDENT_NOT_FOUND))
            .noEvents()
    }

    @Test
    @Tag("COURSE-07")
    fun `a registered student cannot subscribe to a course that does not exist`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(course, student, registered(student))
            .resultMessagePayload(rejected(SubscribeStudentRejection.COURSE_NOT_FOUND))
            .noEvents()
    }

    @Test
    @Tag("STUD-02")
    fun `an unknown student cannot subscribe to an existing course`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(course, student, created(course, capacity = 2))
            .resultMessagePayload(rejected(SubscribeStudentRejection.STUDENT_NOT_FOUND))
            .noEvents()
    }

    @Test
    @Tag("SUBS-02")
    fun `a student who already holds a seat in the course is rejected and nothing is appended`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 5),
                StudentSubscribed(course, student),
            )
            .resultMessagePayload(rejected(SubscribeStudentRejection.ALREADY_SUBSCRIBED))
            .noEvents()

        decisionOfSubscription().outcome shouldBe DecisionRecord.Outcome.NothingAppended
    }

    @Test
    @Tag("SUBS-02")
    fun `a student who subscribed and then unsubscribed can subscribe again`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 5),
                StudentSubscribed(course, student),
                StudentUnsubscribed(course, student),
            )
            .resultMessagePayload(SubscribeStudentResult.Subscribed)
            .events(StudentSubscribed(course, student))
    }

    @Test
    @Tag("SUBS-03")
    fun `a student with two other courses can take a third`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 5),
                StudentSubscribed(CourseId.random(), student),
                StudentSubscribed(CourseId.random(), student),
            )
            .resultMessagePayload(SubscribeStudentResult.Subscribed)
            .events(StudentSubscribed(course, student))
    }

    @Test
    @Tag("SUBS-03")
    fun `a student with three courses is rejected as having reached the limit`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 5),
                StudentSubscribed(CourseId.random(), student),
                StudentSubscribed(CourseId.random(), student),
                StudentSubscribed(CourseId.random(), student),
            )
            .resultMessagePayload(rejected(SubscribeStudentRejection.STUDENT_COURSE_LIMIT_REACHED))
            .noEvents()
    }

    @Test
    @Tag("SUBS-03")
    @Tag("SUBS-06")
    fun `a student with three courses of which one was given up can subscribe`() {
        val course = CourseId.random()
        val student = StudentId.random()
        val kept = listOf(CourseId.random(), CourseId.random())
        val dropped = CourseId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 5),
                StudentSubscribed(kept[0], student),
                StudentSubscribed(kept[1], student),
                StudentSubscribed(dropped, student),
                StudentUnsubscribed(dropped, student),
            )
            .resultMessagePayload(SubscribeStudentResult.Subscribed)
            .events(StudentSubscribed(course, student))
    }

    @Test
    @Tag("SUBS-05")
    fun `a course whose seats are all taken is rejected as full`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 2),
                subscribed(course),
                subscribed(course),
            )
            .resultMessagePayload(rejected(SubscribeStudentRejection.COURSE_FULL))
            .noEvents()
    }

    @Test
    @Tag("SUBS-05")
    @Tag("SUBS-06")
    fun `a seat that was given up is free again`() {
        val course = CourseId.random()
        val student = StudentId.random()
        val leaver = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 2),
                subscribed(course),
                StudentSubscribed(course, leaver),
                StudentUnsubscribed(course, leaver),
            )
            .resultMessagePayload(SubscribeStudentResult.Subscribed)
            .events(StudentSubscribed(course, student))
    }

    @Test
    @Tag("STUD-02")
    fun `an unknown student is reported before an unknown course, even when a stray subscription names both`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(course, student, StudentSubscribed(course, student))
            .resultMessagePayload(rejected(SubscribeStudentRejection.STUDENT_NOT_FOUND))
            .noEvents()
    }

    @Test
    @Tag("COURSE-07")
    fun `an unknown course is reported before an existing subscription, a reached limit and a full course`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                StudentSubscribed(course, student),
                StudentSubscribed(CourseId.random(), student),
                StudentSubscribed(CourseId.random(), student),
            )
            .resultMessagePayload(rejected(SubscribeStudentRejection.COURSE_NOT_FOUND))
            .noEvents()
    }

    @Test
    @Tag("SUBS-02")
    fun `an existing subscription is reported before a reached limit and a full course`() {
        val course = CourseId.random()
        val student = StudentId.random()

        // The course holds one seat and the student holds it, and the student also holds two other courses.
        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 1),
                StudentSubscribed(course, student),
                StudentSubscribed(CourseId.random(), student),
                StudentSubscribed(CourseId.random(), student),
            )
            .resultMessagePayload(rejected(SubscribeStudentRejection.ALREADY_SUBSCRIBED))
            .noEvents()
    }

    @Test
    @Tag("SUBS-03")
    fun `a reached limit is reported before a full course`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 1),
                subscribed(course),
                StudentSubscribed(CourseId.random(), student),
                StudentSubscribed(CourseId.random(), student),
                StudentSubscribed(CourseId.random(), student),
            )
            .resultMessagePayload(rejected(SubscribeStudentRejection.STUDENT_COURSE_LIMIT_REACHED))
            .noEvents()
    }

    @Test
    @Tag("SUBS-05")
    fun `a course of any capacity from one to ten accepts a student exactly while seats remain`() {
        for (capacity in 1..MAX_CAPACITY_UNDER_TEST) {
            for (taken in 0..capacity) {
                val course = CourseId.random()
                val student = StudentId.random()
                val history = mutableListOf(registered(student), created(course, capacity))
                repeat(taken) { history += subscribed(course) }

                val expected: SubscribeStudentResult =
                    if (taken < capacity) {
                        SubscribeStudentResult.Subscribed
                    } else {
                        rejected(SubscribeStudentRejection.COURSE_FULL)
                    }

                subscribing(course, student, *history.toTypedArray()).resultMessagePayload(expected)
            }
        }
    }

    @Test
    @Tag("SUBS-01")
    fun `subscriptions of other students to other courses are outside the boundary`() {
        val course = CourseId.random()
        val student = StudentId.random()
        val otherCourse = CourseId.random()
        val otherStudent = StudentId.random()

        subscribing(
                course,
                student,
                registered(student),
                created(course, capacity = 2),
                StudentSubscribed(otherCourse, otherStudent),
            )
            .resultMessagePayload(SubscribeStudentResult.Subscribed)
            .events(StudentSubscribed(course, student))

        val seen = decisionOfSubscription().sourcedEvents.joinToString { it.payload.orEmpty() }
        seen shouldNotContain otherCourse.toString()
        seen shouldNotContain otherStudent.toString()
        decisionOfSubscription().sourcedEvents.size shouldBe 2
    }

    @Test
    @Tag("SUBS-01")
    @Tag("SUBS-05")
    fun `the decision sources the course and the student axes, restricted to the facts it folds`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(course, student, registered(student), created(course, capacity = 1))
            .resultMessagePayload(SubscribeStudentResult.Subscribed)

        // Containment, not equality: the idempotency mechanism adds a criterion of its own to every decision.
        val sourced = decisionOfSubscription().sourcingCriteria.joinToString()
        sourced shouldContain Tags.COURSE
        sourced shouldContain course.toString()
        sourced shouldContain Tags.STUDENT
        sourced shouldContain student.toString()
        sourced shouldContain COURSE_CREATED_NAME
        sourced shouldContain STUDENT_REGISTERED_NAME
        sourced shouldContain STUDENT_SUBSCRIBED_NAME
        sourced shouldContain STUDENT_UNSUBSCRIBED_NAME
    }

    @Test
    @Tag("SUBS-02")
    fun `a rejection appends nothing to the store`() {
        val course = CourseId.random()
        val student = StudentId.random()

        subscribing(course, student, registered(student), created(course, capacity = 1), subscribed(course))
            .resultMessagePayload(rejected(SubscribeStudentRejection.COURSE_FULL))
            .noEvents()

        decisionOfSubscription().appendedEvents.shouldBeEmpty()
    }

    @Test
    @Tag("SUBS-01")
    fun `the key of a subscription is its course and its student`() {
        val course = CourseId.random()
        val student = StudentId.random()

        val key = SubscriptionKeyResolver().resolvePayload(SubscribeStudent(course, student))

        key shouldBe SubscriptionKey(course, student)
    }

    @Test
    @Tag("SUBS-01")
    fun `the subscription resolver refuses another payload and names it`() {
        val failure =
            shouldThrow<EntityIdResolutionException> { SubscriptionKeyResolver().resolvePayload("a plain string") }

        failure.message.orEmpty() shouldContain "SubscribeStudent"
        failure.message.orEmpty() shouldContain "java.lang.String"
    }

    private fun subscribing(course: CourseId, student: StudentId, vararg history: Any) =
        fixture
            .given()
            .let { given -> if (history.isEmpty()) given else given.events(history.toList()) }
            .whenever()
            .command(SubscribeStudent(course, student), CommandServiceFixture.keyed())
            .then()
            .success()

    private fun registered(student: StudentId) = StudentRegistered(student, "Ada Lovelace")

    private fun created(course: CourseId, capacity: Int) =
        CourseCreated(course, "Event Modeling", "event modeling", capacity)

    private fun subscribed(course: CourseId) = StudentSubscribed(course, StudentId.random())

    private fun rejected(code: RejectionCode) = SubscribeStudentResult.Rejected(code)

    private fun decisionOfSubscription(): DecisionRecord =
        recorder.records.last { it.commandType == SUBSCRIBE_STUDENT_TYPE }

    private companion object {
        const val MAX_CAPACITY_UNDER_TEST = 10
        const val COURSE_CREATED_NAME = "courses.CourseCreated"
        const val STUDENT_REGISTERED_NAME = "courses.StudentRegistered"
        const val STUDENT_SUBSCRIBED_NAME = "courses.StudentSubscribed"
        const val STUDENT_UNSUBSCRIBED_NAME = "courses.StudentUnsubscribed"
        const val STUDENT_SUBSCRIBED_TYPE = "$STUDENT_SUBSCRIBED_NAME#1"
        const val SUBSCRIBE_STUDENT_TYPE = "courses.SubscribeStudent"
    }
}
