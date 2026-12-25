// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.qodana

import io.github.aanbrn.courses.buildlogic.childElements
import org.w3c.dom.Element

/** Where the Qodana entry-point list is committed. */
internal const val ENTRY_POINTS_PATH = ".qodana/entry-points.xml"

private val ITEM_ATTRIBUTES = setOf("index", "class", "itemvalue")

/** Every way the root element of the entry-point list differs from the [expected] annotation set. */
internal fun entryPointProblems(root: Element, expected: Set<String>): List<String> {
    if (root.tagName != "project") {
        return listOf("$ENTRY_POINTS_PATH: the root element must be <project>, not <${root.tagName}>")
    }
    val problems = root.attributeProblems("$ENTRY_POINTS_PATH <project>", setOf("version"))
    val list = entryPointList(root)
    return problems +
        if (list == null) {
            listOf(
                "$ENTRY_POINTS_PATH must hold exactly one <component name=\"EntryPointsManager\"> " +
                    "with exactly one <list>",
            )
        } else {
            listProblems(list, expected)
        }
}

private fun listProblems(list: Element, expected: Set<String>): List<String> {
    val problems = list.attributeProblems("$ENTRY_POINTS_PATH <list>", setOf("size")).toMutableList()
    val items = list.childElements()
    if (list.getAttribute("size").toIntOrNull() != items.size) {
        problems +=
            "$ENTRY_POINTS_PATH: the list size `${list.getAttribute("size")}` does not match its ${items.size} items"
    }
    items.forEachIndexed { position, item -> problems += itemProblems(position, item) }
    problems += valueProblems(items.map { it.getAttribute("itemvalue") }, expected)
    return problems
}

private fun entryPointList(root: Element): Element? {
    val component =
        root.childElements().singleOrNull()?.takeIf {
            it.tagName == "component" && it.getAttribute("name") == "EntryPointsManager"
        }
    return component?.childElements()?.singleOrNull()?.takeIf { it.tagName == "list" }
}

private fun itemProblems(position: Int, item: Element): List<String> {
    val where = "$ENTRY_POINTS_PATH item $position"
    val problems = item.attributeProblems(where, ITEM_ATTRIBUTES).toMutableList()
    if (item.tagName != "item") {
        problems += "$where: element <${item.tagName}> is not allowed"
    }
    if (item.getAttribute("class") != "java.lang.String") {
        problems += "$where: class is `${item.getAttribute("class")}`, expected `java.lang.String`"
    }
    if (item.getAttribute("index") != position.toString()) {
        problems += "$where: index is `${item.getAttribute("index")}`, expected `$position`"
    }
    return problems
}

private fun valueProblems(values: List<String>, expected: Set<String>): List<String> {
    val problems = mutableListOf<String>()
    problems +=
        values
            .groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()
            .map {
                "entry point `$it` is listed more than once"
            }
    for (value in values.distinct()) {
        when {
            value.contains('*') || value.contains('?') -> problems += "entry point `$value` is a wildcard pattern"
            value !in expected -> problems += "entry point `$value` is not allowed${axonHint(value)}"
        }
    }
    (expected - values.toSet()).sorted().forEach { problems += "entry point `$it` is missing" }
    return problems
}

private fun axonHint(value: String): String =
    if (value.startsWith("org.axonframework")) {
        ": Axon annotations are covered by the pinned Axon Framework plugin only, never by an entry point"
    } else {
        ""
    }
