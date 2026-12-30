// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.io.File
import java.util.jar.JarFile
import org.awaitility.Awaitility
import org.junit.jupiter.api.Test

/**
 * No test library ships with the backend (ADR-0045): no jar on the runtime classpath of the modules that ship holds one
 * of the packages in `TEST_LIBRARY_PACKAGES`, whichever dependency brings it.
 *
 * The build script of this module resolves that classpath from its list of the backend modules and hands the jars to
 * the suite. `IdentifierArchitectureTest` fails when a backend module is missing from the list, so a new service is
 * covered too. The rule reads the packages inside the jars, so it finds a library under any file name. It first looks
 * for the auto-configuration of Spring Boot, because a classpath without the libraries behind the modules would pass.
 */
class RuntimeClasspathArchitectureTest {
    @Test
    fun `no jar on the runtime classpath that ships holds a test library`() {
        val shipped =
            checkNotNull(System.getProperty(CLASSPATH_PROPERTY)) {
                    "the system property $CLASSPATH_PROPERTY is not set: the runtime classpath that ships comes from " +
                        "backend/architecture-rules/build.gradle.kts"
                }
                .split(File.pathSeparator)
                .filter { it.isNotBlank() }
                .map { File(it) }

        withClue(
            "the runtime classpath that ships lacks the auto-configuration of Spring Boot, which only the starters " +
                "bring: backend/architecture-rules/build.gradle.kts no longer resolves every library",
        ) {
            jarsWith(listOf(STARTER_PACKAGE), shipped).shouldNotBeEmpty()
        }
        withClue(
            "a test library would ship with a service: `./gradlew :<module>:dependencyInsight --configuration " +
                "runtimeClasspath --dependency <name>` shows what brings it, and " +
                "backend/command-service/build.gradle.kts shows how to exclude it",
        ) {
            jarsWith(TEST_LIBRARY_PACKAGES, shipped) shouldBe emptyList()
        }
    }

    @Test
    fun `the jars of JUnit and Awaitility are reported, and the jar of the Kotlin standard library is not`() {
        val junit = jarOf(Test::class.java)
        val awaitility = jarOf(Awaitility::class.java)
        val kotlin = jarOf(Unit::class.java)

        jarsWith(TEST_LIBRARY_PACKAGES, listOf(junit, awaitility, kotlin)) shouldBe
            listOf(awaitility.name, junit.name).sorted()
    }

    /** The names of [jars] that hold a class or a resource of one of [packages], sorted. */
    private fun jarsWith(packages: List<String>, jars: List<File>): List<String> =
        jars
            .filter { jar ->
                JarFile(jar).use { file ->
                    file.entries().asSequence().any { entry -> packages.any(entry.name::startsWith) }
                }
            }
            .map { it.name }
            .sorted()

    private fun jarOf(type: Class<*>): File = File(type.protectionDomain.codeSource.location.toURI())

    private companion object {
        const val CLASSPATH_PROPERTY = "courses.shippedRuntimeClasspath"

        /** A package of a library that no backend module declares: it arrives only behind a starter. */
        const val STARTER_PACKAGE = "org/springframework/boot/autoconfigure/"

        /** The packages of the test libraries, as the entries of a jar spell them. */
        val TEST_LIBRARY_PACKAGES: List<String> =
            listOf(
                "io/axoniq/framework/testcontainer/",
                "org/testcontainers/",
                "org/rnorth/",
                "com/github/dockerjava/",
                "com/sun/jna/",
                "org/junit/",
                "org/opentest4j/",
                "org/hamcrest/",
                "org/awaitility/",
            )
    }
}
