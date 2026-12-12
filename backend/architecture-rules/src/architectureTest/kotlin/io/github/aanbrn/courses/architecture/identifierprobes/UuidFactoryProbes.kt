// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.identifierprobes

import java.util.UUID
import java.util.function.Supplier
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/*
 * Compiled probes of the UUID factory rule of `IdentifierArchitectureTest` (ADR-0025). The probe test asserts which
 * declarations the rule reports. A function that carries a factory call is reported and a function that only decodes or
 * builds from raw bits is not. Every probe returns what it builds. The forms that need an import of their own are in
 * `AliasProbes.kt`.
 */

internal typealias UuidAlias = Uuid

/** The JDK's random factory as a method reference: reported. */
internal fun methodReference(): () -> UUID = UUID::randomUUID

/** The method reference where a `Supplier` is expected: reported. */
internal fun supplierReference(): Supplier<UUID> = Supplier(UUID::randomUUID)

/** The JDK's name-based factory: reported. */
internal fun nameBased(): UUID = UUID.nameUUIDFromBytes(ByteArray(0))

/** Kotlin's random factory: reported. */
internal fun kotlinRandom(): Uuid = Uuid.random()

/** Kotlin's version 4 factory: reported. */
internal fun kotlinV4(): Uuid = Uuid.generateV4()

/** Kotlin's version 7 factory: reported. */
internal fun kotlinV7(): Uuid = Uuid.generateV7()

/**
 * Kotlin's version 7 factory with a given instant: reported. The compiler asks for the opt-in: "This declaration needs
 * opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi'".
 */
@OptIn(ExperimentalUuidApi::class)
internal fun kotlinV7At(): Uuid = Uuid.generateV7NonMonotonicAt(Instant.fromEpochMilliseconds(0))

/** A factory called through the companion as a receiver scope, WR-13 route 3: reported. */
internal fun receiverScope(): Uuid = with(Uuid) { random() }

/** A factory called through a typealias of `Uuid`: reported. */
internal fun throughTypealias(): Uuid = UuidAlias.random()

/** A factory called on the companion held in a variable: reported. */
internal fun companionInVariable(): Uuid {
    val companion = Uuid
    return companion.random()
}

/** A factory call inside a lambda: reported. */
internal fun inLambda(): () -> Uuid = { Uuid.random() }

/** A factory call as the default value of a parameter: reported. */
internal fun inDefaultValue(id: Uuid = Uuid.random()): Uuid = id

/** A factory call in a top-level property initializer: reported by the file class that holds the property. */
internal val inPropertyInitializer: Uuid = Uuid.random()

/** Reads the property of [inPropertyInitializer]: not reported, a read of a stored value is no call of a factory. */
internal fun readsProperty(): Uuid = inPropertyInitializer

/** Decodes a text with the JDK: not reported. */
internal fun jdkDecoding(): UUID = UUID.fromString("00000000-0000-7000-8000-000000000000")

/** Builds a JDK UUID from raw bits: not reported. */
internal fun jdkRawBits(): UUID = UUID(0L, 0L)

/** Decodes a text with Kotlin: not reported. */
internal fun kotlinParse(): Uuid = Uuid.parse("00000000-0000-7000-8000-000000000000")

/** Builds a Kotlin UUID from raw bits: not reported. */
internal fun kotlinFromLongs(): Uuid = Uuid.fromLongs(0L, 0L)

/** Reads the nil constant: not reported. */
internal fun kotlinNil(): Uuid = Uuid.NIL

/** Names a forbidden call in a string: not reported, a string is no call. */
internal fun namesTheCall(suffix: String): String = "java.util.UUID.randomUUID() and Uuid.random() $suffix"

/** A function of the project whose name resembles a factory: not reported. */
internal fun randomUuids(): List<String> = emptyList()

/** The name of the file class of this file, so a probe test names the probes by a reference. */
internal val UUID_FACTORY_PROBES_FILE: String = object {}.javaClass.enclosingClass.name
