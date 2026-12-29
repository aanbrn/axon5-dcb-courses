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
 * Subscribes a student to a course.
 *
 * The command targets no single entity by an ID of its own: the decision spans one course and one student, so its
 * boundary is the events of both (see `SubscribeStudentSlice`).
 *
 * @property courseId the course to subscribe to
 * @property studentId the student who subscribes
 */
@Command(namespace = MessageNamespace.COURSES, name = "SubscribeStudent", version = "1")
data class SubscribeStudent(val courseId: CourseId, val studentId: StudentId) :
    StateChangingCommand<SubscribeStudentResult>

/**
 * The outcome of [SubscribeStudent]: the student was subscribed, or a business rule rejected the command.
 *
 * The type carries its own `@type` discriminator, so only these declared cases resolve when a result is read back.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, property = "@type")
sealed interface SubscribeStudentResult {
    /** The student was subscribed. */
    data object Subscribed : SubscribeStudentResult

    /**
     * A business rule rejected the subscription.
     *
     * @property code the stable code of the rule that rejected the command
     */
    data class Rejected(override val code: RejectionCode) : SubscribeStudentResult, Rejection
}

/**
 * The stable rejection codes of [SubscribeStudent]. A code never changes meaning once it has been released.
 *
 * The rules are checked in the order they are declared here (D-16), so a command that breaks several rules always
 * yields the first one, and the same repeated command always yields the same code.
 */
object SubscribeStudentRejection {
    /** The student is not registered (STUD-02). */
    val STUDENT_NOT_FOUND: RejectionCode = RejectionCode("student-not-found")

    /** The course does not exist (COURSE-07). */
    val COURSE_NOT_FOUND: RejectionCode = RejectionCode("course-not-found")

    /** The student already holds a seat in this course (SUBS-02). */
    val ALREADY_SUBSCRIBED: RejectionCode = RejectionCode("already-subscribed")

    /** The student is already subscribed to the largest number of courses a student may take (SUBS-03). */
    val STUDENT_COURSE_LIMIT_REACHED: RejectionCode = RejectionCode("student-course-limit-reached")

    /** Every seat of the course is taken (SUBS-05). */
    val COURSE_FULL: RejectionCode = RejectionCode("course-full")
}
