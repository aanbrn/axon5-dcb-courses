// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.commands

import com.fasterxml.jackson.annotation.JsonTypeInfo
import io.github.aanbrn.courses.contracts.kernel.MessageNamespace
import io.github.aanbrn.courses.contracts.kernel.Rejection
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import org.axonframework.messaging.commandhandling.annotation.Command
import org.axonframework.modelling.annotation.TargetEntityId

/**
 * Registers a student so that the student can subscribe to courses.
 *
 * The caller generates [studentId] (IDEM-02); neither the command nor its handler ever invents one, so a repeated
 * command names the same student.
 *
 * @property studentId the identity of the new student, which names the entity the command targets
 * @property name the display name of the student
 */
@Command(namespace = MessageNamespace.COURSES, name = "RegisterStudent", version = "1")
data class RegisterStudent(@TargetEntityId val studentId: StudentId, val name: StudentName) :
    StateChangingCommand<RegisterStudentResult>

/**
 * The outcome of [RegisterStudent]: the student was registered, or a business rule rejected the command.
 *
 * The type carries its own `@type` discriminator, so only these declared cases resolve when a result is read back.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, property = "@type")
sealed interface RegisterStudentResult {
    /** The student was registered. */
    data object Registered : RegisterStudentResult

    /**
     * A business rule rejected the registration.
     *
     * @property code the stable code of the rule that rejected the command
     */
    data class Rejected(override val code: RejectionCode) : RegisterStudentResult, Rejection
}

/** The stable rejection codes of [RegisterStudent]. A code never changes meaning once it has been released. */
object RegisterStudentRejection {
    /** A student with this identity is already registered (STUD-01). */
    val STUDENT_ALREADY_REGISTERED: RejectionCode = RejectionCode("student-already-registered")
}
