// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.buildscripts

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.FileVisitDetails
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when a build script or build-logic source holds a version literal or uses an eager or cross-project
 * Gradle API, or when a build-logic Kotlin source passes a lambda to `exec`, `javaexec` or `visit`.
 *
 * Versions live in the version catalog and `.java-version` only (INFRA-09), and the build must stay compatible with
 * lazy task configuration, the configuration cache and isolated projects (INFRA-10). detekt cannot resolve the body of
 * a Gradle `Action` lambda, so the build-logic Kotlin sources pass an anonymous function with an explicit receiver to
 * those calls instead (UP-0016). Each finding is reported as `path:line: [rule] source line`, sorted by path and then
 * line number, so the report is identical on every run.
 */
@CacheableTask
abstract class BuildScriptLintCheck : DefaultTask() {

    /** The build scripts, `gradle.properties` and build-logic sources to scan. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val sources: ConfigurableFileCollection

    /** The file the sorted findings are written to; empty when there are none. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Scans every file in [sources] and fails with all findings. */
    @TaskAction
    fun check() {
        val findings = mutableListOf<Finding>()
        // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
        sources.asFileTree.visit(
            fun FileVisitDetails.() {
                if (!isDirectory) {
                    val path = relativePath.pathString
                    findings += scan(path, file.readLines(), rulesFor(path, file.name))
                }
            },
        )
        val sorted = findings.sortedWith(compareBy({ it.path }, { it.line }, { it.rule }))
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(sorted.joinToString(separator = "") { it.render() + "\n" })
        }
        if (sorted.isNotEmpty()) {
            throw GradleException(failureMessage(sorted))
        }
    }

    private fun rulesFor(path: String, name: String): List<Rule> =
        when {
            name == PROPERTIES_FILE -> PROPERTY_RULES
            path.startsWith(BUILD_LOGIC_SOURCES) && name.endsWith(KOTLIN_SOURCE_SUFFIX) -> BUILD_LOGIC_SOURCE_RULES
            else -> SOURCE_RULES
        }

    private fun scan(path: String, lines: List<String>, rules: List<Rule>): List<Finding> =
        lines.withIndex().flatMap { (index, raw) ->
            val text = raw.trim()
            if (isComment(text)) {
                emptyList()
            } else {
                rules.filter { it.pattern.containsMatchIn(text) }.map { Finding(path, index + 1, it.name, text) }
            }
        }

    private fun isComment(trimmed: String): Boolean =
        trimmed.isEmpty() || COMMENT_PREFIXES.any { trimmed.startsWith(it) }

    private fun failureMessage(findings: List<Finding>): String = buildString {
        appendLine("${findings.size} build script governance finding(s):")
        findings.forEach { appendLine("  ${it.render()}") }
        appendLine()
        appendLine(
            "Versions belong in gradle/libs.versions.toml, and the JDK major version in .java-version (INFRA-09).",
        )
        append(
            "Use lazy task APIs (register, named, configureEach) and configure each project " +
                "from its own build script or a convention plugin (INFRA-10).",
        )
        if (findings.any { it.rule == ACTION_LAMBDA }) {
            appendLine()
            append(
                "In build-logic Kotlin sources, pass an anonymous function with an explicit receiver, such as " +
                    "fun ExecSpec.() { ... }, where a Gradle Action takes a lambda: detekt cannot resolve the " +
                    "body of an Action lambda (docs/upstream/0016-detekt-compiler-plugins.md).",
            )
        }
    }

    /** A rule that flags every line matching [pattern] under the name [name]. */
    private class Rule(val name: String, val pattern: Regex)

    /** One violation: [rule] matched [text] on [line] of the file at [path]. */
    private class Finding(val path: String, val line: Int, val rule: String, val text: String) {
        fun render(): String = "$path:$line: [$rule] $text"
    }

    private companion object {
        const val PROPERTIES_FILE = "gradle.properties"
        const val BUILD_LOGIC_SOURCES = "build-logic/src/main/kotlin/"
        const val KOTLIN_SOURCE_SUFFIX = ".kt"
        const val ACTION_LAMBDA = "action-lambda"
        val COMMENT_PREFIXES = listOf("//", "/*", "*", "#")

        val SOURCE_RULES =
            listOf(
                Rule("version-literal", Regex(""""[A-Za-z][\w.-]*:[A-Za-z][\w.-]*:\d""")),
                Rule("version-literal", Regex("""\bversion\s*=\s*"\d""")),
                Rule("version-literal", Regex("""\bversion\(\s*"\d""")),
                Rule("version-literal", Regex("""\)\s+version\s+"""")),
                Rule("version-literal", Regex("""\bjvmToolchain\(\s*\d""")),
                Rule("version-literal", Regex("""\bJavaLanguageVersion\.of\(\s*\d""")),
                Rule("eager-api", Regex("""\btasks\.(create|getByName|getByPath|findByName)\(""")),
                Rule("eager-api", Regex("""\btasks\.withType<[^>]+>\s*\{""")),
                Rule("eager-api", Regex("""\btasks\.withType\([^)]*\)\s*\{""")),
                Rule("cross-project", Regex("""\ballprojects\s*\{""")),
                Rule("cross-project", Regex("""\bsubprojects\s*\{""")),
                Rule("cross-project", Regex("\\bafterEvaluate\\b")),
            )

        // UPSTREAM: UP-0016 Keeps `Action` lambdas, whose bodies detekt cannot resolve, out of build-logic sources.
        val BUILD_LOGIC_SOURCE_RULES = SOURCE_RULES + Rule(ACTION_LAMBDA, Regex("""\b(exec|javaexec|visit)\s*\{"""))

        val PROPERTY_RULES = listOf(Rule("version-literal", Regex("""^[\w.-]*[vV]ersion\s*[=:]\s*\d""")))
    }
}
