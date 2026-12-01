// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice.registerstudent

import io.github.aanbrn.courses.command.slice.eventName
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.Tags
import java.util.UUID
import org.axonframework.eventsourcing.annotation.EventCriteriaBuilder
import org.axonframework.eventsourcing.annotation.EventSourcingHandler
import org.axonframework.eventsourcing.annotation.reflection.ForcedEntityCreator
import org.axonframework.extension.spring.stereotype.EventSourced
import org.axonframework.messaging.commandhandling.annotation.CommandHandler
import org.axonframework.messaging.eventhandling.gateway.EventAppender
import org.axonframework.messaging.eventstreaming.EventCriteria
import org.axonframework.messaging.eventstreaming.Tag
import org.axonframework.modelling.annotation.InjectEntity
import org.springframework.stereotype.Component

/**
 * What the registration of one student needs to know: whether that student is already registered.
 *
 * The consistency boundary of the decision is the events tagged `student=<id>` of type [StudentRegistered], and nothing
 * else (see [criteria]). The model is created by a forced creator without a payload, so it is always initialised, even
 * when no event exists yet. A plain `@EntityCreator` without a payload does not do that in Axon Framework 5.4.2:
 * without an event it yields no entity, and the handler fails with an `EntityNotFoundException`. Forced creation
 * matters for a first registration: the store still hands the decision a consistency marker, and the append carries a
 * condition that rejects a concurrent registration of the same ID.
 */
// UPSTREAM: UP-0005 The id type is `UUID`, not `StudentId`, because `@TargetEntityId` on a value-class property
// resolves the unboxed UUID. Kotlin code in the entity still sees `StudentId`.
// UPSTREAM: UP-0014 The creator is forced because, since Axon Framework 5.3.0, a plain creator without a payload yields
// no entity when no event exists. `@EntityCreator` returns once it always creates again.
@EventSourced(idType = UUID::class)
class StudentRegistrationDecision @ForcedEntityCreator constructor() {
    /** Whether a [StudentRegistered] event for the sourced student exists. */
    var registered: Boolean = false
        private set

    /** Folds a registration of the sourced student into the model. */
    @EventSourcingHandler(payloadType = StudentRegistered::class)
    fun onStudentRegistered() {
        registered = true
    }

    /** Builds the criteria of the model. */
    companion object {
        /**
         * The events the decision sources: the registrations of one student.
         *
         * The parameter is a [StudentId]; on the JVM it is the unboxed UUID of the command's `@TargetEntityId`.
         *
         * @param studentId the student the command registers
         * @return the criteria of the consistency boundary
         */
        @JvmStatic
        @EventCriteriaBuilder
        fun criteria(studentId: StudentId): EventCriteria =
            EventCriteria.havingTags(Tag.of(Tags.STUDENT, studentId.toString()))
                .andBeingOneOfTypes(eventName<StudentRegistered>())
    }
}

/**
 * Decides [RegisterStudent]: an unknown student is registered, a known one is rejected.
 *
 * The handler holds the business rule and nothing else. Tagging, decision capture, conflict retry and idempotency are
 * applied around it by the command service wiring, never here (D-10, D-26).
 */
@Component
class RegisterStudentHandler {

    /**
     * Registers the student of [command] unless one with the same ID exists.
     *
     * @param command the registration
     * @param decision the sourced decision model of the student
     * @param appender appends the event of the decision in the unit of work of the command
     * @return [RegisterStudentResult.Registered], or a rejection with the code `student-already-registered`
     */
    @CommandHandler
    fun handle(
        command: RegisterStudent,
        @InjectEntity decision: StudentRegistrationDecision,
        appender: EventAppender,
    ): RegisterStudentResult =
        if (decision.registered) {
            RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)
        } else {
            appender.append(StudentRegistered(command.studentId, command.name.value))
            RegisterStudentResult.Registered
        }
}
