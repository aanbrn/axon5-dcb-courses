// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.backendrules

import com.lemonappdev.konsist.api.verify.assertTrue
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Files
import kotlin.io.path.name
import org.junit.jupiter.api.Test

/**
 * Checks the scope that ADR-0038 sets for the frameworks in the contracts modules: the imports of their sources and the
 * configurations of their build scripts. It also checks that exactly the four modules of ADR-0009 have a build script.
 */
class ContractsArchitectureTest {
    private val contractsProduction = ArchitectureScopes.contractsProduction()

    @Test
    fun `contracts import no Spring in any source set`() {
        ArchitectureScopes.contracts().files.assertTrue(strict = true) { file ->
            file.imports.none { it.name.startsWith("org.springframework") }
        }
    }

    @Test
    fun `contracts production sources import no Jackson 3 runtime`() {
        contractsProduction.files.assertTrue(strict = true) { file ->
            file.imports.none { it.name.startsWith("tools.jackson") }
        }
    }

    @Test
    fun `contracts production sources import only the Axon annotation packages`() {
        contractsProduction.files.assertTrue(strict = true) { file ->
            file.imports
                .filter { it.name.startsWith("org.axonframework") }
                .all { import -> BackendScopes.allowedAxonPackages.any { import.name.startsWith("$it.") } }
        }
    }

    @Test
    fun `contracts production sources import only the Jackson annotation package`() {
        contractsProduction.files.assertTrue(strict = true) { file ->
            file.imports
                .filter { it.name.startsWith("com.fasterxml.jackson") }
                .all { it.name.startsWith("${BackendScopes.ALLOWED_JACKSON_PACKAGE}.") }
        }
    }

    @Test
    fun `exactly the four contracts modules have a build script`() {
        val found =
            Files.newDirectoryStream(BackendScopes.contractsDirectory).use { directories ->
                directories.filter { Files.isRegularFile(it.resolve("build.gradle.kts")) }.map { it.name }.toSet()
            }

        withClue("the modules with a build script under ${ArchitectureScopes.CONTRACTS_ROOT} differ from D-02") {
            found shouldBe BackendScopes.contractsModules.toSet()
        }
    }

    @Test
    fun `contracts build scripts declare Axon and Jackson only as compileOnly or test dependencies`() {
        val violations =
            BackendScopes.contractsModules.flatMap { module ->
                val script = BackendScopes.contractsDirectory.resolve(module).resolve("build.gradle.kts")
                Files.readAllLines(script).mapIndexedNotNull { index, line ->
                    val code = line.trim()
                    val declaresFramework = code.contains("libs.axon") || code.contains("libs.jackson")
                    if (declaresFramework && !code.startsWith("//") && !ALLOWED_DECLARATION.containsMatchIn(code)) {
                        "${ArchitectureScopes.CONTRACTS_ROOT}/$module/build.gradle.kts:${index + 1}: $code"
                    } else {
                        null
                    }
                }
            }

        withClue("a contracts build script puts a framework library on a shipped classpath (D-04, D-44)") {
            violations.shouldBeEmpty()
        }
    }

    private companion object {
        /** A configuration that never reaches a consumer of the contracts module. */
        val ALLOWED_DECLARATION = Regex("^(compileOnly|testImplementation|testRuntimeOnly)\\(")
    }
}
