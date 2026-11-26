// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when the committed Qodana profile or entry-point list drifts from the policy of ADR-0018.
 *
 * The profile `.qodana/profiles/courses.xml` must differ from IntelliJ's `Default` profile only in the listed tools and
 * options, and `.qodana/entry-points.xml` must hold exactly the listed annotations. Either file alone can switch an
 * inspection off or hide findings behind a broad entry point while the required Qodana job stays green, so the policy
 * lives in the governed `courses.governance.gradle.kts`. Both inputs are declared as file collections, which tolerate a
 * missing file, so that a missing file produces a message that names it. Every difference is collected and reported
 * once; neither file is ever parsed with a DOCTYPE or an external entity.
 */
@CacheableTask
abstract class QodanaProfileCheck : DefaultTask() {

    /** The committed profile, `.qodana/profiles/courses.xml`. */
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val profileFile: ConfigurableFileCollection

    /** The committed entry-point list, `.qodana/entry-points.xml`. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val entryPointsFile: ConfigurableFileCollection

    /** The value of the profile's `myName` option. */
    @get:Input abstract val profileName: Property<String>

    /** The allowed inspection tools, each with the `level` it must keep. */
    @get:Input abstract val toolLevels: MapProperty<String, String>

    /** The exact option values of the allowed tools, keyed `<tool>.<option>`. */
    @get:Input abstract val toolOptions: MapProperty<String, String>

    /** The exact set of fully qualified entry-point annotations. */
    @get:Input abstract val entryPoints: SetProperty<String>

    /** The file the verified policy summary is written to. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Compares both files with the policy and fails with every difference. */
    @TaskAction
    fun check() {
        val profileRoot = parseSecurely(existing(profileFile, PROFILE_PATH), PROFILE_PATH)
        val entryPointsRoot = parseSecurely(existing(entryPointsFile, ENTRY_POINTS_PATH), ENTRY_POINTS_PATH)
        val policy = ProfilePolicy(profileName.get(), toolLevels.get(), toolOptions.get())
        val problems = profileProblems(profileRoot, policy) + entryPointProblems(entryPointsRoot, entryPoints.get())
        if (problems.isNotEmpty()) {
            throw GradleException(failureMessage(problems))
        }
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText("profile ${policy.name}: ${policy.levels.size} tools, ${entryPoints.get().size} entry points\n")
        }
    }

    private fun existing(files: ConfigurableFileCollection, path: String): File =
        files.files.singleOrNull()?.takeIf { it.isFile } ?: throw GradleException("$path is missing.")

    private fun failureMessage(problems: List<String>): String = buildString {
        appendLine("The Qodana profile or entry-point list deviates from the committed policy:")
        problems.forEach { appendLine("  $it") }
        appendLine()
        append(
            "The allowed deviations are declared in courses.governance.gradle.kts and explained in ADR-0018; " +
                "change them deliberately in the same pull request (governed paths).",
        )
    }
}
