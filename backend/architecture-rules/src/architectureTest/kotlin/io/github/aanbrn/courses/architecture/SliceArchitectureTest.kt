// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import org.junit.jupiter.api.Test

/**
 * Slices stay slices (D-26, D-10, TEST-06): every sub-package of `command.slice` is one self-contained decision, and
 * everything that applies to a decision from outside lives beside the slices, never inside one.
 *
 * - A slice file imports nothing from another slice. The root `slice` package, which holds shared helpers such as
 *   `eventName`, belongs to no slice and is open to all.
 * - A slice file imports nothing from the cross-cutting packages (decision capture, conflict retry, idempotency), so a
 *   slice holds the business rule and no capture, retry or idempotency code.
 * - A slice holds exactly one decision model, the class annotated `@EventSourced`.
 * - Every command handler injects the decision model of its own slice, and only that: a handler never reaches into the
 *   model of another slice.
 * - The command service imports no tooling package, meaning a package of a module around the product (the tooling
 *   modules and the backend test library), and the contracts import nothing of the command service, so the dependency
 *   between the modules points one way.
 *
 * The rules scan the production sources of the command service, whose scope is non-empty through the slices, the
 * cross-cutting packages and the support modules that the scope sanity test names.
 */
class SliceArchitectureTest {
    private val production = BackendScopes.commandServiceProduction()

    private val sliceFiles: List<KoFileDeclaration> = production.files.filter { sliceOf(it.packagee?.name) != null }

    @Test
    fun `a slice imports nothing from another slice`() {
        sliceFiles.assertTrue(strict = true) { file ->
            val slice = checkNotNull(sliceOf(file.packagee?.name))
            val foreign =
                file.imports
                    .map { it.name }
                    .filter { name ->
                        val rest = name.removePrefix("${BackendScopes.SLICE_PACKAGE}.")
                        name != rest && '.' in rest && rest.substringBefore('.') != slice
                    }
            foreign.forEach { addFailureReason("${file.name}: slice '$slice' must not import the other slice at $it") }
            foreign.isEmpty()
        }
    }

    @Test
    fun `a slice imports nothing from the cross-cutting packages`() {
        sliceFiles.assertTrue(strict = true) { file ->
            val crossCutting = file.imports.map { it.name }.filter { name -> name.isInAny(CROSS_CUTTING) }
            crossCutting.forEach {
                addFailureReason(
                    "${file.name}: a slice holds no capture, retry or idempotency code, yet it imports $it",
                )
            }
            crossCutting.isEmpty()
        }
    }

    @Test
    fun `a slice holds exactly one decision model`() {
        val modelsBySlice =
            sliceFiles
                .groupBy { checkNotNull(sliceOf(it.packagee?.name)) }
                .mapValues { [_, files] ->
                    files
                        .flatMap { it.classes(includeNested = true) }
                        .filter { it.hasAnnotationWithName("EventSourced") }
                        .map { it.name }
                }
        val violations =
            modelsBySlice
                .filterValues { it.size != 1 }
                .map { [slice, models] ->
                    "slice '$slice' holds ${models.size} classes annotated @EventSourced ($models) instead of one"
                }

        modelsBySlice.keys.shouldNotBeEmpty()
        withClue("a slice must hold exactly one decision model (D-26)") { violations.shouldBeEmpty() }
    }

    @Test
    fun `a command handler injects only the decision model of its own slice`() {
        val handlers =
            sliceFiles
                .flatMap { it.classes(includeNested = true) }
                .flatMap { it.functions() }
                .filter { it.hasAnnotationWithName("CommandHandler") }

        handlers.assertTrue(strict = true) { handler ->
            val slicePackage = handler.containingFile.packagee?.name
            val injected = handler.parameters.filter { it.hasAnnotationWithName("InjectEntity") }
            val foreign = injected.filter { it.type.asClassDeclaration()?.packagee?.name != slicePackage }
            if (injected.isEmpty()) {
                addFailureReason("${handler.containingFile.name}: handler '${handler.name}' injects no decision model")
            }
            foreign.forEach {
                addFailureReason(
                    "${handler.containingFile.name}: handler '${handler.name}' injects ${it.type.name}, " +
                        "which is not declared in its own slice package $slicePackage",
                )
            }
            injected.isNotEmpty() && foreign.isEmpty()
        }
    }

    @Test
    fun `the command service imports no tooling package`() {
        val toolingPackages = BackendScopes.supportModules().files.mapNotNull { it.packagee?.name }.toSet()

        toolingPackages.shouldNotBeEmpty()
        production.files.assertTrue(strict = true) { file ->
            val tooling = file.imports.map { it.name }.filter { name -> name.isInAny(toolingPackages) }
            tooling.forEach { addFailureReason("${file.name}: production code of the command service imports $it") }
            tooling.isEmpty()
        }
    }

    @Test
    fun `the contracts import nothing of the command service`() {
        ArchitectureScopes.contracts().files.assertTrue(strict = true) { file ->
            val service = file.imports.map { it.name }.filter { name -> name.isInAny(listOf(COMMAND_SERVICE_PACKAGE)) }
            service.forEach { addFailureReason("${file.name}: a contracts source imports $it") }
            service.isEmpty()
        }
    }

    /** The name of the slice a package belongs to, or `null` when the package is no sub-package of the slices. */
    private fun sliceOf(packageName: String?): String? =
        packageName
            ?.takeIf { it.startsWith("${BackendScopes.SLICE_PACKAGE}.") }
            ?.removePrefix("${BackendScopes.SLICE_PACKAGE}.")
            ?.substringBefore('.')

    /** Whether this import path is one of [packages] or lies below one of them. */
    private fun String.isInAny(packages: Collection<String>): Boolean = packages.any {
        this == it || startsWith("$it.")
    }

    private companion object {
        val CROSS_CUTTING: List<String> = BackendScopes.CROSS_CUTTING_PACKAGES

        /** The package of the command service, whose sub-packages the contracts must never import. */
        const val COMMAND_SERVICE_PACKAGE = "io.github.aanbrn.courses.command"
    }
}
