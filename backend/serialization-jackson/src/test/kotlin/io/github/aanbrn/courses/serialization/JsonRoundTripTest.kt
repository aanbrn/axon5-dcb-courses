// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.serialization

import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudentResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.arbitrary.uuid
import io.kotest.property.checkAll
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import tools.jackson.core.JacksonException
import tools.jackson.databind.exc.InvalidFormatException
import tools.jackson.databind.exc.MismatchedInputException
import tools.jackson.module.kotlin.readValue

/**
 * Round trips of the contract messages through the shared Jackson mapper (INFRA-06).
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class JsonRoundTripTest {
    private val mapper = coursesJsonMapper()

    private fun roundTrip(event: CourseCreated): CourseCreated =
        mapper.readValue(mapper.writeValueAsString(event), CourseCreated::class.java)

    @Test
    fun `a course created event round trips unchanged`() {
        val event = CourseCreated(TestIds.courseId(1), "Domain-Driven Design", "domain-driven design", CAPACITY)

        roundTrip(event) shouldBe event
    }

    @Test
    fun `the JSON of an event holds the canonical TypeID and no UUID text`() {
        val id = TestIds.courseId(1)

        val json =
            mapper.writeValueAsString(CourseCreated(id, "Domain-Driven Design", "domain-driven design", CAPACITY))

        json shouldBe
            """{"courseId":"$id","name":"Domain-Driven Design","normalizedName":"domain-driven design","capacity":$CAPACITY}"""
        json shouldContain """"courseId":"course_"""
        json shouldContain """"normalizedName":"domain-driven design""""
        json shouldNotContain id.uuid.toString()
    }

    @Test
    fun `an ID of another entity type in a course field fails deserialisation`() {
        val json =
            """{"courseId":"${TestIds.studentId(1)}","name":"Domain-Driven Design","normalizedName":"domain-driven design","capacity":$CAPACITY}"""

        val failure = shouldThrow<JacksonException> { mapper.readValue(json, CourseCreated::class.java) }

        failure.invalidFormat().message shouldContain "Wrong TypeID prefix"
    }

    @Test
    fun `a malformed ID in JSON fails deserialisation`() {
        val json =
            """{"courseId":"course_not-a-typeid","name":"Domain-Driven Design","normalizedName":"domain-driven design","capacity":$CAPACITY}"""

        val failure = shouldThrow<JacksonException> { mapper.readValue(json, CourseCreated::class.java) }

        failure.invalidFormat().message shouldContain "Malformed TypeID"
    }

    @Test
    fun `IDs built from the nil UUID and from the all-ones UUID round trip`() {
        for (uuid in listOf(UUID(0L, 0L), UUID(-1L, -1L))) {
            val event = CourseCreated(CourseId(uuid), "Boundary", "boundary", CAPACITY)

            roundTrip(event).courseId.uuid shouldBe uuid
        }
    }

    @Test
    fun `ten thousand generated UUIDs survive the round trip with full precision`() {
        runBlocking<Unit> {
            checkAll(PRECISION_ROUNDS, Arb.uuid()) { uuid ->
                roundTrip(CourseCreated(CourseId(uuid), "Precision", "precision", CAPACITY)).courseId.uuid shouldBe uuid
            }
        }
    }

    @Test
    fun `a subscribe command round trips unchanged`() {
        val command = SubscribeStudent(TestIds.courseId(1), TestIds.studentId(1))

        val json = mapper.writeValueAsString(command)

        json shouldBe """{"courseId":"${command.courseId}","studentId":"${command.studentId}"}"""
        mapper.readValue(json, SubscribeStudent::class.java) shouldBe command
    }

    @Test
    fun `the subscribed result is written as its type name alone`() {
        mapper.writeValueAsString(SubscribeStudentResult.Subscribed) shouldBe SUBSCRIBED_JSON
    }

    @Test
    fun `the subscribed result reads back as the same singleton`() {
        val result = mapper.readValue(SUBSCRIBED_JSON, SubscribeStudentResult::class.java)

        (result === SubscribeStudentResult.Subscribed) shouldBe true
    }

    @Test
    fun `a rejected result carries its type name and its code and round trips unchanged`() {
        val rejected = SubscribeStudentResult.Rejected(RejectionCode("course-full"))

        val json = mapper.writeValueAsString(rejected)

        json shouldContain """"@type":"Rejected""""
        json shouldContain """"code":"course-full""""
        mapper.readValue(json, SubscribeStudentResult::class.java) shouldBe rejected
    }

    @Test
    fun `a result with an unknown type name fails deserialisation`() {
        shouldThrow<JacksonException> {
            mapper.readValue("""{"@type":"Unknown"}""", SubscribeStudentResult::class.java)
        }
    }

    @Test
    fun `a rejected result with a malformed code fails deserialisation`() {
        val json = """{"@type":"Rejected","code":"Course Full"}"""

        val failure = shouldThrow<JacksonException> { mapper.readValue(json, SubscribeStudentResult::class.java) }

        failure.invalidFormat().message shouldContain "not lower-case kebab-case"
    }

    @Test
    fun `a bare string that is not a rejection code fails with the original failure as its cause`() {
        val failure = shouldThrow<JacksonException> { mapper.readValue("\"Course Full\"", RejectionCode::class.java) }

        val invalid = failure.invalidFormat()
        invalid.value shouldBe "Course Full"
        invalid.targetType shouldBe RejectionCode::class.java
        invalid.cause.shouldBeInstanceOf<IllegalArgumentException>().message shouldContain "not lower-case kebab-case"
    }

    @Test
    fun `an ID failure keeps the value, the target type and the original failure`() {
        val json =
            """{"courseId":"course_not-a-typeid","name":"Domain-Driven Design","normalizedName":"domain-driven design","capacity":$CAPACITY}"""

        val failure = shouldThrow<JacksonException> { mapper.readValue(json, CourseCreated::class.java) }

        val invalid = failure.invalidFormat()
        invalid.value shouldBe "course_not-a-typeid"
        invalid.targetType shouldBe CourseId::class.java
        invalid.cause.shouldBeInstanceOf<IllegalArgumentException>()
    }

    // The module registers IDs as values only. These two tests pin what jackson-module-kotlin does for an ID used as a
    // map key, so that the open key-form decision in the CoursesJsonModule KDoc stays visible: a change fails here.
    // The TypeID key fails in the key deserializer of the underlying UUID, so the failure names the UUID, not the ID.
    @Test
    fun `an ID map key is written as its raw UUID and read back from it`() {
        val id = TestIds.courseId(1)

        val json = mapper.writeValueAsString(mapOf(id to 1))

        json shouldBe """{"${id.uuid}":1}"""
        json shouldNotContain "course_"
        mapper.readValue<Map<CourseId, Int>>(json) shouldBe mapOf(id to 1)
    }

    @Test
    fun `an ID map key in the TypeID form fails deserialisation`() {
        val typeId = TestIds.courseId(1).toString()
        val json = """{"$typeId":1}"""

        val failure = shouldThrow<JacksonException> { mapper.readValue<Map<CourseId, Int>>(json) }

        val invalid = failure.invalidFormat()
        invalid.value shouldBe typeId
        invalid.targetType shouldBe UUID::class.java
        invalid.message shouldContain "Map key"
    }

    @Test
    fun `a course name is written as plain text and read back in its display form`() {
        val name = CourseName.of("Event   Modeling")

        val json = mapper.writeValueAsString(name)

        json shouldBe "\"Event   Modeling\""
        mapper.readValue(json, CourseName::class.java) shouldBe name
    }

    @Test
    fun `a course name with a control character fails with the original failure as its cause`() {
        val failure = shouldThrow<JacksonException> { mapper.readValue(""""Event\u0007"""", CourseName::class.java) }

        val invalid = failure.invalidFormat()
        invalid.targetType shouldBe CourseName::class.java
        invalid.cause.shouldBeInstanceOf<IllegalArgumentException>().message shouldContain
            "control, invisible, unassigned or malformed characters"
    }

    @Test
    fun `a course name that is untrimmed, empty or too long fails deserialisation`() {
        listOf("\" Event\"", "\"\"", "\"${"a".repeat(CourseName.MAX_LENGTH + 1)}\"").forEach { json ->
            val failure = shouldThrow<JacksonException> { mapper.readValue(json, CourseName::class.java) }

            failure.invalidFormat().cause.shouldBeInstanceOf<IllegalArgumentException>()
        }
    }

    @Test
    fun `a capacity is written as a bare number and read back`() {
        mapper.writeValueAsString(Capacity(CAPACITY)) shouldBe "$CAPACITY"
        mapper.readValue("$CAPACITY", Capacity::class.java) shouldBe Capacity(CAPACITY)
        mapper.readValue("${Capacity.MIN}", Capacity::class.java) shouldBe Capacity(Capacity.MIN)
        mapper.readValue("${Capacity.MAX}", Capacity::class.java) shouldBe Capacity(Capacity.MAX)
    }

    @Test
    fun `a capacity outside the bounds fails with the original failure as its cause`() {
        listOf(0, -1, Capacity.MAX + 1).forEach { number ->
            val failure = shouldThrow<JacksonException> { mapper.readValue("$number", Capacity::class.java) }

            val invalid = failure.invalidFormat()
            invalid.value shouldBe number
            invalid.targetType shouldBe Capacity::class.java
            invalid.cause.shouldBeInstanceOf<IllegalArgumentException>().message shouldContain "between"
        }
    }

    @Test
    fun `a capacity that is not an integer number fails deserialisation`() {
        listOf("\"$CAPACITY\"", "30.5", "true", "[]").forEach { json ->
            shouldThrow<JacksonException> { mapper.readValue(json, Capacity::class.java) }
        }
    }

    @Test
    fun `a value read from text is refused for a number, a boolean, an object and an array`() {
        val targets =
            listOf(
                CourseName::class.java,
                StudentName::class.java,
                RejectionCode::class.java,
                CourseId::class.java,
                StudentId::class.java,
            )

        targets.forEach { target ->
            listOf("12345", "7.5", "true", "{}", "[]", """["Event Modeling"]""").forEach { json ->
                val failure = shouldThrow<JacksonException> { mapper.readValue(json, target) }

                failure.shouldBeInstanceOf<MismatchedInputException>()
            }
        }
    }

    @Test
    fun `a number or a boolean in the place of a name inside a message is not read as the name`() {
        val studentId = TestIds.studentId(1)
        val courseId = TestIds.courseId(1)

        listOf("5", "true", "{}").forEach { token ->
            shouldThrow<MismatchedInputException> {
                mapper.readValue("""{"studentId":"$studentId","name":$token}""", RegisterStudent::class.java)
            }
            shouldThrow<MismatchedInputException> {
                mapper.readValue(
                    """{"courseId":"$courseId","name":$token,"capacity":$CAPACITY}""",
                    CreateCourse::class.java,
                )
            }
        }
    }

    @Test
    fun `a null capacity in a message fails deserialisation`() {
        val json = """{"courseId":"${TestIds.courseId(1)}","name":"Event Modeling","capacity":null}"""

        shouldThrow<JacksonException> { mapper.readValue(json, CreateCourse::class.java) }
    }

    @Test
    fun `a course name and a capacity inside a message are validated through their constructors`() {
        val command = CreateCourse(TestIds.courseId(1), CourseName.of("Event Modeling"), Capacity(CAPACITY))

        val json = mapper.writeValueAsString(command)

        json shouldBe """{"courseId":"${command.courseId}","name":"Event Modeling","capacity":$CAPACITY}"""
        mapper.readValue(json, CreateCourse::class.java) shouldBe command

        val noSeats = """{"courseId":"${command.courseId}","name":"Event Modeling","capacity":0}"""
        val failure = shouldThrow<JacksonException> { mapper.readValue(noSeats, CreateCourse::class.java) }
        failure.invalidFormat().targetType shouldBe Capacity::class.java
    }

    @Test
    fun `a register student command round trips unchanged`() {
        val command = RegisterStudent(TestIds.studentId(1), StudentName.of("Ada Lovelace"))

        val json = mapper.writeValueAsString(command)

        json shouldBe """{"studentId":"${command.studentId}","name":"Ada Lovelace"}"""
        mapper.readValue(json, RegisterStudent::class.java) shouldBe command
    }

    @Test
    fun `a register student command with a control character in the name fails with the original failure as cause`() {
        val json = """{"studentId":"${TestIds.studentId(1)}","name":"Ada\u0007"}"""

        val failure = shouldThrow<JacksonException> { mapper.readValue(json, RegisterStudent::class.java) }

        val invalid = failure.invalidFormat()
        invalid.targetType shouldBe StudentName::class.java
        invalid.cause.shouldBeInstanceOf<IllegalArgumentException>().message shouldContain
            "control, invisible, unassigned or malformed characters"
    }

    @Test
    fun `a student registered event round trips unchanged`() {
        val event = StudentRegistered(TestIds.studentId(1), "Ada Lovelace")

        val json = mapper.writeValueAsString(event)

        json shouldBe """{"studentId":"${event.studentId}","name":"Ada Lovelace"}"""
        mapper.readValue(json, StudentRegistered::class.java) shouldBe event
    }

    @Test
    fun `the registered result is written as its type name alone and reads back as the same singleton`() {
        val json = mapper.writeValueAsString(RegisterStudentResult.Registered)

        json shouldBe """{"@type":"Registered"}"""
        (mapper.readValue(json, RegisterStudentResult::class.java) === RegisterStudentResult.Registered) shouldBe true
    }

    @Test
    fun `a student-already-registered rejection carries its type name and code and round trips unchanged`() {
        val rejected = RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)

        val json = mapper.writeValueAsString(rejected)

        json shouldContain """"@type":"Rejected""""
        json shouldContain """"code":"student-already-registered""""
        mapper.readValue(json, RegisterStudentResult::class.java) shouldBe rejected
    }

    @Test
    fun `the unsubscribed result is written as its type name alone and reads back as the same singleton`() {
        val json = mapper.writeValueAsString(UnsubscribeStudentResult.Unsubscribed)

        json shouldBe """{"@type":"Unsubscribed"}"""
        val result = mapper.readValue(json, UnsubscribeStudentResult::class.java)
        (result === UnsubscribeStudentResult.Unsubscribed) shouldBe true
    }

    @Test
    fun `a not-subscribed rejection carries its type name and code and round trips unchanged`() {
        val rejected = UnsubscribeStudentResult.Rejected(RejectionCode("not-subscribed"))

        val json = mapper.writeValueAsString(rejected)

        json shouldBe """{"@type":"Rejected","code":"not-subscribed"}"""
        mapper.readValue(json, UnsubscribeStudentResult::class.java) shouldBe rejected
    }

    private fun Throwable.invalidFormat(): InvalidFormatException =
        generateSequence(this) { it.cause }.filterIsInstance<InvalidFormatException>().first()

    private companion object {
        const val SUBSCRIBED_JSON = """{"@type":"Subscribed"}"""
        const val CAPACITY = 30
        const val PRECISION_ROUNDS = 10_000
    }
}
