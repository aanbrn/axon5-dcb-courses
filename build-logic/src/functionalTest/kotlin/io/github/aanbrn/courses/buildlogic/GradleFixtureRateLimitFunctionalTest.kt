// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import com.sun.net.httpserver.HttpServer
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.string.shouldContain
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.file.Path
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves that a fixture build that a repository rate-limited fails its test, with Gradle's line in the failure message
 * and on the standard error of the test, where the retry wrapper of the CI job can see it.
 *
 * A loopback server answers every request with the rate-limit status, so Gradle itself produces the line the check
 * looks for. A Gradle upgrade that changes its wording therefore fails this class in its own pull request, instead of
 * silently ending the retry.
 */
class GradleFixtureRateLimitFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private val server: HttpServer =
        HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
            createContext("/") { exchange ->
                exchange.sendResponseHeaders(TOO_MANY_REQUESTS, NO_BODY)
                exchange.close()
            }
            start()
        }

    private val serverUrl = "http://${server.address.address.hostAddress}:${server.address.port}"

    // The fixture resolves only from the loopback server, so the run needs no network. It never switches the mirror on.
    private val fixture by lazy {
        GradleFixture(projectDir, mavenCentralMirror = false).apply {
            file(INIT_FILE, initScript())
            file("build.gradle.kts", buildScript())
        }
    }

    @AfterEach
    fun stopServer() {
        server.stop(0)
    }

    @Test
    fun `a run fails when a repository rate-limits its dependency download`() {
        val outcome = capturingStandardError { fixture.run(RESOLVE_TASK, "--init-script", initPath()) }

        outcome.failure.message shouldContain RATE_LIMIT_LINE
        outcome.standardError shouldContain RATE_LIMIT_LINE
    }

    @Test
    fun `a run that expects a failure fails when a repository rate-limits its dependency download`() {
        val outcome = capturingStandardError { fixture.runAndFail(RESOLVE_TASK, "--init-script", initPath()) }

        outcome.failure.message shouldContain RATE_LIMIT_LINE
        outcome.standardError shouldContain RATE_LIMIT_LINE
    }

    @Test
    fun `a build that passes with the line in its output fails its test`() {
        val outcome = capturingStandardError { fixture.run(ECHO_TASK) }

        outcome.failure.message shouldContain RATE_LIMIT_LINE
        outcome.standardError shouldContain RATE_LIMIT_LINE
    }

    /** What a call that must fail left behind: the failure it threw and what it wrote to standard error meanwhile. */
    private class Outcome(val failure: IllegalStateException, val standardError: String)

    /**
     * Runs [call], which must throw an [IllegalStateException], with the standard error of the test JVM swapped for a
     * buffer, so that the echo the test provokes never reaches the console. The runs of a lane follow one another in
     * one JVM, so the swap cannot catch the output of another test.
     */
    private fun capturingStandardError(call: () -> Any?): Outcome {
        val original = System.err
        val buffer = ByteArrayOutputStream()
        System.setErr(PrintStream(buffer, true, Charsets.UTF_8))
        val failure =
            try {
                shouldThrow<IllegalStateException> { call() }
            } finally {
                System.setErr(original)
            }
        return Outcome(failure, buffer.toString(Charsets.UTF_8))
    }

    private fun initPath(): String = projectDir.resolve(INIT_FILE).toString()

    /** Adds the loopback server as the first dependency repository of the fixture build. */
    private fun initScript(): String =
        """
        ${GradleFixture.HEADER}
        gradle.beforeSettings {
            dependencyResolutionManagement.repositories {
                maven {
                    name = "LoopbackRateLimit"
                    setUrl("$serverUrl")
                    isAllowInsecureProtocol = true
                }
            }
        }
        """
            .trimIndent() + "\n"

    /**
     * One task resolves a dependency that exists nowhere, so the loopback server answers for it. The other task only
     * prints a copy of the line Gradle prints for a rate-limited request, in pieces so that no source text of the
     * fixture carries it whole, and succeeds.
     */
    private fun buildScript(): String =
        """
        ${GradleFixture.HEADER}
        abstract class ResolveProbe : DefaultTask() {
            @get:InputFiles abstract val classpath: ConfigurableFileCollection

            @TaskAction
            fun resolve() {
                println("resolved " + classpath.files.size + " files")
            }
        }

        val probe by configurations.creating

        dependencies { add("probe", "fixture.missing:artifact:1.0") }

        tasks.register<ResolveProbe>("$RESOLVE_TASK") { classpath.from(probe) }

        tasks.register("$ECHO_TASK") {
            doLast {
                println(
                    "Could not GET '$serverUrl/fixture.pom'. " +
                        "Received status code " + "429 from server: Too Many Requests"
                )
            }
        }
        """
            .trimIndent() + "\n"

    private companion object {
        const val TOO_MANY_REQUESTS = 429
        const val NO_BODY = -1L
        const val INIT_FILE = "loopback.init.gradle.kts"
        const val RESOLVE_TASK = "resolveProbe"
        const val ECHO_TASK = "echoLine"
        const val RATE_LIMIT_LINE = "Received status code 429 from server"
    }
}
