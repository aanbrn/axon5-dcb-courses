// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.detekt

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.io.File

/**
 * The manifest of the stale-suppression variants and the one owner of its format: [StaleSuppressionVariants] writes it
 * and [StaleSuppressionCheck] reads it. It is a JSON object whose `variants` list holds one [Entry] per variant.
 */
internal object StaleSuppressionManifest {
    /**
     * One variant of the manifest.
     *
     * @property index the number of the variant, which names its directory
     * @property path the repository-relative path of the source file, with `/` separators
     * @property line the 1-based line of the suppression annotation
     * @property annotation the annotation name as written
     * @property id the suppression id as written, which the variant switches off
     * @property accepts the rule ids that [id] names, or [DetektRuleCatalogue.ALL_RULES] alone
     */
    data class Entry(
        val index: Int,
        val path: String,
        val line: Int,
        val annotation: String,
        val id: String,
        val accepts: Set<String>,
    )

    /** Writes [entries] to [file], in their order, creating its directory. */
    fun write(file: File, entries: List<Entry>) {
        val variants = entries.map {
            linkedMapOf(
                "index" to it.index,
                "path" to it.path,
                "line" to it.line,
                "annotation" to it.annotation,
                "id" to it.id,
                "accepts" to it.accepts.toList(),
            )
        }
        file.parentFile.mkdirs()
        file.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(mapOf("variants" to variants))) + "\n")
    }

    /** Reads the entries of the manifest [file], in the order in which they were written. */
    fun read(file: File): List<Entry> {
        val root = JsonSlurper().parse(file) as Map<*, *>
        return (root["variants"] as List<*>).map { raw ->
            val entry = raw as Map<*, *>
            Entry(
                index = (entry["index"] as Number).toInt(),
                path = entry["path"] as String,
                line = (entry["line"] as Number).toInt(),
                annotation = entry["annotation"] as String,
                id = entry["id"] as String,
                accepts = (entry["accepts"] as List<*>).map { it as String }.toSet(),
            )
        }
    }
}
