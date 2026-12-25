// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.qodana

import org.w3c.dom.Element

/** The attributes of this element as a name-to-value map. */
private fun Element.attributeMap(): Map<String, String> =
    (0 until attributes.length).associate { attributes.item(it).nodeName to attributes.item(it).nodeValue }

/**
 * Reports every attribute of this element whose name is not in [allowed], and every one of [allowed] it lacks.
 *
 * @param where how the element is named in a message
 * @param allowed the exact set of attribute names the element must carry
 */
internal fun Element.attributeProblems(where: String, allowed: Set<String>): List<String> {
    val present = attributeMap().keys
    return (present - allowed).sorted().map { "$where: attribute `$it` is not allowed" } +
        (allowed - present).sorted().map { "$where: attribute `$it` is missing" }
}
