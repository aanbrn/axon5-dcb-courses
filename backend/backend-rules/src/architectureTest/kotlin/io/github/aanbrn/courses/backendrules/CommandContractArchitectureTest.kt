// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.backendrules

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoInterfaceDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import org.junit.jupiter.api.Test

/**
 * The shape of a command and its result stays uniform (D-07, D-17, TEST-06), because the idempotency interceptor
 * restores the stored outcome of a repeated command by reflection on that shape.
 *
 * - Every `@Command` implements `StateChangingCommand`, which names its result type.
 * - Every result type, named `*Result`, is a sealed interface with exactly two cases: one `data object` that reports
 *   success and one `data class Rejected` that implements `Rejection` and carries the stable code of the broken rule. A
 *   rejection is a value, so no result declares a case for a failure.
 * - Every `object *Rejection`, the table of the codes of one command, lives in the file of a `@Command`, so a reader of
 *   a command finds its codes beside it.
 *
 * The rules cover every source set of the contracts-commands module, which holds the four commands of the walking
 * skeleton, so the scope is never empty.
 */
class CommandContractArchitectureTest {
    private val commandsModule: KoScope =
        Konsist.scopeFromDirectory("${ArchitectureScopes.CONTRACTS_ROOT}/commands/src")

    @Test
    fun `every command implements StateChangingCommand`() {
        commandsModule
            .classes()
            .filter { it.hasAnnotationWithName("Command") }
            .assertTrue(strict = true) { command ->
                // Konsist names a generic parent with its type arguments, such as
                // `StateChangingCommand<CreateCourseResult>`.
                val implementsMarker = command.parents().any { it.name.substringBefore('<') == "StateChangingCommand" }
                if (!implementsMarker) {
                    addFailureReason("${command.name}: a @Command must implement StateChangingCommand<its result type>")
                }
                implementsMarker
            }
    }

    @Test
    fun `every result type is a sealed interface of one data object and one Rejected`() {
        commandsModule
            .classesAndInterfaces()
            .filter { it.name.endsWith("Result") }
            .assertTrue(strict = true) { result ->
                val isSealedInterface = result is KoInterfaceDeclaration && result.hasSealedModifier
                val successes = result.objects().filter { it.hasDataModifier }
                val cases = result.classesAndInterfacesAndObjects()
                val rejected = result.classes().filter { it.name == "Rejected" }
                val rejectedIsRejection = rejected.all {
                    it.hasDataModifier && it.hasParentWithName("Rejection", result.name)
                }
                val reasons =
                    listOfNotNull(
                        "must be a sealed interface".takeUnless { isSealedInterface },
                        "must hold exactly one data object, the success".takeUnless { successes.size == 1 },
                        "must hold exactly one data class Rejected".takeUnless { rejected.size == 1 },
                        "must implement Rejection and itself in Rejected".takeUnless { rejectedIsRejection },
                        "must hold no case besides the success and Rejected".takeUnless { cases.size == 2 },
                    )
                reasons.forEach { addFailureReason("${result.name}: ${result.name} $it") }
                reasons.isEmpty()
            }
    }

    @Test
    fun `every rejection table lives in the file of a command`() {
        commandsModule
            .objects()
            .filter { it.name.endsWith("Rejection") }
            .assertTrue(strict = true) { table ->
                val besideCommand = table.containingFile.classes().any { it.hasAnnotationWithName("Command") }
                if (!besideCommand) {
                    addFailureReason("${table.name}: a rejection table must live in the file of the @Command it serves")
                }
                besideCommand
            }
    }
}
