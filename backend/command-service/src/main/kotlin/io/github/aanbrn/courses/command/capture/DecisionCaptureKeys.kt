// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import org.axonframework.messaging.core.Context.ResourceKey

/**
 * The processing-context resources through which the rest of the command service tells the decision capture something
 * the capture cannot see from the event store.
 *
 * The capture only reads these keys when a unit of work ends. Whatever writes them is not a slice: a slice returns its
 * typed result and nothing else (D-10, D-26).
 */
object DecisionCaptureKeys {

    /**
     * The code of the business rule that rejected the command.
     *
     * The command-result hook of the decision-capture wiring writes the code of a returned `Rejected` here, and the
     * capture copies it into [DecisionRecord.rejectionCode] when the unit of work ends. A decision that was not
     * rejected leaves the key unset.
     */
    val REJECTION_CODE: ResourceKey<String> = ResourceKey.withLabel("courses.decision.rejectionCode")
}
