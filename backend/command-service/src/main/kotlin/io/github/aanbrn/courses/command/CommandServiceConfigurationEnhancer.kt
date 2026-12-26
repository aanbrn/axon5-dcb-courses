// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.AttemptCounter
import io.github.aanbrn.courses.command.capture.DecisionCaptureEngine
import io.github.aanbrn.courses.command.capture.DecisionRecorder
import io.github.aanbrn.courses.command.capture.DecisionReferenceProvider
import io.github.aanbrn.courses.command.capture.RejectionCodeInterceptor
import io.github.aanbrn.courses.command.idempotency.IdempotencyInterceptor
import io.github.aanbrn.courses.command.idempotency.IdempotencyMetadataProvider
import io.github.aanbrn.courses.command.idempotency.IdempotencyTagResolver
import io.github.aanbrn.courses.command.retry.CONFLICT_RETRY_DECORATION_ORDER
import io.github.aanbrn.courses.command.retry.CommandOverloadedException
import io.github.aanbrn.courses.command.retry.ConflictRetryProperties
import io.github.aanbrn.courses.command.retry.ConflictRetryingCommandBus
import io.github.aanbrn.courses.command.retry.conflictRetryPolicy
import io.github.aanbrn.courses.serialization.coursesJsonMapper
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.BiConsumer
import org.axonframework.common.configuration.ComponentDefinition
import org.axonframework.common.configuration.ComponentRegistry
import org.axonframework.common.configuration.Configuration
import org.axonframework.common.configuration.ConfigurationEnhancer
import org.axonframework.common.lifecycle.Phase
import org.axonframework.conversion.DelegatingGeneralConverter
import org.axonframework.conversion.GeneralConverter
import org.axonframework.conversion.jackson.JacksonConverter
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.eventsourcing.eventstore.TagResolver
import org.axonframework.messaging.commandhandling.CommandBus
import org.axonframework.messaging.core.MessageTypeResolver
import org.axonframework.messaging.core.correlation.CorrelationDataProviderRegistry
import org.axonframework.messaging.core.interception.HandlerInterceptorRegistry

/**
 * Wires Axon for the command service: the converter and the tag resolver that the contracts need, the idempotency of
 * every command, the capture of every decision, the reference from every event to its decision record and the retry of
 * conflicting commands.
 *
 * - [GeneralConverter] is the Jackson converter over [coursesJsonMapper], the one mapper shared with the BFF, so that
 *   entity IDs are stored and read as TypeID strings (INFRA-06). It is registered only when none is registered yet:
 *   plain-Java wiring and the tests get the project mapper, and the Spring application keeps Boot's converter, which is
 *   built from Boot's Jackson mapper with the `CoursesJsonModule` bean and so serialises the same way.
 * - [TagResolver] is [KotlinTagResolver], so that events are tagged with the TypeID of their value-class properties and
 *   the criteria built from the same IDs match them.
 * - [IdempotencyInterceptor] is registered as a command handler interceptor through the [HandlerInterceptorRegistry],
 *   so that every command is checked against its idempotency key in its own unit of work. [IdempotencyTagResolver]
 *   decorates the [TagResolver], so that every event of a keyed command carries the key as the tag that this check
 *   selects, and [IdempotencyMetadataProvider] is registered with the [CorrelationDataProviderRegistry], so that the
 *   event carries the key and the fingerprint of the command in its metadata (D-10). No slice holds any idempotency
 *   code (D-26).
 * - [DecisionCaptureEngine] decorates the [EventStorageEngine], so that every command attempt produces a decision
 *   record without any code in a slice (D-13). It reports to the [DecisionRecorder] component, which the application
 *   must register: a missing recorder fails the configuration, so that capture is never silently off.
 * - [AttemptCounter] is one component that numbers the attempts of a command: the capture advances it when an attempt
 *   ends, and [DecisionReferenceProvider], registered with the [CorrelationDataProviderRegistry], reads it, so that
 *   every event a command appends carries the `commandId` and the `attempt` of the record of the attempt that committed
 *   it (D-04). [RejectionCodeInterceptor] is registered before the idempotency interceptor, so it wraps it, and hands
 *   every rejection code a command returns, the `idempotency-key-reused` included, to the record of the attempt (D-02).
 * - [ConflictRetryingCommandBus] decorates the [CommandBus] at [CONFLICT_RETRY_DECORATION_ORDER] and retries a command
 *   whose append conflicted on the handling side, where the conflict is still a typed exception. The retries are
 *   bounded and spaced by capped full jitter, both set by [ConflictRetryProperties], and when they run out the caller
 *   receives a [CommandOverloadedException] instead of the store's own error. It stands in for Axon's
 *   `RetryingCommandBus`, whose scheduler never completes a retry whose dispatch throws. No `RetryScheduler` component
 *   is registered, because that would add Axon's own dispatch-side retry.
 *
 * Applications and tests register the enhancer explicitly, and there is no `META-INF/services` entry: scanning would
 * apply it to every Axon configuration on the classpath, including those of other services. The Spring application
 * exposes it as a bean of [CommandServiceConfiguration], where the retry settings are bound from the properties.
 *
 * @param retry the bound and the back-off of the conflict retry; the defaults suit a service that sets nothing
 */
class CommandServiceConfigurationEnhancer(private val retry: ConflictRetryProperties = ConflictRetryProperties()) :
    ConfigurationEnhancer {

    /**
     * Registers the converter, the tag resolver, the idempotency tag decorator, metadata provider and interceptor, the
     * attempt counter, the decision reference provider and rejection code interceptor, the capture decorator, the retry
     * executor and the retry decorator.
     *
     * @param registry the registry of the Axon configuration being built
     */
    override fun enhance(registry: ComponentRegistry) {
        // Only when none is registered: Spring Boot's own converter, built from its Jackson mapper with the
        // `CoursesJsonModule` bean, is already a component of a Spring application, and a second one would collide
        // with it.
        registry.registerIfNotPresent(GeneralConverter::class.java) {
            DelegatingGeneralConverter(JacksonConverter(coursesJsonMapper()))
        }
        // UPSTREAM: UP-0004 Axon's default tag resolver tags the raw UUID of a Kotlin value-class property, so the
        // resolver is replaced.
        registry.registerComponent(TagResolver::class.java) { KotlinTagResolver() }
        // Decorated and not part of the resolver above, so that the key tag stays when that workaround goes.
        registry.registerDecorator(TagResolver::class.java, 0) { _, _, resolver -> IdempotencyTagResolver(resolver) }
        // The registries are decorated, not replaced, so that Axon's own interceptors and providers stay in place. The
        // provider is registered in the enhancer and not when the first command arrives, so that the interceptor chain
        // that Axon builds from the registries always contains it.
        registry.registerComponent(AttemptCounter::class.java) { AttemptCounter() }
        registry.registerDecorator(CorrelationDataProviderRegistry::class.java, 0) { _, _, providers ->
            providers.registerProvider { IdempotencyMetadataProvider() }
            providers.registerProvider { config ->
                DecisionReferenceProvider(config.getComponent(AttemptCounter::class.java))
            }
        }
        registry.registerDecorator(HandlerInterceptorRegistry::class.java, 0) { _, _, interceptors ->
            // First in the list is outermost: the rejection hook sees the results of every interceptor behind it.
            interceptors.registerCommandInterceptor { RejectionCodeInterceptor() }
            interceptors.registerCommandInterceptor { config ->
                IdempotencyInterceptor(
                    config.getComponent(EventStore::class.java),
                    config.getComponent(MessageTypeResolver::class.java),
                )
            }
        }
        // UPSTREAM: UP-0001 Axon has no public extension point to observe the conditional append, so the capture
        // decorates the @Internal EventStorageEngine.
        registry.registerDecorator(EventStorageEngine::class.java, CAPTURE_DECORATION_ORDER) { config, _, engine ->
            DecisionCaptureEngine(
                engine,
                config.getComponent(DecisionRecorder::class.java),
                config.getComponent(AttemptCounter::class.java),
            )
        }
        // The decorator above resolves the recorder only when the storage engine is first built, which can be long
        // after the application started. This guard resolves it at start, so that a missing recorder stops the
        // application at once instead of at the first command.
        registry.registerComponent(
            ComponentDefinition.ofType(RecorderGuard::class.java)
                .withBuilder { RecorderGuard() }
                .onStart(
                    Phase.EXTERNAL_CONNECTIONS,
                    BiConsumer<Configuration, RecorderGuard> { config, _ ->
                        config.getComponent(DecisionRecorder::class.java)
                    },
                ),
        )
        registry.registerComponent(
            ComponentDefinition.ofType(ConflictRetryExecutor::class.java)
                .withBuilder { ConflictRetryExecutor() }
                // The executor is the last thing to stop, so that a command handled during shutdown can still retry.
                .onShutdown(Phase.EXTERNAL_CONNECTIONS) { executor: ConflictRetryExecutor -> executor.close() },
        )
        // UPSTREAM: UP-0003 A dispatch-side retry sees a DCB conflict from Axon Server only as message text, not as a
        // type, and matching that text has the drawbacks ADR-0024 names, so the retry decorates the handling side.
        // UPSTREAM: UP-0021 5.4.3 fixed the lost retry result; the project's own decorator stays on futures until the
        // UP-0026 fix lets Axon's retry chain return.
        registry.registerDecorator(CommandBus::class.java, CONFLICT_RETRY_DECORATION_ORDER) { config, _, bus ->
            ConflictRetryingCommandBus(
                bus,
                conflictRetryPolicy(retry),
                config.getComponent(ConflictRetryExecutor::class.java).executor,
            )
        }
    }

    internal companion object {
        /** The capture engine wraps the engine as Axon built it, with nothing in between. */
        const val CAPTURE_DECORATION_ORDER = 0
    }
}

/**
 * Exists only to carry the start handler that requires a [DecisionRecorder], see [CommandServiceConfigurationEnhancer].
 */
internal class RecorderGuard

/**
 * The threads that run delayed retries of conflicting commands, owned by the Axon configuration and closed with it.
 *
 * It has its own type instead of being registered as a `ScheduledExecutorService`, so that no component lookup of that
 * type, by Axon or by an application, can find it by accident.
 */
internal class ConflictRetryExecutor : AutoCloseable {
    private val threadNumber = AtomicInteger()

    /** Runs the retries on daemon threads, so that a forgotten shutdown never keeps a JVM alive. */
    val executor: ScheduledExecutorService =
        Executors.newScheduledThreadPool(THREADS) { task ->
            Thread(task, "conflict-retry-${threadNumber.incrementAndGet()}").apply { isDaemon = true }
        }

    /**
     * Stops the threads once the retries that are already scheduled have run.
     *
     * The retrying command bus completes the result of a retried command only when its task runs, so a task that is
     * dropped leaves the caller of that command waiting for good. The pool therefore keeps its default policy of
     * running delayed tasks after `shutdown`, and no new retry is accepted. The wait is bounded by
     * [SHUTDOWN_WAIT_SECONDS], which is far above the longest retry delay, and when it runs out the remaining tasks are
     * dropped.
     */
    override fun close() {
        executor.shutdown()
        try {
            if (!executor.awaitTermination(SHUTDOWN_WAIT_SECONDS, TimeUnit.SECONDS)) {
                executor.shutdownNow()
            }
        } catch (interrupted: InterruptedException) {
            val dropped = executor.shutdownNow().size
            LOGGER.log(
                System.Logger.Level.WARNING,
                "Interrupted while waiting for scheduled conflict retries; $dropped dropped",
                interrupted,
            )
            Thread.currentThread().interrupt()
        }
    }

    private companion object {
        val LOGGER: System.Logger = System.getLogger(ConflictRetryExecutor::class.java.name)

        const val THREADS = 4

        /** How long [close] waits for the scheduled retries, in seconds. */
        const val SHUTDOWN_WAIT_SECONDS = 10L
    }
}
