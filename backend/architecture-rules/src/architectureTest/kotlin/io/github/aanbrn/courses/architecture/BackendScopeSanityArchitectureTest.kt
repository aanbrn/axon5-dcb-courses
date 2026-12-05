// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Files
import org.junit.jupiter.api.Test

/**
 * Proves that the backend scopes of the rules in this module see the modules they are meant to see. A Konsist rule on
 * an empty or misplaced scope passes silently, so this test names the module that is missing from a scope (RESEARCH
 * Pitfall 4). The repository-wide scopes are checked by `ScopeSanityArchitectureTest` of `:code-rules`.
 */
class BackendScopeSanityArchitectureTest {
    @Test
    fun `the contracts scope holds the kernel, events and commands sources`() {
        val paths = BackendScopes.contracts().files.map { it.path.replace('\\', '/') }

        listOf("kernel", "events", "commands").forEach { module ->
            withClue("the contracts scope holds no source of the '$module' module") {
                paths.any { it.contains("/${BackendScopes.CONTRACTS_ROOT}/$module/src/") } shouldBe true
            }
        }
    }

    @Test
    fun `each of the four contracts modules exists under the contracts scope root with a build script`() {
        val root = BackendScopes.contractsDirectory

        BackendScopes.contractsModules.forEach { module ->
            withClue(
                "the contracts module '$module' has no build.gradle.kts under ${BackendScopes.CONTRACTS_ROOT}",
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
    fun `the contracts scope holds the diagnostics package`() {
        val diagnosticsClasses =
            BackendScopes.contracts().classes().filter { it.packagee?.name == BackendScopes.DIAGNOSTICS_PACKAGE }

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
