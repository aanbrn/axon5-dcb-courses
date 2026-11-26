// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import java.io.File
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.api.GradleException
import org.w3c.dom.Element
import org.xml.sax.SAXException

/**
 * Parses [file] with a parser that never resolves anything outside the file: secure processing is on, a DOCTYPE
 * declaration is rejected outright, and external entities, external DTDs and XInclude are off.
 *
 * @param file the XML file to parse
 * @param path the repository path of [file], used in messages
 * @return the root element, with comments already dropped
 * @throws GradleException when the file is not well-formed or declares a DOCTYPE
 */
internal fun parseSecurely(file: File, path: String): Element {
    val factory =
        DocumentBuilderFactory.newInstance().apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            isXIncludeAware = false
            isExpandEntityReferences = false
            isIgnoringComments = true
        }
    return try {
        factory.newDocumentBuilder().parse(file).documentElement
    } catch (e: SAXException) {
        throw GradleException(
            "$path is not well-formed XML or declares a DOCTYPE, which is never accepted: ${e.message}",
            e,
        )
    }
}

/** The element children of this element, in document order; text and whitespace nodes are skipped. */
internal fun Element.childElements(): List<Element> =
    (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>()

/** The attributes of this element as a name-to-value map. */
internal fun Element.attributeMap(): Map<String, String> =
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
