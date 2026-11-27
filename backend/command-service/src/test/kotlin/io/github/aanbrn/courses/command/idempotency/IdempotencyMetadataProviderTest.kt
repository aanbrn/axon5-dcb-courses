// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.Metadata
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * What the correlation data provider of the idempotency check stamps into the events of a command (D-09): the key as it
 * was sent and the fingerprint of the command for a keyed command, and nothing for a command without a key or for a
 * message that is not a command.
 */
class IdempotencyMetadataProviderTest {
    private val provider = IdempotencyMetadataProvider()
    private val command = RegisterStudent(TestIds.studentId(1), StudentName.of("Ada"))

    @Test
    @Tag("IDEM-01")
    fun `a keyed command stamps its key as sent and its fingerprint`() {
        val key = IdempotencyKey.random()
        val message = commandWith(Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, key.toString()))

        provider.correlationDataFor(message) shouldBe
            mapOf(
                MetadataKeys.IDEMPOTENCY_KEY to key.toString(),
                MetadataKeys.COMMAND_FINGERPRINT to fingerprintOf(message),
            )
    }

    @Test
    @Tag("IDEM-01")
    fun `a command without a key stamps nothing`() {
        provider.correlationDataFor(commandWith(Metadata.emptyInstance())).shouldBeEmpty()
    }

    @Test
    @Tag("IDEM-01")
    fun `a message that is not a command stamps nothing even when it carries a key`() {
        val event =
            GenericEventMessage(
                MessageType("some-event"),
                "payload",
                Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, IdempotencyKey.random().toString()),
            )

        provider.correlationDataFor(event).shouldBeEmpty()
    }

    private fun commandWith(metadata: Metadata) =
        GenericCommandMessage(MessageType(RegisterStudent::class.java), command).andMetadata(metadata)
}
