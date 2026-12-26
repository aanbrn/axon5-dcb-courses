// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.qodana

import io.github.aanbrn.courses.buildlogic.parseSecurely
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
 * Fails the build when the committed Qodana profile, entry-point list or exclude list drifts from the policy of
 * ADR-0018.
 *
 * The profile `.qodana/profiles/courses.xml` must differ from IntelliJ's `Default` profile only in the listed tools,
 * their options and the listed switched-off tools, `.qodana/entry-points.xml` must hold exactly the listed annotations,
 * and the `exclude` list of `qodana.yaml` must name exactly the listed inspections and directory prefixes. Any of the
 * three files alone can switch an inspection off or hide findings behind a broad entry point or exclusion while the
 * required Qodana job stays green, so the policy lives in the governed `courses.governance.gradle.kts`. All inputs are
 * declared as file collections, which tolerate a missing file, so that a missing file produces a message that names it.
 * Every difference is collected and reported once; `parseSecurely` reads the XML files, and `qodana.yaml` is read with
 * a fixed-shape line reader instead of a YAML library.
 */
@CacheableTask
abstract class QodanaConfigurationCheck : DefaultTask() {

    /** The committed profile, `.qodana/profiles/courses.xml`. */
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val profileFile: ConfigurableFileCollection

    /** The committed entry-point list, `.qodana/entry-points.xml`. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val entryPointsFile: ConfigurableFileCollection

    /** The committed Qodana configuration, `qodana.yaml`. */
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val configFile: ConfigurableFileCollection

    /** The value of the profile's `myName` option. */
    @get:Input abstract val profileName: Property<String>

    /** The allowed inspection tools, each with the `level` it must keep. */
    @get:Input abstract val toolLevels: MapProperty<String, String>

    /**
     * The allowed tools that the profile must switch off, with `enabled` and `enabled_by_default` both `false`. Each
     * name is also a key of [toolLevels], which pins its level. A name that is not a key of [toolLevels] can never
     * appear in the profile, so that inspection keeps its `Default` state, which only makes the gate stricter.
     */
    @get:Input abstract val disabledTools: SetProperty<String>

    /** The exact option values of the allowed tools, keyed `<tool>.<option>`. */
    @get:Input abstract val toolOptions: MapProperty<String, String>

    /** The exact set of fully qualified entry-point annotations. */
    @get:Input abstract val entryPoints: SetProperty<String>

    /**
     * The exact `exclude` list of `qodana.yaml`: each inspection name with the directory prefixes it is excluded for.
     */
    @get:Input abstract val excludes: MapProperty<String, List<String>>

    /** The file the verified policy summary is written to. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Compares the three files with the policy and fails with every difference. */
    @TaskAction
    fun check() {
        val profileRoot = parseSecurely(existing(profileFile, PROFILE_PATH), PROFILE_PATH)
        val entryPointsRoot = parseSecurely(existing(entryPointsFile, ENTRY_POINTS_PATH), ENTRY_POINTS_PATH)
        val configText = existing(configFile, QODANA_CONFIG_PATH).readText()
        val policy = ProfilePolicy(profileName.get(), toolLevels.get(), toolOptions.get(), disabledTools.get())
        val problems = buildList {
            addAll(profileProblems(profileRoot, policy))
            addAll(entryPointProblems(entryPointsRoot, entryPoints.get()))
            addAll(excludeProblems(configText, excludes.get()))
        }
        if (problems.isNotEmpty()) {
            throw GradleException(failureMessage(problems))
        }
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(
                "profile ${policy.name}: ${policy.levels.size} tools (${policy.disabled.size} switched off), " +
                    "${entryPoints.get().size} entry points, ${excludes.get().size} excludes\n",
            )
        }
    }

    private fun existing(files: ConfigurableFileCollection, path: String): File =
        files.files.singleOrNull()?.takeIf { it.isFile } ?: throw GradleException("$path is missing.")

    private fun failureMessage(problems: List<String>): String = buildString {
        appendLine(
            "The Qodana profile, entry-point list or exclude list of qodana.yaml deviates from the committed policy:",
        )
        problems.forEach { appendLine("  $it") }
        appendLine()
        append(
            "The policy is declared in courses.governance.gradle.kts and explained in ADR-0018; change it " +
                "deliberately in the same pull request (governed paths). The build directories that the exclude list " +
                "must cover follow the projects of the build.",
        )
    }
}
