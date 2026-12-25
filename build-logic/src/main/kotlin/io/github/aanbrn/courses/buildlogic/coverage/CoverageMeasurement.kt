// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

/**
 * The measured coverage of one scope together with its bounds.
 *
 * @property name the name of the scope as the summary table shows it.
 * @property lines the line counts of the scope.
 * @property branches the branch counts of the scope.
 * @property lineBound the minimum line coverage in percent.
 * @property branchBound the minimum branch coverage in percent.
 */
internal data class ScopeCoverage(
    val name: String,
    val lines: Ratio,
    val branches: Ratio,
    val lineBound: Int,
    val branchBound: Int,
)

/** Measures the two coverage scopes with the class patterns and the bounds of [CoverageTiers]. */
internal object CoverageMeasurement {
    /**
     * Measures both scopes of [classes]: the whole backend first and the high tier second. Kover removes the excluded
     * classes from its own reports and they are removed again here, so an exclusion holds even for a report that was
     * produced without the filter.
     */
    fun measure(classes: List<ClassCoverage>): List<ScopeCoverage> {
        val backend = classes.filterNot { matchesAny(it.name, CoverageTiers.EXCLUDED_CLASSES.keys) }
        val highTier = backend.filter { matchesAny(it.name, CoverageTiers.HIGH_TIER_CLASSES) }
        return listOf(
            ScopeCoverage(
                "Whole backend",
                backend.sumLines(),
                backend.sumBranches(),
                CoverageTiers.ALL_LINE,
                CoverageTiers.ALL_BRANCH,
            ),
            ScopeCoverage(
                "High tier",
                highTier.sumLines(),
                highTier.sumBranches(),
                CoverageTiers.HIGH_LINE,
                CoverageTiers.HIGH_BRANCH,
            ),
        )
    }

    /** Whether [className] matches one of the Kover class [patterns]. */
    private fun matchesAny(className: String, patterns: Iterable<String>): Boolean = patterns.any {
        glob(it).matches(className)
    }

    private fun glob(pattern: String): Regex =
        Regex(
            pattern
                .map { character ->
                    when (character) {
                        '*' -> ".*"
                        '?' -> "."
                        else -> Regex.escape(character.toString())
                    }
                }
                .joinToString(separator = ""),
        )

    private fun List<ClassCoverage>.sumLines(): Ratio = fold(Ratio(0, 0)) { sum, next -> sum + next.lines }

    private fun List<ClassCoverage>.sumBranches(): Ratio = fold(Ratio(0, 0)) { sum, next -> sum + next.branches }
}
