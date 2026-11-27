// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

import com.lemonappdev.konsist.api.container.KoScope
import io.github.aanbrn.courses.architecture.ArchitectureScopes

/** The rejection-code catalogue. */
object RejectionCatalogue {
    /** A rejection code literal. */
    data class CodeLiteral(val code: String, val location: String)

    /** A business rejection code. */
    data class RejectionEntry(
        val code: String,
        val constant: String,
        val command: String?,
        val rule: String,
        val tests: List<String>,
    )

    /** A technical code. */
    data class TechnicalCode(val code: String, val carriedBy: String, val meaning: String)

    /** @return the production sources of the contracts */
    fun productionContracts(): KoScope = ArchitectureScopes.contracts()

    /** @return the test sources of the backend */
    fun backendTests(): KoScope = ArchitectureScopes.backend()

    /**
     * Reads the literals.
     *
     * @param contracts the scope
     * @return the literals
     */
    fun literals(contracts: KoScope): List<CodeLiteral> = emptyList()

    /**
     * Reads the rejections.
     *
     * @param contracts the contracts scope
     * @param tests the test scope
     * @return the entries
     */
    fun rejections(contracts: KoScope, tests: KoScope): List<RejectionEntry> = emptyList()

    /**
     * Reads the technical codes.
     *
     * @param contracts the contracts scope
     * @return the codes
     */
    fun technicalCodes(contracts: KoScope): List<TechnicalCode> = emptyList()

    /**
     * Renders the page.
     *
     * @param rejections the rejections
     * @param technical the technical codes
     * @return the page text
     */
    fun render(rejections: List<RejectionEntry>, technical: List<TechnicalCode>): String = ""
}
