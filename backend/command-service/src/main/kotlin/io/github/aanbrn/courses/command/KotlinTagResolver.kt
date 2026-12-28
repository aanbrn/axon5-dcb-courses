// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties
import kotlin.reflect.jvm.isAccessible
import kotlin.reflect.jvm.javaField
import kotlin.reflect.jvm.javaGetter
import org.axonframework.eventsourcing.annotation.EventTag
import org.axonframework.eventsourcing.eventstore.TagResolver
import org.axonframework.messaging.eventhandling.EventMessage
import org.axonframework.messaging.eventstreaming.Tag

/**
 * Reads `@EventTag` through kotlin-reflect, so the tag of a value-class property is the property value's `toString()`
 * (the canonical TypeID) and not the unboxed JVM value.
 *
 * Axon's own `AnnotationBasedTagResolver` reads the annotated field or getter through Java reflection. For an entity ID
 * that is a Kotlin value class over a [java.util.UUID], that returns the raw UUID, so the event is tagged
 * `course=0190...` while every criterion built from a `CourseId` asks for `course=course_01h...`. The two never match,
 * and the criteria silently select nothing: no error, only decisions that no longer see their own events. This resolver
 * boxes the property first, so the tag text and the criteria text come from the same `toString()`.
 *
 * The `@EventTag` annotation is found on the Kotlin property, on its backing field and on its getter, because Kotlin
 * places an annotation on a constructor property according to the annotation's targets.
 *
 * A non-public annotated property is read too, as Axon's resolver does, so a payload may keep its tagged value private.
 * Only a property that carries `@EventTag` is made accessible; no other member of a payload is ever opened.
 *
 * A tagged property whose value is null yields no tag. For a nullable property the null JVM value decides:
 * kotlin-reflect boxes the null JVM value of a nullable value-class property over a reference type, such as a
 * `CourseId?` that holds null, into a value-class instance that wraps null. That instance is not `null`, and its
 * `toString()` would fail or produce a tag that matches nothing.
 *
 * A tagged collection yields one tag for each element that is not null, with the element's `toString()`, as Axon's
 * resolver does, so the criteria of each course find an event that holds a `List<CourseId>`. An empty collection yields
 * no tag, and an inner collection is one element. Unlike Axon's resolver, this one does not expand a map, because no
 * event may hold one (D-20). Because this resolver boxes a value class first, the value class is judged by itself and
 * not by the value inside it, which is what Axon's resolver usually sees: it is expanded only when it is an `Iterable`
 * itself, and otherwise its own `toString()` is the tag.
 *
 * An empty `key` falls back to the property name, as Axon's resolver does.
 */
// UPSTREAM: UP-0004 Axon's tag resolver does not box Kotlin value classes. When axon-kotlin ships its opt-in Kotlin
// resolver, register that one instead and delete this class.
class KotlinTagResolver : TagResolver {

    /**
     * Resolves the tags of [event] from its payload.
     *
     * @param event the event to tag
     * @return the tags of every `@EventTag`-annotated property of the payload with a value, empty when there is no
     *   payload
     */
    override fun resolve(event: EventMessage): Set<Tag> {
        val payload = event.payload() ?: return emptySet()
        return payload::class
            .memberProperties
            .flatMap { property ->
                val annotations = eventTags(property)
                val value = if (annotations.isEmpty()) null else valueOf(property, payload)
                val elements = if (value is Iterable<*>) value.filterNotNull() else listOfNotNull(value)
                annotations.distinct().flatMap { annotation ->
                    elements.map { Tag.of(annotation.key.ifBlank { property.name }, it.toString()) }
                }
            }
            .toSet()
    }

    /**
     * Reads the boxed Kotlin value of the tagged [property], or `null` when that value is null.
     *
     * For a nullable property the JVM value is read first: kotlin-reflect boxes the null JVM value of a nullable
     * value-class property over a reference type into a value-class instance that wraps null, so the boxed value alone
     * cannot tell a null property from a set one. A non-nullable property is read once through kotlin-reflect, because
     * a non-nullable value class over a nullable type can hold a real value whose JVM value is null.
     */
    private fun valueOf(property: KProperty1<out Any, *>, payload: Any): Any? {
        property.isAccessible = true
        return if (property.returnType.isMarkedNullable && hasNullJvmValue(property, payload)) {
            null
        } else {
            property.getter.call(payload)
        }
    }

    /** Reads the JVM value of [property] through its Java getter, or through its field when it has no getter. */
    private fun hasNullJvmValue(property: KProperty1<out Any, *>, payload: Any): Boolean {
        val getter = property.javaGetter
        val field = property.javaField
        return when {
            getter != null -> getter.invoke(payload) == null
            field != null -> field.get(payload) == null
            else -> false
        }
    }

    private fun eventTags(property: KProperty1<out Any, *>): List<EventTag> = buildList {
        addAll(property.annotations.filterIsInstance<EventTag>())
        property.javaField?.getAnnotationsByType(EventTag::class.java)?.let { addAll(it) }
        property.javaGetter?.getAnnotationsByType(EventTag::class.java)?.let { addAll(it) }
    }
}
