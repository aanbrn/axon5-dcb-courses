// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldMatch
import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.az
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.string
import io.kotest.property.arbitrary.uuid
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.annotation.AnnotationMessageTypeResolver
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The fingerprint of a command (D-09): what a key was first used with, as `<command name>#sha-256:<hex>`.
 *
 * The properties pin the two sides of the contract. The same command always gives the same fingerprint, whatever the
 * order or the formatting of its JSON, whether the payload is the command object or the bytes that came over Axon
 * Server; and a command that differs in any field, or in its type, gives another one, because a collision would let a
 * reused key pass as a resend.
 */
class CommandFingerprintTest {
    private val resolver = AnnotationMessageTypeResolver()

    @Test
    @Tag("IDEM-01")
    fun `commands that are equal have the same fingerprint and commands that differ in any field have another`() {
        runBlocking<Unit> {
            checkAll(ARB_UUID, ARB_UUID, ARB_NAME, ARB_NAME) { first, second, name, otherName ->
                val student = StudentId(first)
                val register = fingerprintOf(message(RegisterStudent(student, StudentName.of(name))))

                register shouldBe fingerprintOf(message(RegisterStudent(StudentId(first), StudentName.of(name))))
                if (first != second) {
                    register shouldNotBe
                        fingerprintOf(message(RegisterStudent(StudentId(second), StudentName.of(name))))
                }
                if (name != otherName) {
                    register shouldNotBe fingerprintOf(message(RegisterStudent(student, StudentName.of(otherName))))
                }
            }
        }
    }

    @Test
    @Tag("IDEM-01")
    fun `a course creation differs in its fingerprint with every one of its three fields`() {
        runBlocking<Unit> {
            checkAll(ARB_UUID, ARB_UUID, ARB_NAME, ARB_NAME, ARB_CAPACITY, ARB_CAPACITY) {
                first,
                second,
                name,
                otherName,
                capacity,
                otherCapacity ->
                val course = CourseId(first)
                val create = fingerprintOf(message(CreateCourse(course, CourseName.of(name), Capacity(capacity))))

                create shouldBe
                    fingerprintOf(message(CreateCourse(CourseId(first), CourseName.of(name), Capacity(capacity))))
                if (first != second) {
                    create shouldNotBe
                        fingerprintOf(message(CreateCourse(CourseId(second), CourseName.of(name), Capacity(capacity))))
                }
                if (name != otherName) {
                    create shouldNotBe
                        fingerprintOf(message(CreateCourse(course, CourseName.of(otherName), Capacity(capacity))))
                }
                if (capacity != otherCapacity) {
                    create shouldNotBe
                        fingerprintOf(message(CreateCourse(course, CourseName.of(name), Capacity(otherCapacity))))
                }
            }
        }
    }

    @Test
    fun `the value holds the command name, the algorithm and a lower case hex digest`() {
        val fingerprint = fingerprintOf(message(RegisterStudent(StudentId.random(), StudentName.of("Ada"))))

        fingerprint shouldMatch Regex("^courses\\.[A-Za-z]+#sha-256:[0-9a-f]{64}$")
    }

    @Test
    fun `the same payload under another command name has another fingerprint`() {
        val payload = RegisterStudent(StudentId.random(), StudentName.of("Ada"))

        fingerprintOf(named("courses.One", payload)) shouldNotBe fingerprintOf(named("courses.Two", payload))
    }

    @Test
    fun `the order in which the properties of a payload class are declared does not change the fingerprint`() {
        val forward = named("test.Command", Forward(alpha = "a", beta = 2, gamma = true))
        val backward = named("test.Command", Backward(gamma = true, beta = 2, alpha = "a"))

        fingerprintOf(forward) shouldBe fingerprintOf(backward)
    }

    @Test
    fun `the order and the formatting of the JSON bytes of a payload do not change the fingerprint`() {
        val student = StudentId.random()
        val command = RegisterStudent(student, StudentName.of("Ada"))
        val typed = message(command)
        val compact = bytes(command, """{"studentId":"$student","name":"Ada"}""".toByteArray())
        val reordered =
            bytes(
                command,
                """
                |{ "name" : "Ada",
                |  "studentId":"$student" }
                """
                    .trimMargin()
                    .toByteArray(),
            )

        fingerprintOf(compact) shouldBe fingerprintOf(typed)
        fingerprintOf(reordered) shouldBe fingerprintOf(typed)
    }

    @Test
    fun `a payload of other values has another fingerprint when it arrives as bytes`() {
        val command = RegisterStudent(StudentId.random(), StudentName.of("Ada"))
        val other = RegisterStudent(command.studentId, StudentName.of("Grace"))

        fingerprintOf(bytes(command, """{"studentId":"${other.studentId}","name":"Grace"}""".toByteArray())) shouldNotBe
            fingerprintOf(message(command))
    }

    private fun message(command: Any): CommandMessage = GenericCommandMessage(resolver.resolveOrThrow(command), command)

    private fun named(name: String, payload: Any): CommandMessage = GenericCommandMessage(MessageType(name), payload)

    /** The message of [command] as it arrives over Axon Server: its type, and the JSON bytes as the payload. */
    private fun bytes(command: Any, json: ByteArray): CommandMessage =
        GenericCommandMessage(resolver.resolveOrThrow(command), json)

    /** A payload class that declares its properties in one order. */
    data class Forward(val alpha: String, val beta: Int, val gamma: Boolean)

    /** A payload class with the same properties as [Forward], declared in the opposite order. */
    data class Backward(val gamma: Boolean, val beta: Int, val alpha: String)

    private companion object {
        const val MAX_NAME_LENGTH = 40
        val ARB_UUID = Arb.uuid()
        val ARB_NAME = Arb.string(1..MAX_NAME_LENGTH, Codepoint.az())
        val ARB_CAPACITY = Arb.int(Capacity.MIN..Capacity.MAX)
    }
}
