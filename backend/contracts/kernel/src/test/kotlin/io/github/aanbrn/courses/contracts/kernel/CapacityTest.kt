// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

/**
 * Tests of the capacity bounds (D-15).
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class CapacityTest {

    @Test
    fun `the bounds are one and one thousand`() {
        Capacity.MIN shouldBe 1
        Capacity.MAX shouldBe 1000
    }

    @Test
    fun `the smallest and the largest capacity are accepted`() {
        Capacity(1).value shouldBe 1
        Capacity(1000).value shouldBe 1000
    }

    @Test
    fun `zero, a negative number and one past the maximum are rejected`() {
        listOf(0, -1, 1001, Int.MIN_VALUE, Int.MAX_VALUE).forEach { number ->
            shouldThrow<IllegalArgumentException> { Capacity(number) }.message.orEmpty() shouldContain "1"
        }
    }

    @Test
    fun `every number inside the bounds is accepted unchanged`() {
        runBlocking<Unit> {
            checkAll(Arb.int(Capacity.MIN..Capacity.MAX)) { number -> Capacity(number).value shouldBe number }
        }
    }

    @Test
    fun `every number outside the bounds is rejected`() {
        runBlocking<Unit> {
            checkAll(Arb.int().filter { it !in Capacity.MIN..Capacity.MAX }) { number ->
                shouldThrow<IllegalArgumentException> { Capacity(number) }
            }
        }
    }

    @Test
    fun `a capacity prints as its number`() {
        Capacity(30).toString() shouldBe "30"
    }
}
