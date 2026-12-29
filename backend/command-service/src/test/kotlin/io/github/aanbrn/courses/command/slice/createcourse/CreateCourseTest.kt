// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.createcourse

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceFixture
import io.github.aanbrn.courses.command.fixtures.shouldHaveAppended
import io.github.aanbrn.courses.command.slice.resolvePayload
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.normalizeCourseName
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.axonframework.extension.kotlin.test.whenever
import org.axonframework.modelling.EntityIdResolutionException
import org.axonframework.test.fixture.AxonTestFixture
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The specification of create-course (COURSE-01, COURSE-02, IDEM-02) as given-when-then decisions on the production
 * wiring.
 *
 * The boundary of the decision is "the events that touched this ID or this normalised name". The tests read as business
 * rules: a course is created, a name taken in any spelling that normalises to it is refused, an existing ID is refused
 * before the name is looked at, and a course with another name is outside the boundary. They assert the tags of the
 * appended event and the boundary through the decision record, because the recorded messages of the fixture hold no
 * tags.
 *
 * The last two cases call the key resolver of the slice directly: it builds the key from its own command, and it
 * refuses any other payload, so a command routed to the wrong slice fails instead of loading the wrong decision.
 */
class CreateCourseTest {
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
    @Tag("COURSE-01")
    fun `a course is created and the event is tagged with the course and its normalised name`() {
        val course = CourseId.random()

        fixture
            .whenever()
            .command(create(course, "Event Modeling", 10), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(CreateCourseResult.Created)
            .events(CourseCreated(course, "Event Modeling", "event modeling", 10))

        recorder.shouldHaveAppended(
            COURSE_CREATED_TYPE,
            Tags.COURSE to course.toString(),
            Tags.COURSE_NAME to "event modeling",
        )
    }

    @Test
    @Tag("COURSE-02")
    fun `a name that differs only in case and white space is taken and nothing is appended`() {
        assertEventModelingTakenBy(existing = "event   MODELING")
    }

    @Test
    @Tag("COURSE-02")
    fun `a name written with full-width letters is the same name, because NFKC makes them one`() {
        assertEventModelingTakenBy(existing = "ＥＶＥＮＴ Modeling")
    }

    @Test
    @Tag("COURSE-02")
    fun `with no course in the store any valid name is accepted`() {
        val course = CourseId.random()

        fixture
            .whenever()
            .command(create(course, "Domain Modeling", 1), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(CreateCourseResult.Created)
            .events(CourseCreated(course, "Domain Modeling", "domain modeling", 1))
    }

    @Test
    @Tag("IDEM-02")
    fun `an existing course ID is rejected before the name rule is checked`() {
        val course = CourseId.random()

        fixture
            .given()
            .event(CourseCreated(course, "Event Modeling", "event modeling", 10))
            .whenever()
            .command(create(course, "Other Name", 5), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(CreateCourseResult.Rejected(CreateCourseRejection.COURSE_ALREADY_EXISTS))
            .noEvents()
    }

    @Test
    @Tag("IDEM-02")
    fun `the same ID with the same name is an existing course, and the ID rule wins over the name rule`() {
        val course = CourseId.random()

        fixture
            .given()
            .event(CourseCreated(course, "Event Modeling", "event modeling", 10))
            .whenever()
            .command(create(course, "Event Modeling", 10), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(CreateCourseResult.Rejected(CreateCourseRejection.COURSE_ALREADY_EXISTS))
            .noEvents()
    }

    @Test
    @Tag("COURSE-01")
    fun `a course is created while a course of another name exists, because that event is outside the boundary`() {
        val existing = CourseId.random()
        val newcomer = CourseId.random()

        fixture
            .given()
            .event(CourseCreated(existing, "Domain Modeling", "domain modeling", 10))
            .whenever()
            .command(create(newcomer, "Event Modeling", 20), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(CreateCourseResult.Created)
            .events(CourseCreated(newcomer, "Event Modeling", "event modeling", 20))

        decisionOfCreation().sourcedEvents.shouldBeEmpty()
    }

    @Test
    @Tag("COURSE-01")
    @Tag("COURSE-02")
    fun `the decision sources the events of the course ID and of the normalised name, restricted to course creations`() {
        val course = CourseId.random()

        fixture.whenever().command(create(course, "Event Modeling", 10), CommandServiceFixture.keyed()).then().success()

        // Containment, not equality: the idempotency mechanism adds a criterion of its own to every decision.
        val sourced = decisionOfCreation().sourcingCriteria.joinToString()
        sourced shouldContain Tags.COURSE
        sourced shouldContain course.toString()
        sourced shouldContain Tags.COURSE_NAME
        sourced shouldContain "event modeling"
        sourced shouldContain COURSE_CREATED_NAME
    }

    @Test
    @Tag("COURSE-01")
    @Tag("COURSE-02")
    fun `the key of a course creation is its ID and its normalised name`() {
        val course = CourseId.random()

        val key = NewCourseKeyResolver().resolvePayload(create(course, "Event  Modeling", 10))

        key shouldBe NewCourseKey(course, "event modeling")
    }

    @Test
    @Tag("COURSE-01")
    fun `the course creation resolver refuses another payload and names it`() {
        val failure =
            shouldThrow<EntityIdResolutionException> { NewCourseKeyResolver().resolvePayload("a plain string") }

        failure.message.orEmpty() shouldContain "CreateCourse"
        failure.message.orEmpty() shouldContain "java.lang.String"
    }

    private fun assertEventModelingTakenBy(existing: String) {
        val holder = CourseId.random()

        fixture
            .given()
            .event(CourseCreated(holder, existing, normalizeCourseName(existing), 10))
            .whenever()
            .command(create(CourseId.random(), "Event Modeling", 5), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN))
            .noEvents()

        (val appendedEvents, val outcome) = decisionOfCreation()
        outcome shouldBe DecisionRecord.Outcome.NothingAppended
        appendedEvents.shouldBeEmpty()
    }

    private fun create(course: CourseId, name: String, capacity: Int) =
        CreateCourse(course, CourseName.of(name), Capacity(capacity))

    private fun decisionOfCreation(): DecisionRecord = recorder.records.last { it.commandType == CREATE_COURSE_TYPE }

    private companion object {
        const val COURSE_CREATED_NAME = "courses.CourseCreated"
        const val COURSE_CREATED_TYPE = "$COURSE_CREATED_NAME#1"
        const val CREATE_COURSE_TYPE = "courses.CreateCourse"
    }
}
