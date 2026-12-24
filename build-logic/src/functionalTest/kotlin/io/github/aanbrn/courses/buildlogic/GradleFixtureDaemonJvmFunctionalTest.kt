// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import io.github.aanbrn.courses.buildlogic.GradleFixture.Companion.HEADER
import io.kotest.matchers.longs.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves that a fixture build runs in a daemon with a raised class-metadata ceiling, TestKit's heap defaults, no heap
 * dump and an exit at the first OutOfMemoryError; [GradleFixture] and ADR-0033 say why.
 *
 * The values are the JVM's own, read from inside the daemon. The test does not repeat the ceiling that [GradleFixture]
 * sets; it asserts that the ceiling is above TestKit's default.
 */
class GradleFixtureDaemonJvmFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `a fixture daemon has a raised class-metadata ceiling, TestKit's heap, no heap dump and exits out of memory`() {
        val fixture = GradleFixture(projectDir)
        fixture.file(
            "build.gradle.kts",
            $$"""
            $$HEADER
            import com.sun.management.HotSpotDiagnosticMXBean
            import java.lang.management.ManagementFactory

            tasks.register("daemonJvmFlags") {
                doLast {
                    val diagnostic = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean::class.java)
                    listOf(
                            "MaxMetaspaceSize",
                            "MaxHeapSize",
                            "InitialHeapSize",
                            "HeapDumpOnOutOfMemoryError",
                            "ExitOnOutOfMemoryError",
                        )
                        .forEach { println("daemon-jvm $it=" + diagnostic.getVMOption(it).value) }
                }
            }
            """
                .trimIndent() + "\n",
        )

        val flags =
            fixture
                .run("daemonJvmFlags")
                .output
                .lineSequence()
                .filter { it.startsWith(FLAG_LINE) }
                .map { it.removePrefix(FLAG_LINE) }
                .associate { it.substringBefore('=') to it.substringAfter('=') }

        flags.getValue("MaxMetaspaceSize").toLong() shouldBeGreaterThan TESTKIT_DEFAULT_METASPACE_BYTES
        flags.getValue("MaxHeapSize").toLong() shouldBe TESTKIT_DEFAULT_MAX_HEAP_BYTES
        flags.getValue("InitialHeapSize").toLong() shouldBe TESTKIT_DEFAULT_INITIAL_HEAP_BYTES
        flags.getValue("HeapDumpOnOutOfMemoryError") shouldBe "false"
        flags.getValue("ExitOnOutOfMemoryError") shouldBe "true"
    }

    private companion object {
        const val FLAG_LINE = "daemon-jvm "

        const val MEBIBYTE = 1024L * 1024

        /** The class-metadata ceiling among Gradle's default daemon arguments, `-XX:MaxMetaspaceSize=384m`. */
        const val TESTKIT_DEFAULT_METASPACE_BYTES = 384 * MEBIBYTE

        /** The maximum heap among Gradle's default daemon arguments, `-Xmx512m`. */
        const val TESTKIT_DEFAULT_MAX_HEAP_BYTES = 512 * MEBIBYTE

        /** The initial heap among Gradle's default daemon arguments, `-Xms256m`. */
        const val TESTKIT_DEFAULT_INITIAL_HEAP_BYTES = 256 * MEBIBYTE
    }
}
