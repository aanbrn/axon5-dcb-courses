// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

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
