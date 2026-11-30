// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.util.UUID
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * Specification of how a process selects its UUID generator: the UUIDv7 default, one registered variant that replaces
 * it, and the refusal of two.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
@Tag("IDEM-04")
class UuidGeneratorTest {

    @Test
    fun `without a registered variant the generator of a process is the UUIDv7 default`() {
        UuidGenerator.select(emptyList()) shouldBe Version7UuidGenerator
    }

    @Test
    fun `one registered variant replaces the default`() {
        val variant = FirstVariant()

        UuidGenerator.select(listOf(variant)) shouldBe variant
    }

    @Test
    fun `two registered variants are refused and the message names both of them`() {
        val failure =
            shouldThrow<IllegalStateException> { UuidGenerator.select(listOf(FirstVariant(), SecondVariant())) }

        failure.message.orEmpty() shouldContain FirstVariant::class.java.name
        failure.message.orEmpty() shouldContain SecondVariant::class.java.name
    }

    @Test
    fun `the kernel registers no variant, so the generator of its own tests is the default`() {
        UuidGenerator.instance shouldBe Version7UuidGenerator
    }

    private class FirstVariant : UuidGenerator {
        override fun timeOrdered(): UUID = UUID(0, 1)

        override fun unguessable(): UUID = UUID(0, 2)
    }

    private class SecondVariant : UuidGenerator {
        override fun timeOrdered(): UUID = UUID(0, 3)

        override fun unguessable(): UUID = UUID(0, 4)
    }
}
