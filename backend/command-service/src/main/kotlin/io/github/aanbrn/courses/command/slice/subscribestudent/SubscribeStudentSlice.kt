// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.subscribestudent

import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentRejection
import io.github.aanbrn.courses.contracts.commands.SubscribeStudentResult
import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.events.StudentUnsubscribed
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.StudentId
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
 * The largest number of courses one student may be subscribed to at the same time (D-15, SUBS-03).
 *
 * It is a domain rule and not configuration: the number belongs to the business invariant, so no property of the
 * service can change it and the tests state it as a fact of the domain.
 */
const val MAX_COURSES_PER_STUDENT = 3

/**
 * The identity of the decision that subscribes one student to one course: the course and the student of the command.
 *
 * It is an ordinary data class and never a value class: the key is composite, not a single TypeID, and the entity
 * framework needs a stable `equals` and `hashCode`.
 *
 * @property courseId the course the student subscribes to
 * @property studentId the student who subscribes
 */
data class SubscriptionKey(val courseId: CourseId, val studentId: StudentId)

/**
 * What the subscription of one student to one course needs to know, across two axes of facts.
 *
 * The consistency boundary is the union of two sets of events (see [criteria]):
 * - the **course axis**, the events tagged `course=<id>` restricted to [CourseCreated], [StudentSubscribed] and
 *   [StudentUnsubscribed]: the course exists and how many seats it has, and how many seats are taken. Both subscription
 *   events are in the boundary, because the seats taken are the subscriptions minus the unsubscriptions;
 * - the **student axis**, the events tagged `student=<id>` restricted to [StudentRegistered], [StudentSubscribed] and
 *   [StudentUnsubscribed]: the student exists and how many courses the student holds. Again both subscription events
 *   are in, for the same reason.
 *
 * Events of other courses and other students are outside the boundary, so a subscription conflicts only with a
 * concurrent event that changes one of these two counts. Every count is an exact integer, never derived or cached.
 *
 * The model is created by a forced creator that takes the key as its only parameter, so it is always initialised, even
 * when no event exists yet, and the append of the subscription carries the condition that rejects a concurrent
 * subscription that would take the last seat or the last course slot.
 */
// UPSTREAM: UP-0014 The creator is forced because, since Axon Framework 5.3.0, a plain creator without a payload yields
// no entity when no event exists. It is the only creator of the class, because a plain identifier-based creator would
// take precedence over a forced one. `@EntityCreator` returns once it always creates again.
@EventSourced(idType = SubscriptionKey::class)
class SubscriptionDecision @ForcedEntityCreator constructor(@InjectEntityId private val key: SubscriptionKey) {
    /** Whether a [CourseCreated] event for the course exists. */
    var courseExists: Boolean = false
        private set

    /** The number of seats of the course; meaningful only when [courseExists]. */
    var capacity: Int = 0
        private set

    /** Whether a [StudentRegistered] event for the student exists. */
    var studentRegistered: Boolean = false
        private set

    /** The number of seats of the course that are taken: its subscriptions minus its unsubscriptions. */
    var seatsTaken: Int = 0
        private set

    /** The number of courses the student holds: the subscriptions of the student minus its unsubscriptions. */
    var coursesHeld: Int = 0
        private set

    /** Whether the student holds a seat in this very course. */
    var alreadySubscribed: Boolean = false
        private set

    /** Folds the creation of the course into the model. */
    @EventSourcingHandler
    fun on(event: CourseCreated) {
        courseExists = true
        capacity = event.capacity
    }

    /** Folds the registration of the student into the model. */
    @EventSourcingHandler(payloadType = StudentRegistered::class)
    fun onStudentRegistered() {
        studentRegistered = true
    }

    /** Folds a subscription into the counts of the axis it lies on; a subscription on both axes is this pair. */
    @EventSourcingHandler
    fun on(event: StudentSubscribed) {
        val onCourseAxis = event.courseId == key.courseId
        val onStudentAxis = event.studentId == key.studentId
        if (onCourseAxis) seatsTaken++
        if (onStudentAxis) coursesHeld++
        if (onCourseAxis && onStudentAxis) alreadySubscribed = true
    }

    /** Folds an unsubscription into the counts of the axis it lies on; the pair that unsubscribes frees its seat. */
    @EventSourcingHandler
    fun on(event: StudentUnsubscribed) {
        val onCourseAxis = event.courseId == key.courseId
        val onStudentAxis = event.studentId == key.studentId
        if (onCourseAxis) seatsTaken--
        if (onStudentAxis) coursesHeld--
        if (onCourseAxis && onStudentAxis) alreadySubscribed = false
    }

    /** Builds the criteria of the model. */
    companion object {
        /**
         * The events the decision sources: the course axis or the student axis, each restricted to the event types it
         * folds.
         *
         * @param key the course and the student of the command
         * @return the criteria of the consistency boundary, an either of the two tag criteria
         */
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(key: SubscriptionKey): EventCriteria =
            EventCriteria.either(
                EventCriteria.havingTags(Tag.of(Tags.COURSE, key.courseId.toString()))
                    .andBeingOneOfTypes(
                        eventName<CourseCreated>(),
                        eventName<StudentSubscribed>(),
                        eventName<StudentUnsubscribed>(),
                    ),
                EventCriteria.havingTags(Tag.of(Tags.STUDENT, key.studentId.toString()))
                    .andBeingOneOfTypes(
                        eventName<StudentRegistered>(),
                        eventName<StudentSubscribed>(),
                        eventName<StudentUnsubscribed>(),
                    ),
            )
    }
}

/**
 * Builds the [SubscriptionKey] of a [SubscribeStudent] command.
 *
 * The command names no entity by a `@TargetEntityId` of its own, because the key combines the course and the student.
 */
class SubscriptionKeyResolver : EntityIdResolver<SubscriptionKey> {

    /**
     * Resolves the key from the payload of [message].
     *
     * @param message the message that carries a [SubscribeStudent]
     * @param context the unit of work of the message
     * @return the course and the student of the command
     * @throws EntityIdResolutionException when the payload is not a [SubscribeStudent]
     */
    override fun resolve(message: Message, context: ProcessingContext): SubscriptionKey =
        when (val command = message.payload()) {
            is SubscribeStudent -> SubscriptionKey(command.courseId, command.studentId)
            else -> throw EntityIdResolutionException("Expected a SubscribeStudent but found ${message.payloadType()}")
        }
}

/**
 * Decides [SubscribeStudent]: a registered student takes a free seat in an existing course, anything else is rejected.
 *
 * The rules are checked in the fixed order of D-16: the student is unknown, the course is unknown, the student already
 * holds a seat, the student holds [MAX_COURSES_PER_STUDENT] courses, the course is full. A command that breaks several
 * rules therefore always yields the first, and the same repeated command always yields the same code. The handler holds
 * the business rule and nothing else; tagging, decision capture, conflict retry and idempotency are applied around it
 * by the command service wiring (D-10, D-26).
 */
@Component
class SubscribeStudentHandler {

    /**
     * Subscribes the student of [command] unless a rule rejects it.
     *
     * @param command the subscription
     * @param decision the sourced decision model of the course and the student
     * @param appender appends the event of the decision in the unit of work of the command
     * @return [SubscribeStudentResult.Subscribed], or a rejection with the first broken code of
     *   [SubscribeStudentRejection]
     */
    @CommandHandler
    fun handle(
        command: SubscribeStudent,
        @InjectEntity(idResolver = SubscriptionKeyResolver::class) decision: SubscriptionDecision,
        appender: EventAppender,
    ): SubscribeStudentResult =
        when {
            !decision.studentRegistered -> SubscribeStudentResult.Rejected(SubscribeStudentRejection.STUDENT_NOT_FOUND)
            !decision.courseExists -> SubscribeStudentResult.Rejected(SubscribeStudentRejection.COURSE_NOT_FOUND)
            decision.alreadySubscribed -> SubscribeStudentResult.Rejected(SubscribeStudentRejection.ALREADY_SUBSCRIBED)
            decision.coursesHeld >= MAX_COURSES_PER_STUDENT ->
                SubscribeStudentResult.Rejected(SubscribeStudentRejection.STUDENT_COURSE_LIMIT_REACHED)
            decision.seatsTaken >= decision.capacity ->
                SubscribeStudentResult.Rejected(SubscribeStudentRejection.COURSE_FULL)
            else -> {
                appender.append(StudentSubscribed(command.courseId, command.studentId))
                SubscribeStudentResult.Subscribed
            }
        }
}
