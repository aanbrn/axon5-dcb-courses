// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.capture.DecisionRecordPublisher
import io.github.aanbrn.courses.command.capture.DecisionRecorder
import io.github.aanbrn.courses.command.retry.ConflictRetryProperties
import io.github.aanbrn.courses.serialization.CoursesJsonModule
import org.axonframework.common.configuration.ComponentDefinition
import org.axonframework.common.configuration.ComponentRegistry
import org.axonframework.common.configuration.ConfigurationEnhancer
import org.axonframework.common.lifecycle.Phase
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * The Spring wiring of the command service around the slices that Spring discovers by their stereotypes.
 *
 * - [commandServiceConfigurationEnhancer] brings the tag resolver, the decision capture and the bounded retry of
 *   conflicting commands into the Axon configuration of the application, with the retry settings bound from
 *   `courses.command.retry.*` (D-33).
 * - [decisionRecorderEnhancer] makes the [DecisionRecordPublisher] the [DecisionRecorder] of the service, so that every
 *   command attempt leaves a `DecisionRecorded` event in the store (D-02), and closes the publisher on shutdown.
 * - [coursesJsonModule] registers the TypeID serialisation of the contracts with the Jackson mapper of Spring Boot, the
 *   mapper that the Axon converter of the starter is built from. Without it a stored entity ID would be a raw UUID and
 *   no tag would match it.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ConflictRetryProperties::class)
class CommandServiceConfiguration {

    /**
     * The production wiring of the command service for the Axon configuration of this application.
     *
     * @param retry the retry settings bound from `courses.command.retry`
     * @return the enhancer that registers the tag resolver, the capture decorator and the retry decorator
     */
    @Bean
    fun commandServiceConfigurationEnhancer(retry: ConflictRetryProperties): CommandServiceConfigurationEnhancer =
        CommandServiceConfigurationEnhancer(retry)

    /**
     * Registers the [DecisionRecordPublisher] as the [DecisionRecorder] of the application.
     *
     * The publisher looks the event store up on its first publication, so that the recorder, the storage engine it
     * decorates and the event store do not wait on each other when the configuration is built. It closes in the phase
     * of the outbound event connectors: after the commands have stopped, so that the last records are queued, and
     * before the connections stop, so that the publisher can still flush them.
     *
     * @return the enhancer that registers the recorder
     */
    @Bean
    fun decisionRecorderEnhancer(): ConfigurationEnhancer = ConfigurationEnhancer { registry: ComponentRegistry ->
        registry.registerComponent(
            ComponentDefinition.ofType(DecisionRecorder::class.java)
                .withBuilder(DecisionRecordPublisher::forConfiguration)
                .onShutdown(Phase.OUTBOUND_EVENT_CONNECTORS) { recorder: DecisionRecorder ->
                    (recorder as? AutoCloseable)?.close()
                },
        )
    }

    /**
     * The Jackson module of the contracts, which Spring Boot adds to its mapper.
     *
     * @return the module that writes entity IDs as TypeID strings
     */
    @Bean fun coursesJsonModule(): CoursesJsonModule = CoursesJsonModule()
}
