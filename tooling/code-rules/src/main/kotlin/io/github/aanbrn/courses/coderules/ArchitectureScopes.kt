// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.invariantSeparatorsPathString

/**
 * The repository-wide scopes, directories and naming tables that both rule modules share. The tables that only the
 * backend rules and the catalogue generator read live in `BackendScopes` of `:architecture-rules`.
 *
 * Every path is relative to the repository root, which Konsist finds by walking up from the working directory of the
 * test task until it meets `gradlew` and `settings.gradle.kts`. A scope that points at a wrong directory is empty, so
 * every rule asserts with `strict = true` and the scope sanity tests name the modules each scope must contain.
 */
object ArchitectureScopes {
    /** The directory of every backend module, relative to the repository root. */
    const val BACKEND_ROOT = "backend"

    /** The directory of the tooling modules, relative to the repository root. */
    const val TOOLING_ROOT = "tooling"

    /** The directory of the TestKit tests of the build logic, relative to the repository root. */
    const val BUILD_LOGIC_FUNCTIONAL_TEST_ROOT = "build-logic/src/functionalTest"

    /** The directory name of the production source set of a module. */
    const val PRODUCTION_SOURCE_SET = "main"

    /** The suffix every test class of a source set carries, by the name of the source set (D-17, TEST-11). */
    val suiteSuffixes: Map<String, String> =
        mapOf(
            "test" to "Test",
            "componentTest" to "ComponentTest",
            "integrationTest" to "IntegrationTest",
            "architectureTest" to "ArchitectureTest",
            "functionalTest" to "FunctionalTest",
        )

    /** The repository root as Konsist resolved it. */
    val repositoryRoot: Path
        get() = Path(Konsist.projectRootPath)

    /** Every source set of every backend module. */
    fun backend(): KoScope = Konsist.scopeFromDirectory(BACKEND_ROOT)

    /** Every source set of every tooling module. */
    fun tooling(): KoScope = Konsist.scopeFromDirectory(TOOLING_ROOT)

    /**
     * Every Kotlin source file below a `src` directory of the repository: the backend, tooling and build-logic modules,
     * with every test suite and the functional tests.
     *
     * Konsist skips every directory whose name starts with a dot, so the vendored spike sources under `.claude/skills`
     * and `.planning/spikes`, which are not project code, and the agent worktrees under `.claude/worktrees` are not
     * scanned. It also skips `node_modules` and build output. It collects only files that end with `.kt`, so Kotlin
     * scripts are not in it.
     */
    fun kotlinSources(): KoScope = Konsist.scopeFromProject()

    /**
     * Every Kotlin script (`*.kts`) of the repository, sorted: the root and module build scripts, the settings scripts,
     * the precompiled script plugins of build-logic and the init scripts under `scripts/ci`.
     *
     * Konsist collects only files that end with `.kt`, so no Konsist scope holds a script and the scripts need a walk
     * of their own. The walk never enters a directory below the repository root whose name starts with a dot (the
     * vendored spike sources and the agent worktrees), or is `build` (build output, including the generated Kotlin DSL
     * accessors), or is `node_modules`. `courses.architecture-tests` declares the same files as inputs of the
     * `architectureTest` task, so an edit of a script runs the rules again.
     */
    fun kotlinScripts(): List<Path> =
        repositoryRoot
            .toFile()
            .walkTopDown()
            .onEnter { directory -> directory.toPath() == repositoryRoot || !isSkippedDirectory(directory.name) }
            .filter { it.isFile && it.name.endsWith(KOTLIN_SCRIPT_EXTENSION) }
            .map { it.toPath() }
            .sorted()
            .toList()

    /**
     * The path of a file relative to the repository root.
     *
     * @param path the absolute path of a file below the repository root
     * @return the relative path, with `/` separators on every platform
     */
    fun relativePath(path: String): String = repositoryRoot.relativize(Path(path)).invariantSeparatorsPathString

    /** The scope that holds test classes: the backend and tooling modules and the build-logic TestKit tests. */
    fun testSources(): KoScope =
        Konsist.scopeFromDirectories(listOf(BACKEND_ROOT, TOOLING_ROOT, BUILD_LOGIC_FUNCTIONAL_TEST_ROOT))

    /**
     * The name of the source set that a source file belongs to, read from its `src/<name>/kotlin` directory.
     *
     * @param path the path of a Kotlin source file
     * @return the source set name, or `null` when the path is not below a `src/<name>/kotlin` directory
     */
    fun sourceSetOf(path: String): String? = SOURCE_SET_PATTERN.find(path.replace('\\', '/'))?.groupValues?.get(1)

    private val SOURCE_SET_PATTERN = Regex("/src/([A-Za-z]+)/kotlin/")

    private const val KOTLIN_SCRIPT_EXTENSION = ".kts"

    private val SKIPPED_DIRECTORY_NAMES = setOf("build", "node_modules")

    private fun isSkippedDirectory(name: String): Boolean = name.startsWith(".") || name in SKIPPED_DIRECTORY_NAMES
}
