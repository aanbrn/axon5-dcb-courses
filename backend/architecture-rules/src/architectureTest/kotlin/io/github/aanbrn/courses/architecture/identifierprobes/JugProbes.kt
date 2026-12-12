// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.identifierprobes

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.uuid.Generators
import com.fasterxml.uuid.NoArgGenerator as Generator
import java.util.UUID

/*
 * Compiled probes of the Java UUID Generator (JUG) rule of `IdentifierArchitectureTest` (ADR-0025). The rule reports a
 * class that depends on a class of `com.fasterxml.uuid`, so each probe is a class of its own and a report names it.
 */

/** Uses a JUG class through an import: reported. */
internal class ImportedJugUse {
    fun generate(): UUID = Generators.timeBasedEpochRandomGenerator().generate()
}

/** Uses a JUG class through its package name: reported. */
internal class QualifiedJugUse {
    fun generate(): UUID = com.fasterxml.uuid.Generators.randomBasedGenerator().generate()
}

/** Uses a JUG class through an import under another name: reported. */
internal class RenamedJugUse(private val generator: Generator) {
    fun generate(): UUID = generator.generate()
}

/** Uses a Jackson class: not reported, the package `com.fasterxml.jackson` is not the generator's. */
internal class JacksonUse(@param:JsonProperty("value") val value: String)
