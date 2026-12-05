// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * Proves that the repository-wide scopes of the other rules see the modules they are meant to see. A Konsist rule on an
 * empty or misplaced scope passes silently, so this test names the module that is missing from a scope (RESEARCH
 * Pitfall 4). The backend scopes are checked by `BackendScopeSanityArchitectureTest` of `:architecture-rules`.
 */
class ScopeSanityArchitectureTest {
    @Test
    fun `the backend scope holds the serialization and command service sources`() {
        val paths = ArchitectureScopes.backend().files.map { it.path.replace('\\', '/') }

        listOf("serialization-jackson", "command-service").forEach { module ->
            withClue("the backend scope holds no source of the '$module' module") {
                paths.any { it.contains("/${ArchitectureScopes.BACKEND_ROOT}/$module/src/") } shouldBe true
            }
        }
    }

    @Test
    fun `the Kotlin source scope holds backend, tooling and build-logic sources and nothing below a hidden directory`() {
        val paths = ArchitectureScopes.kotlinSources().files.map { ArchitectureScopes.relativePath(it.path) }

        listOf("backend/", "tooling/", "build-logic/src/main/", "build-logic/src/functionalTest/").forEach { prefix ->
            withClue("the Kotlin source scope holds no file below $prefix") {
                paths.any { it.startsWith(prefix) } shouldBe true
            }
        }
        withClue("the Kotlin source scope holds a file below a hidden directory") {
            paths.filter { path -> path.split('/').any { it.startsWith(".") } }.shouldBeEmpty()
        }
    }

    @Test
    fun `the Kotlin script list holds the root, module, build-logic and CI scripts and nothing below a hidden or build directory`() {
        val paths = ArchitectureScopes.kotlinScripts().map { ArchitectureScopes.relativePath(it.toString()) }

        listOf(
                "build.gradle.kts",
                "settings.gradle.kts",
                "build-logic/settings.gradle.kts",
                "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts",
                "tooling/code-rules/build.gradle.kts",
                "scripts/ci/maven-central-mirror.init.gradle.kts",
            )
            .forEach { script ->
                withClue("the Kotlin script list does not hold $script") { paths shouldContain script }
            }
        withClue("the Kotlin script list holds a script below a hidden or build directory") {
            paths
                .filter { path -> path.split('/').dropLast(1).any { it.startsWith(".") || it == "build" } }
                .shouldBeEmpty()
        }
    }

    @Test
    fun `the test scope holds sources of every suite that a rule checks`() {
        val sourceSets = ArchitectureScopes.testSources().files.mapNotNull { ArchitectureScopes.sourceSetOf(it.path) }

        sourceSets.toSet() shouldContainAll setOf("test", "componentTest", "integrationTest", "functionalTest")
    }
}
