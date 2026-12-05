// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice

import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.kernel.MessageNamespace
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.axonframework.messaging.core.QualifiedName
import org.junit.jupiter.api.Test

/** The names under which events are stored: read from the `@Event` annotation, and refused for any other class. */
class EventNamesTest {
    @Test
    fun `the name of an event is the namespace and the name of its annotation`() {
        val name = eventName<StudentSubscribed>()

        name shouldBe eventNameOf(StudentSubscribed::class.java)
        name shouldBe QualifiedName(MessageNamespace.COURSES, "StudentSubscribed")
    }

    @Test
    fun `a class without the event annotation has no event name and is named in the failure`() {
        val failure = shouldThrow<IllegalStateException> { eventNameOf(String::class.java) }

        failure.message.orEmpty() shouldContain "java.lang.String"
        failure.message.orEmpty() shouldContain "@Event"
    }
}
