// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.identifierprobes

import org.axonframework.common.DefaultIdentifierFactory
import org.axonframework.common.IdentifierFactory

/*
 * Compiled probes of the `IdentifierFactory` rule of `IdentifierArchitectureTest` (ADR-0025). The probe test imports
 * this package and asserts which declarations the rule reports, so every positive form below must be reported and every
 * negative form must not. A probe keeps the form that a regular expression over the source text missed.
 */

internal typealias AliasedIdentifierFactory = IdentifierFactory

/** A subclass with a name: reported. */
internal class NamedFactory : IdentifierFactory() {
    override fun generateIdentifier(): String = "named"
}

/** A subclass of Axon's default factory, which reaches `IdentifierFactory` through one more step: reported. */
internal class DerivedFactory : DefaultIdentifierFactory()

/** A subclass whose constructor has a parameter with a default value: reported. */
internal class SeededFactory(val seed: Long = 1L) : IdentifierFactory() {
    override fun generateIdentifier(): String = "seeded$seed"
}

/** A subclass whose constructor parameter carries an annotation: reported. */
internal class AnnotatedFactory(@JvmField val value: Int) : IdentifierFactory() {
    override fun generateIdentifier(): String = "annotated$value"
}

/** A subclass written through a typealias of the supertype: reported. */
internal class AliasedFactory : AliasedIdentifierFactory() {
    override fun generateIdentifier(): String = "aliased"
}

/**
 * Holds an anonymous subclass in a property, so the class that holds the property is the declaration that a report
 * names.
 */
internal class AnonymousInProperty : () -> IdentifierFactory {
    private val factory: IdentifierFactory =
        object : IdentifierFactory() {
            override fun generateIdentifier(): String = "property"
        }

    override fun invoke(): IdentifierFactory = factory
}

/** The target of [anonymousAsArgument]: it takes any factory and uses it. */
internal fun use(factory: IdentifierFactory): String = factory.generateIdentifier()

/** An anonymous subclass passed as an argument to a call: reported (WR-12). */
internal fun anonymousAsArgument(): String =
    use(
        object : IdentifierFactory() {
            override fun generateIdentifier(): String = "argument"
        },
    )

/** An anonymous subclass as the default value of a constructor property: reported (WR-12). */
internal class AnonymousAsDefault(
    private val factory: IdentifierFactory =
        object : IdentifierFactory() {
            override fun generateIdentifier(): String = "default"
        },
) : () -> IdentifierFactory {
    override fun invoke(): IdentifierFactory = factory
}

/** An anonymous subclass built inside a lambda: reported (WR-12). */
internal fun anonymousInLambda(): () -> IdentifierFactory = {
    object : IdentifierFactory() {
        override fun generateIdentifier(): String = "lambda"
    }
}

/** Holds a factory: not reported, it does not subclass the type. */
internal class HoldsFactory(private val factory: IdentifierFactory) : () -> IdentifierFactory {
    override fun invoke(): IdentifierFactory = factory
}

/** Returns the factory of the JVM: not reported, a call of `getInstance` makes no subclass. */
internal fun returnsInstance(): IdentifierFactory = IdentifierFactory.getInstance()

/** Instantiates a subclass: not reported here, the subclass is reported where it is declared. */
internal fun instantiates(): IdentifierFactory = NamedFactory()

/**
 * The name of the class that the top-level functions of this file compile into, read from an object that it encloses,
 * so the probe test names the functions by a reference and not by a typed class name.
 */
internal val IDENTIFIER_FACTORY_PROBES_FILE: String = object {}.javaClass.enclosingClass.name
