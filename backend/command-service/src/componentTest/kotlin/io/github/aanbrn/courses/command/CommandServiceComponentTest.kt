// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.RejectionCodeInterceptor
import io.github.aanbrn.courses.command.fixtures.CommandServiceFixture
import io.github.aanbrn.courses.command.idempotency.IdempotencyInterceptor
import io.github.aanbrn.courses.command.idempotency.IdempotencyTagResolver
import io.github.aanbrn.courses.command.retry.ConflictRetryProperties
import io.github.aanbrn.courses.command.slice.eventName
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
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentRejection
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentResult
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionOutcomes
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.shouldBeUuidV7
import io.kotest.matchers.collections.shouldContain as shouldContainElement
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldNotContain
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.TimeUnit
import org.awaitility.Awaitility.await
import org.axonframework.common.IdentifierFactory
import org.axonframework.common.configuration.AxonConfiguration
import org.axonframework.common.configuration.ConfigurationEnhancer
import org.axonframework.common.infra.DescribableComponent
import org.axonframework.common.infra.FilesystemStyleComponentDescriptor
import org.axonframework.conversion.GeneralConverter
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TagResolver
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.eventsourcing.eventstore.inmemory.InMemoryEventStorageEngine
import org.axonframework.messaging.commandhandling.CommandBus
import org.axonframework.messaging.commandhandling.gateway.CommandGateway
import org.axonframework.messaging.core.conversion.MessageConverter
import org.axonframework.messaging.core.interception.HandlerInterceptorRegistry
import org.axonframework.messaging.core.unitofwork.UnitOfWorkFactory
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag as EventTag
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import

/**
 * The Spring Boot wiring of the command service, proven without Axon Server or PostgreSQL (D-30): the context starts
 * with Axon Server switched off and the events in memory, the slices are discovered by their stereotypes, and commands
 * dispatched through the Spring-wired [CommandGateway] come back as typed sealed results. All four command slices are
 * dispatched here, so the stereotype discovery of the service and `registerCommandSlices` of the test fixture are
 * proven to agree for every slice: a second send of subscribe and of unsubscribe is rejected only when the Spring path
 * sources the earlier events by the same criteria and tags as the fixture.
 *
 * The rule tests carry the requirement tags, because they prove the rule through the entry point of the service. The
 * remaining tests prove the infrastructure of the service and carry no requirement tag (D-31): the published decision
 * records, the TypeID payloads, the identifier factory, the production decorators, the single converter and the
 * health-only HTTP surface. Every test registers fresh IDs and names, so the tests do not see each other's events.
 */
@SpringBootTest(
    classes = [CommandServiceApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["axon.axonserver.enabled=false"],
)
@Import(CommandServiceComponentTest.InMemoryStore::class)
class CommandServiceComponentTest
@Autowired
constructor(
    private val commandGateway: CommandGateway,
    private val applicationContext: ApplicationContext,
    private val axonConfiguration: AxonConfiguration,
    private val eventStore: EventStore,
    private val unitOfWorkFactory: UnitOfWorkFactory,
    private val messageConverter: MessageConverter,
) {

    @Test
    @Tag("STUD-01")
    fun `registering a student succeeds once and then rejects the same student as already registered`() {
        val student = StudentId.random()

        register(student) shouldBe RegisterStudentResult.Registered
        register(student) shouldBe RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)
    }

    @Test
    @Tag("SUBS-01")
    @Tag("SUBS-02")
    fun `subscribing a registered student succeeds once and then rejects the student as already subscribed`() {
        val student = StudentId.random()
        val course = CourseId.random()
        register(student) shouldBe RegisterStudentResult.Registered
        create("Subscription Modeling $course", course) shouldBe CreateCourseResult.Created

        subscribe(course, student) shouldBe SubscribeStudentResult.Subscribed
        subscribe(course, student) shouldBe
            SubscribeStudentResult.Rejected(SubscribeStudentRejection.ALREADY_SUBSCRIBED)
    }

    @Test
    @Tag("SUBS-06")
    fun `unsubscribing a subscribed student succeeds once and then rejects the student as not subscribed`() {
        val student = StudentId.random()
        val course = CourseId.random()
        register(student) shouldBe RegisterStudentResult.Registered
        create("Unsubscription Modeling $course", course) shouldBe CreateCourseResult.Created
        subscribe(course, student) shouldBe SubscribeStudentResult.Subscribed

        unsubscribe(course, student) shouldBe UnsubscribeStudentResult.Unsubscribed
        unsubscribe(course, student) shouldBe
            UnsubscribeStudentResult.Rejected(UnsubscribeStudentRejection.NOT_SUBSCRIBED)
    }

    @Test
    @Tag("IDEM-01")
    fun `the command interceptors include idempotency and rejection code, and a resent registration appends once`() {
        val interceptors =
            axonConfiguration
                .getComponent(HandlerInterceptorRegistry::class.java)
                .commandInterceptors(axonConfiguration, CommandBus::class.java, null)
                .map { it.javaClass.name }
        interceptors shouldContainElement IdempotencyInterceptor::class.java.name
        interceptors shouldContainElement RejectionCodeInterceptor::class.java.name
        interceptors.indexOf(RejectionCodeInterceptor::class.java.name) shouldBe
            interceptors.indexOf(IdempotencyInterceptor::class.java.name) - 1
        val student = StudentId.random()
        val key = IdempotencyKey.random()

        register(student, key) shouldBe RegisterStudentResult.Registered
        register(student, key) shouldBe RegisterStudentResult.Registered

        eventsOf(EventTag.of(Tags.STUDENT, student.toString())) shouldHaveSize 1
    }

    @Test
    @Tag("COURSE-01")
    fun `creating a course with a name and a capacity succeeds`() {
        create("Domain Modeling ${CourseId.random()}") shouldBe CreateCourseResult.Created
    }

    @Test
    @Tag("COURSE-02")
    fun `a second course with the same normalised name is rejected as a taken name`() {
        val name = "Event Modeling ${CourseId.random()}"
        create(name) shouldBe CreateCourseResult.Created

        create(name.uppercase()) shouldBe CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)
    }

    @Test
    fun `a command leaves a committed decision record in the store under its decision tag`() {
        val student = StudentId.random()
        register(student) shouldBe RegisterStudentResult.Registered

        val commandId = awaitRecordOf(student).commandId
        val records = eventsOf(EventTag.of(Tags.DECISION, commandId)).map(::decisionRecordedOf)

        records shouldHaveSize 1
        records.single().outcome shouldBe DecisionOutcomes.COMMITTED
        records.single().commandType shouldBe "courses.RegisterStudent"
    }

    @Test
    fun `the stored registration holds the TypeID of the student and no raw UUID`() {
        val student = StudentId.random()
        register(student) shouldBe RegisterStudentResult.Registered

        val stored = eventsOf(EventTag.of(Tags.STUDENT, student.toString())).single()
        val text = String(checkNotNull(stored.payloadAs(ByteArray::class.java, messageConverter)), Charsets.UTF_8)

        text shouldContain student.toString()
        text shouldMatch Regex(""".*student_[0-9a-hjkmnp-tv-z]{26}.*""")
        text shouldNotContain student.uuid.toString()
    }

    @Test
    fun `the identifier factory of the service is the project factory, and a registration's identifiers are UUIDv7`() {
        IdentifierFactory.getInstance().javaClass shouldBe UuidGeneratorIdentifierFactory::class.java
        val student = StudentId.random()
        register(student) shouldBe RegisterStudentResult.Registered

        val stored = eventsOf(EventTag.of(Tags.STUDENT, student.toString())).single()
        val commandId = awaitRecordOf(student).commandId
        val journal = eventsOf(EventTag.of(Tags.DECISION, commandId)).single()

        stored.identifier().shouldBeUuidV7()
        commandId.shouldBeUuidV7()
        journal.identifier().shouldBeUuidV7()
    }

    @Test
    fun `the Axon configuration holds the production tag resolver, capture engine and retrying command bus`() {
        axonConfiguration.getComponent(TagResolver::class.java).javaClass shouldBe IdempotencyTagResolver::class.java
        val engine = describe(axonConfiguration.getComponent(EventStorageEngine::class.java))
        engine shouldContain "DecisionCaptureEngine"
        engine shouldContain "DecisionRecordPublisher"
        describe(axonConfiguration.getComponent(CommandBus::class.java)) shouldContain "ConflictRetryingCommandBus"
    }

    @Test
    fun `exactly one general converter serves Axon`() {
        applicationContext.getBeansOfType(GeneralConverter::class.java).keys shouldHaveSize 1
        axonConfiguration.getComponents(GeneralConverter::class.java).keys shouldHaveSize 1
    }

    @Test
    fun `the health endpoints answer and no other actuator endpoint is exposed`() {
        HttpClient.newHttpClient().use { http ->
            val health = http.get("/actuator/health")
            health.statusCode() shouldBe HTTP_OK
            health.body() shouldContain """"status":"UP""""
            http.get("/actuator/health/readiness").statusCode() shouldBe HTTP_OK
            http.get("/actuator/health/liveness").statusCode() shouldBe HTTP_OK
            http.get("/actuator/env").statusCode() shouldBe HTTP_NOT_FOUND
        }
    }

    @Test
    fun `the retry properties bind from courses command retry and reach the enhancer bean`() {
        ApplicationContextRunner()
            .withUserConfiguration(CommandServiceConfiguration::class.java)
            .withPropertyValues("courses.command.retry.max-retries=$BOUND_MAX_RETRIES")
            .run { context ->
                context.getBean(ConflictRetryProperties::class.java).maxRetries shouldBe BOUND_MAX_RETRIES
                context.getBeansOfType(CommandServiceConfigurationEnhancer::class.java).keys shouldHaveSize 1
            }
    }

    /**
     * Sends a GET request for [path] to the local server of the test, and fails if it takes longer than [HTTP_TIMEOUT].
     */
    private fun HttpClient.get(path: String): HttpResponse<String> {
        val port = applicationContext.environment.getProperty("local.server.port")
        return send(
            HttpRequest.newBuilder(URI.create("http://localhost:$port$path")).timeout(HTTP_TIMEOUT).GET().build(),
            HttpResponse.BodyHandlers.ofString(),
        )
    }

    /**
     * Waits until the decision record of the registration of [student] is in the store and returns it.
     *
     * @throws IllegalStateException with the command IDs of the records, when more than one record mentions [student]
     */
    private fun awaitRecordOf(student: StudentId): DecisionRecorded {
        var matches = emptyList<DecisionRecorded>()
        await().atMost(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS).until {
            matches =
                eventsOf(EventCriteria.havingAnyTag().andBeingOneOfTypes(eventName<DecisionRecorded>()))
                    .map(::decisionRecordedOf)
                    .filter { record ->
                        record.appendedEvents.any { event ->
                            event.tags.any { (val key, val value) ->
                                key == Tags.STUDENT && value == student.toString()
                            }
                        }
                    }
            matches.isNotEmpty()
        }
        check(matches.size <= 1) {
            "Duplicate decision records for the registration of $student: ${matches.map { it.commandId }}"
        }
        return matches.single()
    }

    private fun decisionRecordedOf(event: EventMessage): DecisionRecorded =
        checkNotNull(event.payloadAs(DecisionRecorded::class.java, messageConverter))

    private fun eventsOf(tag: EventTag): List<EventMessage> = eventsOf(EventCriteria.havingTags(tag))

    /** Sources the events that match [criteria] in a unit of work of its own, the way a projection reads them. */
    private fun eventsOf(criteria: EventCriteria): List<EventMessage> =
        unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(criteria))
                    .reduce(emptyList<EventMessage>()) { events, entry ->
                        val message = entry.message()
                        if (message is TerminalEventMessage) events.orEmpty() else events.orEmpty() + message
                    }
                    .thenApply { events -> events.orEmpty() }
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    /** The type of [component] and its description, which names what it wraps and what it reports to. */
    private fun describe(component: DescribableComponent): String =
        component.javaClass.name + FilesystemStyleComponentDescriptor().also { component.describeTo(it) }.describe()

    private fun register(student: StudentId, key: IdempotencyKey = IdempotencyKey.random()): RegisterStudentResult =
        send(RegisterStudent(student, StudentName.of("Ada Lovelace")), RegisterStudentResult::class.java, key)

    private fun create(name: String, course: CourseId = CourseId.random()): CreateCourseResult =
        send(CreateCourse(course, CourseName.of(name), Capacity(CAPACITY)), CreateCourseResult::class.java)

    private fun subscribe(course: CourseId, student: StudentId): SubscribeStudentResult =
        send(SubscribeStudent(course, student), SubscribeStudentResult::class.java)

    private fun unsubscribe(course: CourseId, student: StudentId): UnsubscribeStudentResult =
        send(UnsubscribeStudent(course, student), UnsubscribeStudentResult::class.java)

    private fun <R : Any> send(command: Any, resultType: Class<R>, key: IdempotencyKey = IdempotencyKey.random()): R =
        commandGateway
            .send(command, CommandServiceFixture.keyed(key))
            .resultAs(resultType)
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    /** Replaces the event store that Axon Server provides in production with one in memory. */
    @TestConfiguration(proxyBeanMethods = false)
    class InMemoryStore {
        @Bean
        fun inMemoryStorageEngineEnhancer(): ConfigurationEnhancer = ConfigurationEnhancer { registry ->
            registry.registerComponent(EventStorageEngine::class.java) { InMemoryEventStorageEngine() }
        }
    }

    private companion object {
        const val CAPACITY = 10
        const val BOUND_MAX_RETRIES = 3
        const val TIMEOUT_SECONDS = 30L
        const val AWAIT_TIMEOUT_SECONDS = 10L
        const val HTTP_OK = 200
        const val HTTP_NOT_FOUND = 404
        private val HTTP_TIMEOUT: Duration = Duration.ofSeconds(10)
    }
}
