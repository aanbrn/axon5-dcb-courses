// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.testfixtures

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.artifacts.component.ComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * The suffix that the `java-test-fixtures` plugin gives the capability of the test fixtures of a module: for a module
 * `group:name` the capability is `group:name-test-fixtures`. Published test fixtures of external modules carry the same
 * suffix.
 */
const val TEST_FIXTURES_CAPABILITY_SUFFIX = "-test-fixtures"

/**
 * Walks the resolved dependency graph below [root] and returns one line for every edge that selects a variant with a
 * test-fixtures capability, sorted and without duplicates.
 *
 * A line reads `<classpath>: <from> -> <selected> (<group>:<name>)`, where [classpath] names the resolved classpath,
 * for example `compileClasspath`, so a failure shows which classpath, which edge and which capability broke the rule.
 * The walk visits each component once and follows resolved dependencies only: an unresolved dependency is reported by
 * the compilation, and a constraint, such as those of the `:platform` module, adds nothing to a classpath.
 *
 * @param classpath the name of the classpath [root] was resolved for
 * @param root the root component of the resolution result of that classpath
 */
fun testFixturesConsumers(classpath: String, root: ResolvedComponentResult): List<String> {
    val visited = mutableSetOf<ComponentIdentifier>()
    val pending = ArrayDeque<ResolvedComponentResult>().apply { add(root) }
    val findings = sortedSetOf<String>()
    while (pending.isNotEmpty()) {
        val component = pending.removeFirst()
        if (!visited.add(component.id)) continue
        component.dependencies
            .filterIsInstance<ResolvedDependencyResult>()
            .filterNot { it.isConstraint }
            .forEach { edge ->
                edge.resolvedVariant.capabilities
                    .filter { it.name.endsWith(TEST_FIXTURES_CAPABILITY_SUFFIX) }
                    .forEach { capability ->
                        findings +=
                            "$classpath: ${edge.from.id.displayName} -> ${edge.selected.id.displayName} " +
                                "(${capability.group}:${capability.name})"
                    }
                pending.add(edge.selected)
            }
    }
    return findings.toList()
}

/**
 * Fails the build when a module consumes test fixtures from production code, or has test fixtures and no production
 * code (ADR-0010).
 *
 * The rule: a `testFixtures` source set holds only test helpers that tests of other modules consume. Code that any
 * `main` source set needs lives in `main` and is consumed with a plain project dependency. A module whose only code is
 * test fixtures is a design error.
 *
 * Two things trip it. The first is a finding in [productionConsumers]: the compile or runtime classpath of `main`
 * reaches a variant with a test-fixtures capability, whichever way the dependency was declared (the `testFixtures(...)`
 * helper, `requireCapability`, a bundle, a convention, or another module's `api`). The second is a module whose
 * `testFixtures` source set holds code while `main` holds none. Test configurations never reach those classpaths, so
 * they consume test fixtures freely.
 *
 * The task reads no `Project`, and its inputs are plain strings and file collections, so it is cacheable and safe under
 * the configuration cache and isolated projects.
 */
@CacheableTask
abstract class TestFixturesCheck : DefaultTask() {

    /** The findings of [testFixturesConsumers] over the compile and runtime classpaths of `main`. */
    @get:Input abstract val productionConsumers: ListProperty<String>

    /** The Java and Kotlin sources of `main`; only whether they hold a file matters. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    @get:IgnoreEmptyDirectories
    abstract val mainSources: ConfigurableFileCollection

    /** The Java and Kotlin sources of `testFixtures`; only whether they hold a file matters. Empty without it. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    @get:IgnoreEmptyDirectories
    abstract val testFixturesSources: ConfigurableFileCollection

    /** The Gradle path of the module, used in the messages. */
    @get:Input abstract val projectPath: Property<String>

    /** The file the problems are written to, one per line; empty when the module obeys the rule. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Collects the problems of the module, writes them to [report] and fails when there is one. */
    @TaskAction
    fun check() {
        val module = projectPath.get()
        val problems = buildList {
            addAll(productionConsumers.get())
            if (!testFixturesSources.isEmpty && mainSources.isEmpty) {
                add("$module: testFixtures holds code but main holds none")
            }
        }
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(problems.joinToString(separator = "\n", postfix = if (problems.isEmpty()) "" else "\n"))
        }
        if (problems.isNotEmpty()) {
            throw GradleException(failureMessage(module, problems))
        }
    }

    private fun failureMessage(module: String, problems: List<String>): String = buildString {
        appendLine("${problems.size} test fixtures problem(s) in $module:")
        problems.forEach { appendLine("  $it") }
        appendLine()
        append(
            "Test fixtures hold only test helpers that tests of other modules consume. Consume testFixtures(...) only " +
                "from test configurations (testImplementation, the configurations of a test suite, testFixturesApi, " +
                "testFixturesImplementation). Code that main needs lives in main and is consumed with a plain " +
                "project dependency. A module whose only code is test fixtures is a design error. See $ADR_PATH.",
        )
    }

    private companion object {
        const val ADR_PATH = "docs/adr/0010-test-levels-as-jvm-test-suites.md"
    }
}
