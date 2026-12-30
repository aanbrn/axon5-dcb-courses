// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import java.io.File
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.invariantSeparatorsPathString

/**
 * The scopes, directories and naming tables that the rules and the catalogue generator share. What only the backend
 * rules read lives in `BackendScopes` of `:architecture-rules`.
 *
 * Every path is relative to the repository root, which Konsist finds by walking up from the working directory of the
 * test task until it meets `gradlew` and `settings.gradle.kts`. A scope that points at a wrong directory is empty, so
 * every rule asserts with `strict = true` and the scope sanity tests name the modules each scope must contain.
 */
object ArchitectureScopes {
    /** The directory of every backend module, relative to the repository root. */
    const val BACKEND_ROOT = "backend"

    /** The directory of the four contracts modules, relative to the repository root (D-02). */
    const val CONTRACTS_ROOT = "$BACKEND_ROOT/contracts"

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

    /**
     * The suites of [suiteSuffixes] that test the code of the backend, from the lowest level up. The other two are
     * `architectureTest`, which checks the sources, and `functionalTest`, which tests the build logic.
     */
    val backendTestSuites: Map<String, String> = suiteSuffixes - setOf("architectureTest", "functionalTest")

    /** The repository root as Konsist resolved it. */
    val repositoryRoot: Path
        get() = Path(Konsist.projectRootPath)

    /** Every source set of every backend module. */
    fun backend(): KoScope = Konsist.scopeFromDirectory(BACKEND_ROOT)

    /** The sources of the [backendTestSuites] of every backend module. */
    fun backendTests(): KoScope = backend().slice { file -> sourceSetOf(file.path) in backendTestSuites }

    /** Every source set of the four contracts modules. */
    fun contracts(): KoScope = Konsist.scopeFromDirectory(CONTRACTS_ROOT)

    /** The production sources (`src/main`) of the four contracts modules. */
    fun contractsProduction(): KoScope = contracts().slice { file -> sourceSetOf(file.path) == PRODUCTION_SOURCE_SET }

    /** Every source set of every tooling module. */
    fun tooling(): KoScope = Konsist.scopeFromDirectory(TOOLING_ROOT)

    /**
     * Every Kotlin source file below a `src` directory of the repository: the backend, tooling and build-logic modules,
     * with every test suite and the functional tests.
     *
     * Konsist skips every directory whose name starts with a dot, so the spike sources under `.planning/spikes`, which
     * are not project code, and the agent worktrees under `.claude/worktrees` are not scanned. It also skips
     * `node_modules` and build output. It collects only files that end with `.kt`, so Kotlin scripts are not in it.
     */
    fun kotlinSources(): KoScope = Konsist.scopeFromProject()

    /**
     * Every Kotlin script (`*.kts`) of the repository, sorted: the root and module build scripts, the settings scripts,
     * the precompiled script plugins of build-logic and the init scripts under `scripts/ci`.
     *
     * Konsist collects only files that end with `.kt`, so no Konsist scope holds a script. The build hands the scripts
     * over instead: `courses.architecture-tests` gives the test JVM the system property `courses.kotlinScripts` with
     * the scripts that it declares as inputs of the `architectureTest` task, so an edit of a script runs the rules
     * again.
     *
     * @return the absolute paths of the scripts
     * @throws IllegalStateException when the property is absent, as it is outside the `architectureTest` task
     */
    fun kotlinScripts(): List<Path> =
        checkNotNull(System.getProperty(KOTLIN_SCRIPTS_PROPERTY)) {
                "The system property $KOTLIN_SCRIPTS_PROPERTY is not set. Run the rules with the `architectureTest` " +
                    "task, which sets it."
            }
            .split(File.pathSeparator)
            .filter { it.isNotEmpty() }
            .map { Path(it) }
            .sorted()

    /**
     * The path of a file relative to the repository root.
     *
     * @param path the absolute path of the file
     * @return the relative path, with `/` separators on every platform; it starts with `..` for a file outside the root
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

    private const val KOTLIN_SCRIPTS_PROPERTY = "courses.kotlinScripts"
}
