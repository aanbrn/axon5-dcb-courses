// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent

/**
 * Every state-changing command of the service, which is the set whose outcomes the idempotency check can restore.
 *
 * A command that arrives over Axon Server holds the bytes of its payload, so its Java class cannot be read from the
 * message and is looked up here by the name of its message type. A new state-changing command is added to this list;
 * `StateChangingCommandsTest` fails when a command of the contracts is missing.
 */
val STATE_CHANGING_COMMANDS: List<Class<*>> =
    listOf(
        RegisterStudent::class.java,
        CreateCourse::class.java,
        SubscribeStudent::class.java,
        UnsubscribeStudent::class.java,
    )
