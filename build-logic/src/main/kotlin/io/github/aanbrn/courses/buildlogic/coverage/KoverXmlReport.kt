// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

import io.github.aanbrn.courses.buildlogic.childElements
import io.github.aanbrn.courses.buildlogic.parseSecurely
import java.io.File
import org.w3c.dom.Element

/**
 * The line and branch counts of one class of the report.
 *
 * @property name the fully qualified class name, written with dots.
 * @property lines the line counts of the class.
 * @property branches the branch counts of the class.
 */
internal data class ClassCoverage(val name: String, val lines: Ratio, val branches: Ratio)

/**
 * The reader of the XML report that Kover writes, in the JaCoCo XML format: one `class` element per class, each with
 * its own `LINE` and `BRANCH` counters, and class names written with slashes.
 */
internal object KoverXmlReport {
    /**
     * Reads the coverage of every class of the [report]; a missing counter reads as nothing covered and nothing missed.
     */
    fun readClasses(report: File): List<ClassCoverage> {
        val classes = parseSecurely(report, report.path).getElementsByTagName("class")
        return (0 until classes.length).map { index ->
            val element = classes.item(index) as Element
            ClassCoverage(
                name = element.getAttribute("name").replace('/', '.'),
                lines = element.counter("LINE"),
                branches = element.counter("BRANCH"),
            )
        }
    }

    private fun Element.counter(type: String): Ratio =
        childElements()
            .firstOrNull { it.tagName == "counter" && it.getAttribute("type") == type }
            ?.let { Ratio(covered = it.getAttribute("covered").toLong(), missed = it.getAttribute("missed").toLong()) }
            ?: Ratio(covered = 0, missed = 0)
}
