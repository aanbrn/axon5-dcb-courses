// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.EventCatalogue
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.events.StudentUnsubscribed
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionOutcomes
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.reflect.KClass
import org.axonframework.eventsourcing.annotation.EventTag
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.axonframework.messaging.eventstreaming.Tag
import org.junit.jupiter.api.Test

/**
 * TEST-02: the tags the production tag resolver produces for every event class are the ones the event model expects.
 *
 * A DCB criterion selects events by tag, so an event that carries the wrong tag, or none, is silently invisible to the
 * decision that needs it. The test walks the [EventCatalogue] and compares the tags [KotlinTagResolver] resolves for a
 * sample of each event with an explicit table of D-25: `CourseCreated` carries `course` and `course-name`,
 * `StudentRegistered` carries `student`, `StudentSubscribed` and `StudentUnsubscribed` carry `course` and `student`,
 * and `DecisionRecorded` carries `decision` only. A catalogued event without a row in the table fails the test, so a
 * new event cannot join the catalogue without a tag expectation.
 *
 * The `idempotency` tag is not part of this table: the resolver adds it only to an event appended in the unit of work
 * of a command that carries an idempotency key (D-10, plan 03-13). `KotlinTagResolverTest` covers that case, and both
 * forms of `resolve` are checked here for the context-free case the event store calls.
 */
class EventTagsTest {
    private val resolver = KotlinTagResolver()

    private val course = TestIds.courseId(1)
    private val student = TestIds.studentId(2)

    /** The sample of each event class and the tags D-25 expects it to carry. */
    private val table: Map<KClass<*>, Row> =
        mapOf(
            CourseCreated::class to
                Row(
                    CourseCreated(course, "Event  Modeling", "event modeling", CAPACITY),
                    setOf(Tag.of(Tags.COURSE, "$course"), Tag.of(Tags.COURSE_NAME, "event modeling")),
                ),
            StudentRegistered::class to
                Row(StudentRegistered(student, "Ada Lovelace"), setOf(Tag.of(Tags.STUDENT, "$student"))),
            StudentSubscribed::class to
                Row(
                    StudentSubscribed(course, student),
                    setOf(Tag.of(Tags.COURSE, "$course"), Tag.of(Tags.STUDENT, "$student")),
                ),
            StudentUnsubscribed::class to
                Row(
                    StudentUnsubscribed(course, student),
                    setOf(Tag.of(Tags.COURSE, "$course"), Tag.of(Tags.STUDENT, "$student")),
                ),
            DecisionRecorded::class to
                Row(
                    DecisionRecorded(
                        commandId = COMMAND_ID,
                        commandType = "courses.SubscribeStudent",
                        attempt = 1,
                        sourcingCriteria = emptyList(),
                        knowledgeMarker = null,
                        appendCriteria = null,
                        appendMarker = null,
                        outcome = DecisionOutcomes.NOTHING_APPENDED,
                        rejectionCode = null,
                        markerAfterCommit = null,
                        failureType = null,
                        appendedEvents = emptyList(),
                    ),
                    setOf(Tag.of(Tags.DECISION, COMMAND_ID)),
                ),
        )

    @Test
    fun `the catalogue is not empty`() {
        EventCatalogue.all.shouldNotBeEmpty()
    }

    @Test
    fun `every catalogued event has a sample and an expected tag row`() {
        val missing = EventCatalogue.all.filterNot { it in table }

        withClue("a catalogued event has no row in the expected tag table") { missing.shouldBeEmpty() }
        withClue("a row of the expected tag table names an event outside the catalogue") {
            (table.keys - EventCatalogue.all.toSet()).shouldBeEmpty()
        }
    }

    @Test
    fun `every catalogued event resolves exactly the tags of the event model`() {
        EventCatalogue.all.forEach { eventClass ->
            val row = table.getValue(eventClass)

            withClue("${eventClass.simpleName} resolves other tags than D-25 expects") {
                resolver.resolve(event(row.sample)) shouldBe row.expected
            }
        }
    }

    @Test
    fun `the two-argument resolve of the event store gives the same tags outside a unit of work`() {
        EventCatalogue.all.forEach { eventClass ->
            val row = table.getValue(eventClass)

            withClue("${eventClass.simpleName} resolves other tags through resolve(event, null)") {
                resolver.resolve(event(row.sample), null) shouldBe row.expected
            }
        }
    }

    @Test
    fun `every catalogued event resolves at least one tag`() {
        EventCatalogue.all.forEach { eventClass ->
            withClue("${eventClass.simpleName} would be invisible to every criterion") {
                resolver.resolve(event(table.getValue(eventClass).sample)).shouldNotBeEmpty()
            }
        }
    }

    @Test
    fun `no domain event resolves the decision tag and the decision record resolves only that tag`() {
        val (records, domainEvents) = EventCatalogue.all.partition { it == DecisionRecorded::class }

        domainEvents.forEach { eventClass ->
            val keys = resolver.resolve(event(table.getValue(eventClass).sample)).map { it.key() }
            withClue("${eventClass.simpleName} is a domain event and must not carry the decision tag") {
                keys.contains(Tags.DECISION) shouldBe false
            }
        }
        records.forEach { eventClass ->
            val keys = resolver.resolve(event(table.getValue(eventClass).sample)).map { it.key() }
            keys shouldBe listOf(Tags.DECISION)
        }
    }

    @Test
    fun `a subscription and an unsubscription carry both entity tags at once`() {
        listOf(StudentSubscribed(course, student), StudentUnsubscribed(course, student)).forEach { sample ->
            resolver.resolve(event(sample)).map { it.key() }.toSet() shouldBe setOf(Tags.COURSE, Tags.STUDENT)
        }
    }

    @Test
    fun `no event carries two tags with the same key`() {
        EventCatalogue.all.forEach { eventClass ->
            val keys = resolver.resolve(event(table.getValue(eventClass).sample)).map { it.key() }

            withClue("${eventClass.simpleName} carries a tag key twice") { keys.size shouldBe keys.toSet().size }
        }
    }

    @Test
    fun `the declaration order of tagged properties never changes the tags`() {
        val courseFirst = CourseThenStudent(course, student)
        val studentFirst = StudentThenCourse(student, course)

        val forward = resolver.resolve(event(courseFirst))
        val backward = resolver.resolve(event(studentFirst))

        forward shouldBe backward
        forward shouldBe
            setOf(Tag.of(Tags.COURSE, "${courseFirst.course}"), Tag.of(Tags.STUDENT, "${courseFirst.student}"))
        backward shouldBe
            setOf(Tag.of(Tags.COURSE, "${studentFirst.course}"), Tag.of(Tags.STUDENT, "${studentFirst.student}"))
    }

    private fun event(payload: Any) = GenericEventMessage(MessageType(payload::class.java), payload)

    private class Row(val sample: Any, val expected: Set<Tag>)

    private companion object {
        const val CAPACITY = 10
        const val COMMAND_ID = "0b7c2f3e-6f3a-4d0e-9a53-4d2f6e1c8a11"
    }
}

private class CourseThenStudent(
    @EventTag(key = Tags.COURSE) val course: CourseId,
    @EventTag(key = Tags.STUDENT) val student: StudentId,
)

private class StudentThenCourse(
    @EventTag(key = Tags.STUDENT) val student: StudentId,
    @EventTag(key = Tags.COURSE) val course: CourseId,
)
