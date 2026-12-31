// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.backendrules

import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Files
import org.junit.jupiter.api.Test

/**
 * Proves that the scopes of `BackendScopes` see the modules they are meant to see. A Konsist rule on an empty or
 * misplaced scope passes silently, so this test names the module that is missing from a scope (RESEARCH Pitfall 4). The
 * scopes of `ArchitectureScopes` are checked by `ScopeSanityArchitectureTest` of `:code-rules`.
 */
class BackendScopeSanityArchitectureTest {
    @Test
    fun `each of the four contracts modules exists under the contracts scope root with a build script`() {
        val root = BackendScopes.contractsDirectory

        BackendScopes.contractsModules.forEach { module ->
            withClue(
                "the contracts module '$module' has no build.gradle.kts under ${ArchitectureScopes.CONTRACTS_ROOT}",
            ) {
                Files.isRegularFile(root.resolve(module).resolve("build.gradle.kts")) shouldBe true
            }
        }
    }

    @Test
    fun `the command service production scope holds slice classes`() {
        val slicePackages =
            BackendScopes.commandServiceProduction()
                .classes()
                .mapNotNull { it.packagee?.name }
                .filter { it.startsWith("${BackendScopes.SLICE_PACKAGE}.") }

        withClue("the command service production scope holds no class below ${BackendScopes.SLICE_PACKAGE}") {
            slicePackages.shouldNotBeEmpty()
        }
    }

    @Test
    fun `the events production scope holds the event catalogue`() {
        BackendScopes.eventsProduction().files.map { it.name } shouldContain "EventCatalogue"
    }

    @Test
    fun `the support modules scope holds the tooling, test support, catalogues and backend rules sources`() {
        val paths = BackendScopes.supportModules().files.map { ArchitectureScopes.relativePath(it.path) }

        listOf("tooling/", "backend/test-support/", "backend/catalogues/", "backend/backend-rules/").forEach { prefix ->
            withClue("the support modules scope holds no file below $prefix") {
                paths.any { it.startsWith(prefix) } shouldBe true
            }
        }
    }

    @Test
    fun `the contracts scope holds the diagnostics package`() {
        val diagnosticsClasses =
            ArchitectureScopes.contracts().classes().filter { it.packagee?.name == BackendScopes.DIAGNOSTICS_PACKAGE }

        withClue("the contracts scope holds no class in ${BackendScopes.DIAGNOSTICS_PACKAGE}") {
            diagnosticsClasses.shouldNotBeEmpty()
        }
    }

    @Test
    fun `every cross-cutting package of the command service holds a class`() {
        val packagesWithClasses =
            BackendScopes.commandServiceProduction().classesAndInterfacesAndObjects().mapNotNull { it.packagee?.name }

        BackendScopes.CROSS_CUTTING_PACKAGES.forEach { crossCutting ->
            withClue("the command service production scope holds no class in the package $crossCutting") {
                packagesWithClasses.contains(crossCutting) shouldBe true
            }
        }
    }
}
