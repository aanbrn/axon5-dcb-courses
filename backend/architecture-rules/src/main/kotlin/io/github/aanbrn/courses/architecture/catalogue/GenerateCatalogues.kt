// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

/**
 * The generated catalogue pages by file name, as `./gradlew generateCatalogues` writes them below `docs/catalogues`.
 *
 * `generateCatalogues` writes these texts and `CatalogueArchitectureTest` compares them with the committed files, so
 * the generator and the drift check read the one function and cannot disagree.
 *
 * @return the text of each page, keyed by its file name
 */
fun generatedPages(): Map<String, String> =
    mapOf(
        RejectionCatalogue.PAGE_NAME to RejectionCatalogue.page(),
        RuleCatalogue.PAGE_NAME to RuleCatalogue.page(),
    )

/**
 * Writes every generated page into the directory named by the first argument, which it creates when it is missing.
 *
 * The task `generateCatalogues` runs this with the working directory at the repository root, which is where Konsist
 * finds the sources.
 *
 * @param args the output directory
 */
fun main(args: Array<String>) {
    require(args.size == 1) { "Usage: GenerateCatalogues <output directory>" }
    val directory = Path(args.single()).createDirectories()
    generatedPages().forEach { (name, text) -> directory.resolve(name).writeText(text) }
}
