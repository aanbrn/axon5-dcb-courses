// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice

import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.core.EmptyApplicationContext
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.unitofwork.SimpleUnitOfWorkFactory
import org.axonframework.modelling.EntityIdResolver

private const val TIMEOUT_SECONDS = 10L

/**
 * Resolves the key of a command message that carries [payload], in a unit of work, the way the entity module does. A
 * refusal is thrown as it is, not wrapped by the future of the unit of work.
 */
internal fun <K : Any> EntityIdResolver<K>.resolvePayload(payload: Any): K {
    val message: Message = GenericCommandMessage(MessageType(payload::class.java), payload)
    return SimpleUnitOfWorkFactory(EmptyApplicationContext.INSTANCE)
        .create()
        .executeWithResult { context ->
            CompletableFuture.completedFuture(runCatching { resolve(message, context) })
        }
        .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .getOrThrow()
}
