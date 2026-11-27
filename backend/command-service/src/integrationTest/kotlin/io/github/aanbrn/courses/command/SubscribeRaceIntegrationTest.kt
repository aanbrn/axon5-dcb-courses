// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeRejection
import io.github.aanbrn.courses.contracts.commands.SubscribeResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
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
 * The proof of the core invariant under real contention (SC2, SUBS-05, SUBS-07): forty students race for a course of
 * ten seats on a real Axon Server, and the run ends with exactly ten subscriptions and not a single infrastructure
 * error.
 *
 * The decision of the last seat is the one the fixture cannot show, because the fixture is sequential (D-29): only the
 * event store can reject a subscription whose decision has become outdated. Forty students, each registered through a
 * command, subscribe to one course from forty threads, and an `AppendBarrier` holds the first append of every command
 * back until all forty have decided that a seat is free. The first round then conflicts for certain (D-32), and the
 * conflicting commands are retried on the handling side with the default bound until each of them sees the outcome of
 * the others and is either subscribed or told that the course is full. The retries are the subject, so no part of the
 * race is serialised and nothing is asserted on timing. The race runs the full command path, idempotency key criterion
 * included: every contender sends a key of its own.
 *
 * The course and the students are new in every run and the store is never purged, so the test is repeatable against the
 * same server and does not see the events of any other test.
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

        val results = subscribeConcurrently(course, students)

        results.mapNotNull { it.exceptionOrNull() }.shouldBeEmpty()
        val outcomes = results.map { it.getOrThrow() }
        outcomes.count { it == SubscribeResult.Subscribed } shouldBe CAPACITY
        outcomes.count { it == COURSE_FULL } shouldBe CONTENDERS - CAPACITY
        storedSubscriptions(course) shouldHaveSize CAPACITY
        recorder.committed().filter { it.commandType == SUBSCRIBE_STUDENT_TYPE } shouldHaveSize CAPACITY
        recorder.records.none { it.outcome is DecisionRecord.Outcome.Failed } shouldBe true
        recorder.conflicts().isNotEmpty() shouldBe true
        // The evidence for the defaults of `ConflictRetryProperties` (D-33): how many dispatches the slowest command
        // needed, against the bound of `maxRetries + 1`.
        reporter.publishEntry("maxAttempt", recorder.records.maxOf { it.attempt }.toString())
        reporter.publishEntry("conflicts", recorder.conflicts().size.toString())
    }

    /** Registers [CONTENDERS] students through commands, one after the other, and returns their IDs. */
    private fun registerStudents(): List<StudentId> =
        List(CONTENDERS) { index ->
            val student = StudentId.random()
            application.send(
                RegisterStudent(student, StudentName.of("Contender $index")),
                RegisterStudentResult::class.java,
            ) shouldBe RegisterStudentResult.Registered
            student
        }

    /** Creates a course of [CAPACITY] seats under a name no earlier run used, through a command. */
    private fun createCourse(): CourseId {
        val course = CourseId.random()
        application.send(
            CreateCourse(course, CourseName.of("Last Seat $course"), Capacity(CAPACITY)),
            CreateCourseResult::class.java,
        ) shouldBe CreateCourseResult.Created
        return course
    }

    /**
     * Subscribes every one of [students] to [course] from a thread of its own, with the first append of each command
     * held at a new barrier, and returns what each caller received: a result, or the exception it was thrown.
     */
    private fun subscribeConcurrently(course: CourseId, students: List<StudentId>): List<Result<SubscribeResult>> {
        barrier.set(ArrivalBarrier(CONTENDERS))
        return students
            .map { student ->
                CompletableFuture.supplyAsync(
                    {
                        runCatching {
                            application.send(SubscribeStudent(course, student), SubscribeResult::class.java)
                        }
                    },
                    pool,
                )
            }
            .map { it.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }
    }

    /** The `StudentSubscribed` events stored for [course], read in a new unit of work. */
    private fun storedSubscriptions(course: CourseId): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(
                        SourcingCondition.conditionFor(
                            EventCriteria.havingTags(AxonTag.of(Tags.COURSE, course.toString()))
                                .andBeingOneOfTypes(eventName<StudentSubscribed>()),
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
        const val TIMEOUT_SECONDS = 90L
        const val SUBSCRIBE_STUDENT_TYPE = "courses.SubscribeStudent"
        val COURSE_FULL = SubscribeResult.Rejected(SubscribeRejection.COURSE_FULL)
    }
}
