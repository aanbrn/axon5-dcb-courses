// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentResult
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * The proof that decisions on disjoint data never conflict, on a real Axon Server (TEST-01 adjacency, SUBS-01,
 * SUBS-06).
 *
 * A consistency boundary that is too wide shows up as a false conflict: a decision is retried although nothing it
 * depends on has changed. Here every decision is held at an `AppendBarrier` until all of them have decided, so each
 * would conflict with any other decision whose criteria overlap its own, and the first round is the only round there
 * is. The assertions are on the decision records and not on timing: every attempt of the run is attempt 1, and no
 * record is a conflict. Ten students subscribing to ten different courses share no tag, and an unsubscription of one
 * pair, the subscription of another pair and the creation of a third course share none either.
 *
 * Every test uses students and courses of its own, created through commands, and the store is never purged.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class NarrowBoundariesIntegrationTest {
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
        pool = Executors.newFixedThreadPool(PAIRS)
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
    @Tag("SUBS-01")
    fun `ten students subscribe to ten different courses at once and nothing conflicts`() {
        val pairs = List(PAIRS) { createCourse() to registerStudent() }
        recorder.clear()
        barrier.set(ArrivalBarrier(PAIRS))

        val results =
            pairs
                .map { [course, student] -> concurrently { send(SubscribeStudent(course, student)) } }
                .map { it.await() }

        results shouldBe List(PAIRS) { SubscribeStudentResult.Subscribed }
        recorder.shouldHaveDecidedOnceWithoutConflict(PAIRS)
    }

    @Test
    @Tag("SUBS-06")
    fun `an unsubscription, a subscription of another pair and a course creation conflict with nothing`() {
        val [subscribedCourse, subscribedStudent] = createCourse() to registerStudent()
        send(SubscribeStudent(subscribedCourse, subscribedStudent)) shouldBe SubscribeStudentResult.Subscribed
        val [otherCourse, otherStudent] = createCourse() to registerStudent()
        val newCourse = CourseId.random()
        recorder.clear()
        barrier.set(ArrivalBarrier(DISJOINT_DECISIONS))

        val unsubscription = concurrently { send(UnsubscribeStudent(subscribedCourse, subscribedStudent)) }
        val subscription = concurrently { send(SubscribeStudent(otherCourse, otherStudent)) }
        val creation = concurrently {
            send(CreateCourse(newCourse, CourseName.of("Disjoint $newCourse"), Capacity(CAPACITY)))
        }

        unsubscription.await() shouldBe UnsubscribeStudentResult.Unsubscribed
        subscription.await() shouldBe SubscribeStudentResult.Subscribed
        creation.await() shouldBe CreateCourseResult.Created
        recorder.shouldHaveDecidedOnceWithoutConflict(DISJOINT_DECISIONS)
    }

    /** Every attempt of the run is the first one, no attempt is a conflict, and [decisions] attempts committed. */
    private fun CollectingDecisionRecorder.shouldHaveDecidedOnceWithoutConflict(decisions: Int) {
        records.filter { it.attempt != 1 }.shouldBeEmpty()
        conflicts().shouldBeEmpty()
        committed() shouldHaveSize decisions
        records shouldHaveSize decisions
    }

    private fun createCourse(): CourseId {
        val course = CourseId.random()
        send(CreateCourse(course, CourseName.of("Narrow $course"), Capacity(CAPACITY))) shouldBe
            CreateCourseResult.Created
        return course
    }

    private fun registerStudent(): StudentId {
        val student = StudentId.random()
        send(RegisterStudent(student, StudentName.of("Student $student"))) shouldBe RegisterStudentResult.Registered
        return student
    }

    /** Runs [send] on a thread of the pool, so that the decisions of a test are in flight at the same time. */
    private fun <R : Any> concurrently(send: () -> R): CompletableFuture<R> = CompletableFuture.supplyAsync(send, pool)

    private fun <R : Any> CompletableFuture<R>.await(): R = get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private inline fun <reified R : Any> send(command: StateChangingCommand<R>): R =
        application.send(command, R::class.java)

    private companion object {
        const val PAIRS = 10
        const val DISJOINT_DECISIONS = 3
        const val CAPACITY = 10
        const val TIMEOUT_SECONDS = 90L
    }
}
