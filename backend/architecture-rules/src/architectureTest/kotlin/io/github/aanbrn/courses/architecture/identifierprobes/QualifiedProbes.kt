// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.identifierprobes

/*
 * Compiled probes of the spellings that name the package of a type or a method (ADR-0025). The file imports none of
 * those names, because a qualifier is redundant next to an import of the same name. The compiler resolves each spelling
 * to the same class or call as its imported twin, which is what the rules read.
 */

/** A subclass named with its package: reported. */
internal class QualifiedFactory : org.axonframework.common.IdentifierFactory() {
    override fun generateIdentifier(): String = "qualified"
}

/** The JDK's random factory, written with the package: reported. */
internal fun qualifiedRandomUuid(): java.util.UUID = java.util.UUID.randomUUID()

/** Uses a JUG class through its package name: reported. */
internal class QualifiedJugUse : () -> java.util.UUID {
    override fun invoke(): java.util.UUID = com.fasterxml.uuid.Generators.randomBasedGenerator().generate()
}

/**
 * The name of the class that the top-level functions of this file compile into, read from an object that it encloses,
 * so the probe test names the functions by a reference and not by a typed class name.
 */
internal val QUALIFIED_PROBES_FILE: String = object {}.javaClass.enclosingClass.name
