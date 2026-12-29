// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.commands

import com.fasterxml.jackson.annotation.JsonTypeInfo
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.MessageNamespace
import io.github.aanbrn.courses.contracts.kernel.Rejection
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import io.github.aanbrn.courses.contracts.kernel.StudentId
import org.axonframework.messaging.commandhandling.annotation.Command

/**
 * Unsubscribes a student from a course, which frees the seat.
 *
 * The command targets no single entity by an ID of its own: the decision is bounded by the subscription events of
 * exactly this course and this student (see `UnsubscribeStudentSlice`).
 *
 * @property courseId the course to unsubscribe from
 * @property studentId the student who unsubscribes
 */
@Command(namespace = MessageNamespace.COURSES, name = "UnsubscribeStudent", version = "1")
data class UnsubscribeStudent(val courseId: CourseId, val studentId: StudentId) :
    StateChangingCommand<UnsubscribeStudentResult>

/**
 * The outcome of [UnsubscribeStudent]: the student was unsubscribed, or a business rule rejected the command.
 *
 * The type carries its own `@type` discriminator, so only these declared cases resolve when a result is read back.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, property = "@type")
sealed interface UnsubscribeStudentResult {
    /** The student was unsubscribed and the seat is free. */
    data object Unsubscribed : UnsubscribeStudentResult

    /**
     * A business rule rejected the unsubscription.
     *
     * @property code the stable code of the rule that rejected the command
     */
    data class Rejected(override val code: RejectionCode) : UnsubscribeStudentResult, Rejection
}

/** The stable rejection codes of [UnsubscribeStudent]. A code never changes meaning once it has been released. */
object UnsubscribeStudentRejection {
    /**
     * The student holds no seat in this course (SUBS-06).
     *
     * An unknown student or an unknown course falls under this code too: the decision sees only the subscriptions of
     * the pair, so it cannot tell a missing entity from a missing subscription, and for the caller the outcome is the
     * same (D-18).
     */
    val NOT_SUBSCRIBED: RejectionCode = RejectionCode("not-subscribed")
}
