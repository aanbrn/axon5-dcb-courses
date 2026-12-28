// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.retry

import io.axoniq.framework.axonserver.connector.configuration.AxonServerConfigurationEnhancer
import io.github.aanbrn.courses.command.CommandServiceConfigurationEnhancer
import io.github.aanbrn.courses.command.capture.DecisionRecorder
import io.github.aanbrn.courses.command.capture.registerDecisionRecorder
import io.github.aanbrn.courses.contracts.commands.CommandOverloaded
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldNotBeInstanceOf
import java.time.Duration
import java.util.SplittableRandom
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.axonframework.common.AxonNonTransientException
import org.axonframework.common.ExceptionUtils
import org.axonframework.common.infra.FilesystemStyleComponentDescriptor
import org.axonframework.eventsourcing.configuration.EventSourcingConfigurer
import org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.inmemory.InMemoryEventStorageEngine
import org.axonframework.messaging.commandhandling.CommandBus
import org.axonframework.messaging.commandhandling.CommandHandler
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.commandhandling.CommandResultMessage
import org.axonframework.messaging.commandhandling.GenericCommandMessage
import org.axonframework.messaging.commandhandling.GenericCommandResultMessage
import org.axonframework.messaging.core.MessageType
import org.axonframework.messaging.core.QualifiedName
import org.axonframework.messaging.core.retry.FilteringRetryPolicy
import org.axonframework.messaging.core.retry.RetryPolicy
import org.axonframework.messaging.core.unitofwork.ProcessingContext
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * The retry of conflicting commands, driven through a [ConflictRetryingCommandBus] over a bus that fails on demand.
 *
 * The jitter source is seeded and the delays are 1 ms at most, so no test depends on timing: the assertions count
 * dispatches and read the failure, never a clock. Every test has a block body, because JUnit silently skips a test that
 * returns a value other than `Unit`.
 */
class ConflictRetryTest {
    private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
    private val command = GenericCommandMessage(MessageType("retry-test"), "payload")
    private val result = GenericCommandResultMessage(MessageType("retry-test-result"), "done")

    @AfterEach
    fun stopExecutor() {
        executor.shutdownNow()
    }

    private fun policyOf(maxRetries: Int): RetryPolicy =
        conflictRetryPolicy(
            ConflictRetryProperties(Duration.ofMillis(1), Duration.ofMillis(1), maxRetries),
            SplittableRandom(SEED),
        )

    private fun busFor(maxRetries: Int, bus: CommandBus): ConflictRetryingCommandBus =
        ConflictRetryingCommandBus(bus, policyOf(maxRetries), executor)

    private fun failureOf(future: CompletableFuture<*>): Throwable =
        shouldThrow<ExecutionException> { future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }.cause.shouldNotBeNull()

    @Test
    @Tag("SUBS-07")
    fun `a command that conflicts on every attempt is dispatched maxRetries plus one times and ends in an overload`() {
        val bus = ScriptedBus { CompletableFuture.failedFuture(CompletionException(conflict())) }

        val failure = failureOf(busFor(MAX_RETRIES, bus).dispatch(command, null))

        bus.dispatches.get() shouldBe MAX_RETRIES + 1
        val overload = failure.shouldBeInstanceOf<CommandOverloadedException>()
        val details = overload.getDetails(CommandOverloaded::class.java).get()
        details.attempts shouldBe MAX_RETRIES + 1
        details.code shouldBe "command-overloaded"
    }

    @Test
    fun `with no retries the first conflict is translated at once after a single dispatch`() {
        val bus = ScriptedBus { CompletableFuture.failedFuture(CompletionException(conflict())) }

        val failure = failureOf(busFor(maxRetries = 0, bus).dispatch(command, null))

        bus.dispatches.get() shouldBe 1
        failure
            .shouldBeInstanceOf<CommandOverloadedException>()
            .getDetails(CommandOverloaded::class.java)
            .get()
            .attempts shouldBe 1
    }

    @Test
    fun `a failure that is not a conflict is dispatched once and reaches the caller untranslated`() {
        val failure = IllegalStateException("not a conflict")
        val bus = ScriptedBus { CompletableFuture.failedFuture(failure) }

        failureOf(busFor(MAX_RETRIES, bus).dispatch(command, null)) shouldBe failure

        bus.dispatches.get() shouldBe 1
    }

    @Test
    @Tag("SUBS-07")
    fun `a command that conflicts twice and then succeeds returns the success after three dispatches`() {
        val bus = ScriptedBus { dispatch ->
            if (dispatch <= 2) CompletableFuture.failedFuture(CompletionException(conflict()))
            else CompletableFuture.completedFuture(result)
        }

        val outcome = busFor(MAX_RETRIES, bus).dispatch(command, null).get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        bus.dispatches.get() shouldBe 3
        outcome.payload() shouldBe "done"
    }

    @Test
    fun `a command that succeeds at once is dispatched once and returns its result`() {
        val bus = ScriptedBus { CompletableFuture.completedFuture(result) }

        val outcome = busFor(MAX_RETRIES, bus).dispatch(command, null).get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        bus.dispatches.get() shouldBe 1
        outcome.payload() shouldBe "done"
    }

    @Test
    fun `a command that conflicts maxRetries times and then succeeds returns the success of its last allowed dispatch`() {
        val bus = ScriptedBus { dispatch ->
            if (dispatch <= MAX_RETRIES) CompletableFuture.failedFuture(CompletionException(conflict()))
            else CompletableFuture.completedFuture(result)
        }

        val outcome = busFor(MAX_RETRIES, bus).dispatch(command, null).get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        bus.dispatches.get() shouldBe MAX_RETRIES + 1
        outcome.payload() shouldBe "done"
    }

    @Test
    fun `a conflict that the bus throws instead of returning is retried like a returned one`() {
        val bus = ScriptedBus { dispatch ->
            if (dispatch <= 2) throw conflict()
            CompletableFuture.completedFuture(result)
        }

        val outcome = busFor(MAX_RETRIES, bus).dispatch(command, null).get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        bus.dispatches.get() shouldBe 3
        outcome.payload() shouldBe "done"
    }

    @Test
    fun `a failure that is not a conflict ends the retries and reaches the caller untranslated`() {
        val failure = IllegalStateException("not a conflict")
        val bus = ScriptedBus { dispatch ->
            if (dispatch == 1) CompletableFuture.failedFuture(CompletionException(conflict()))
            else CompletableFuture.failedFuture(failure)
        }

        failureOf(busFor(MAX_RETRIES, bus).dispatch(command, null)) shouldBe failure

        bus.dispatches.get() shouldBe 2
    }

    @Test
    fun `a wrapper with a cause is removed before the policy judges the failure`() {
        val failure = IllegalStateException("not a conflict")
        val bus = ScriptedBus { CompletableFuture.failedFuture(CompletionException(failure)) }
        val judged = mutableListOf<Throwable>()
        val policy =
            FilteringRetryPolicy(policyOf(MAX_RETRIES)) {
                judged += it
                false
            }

        failureOf(ConflictRetryingCommandBus(bus, policy, executor).dispatch(command, null)) shouldBe failure

        judged.single() shouldBeSameInstanceAs failure
    }

    @Test
    fun `a wrapper without a cause reaches the caller as it is after a single dispatch`() {
        val failure = CompletionException("not a conflict", null)
        val bus = ScriptedBus { CompletableFuture.failedFuture(failure) }

        failureOf(busFor(MAX_RETRIES, bus).dispatch(command, null)) shouldBeSameInstanceAs failure

        bus.dispatches.get() shouldBe 1
    }

    @Test
    fun `a wrapper without a cause that ends a retry reaches the caller as it is`() {
        val failure = CompletionException("not a conflict", null)
        val bus = ScriptedBus { dispatch ->
            CompletableFuture.failedFuture(if (dispatch == 1) CompletionException(conflict()) else failure)
        }

        failureOf(busFor(MAX_RETRIES, bus).dispatch(command, null)) shouldBeSameInstanceAs failure

        bus.dispatches.get() shouldBe 2
    }

    @Test
    fun `a retry that the stopped executor rejects fails the command instead of leaving it waiting`() {
        val bus = ScriptedBus { CompletableFuture.failedFuture(CompletionException(conflict())) }
        executor.shutdown()

        val failure = failureOf(busFor(MAX_RETRIES, bus).dispatch(command, null))

        failure.shouldBeInstanceOf<RejectedExecutionException>()
        bus.dispatches.get() shouldBe 1
    }

    @Test
    fun `a retry that conflicts again while the executor stops fails with the rejection of the next retry`() {
        val bus = ScriptedBus { dispatch ->
            if (dispatch == 2) executor.shutdown()
            CompletableFuture.failedFuture(CompletionException(conflict()))
        }

        val failure = failureOf(busFor(MAX_RETRIES, bus).dispatch(command, null))

        failure.shouldBeInstanceOf<RejectedExecutionException>()
        bus.dispatches.get() shouldBe 2
    }

    @Test
    fun `the overload is transient for a dispatcher because nothing on its chain is Axon non-transient`() {
        val bus = ScriptedBus { CompletableFuture.failedFuture(CompletionException(conflict())) }

        val failure = failureOf(busFor(maxRetries = 1, bus).dispatch(command, null))

        failure.shouldNotBeInstanceOf<AxonNonTransientException>()
        ExceptionUtils.isExplicitlyNonTransient(failure) shouldBe false
    }

    @Test
    fun `the overload names the attempts and carries neither the store's text nor its exception`() {
        val bus = ScriptedBus { CompletableFuture.failedFuture(CompletionException(conflict())) }

        val failure = failureOf(busFor(maxRetries = 1, bus).dispatch(command, null))

        failure.message.orEmpty() shouldContain "2 times"
        failure.message.orEmpty() shouldNotContain STORE_TEXT
        failure.cause.shouldBeNull()
    }

    @Test
    fun `the enhancer decorates the command bus with the retry of its properties`() {
        val description = retryDescription(CommandServiceConfigurationEnhancer(ConflictRetryProperties(maxRetries = 3)))

        description shouldContain "_type: ${ConflictRetryingCommandBus::class.java.name}"
        description.lines().any { it.endsWith("maxAttempts: 3") } shouldBe true
    }

    @Test
    fun `the enhancer keeps the default bound when it is built without properties`() {
        val description = retryDescription(CommandServiceConfigurationEnhancer())

        description shouldContain "_type: ${ConflictRetryingCommandBus::class.java.name}"
        description.lines().any { it.endsWith("maxAttempts: 25") } shouldBe true
    }

    private fun retryDescription(enhancer: CommandServiceConfigurationEnhancer): String {
        val configurer =
            EventSourcingConfigurer.create().componentRegistry { registry ->
                registry.disableEnhancer(AxonServerConfigurationEnhancer::class.java)
                registry.registerEnhancer(enhancer)
                registry.registerDecisionRecorder { DecisionRecorder {} }
                registry.registerComponent(EventStorageEngine::class.java) { InMemoryEventStorageEngine() }
            }
        val configuration = configurer.build()
        try {
            val bus = configuration.getComponent(CommandBus::class.java)
            return FilesystemStyleComponentDescriptor().apply { describeProperty("bus", bus) }.describe()
        } finally {
            configuration.shutdown()
        }
    }

    private fun conflict() = AppendEventsTransactionRejectedException(STORE_TEXT)

    /** A bus whose answer to the n-th dispatch (counted from 1) is scripted, and which counts its dispatches. */
    private class ScriptedBus(private val answer: (Int) -> CompletableFuture<CommandResultMessage>) : CommandBus {
        val dispatches = AtomicInteger()

        override fun dispatch(command: CommandMessage, processingContext: ProcessingContext?) =
            answer(dispatches.incrementAndGet())

        override fun subscribe(name: QualifiedName, commandHandler: CommandHandler): CommandBus = this

        override fun describeTo(descriptor: org.axonframework.common.infra.ComponentDescriptor) = Unit
    }

    private companion object {
        const val SEED = 7L
        const val MAX_RETRIES = 4
        const val TIMEOUT_SECONDS = 30L
        const val STORE_TEXT = "store-internal: transaction rejected for tag course=42"
    }
}
