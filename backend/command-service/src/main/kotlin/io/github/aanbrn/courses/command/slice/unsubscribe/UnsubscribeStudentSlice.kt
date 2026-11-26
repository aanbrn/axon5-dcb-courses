// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.unsubscribe

import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.UnsubscribeRejection
import io.github.aanbrn.courses.contracts.commands.UnsubscribeResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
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
 * The identity of the decision that unsubscribes one student from one course: the course and the student of the
 * command.
 *
 * The slice owns its key type and never imports the key of another slice (D-26), even where two keys look alike. It is
 * an ordinary data class, never a value class, because the key is composite and the entity framework needs a stable
 * `equals` and `hashCode`.
 *
 * @property courseId the course the student unsubscribes from
 * @property studentId the student who unsubscribes
 */
data class EnrolmentKey(val courseId: CourseId, val studentId: StudentId)

/**
 * What the unsubscription of one student from one course needs to know: whether the student holds the seat now.
 *
 * The consistency boundary is the narrowest one the rule allows (see [criteria]): the events that carry **both** the
 * `course=<id>` and the `student=<id>` tag, in one criterion, restricted to [StudentSubscribed] and
 * [StudentUnsubscribed]. Tags inside one criterion are ANDed, so only the subscription events of exactly this pair are
 * sourced. Such a decision cannot conflict with another student's subscription to the same course, nor with the same
 * student's subscription to another course, and the only event that can invalidate it is a concurrent change of this
 * very pair.
 *
 * The model never looks at the course or at the student themselves. Unknown entities have no subscription events of the
 * pair, so they fall under the same outcome as a pair that never subscribed, `not-subscribed` (D-18): for the caller
 * the result is the same, and the rule stays as narrow as it can be.
 *
 * The model is created by a forced creator that takes the key as its only parameter, so it is always initialised, even
 * when no event exists yet, and the append of an unsubscription carries the condition that rejects a concurrent change
 * of the pair.
 */
// UPSTREAM: UP-0014 The creator is forced because, since Axon Framework 5.3.0, a plain creator without a payload yields
// no entity when no event exists. It is the only creator of the class, because a plain identifier-based creator would
// take precedence over a forced one. `@EntityCreator` returns once it always creates again.
@EventSourced(idType = EnrolmentKey::class)
class EnrolmentDecision @ForcedEntityCreator constructor(@InjectEntityId private val key: EnrolmentKey) {
    /**
     * Whether the student holds a seat in the course now: the last subscription event of the pair is a subscription.
     */
    var subscribed: Boolean = false
        private set

    /** Folds a subscription of the pair into the model. */
    @EventSourcingHandler(payloadType = StudentSubscribed::class)
    fun onStudentSubscribed() {
        subscribed = true
    }

    /** Folds an unsubscription of the pair into the model. */
    @EventSourcingHandler(payloadType = StudentUnsubscribed::class)
    fun onStudentUnsubscribed() {
        subscribed = false
    }

    /** Builds the criteria of the model. */
    companion object {
        /**
         * The events the decision sources: the subscriptions and unsubscriptions that carry both tags of the pair.
         *
         * @param key the course and the student of the command
         * @return the criteria of the consistency boundary, one criterion that ANDs the two tags
         */
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(key: EnrolmentKey): EventCriteria =
            EventCriteria.havingTags(
                    Tag.of(Tags.COURSE, key.courseId.toString()),
                    Tag.of(Tags.STUDENT, key.studentId.toString()),
                )
                .andBeingOneOfTypes(eventName<StudentSubscribed>(), eventName<StudentUnsubscribed>())
    }
}

/**
 * Builds the [EnrolmentKey] of an [UnsubscribeStudent] command.
 *
 * The command names no entity by a `@TargetEntityId` of its own, because the key combines the course and the student.
 */
class EnrolmentKeyResolver : EntityIdResolver<EnrolmentKey> {

    /**
     * Resolves the key from the payload of [message].
     *
     * @param message the message that carries an [UnsubscribeStudent]
     * @param context the unit of work of the message
     * @return the course and the student of the command
     * @throws EntityIdResolutionException when the payload is not an [UnsubscribeStudent]
     */
    override fun resolve(message: Message, context: ProcessingContext): EnrolmentKey =
        when (val command = message.payload()) {
            is UnsubscribeStudent -> EnrolmentKey(command.courseId, command.studentId)
            else ->
                throw EntityIdResolutionException("Expected an UnsubscribeStudent but found ${message.payloadType()}")
        }
}

/**
 * Decides [UnsubscribeStudent]: a subscribed student gives up the seat, anyone else is `not-subscribed`.
 *
 * The handler holds the business rule and nothing else; tagging, decision capture, conflict retry and idempotency are
 * applied around it by the command service wiring (D-10, D-26).
 */
@Component
class UnsubscribeStudentHandler {

    /**
     * Unsubscribes the student of [command] when the student holds the seat.
     *
     * @param command the unsubscription
     * @param decision the sourced decision model of the pair
     * @param appender appends the event of the decision in the unit of work of the command
     * @return [UnsubscribeResult.Unsubscribed], or a rejection with the code `not-subscribed`
     */
    @CommandHandler
    fun handle(
        command: UnsubscribeStudent,
        @InjectEntity(idResolver = EnrolmentKeyResolver::class) decision: EnrolmentDecision,
        appender: EventAppender,
    ): UnsubscribeResult =
        if (decision.subscribed) {
            appender.append(StudentUnsubscribed(command.courseId, command.studentId))
            UnsubscribeResult.Unsubscribed
        } else {
            UnsubscribeResult.Rejected(UnsubscribeRejection.NOT_SUBSCRIBED)
        }
}
