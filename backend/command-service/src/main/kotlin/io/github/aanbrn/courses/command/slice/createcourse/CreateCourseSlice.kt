// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.createcourse

import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.Tags
import org.axonframework.eventsourcing.annotation.EventCriteriaBuilder
import org.axonframework.eventsourcing.annotation.EventSourcingHandler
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

/**
 * The identity of the decision that creates one course: the ID of the new course and the normalised name it asks for.
 *
 * The decision has two keys because it guards two rules, the uniqueness of the ID and the uniqueness of the name. It is
 * an ordinary data class and never a value class: a composite key is not a single TypeID, and the entity framework
 * needs a stable `equals` and `hashCode`.
 *
 * @property courseId the ID of the course to create
 * @property normalizedName the uniqueness key of the requested name, produced by `CourseName.normalized`
 */
data class NewCourseKey(val courseId: CourseId, val normalizedName: String)

/**
 * What the creation of one course needs to know: whether the course ID exists and whether the name is taken.
 *
 * The consistency boundary of the decision is the events that touched this ID or this normalised name, restricted to
 * [CourseCreated] (see [criteria]); an event of any other course is outside it. The model is created by a forced
 * creator that takes the key as its only parameter, so it is always initialised, even when no event exists yet, and the
 * append of the first creation still carries the condition that rejects a concurrent creation of the same ID or name.
 */
// UPSTREAM: UP-0014 The creator is forced because, since Axon Framework 5.3.0, a plain creator without a payload yields
// no entity when no event exists. It is the only creator of the class, because a plain identifier-based creator would
// take precedence over a forced one. `@EntityCreator` returns once it always creates again.
@EventSourced(idType = NewCourseKey::class)
class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId private val key: NewCourseKey) {
    /** Whether a [CourseCreated] event for the requested course ID exists. */
    var courseExists: Boolean = false
        private set

    /** Whether a [CourseCreated] event holds the requested normalised name. */
    var nameTaken: Boolean = false
        private set

    /** Folds a course creation into the model: it can match the ID, the name, or both. */
    @EventSourcingHandler
    fun on(event: CourseCreated) {
        if (event.courseId == key.courseId) courseExists = true
        if (event.normalizedName == key.normalizedName) nameTaken = true
    }

    /** Builds the criteria of the model. */
    companion object {
        /**
         * The events the decision sources: the creations that carry the ID of the course or its normalised name.
         *
         * @param key the ID and the normalised name of the course the command creates
         * @return the criteria of the consistency boundary, an either of the two tag criteria
         */
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(key: NewCourseKey): EventCriteria =
            EventCriteria.either(
                EventCriteria.havingTags(Tag.of(Tags.COURSE, key.courseId.toString()))
                    .andBeingOneOfTypes(eventName<CourseCreated>()),
                EventCriteria.havingTags(Tag.of(Tags.COURSE_NAME, key.normalizedName))
                    .andBeingOneOfTypes(eventName<CourseCreated>()),
            )
    }
}

/**
 * Builds the [NewCourseKey] of a [CreateCourse] command.
 *
 * The command names no entity by a `@TargetEntityId` of its own, because the key combines the ID and the normalised
 * name. The name is normalised by `CourseName.normalized`, the same function that produces the `course-name` tag.
 */
class NewCourseKeyResolver : EntityIdResolver<NewCourseKey> {

    /**
     * Resolves the key from the payload of [message].
     *
     * @param message the message that carries a [CreateCourse]
     * @param context the unit of work of the message
     * @return the ID of the course and its normalised name
     * @throws EntityIdResolutionException when the payload is not a [CreateCourse]
     */
    override fun resolve(message: Message, context: ProcessingContext): NewCourseKey =
        when (val command = message.payload()) {
            is CreateCourse -> NewCourseKey(command.courseId, command.name.normalized)
            else -> throw EntityIdResolutionException("Expected a CreateCourse but found ${message.payloadType()}")
        }
}

/**
 * Decides [CreateCourse]: an unused ID with an untaken name creates the course, anything else is rejected.
 *
 * The checks run in a fixed order (D-16): an existing course ID is reported before a taken name, so the same repeated
 * command always yields the same code. The handler holds the business rule and nothing else; tagging, decision capture,
 * conflict retry and idempotency are applied around it by the command service wiring (D-10, D-26).
 */
@Component
class CreateCourseHandler {

    /**
     * Creates the course of [command] unless its ID exists or its normalised name is taken.
     *
     * @param command the creation
     * @param decision the sourced decision model of the ID and the normalised name
     * @param appender appends the event of the decision in the unit of work of the command
     * @return [CreateCourseResult.Created], or a rejection with the code `course-already-exists` or `course-name-taken`
     */
    @CommandHandler
    fun handle(
        command: CreateCourse,
        @InjectEntity(idResolver = NewCourseKeyResolver::class) decision: CourseCreationDecision,
        appender: EventAppender,
    ): CreateCourseResult =
        when {
            decision.courseExists -> CreateCourseResult.Rejected(CreateCourseRejection.COURSE_ALREADY_EXISTS)
            decision.nameTaken -> CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)
            else -> {
                appender.append(
                    CourseCreated(
                        command.courseId,
                        command.name.value,
                        command.name.normalized,
                        command.capacity.value,
                    ),
                )
                CreateCourseResult.Created
            }
        }
}
