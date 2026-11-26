// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.createcourse

import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import org.axonframework.messaging.commandhandling.annotation.CommandHandler
import org.axonframework.messaging.eventhandling.gateway.EventAppender
import org.springframework.stereotype.Component

/** Skeleton that lets the specification compile: it creates every course without looking at any event. */
@Component
class CreateCourseHandler {

    /**
     * Creates the course of [command].
     *
     * @param command the creation
     * @param appender appends the event of the decision
     * @return [CreateCourseResult.Created]
     */
    @CommandHandler
    fun handle(command: CreateCourse, appender: EventAppender): CreateCourseResult {
        appender.append(
            CourseCreated(command.courseId, command.name.value, command.name.normalized, command.capacity.value),
        )
        return CreateCourseResult.Created
    }
}
