// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import groovy.json.JsonOutput
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Writes the upstream records under `docs/upstream/` that are not settled as JSON, so that the dependency-update
 * advisory reads them without rules of its own about a record (ADR-0031).
 *
 * The file holds an array with one object per record, sorted by path. Its keys are `id`, `title`, `product`, `status`,
 * `path` and `removalCriteria`, and every value is a string that is not empty.
 */
@CacheableTask
abstract class ExportUpstreamRecords : DefaultTask() {

    /** The record files, the Markdown files directly in `docs/upstream/`, as a file tree rooted at the repository. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val records: ConfigurableFileCollection

    /** The JSON file with the content of the unsettled [records]. */
    @get:OutputFile abstract val json: RegularFileProperty

    /** Writes the content of the unsettled [records] to [json]. */
    @TaskAction
    fun export() {
        val content =
            UpstreamRecordRules.readAll(records)
                .filterNot { UpstreamRecordRules.isSettled(it) }
                .map {
                    linkedMapOf(
                        "id" to it.id,
                        "title" to it.title,
                        "product" to it.product,
                        "status" to it.status,
                        "path" to it.path,
                        "removalCriteria" to it.removalCriteria,
                    )
                }
        json.get().asFile.apply {
            parentFile.mkdirs()
            writeText(JsonOutput.prettyPrint(JsonOutput.toJson(content)) + "\n")
        }
    }
}
