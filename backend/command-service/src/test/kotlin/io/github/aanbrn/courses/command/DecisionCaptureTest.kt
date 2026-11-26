// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecord
import io.github.aanbrn.courses.command.capture.DecisionRecorder
import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.command.fixtures.shouldHaveAppended
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotBeBlank
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.axonframework.common.configuration.ComponentNotFoundException
import org.axonframework.common.lifecycle.LifecycleHandlerInvocationException
import org.axonframework.eventsourcing.configuration.EventSourcingConfigurer
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.inmemory.InMemoryEventStorageEngine
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * The decision-record capture and the conflict retry over an in-memory event store, with no container, proven on the
 * real create-course decision: what a single attempt records, what a conflict records, how the loser is retried, and
 * that capture never changes the outcome of a decision.
 *
 * Contention is made certain by an `AppendBarrier` that holds the first append attempt of each command until every
 * contender has decided, so the conflict is a certainty and not a matter of timing (D-32). The same capture is proven
 * on Axon Server by `DecisionCaptureIntegrationTest`. The in-memory engine rejects a conflicting append in
 * `appendEvents`, where Axon Server rejects it in `commit()`, so this test covers the other of the two diagnosis paths.
 */
class DecisionCaptureTest {
    private val recorder = CollectingDecisionRecorder()
    private val barrier = AtomicReference<ArrivalBarrier?>()
    private lateinit var application: CommandServiceTestApplication
    private lateinit var pool: ExecutorService

    @BeforeEach
    fun startApplication() {
        application = CommandServiceTestApplication.inMemory(recorder, appendBarrier = { barrier.get() })
        pool = Executors.newFixedThreadPool(CONTENDERS)
    }

    @AfterEach
    fun stopApplication() {
        pool.shutdownNow()
        application.close()
    }

    @Test
    fun `a course creation is recorded as committed with what it saw and appended`() {
        val course = CourseId.random()

        create(course, NAME) shouldBe CreateCourseResult.Created

        val record = recorder.records.single()
        record.commandType shouldBe CREATE_COURSE_TYPE
        record.attempt shouldBe 1
        val sourced = record.sourcingCriteria.joinToString()
        sourced shouldContain course.toString()
        sourced shouldContain NORMALIZED_NAME
        record.sourcedEvents.shouldHaveSize(0)
        record.appendCriteria.orEmpty() shouldContain course.toString()
        record.consistencyMarker.orEmpty().shouldNotBeBlank()
        recorder.shouldHaveAppended(
            COURSE_CREATED_TYPE,
            Tags.COURSE to course.toString(),
            Tags.COURSE_NAME to NORMALIZED_NAME,
        )
        record.outcome
            .shouldBeInstanceOf<DecisionRecord.Outcome.Committed>()
            .markerAfterCommit
            .orEmpty()
            .shouldNotBeBlank()
    }

    @Test
    fun `a creation with a taken name is recorded as nothing appended, with the one event it saw`() {
        create(CourseId.random(), NAME) shouldBe CreateCourseResult.Created
        recorder.clear()

        create(CourseId.random(), NAME) shouldBe CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)

        val record = recorder.records.single()
        record.outcome shouldBe DecisionRecord.Outcome.NothingAppended
        record.sourcedEvents.map { it.type } shouldBe listOf(COURSE_CREATED_TYPE)
        record.appendedEvents shouldHaveSize 0
        record.consistencyMarker shouldBe null
    }

    @Test
    fun `two interleaved creations of one name record one commit and one conflict that names the winner's event`() {
        val results = createConcurrently(NAME)

        results.count { it == CreateCourseResult.Created } shouldBe 1
        results.count { it == TAKEN } shouldBe 1
        val winner = recorder.committed().single()
        val loser = recorder.conflicts().single()
        val conflictingEvent =
            checkNotNull(loser.outcome.shouldBeInstanceOf<DecisionRecord.Outcome.Conflict>().conflictingEvent)
        conflictingEvent.type shouldBe COURSE_CREATED_TYPE
        conflictingEvent.payload.orEmpty() shouldContain
            winner.appendedEvents.single().tags.single { it.key == Tags.COURSE }.value
    }

    @Test
    fun `a conflict is re-raised unchanged, so the loser is retried and ends with the typed rejection`() {
        val results = createConcurrently(NAME)

        results.count { it == TAKEN } shouldBe 1
        // The record is a Conflict only because the unit of work failed with the store's own rejection: capture
        // diagnosed the failure and passed it on. The retry decorator retries a command on exactly that failure, so the
        // second attempt of the same command exists only if the conflict was re-raised unchanged.
        val loser = recorder.conflicts().single()
        val retry = recorder.ofCommand(loser.commandId.orEmpty()).single { it.attempt == 2 }
        retry.outcome shouldBe DecisionRecord.Outcome.NothingAppended
        retry.sourcedEvents.map { it.type } shouldBe listOf(COURSE_CREATED_TYPE)
    }

    @Test
    fun `a recorder that throws does not change the outcome of the decision`() {
        application.close()
        application = CommandServiceTestApplication.inMemory(recorder = { error("recorder is broken") })

        create(CourseId.random(), NAME) shouldBe CreateCourseResult.Created
    }

    @Test
    fun `an application without a decision recorder does not start, so capture is never silently off`() {
        val configurer =
            EventSourcingConfigurer.create().componentRegistry { registry ->
                registry.registerEnhancer(CommandServiceConfigurationEnhancer())
                registry.registerComponent(EventStorageEngine::class.java) { InMemoryEventStorageEngine() }
            }

        val failure = shouldThrow<LifecycleHandlerInvocationException> { configurer.start() }

        generateSequence<Throwable>(failure) { it.cause }
            .filterIsInstance<ComponentNotFoundException>()
            .single()
            .message
            .orEmpty() shouldContain DecisionRecorder::class.java.name
    }

    /**
     * Creates [CONTENDERS] courses with different IDs and the one [name], each from a thread of its own, with the first
     * append attempt of each held at a new barrier until all of them have decided. The records of the run are cleared
     * first, so a test sees only the contention.
     */
    private fun createConcurrently(name: String): List<CreateCourseResult> {
        recorder.clear()
        barrier.set(ArrivalBarrier(CONTENDERS))
        return List(CONTENDERS) { CompletableFuture.supplyAsync({ create(CourseId.random(), name) }, pool) }
            .map { it.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }
    }

    private fun create(course: CourseId, name: String): CreateCourseResult =
        application.send(CreateCourse(course, CourseName.of(name), Capacity(CAPACITY)), CreateCourseResult::class.java)

    private companion object {
        const val CONTENDERS = 2
        const val CAPACITY = 5
        const val TIMEOUT_SECONDS = 30L
        const val NAME = "Event Modeling"
        const val NORMALIZED_NAME = "event modeling"
        const val CREATE_COURSE_TYPE = "courses.CreateCourse"
        const val COURSE_CREATED_TYPE = "courses.CourseCreated#1"
        val TAKEN = CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)
    }
}
