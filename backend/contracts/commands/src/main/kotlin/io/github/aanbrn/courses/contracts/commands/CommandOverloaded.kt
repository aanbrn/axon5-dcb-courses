// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.commands

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

/**
 * The details of the failure that tells a dispatcher a command could not be handled because it kept conflicting with
 * concurrent decisions on the same data.
 *
 * The command service retries a conflicting command a bounded number of times. When the retries run out, the dispatcher
 * receives a command execution failure whose details are this class, and answers with a transient error such as 503
 * with `Retry-After` (D-34). It is a technical category, not a business rejection, so its [code] is not a
 * `RejectionCode`: no result type declares it, and no rule of the domain produces it (D-17).
 *
 * The details cross the Axon Server hop as JSON. The [code] is a constant that is written for readers that do not know
 * this class and ignored when the details are read back, which is what `ignoreUnknown` is for.
 *
 * @property attempts how many times the command was dispatched before the retries ran out
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class CommandOverloaded(val attempts: Int) {
    /** The stable code of this failure, always [CODE]. */
    val code: String = CODE

    /** The constants of the details. */
    companion object {
        /** The stable code of the overload failure. It never changes meaning once it has been released. */
        const val CODE = "command-overloaded"
    }
}
