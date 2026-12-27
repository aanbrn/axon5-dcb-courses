// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.MessageNamespace
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.normalizeCourseName
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.axonframework.eventsourcing.eventstore.AppendCondition
import org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.EventStorageEngine.AppendTransaction
import org.axonframework.eventsourcing.eventstore.GenericTaggedEventMessage
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TaggedEventMessage
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.eventsourcing.eventstore.inmemory.InMemoryEventStorageEngine
import org.axonframework.messaging.core.MessageStream
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * The overloads of [DecisionCaptureEngine] that Axon declares as Java default methods: the `vararg` append must be
 * captured, because delegating it straight to the wrapped engine would skip capture, and the context-free source must
 * pass through without a record.
 *
 * It also pins down the diagnosis of a conflict when the store shows the conflicting event late, as Axon Server does:
 * the event is named when it becomes readable on any read the delays allow, and the original failure is re-raised
 * either way. A failure that is no conflict is recorded by its type and message, without the wrapper that a composed
 * stage adds.
 */
class DecisionCaptureEngineTest {
    private val recorder = CollectingDecisionRecorder()
    private val course = CourseId.random()
    private val delegate = InMemoryEventStorageEngine()
    private val engine = DecisionCaptureEngine(delegate, recorder, AttemptCounter())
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
    fun `an append through the vararg overload is captured with the type and tags of the event`() {
        val event = courseCreated()

        application.unitOfWorkFactory
            .create()
            .executeWithResult { context ->
                engine.appendEvents(AppendCondition.none(), context, event).thenApply {}
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        (val type, val tags) = recorder.records.single().appendedEvents.single()
        type shouldBe COURSE_CREATED_TYPE
        tags shouldBe
            setOf(
                RecordedTag(Tags.COURSE, course.toString()),
                RecordedTag(Tags.COURSE_NAME, normalizeCourseName("Event Modeling")),
            )
    }

    @Test
    fun `a source without a processing context returns the stored events and records nothing`() {
        delegate
            .appendEvents(AppendCondition.none(), null, listOf(courseCreated()))
            .thenCompose { it.commit() }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        val condition = SourcingCondition.conditionFor(EventCriteria.havingTags(Tag.of(Tags.COURSE, course.toString())))

        val sourced: CompletableFuture<Int?> =
            engine.source(condition).reduce(0) { count, entry ->
                if (entry.message() is TerminalEventMessage) count else (count ?: 0) + 1
            }

        sourced.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) shouldBe 1
        recorder.records shouldBe emptyList()
    }

    @Test
    fun `a conflict names the event that caused it when the store shows that event only on a later read`() {
        commitOutsideUnitOfWork(courseCreated())
        val lagging = DecisionCaptureEngine(LateVisibilityEngine(delegate, hiddenReads = 1), recorder, AttemptCounter())

        val failure = appendTheSameName(lagging)

        failure.causeChain().any { it is AppendEventsTransactionRejectedException } shouldBe true
        val conflict = recorder.records.single().outcome.shouldBeInstanceOf<DecisionRecord.Outcome.Conflict>()
        (val type, val payload) = checkNotNull(conflict.conflictingEvent)
        type shouldBe COURSE_CREATED_TYPE
        payload.orEmpty() shouldContain course.toString()
    }

    @Test
    fun `a conflict names the event that caused it when the event is readable only on the last read`() {
        commitOutsideUnitOfWork(courseCreated())
        val lagging = laggingEngine(hiddenReads = TWO_SHORT_DELAYS.size)

        appendTheSameName(lagging)

        val conflict = recorder.records.single().outcome.shouldBeInstanceOf<DecisionRecord.Outcome.Conflict>()
        checkNotNull(conflict.conflictingEvent).payload.orEmpty() shouldContain course.toString()
    }

    @Test
    fun `a conflict whose event is still not readable after the last read is recorded without it and re-raised`() {
        commitOutsideUnitOfWork(courseCreated())
        val lagging = laggingEngine(hiddenReads = TWO_SHORT_DELAYS.size + 1)

        val failure = appendTheSameName(lagging)

        failure.causeChain().any { it is AppendEventsTransactionRejectedException } shouldBe true
        recorder.records.single().outcome shouldBe DecisionRecord.Outcome.Conflict(null)
    }

    @Test
    fun `a failure that is no conflict is recorded with its type and its message, each in its own field`() {
        failAfterSourcing(CompletableFuture.failedFuture(IllegalStateException("store: unreachable")))

        (val failureType, val message) =
            recorder.records.single().outcome.shouldBeInstanceOf<DecisionRecord.Outcome.Failed>()
        failureType shouldBe "IllegalStateException"
        message shouldBe "store: unreachable"
    }

    @Test
    fun `a failure that arrives through a composed stage is recorded as the original failure and re-raised`() {
        val failure = IllegalStateException("store: unreachable")

        val raised = failAfterSourcing(CompletableFuture.failedFuture<Unit>(failure).thenApply {})

        recorder.records.single().outcome shouldBe
            DecisionRecord.Outcome.Failed("IllegalStateException", "store: unreachable")
        raised.cause shouldBeSameInstanceAs failure
    }

    @Test
    fun `a wrapper without a cause is recorded with its own type and message`() {
        failAfterSourcing(CompletableFuture.failedFuture(CompletionException("store: unreachable", null)))

        recorder.records.single().outcome shouldBe
            DecisionRecord.Outcome.Failed("CompletionException", "store: unreachable")
    }

    /**
     * Sources through [engine] in a unit of work that then ends with [failed], and returns the failure of the unit of
     * work.
     */
    private fun failAfterSourcing(failed: CompletableFuture<Unit>): Throwable {
        val condition = SourcingCondition.conditionFor(EventCriteria.havingTags(Tag.of(Tags.COURSE, course.toString())))
        return shouldThrow<ExecutionException> {
            application.unitOfWorkFactory
                .create()
                .executeWithResult { context ->
                    engine.source(condition, context)
                    failed
                }
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        }
    }

    /**
     * A capture engine over a [LateVisibilityEngine] that hides events from its first [hiddenReads] sources, and that
     * reads the conflicting event at most once more after each of [TWO_SHORT_DELAYS].
     */
    private fun laggingEngine(hiddenReads: Int): DecisionCaptureEngine =
        DecisionCaptureEngine(
            LateVisibilityEngine(delegate, hiddenReads),
            recorder,
            AttemptCounter(),
            conflictReadDelays = TWO_SHORT_DELAYS,
        )

    private fun commitOutsideUnitOfWork(event: TaggedEventMessage<*>) {
        delegate
            .appendEvents(AppendCondition.none(), null, listOf(event))
            .thenCompose { it.commit() }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }

    /**
     * Appends the creation of another course with the name of [course] through [engine], with a condition that has seen
     * nothing, so the store rejects it, and returns the failure of the unit of work.
     */
    private fun appendTheSameName(engine: DecisionCaptureEngine): Throwable {
        val sameName =
            AppendCondition.withCriteria(
                EventCriteria.havingTags(Tag.of(Tags.COURSE_NAME, normalizeCourseName("Event Modeling"))),
            )
        return shouldThrow<ExecutionException> {
            application.unitOfWorkFactory
                .create()
                .executeWithResult { context ->
                    engine
                        .appendEvents(sameName, context, listOf(courseCreated(CourseId.random())))
                        .thenCompose { it.commit() }
                        .thenApply {}
                }
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        }
    }

    private fun courseCreated(id: CourseId = course): TaggedEventMessage<*> =
        GenericTaggedEventMessage(
            GenericEventMessage(
                MessageType(MessageNamespace.COURSES, "CourseCreated", "1"),
                CourseCreated(id, "Event Modeling", normalizeCourseName("Event Modeling"), 10),
            ),
            setOf(
                Tag.of(Tags.COURSE, id.toString()),
                Tag.of(Tags.COURSE_NAME, normalizeCourseName("Event Modeling")),
            ),
        )

    private fun Throwable.causeChain(): Sequence<Throwable> = generateSequence(this) { it.cause }

    private companion object {
        const val TIMEOUT_SECONDS = 30L
        const val COURSE_CREATED_TYPE = "courses.CourseCreated#1"
        val TWO_SHORT_DELAYS: List<Duration> = listOf(Duration.ofMillis(1), Duration.ofMillis(1))
    }
}

/**
 * An engine that, like Axon Server, can reject an append before the events it conflicts with are readable: its first
 * [hiddenReads] sources end without an event, and every later source shows what [delegate] stores.
 *
 * On Axon Server the event that caused a rejection becomes readable at about the time its own append is acknowledged,
 * which can be after the rejection has reached the losing decision.
 *
 * Appends pass through to [delegate] unchanged.
 */
private class LateVisibilityEngine(private val delegate: EventStorageEngine, hiddenReads: Int) :
    EventStorageEngine by delegate {
    private val hidden = AtomicInteger(hiddenReads)

    override fun source(condition: SourcingCondition, context: ProcessingContext?): MessageStream<EventMessage> {
        val stream = delegate.source(condition, context)
        val hide = hidden.getAndUpdate { maxOf(it - 1, 0) } > 0
        return if (hide) stream.filter { it.message() is TerminalEventMessage } else stream
    }

    /**
     * Sources [condition] without a unit of work, hiding exactly like the two-argument overload. Kotlin delegation does
     * not forward Java default methods, so this overload is written out; a forward to [delegate] would skip the hiding.
     *
     * @param condition the condition to source events for
     * @return the stream of the two-argument overload, with `null` as the context
     */
    override fun source(condition: SourcingCondition): MessageStream<EventMessage> = source(condition, null)

    /**
     * Appends [events] through [delegate] unchanged; appends are never hidden or delayed. Kotlin delegation does not
     * forward Java default methods, so this overload is written out.
     *
     * @param condition the condition the store checks the append against
     * @param context the unit of work that appends, or `null` outside one
     * @param events the events to append, with their tags
     * @return the transaction of the delegate's `List` overload
     */
    override fun appendEvents(
        condition: AppendCondition,
        context: ProcessingContext?,
        vararg events: TaggedEventMessage<*>,
    ): CompletableFuture<AppendTransaction<*>> = delegate.appendEvents(condition, context, events.asList())
}
