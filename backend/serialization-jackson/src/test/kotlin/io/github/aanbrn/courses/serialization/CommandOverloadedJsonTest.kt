// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.serialization

import io.github.aanbrn.courses.contracts.commands.CommandOverloaded
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * The details of the overload failure cross the Axon Server hop as JSON, so they must be readable by the mapper that
 * writes them even though they carry a constant `code` next to the constructor property.
 */
class CommandOverloadedJsonTest {
    private val mapper = coursesJsonMapper()

    @Test
    fun `the overload details write their code and the attempts`() {
        mapper.writeValueAsString(CommandOverloaded(attempts = 26)) shouldBe
            """{"attempts":26,"code":"command-overloaded"}"""
    }

    @Test
    fun `the overload details round trip unchanged although the code is not a constructor property`() {
        val details = CommandOverloaded(attempts = 26)

        val read = mapper.readValue(mapper.writeValueAsString(details), CommandOverloaded::class.java)

        read shouldBe details
    }
}
