// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentRejection
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.kotest.matchers.shouldBe
import java.util.concurrent.TimeUnit
import org.axonframework.common.configuration.ComponentRegistry
import org.axonframework.common.configuration.ConfigurationEnhancer
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.inmemory.InMemoryEventStorageEngine
import org.axonframework.messaging.commandhandling.gateway.CommandGateway
import org.axonframework.messaging.core.Metadata
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import

/**
 * The Spring Boot wiring of the command service, proven without Axon Server or PostgreSQL (D-30): the context starts
 * with Axon Server switched off and the events in memory, the slices are discovered by their stereotypes, and commands
 * dispatched through the Spring-wired [CommandGateway] come back as typed sealed results.
 *
 * The rule tests carry the requirement tags, because they prove the rule through the entry point of the service. Every
 * test registers fresh IDs and names, so the tests do not see each other's events.
 */
@SpringBootTest(
    classes = [CommandServiceApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["axon.axonserver.enabled=false"],
)
@Import(CommandServiceComponentTest.InMemoryStore::class)
class CommandServiceComponentTest {
    @Autowired private lateinit var commandGateway: CommandGateway

    @Test
    @Tag("STUD-01")
    fun `registering a student succeeds once and then rejects the same student as already registered`() {
        val student = StudentId.random()

        register(student) shouldBe RegisterStudentResult.Registered
        register(student) shouldBe RegisterStudentResult.Rejected(RegisterStudentRejection.STUDENT_ALREADY_REGISTERED)
    }

    @Test
    @Tag("COURSE-01")
    fun `creating a course with a name and a capacity succeeds`() {
        create("Domain Modeling ${CourseId.random()}") shouldBe CreateCourseResult.Created
    }

    @Test
    @Tag("COURSE-02")
    fun `a second course with the same normalised name is rejected as a taken name`() {
        val name = "Event Modeling ${CourseId.random()}"
        create(name) shouldBe CreateCourseResult.Created

        create(name.uppercase()) shouldBe CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)
    }

    private fun register(student: StudentId): RegisterStudentResult =
        send(RegisterStudent(student, StudentName.of("Ada Lovelace")), RegisterStudentResult::class.java)

    private fun create(name: String, course: CourseId = CourseId.random()): CreateCourseResult =
        send(CreateCourse(course, CourseName.of(name), Capacity(CAPACITY)), CreateCourseResult::class.java)

    private fun <R : Any> send(command: Any, resultType: Class<R>): R =
        commandGateway
            .send(command, Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, IdempotencyKey.random().toString()))
            .resultAs(resultType)
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    /** Replaces the event store that Axon Server provides in production with one in memory. */
    @TestConfiguration(proxyBeanMethods = false)
    class InMemoryStore {
        @Bean
        fun inMemoryStorageEngineEnhancer(): ConfigurationEnhancer =
            object : ConfigurationEnhancer {
                override fun enhance(registry: ComponentRegistry) {
                    registry.registerComponent(EventStorageEngine::class.java) { InMemoryEventStorageEngine() }
                }
            }
    }

    private companion object {
        const val CAPACITY = 10
        const val TIMEOUT_SECONDS = 30L
    }
}
