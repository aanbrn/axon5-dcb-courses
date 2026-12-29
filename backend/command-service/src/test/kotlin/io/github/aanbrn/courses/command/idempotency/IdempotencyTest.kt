// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentRejection
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentResult
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.IdempotencyRejection
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch
import java.util.concurrent.TimeUnit
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.messaging.core.Metadata
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag as DcbTag
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The specification of the central idempotency mechanism (IDEM-01, IDEM-02; D-07 to D-12) on the production wiring over
 * an in-memory event store.
 *
 * A command that is sent again with its key returns its original success and appends nothing, however much changed in
 * between; a command that a business rule rejected changed nothing and is decided afresh; a key that is reused for
 * another command or payload is a typed rejection. The tests read the store directly (never the decision records), so
 * what they assert is what an application would find there.
 */
class IdempotencyTest {
    private lateinit var application: CommandServiceTestApplication

    @BeforeEach
    fun startApplication() {
        application = CommandServiceTestApplication.inMemory()
    }

    @AfterEach
    fun stopApplication() {
        application.close()
    }

    @Test
    @Tag("IDEM-01")
    @Tag("STUD-01")
    fun `a registration that is sent again with its key returns Registered and appends nothing`() {
        val student = StudentId.random()
        val key = IdempotencyKey.random()

        register(student, "Ada Lovelace", key) shouldBe RegisterStudentResult.Registered
        register(student, "Ada Lovelace", key) shouldBe RegisterStudentResult.Registered

        eventsOf(DcbTag.of(Tags.STUDENT, student.toString())) shouldHaveSize 1
    }

    @Test
    @Tag("IDEM-01")
    @Tag("IDEM-02")
    @Tag("COURSE-01")
    fun `a course creation that is sent again with its key returns Created and appends nothing`() {
        val course = CourseId.random()
        val key = IdempotencyKey.random()

        create(course, key = key) shouldBe CreateCourseResult.Created
        create(course, key = key) shouldBe CreateCourseResult.Created

        eventsOf(DcbTag.of(Tags.COURSE, course.toString())) shouldHaveSize 1
    }

    @Test
    @Tag("IDEM-01")
    fun `a subscription sent again after later changes returns Subscribed and appends nothing`() {
        val course = CourseId.random()
        val student = StudentId.random()
        create(course) shouldBe CreateCourseResult.Created
        register(student) shouldBe RegisterStudentResult.Registered
        val subscribeKey = IdempotencyKey.random()

        subscribe(course, student, subscribeKey) shouldBe SubscribeStudentResult.Subscribed
        unsubscribe(course, student) shouldBe UnsubscribeStudentResult.Unsubscribed
        subscribe(course, student, subscribeKey) shouldBe SubscribeStudentResult.Subscribed

        eventsOf(DcbTag.of(Tags.COURSE, course.toString()), DcbTag.of(Tags.STUDENT, student.toString())).map {
            it.type().name()
        } shouldBe listOf(STUDENT_SUBSCRIBED, STUDENT_UNSUBSCRIBED)
    }

    @Test
    @Tag("IDEM-01")
    fun `a rejected command is decided afresh when it is sent again with the same key`() {
        val course = CourseId.random()
        val student = StudentId.random()
        create(course) shouldBe CreateCourseResult.Created
        val key = IdempotencyKey.random()

        subscribe(course, student, key) shouldBe
            SubscribeStudentResult.Rejected(SubscribeStudentRejection.STUDENT_NOT_FOUND)
        register(student) shouldBe RegisterStudentResult.Registered
        subscribe(course, student, key) shouldBe SubscribeStudentResult.Subscribed

        eventsOf(DcbTag.of(Tags.IDEMPOTENCY, key.toString())).map { it.type().name() } shouldBe
            listOf(STUDENT_SUBSCRIBED)
    }

    @Test
    @Tag("IDEM-01")
    @Tag("STUD-01")
    fun `a key that is reused with another payload is rejected as reused and appends nothing`() {
        val student = StudentId.random()
        val key = IdempotencyKey.random()
        register(student, "Ada", key) shouldBe RegisterStudentResult.Registered

        register(student, "Grace", key) shouldBe RegisterStudentResult.Rejected(REUSED)

        eventsOf(DcbTag.of(Tags.STUDENT, student.toString())) shouldHaveSize 1
    }

    @Test
    @Tag("IDEM-01")
    fun `a key that is reused for another command is rejected with the result type of that command`() {
        val key = IdempotencyKey.random()
        register(StudentId.random(), "Ada", key) shouldBe RegisterStudentResult.Registered
        val course = CourseId.random()

        create(course, key = key) shouldBe CreateCourseResult.Rejected(REUSED)

        eventsOf(DcbTag.of(Tags.COURSE, course.toString())).shouldBeEmpty()
    }

    @Test
    @Tag("IDEM-01")
    @Tag("STUD-01")
    fun `the same payload with a new key is decided on its own and is a business rejection`() {
        val student = StudentId.random()
        register(student, "Ada") shouldBe RegisterStudentResult.Registered

        register(student, "Ada") shouldBe
            RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)

        eventsOf(DcbTag.of(Tags.STUDENT, student.toString())) shouldHaveSize 1
    }

    @Test
    @Tag("IDEM-01")
    @Tag("IDEM-02")
    fun `a create command with a client generated ID is a rejection and never a second entity with a new key`() {
        val course = CourseId.random()
        create(course) shouldBe CreateCourseResult.Created

        create(course) shouldBe CreateCourseResult.Rejected(CreateCourseRejection.COURSE_ALREADY_EXISTS)

        eventsOf(DcbTag.of(Tags.COURSE, course.toString())) shouldHaveSize 1
    }

    @Test
    @Tag("IDEM-01")
    fun `a command without a key fails as a technical error and appends nothing`() {
        val student = StudentId.random()

        val failure = sendWith(RegisterStudent(student, StudentName.of("Ada")), Metadata.emptyInstance())

        causes(failure).filterIsInstance<IllegalArgumentException>().shouldHaveSize(1)
        eventsOf(DcbTag.of(Tags.STUDENT, student.toString())).shouldBeEmpty()
    }

    @Test
    @Tag("IDEM-01")
    fun `a key that is not the canonical lower case text fails as a technical error and appends nothing`() {
        val student = StudentId.random()
        val upperCase = IdempotencyKey.random().toString().uppercase()

        val failure =
            sendWith(
                RegisterStudent(student, StudentName.of("Ada")),
                Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, upperCase),
            )

        causes(failure).filterIsInstance<IllegalArgumentException>().shouldHaveSize(1)
        eventsOf(DcbTag.of(Tags.STUDENT, student.toString())).shouldBeEmpty()
    }

    @Test
    @Tag("IDEM-01")
    fun `every event of a command holds the key as a tag and the key and the fingerprint as metadata`() {
        val student = StudentId.random()
        val key = IdempotencyKey.random()
        register(student, "Ada", key) shouldBe RegisterStudentResult.Registered

        val event = eventsOf(DcbTag.of(Tags.IDEMPOTENCY, key.toString())).single()

        event.metadata()[MetadataKeys.IDEMPOTENCY_KEY] shouldBe key.toString()
        event.metadata()[MetadataKeys.COMMAND_FINGERPRINT].orEmpty() shouldMatch FINGERPRINT_FORMAT
    }

    private fun register(
        student: StudentId,
        name: String = "Ada Lovelace",
        key: IdempotencyKey = IdempotencyKey.random(),
    ) = application.send(RegisterStudent(student, StudentName.of(name)), RegisterStudentResult::class.java, key)

    private fun create(
        course: CourseId,
        name: String = "Event Modeling ${course.uuid}",
        key: IdempotencyKey = IdempotencyKey.random(),
    ) =
        application.send(
            CreateCourse(course, CourseName.of(name), Capacity(CAPACITY)),
            CreateCourseResult::class.java,
            key,
        )

    private fun subscribe(course: CourseId, student: StudentId, key: IdempotencyKey) =
        application.send(SubscribeStudent(course, student), SubscribeStudentResult::class.java, key)

    private fun unsubscribe(course: CourseId, student: StudentId) =
        application.send(UnsubscribeStudent(course, student), UnsubscribeStudentResult::class.java)

    /** Sends [command] with exactly [metadata] and returns the failure the command ended with. */
    private fun sendWith(command: Any, metadata: Metadata): Throwable =
        runCatching {
            application.commandGateway
                .send(command, metadata)
                .resultAs(Any::class.java)
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        }
            .exceptionOrNull() ?: error("The command was expected to fail, but it succeeded")

    /** The failure and every cause behind it, outermost first. */
    private fun causes(failure: Throwable): List<Throwable> = generateSequence(failure) { it.cause }.toList()

    /** The events that match all of [tags], in the order they were appended. */
    private fun eventsOf(vararg tags: DcbTag): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult { context ->
                application.eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(EventCriteria.havingTags(*tags)))
                    .reduce(emptyList<EventMessage>()) { events, entry -> events.orEmpty() + entry.message() }
                    .thenApply { events -> events.orEmpty() }
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private companion object {
        const val CAPACITY = 5
        const val TIMEOUT_SECONDS = 30L
        const val STUDENT_SUBSCRIBED = "courses.StudentSubscribed"
        const val STUDENT_UNSUBSCRIBED = "courses.StudentUnsubscribed"
        val FINGERPRINT_FORMAT = Regex("^courses\\.[A-Za-z]+#sha-256:[0-9a-f]{64}$")
        val REUSED = IdempotencyRejection.IDEMPOTENCY_KEY_REUSED
    }
}
