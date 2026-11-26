// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.subscribe

import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.SubscribeResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.Tags
import org.axonframework.eventsourcing.annotation.EventCriteriaBuilder
import org.axonframework.eventsourcing.annotation.reflection.ForcedEntityCreator
import org.axonframework.eventsourcing.annotation.reflection.InjectEntityId
import org.axonframework.extension.spring.stereotype.EventSourced
import org.axonframework.messaging.commandhandling.annotation.CommandHandler
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.eventhandling.gateway.EventAppender
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag
import org.axonframework.modelling.EntityIdResolutionException
import org.axonframework.modelling.EntityIdResolver
import org.axonframework.modelling.annotation.InjectEntity
import org.springframework.stereotype.Component

/** The largest number of courses one student may be subscribed to (D-15). A domain rule, not configuration. */
const val MAX_COURSES_PER_STUDENT = 3

/** Skeleton key of the subscription decision. */
data class SubscriptionId(val courseId: CourseId, val studentId: StudentId)

/** Skeleton of the subscription decision, replaced by the real fold. */
// UPSTREAM: UP-0014 skeleton
@EventSourced(idType = SubscriptionId::class)
class SubscriptionDecision @ForcedEntityCreator constructor(@InjectEntityId private val id: SubscriptionId) {
    /** Builds the criteria of the model. */
    companion object {
        /** Skeleton criteria. */
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(id: SubscriptionId): EventCriteria =
            EventCriteria.havingTags(Tag.of(Tags.COURSE, id.courseId.toString()))
                .andBeingOneOfTypes(eventName<CourseCreated>())
    }
}

/** Skeleton resolver. */
class SubscriptionIdResolver : EntityIdResolver<SubscriptionId> {
    override fun resolve(message: Message, context: ProcessingContext): SubscriptionId =
        when (val command = message.payload()) {
            is SubscribeStudent -> SubscriptionId(command.courseId, command.studentId)
            else -> throw EntityIdResolutionException("Expected a SubscribeStudent but found ${message.payloadType()}")
        }
}

/** Skeleton handler that subscribes every student. */
@Component
class SubscribeStudentHandler {
    /** Subscribes without checking any rule. */
    @CommandHandler
    fun handle(
        command: SubscribeStudent,
        @InjectEntity(idResolver = SubscriptionIdResolver::class) decision: SubscriptionDecision,
        appender: EventAppender,
    ): SubscribeResult {
        appender.append(StudentSubscribed(command.courseId, command.studentId))
        return SubscribeResult.Subscribed
    }
}
