// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * Property tests of the idempotency key: its text is the canonical lower-case UUID, and only that text parses.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
class IdempotencyKeyTest {

    @Test
    fun `every key survives a round trip through its text`() {
        runBlocking<Unit> {
            checkAll(Arb.idempotencyKey()) { key -> IdempotencyKey.parse(key.toString()) shouldBe key }
        }
    }

    @Test
    fun `the text of a key is the canonical lower-case UUID`() {
        runBlocking<Unit> {
            checkAll(Arb.idempotencyKey()) { key ->
                key.toString() shouldBe key.value.toString()
                key.toString() shouldBe key.toString().lowercase()
            }
        }
    }

    @Test
    fun `upper-case UUID text is rejected`() {
        runBlocking<Unit> {
            checkAll(Arb.idempotencyKey().filter { it.toString().uppercase() != it.toString() }) { key ->
                shouldThrow<IllegalArgumentException> { IdempotencyKey.parse(key.toString().uppercase()) }
            }
        }
    }

    @Test
    fun `brace-wrapped UUID text is rejected`() {
        runBlocking<Unit> {
            checkAll(Arb.idempotencyKey()) { key ->
                shouldThrow<IllegalArgumentException> { IdempotencyKey.parse("{$key}") }
            }
        }
    }

    @Test
    fun `text that is not a UUID or a UUID in a short form is rejected`() {
        listOf("", "not-a-key", "1-1-1-1-1", "00000000000000000000000000000001").forEach { text ->
            shouldThrow<IllegalArgumentException> { IdempotencyKey.parse(text) }
        }
    }

    @Test
    @Tag("IDEM-04")
    fun `a random key is a version 7 UUID with the IETF variant and no two random keys are equal`() {
        val keys = List(RANDOM_KEYS) { IdempotencyKey.random() }

        keys.forEach {
            it.value.version() shouldBe UUID_VERSION_7
            it.value.variant() shouldBe IETF_VARIANT
        }
        keys.toSet().size shouldBe RANDOM_KEYS
        IdempotencyKey.random() shouldNotBe IdempotencyKey.random()
    }

    @Test
    @Tag("IDEM-04")
    fun `random keys of one millisecond are not counter steps of each other, so a seen key reveals no other key`() {
        val neighbours = sameMillisecondNeighbours(NEIGHBOUR_PAIRS) { IdempotencyKey.random().value }

        neighbours.forEach { (first, second) -> (second isCounterStepOf first) shouldBe false }
    }

    private companion object {
        const val RANDOM_KEYS = 1_000
        const val NEIGHBOUR_PAIRS = 300

        fun Arb.Companion.idempotencyKey(): Arb<IdempotencyKey> =
            Arb.bind(Arb.long(), Arb.long()) { most, least -> IdempotencyKey(UUID(most, least)) }
    }
}
