// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import org.axonframework.common.configuration.ComponentDefinition
import org.axonframework.common.configuration.ComponentRegistry
import org.axonframework.common.configuration.Configuration
import org.axonframework.common.lifecycle.Phase

/**
 * Registers the recorder that [factory] builds as the [DecisionRecorder] of the application, and closes it with the
 * configuration when it is [AutoCloseable].
 *
 * A recorder is registered only through this function, so that the service and its tests give it the same lifecycle. It
 * closes in the phase of the outbound event connectors: after the commands have stopped, so that the last records have
 * reached it, and before the connections stop, so that a recorder that publishes can still flush them (ADR-0020).
 *
 * @param factory builds the recorder from the Axon configuration of the application
 */
internal fun ComponentRegistry.registerDecisionRecorder(factory: (Configuration) -> DecisionRecorder) {
    registerComponent(
        ComponentDefinition.ofType(DecisionRecorder::class.java)
            .withBuilder { configuration -> factory(configuration) }
            .onShutdown(Phase.OUTBOUND_EVENT_CONNECTORS) { recorder: DecisionRecorder ->
                (recorder as? AutoCloseable)?.close()
            },
    )
}
