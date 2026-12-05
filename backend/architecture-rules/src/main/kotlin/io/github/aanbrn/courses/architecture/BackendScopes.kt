// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import java.nio.file.Path

/**
 * The backend scopes, directories and tables that only the rules of this module and the catalogue generator read. The
 * repository-wide scopes live in `ArchitectureScopes` of `:code-rules`.
 *
 * Every path is relative to the repository root, which Konsist finds by walking up from the working directory of the
 * test task. A scope that points at a wrong directory is empty, so every rule asserts with `strict = true` and
 * `BackendScopeSanityArchitectureTest` names the modules each scope must contain.
 */
object BackendScopes {
    /** The directory of the four contracts modules, relative to the repository root (D-02). */
    const val CONTRACTS_ROOT = "backend/contracts"

    /** The directory of the command service, relative to the repository root. */
    const val COMMAND_SERVICE_ROOT = "backend/command-service"

    /** The directory of the JVM-backend test library, relative to the repository root. */
    const val TEST_SUPPORT_ROOT = "backend/test-support"

    /** The directory of this module, relative to the repository root. */
    const val ARCHITECTURE_RULES_ROOT = "backend/architecture-rules"

    /** The package that holds one sub-package per decision slice of the command service (D-26). */
    const val SLICE_PACKAGE = "io.github.aanbrn.courses.command.slice"

    /** The only package of the events whose messages live in the diagnostics namespace (D-06). */
    const val DIAGNOSTICS_PACKAGE = "io.github.aanbrn.courses.contracts.events.diagnostics"

    /** The four contracts modules of D-02, which are the directories under [CONTRACTS_ROOT]. */
    val contractsModules: List<String> = listOf("kernel", "commands", "events", "queries")

    /** The Axon packages whose annotations the contracts may import as metadata (D-04). */
    val allowedAxonPackages: List<String> =
        listOf(
            "org.axonframework.messaging.eventhandling.annotation",
            "org.axonframework.messaging.commandhandling.annotation",
            "org.axonframework.messaging.queryhandling.annotation",
            "org.axonframework.eventsourcing.annotation",
            "org.axonframework.modelling.annotation",
        )

    /** The only Jackson package the contracts may import (D-44): the annotations, never the databind runtime. */
    const val ALLOWED_JACKSON_PACKAGE = "com.fasterxml.jackson.annotation"

    /**
     * The packages of the command service that apply to every decision from outside its slice: decision capture,
     * conflict retry and idempotency (D-10, D-26). A slice holds the business rule and never imports one of them.
     */
    val CROSS_CUTTING_PACKAGES: List<String> =
        listOf(
            "io.github.aanbrn.courses.command.capture",
            "io.github.aanbrn.courses.command.retry",
            "io.github.aanbrn.courses.command.idempotency",
        )

    /** The directory of the contracts modules on disk. */
    val contractsDirectory: Path
        get() = ArchitectureScopes.repositoryRoot.resolve(CONTRACTS_ROOT)

    /** Every source set of the four contracts modules. */
    fun contracts(): KoScope = Konsist.scopeFromDirectory(CONTRACTS_ROOT)

    /**
     * Every source set of the modules around the product: the tooling modules, the backend test library and this rules
     * module. The command service never imports a package of these modules.
     */
    fun supportModules(): KoScope =
        Konsist.scopeFromDirectories(
            listOf(ArchitectureScopes.TOOLING_ROOT, TEST_SUPPORT_ROOT, ARCHITECTURE_RULES_ROOT),
        )

    /** The production sources (`src/main/kotlin`) of the command service. */
    fun commandServiceProduction(): KoScope =
        Konsist.scopeFromDirectory(
            "$COMMAND_SERVICE_ROOT/src/${ArchitectureScopes.PRODUCTION_SOURCE_SET}/kotlin",
        )
}
