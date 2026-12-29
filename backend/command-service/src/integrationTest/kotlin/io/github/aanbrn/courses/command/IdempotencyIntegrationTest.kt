// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentResult
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.IdempotencyRejection
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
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
import org.axonframework.messaging.eventstreaming.Tag as DcbTag
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Proves, on a real Axon Server, that duplicates of one key and duplicates of one client-generated ID stay single facts
 * (IDEM-01, IDEM-02, STUD-01), where the in-memory specification (`IdempotencyTest`) can only prove the repeat after
 * the first command has finished.
 *
 * Each race dispatches ten commands from ten threads. An `AppendBarrier` holds the first append attempt of every
 * command back until all ten have decided, so every one of them decides on the same, still empty boundary and the first
 * round conflicts for certain: one append commits and nine are rejected by the store. Without that barrier the first
 * command could commit before the others sourced anything, and no race would exist. The nine retries then run
 * unhindered and find the winner's event, which is the behaviour under test. Every test uses fresh IDs and keys, and
 * the store is never purged, so the tests are repeatable against the same server and do not see each other's events
 * (D-16).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class IdempotencyIntegrationTest {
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

    @Test
    @Tag("IDEM-01")
    fun `ten concurrent registrations with one key and one payload append one event and all return Registered`() {
        val student = StudentId.random()
        val key = IdempotencyKey.random()

        val results =
            race(RegisterStudentResult::class.java, List(CONTENDERS) { register(student, "Ada Lovelace") to key })

        results shouldBe List(CONTENDERS) { RegisterStudentResult.Registered }
        recorder.conflicts() shouldHaveSize CONTENDERS - 1
        eventNames(DcbTag.of(Tags.STUDENT, student.toString())) shouldBe listOf(STUDENT_REGISTERED)
        eventNames(DcbTag.of(Tags.IDEMPOTENCY, key.toString())) shouldBe listOf(STUDENT_REGISTERED)
    }

    @Test
    @Tag("IDEM-01")
    @Tag("STUD-01")
    fun `ten concurrent registrations of one student with ten keys append one event and nine are rejected`() {
        val student = StudentId.random()

        val results =
            race(
                RegisterStudentResult::class.java,
                List(CONTENDERS) { register(student, "Ada Lovelace") to IdempotencyKey.random() },
            )

        results.count { it == RegisterStudentResult.Registered } shouldBe 1
        results.count { it == ALREADY_REGISTERED } shouldBe CONTENDERS - 1
        recorder.conflicts() shouldHaveSize CONTENDERS - 1
        eventNames(DcbTag.of(Tags.STUDENT, student.toString())) shouldBe listOf(STUDENT_REGISTERED)
    }

    @Test
    @Tag("IDEM-01")
    @Tag("IDEM-02")
    fun `ten concurrent creations with one course ID, ten keys and ten names append one event and nine are rejected`() {
        val course = CourseId.random()
        val names = List(CONTENDERS) { "Event Modeling $it ${CourseId.random()}" }

        val results =
            race(
                CreateCourseResult::class.java,
                names.map { name ->
                    CreateCourse(course, CourseName.of(name), Capacity(CAPACITY)) to IdempotencyKey.random()
                },
            )

        results.count { it == CreateCourseResult.Created } shouldBe 1
        results.count { it == ALREADY_EXISTS } shouldBe CONTENDERS - 1
        recorder.conflicts() shouldHaveSize CONTENDERS - 1
        eventNames(DcbTag.of(Tags.COURSE, course.toString())) shouldBe listOf(COURSE_CREATED)
        names.sumOf { name -> eventNames(DcbTag.of(Tags.COURSE_NAME, CourseName.of(name).normalized)).size } shouldBe 1
    }

    @Test
    @Tag("IDEM-01")
    fun `a subscription sent again with its key after an unsubscription returns Subscribed and appends nothing`() {
        val course = CourseId.random()
        val student = StudentId.random()
        send(
            CreateCourse(course, CourseName.of("Domain Modeling ${CourseId.random()}"), Capacity(CAPACITY)),
            CreateCourseResult::class.java,
        ) shouldBe CreateCourseResult.Created
        send(register(student, "Ada Lovelace"), RegisterStudentResult::class.java) shouldBe
            RegisterStudentResult.Registered
        val subscribeKey = IdempotencyKey.random()

        send(SubscribeStudent(course, student), SubscribeStudentResult::class.java, subscribeKey) shouldBe
            SubscribeStudentResult.Subscribed
        send(
            UnsubscribeStudent(course, student),
            UnsubscribeStudentResult::class.java,
            IdempotencyKey.random(),
        ) shouldBe UnsubscribeStudentResult.Unsubscribed
        send(SubscribeStudent(course, student), SubscribeStudentResult::class.java, subscribeKey) shouldBe
            SubscribeStudentResult.Subscribed

        eventNames(DcbTag.of(Tags.COURSE, course.toString())) shouldBe
            listOf(COURSE_CREATED, STUDENT_SUBSCRIBED, STUDENT_UNSUBSCRIBED)
    }

    @Test
    @Tag("IDEM-01")
    fun `a key reused with another payload is rejected as reused and appends nothing`() {
        val student = StudentId.random()
        val key = IdempotencyKey.random()
        send(register(student, "Ada"), RegisterStudentResult::class.java, key) shouldBe RegisterStudentResult.Registered

        send(register(student, "Grace"), RegisterStudentResult::class.java, key) shouldBe
            RegisterStudentResult.Rejected(REUSED)

        eventNames(DcbTag.of(Tags.STUDENT, student.toString())) shouldBe listOf(STUDENT_REGISTERED)
    }

    private fun register(student: StudentId, name: String) = RegisterStudent(student, StudentName.of(name))

    /**
     * Dispatches every command of [commands] from its own thread, with its key, holds the first round of every command
     * at a new barrier, and returns the results in the order of [commands]. It starts from an empty record list, so the
     * conflicts a test counts are the conflicts of its race.
     */
    private fun <R : Any> race(resultType: Class<R>, commands: List<Pair<Any, IdempotencyKey>>): List<R> {
        recorder.clear()
        barrier.set(ArrivalBarrier(commands.size))
        try {
            return commands
                .map { [command, key] ->
                    CompletableFuture.supplyAsync({ application.send(command, resultType, key) }, pool)
                }
                .map { it.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }
        } finally {
            barrier.set(null)
        }
    }

    private fun <R : Any> send(command: Any, resultType: Class<R>, key: IdempotencyKey = IdempotencyKey.random()): R =
        application.send(command, resultType, key)

    /** The local names of the events that carry [tag], in the order they were appended, read in a new unit of work. */
    private fun eventNames(tag: DcbTag): List<String> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(EventCriteria.havingTags(tag)))
                    .reduce<List<EventMessage>>(emptyList()) { events, entry ->
                        val message = entry.message()
                        if (message is TerminalEventMessage) events.orEmpty() else events.orEmpty() + message
                    }
                    .thenApply { it.orEmpty() }
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .map { it.type().qualifiedName().localName() }

    private companion object {
        const val CONTENDERS = 10
        const val CAPACITY = 5
        const val TIMEOUT_SECONDS = 60L
        const val COURSE_CREATED = "CourseCreated"
        const val STUDENT_REGISTERED = "StudentRegistered"
        const val STUDENT_SUBSCRIBED = "StudentSubscribed"
        const val STUDENT_UNSUBSCRIBED = "StudentUnsubscribed"
        val ALREADY_REGISTERED = RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)
        val ALREADY_EXISTS = CreateCourseResult.Rejected(CreateCourseRejection.COURSE_ALREADY_EXISTS)
        val REUSED = IdempotencyRejection.IDEMPOTENCY_KEY_REUSED
    }
}
