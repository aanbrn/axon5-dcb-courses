// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.github.aanbrn.courses.contracts.kernel.normalizeCourseName
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain
import org.axonframework.eventsourcing.annotation.EventTag
import org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolver
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.axonframework.messaging.eventstreaming.Tag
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
    fun `every element of a tagged collection gets a tag of its own, as Axon's own resolver tags it`() {
        val otherCourse = TestIds.courseId(3)
        val message = event(TaggedCourses(setOf(course, otherCourse)))

        val tags = resolver.resolve(message)

        tags shouldBe setOf(Tag.of(Tags.COURSE, course.toString()), Tag.of(Tags.COURSE, otherCourse.toString()))
        tags shouldBe AnnotationBasedTagResolver().resolve(message)
    }

    @Test
    fun `a null element of a tagged collection yields no tag, as in Axon's own resolver`() {
        val message = event(TaggedCourses(listOf(course, null)))

        val tags = resolver.resolve(message)

        tags shouldBe setOf(Tag.of(Tags.COURSE, course.toString()))
        tags shouldBe AnnotationBasedTagResolver().resolve(message)
    }

    @Test
    fun `an empty tagged collection yields no tag, as in Axon's own resolver`() {
        val payload = TaggedCourses(emptySet())
        payload.courses.shouldBeEmpty()
        val message = event(payload)

        val tags = resolver.resolve(message)

        tags.shouldBeEmpty()
        tags shouldBe AnnotationBasedTagResolver().resolve(message)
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

    private fun event(payload: Any) = GenericEventMessage(MessageType(payload::class.java), payload)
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

private class TaggedCourses(@EventTag(key = Tags.COURSE) val courses: Collection<CourseId?>)
