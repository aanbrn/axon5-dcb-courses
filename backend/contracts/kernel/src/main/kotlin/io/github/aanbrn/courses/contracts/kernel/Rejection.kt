// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

private val REJECTION_CODE_FORMAT = Regex("^[a-z][a-z0-9]*(-[a-z0-9]+)*$")

/**
 * The base of every per-command `Rejected` result.
 *
 * A business rejection is a value, not an exception, so every command's sealed result type has one `Rejected` case that
 * implements this interface and names the broken rule by a stable [code].
 */
interface Rejection {
    /** The stable code of the rule that rejected the command. */
    val code: RejectionCode
}

/**
 * The stable, machine-readable code of a rejection, in lower-case kebab-case such as `course-full`.
 *
 * A code never changes meaning once it has been released, because API clients and decision records match on it.
 *
 * It is a regular immutable class, not a value class, on purpose. Kotlin compiles every constructor that takes a value
 * class to a private constructor with a mangled signature, and the result types of the commands (`Rejected(code)`) take
 * a code, so the `SameParameterValue` inspection of the Qodana gate judges their public constructors as private and
 * reports the shared result shape of D-17. Equality is by [value], and [toString] returns [value], which the JSON form
 * depends on.
 *
 * @property value the code text
 * @throws IllegalArgumentException if [value] is not lower-case kebab-case
 */
class RejectionCode(val value: String) {

    init {
        require(REJECTION_CODE_FORMAT.matches(value)) { "Rejection code '$value' is not lower-case kebab-case" }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is RejectionCode && value == other.value)

    override fun hashCode(): Int = value.hashCode()

    /** @return the code text */
    override fun toString(): String = value
}
