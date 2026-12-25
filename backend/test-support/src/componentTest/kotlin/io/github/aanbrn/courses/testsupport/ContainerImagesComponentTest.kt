// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.testsupport

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * Proves that the property names `ContainerImageArguments` of build-logic writes are the ones [ContainerImages] reads.
 *
 * The two builds share no code, so each spells the names itself. The suite gets its properties from the real
 * `courses.test-suites` convention, so a name that changes on one side alone fails here. Without this test, an external
 * Axon Server address that nobody reads would go unnoticed: the tests would start a container of their own and pass.
 */
class ContainerImagesComponentTest {
    @Test
    fun `the suite is given exactly the properties that ContainerImages reads, and the Ryuk image`() {
        val given = System.getProperties().stringPropertyNames().filter { it.startsWith("courses.") }.toSet()
        // Reflection, so that a constant added later is compared too.
        val read = ContainerImages::class.java.fields.map { it.get(null) }.filterIsInstance<String>().toSet()

        given shouldBe read + RYUK_PROPERTY
    }

    private companion object {
        /** No test reads it. `ContainerImageArguments` of build-logic says why it is given. */
        const val RYUK_PROPERTY = "courses.image.ryuk"
    }
}
