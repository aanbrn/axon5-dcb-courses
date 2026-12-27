// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.architecturetests

import java.io.File
import org.gradle.api.file.FileCollection
import org.gradle.api.tasks.Internal
import org.gradle.process.CommandLineArgumentProvider

/**
 * Hands the Kotlin scripts that the architecture rules scan to the test JVM as the system property
 * `courses.kotlinScripts`, their absolute paths joined with the path separator. Gradle calls it when the test task
 * runs, so the files are resolved then and never at configuration time.
 *
 * @property scripts the scripts. They are `@Internal` here because the test task declares them as an input itself.
 */
class KotlinScriptArguments(@get:Internal val scripts: FileCollection) : CommandLineArgumentProvider {
    /** @return the one `-Dcourses.kotlinScripts=<paths>` argument */
    override fun asArguments(): List<String> =
        listOf("-Dcourses.kotlinScripts=" + scripts.files.joinToString(File.pathSeparator) { it.absolutePath })
}
