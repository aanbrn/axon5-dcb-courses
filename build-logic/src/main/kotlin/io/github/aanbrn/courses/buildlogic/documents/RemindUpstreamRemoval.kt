// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import io.github.aanbrn.courses.buildlogic.documents.UpstreamRecordRules.STATUS_FIXED_UPSTREAM
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/**
 * Warns about every upstream record that is fixed upstream while its workaround is still in the code, so that the
 * workaround goes when the removal criteria of the record hold (ADR-0013).
 *
 * The task has no output, so Gradle runs it in every build that checks the records and never skips it as up to date.
 */
@DisableCachingByDefault(because = "it only prints, and a skipped reminder reminds nobody")
abstract class RemindUpstreamRemoval : DefaultTask() {

    /** The record files, the Markdown files directly in `docs/upstream/`, as a file tree rooted at the repository. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val records: ConfigurableFileCollection

    /** Prints one warning for each of the [records] whose workaround may go. */
    @TaskAction
    fun remind() {
        UpstreamRecordRules.readAll(records)
            .filter { it.workaround && it.status == STATUS_FIXED_UPSTREAM }
            .forEach {
                logger.warn(
                    "{} is fixed upstream, but its workaround is still in the code. Remove it when the Removal " +
                        "criteria in {} hold.",
                    it.id,
                    it.path,
                )
            }
    }
}
