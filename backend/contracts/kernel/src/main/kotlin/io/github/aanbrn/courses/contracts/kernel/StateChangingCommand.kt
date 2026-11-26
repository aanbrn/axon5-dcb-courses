// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * Marks a command that changes state and names the sealed result type it answers with.
 *
 * The result [R] has exactly two kinds of case: one `data object` that reports success, and one `Rejected` case that
 * carries the stable [RejectionCode] of the business rule that refused the command (D-07, D-17). A rejection is a
 * value, never an exception. The interface declares no member: the idempotency interceptor reads [R] by reflection to
 * restore the outcome of a command that was already handled.
 *
 * @param R the sealed result type of the command
 */
interface StateChangingCommand<R : Any>
