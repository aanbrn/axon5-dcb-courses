// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.events.diagnostics

import io.github.aanbrn.courses.contracts.kernel.MessageNamespace
import io.github.aanbrn.courses.contracts.kernel.Tags
import org.axonframework.eventsourcing.annotation.EventTag
import org.axonframework.messaging.eventhandling.annotation.Event

/**
 * The record of one command attempt, published as an event so that a projection can show it and an explorer can explain
 * a rejection from it (DEMO-01).
 *
 * It is a technical event, not business history: it lives in the diagnostics namespace, and its only tag is
 * `decision=<commandId>`, so no criterion on a course, a student or a course name can select it and no domain decision
 * ever sees it. Two attempts of one command carry the same tag value and differ in [attempt].
 *
 * A record holds the record core only: types, tags, criteria, markers and codes. It never holds an event payload, a
 * sourced event or a name a user typed, so it stays small and carries no personal data.
 *
 * Every field is a permissive type, so a stored record stays readable after the rules of the command service change
 * (D-20).
 *
 * @property commandId the identifier of the command message, which every retry of the command keeps; it is the Axon
 *   message identifier, not a TypeID, and it tags the event
 * @property commandType the qualified name of the command, such as `courses.SubscribeStudent`
 * @property attempt the 1-based number of this attempt among the attempts of the command
 * @property sourcingCriteria the event criteria the decision sourced, one entry per source call
 * @property knowledgeMarker the position the decision's knowledge ends at; `null` when it sourced nothing
 * @property appendCriteria the criteria of the append condition; `null` when nothing was appended
 * @property appendMarker the consistency marker of the append condition; `null` when nothing was appended
 * @property outcome how the attempt ended, one of the values of [DecisionOutcomes]
 * @property rejectionCode the code of the business rule that rejected the command, with
 *   [DecisionOutcomes.NOTHING_APPENDED] only; `null` otherwise
 * @property markerAfterCommit the consistency marker after the commit, with [DecisionOutcomes.COMMITTED] only; `null`
 *   otherwise
 * @property failureType the simple class name of the failure, with [DecisionOutcomes.FAILED] only; `null` otherwise
 * @property appendedEvents the type and tags of each event the attempt tried to append, without payloads
 */
@Event(namespace = MessageNamespace.DIAGNOSTICS, name = "DecisionRecorded", version = "1")
data class DecisionRecorded(
    @EventTag(key = Tags.DECISION) val commandId: String,
    val commandType: String,
    val attempt: Int,
    val sourcingCriteria: List<String>,
    val knowledgeMarker: String?,
    val appendCriteria: String?,
    val appendMarker: String?,
    val outcome: String,
    val rejectionCode: String?,
    val markerAfterCommit: String?,
    val failureType: String?,
    val appendedEvents: List<AppendedEvent>,
)

/**
 * An event a command attempt tried to append, as a decision record shows it.
 *
 * @property type the message type with its version, such as `courses.StudentRegistered#1`
 * @property tags the tags the store indexes the event by
 */
data class AppendedEvent(val type: String, val tags: List<AppendedTag>)

/**
 * A DCB tag of an [AppendedEvent].
 *
 * @property key the tag key, one of the registered tag keys
 * @property value the tag value, such as the TypeID of a student
 */
data class AppendedTag(val key: String, val value: String)

/** The values of [DecisionRecorded.outcome]. A value never changes meaning once it has been published. */
object DecisionOutcomes {
    /** The append committed. */
    const val COMMITTED = "committed"

    /** The attempt completed without appending an event, for example because it rejected the command. */
    const val NOTHING_APPENDED = "nothing-appended"

    /** The store rejected the append because an event beyond the consistency marker matched its criteria. */
    const val CONFLICT = "conflict"

    /** The attempt failed for a reason other than a conflict. */
    const val FAILED = "failed"
}
