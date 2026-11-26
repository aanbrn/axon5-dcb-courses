// SPDX-License-Identifier: MIT
@file:Suppress("MatchingDeclarationName") // named after the entity, like CourseEvents.kt; later events join here

package io.github.aanbrn.courses.contracts.events

import io.github.aanbrn.courses.contracts.kernel.MessageNamespace
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.Tags
import org.axonframework.eventsourcing.annotation.EventTag
import org.axonframework.messaging.eventhandling.annotation.Event

/**
 * A student was registered and can subscribe to courses.
 *
 * The name is a permissive `String`, never a validating value type: a stored event must stay readable after a rule of
 * the value type tightens (D-20, D-25).
 *
 * @property studentId the identity of the new student, which tags the event
 * @property name the display name of the student
 */
@Event(namespace = MessageNamespace.COURSES, name = "StudentRegistered", version = "1")
data class StudentRegistered(@EventTag(key = Tags.STUDENT) val studentId: StudentId, val name: String)
