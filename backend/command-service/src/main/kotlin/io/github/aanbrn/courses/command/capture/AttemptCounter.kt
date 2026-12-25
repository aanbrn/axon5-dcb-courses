// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

/**
 * Numbers the attempts of a command by its identifier.
 *
 * It is one component shared by two parties with different jobs: the [DecisionCaptureEngine] advances it when an
 * attempt ends ([next]), and the [DecisionReferenceProvider] reads the number of the attempt that is running ([peek]),
 * so that an event and the record of its attempt agree on the number.
 *
 * A command that ends without a conflict is forgotten, because it is not retried. A command that conflicts is kept for
 * its retry, and the number of commands kept is bounded: when a retry never comes, for example because the retries ran
 * out, the oldest kept command is dropped first instead of the map growing for the life of the service.
 *
 * @param capacity the most commands kept for a retry
 */
class AttemptCounter(private val capacity: Int = DEFAULT_CAPACITY) {
    private val attempts = LinkedHashMap<String, Int>()

    /**
     * Returns the 1-based number of the attempt that just ended. When keeping the command exceeds the capacity, it
     * drops the command kept longest.
     *
     * @param commandId the identifier of the command, or `null` outside a command, which is always attempt 1
     * @param retryExpected whether the command is retried after this attempt
     */
    @Synchronized
    fun next(commandId: String?, retryExpected: Boolean): Int {
        if (commandId == null) return 1
        val attempt = (attempts[commandId] ?: 0) + 1
        if (retryExpected) {
            attempts[commandId] = attempt
            while (attempts.size > capacity) attempts.pollFirstEntry()
        } else {
            attempts.remove(commandId)
        }
        return attempt
    }

    /**
     * Returns the 1-based number of the attempt that is running now, without ending it: one more than the number of
     * attempts of the command that ended in a conflict.
     *
     * @param commandId the identifier of the command
     */
    @Synchronized fun peek(commandId: String): Int = (attempts[commandId] ?: 0) + 1

    private companion object {
        const val DEFAULT_CAPACITY = 10_000
    }
}
