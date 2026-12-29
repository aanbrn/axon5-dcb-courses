// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.commands

import com.fasterxml.jackson.annotation.JsonTypeInfo
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.MessageNamespace
import io.github.aanbrn.courses.contracts.kernel.Rejection
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import org.axonframework.messaging.commandhandling.annotation.Command

/**
 * Creates a course that can accept subscriptions.
 *
 * The caller generates [courseId] (IDEM-02); neither the command nor its handler ever invents one, so a repeated
 * command names the same course. The command targets no single entity by an ID of its own: the decision is bounded by
 * the events of this ID and of the normalised [name].
 *
 * @property courseId the identity of the new course
 * @property name the display name of the course; it must be unique after normalisation
 * @property capacity the number of students the course can hold
 */
@Command(namespace = MessageNamespace.COURSES, name = "CreateCourse", version = "1")
data class CreateCourse(val courseId: CourseId, val name: CourseName, val capacity: Capacity) :
    StateChangingCommand<CreateCourseResult>

/**
 * The outcome of [CreateCourse]: the course was created, or a business rule rejected the command.
 *
 * The type carries its own `@type` discriminator, so only these declared cases resolve when a result is read back.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, property = "@type")
sealed interface CreateCourseResult {
    /** The course was created. */
    data object Created : CreateCourseResult

    /**
     * A business rule rejected the creation.
     *
     * @property code the stable code of the rule that rejected the command
     */
    data class Rejected(override val code: RejectionCode) : CreateCourseResult, Rejection
}

/** The stable rejection codes of [CreateCourse]. A code never changes meaning once it has been released. */
object CreateCourseRejection {
    /** A course with this identity already exists (IDEM-02). */
    val COURSE_ALREADY_EXISTS: RejectionCode = RejectionCode("course-already-exists")

    /** Another course already holds this name after normalisation (COURSE-02). */
    val COURSE_NAME_TAKEN: RejectionCode = RejectionCode("course-name-taken")
}
