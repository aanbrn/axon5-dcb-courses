// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice

import io.github.aanbrn.courses.command.slice.createcourse.NewCourseKeyResolver
import io.github.aanbrn.courses.command.slice.subscribestudent.SubscriptionKeyResolver
import io.github.aanbrn.courses.command.slice.unsubscribestudent.EnrolmentKeyResolver
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.EmptyApplicationContext
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.unitofwork.SimpleUnitOfWorkFactory
import org.axonframework.modelling.EntityIdResolutionException
import org.axonframework.modelling.EntityIdResolver
import org.junit.jupiter.api.Test

/**
 * The entity ID resolvers of the three slices that resolve an ID from the command: each reads the ID from a command of
 * its own type and refuses a message of any other type, naming what it found, so that a command routed to the wrong
 * slice fails loudly instead of loading the wrong entity.
 */
class EntityIdResolversTest {
    private val course = TestIds.courseId(1)
    private val student = TestIds.studentId(2)

    @Test
    fun `the key of a course creation is its ID and its normalised name`() {
        val command = CreateCourse(course, CourseName.of("Event  Modeling"), Capacity(10))

        (val courseId, val normalizedName) = resolve(NewCourseKeyResolver(), command)

        courseId shouldBe course
        normalizedName shouldBe command.name.normalized
    }

    @Test
    fun `the key of a subscription is its course and its student`() {
        (val courseId, val studentId) = resolve(SubscriptionKeyResolver(), SubscribeStudent(course, student))

        courseId shouldBe course
        studentId shouldBe student
    }

    @Test
    fun `the key of an unsubscription is its course and its student`() {
        (val courseId, val studentId) = resolve(EnrolmentKeyResolver(), UnsubscribeStudent(course, student))

        courseId shouldBe course
        studentId shouldBe student
    }

    @Test
    fun `the course creation resolver refuses another payload and names it`() {
        val failure = shouldThrow<EntityIdResolutionException> { resolve(NewCourseKeyResolver(), "a plain string") }

        failure.message.orEmpty() shouldContain "CreateCourse"
        failure.message.orEmpty() shouldContain "java.lang.String"
    }

    @Test
    fun `the subscription resolver refuses another payload and names it`() {
        val failure = shouldThrow<EntityIdResolutionException> { resolve(SubscriptionKeyResolver(), "a plain string") }

        failure.message.orEmpty() shouldContain "SubscribeStudent"
        failure.message.orEmpty() shouldContain "java.lang.String"
    }

    @Test
    fun `the unsubscription resolver refuses another payload and names it`() {
        val failure = shouldThrow<EntityIdResolutionException> { resolve(EnrolmentKeyResolver(), "a plain string") }

        failure.message.orEmpty() shouldContain "UnsubscribeStudent"
        failure.message.orEmpty() shouldContain "java.lang.String"
    }

    /**
     * Resolves the ID of a command message that carries [payload], in a unit of work, the way the entity module does. A
     * refusal is thrown as it is, not wrapped by the future of the unit of work.
     */
    private fun <I : Any> resolve(resolver: EntityIdResolver<I>, payload: Any): I {
        val message: Message = GenericCommandMessage(MessageType(payload::class.java), payload)
        return SimpleUnitOfWorkFactory(EmptyApplicationContext.INSTANCE)
            .create()
            .executeWithResult { context ->
                CompletableFuture.completedFuture(runCatching { resolver.resolve(message, context) })
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .getOrThrow()
    }

    private companion object {
        const val TIMEOUT_SECONDS = 10L
    }
}
