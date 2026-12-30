// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.declaration.KoAnnotationDeclaration
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import org.junit.jupiter.api.Test

/**
 * Only the diagnostics events carry the decision tag, and they carry no other tag (D-06 item 1, T-03-18).
 *
 * A decision record is published as an event tagged `decision=<commandId>`. If a business event also carried that key,
 * or a diagnostics event carried a course or a student tag, a criterion of a decision could select a record, and a
 * record would enter the consistency boundary of a business rule. Three rules keep the two worlds apart:
 *
 * - every `@EventTag` of a class in the diagnostics package names `Tags.DECISION`;
 * - every diagnostics event, a class annotated `@Event` in that package, carries exactly one `@EventTag`;
 * - no `@EventTag` outside that package names `Tags.DECISION`, in any source set of the backend.
 *
 * The scopes are non-empty through `DecisionRecorded` and the events of the contracts.
 */
class DiagnosticsIsolationArchitectureTest {
    private val diagnosticsClasses: List<KoClassDeclaration> =
        ArchitectureScopes.contracts().classes().filter { it.packagee?.name == BackendScopes.DIAGNOSTICS_PACKAGE }

    @Test
    fun `every event tag in the diagnostics package names the decision key`() {
        diagnosticsClasses
            .filter { eventTagsOf(it).isNotEmpty() }
            .assertTrue(strict = true) { declaration ->
                val foreign = eventTagsOf(declaration).filterNot { it.namesDecisionKey() }
                foreign.forEach {
                    addFailureReason(
                        "${declaration.name}: a diagnostics event may only carry Tags.DECISION, not ${it.text}",
                    )
                }
                foreign.isEmpty()
            }
    }

    @Test
    fun `each diagnostics event carries exactly one event tag`() {
        diagnosticsClasses
            .filter { it.hasAnnotationWithName("Event") }
            .assertTrue(strict = true) { event ->
                val tags = eventTagsOf(event).size
                if (tags != 1) addFailureReason("${event.name}: a diagnostics event carries one @EventTag, not $tags")
                tags == 1
            }
    }

    @Test
    fun `no event tag outside the diagnostics package names the decision key`() {
        ArchitectureScopes.backend()
            .classes()
            .filter { it.packagee?.name != BackendScopes.DIAGNOSTICS_PACKAGE }
            .assertTrue(strict = true) { declaration ->
                val decision = eventTagsOf(declaration).filter { it.namesDecisionKey() }
                decision.forEach {
                    addFailureReason(
                        "${declaration.name}: only a diagnostics event may carry Tags.DECISION, see ${it.text}",
                    )
                }
                decision.isEmpty()
            }
    }

    /** The `@EventTag` annotations of the properties and constructor parameters of [declaration], each counted once. */
    private fun eventTagsOf(declaration: KoClassDeclaration): List<KoAnnotationDeclaration> =
        (declaration.properties().flatMap { it.annotations } +
                declaration.primaryConstructor?.parameters.orEmpty().flatMap { it.annotations })
            .filter { it.name == "EventTag" }
            .distinctBy { it.location }

    private fun KoAnnotationDeclaration.namesDecisionKey(): Boolean = arguments.any {
        it.name == "key" && it.value == "Tags.DECISION"
    }
}
