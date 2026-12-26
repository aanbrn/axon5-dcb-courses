// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.matchers.shouldBe
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import org.axonframework.eventsourcing.eventstore.TagResolver
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.EmptyApplicationContext
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.Metadata
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.axonframework.messaging.core.unitofwork.SimpleUnitOfWorkFactory
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventhandling.GenericEventMessage
import org.axonframework.messaging.eventstreaming.Tag as DcbTag
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The tag that puts the idempotency key into the consistency boundary of a decision (D-10): which events get it, and
 * that it joins the tags of the decorated resolver, whatever that resolver is.
 */
@Tag("IDEM-01")
class IdempotencyTagResolverTest {
    private val student = TestIds.studentId(1)
    private val payloadTag = DcbTag.of(Tags.STUDENT, student.toString())
    private val resolver = IdempotencyTagResolver { setOf(payloadTag) }
    private val key = IdempotencyKey.random().toString()
    private val keyed = Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, key)

    @Test
    fun `an event appended while a command with a key is handled is tagged with the key`() {
        resolveHandling(command(keyed)) shouldBe setOf(payloadTag, DcbTag.of(Tags.IDEMPOTENCY, key))
    }

    @Test
    fun `an event appended while a command without a key is handled gets no key tag`() {
        resolveHandling(command(Metadata.emptyInstance())) shouldBe setOf(payloadTag)
    }

    @Test
    fun `an event appended while another event is handled never gets the key of that event`() {
        resolveHandling(event(keyed)) shouldBe setOf(payloadTag)
    }

    @Test
    fun `an event appended in a unit of work that handles no message gets no key tag`() {
        inUnitOfWork { context -> resolver.resolve(event(), context) } shouldBe setOf(payloadTag)
    }

    @Test
    fun `an event published without a unit of work gets no key tag even when its metadata holds a key`() {
        resolver.resolve(event(keyed), null) shouldBe setOf(payloadTag)
        resolver.resolve(event(keyed)) shouldBe setOf(payloadTag)
    }

    @Test
    fun `a decorated resolver that reads the unit of work receives it`() {
        val contextTag = DcbTag.of("handled", "RegisterStudent")
        val contextAware =
            object : TagResolver {
                override fun resolve(event: EventMessage): Set<DcbTag> = emptySet()

                override fun resolve(event: EventMessage, context: ProcessingContext?): Set<DcbTag> =
                    if (context == null) emptySet() else setOf(contextTag)
            }

        resolveHandling(command(keyed), IdempotencyTagResolver(contextAware)) shouldBe
            setOf(contextTag, DcbTag.of(Tags.IDEMPOTENCY, key))
    }

    private fun command(metadata: Metadata) =
        GenericCommandMessage(MessageType(RegisterStudent::class.java), RegisterStudent(student, StudentName.of("Ada")))
            .andMetadata(metadata)

    private fun event(metadata: Metadata = Metadata.emptyInstance()) =
        GenericEventMessage(MessageType(StudentRegistered::class.java), StudentRegistered(student, "Ada"), metadata)

    /** Resolves the tags of an event in a unit of work that handles [handled], the way the event store does. */
    private fun resolveHandling(handled: Message, tagResolver: TagResolver = resolver): Set<DcbTag> =
        inUnitOfWork { context ->
            tagResolver.resolve(event(), Message.addToContext(context, handled))
        }

    private fun inUnitOfWork(resolve: (ProcessingContext) -> Set<DcbTag>): Set<DcbTag> =
        SimpleUnitOfWorkFactory(EmptyApplicationContext.INSTANCE)
            .create()
            .executeWithResult { context -> CompletableFuture.completedFuture(resolve(context)) }
            .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private companion object {
        const val TIMEOUT_SECONDS = 10L
    }
}
