// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.junit.jupiter.api.Test

/**
 * What the correlation data provider of the decision capture stamps into the events of a command (D-04): the identifier
 * of the command and the number of its running attempt, and nothing for a message that is not a command.
 */
class DecisionReferenceProviderTest {
    private val attempts = AttemptCounter()
    private val provider = DecisionReferenceProvider(attempts)

    @Test
    fun `a command stamps its identifier and the number of the attempt that is running`() {
        val command =
            GenericCommandMessage(
                MessageType(RegisterStudent::class.java),
                RegisterStudent(TestIds.studentId(1), StudentName.of("Ada")),
            )

        provider.correlationDataFor(command) shouldBe
            mapOf(MetadataKeys.COMMAND_ID to command.identifier(), MetadataKeys.ATTEMPT to "1")

        attempts.next(command.identifier(), retryExpected = true)

        provider.correlationDataFor(command) shouldBe
            mapOf(MetadataKeys.COMMAND_ID to command.identifier(), MetadataKeys.ATTEMPT to "2")
    }

    @Test
    fun `a message that is not a command stamps nothing`() {
        provider.correlationDataFor(GenericEventMessage(MessageType("some-event"), "payload")).shouldBeEmpty()
    }
}
