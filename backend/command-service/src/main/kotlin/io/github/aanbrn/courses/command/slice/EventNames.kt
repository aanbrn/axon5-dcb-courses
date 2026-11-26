// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.slice

import org.axonframework.messaging.core.QualifiedName
import org.axonframework.messaging.eventhandling.annotation.Event

/**
 * The qualified name under which events of type [T] are stored, read from the `@Event` annotation of [T].
 *
 * Event criteria restrict their types through this function, so no criteria holds a type name as a string literal and a
 * rename of an event cannot silently desynchronise a criteria from the events it is meant to select.
 *
 * @param T the event class, which must carry `@Event`
 * @return the namespace and name of the event, without its version
 * @throws IllegalStateException when [T] carries no `@Event` annotation
 */
inline fun <reified T : Any> eventName(): QualifiedName = eventNameOf(T::class.java)

/**
 * The qualified name under which events of [type] are stored.
 *
 * @param type the event class, which must carry `@Event`
 * @return the namespace and name of the event, without its version
 * @throws IllegalStateException when [type] carries no `@Event` annotation
 */
fun eventNameOf(type: Class<*>): QualifiedName {
    val annotation = checkNotNull(type.getAnnotation(Event::class.java)) { "${type.name} carries no @Event annotation" }
    return QualifiedName(annotation.namespace, annotation.name)
}
