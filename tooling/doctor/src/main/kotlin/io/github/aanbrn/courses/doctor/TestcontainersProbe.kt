// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.doctor

import kotlin.system.exitProcess
import org.testcontainers.DockerClientFactory
import org.testcontainers.utility.TestcontainersConfiguration

/** The name of the check in its output. */
private const val CHECK = "testcontainers"

/** The Testcontainers setting that disables the Ryuk reaper, read the way Testcontainers reads it. */
private const val RYUK_DISABLED_KEY = "ryuk.disabled"

/**
 * Checks that Testcontainers reaches a Docker engine, through the Testcontainers library itself, so that the result is
 * the one every integration test gets.
 *
 * On success it prints one `ok` line with the Docker host, the server version and the state of Ryuk. On a failure it
 * prints one `fail` line with the reason, followed by an indented `fix:` line for each engine, and exits non-zero. It
 * starts nothing besides the Ryuk reaper that Testcontainers starts for any client, and changes nothing.
 */
fun main() {
    val exitCode =
        try {
            println(describeConnection())
            0
        } catch (@Suppress("TooGenericExceptionCaught") failure: RuntimeException) { // The probe reports every failure.
            // The probe exists to turn any failure of Testcontainers' discovery or of the Docker call into a diagnosis.
            println(describeFailure(failure))
            1
        }
    exitProcess(exitCode)
}

private fun describeConnection(): String {
    val factory = DockerClientFactory.instance()
    val client = factory.client()
    val dockerHost = factory.transportConfig.dockerHost
    val serverVersion = client.versionCmd().exec().version ?: "unknown"
    val ryukState = if (isRyukDisabled()) "disabled" else "enabled"
    return "ok  $CHECK: $dockerHost, server $serverVersion, ryuk $ryukState"
}

private fun isRyukDisabled(): Boolean =
    TestcontainersConfiguration.getInstance().getEnvVarOrProperty(RYUK_DISABLED_KEY, "false").toBoolean()

/**
 * Describes the [failure] and says how to fix it on each engine.
 *
 * Testcontainers does not read the docker context, so on colima it needs two variables. `DOCKER_HOST` names the socket
 * of colima on the host. `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE` names the same socket inside the virtual machine,
 * because Ryuk mounts it from there. The Testcontainers documentation also starts colima with `--network-address` and
 * sets `TESTCONTAINERS_HOST_OVERRIDE`. Neither is needed, because colima forwards the published ports to `localhost`.
 */
private fun describeFailure(failure: RuntimeException): String {
    val reason = failure.message?.lineSequence()?.firstOrNull { it.isNotBlank() }?.trim() ?: failure::class.simpleName
    return listOf(
            "fail  $CHECK: $reason",
            $$"      fix: colima: colima start && export DOCKER_HOST=unix://$HOME/.colima/default/docker.sock " +
                "TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock",
            "      fix: Docker Desktop: start Docker Desktop; Testcontainers detects it automatically",
        )
        .joinToString("\n")
}
