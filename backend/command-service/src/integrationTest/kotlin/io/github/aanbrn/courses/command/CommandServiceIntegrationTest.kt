// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.capture.DecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceFixture
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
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
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.shouldBeUuidV7
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch
import java.time.Duration
import java.util.concurrent.TimeUnit
import org.awaitility.Awaitility.await
import org.axonframework.common.configuration.ConfigurationEnhancer
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.messaging.commandhandling.gateway.CommandGateway
import org.axonframework.messaging.core.conversion.MessageConverter
import org.axonframework.messaging.core.unitofwork.UnitOfWorkFactory
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag as DcbTag
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource

/**
 * The Spring Boot command service decides every Phase 3 command on a real Axon Server (SC1, SC4): the context is the
 * production one, discovered by Spring from [CommandServiceApplication], and only the address of the shared Axon Server
 * container is set.
 *
 * It is the integration-level counterpart of `CommandServiceComponentTest`, which proves the same wiring over an
 * in-memory store. What only a real store can show is checked here: the events that a command appended are read back
 * from Axon Server with the tags they are indexed by and with the metadata they carry, and a `DecisionRecorded` event
 * is in the journal for every command, the rejected one included. The store does not return the tags of a sourced
 * event, so a tag is proven by sourcing with it: the event appears under a criterion only when it is indexed by every
 * tag of the criterion.
 *
 * A [CollectingDecisionRecorder] sees the same records as the journal does, through a decorator of the recorder of the
 * application, and tells which command produced which record. Every test runs the flow with fresh IDs and keys, and the
 * store is never purged, so the tests do not see each other's events (D-16).
 *
 * One test proves where the identifiers come from: every identifier that Axon generated for the flow, that is the
 * stored events, the command identifiers and the `DecisionRecorded` events, is a UUIDv7 from the one generator of the
 * kernel (ADR-0025).
 *
 * The context is closed after the class. Spring caches a test context for the life of the JVM, and a live context stays
 * connected to the shared Axon Server with its command handlers registered, so Axon Server would keep routing the
 * commands of every later class to this application, whose recorder those classes do not see.
 */
@SpringBootTest(
    classes = [CommandServiceApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Import(CommandServiceIntegrationTest.Recording::class)
class CommandServiceIntegrationTest
@Autowired
constructor(
    private val commandGateway: CommandGateway,
    private val eventStore: EventStore,
    private val unitOfWorkFactory: UnitOfWorkFactory,
    private val messageConverter: MessageConverter,
    private val recorder: CollectingDecisionRecorder,
) {

    @Test
    @Tag("SUBS-01")
    @Tag("SUBS-06")
    fun `the four commands answer with typed results, and unsubscribing twice is rejected as not subscribed`() {
        val flow = runFlow()

        flow.results shouldBe
            Results(
                registered = RegisterStudentResult.Registered,
                created = CreateCourseResult.Created,
                subscribed = SubscribeStudentResult.Subscribed,
                unsubscribed = UnsubscribeStudentResult.Unsubscribed,
                unsubscribedAgain = UnsubscribeStudentResult.Rejected(UnsubscribeStudentRejection.NOT_SUBSCRIBED),
            )
    }

    @Test
    fun `every appended event carries its domain tags, the idempotency tag and the four metadata entries`() {
        val flow = runFlow()

        listOf(
                Expected(
                    "StudentRegistered",
                    flow.keys.register,
                    "courses.RegisterStudent",
                    DcbTag.of(Tags.STUDENT, flow.student.toString()),
                ),
                Expected(
                    "CourseCreated",
                    flow.keys.create,
                    "courses.CreateCourse",
                    DcbTag.of(Tags.COURSE, flow.course.toString()),
                    DcbTag.of(Tags.COURSE_NAME, CourseName.of(flow.courseName).normalized),
                ),
                Expected(
                    "StudentSubscribed",
                    flow.keys.subscribe,
                    "courses.SubscribeStudent",
                    DcbTag.of(Tags.COURSE, flow.course.toString()),
                    DcbTag.of(Tags.STUDENT, flow.student.toString()),
                ),
                Expected(
                    "StudentUnsubscribed",
                    flow.keys.unsubscribe,
                    "courses.UnsubscribeStudent",
                    DcbTag.of(Tags.COURSE, flow.course.toString()),
                    DcbTag.of(Tags.STUDENT, flow.student.toString()),
                ),
            )
            .forEach { expected ->
                val events = eventsOf(EventCriteria.havingTags(DcbTag.of(Tags.IDEMPOTENCY, expected.key.toString())))
                events shouldHaveSize 1
                val event = events.single()
                event.type().qualifiedName().localName() shouldBe expected.eventName
                expected.tags.forEach { tag ->
                    eventsOf(EventCriteria.havingTags(tag, DcbTag.of(Tags.IDEMPOTENCY, expected.key.toString()))).map {
                        it.identifier()
                    } shouldBe listOf(event.identifier())
                }
                val metadata = event.metadata()
                metadata[MetadataKeys.IDEMPOTENCY_KEY] shouldBe expected.key.toString()
                metadata[MetadataKeys.ATTEMPT] shouldBe "1"
                metadata[MetadataKeys.COMMAND_FINGERPRINT].orEmpty() shouldMatch FINGERPRINT_FORMAT
                (val commandType, val attempt, val outcome, val appendedEvents) =
                    recordOfCommand(metadata[MetadataKeys.COMMAND_ID].shouldNotBeNull())
                commandType shouldBe expected.commandType
                attempt shouldBe 1
                outcome shouldBe DecisionOutcomes.COMMITTED
                appendedEvents.map { it.type.substringBefore('#').substringAfter('.') } shouldBe
                    listOf(expected.eventName)
            }
    }

    @Test
    fun `a decision record is in the journal for each of the five commands`() {
        val flow = runFlow()

        val records = flow.records.map { collected -> recordOfCommand(collected.commandId.shouldNotBeNull()) }

        records.map { it.commandType } shouldBe
            listOf(
                "courses.RegisterStudent",
                "courses.CreateCourse",
                "courses.SubscribeStudent",
                "courses.UnsubscribeStudent",
                "courses.UnsubscribeStudent",
            )
        records.map { it.outcome } shouldBe
            List(COMMITTED_COMMANDS) { DecisionOutcomes.COMMITTED } + DecisionOutcomes.NOTHING_APPENDED
        records.last().rejectionCode shouldBe "not-subscribed"
        records.last().appendMarker.shouldBeNull()
        records.last().knowledgeMarker.shouldNotBeNull()
    }

    @Test
    fun `every identifier that Axon generated for the flow is a UUIDv7, stored events, command ids and decision records`() {
        val flow = runFlow()

        val committedKeys = with(flow.keys) { listOf(register, create, subscribe, unsubscribe) }
        val events = committedKeys.flatMap { key ->
            eventsOf(EventCriteria.havingTags(DcbTag.of(Tags.IDEMPOTENCY, key.toString())))
        }
        events shouldHaveSize committedKeys.size
        events.forEach { event ->
            event.identifier().shouldBeUuidV7()
            event.metadata()[MetadataKeys.COMMAND_ID].shouldNotBeNull().shouldBeUuidV7()
        }

        val commandIds = flow.records.map { it.commandId.shouldNotBeNull() }
        commandIds shouldHaveSize COMMANDS
        commandIds.forEach { commandId ->
            commandId.shouldBeUuidV7()
            val journal = decisionEventsOf(commandId)
            journal shouldHaveSize 1
            journal.single().identifier().shouldBeUuidV7()
        }
    }

    /** Sends the five commands of the flow with fresh IDs and keys and returns what they answered and recorded. */
    private fun runFlow(): Flow {
        val student = StudentId.random()
        val course = CourseId.random()
        val courseName = "Event Modeling ${CourseId.random()}"
        val keys = Keys()
        recorder.clear()

        val registered =
            send(
                RegisterStudent(student, StudentName.of("Ada Lovelace")),
                RegisterStudentResult::class.java,
                keys.register,
            )
        val created =
            send(
                CreateCourse(course, CourseName.of(courseName), Capacity(CAPACITY)),
                CreateCourseResult::class.java,
                keys.create,
            )
        val subscribed = send(SubscribeStudent(course, student), SubscribeStudentResult::class.java, keys.subscribe)
        val unsubscribed =
            send(UnsubscribeStudent(course, student), UnsubscribeStudentResult::class.java, keys.unsubscribe)
        val unsubscribedAgain =
            send(UnsubscribeStudent(course, student), UnsubscribeStudentResult::class.java, keys.unsubscribeAgain)

        return Flow(
            student,
            course,
            courseName,
            keys,
            Results(registered, created, subscribed, unsubscribed, unsubscribedAgain),
            recorder.records,
        )
    }

    private fun <R : Any> send(command: Any, resultType: Class<R>, key: IdempotencyKey): R =
        commandGateway
            .send(command, CommandServiceFixture.keyed(key))
            .resultAs(resultType)
            .get(TIMEOUT.seconds, TimeUnit.SECONDS)

    /** Waits until the record of the command is in the journal and returns it, with its only attempt. */
    private fun recordOfCommand(commandId: String): DecisionRecorded =
        decisionEventsOf(commandId)
            .map { checkNotNull(it.payloadAs(DecisionRecorded::class.java, messageConverter)) }
            .single()

    /** Waits until the `DecisionRecorded` events of the command are in the journal and returns them. */
    private fun decisionEventsOf(commandId: String): List<EventMessage> {
        var found = emptyList<EventMessage>()
        await().atMost(TIMEOUT).until {
            found = eventsOf(EventCriteria.havingTags(DcbTag.of(Tags.DECISION, commandId)))
            found.isNotEmpty()
        }
        return found
    }

    /** Sources the events that match [criteria] in a unit of work of its own, the way a projection reads them. */
    private fun eventsOf(criteria: EventCriteria): List<EventMessage> =
        unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                eventStore
                    .transaction(context)
                    .source(SourcingCondition.conditionFor(criteria))
                    .reduce<List<EventMessage>>(emptyList()) { events, entry ->
                        val message = entry.message()
                        if (message is TerminalEventMessage) events.orEmpty() else events.orEmpty() + message
                    }
                    .thenApply { it.orEmpty() }
            }
            .get(TIMEOUT.seconds, TimeUnit.SECONDS)

    /** One key for each command of the flow. */
    private class Keys {
        val register = IdempotencyKey.random()
        val create = IdempotencyKey.random()
        val subscribe = IdempotencyKey.random()
        val unsubscribe = IdempotencyKey.random()
        val unsubscribeAgain = IdempotencyKey.random()
    }

    private data class Results(
        val registered: RegisterStudentResult,
        val created: CreateCourseResult,
        val subscribed: SubscribeStudentResult,
        val unsubscribed: UnsubscribeStudentResult,
        val unsubscribedAgain: UnsubscribeStudentResult,
    )

    private class Flow(
        val student: StudentId,
        val course: CourseId,
        val courseName: String,
        val keys: Keys,
        val results: Results,
        val records: List<DecisionRecord>,
    )

    /** What the event of one committed command must look like when it is read back from the store. */
    private class Expected(
        val eventName: String,
        val key: IdempotencyKey,
        val commandType: String,
        vararg val tags: DcbTag,
    )

    /**
     * Collects, in memory, every record that the application hands to its recorder, besides the publication to the
     * journal, so that a test knows which command produced which record.
     */
    @TestConfiguration(proxyBeanMethods = false)
    class Recording {
        @Bean fun collectingDecisionRecorder(): CollectingDecisionRecorder = CollectingDecisionRecorder()

        @Bean
        fun collectingDecisionRecorderEnhancer(collecting: CollectingDecisionRecorder): ConfigurationEnhancer =
            ConfigurationEnhancer { registry ->
                registry.registerDecorator(DecisionRecorder::class.java, 0) { _, _, journal ->
                    Both(journal, collecting)
                }
            }
    }

    /**
     * Hands every record to memory first and to the journal publisher second, and closes what it wraps.
     *
     * Memory goes first because `DecisionDraft.finish` of the capture engine catches a recorder failure only around the
     * whole call. If the publisher went first and ever failed, the test would lose its copy, although the publisher is
     * built never to throw. Memory first also collects every record before its journal event can be queued for
     * publication.
     */
    private class Both(private val journal: DecisionRecorder, private val memory: DecisionRecorder) :
        DecisionRecorder, AutoCloseable {
        override fun record(record: DecisionRecord) {
            memory.record(record)
            journal.record(record)
        }

        override fun close() {
            (journal as? AutoCloseable)?.close()
        }
    }

    /** The Axon Server address of the context and the constants of the flow. */
    companion object {
        /**
         * Points the application at the shared Axon Server of the JVM.
         *
         * @param registry the properties of the Spring context
         */
        @JvmStatic
        @DynamicPropertySource
        fun axonServer(registry: DynamicPropertyRegistry) {
            registry.add("axon.axonserver.servers") { AxonServerEnvironment.address }
        }

        private const val CAPACITY = 5
        private const val COMMITTED_COMMANDS = 4
        private const val COMMANDS = 5
        private val TIMEOUT: Duration = Duration.ofSeconds(60)
        private val FINGERPRINT_FORMAT = Regex("^courses\\.[A-Za-z]+#sha-256:[0-9a-f]{64}$")
    }
}
