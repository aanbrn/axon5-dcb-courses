// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.formatting

import java.io.ByteArrayOutputStream
import org.gradle.api.GradleException
import org.gradle.process.ExecOperations
import org.gradle.process.ExecSpec

/**
 * Runs the binary at [path] with `--version` and returns what it writes to standard output, trimmed.
 *
 * @param path the absolute path of the binary, or an empty string when none was found
 * @param unavailable the message of the failure, which tells the reader how to make the binary available
 * @return the trimmed standard output of the binary
 * @throws GradleException with the message [unavailable] when [path] is empty, when the binary does not start, with
 *   that failure as the cause, and when it exits with a status other than 0
 */
internal fun ExecOperations.binaryVersion(path: String, unavailable: String): String {
    val stdout = ByteArrayOutputStream()
    val exitValue =
        if (path.isEmpty()) {
            null
        } else {
            try {
                // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
                exec(
                        fun ExecSpec.() {
                            commandLine(path, "--version")
                            standardOutput = stdout
                            isIgnoreExitValue = true
                        },
                    )
                    .exitValue
            } catch (e: GradleException) {
                throw GradleException(unavailable, e)
            }
        }
    if (exitValue != 0) {
        throw GradleException(unavailable)
    }
    return stdout.toString(Charsets.UTF_8).trim()
}
