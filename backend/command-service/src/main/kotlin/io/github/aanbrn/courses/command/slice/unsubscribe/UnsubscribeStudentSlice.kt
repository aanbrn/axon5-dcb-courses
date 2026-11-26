// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.unsubscribe

import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.UnsubscribeResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentUnsubscribed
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

/** Skeleton key of the enrolment decision. */
data class EnrolmentKey(val courseId: CourseId, val studentId: StudentId)

/** Skeleton of the enrolment decision, replaced by the real fold. */
// UPSTREAM: UP-0014 skeleton
@EventSourced(idType = EnrolmentKey::class)
class EnrolmentDecision @ForcedEntityCreator constructor(@InjectEntityId private val key: EnrolmentKey) {
    /** Builds the criteria of the model. */
    companion object {
        /** Skeleton criteria. */
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(key: EnrolmentKey): EventCriteria =
            EventCriteria.havingTags(Tag.of(Tags.COURSE, key.courseId.toString()))
                .andBeingOneOfTypes(eventName<CourseCreated>())
    }
}

/** Skeleton resolver. */
class EnrolmentKeyResolver : EntityIdResolver<EnrolmentKey> {
    override fun resolve(message: Message, context: ProcessingContext): EnrolmentKey =
        when (val command = message.payload()) {
            is UnsubscribeStudent -> EnrolmentKey(command.courseId, command.studentId)
            else ->
                throw EntityIdResolutionException("Expected an UnsubscribeStudent but found ${message.payloadType()}")
        }
}

/** Skeleton handler that unsubscribes everyone. */
@Component
class UnsubscribeStudentHandler {
    /** Unsubscribes without checking any rule. */
    @CommandHandler
    fun handle(
        command: UnsubscribeStudent,
        @InjectEntity(idResolver = EnrolmentKeyResolver::class) decision: EnrolmentDecision,
        appender: EventAppender,
    ): UnsubscribeResult {
        appender.append(StudentUnsubscribed(command.courseId, command.studentId))
        return UnsubscribeResult.Unsubscribed
    }
}
