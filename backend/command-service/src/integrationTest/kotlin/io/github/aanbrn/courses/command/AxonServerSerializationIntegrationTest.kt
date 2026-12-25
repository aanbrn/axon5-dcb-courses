// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.normalizeCourseName
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import java.util.concurrent.TimeUnit
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Proves, through a real Axon Server, that the contracts survive storage (INFRA-06): events are stored under their
 * versioned names, are found by their tags, the longest course name key included, and by nothing else, are read back
 * equal to what was written, and a sealed command result crosses the command bus as the right case.
 *
 * Everything here is invisible to a test over memory, where nothing is serialized. The stored name decides how an event
 * is replayed for as long as the store exists, the tag decides which decisions see the event at all, and the result
 * type decides whether a rejection reaches the caller as a value. Each test creates its course from fresh IDs and the
 * store is never purged, so the tests are repeatable against the same server (D-16).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AxonServerSerializationIntegrationTest {
    private lateinit var application: CommandServiceTestApplication

    @BeforeAll
    fun startApplication() {
        application = CommandServiceTestApplication.onAxonServer(AxonServerEnvironment.address)
    }

    @AfterAll
    fun stopApplication() {
        application.close()
    }

    @Test
    fun `events are stored under their versioned names and the terminal entry is not an event`() {
        val course = CourseId.random()
        val student = StudentId.random()
        createCourse(course)
        registerStudent(student)

        source(Tag.of(Tags.COURSE, course.toString())).map { it.type().toString() } shouldBe
            listOf("courses.CourseCreated#1")
        source(Tag.of(Tags.STUDENT, student.toString())).map { it.type().toString() } shouldBe
            listOf("courses.StudentRegistered#1")
    }

    @Test
    fun `the TypeID tag finds the events of a course and the raw UUID finds none`() {
        val course = CourseId.random()
        createCourse(course)

        source(Tag.of(Tags.COURSE, course.toString())).size shouldBe 1
        source(Tag.of(Tags.COURSE, course.uuid.toString())).shouldBeEmpty()
    }

    @Test
    fun `stored payloads read back equal to the events that were written`() {
        val course = CourseId.random()
        val student = StudentId.random()
        val name = uniqueCourseName()
        createCourse(course, name)
        registerStudent(student)

        val created = source(Tag.of(Tags.COURSE, course.toString())).single()
        val registered = source(Tag.of(Tags.STUDENT, student.toString())).single()

        created.payloadAs(CourseCreated::class.java, application.messageConverter) shouldBe
            CourseCreated(course, name.value, normalizeCourseName(name.value), capacity = CAPACITY)
        registered.payloadAs(StudentRegistered::class.java, application.messageConverter) shouldBe
            StudentRegistered(student, STUDENT_NAME.value)
    }

    @Test
    fun `a sealed command result returns as the case the handler produced`() {
        val name = uniqueCourseName()

        createCourse(CourseId.random(), name) shouldBe CreateCourseResult.Created
        createCourse(CourseId.random(), name) shouldBe
            CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)
    }

    /**
     * The only name here that is not fresh, because the longest name cannot be made unique. Only a server that does not
     * hold it yet, as in CI, exercises the append under the longest key; one that outlives a run rejects the first
     * creation too, and the one stored event and the rejection of the second course hold either way.
     */
    @Test
    fun `the longest key a valid course name can have is stored once, found by its tag and taken for a second course`() {
        val name = CourseName.of(MOST_EXPANDED.repeat(CourseName.MAX_LENGTH))
        val key = name.normalized
        key.codePointCount(0, key.length) shouldBe LONGEST_KEY
        val taken = CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)

        createCourse(CourseId.random(), name) shouldBeIn listOf(CreateCourseResult.Created, taken)

        source(Tag.of(Tags.COURSE_NAME, key))
            .single()
            .payloadAs(CourseCreated::class.java, application.messageConverter)
            ?.normalizedName shouldBe key
        createCourse(CourseId.random(), name) shouldBe taken
    }

    private fun createCourse(course: CourseId, name: CourseName = uniqueCourseName()): CreateCourseResult =
        application.send(CreateCourse(course, name, Capacity(CAPACITY)), CreateCourseResult::class.java)

    private fun registerStudent(student: StudentId) {
        application.send(RegisterStudent(student, STUDENT_NAME), RegisterStudentResult::class.java) shouldBe
            RegisterStudentResult.Registered
    }

    /** A name no earlier run used, because the store is never purged and a taken name would reject the creation. */
    private fun uniqueCourseName(): CourseName = CourseName.of("Event Modeling ${CourseId.random()}")

    /** The events stored under [tag], read in a new unit of work, without the terminal entry that ends the stream. */
    private fun source(tag: Tag): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(EventCriteria.havingTags(tag)))
                    .reduce<List<EventMessage>>(emptyList()) { events, entry -> events.orEmpty() + entry.message() }
                    .thenApply { it.orEmpty() }
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .filter { it !is TerminalEventMessage }

    private companion object {
        const val TIMEOUT_SECONDS = 60L
        const val CAPACITY = 1
        val STUDENT_NAME = StudentName.of("Ada Lovelace")

        /** U+FDFA, the code point that the normalisation of a course name expands the most, into 18 code points. */
        const val MOST_EXPANDED = "\uFDFA"

        /** The code points of the longest key: 18 for each of the 100 code points of the longest name. */
        const val LONGEST_KEY = 1_800
    }
}
