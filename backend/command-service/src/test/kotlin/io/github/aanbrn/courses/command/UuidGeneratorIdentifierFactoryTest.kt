// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.contracts.kernel.UuidGenerator
import io.kotest.matchers.collections.shouldBeStrictlyIncreasing
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.util.ServiceLoader
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import org.axonframework.common.IdentifierFactory
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * Specification of what the service hands to Axon as its identifier factory: exactly one registration, the project
 * factory, no variant of the generator behind it, and identifiers that are time-ordered UUIDv7 in their canonical text.
 *
 * Every test has a block body: a test that returns a value other than `Unit` is silently skipped by JUnit.
 */
@Tag("IDEM-04")
class UuidGeneratorIdentifierFactoryTest {

    private val factory = UuidGeneratorIdentifierFactory()

    @Test
    fun `the service registers exactly one identifier factory, the project factory, and Axon resolves to it`() {
        val registered = ServiceLoader.load(IdentifierFactory::class.java).map { it.javaClass }

        registered shouldBe listOf(UuidGeneratorIdentifierFactory::class.java)
        IdentifierFactory.getInstance().javaClass shouldBe UuidGeneratorIdentifierFactory::class.java
    }

    @Test
    fun `the service registers no UuidGenerator variant, so Axon and project code draw from the UUIDv7 default`() {
        ServiceLoader.load(UuidGenerator::class.java).toList() shouldHaveSize 0
    }

    @Test
    fun `an identifier is the canonical lower-case text of a UUIDv7 with the IETF variant`() {
        val identifier = factory.generateIdentifier()

        val uuid = UUID.fromString(identifier)
        uuid.version() shouldBe UUID_VERSION_7
        uuid.variant() shouldBe IETF_VARIANT
        uuid.toString() shouldBe identifier
    }

    @Test
    fun `identifiers are time-ordered, each one sorting after the one before`() {
        val identifiers = List(SEQUENTIAL_DRAWS) { factory.generateIdentifier() }

        identifiers.shouldBeStrictlyIncreasing()
    }

    @Test
    fun `identifiers drawn by eight threads at once are pairwise distinct`() {
        val drawn = inParallel { List(DRAWS_PER_THREAD) { factory.generateIdentifier() } }.flatten()

        drawn shouldHaveSize THREADS * DRAWS_PER_THREAD
        drawn.toSet() shouldHaveSize THREADS * DRAWS_PER_THREAD
    }

    /** Runs [task] in each of [THREADS] threads, all released at once behind a latch, and returns their results. */
    private fun <T> inParallel(task: () -> T): List<T> {
        val pool = Executors.newFixedThreadPool(THREADS)
        try {
            val start = CountDownLatch(1)
            val results =
                List(THREADS) {
                    pool.submit(
                        Callable {
                            start.await()
                            task()
                        },
                    )
                }
            start.countDown()
            return results.map { it.get() }
        } finally {
            pool.shutdownNow()
        }
    }

    private companion object {
        const val UUID_VERSION_7 = 7
        const val IETF_VARIANT = 2
        const val SEQUENTIAL_DRAWS = 5_000
        const val THREADS = 8
        const val DRAWS_PER_THREAD = 5_000
    }
}
