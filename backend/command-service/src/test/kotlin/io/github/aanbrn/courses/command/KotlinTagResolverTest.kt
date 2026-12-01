// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.github.aanbrn.courses.contracts.kernel.normalizeCourseName
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import org.axonframework.eventsourcing.annotation.EventTag
import org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.EmptyApplicationContext
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.Metadata
import org.axonframework.messaging.core.unitofwork.SimpleUnitOfWorkFactory
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.axonframework.messaging.eventstreaming.Tag
import org.junit.jupiter.api.Tag as TestTag
import org.junit.jupiter.api.Test

class KotlinTagResolverTest {
    private val resolver = KotlinTagResolver()
    private val course = TestIds.courseId(1)
    private val student = TestIds.studentId(2)

    @Test
    fun `a subscription is tagged with the TypeIDs of its course and its student`() {
        val tags = resolver.resolve(event(StudentSubscribed(course, student)))

        tags shouldBe setOf(Tag.of(Tags.COURSE, course.toString()), Tag.of(Tags.STUDENT, student.toString()))
    }

    @Test
    fun `no tag carries the raw UUID of a value class`() {
        val tags = resolver.resolve(event(StudentSubscribed(course, student)))

        tags.forEach { it.value() shouldNotContain course.uuid.toString() }
        tags.forEach { it.value() shouldNotContain student.uuid.toString() }
    }

    @Test
    fun `Axon's own resolver tags the raw UUID, which is why the custom resolver exists`() {
        val axonTags = AnnotationBasedTagResolver().resolve(event(StudentSubscribed(course, student)))
        val ourTags = resolver.resolve(event(StudentSubscribed(course, student)))

        axonTags shouldBe
            setOf(Tag.of(Tags.COURSE, course.uuid.toString()), Tag.of(Tags.STUDENT, student.uuid.toString()))
        ourTags shouldNotBe axonTags
    }

    @Test
    fun `a course creation is tagged with its course and its normalised name`() {
        val tags =
            resolver.resolve(
                event(CourseCreated(course, "Event  Modeling", normalizeCourseName("Event  Modeling"), 10)),
            )

        tags shouldBe setOf(Tag.of(Tags.COURSE, course.toString()), Tag.of(Tags.COURSE_NAME, "event modeling"))
    }

    @Test
    fun `a payload without tag annotations has no tags`() {
        resolver.resolve(event("a plain string payload")).shouldBeEmpty()
    }

    @Test
    fun `a private tagged property is read, as Axon's own resolver reads it`() {
        val tags = resolver.resolve(event(PrivatelyTagged(course)))

        tags shouldBe setOf(Tag.of(Tags.COURSE, course.toString()))
    }

    @Test
    fun `a tagged property whose value is null yields no tag`() {
        val payload = OptionallyTagged(name = null, course = course)
        payload.name.shouldBeNull()

        resolver.resolve(event(payload)) shouldBe setOf(Tag.of(Tags.COURSE, payload.course.toString()))
    }

    @Test
    fun `a nullable value-class property that holds null yields no tag`() {
        val payload = OptionallyTagged(name = "event modeling", course = null)
        payload.course.shouldBeNull()

        resolver.resolve(event(payload)) shouldBe setOf(Tag.of(Tags.COURSE_NAME, "event modeling"))
    }

    @Test
    @TestTag("IDEM-01")
    fun `an event appended while a command with a key is handled is tagged with the key`() {
        val key = IdempotencyKey.random()
        val event = event(StudentSubscribed(course, student))

        val tags = resolveHandling(commandWith(Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, key.toString())), event)

        tags shouldBe
            setOf(
                Tag.of(Tags.COURSE, course.toString()),
                Tag.of(Tags.STUDENT, student.toString()),
                Tag.of(Tags.IDEMPOTENCY, key.toString()),
            )
    }

    @Test
    @TestTag("IDEM-01")
    fun `an event published without a unit of work is tagged from its payload only`() {
        val key = IdempotencyKey.random()
        val event = event(StudentSubscribed(course, student), Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, "$key"))

        resolver.resolve(event, null) shouldBe resolver.resolve(event)
        resolver.resolve(event, null).none { it.key() == Tags.IDEMPOTENCY } shouldBe true
    }

    @Test
    @TestTag("IDEM-01")
    fun `an event appended while a command without a key is handled is tagged from its payload only`() {
        val tags = resolveHandling(commandWith(Metadata.emptyInstance()), event(StudentSubscribed(course, student)))

        tags shouldBe setOf(Tag.of(Tags.COURSE, course.toString()), Tag.of(Tags.STUDENT, student.toString()))
    }

    @Test
    @TestTag("IDEM-01")
    fun `an event appended while another event is handled is never tagged with the key of that event`() {
        val keyed = event(StudentSubscribed(course, student), Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, "key"))

        val tags = resolveHandling(keyed, event(StudentSubscribed(course, student)))

        tags.none { it.key() == Tags.IDEMPOTENCY } shouldBe true
    }

    @Test
    @TestTag("IDEM-01")
    fun `an event appended in a unit of work that handles no message is tagged from its payload only`() {
        val tags =
            SimpleUnitOfWorkFactory(EmptyApplicationContext.INSTANCE)
                .create()
                .executeWithResult { context ->
                    CompletableFuture.completedFuture(
                        resolver.resolve(event(StudentSubscribed(course, student)), context),
                    )
                }
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        tags shouldBe setOf(Tag.of(Tags.COURSE, course.toString()), Tag.of(Tags.STUDENT, student.toString()))
    }

    @Test
    fun `an event without a payload has no tags`() {
        resolver.resolve(GenericEventMessage(MessageType("no-payload"), null)).shouldBeEmpty()
    }

    @Test
    fun `a tag annotation on the getter of a property without a backing field is read`() {
        val payload = TaggedOnGetter(course)

        resolver.resolve(event(payload)) shouldBe setOf(Tag.of(Tags.COURSE, payload.derived.toString()))
    }

    private fun commandWith(metadata: Metadata) =
        GenericCommandMessage(MessageType(RegisterStudent::class.java), RegisterStudent(student, StudentName.of("Ada")))
            .andMetadata(metadata)

    /** Resolves the tags of [event] in a unit of work that handles [handled], the way the event store does. */
    private fun resolveHandling(handled: Message, event: GenericEventMessage): Set<Tag> =
        SimpleUnitOfWorkFactory(EmptyApplicationContext.INSTANCE)
            .create()
            .executeWithResult { context ->
                CompletableFuture.completedFuture(resolver.resolve(event, Message.addToContext(context, handled)))
            }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private fun event(payload: Any, metadata: Metadata = Metadata.emptyInstance()) =
        GenericEventMessage(MessageType(payload::class.java), payload, metadata)

    private companion object {
        const val TIMEOUT_SECONDS = 10L
    }
}

private class TaggedOnGetter(private val id: CourseId) {
    @get:EventTag(key = Tags.COURSE)
    val derived: CourseId
        get() = id
}

private class PrivatelyTagged(@EventTag(key = Tags.COURSE) private val course: CourseId) {
    override fun toString(): String = "PrivatelyTagged($course)"
}

private class OptionallyTagged(
    @EventTag(key = Tags.COURSE_NAME) val name: String?,
    @EventTag(key = Tags.COURSE) val course: CourseId?,
)
