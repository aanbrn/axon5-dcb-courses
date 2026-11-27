// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * The numbering and the bounded memory of [AttemptCounter]: attempts count up per command, and the command kept longest
 * is dropped first.
 */
class AttemptCounterTest {
    @Test
    fun `a call outside a command is always attempt 1`() {
        val counter = AttemptCounter()

        counter.next(commandId = null, retryExpected = true) shouldBe 1
        counter.next(commandId = null, retryExpected = true) shouldBe 1
        counter.next(commandId = null, retryExpected = false) shouldBe 1
    }

    @Test
    fun `a conflicting command is numbered up and starts again once an attempt ends without a retry`() {
        val counter = AttemptCounter()

        counter.next("a", retryExpected = true) shouldBe 1
        counter.next("a", retryExpected = true) shouldBe 2
        counter.next("a", retryExpected = true) shouldBe 3
        counter.next("a", retryExpected = false) shouldBe 4
        counter.next("a", retryExpected = true) shouldBe 1
    }

    @Test
    fun `the command kept longest is dropped when more commands are kept than the capacity`() {
        val counter = AttemptCounter(capacity = 2)

        counter.next("a", retryExpected = true) shouldBe 1
        counter.next("b", retryExpected = true) shouldBe 1
        counter.next("c", retryExpected = true) shouldBe 1

        counter.next("b", retryExpected = true) shouldBe 2
        counter.next("a", retryExpected = true) shouldBe 1
    }

    @Test
    fun `retrying a command that is already kept does not drop another one`() {
        val counter = AttemptCounter(capacity = 2)

        counter.next("a", retryExpected = true) shouldBe 1
        counter.next("a", retryExpected = true) shouldBe 2
        counter.next("b", retryExpected = true) shouldBe 1

        counter.next("a", retryExpected = true) shouldBe 3
        counter.next("b", retryExpected = true) shouldBe 2
    }

    @Test
    fun `peeking names the running attempt without ending it`() {
        val counter = AttemptCounter()

        counter.peek("a") shouldBe 1
        counter.peek("a") shouldBe 1
        counter.next("a", retryExpected = true) shouldBe 1
        counter.peek("a") shouldBe 2
        counter.next("a", retryExpected = false) shouldBe 2
        counter.peek("a") shouldBe 1
    }
}
