// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.command.retry.CommandOverloadedException
import io.github.aanbrn.courses.command.retry.ConflictRetryProperties
import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.CommandOverloaded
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
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.comparables.shouldBeGreaterThanOrEqualTo
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldNotContain
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.axonframework.common.ExceptionUtils
import org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.messaging.commandhandling.CommandExecutionException
import org.axonframework.messaging.core.RemoteHandlingException
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag as AxonTag
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * The proof that an exhausted retry is a typed, transient overload and nothing else (D-34, SUBS-07), on a real Axon
 * Server and after the hop through it.
 *
 * It is the race of [SubscribeRaceIntegrationTest], forty students for ten seats with the first append of every command
 * held at an `AppendBarrier`, with a bound of one retry. A command is dispatched at most twice, so the commands that
 * conflict again in the second round run out of retries. Capacity can still never be exceeded, because a conflict
 * appends nothing. Every caller receives one of three answers: a subscription, the business rejection that the course
 * is full, or a command execution failure whose details read as `CommandOverloaded`. No caller sees the event store's
 * own `AppendEventsTransactionRejectedException`, neither as an exception nor as text in a message.
 *
 * The connector copies the message of a failure and of every cause into the error it sends, and it classifies the error
 * by the cause chain, so the test reads what arrived after the hop. Every remote description and the remote message end
 * with the message of the overload and hold no text of Axon Server's conflict and no name of the store's exception
 * (T-03-10), and nothing on the chain is explicitly non-transient, so the error was sent as a transient one (D-34).
 *
 * The run needs at least one overload to prove anything, and it has one for certain: to avoid every overload the thirty
 * commands that fail the first round would have to see the course full, which takes nine further commits before they
 * source, and each of them waits at most 5 ms, the base of the first retry, before it sources.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OverloadIntegrationTest {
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
                retry = ConflictRetryProperties(maxRetries = 1),
            )
        pool = Executors.newFixedThreadPool(CONTENDERS)
    }

    @AfterAll
    fun stopApplication() {
        pool.shutdownNow()
        application.close()
    }

    @AfterEach
    fun releaseTheBarrier() {
        barrier.set(null)
    }

    @Test
    @Tag("SUBS-07")
    fun `a race at a retry bound of one ends in subscriptions, rejections and typed overloads only`() {
        val course = createCourse()
        val students = registerStudents()
        recorder.clear()

        val answers = subscribeConcurrently(course, students)

        answers.filterIsInstance<Answer.Unexpected>().map { it.failure }.shouldBeEmpty()
        val subscribed = answers.count { it == Answer.Business(SubscribeStudentResult.Subscribed) }
        val full = answers.count { it == Answer.Business(COURSE_FULL) }
        val overloaded = answers.filterIsInstance<Answer.Overloaded>()
        subscribed + full + overloaded.size shouldBe CONTENDERS
        subscribed shouldBeLessThanOrEqualTo CAPACITY
        overloaded.size shouldBeGreaterThanOrEqualTo 1
        overloaded.forEach { (val details, val failure) ->
            details.code shouldBe CommandOverloaded.CODE
            details.attempts shouldBe 2
            assertOnlyTheOverloadMessageCrossedTheHop(failure)
        }
        storedSubscriptions(course) shouldHaveSize subscribed
    }

    /** What a caller of the race received. */
    private sealed interface Answer {
        /** The handler decided: a subscription or a business rejection. */
        data class Business(val result: SubscribeStudentResult) : Answer

        /** The retries ran out; the failure carries [CommandOverloaded] in its details. */
        data class Overloaded(val details: CommandOverloaded, val failure: Throwable) : Answer

        /** Anything else, which the test treats as a defect. */
        data class Unexpected(val failure: Throwable) : Answer
    }

    /** Classifies what [send] returned or threw. */
    private fun answerOf(send: () -> SubscribeStudentResult): Answer =
        runCatching(send).fold(onSuccess = { Answer.Business(it) }, onFailure = ::classify)

    /**
     * An overload is a failure with `CommandOverloaded` in its details. Whether the store's own text leaked is not
     * decided here, so that [assertOnlyTheOverloadMessageCrossedTheHop] reports the offending text.
     */
    private fun classify(failure: Throwable): Answer {
        val details =
            generateSequence(failure) { it.cause }
                .filterIsInstance<CommandExecutionException>()
                .firstNotNullOfOrNull { it.getDetails(CommandOverloaded::class.java).orElse(null) }
        return if (details != null) Answer.Overloaded(details, failure) else Answer.Unexpected(failure)
    }

    /**
     * Asserts what the dispatcher received for an overload: exactly one remote failure whose descriptions and message
     * end with the overload message, no store text anywhere on the chain, and no non-transient classification.
     */
    private fun assertOnlyTheOverloadMessageCrossedTheHop(failure: Throwable) {
        val overloadMessage = requireNotNull(CommandOverloadedException(attempts = 2).message)
        val chain = generateSequence(failure) { it.cause }.toList()
        assertNoStoreText(chain.map { it.message.orEmpty() })
        ExceptionUtils.isExplicitlyNonTransient(failure) shouldBe false
        val remote = chain.filterIsInstance<RemoteHandlingException>().single()
        remote.exceptionDescriptions.shouldNotBeEmpty()
        assertNoStoreText(remote.exceptionDescriptions)
        remote.exceptionDescriptions.forEach { it shouldEndWith overloadMessage }
        remote.message.orEmpty() shouldEndWith overloadMessage
    }

    private fun assertNoStoreText(texts: List<String>) {
        STORE_TEXT_MARKERS.forEach { marker ->
            texts.forEach { text -> text shouldNotContain marker }
        }
    }

    private fun registerStudents(): List<StudentId> =
        List(CONTENDERS) { index ->
            val student = StudentId.random()
            application.send(
                RegisterStudent(student, StudentName.of("Overloaded $index")),
                RegisterStudentResult::class.java,
            ) shouldBe RegisterStudentResult.Registered
            student
        }

    private fun createCourse(): CourseId {
        val course = CourseId.random()
        application.send(
            CreateCourse(course, CourseName.of("Overload $course"), Capacity(CAPACITY)),
            CreateCourseResult::class.java,
        ) shouldBe CreateCourseResult.Created
        return course
    }

    /** Subscribes every one of [students] to [course] from a thread of its own, held at a new barrier. */
    private fun subscribeConcurrently(course: CourseId, students: List<StudentId>): List<Answer> {
        barrier.set(ArrivalBarrier(CONTENDERS))
        return students
            .map { student ->
                CompletableFuture.supplyAsync(
                    {
                        answerOf {
                            application.send(SubscribeStudent(course, student), SubscribeStudentResult::class.java)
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
        val COURSE_FULL = SubscribeStudentResult.Rejected(SubscribeStudentRejection.COURSE_FULL)

        /** What Axon Server's conflict and the store's exception would leave in a message. */
        val STORE_TEXT_MARKERS =
            listOf(
                "ConsistencyConditionException",
                "Consistency condition is not met",
                AppendEventsTransactionRejectedException::class.java.simpleName,
            )
    }
}
