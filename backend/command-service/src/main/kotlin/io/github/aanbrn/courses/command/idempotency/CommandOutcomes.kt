// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.allSupertypes
import kotlin.reflect.full.primaryConstructor

/**
 * Every state-changing command of the service, which is the set whose outcomes the idempotency check can restore.
 *
 * A command that arrives over Axon Server holds the bytes of its payload, so its Java class cannot be read from the
 * message and is looked up here by the name of its message type. A new state-changing command is added to this list;
 * `CommandOutcomesTest` fails when a command of the contracts is missing.
 */
val STATE_CHANGING_COMMANDS: List<Class<*>> =
    listOf(
        RegisterStudent::class.java,
        CreateCourse::class.java,
        SubscribeStudent::class.java,
        UnsubscribeStudent::class.java,
    )

/**
 * Restores the outcome of a command from the sealed result type that the command declares (RESEARCH Open Question 2).
 *
 * A command declares its result through [StateChangingCommand], whose argument is a sealed type with two kinds of case:
 * one `data object` that reports success, and one case whose primary constructor takes a [RejectionCode]. The events of
 * a command do not hold its result, so a resend is answered with the success value of the result type: only a success
 * is ever restored, because a rejected command changed nothing and is decided afresh (D-08). A reused key is answered
 * with the rejection case that carries the code of the reuse (D-09).
 *
 * The shape is found by reflection once per command class and then kept.
 */
class CommandOutcomes {
    private val shapes = ConcurrentHashMap<Class<*>, ResultShape>()

    /**
     * The success of [commandType].
     *
     * @param commandType the class of a state-changing command
     * @return the `data object` that the sealed result type of the command declares as its success
     * @throws IllegalStateException when the class is not a state-changing command or its result has another shape
     */
    fun success(commandType: Class<*>): Any = shapeOf(commandType).success

    /**
     * The rejection of [commandType] with [code].
     *
     * @param commandType the class of a state-changing command
     * @param code the code the rejection carries
     * @return an instance of the rejection case of the sealed result type of the command
     * @throws IllegalStateException when the class is not a state-changing command or its result has another shape
     */
    fun rejected(commandType: Class<*>, code: RejectionCode): Any = shapeOf(commandType).reject(code)

    private fun shapeOf(commandType: Class<*>): ResultShape =
        shapes.computeIfAbsent(commandType) { ResultShape.of(it.kotlin) }

    private class ResultShape(val success: Any, private val rejection: KFunction<*>) {
        fun reject(code: RejectionCode): Any = checkNotNull(rejection.call(code))

        companion object {
            fun of(command: KClass<*>): ResultShape {
                val result = resultOf(command)
                val cases = result.sealedSubclasses
                val successes = cases.mapNotNull { it.objectInstance }
                val rejections = cases.mapNotNull { rejectionConstructor(it) }
                check(successes.size == 1 && rejections.size == 1) {
                    "The result ${result.qualifiedName} of ${command.qualifiedName} must have exactly one success " +
                        "object and one case that takes a RejectionCode, but has ${successes.size} and " +
                        "${rejections.size}"
                }
                return ResultShape(successes.single(), rejections.single())
            }

            private fun resultOf(command: KClass<*>): KClass<*> {
                val declared =
                    command.allSupertypes.firstOrNull { it.classifier == StateChangingCommand::class }
                        ?: error("${command.qualifiedName} is not a StateChangingCommand")
                val result = declared.arguments.singleOrNull()?.type?.classifier as? KClass<*>
                check(result != null && result.isSealed) {
                    "The result of ${command.qualifiedName} must be a sealed type"
                }
                return result
            }

            private fun rejectionConstructor(case: KClass<*>): KFunction<*>? =
                case.primaryConstructor?.takeIf { constructor ->
                    constructor.parameters.singleOrNull()?.type?.classifier == RejectionCode::class
                }
        }
    }
}
