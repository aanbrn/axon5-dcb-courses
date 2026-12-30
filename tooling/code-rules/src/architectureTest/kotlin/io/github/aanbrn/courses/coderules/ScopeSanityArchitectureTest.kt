// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * Proves that the scopes of `ArchitectureScopes` see the modules they are meant to see. A Konsist rule on an empty or
 * misplaced scope passes silently, so this test names the module that is missing from a scope (RESEARCH Pitfall 4). The
 * scopes of `BackendScopes` are checked by `BackendScopeSanityArchitectureTest` of `:architecture-rules`.
 */
class ScopeSanityArchitectureTest {
    @Test
    fun `the backend scope holds the serialization and command service sources`() {
        val paths = ArchitectureScopes.backend().files.map { ArchitectureScopes.relativePath(it.path) }

        listOf("serialization-jackson", "command-service").forEach { module ->
            withClue("the backend scope holds no source of the '$module' module") {
                paths.any { it.startsWith("${ArchitectureScopes.BACKEND_ROOT}/$module/src/") } shouldBe true
            }
        }
    }

    @Test
    fun `the backend test scope holds the suites of every level and neither production nor architecture sources`() {
        val sourceSets = ArchitectureScopes.backendTests().files.mapNotNull { ArchitectureScopes.sourceSetOf(it.path) }

        sourceSets.toSet() shouldContainAll setOf("test", "componentTest", "integrationTest")
        sourceSets.intersect(setOf("main", "testFixtures", "architectureTest")).shouldBeEmpty()
    }

    @Test
    fun `the contracts scope holds the kernel, events and commands sources`() {
        val paths = ArchitectureScopes.contracts().files.map { ArchitectureScopes.relativePath(it.path) }

        listOf("kernel", "events", "commands").forEach { module ->
            withClue("the contracts scope holds no source of the '$module' module") {
                paths.any { it.startsWith("${ArchitectureScopes.CONTRACTS_ROOT}/$module/src/") } shouldBe true
            }
        }
    }

    @Test
    fun `the production contracts scope holds the kernel, events and commands and nothing but production sources`() {
        val paths = ArchitectureScopes.contractsProduction().files.map { ArchitectureScopes.relativePath(it.path) }

        listOf("kernel", "events", "commands").forEach { module ->
            withClue("the production contracts scope holds no source of the '$module' module") {
                paths.any { it.startsWith("${ArchitectureScopes.CONTRACTS_ROOT}/$module/src/main/") } shouldBe true
            }
        }
        paths.filterNot { "/src/main/" in it }.shouldBeEmpty()
    }

    @Test
    fun `the tooling scope holds the doctor and code rules sources`() {
        val paths = ArchitectureScopes.tooling().files.map { ArchitectureScopes.relativePath(it.path) }

        listOf("doctor", "code-rules").forEach { module ->
            withClue("the tooling scope holds no source of the '$module' module") {
                paths.any { it.startsWith("${ArchitectureScopes.TOOLING_ROOT}/$module/src/") } shouldBe true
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
    fun `the Kotlin script list holds the root, module, build-logic and CI scripts`() {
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
    }

    @Test
    fun `the test scope holds sources of every suite that a rule checks`() {
        val sourceSets = ArchitectureScopes.testSources().files.mapNotNull { ArchitectureScopes.sourceSetOf(it.path) }

        sourceSets.toSet() shouldContainAll setOf("test", "componentTest", "integrationTest", "functionalTest")
    }
}
