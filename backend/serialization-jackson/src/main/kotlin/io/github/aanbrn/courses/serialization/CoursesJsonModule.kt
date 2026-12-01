// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.serialization

import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.contracts.kernel.TypedId
import io.github.aanbrn.courses.contracts.kernel.TypedIdCompanion
import tools.jackson.core.JsonParser
import tools.jackson.core.JsonToken
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.ValueDeserializer
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.module.SimpleModule
import tools.jackson.databind.ser.std.StdConvertingSerializer
import tools.jackson.databind.ser.std.ToStringSerializer
import tools.jackson.databind.util.StdConverter
import tools.jackson.module.kotlin.KotlinModule

/**
 * The one Jackson 3 module for the value types of the contracts, shared by the Axon converter and the BFF REST layer.
 *
 * Entity IDs, a [RejectionCode], a [StudentName] and a [CourseName] are written through `toString()`, which is their
 * wire form: the canonical TypeID for an ID and the plain text for a code or a name. A [Capacity] is written as a bare
 * JSON number. They are read back through [TypedIdCompanion.parse] and the constructors of [RejectionCode],
 * [StudentName], [CourseName] and [Capacity], so a malformed or wrong-prefix ID, a code that is not lower-case
 * kebab-case, a name that breaks its rules or a capacity outside its bounds fails deserialisation (D-14). A name is
 * never trimmed on the way in: a stored or sent name is already trimmed, and one that is not breaks the rule instead of
 * being repaired silently. An ID, a code or a name is read only from a JSON string, never from a number, a boolean, an
 * object or an array, and a capacity only from an integer JSON number, never from text or a fraction. A failure is
 * reported through the [DeserializationContext] as an `InvalidFormatException` that names the value and the target type
 * and keeps the original `IllegalArgumentException` as its cause. The module knows the kernel only: polymorphic results
 * carry their own `@JsonTypeInfo` on the contract type.
 *
 * These types are registered as values, not as map keys. As a map key, jackson-module-kotlin unboxes a value class, so
 * an entity ID key is written as its raw UUID, not as its TypeID, and is read back from that UUID; a key in the TypeID
 * form is rejected. `JsonRoundTripTest` pins this behaviour. The wire form of an ID key is an open decision, taken with
 * an ADR in the phase whose contract first holds an ID-keyed map. The TypeID form needs both directions:
 * `addKeySerializer` through `toString()` and `addKeyDeserializer` through [TypedIdCompanion.parse], reporting a
 * rejected key through the context's `weirdKeyException`. A key deserializer alone would read TypeID keys while the
 * Kotlin module still writes UUID keys.
 */
class CoursesJsonModule : SimpleModule("courses") {
    init {
        typedId(CourseId::class.java, CourseId)
        typedId(StudentId::class.java, StudentId)
        addSerializer(RejectionCode::class.java, ToStringSerializer.instance)
        addDeserializer(
            RejectionCode::class.java,
            FromStringDeserializer(RejectionCode::class.java) { RejectionCode(it) },
        )
        // The string goes through the validating constructor, not `of`: a stored or sent name is already trimmed, and
        // one that is not breaks the rule instead of being repaired silently.
        addSerializer(StudentName::class.java, ToStringSerializer.instance)
        addDeserializer(StudentName::class.java, FromStringDeserializer(StudentName::class.java) { StudentName(it) })
        addSerializer(CourseName::class.java, ToStringSerializer.instance)
        addDeserializer(CourseName::class.java, FromStringDeserializer(CourseName::class.java) { CourseName(it) })
        addSerializer(Capacity::class.java, StdConvertingSerializer(Capacity::class.java, CapacityToNumber))
        addDeserializer(Capacity::class.java, CapacityDeserializer)
    }

    private fun <T : TypedId> typedId(type: Class<T>, companion: TypedIdCompanion<T>) {
        addSerializer(type, ToStringSerializer.instance)
        addDeserializer(type, FromStringDeserializer(type, companion::parse))
    }
}

/**
 * Reads a value of [target] from its JSON string with [parse], and reports text that [parse] rejects through the
 * deserialization context, which is Jackson's own idiom for types that are read from a string.
 *
 * Only a JSON string is read, like [CapacityDeserializer] reads only an integer number: a number, a boolean, an object
 * or an array is not text and is refused by the context's own unexpected-token handling, so `5` never becomes the name
 * `"5"`.
 */
private class FromStringDeserializer<T : Any>(private val target: Class<T>, private val parse: (String) -> T) :
    ValueDeserializer<T>() {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): T {
        if (p.currentToken() != JsonToken.VALUE_STRING) {
            return target.cast(ctxt.handleUnexpectedToken(target, p))
        }
        val text = p.string
        try {
            return parse(text)
        } catch (failure: IllegalArgumentException) {
            throw ctxt.weirdStringException(text, target, failure.message.orEmpty()).withCause(failure)
        }
    }
}

/** Converts a [Capacity] to the bare number it is written as; Jackson writes that number. */
private object CapacityToNumber : StdConverter<Capacity, Int>() {
    override fun convert(value: Capacity): Int = value.value
}

/**
 * Reads a [Capacity] from an integer JSON number through its validating constructor.
 *
 * Text, a fraction, a boolean or an array is not a capacity and is refused by the context's own unexpected-token
 * handling; a number the constructor rejects is reported like any other invalid value, with the original
 * `IllegalArgumentException` as cause.
 */
private object CapacityDeserializer : ValueDeserializer<Capacity>() {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Capacity {
        if (p.currentToken() != JsonToken.VALUE_NUMBER_INT) {
            return ctxt.handleUnexpectedToken(Capacity::class.java, p) as Capacity
        }
        val number = p.intValue
        try {
            return Capacity(number)
        } catch (failure: IllegalArgumentException) {
            throw ctxt.weirdNumberException(number, Capacity::class.java, failure.message.orEmpty()).withCause(failure)
        }
    }
}

/**
 * Builds the mapper for the contracts: the Kotlin module for constructors and `data object`s, and [CoursesJsonModule].
 *
 * Default typing stays off, so only types that declare `@JsonTypeInfo` themselves are polymorphic.
 *
 * @return a new, fully configured [JsonMapper]
 */
fun coursesJsonMapper(): JsonMapper =
    JsonMapper.builder().addModule(KotlinModule.Builder().build()).addModule(CoursesJsonModule()).build()
