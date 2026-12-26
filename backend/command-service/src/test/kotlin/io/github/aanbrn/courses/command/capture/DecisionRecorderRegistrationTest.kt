// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.axoniq.framework.axonserver.connector.configuration.AxonServerConfigurationEnhancer
import io.kotest.matchers.collections.shouldContainExactly
import org.axonframework.common.lifecycle.Phase
import org.axonframework.eventsourcing.configuration.EventSourcingConfigurer
import org.junit.jupiter.api.Test

/** The lifecycle that [registerDecisionRecorder] gives a recorder. */
class DecisionRecorderRegistrationTest {

    @Test
    fun `a recorder closes after the commands have stopped and before the connections stop`() {
        val stopped = mutableListOf<String>()
        val configurer =
            EventSourcingConfigurer.create()
                .componentRegistry { registry ->
                    registry.disableEnhancer(AxonServerConfigurationEnhancer::class.java)
                    registry.registerDecisionRecorder { ClosingRecorder { stopped += "recorder" } }
                }
                .lifecycleRegistry { lifecycle ->
                    lifecycle.onShutdown(Phase.INBOUND_COMMAND_CONNECTOR, Runnable { stopped += "commands" })
                    lifecycle.onShutdown(Phase.EXTERNAL_CONNECTIONS, Runnable { stopped += "connections" })
                }

        configurer.start().shutdown()

        stopped shouldContainExactly listOf("commands", "recorder", "connections")
    }

    /** A recorder that keeps no record and reports when it is closed. */
    private class ClosingRecorder(private val closed: () -> Unit) : DecisionRecorder, AutoCloseable {
        override fun record(record: DecisionRecord) = Unit

        override fun close() = closed()
    }
}
