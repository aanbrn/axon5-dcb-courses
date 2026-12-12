// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.identifierprobes

import java.util.UUID
import java.util.UUID.randomUUID
import kotlin.uuid.Uuid as Id
import kotlin.uuid.Uuid
import kotlin.uuid.Uuid.Companion as Factories
import kotlin.uuid.Uuid.Companion
import kotlin.uuid.Uuid.Companion.generateV4

/*
 * Compiled probes of the forms that need an import of their own (ADR-0025). Imports are per file, so every spelling
 * that depends on one sits here. The compiler resolves each of them to the same call of the same method, which is what
 * the rule reads. The star import of the companion (`import kotlin.uuid.Uuid.Companion.*`, WR-13 route 1) has no probe:
 * the Kotlin compiler rejects it (`CANNOT_ALL_UNDER_IMPORT_FROM_SINGLETON`, "Cannot import on demand from object
 * 'Companion'"), so a star-imported `random()` cannot occur in production code either. `importedMember` is its nearest
 * compilable spelling and compiles to the same call as `Uuid.generateV4()`.
 */

/** A JDK factory imported as a function name: reported. */
internal fun importedFunction(): UUID = randomUUID()

/** `Uuid` imported under another name: reported. */
internal fun renamedClass(): Uuid = Id.random()

/** The companion imported plainly and used as `Companion.random()`, WR-13 route 2: reported. */
internal fun importedCompanion(): Uuid = Companion.random()

/** The companion imported under another name: reported. */
internal fun renamedCompanion(): Uuid = Factories.random()

/** A factory of the companion imported by its member name and called by the bare name: reported. */
internal fun importedMember(): Uuid = generateV4()

/** Decodes a text through the renamed class: not reported. */
internal fun renamedDecoding(): Uuid = Id.parse("00000000-0000-7000-8000-000000000000")

/** The name of the file class of this file, so a probe test names the probes by a reference. */
internal val ALIAS_PROBES_FILE: String = object {}.javaClass.enclosingClass.name
