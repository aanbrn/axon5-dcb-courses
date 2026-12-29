// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.capture.RecordedEvent
import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentRejection
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag as AxonTag
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestReporter

/**
 * The proof of the core invariants under real contention, on a real Axon Server: the capacity of a course (SC2,
 * SUBS-05) and the limit of three courses per student (SUBS-03). Both runs end with exactly the permitted number of
 * subscriptions and not a single infrastructure error, and the conflicting commands are retried transparently
 * (SUBS-07).
 *
 * The decision of the last seat or of the last course is the one the fixture cannot show, because the fixture is
 * sequential (D-29): only the event store can reject a subscription whose decision has become outdated. In both races
 * an `AppendBarrier` holds the first append of every command back until all of them have decided, so the first round
 * conflicts for certain (D-32) and the conflicting commands are retried on the handling side with the default bound
 * until each of them sees the outcome of the others. The retries are the subject, so no part of the race is serialised
 * and nothing is asserted on timing.
 *
 * The first race is about the capacity of a course: forty students, each registered through a command, subscribe to one
 * course of ten seats from forty threads. Every decision has decided that a seat is free, only the course axis is
 * contended, and the run ends with ten subscriptions and thirty `course-full` rejections. The race runs the full
 * command path, idempotency key criterion included: every contender sends a key of its own.
 *
 * The second race is about the limit of a student: one registered student subscribes to four courses with free seats
 * from four threads. Every decision has decided that the student holds no course yet, and the four decisions share only
 * the student axis, because their courses differ. The first round therefore shows one commit and three conflicts, the
 * retries see the other subscriptions, and the run ends with three subscriptions and one `student-course-limit-reached`
 * rejection.
 *
 * The courses and the students are new in every run and the store is never purged, so the tests are repeatable against
 * the same server and do not see the events of any other test.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SubscribeRaceIntegrationTest {
    private val recorder = CollectingDecisionRecorder()
    private val barrier = AtomicReference<ArrivalBarrier?>()
    private lateinit var application: CommandServiceTestApplication
    private lateinit var pool: ExecutorService

    @BeforeAll
    fun startApplication() {
        application =
            CommandServiceTestApplication.onAxonServer(
                AxonServerEnvironment.address,
                recorder,
                appendBarrier = { barrier.get() },
            )
        pool = Executors.newFixedThreadPool(CONTENDERS)
    }

    @AfterAll
    fun stopApplication() {
        pool.shutdownNow()
        application.close()
    }

    @BeforeEach
    fun forgetEarlierRecords() {
        recorder.clear()
    }

    @AfterEach
    fun releaseTheBarrier() {
        barrier.set(null)
    }

    @Test
    @Tag("SUBS-05")
    @Tag("SUBS-07")
    fun `forty students race for ten seats and exactly ten are subscribed without an error`(reporter: TestReporter) {
        val course = createCourse()
        val students = registerStudents()
        recorder.clear()

        val results = subscribeConcurrently(students.map { SubscribeStudent(course, it) })

        results.mapNotNull { it.exceptionOrNull() }.shouldBeEmpty()
        val outcomes = results.map { it.getOrThrow() }
        outcomes.count { it == SubscribeStudentResult.Subscribed } shouldBe CAPACITY
        outcomes.count { it == COURSE_FULL } shouldBe CONTENDERS - CAPACITY
        storedSubscriptions(AxonTag.of(Tags.COURSE, course.toString())) shouldHaveSize CAPACITY
        recorder.committed().filter { it.commandType == SUBSCRIBE_STUDENT_TYPE } shouldHaveSize CAPACITY
        recorder.records.none { it.outcome is DecisionRecord.Outcome.Failed } shouldBe true
        recorder.conflicts().isNotEmpty() shouldBe true
        // The evidence for the defaults of `ConflictRetryProperties` (D-33): how many dispatches the slowest command
        // needed, against the bound of `maxRetries + 1`.
        reporter.publishEntry("maxAttempt", recorder.records.maxOf { it.attempt }.toString())
        reporter.publishEntry("conflicts", recorder.conflicts().size.toString())
    }

    @Test
    @Tag("SUBS-03")
    @Tag("SUBS-07")
    fun `one student races for four courses and exactly three are subscribed without an error`(reporter: TestReporter) {
        val student = registerStudent("Racer")
        val courses = List(COURSES_RACED) { createCourse() }
        recorder.clear()

        val results = subscribeConcurrently(courses.map { SubscribeStudent(it, student) })

        results.mapNotNull { it.exceptionOrNull() }.shouldBeEmpty()
        val outcomes = results.map { it.getOrThrow() }
        outcomes.count { it == SubscribeStudentResult.Subscribed } shouldBe COURSE_LIMIT
        outcomes.count { it == LIMIT_REACHED } shouldBe COURSES_RACED - COURSE_LIMIT
        storedSubscriptions(AxonTag.of(Tags.STUDENT, student.toString())) shouldHaveSize COURSE_LIMIT
        val committedCourses =
            recorder
                .committed()
                .filter { it.commandType == SUBSCRIBE_STUDENT_TYPE }
                .map { it.appendedEvents.single().tagValue(Tags.COURSE) }
        committedCourses.toSet() shouldBe
            courses
                .zip(outcomes)
                .filter { [_, outcome] -> outcome == SubscribeStudentResult.Subscribed }
                .map { [course, _] ->
                    course.toString()
                }
                .toSet()
        recorder.records.none { it.outcome is DecisionRecord.Outcome.Failed } shouldBe true
        recorder.shouldHaveOneCommitAndConflictsOtherwiseInTheFirstRound()
        recorder.shouldHaveConflictedOnlyOnTheStudentAxis()
        reporter.publishEntry("maxAttempt", recorder.records.maxOf { it.attempt }.toString())
        reporter.publishEntry("conflicts", recorder.conflicts().size.toString())
    }

    /**
     * Among the first attempts of the subscription commands, exactly one committed and the other [COURSES_RACED] minus
     * one conflicted, which shows that the barrier made the race real. The read of the store that the test makes
     * afterwards is recorded too, but it belongs to no command, so it is left out.
     */
    private fun CollectingDecisionRecorder.shouldHaveOneCommitAndConflictsOtherwiseInTheFirstRound() {
        val firstRound = records.filter { (val commandType, val attempt) ->
            commandType == SUBSCRIBE_STUDENT_TYPE && attempt == 1
        }
        firstRound shouldHaveSize COURSES_RACED
        firstRound.count { it.outcome is DecisionRecord.Outcome.Committed } shouldBe 1
        firstRound.count { it.outcome is DecisionRecord.Outcome.Conflict } shouldBe COURSES_RACED - 1
    }

    /**
     * Every conflict was caused by a `StudentSubscribed` of the student of the conflicted attempt for another course,
     * so it came from the student axis and not from the course axis.
     */
    private fun CollectingDecisionRecorder.shouldHaveConflictedOnlyOnTheStudentAxis() {
        conflicts().forEach { (val appendedEvents, val outcome) ->
            val ownCourse = appendedEvents.single().tagValue(Tags.COURSE)
            val ownStudent = appendedEvents.single().tagValue(Tags.STUDENT)
            (val type, val payload) =
                checkNotNull(outcome.shouldBeInstanceOf<DecisionRecord.Outcome.Conflict>().conflictingEvent)
            type shouldBe STUDENT_SUBSCRIBED_TYPE
            payload.orEmpty() shouldContain ownStudent
            payload.orEmpty() shouldNotContain ownCourse
        }
    }

    /** The value of the tag under [key] of an appended event. */
    private fun RecordedEvent.tagValue(key: String): String = tags.single { it.key == key }.value

    /** Registers [CONTENDERS] students through commands, one after the other, and returns their IDs. */
    private fun registerStudents(): List<StudentId> = List(CONTENDERS) { index -> registerStudent("Contender $index") }

    /** Registers one student named [name] through a command and returns the ID. */
    private fun registerStudent(name: String): StudentId {
        val student = StudentId.random()
        application.send(
            RegisterStudent(student, StudentName.of(name)),
            RegisterStudentResult::class.java,
        ) shouldBe RegisterStudentResult.Registered
        return student
    }

    /** Creates a course of [CAPACITY] seats under a name no earlier run used, through a command. */
    private fun createCourse(): CourseId {
        val course = CourseId.random()
        application.send(
            CreateCourse(course, CourseName.of("Race $course"), Capacity(CAPACITY)),
            CreateCourseResult::class.java,
        ) shouldBe CreateCourseResult.Created
        return course
    }

    /**
     * Dispatches every one of [commands] from a thread of its own, with the first append of each held at a new barrier,
     * and returns what each caller received: a result, or the exception it was thrown.
     */
    private fun subscribeConcurrently(commands: List<SubscribeStudent>): List<Result<SubscribeStudentResult>> {
        barrier.set(ArrivalBarrier(commands.size))
        return commands
            .map { command ->
                CompletableFuture.supplyAsync(
                    { runCatching { application.send(command, SubscribeStudentResult::class.java) } },
                    pool,
                )
            }
            .map { it.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }
    }

    /** The `StudentSubscribed` events stored under [axis], read in a new unit of work. */
    private fun storedSubscriptions(axis: AxonTag): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(
                        SourcingCondition.conditionFor(
                            EventCriteria.havingTags(axis).andBeingOneOfTypes(eventName<StudentSubscribed>()),
                        ),
                    )
                    .reduce<List<EventMessage>>(emptyList()) { events, entry -> events.orEmpty() + entry.message() }
                    .thenApply { it.orEmpty() }
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .filter { it !is TerminalEventMessage }

    private companion object {
        const val CONTENDERS = 40
        const val CAPACITY = 10

        /**
         * The limit of courses per student (SUBS-03), stated as a fact of the domain and not read from the production
         * constant, so that a change of the production limit fails the race that proves it.
         */
        const val COURSE_LIMIT = 3
        const val COURSES_RACED = COURSE_LIMIT + 1
        const val TIMEOUT_SECONDS = 90L
        const val SUBSCRIBE_STUDENT_TYPE = "courses.SubscribeStudent"
        const val STUDENT_SUBSCRIBED_TYPE = "courses.StudentSubscribed#1"
        val COURSE_FULL = SubscribeStudentResult.Rejected(SubscribeStudentRejection.COURSE_FULL)
        val LIMIT_REACHED = SubscribeStudentResult.Rejected(SubscribeStudentRejection.STUDENT_COURSE_LIMIT_REACHED)
    }
}
