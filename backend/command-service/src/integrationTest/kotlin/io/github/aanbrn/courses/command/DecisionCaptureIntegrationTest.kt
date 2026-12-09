// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecord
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
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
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
import org.axonframework.eventsourcing.eventstore.SourcingCondition
import org.axonframework.eventsourcing.eventstore.TerminalEventMessage
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag as AxonTag
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * The permanent safeguard of the decision-record capture (D-13) and the proof of course-name uniqueness under real
 * concurrency (COURSE-02): on Axon Server, every command attempt is recorded with its criteria, marker, events and
 * outcome, conflicting appends are retried transparently, and one normalised name still yields exactly one course.
 *
 * The capture decorates Axon's `@Internal` `EventStorageEngine`, which Axon may change in any release. This test runs
 * in the integration job on every Renovate pull request, so an Axon update that breaks what the decorator relies on,
 * such as where the conflict surfaces or what it wraps, fails here and not in production.
 *
 * Twelve `CreateCourse` commands with one name and twelve different course IDs are dispatched from twelve threads,
 * because a single dispatching thread serialises the commands in memory and produces no conflict at all. An
 * `AppendBarrier` holds the first append attempt of each command back until all twelve have sourced and decided, so
 * every one of them decides that the name is free and the first round conflicts for certain (D-32). The retries that
 * follow run unhindered and see the winner's event. Every run uses a name of its own, because the store is never
 * purged.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DecisionCaptureIntegrationTest {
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
    @Tag("COURSE-02")
    fun `concurrent creations of one name conflict, are retried and end with exactly one course`() {
        val name = uniqueName()

        val results = createConcurrently(name)

        results.count { it == CreateCourseResult.Created } shouldBe 1
        results.count { it == TAKEN } shouldBe CONTENDERS - 1
        recorder.committed() shouldHaveSize 1
        recorder.records.none { it.outcome is DecisionRecord.Outcome.Failed } shouldBe true
        val winner = recorder.committed().single().appendedEvents.single().tags.single { it.key == Tags.COURSE }.value
        recorder.conflicts().isNotEmpty() shouldBe true
        recorder.conflicts().forEach { conflict ->
            (val type, val payload) =
                checkNotNull(conflict.outcome.shouldBeInstanceOf<DecisionRecord.Outcome.Conflict>().conflictingEvent)
            type shouldBe COURSE_CREATED_TYPE
            payload.orEmpty() shouldContain winner
        }
        recorder.records
            .filter { it.attempt > 1 }
            .forEach { (val commandId, val attempt) ->
                recorder.ofCommand(commandId.orEmpty()).any { (val earlierAttempt = attempt, val outcome) ->
                    earlierAttempt == attempt - 1 && outcome is DecisionRecord.Outcome.Conflict
                } shouldBe true
            }
        storedCourseCreations(name) shouldHaveSize 1
    }

    @Test
    fun `a committed attempt records what it saw, what it asked the store and what it appended`() {
        val name = uniqueName()

        createConcurrently(name)

        with(recorder.committed().single()) {
            commandType shouldBe CREATE_COURSE_TYPE
            sourcedEvents shouldHaveSize 0
            val sourced = sourcingCriteria.joinToString()
            sourced shouldContain Tags.COURSE_NAME
            sourced shouldContain CourseName.of(name).normalized
            appendCriteria.orEmpty() shouldContain CourseName.of(name).normalized
            consistencyMarker.orEmpty().shouldNotBeBlank()
            recorder.shouldHaveAppended(
                COURSE_CREATED_TYPE,
                Tags.COURSE to appendedEvents.single().tags.single { it.key == Tags.COURSE }.value,
                Tags.COURSE_NAME to CourseName.of(name).normalized,
            )
            outcome
                .shouldBeInstanceOf<DecisionRecord.Outcome.Committed>()
                .markerAfterCommit
                .orEmpty()
                .shouldNotBeBlank()
        }
    }

    /**
     * Creates [CONTENDERS] courses with different IDs and the one [name] from [CONTENDERS] threads and returns their
     * results. Every call holds back its own first round at a new barrier, so the tests do not depend on their order,
     * and starts from an empty record list.
     */
    private fun createConcurrently(name: String): List<CreateCourseResult> {
        recorder.clear()
        barrier.set(ArrivalBarrier(CONTENDERS))
        return List(CONTENDERS) { create(CourseId.random(), name) }.map { it.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }
    }

    private fun create(course: CourseId, name: String): CompletableFuture<CreateCourseResult> =
        CompletableFuture.supplyAsync(
            {
                application.send(
                    CreateCourse(course, CourseName.of(name), Capacity(CAPACITY)),
                    CreateCourseResult::class.java,
                )
            },
            pool,
        )

    /** The `CourseCreated` events stored under the normalised [name], read in a new unit of work. */
    private fun storedCourseCreations(name: String): List<EventMessage> =
        application.unitOfWorkFactory
            .create()
            .executeWithResult<List<EventMessage>> { context ->
                application.eventStore
                    .transaction(context)
                    .source(
                        SourcingCondition.conditionFor(
                            EventCriteria.havingTags(AxonTag.of(Tags.COURSE_NAME, CourseName.of(name).normalized)),
                        ),
                    )
                    .reduce<List<EventMessage>>(emptyList()) { events, entry -> events.orEmpty() + entry.message() }
                    .thenApply { it.orEmpty() }
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .filter { it !is TerminalEventMessage }

    /** A name no earlier run used, because the store is never purged and a taken name would reject the winner. */
    private fun uniqueName(): String = "Event Modeling ${CourseId.random()}"

    private companion object {
        const val CONTENDERS = 12
        const val CAPACITY = 5
        const val TIMEOUT_SECONDS = 60L
        const val COURSE_CREATED_TYPE = "courses.CourseCreated#1"
        const val CREATE_COURSE_TYPE = "courses.CreateCourse"
        val TAKEN = CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)
    }
}
