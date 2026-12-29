// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.fixtures

import io.github.aanbrn.courses.command.slice.createcourse.CourseCreationDecision
import io.github.aanbrn.courses.command.slice.createcourse.CreateCourseHandler
import io.github.aanbrn.courses.command.slice.createcourse.NewCourseKey
import io.github.aanbrn.courses.command.slice.registerstudent.RegisterStudentHandler
import io.github.aanbrn.courses.command.slice.registerstudent.StudentRegistrationDecision
import io.github.aanbrn.courses.command.slice.subscribestudent.SubscribeStudentHandler
import io.github.aanbrn.courses.command.slice.subscribestudent.SubscriptionDecision
import io.github.aanbrn.courses.command.slice.subscribestudent.SubscriptionKey
import io.github.aanbrn.courses.command.slice.unsubscribestudent.EnrolmentDecision
import io.github.aanbrn.courses.command.slice.unsubscribestudent.EnrolmentKey
import io.github.aanbrn.courses.command.slice.unsubscribestudent.UnsubscribeStudentHandler
import java.util.UUID
import org.axonframework.eventsourcing.configuration.EventSourcedEntityModule
import org.axonframework.eventsourcing.configuration.EventSourcingConfigurer
import org.axonframework.messaging.commandhandling.configuration.CommandHandlingModule

/**
 * Registers every command slice of the service on a plain Axon configurer, the way the plain-Java test wiring and the
 * fixture need it.
 *
 * Every slice adds its registration here. The Spring Boot shell of the service discovers the same classes by their
 * stereotypes (`@EventSourced`, `@Component`, plan 03-10), and the component test proves that both paths agree.
 *
 * @return this configurer, with the slices registered
 */
fun EventSourcingConfigurer.registerCommandSlices(): EventSourcingConfigurer =
    // UPSTREAM: UP-0005 The entity is registered with the underlying UUID as id type, because `@TargetEntityId` on a
    // value-class property resolves the unboxed UUID.
    registerEntity(EventSourcedEntityModule.autodetected(UUID::class.java, StudentRegistrationDecision::class.java))
        .registerCommandHandlingModule(
            CommandHandlingModule.named("register-student").commandHandlers().autodetectedCommandHandlingComponent {
                RegisterStudentHandler()
            },
        )
        // The decision of a course creation is identified by the course ID together with the normalised name.
        .registerEntity(
            EventSourcedEntityModule.autodetected(NewCourseKey::class.java, CourseCreationDecision::class.java),
        )
        .registerCommandHandlingModule(
            CommandHandlingModule.named("create-course").commandHandlers().autodetectedCommandHandlingComponent {
                CreateCourseHandler()
            },
        )
        // The decision of a subscription is identified by the course together with the student.
        .registerEntity(
            EventSourcedEntityModule.autodetected(SubscriptionKey::class.java, SubscriptionDecision::class.java),
        )
        .registerCommandHandlingModule(
            CommandHandlingModule.named("subscribe-student").commandHandlers().autodetectedCommandHandlingComponent {
                SubscribeStudentHandler()
            },
        )
        // The decision of an unsubscription is identified by the course together with the student, on its own key type.
        .registerEntity(EventSourcedEntityModule.autodetected(EnrolmentKey::class.java, EnrolmentDecision::class.java))
        .registerCommandHandlingModule(
            CommandHandlingModule.named("unsubscribe-student").commandHandlers().autodetectedCommandHandlingComponent {
                UnsubscribeStudentHandler()
            },
        )
