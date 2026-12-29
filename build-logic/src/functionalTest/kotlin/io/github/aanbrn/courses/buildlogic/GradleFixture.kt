// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import java.io.File
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.gradle.testkit.runner.UnexpectedBuildResultException

/**
 * A throwaway Gradle build in [projectDir] that applies the real conventions from this repository, in one of two modes.
 *
 * By default the build-logic classes come from the frozen copy of the build-logic jar that the `syncPluginUnderTest`
 * task writes before the suite starts, followed by the runtime dependencies of build-logic, and the fixture injects
 * them with `GradleRunner.withPluginClasspath`. On Gradle 9.9.3 that resolves the typed `libs` accessor of the
 * precompiled script plugins too, because its classes are among those dependencies. No fixture build writes the copy,
 * so fixtures in this mode run in parallel test forks.
 *
 * A test opts into the included mode when it asserts something about the included build itself. The fixture then
 * includes the actual `build-logic` directory through `pluginManagement { includeBuild }`. Such builds compile that
 * directory into its own build directory, and two of them in different forks would write it at the same time, so every
 * included-mode run holds an exclusive lock across the test forks (see [exclusively]). A test about a JDK mismatch
 * needs no included mode: it keeps the fixture daemon on the build JDK and creates the mismatch in the files it checks.
 *
 * Every fixture build reads the outer Gradle user home's dependency cache read-only through `GRADLE_RO_DEP_CACHE`, so a
 * fresh TestKit home does not download what the outer build already has. Every fixture build uses the TestKit home that
 * the system property `testKitDir` names. The functional-test tasks always set it: on CI to `COURSES_TESTKIT_DIR`,
 * whose dependency cache the CI job restores, and otherwise to one default home under
 * `build-logic/build/tmp/functionalTest/work` that the lanes and `functionalTest` share. Without it, in a run outside
 * Gradle, TestKit keeps its own default home.
 *
 * No fixture build watches the file system (`--no-watch-fs`), so every build reads the files of its project anew. A
 * test writes or deletes a file and builds again within milliseconds, while a watching daemon keeps its snapshot of a
 * project between builds until the operating system reports the change, which macOS does asynchronously. Three
 * functional-test failures had the shape of a late report, an earlier verdict right after a change. The race was not
 * reproduced (quick task 261222-nt3), so the flag closes a possible race as a precaution. The flag stays even if Gradle
 * closes the race: a test builds its fixture only a handful of times, so retained snapshots would save little and only
 * add a dependency on when the operating system reports a change. The repository's own builds keep watching
 * (`gradle.properties`).
 *
 * Every fixture build runs in a TestKit daemon with the JVM arguments of [FIXTURE_DAEMON_JVM_ARGUMENTS], which raise
 * the class-metadata ceiling and end the daemon at its first OutOfMemoryError. The fixture passes them on the command
 * line, which outranks every `gradle.properties`, so a test that writes its own into the fixture cannot drop them;
 * ADR-0033 says why each one is there.
 *
 * On CI the functional-test job turns the Maven Central mirror switch on, so every fixture build puts the mirror in
 * front of the declared repositories, as every other Gradle build of the job does (ADR-0016). Locally and in an IDE the
 * switch is off and the fixtures resolve from exactly the repositories their settings declare. A test whose subject is
 * the declared repositories passes `mavenCentralMirror = false`.
 *
 * A fixture build whose output carries Gradle's line for a request that a server answered with HTTP 429 always fails
 * its test, whether the build failed, was expected to fail or passed, because a rate-limited download proves nothing
 * about what the test asserts. The failure message names the line, and the line is also written to the standard error
 * of the test. The functional-test tasks print that standard error on the console, where
 * `scripts/ci/retry-on-rate-limit.sh` finds the line and reruns the CI step once (ADR-0016). Gradle's default console
 * format for a failed test prints no message, so without that echo the line would reach only the reports.
 *
 * @property projectDir the empty directory the fixture build is written to, normally a JUnit temporary directory.
 * @param includeBuildLogic whether the fixture includes the real `build-logic` directory as a build instead of loading
 *   the injected classpath.
 * @param mavenCentralMirror whether every run of the fixture adds the Maven Central mirror init script. It defaults to
 *   the switch of the test run, the system property `mavenCentralMirror`, which is false when the property is absent.
 * @param daemonJvmArguments extra JVM arguments of the fixture daemon, for a test that needs a daemon no other test
 *   shares. They follow the arguments every fixture daemon gets, so a later occurrence of a flag wins.
 */
class GradleFixture(
    val projectDir: Path,
    private val includeBuildLogic: Boolean = false,
    mavenCentralMirror: Boolean = System.getProperty("mavenCentralMirror")?.toBooleanStrict() ?: false,
    daemonJvmArguments: List<String> = emptyList(),
) {
    private val buildLogic = requiredProperty("buildLogic")
    private val repoRoot = Path.of(requiredProperty("repoRoot"))
    // The flags of every run: the configuration cache, isolated projects, no file-system watching and the daemon JVM
    // arguments (the class description says why), plus the mirror script when the switch is on.
    private val fixedArguments = buildList {
        add("--configuration-cache")
        add("--isolated-projects")
        add("--no-watch-fs")
        add("--stacktrace")
        add("--console=plain")
        add("-Dorg.gradle.jvmargs=${(FIXTURE_DAEMON_JVM_ARGUMENTS + daemonJvmArguments).joinToString(" ")}")
        if (mavenCentralMirror) {
            add("--init-script")
            add(repoRoot.resolve(MAVEN_CENTRAL_MIRROR_SCRIPT).toString())
        }
    }
    private val includedBuildLock = Path.of(buildLogic, "build", "tmp", "functionalTest", "included-build.lock")
    private val includedProjects = mutableListOf<String>()
    private var holdsLock = false

    /**
     * The absolute path of the version catalog the fixture build reads as `libs`: the repository's own until a test
     * replaces it, for example through [changeCatalog]. Assigning a path rewrites the fixture settings.
     */
    var catalog: String = requiredProperty("catalog")
        set(value) {
            field = value
            writeSettings()
        }

    init {
        writeSettings()
    }

    /**
     * Writes [content] to [path] relative to the fixture root, creating missing directories.
     *
     * @return the absolute path of the written file.
     */
    fun file(path: String, content: String): Path {
        val target = projectDir.resolve(path)
        Files.createDirectories(target.parent)
        return Files.writeString(target, content)
    }

    /** Reads the file at [path] relative to the fixture root. */
    fun read(path: String): String = Files.readString(projectDir.resolve(path))

    /**
     * Copies the repository file at [relativePath] to the same relative location in the fixture, over a file there.
     *
     * @return the absolute path of the copy.
     */
    fun copyFromRepo(relativePath: String): Path {
        val target = projectDir.resolve(relativePath)
        Files.createDirectories(target.parent)
        return Files.copy(repoRoot.resolve(relativePath), target, StandardCopyOption.REPLACE_EXISTING)
    }

    /** Adds the project with the given Gradle [projectPath], for example `:lib`, to the build. */
    fun include(projectPath: String) {
        includedProjects += projectPath
        writeSettings()
    }

    /**
     * Runs Gradle with [args] and expects success.
     *
     * Every run enables the configuration cache and isolated projects, so a convention that breaks either fails the
     * test that exercised it. When [path] is not null, the build runs in the test JVM's environment with `PATH`
     * replaced by it, which must be passed by name.
     *
     * A build that met an HTTP 429 fails the test, even when it passed: see the class description.
     */
    fun run(vararg args: String, path: String? = null): BuildResult = exclusively {
        rejectingRateLimit { runner(args, path).build() }
    }

    /**
     * Runs Gradle with [args] under the same flags as [run] and expects the build to fail. The optional [path] replaces
     * `PATH` as it does for [run].
     *
     * A build that met an HTTP 429 fails the test before anything else is checked, because the rate limit can also
     * produce text that looks like a missing plugin, and such a failure must stay retryable. A build that failed
     * because it could not load the conventions at all fails the test instead, naming the matched text, so that such a
     * failure can never satisfy what a test asserts about the failure it expects.
     */
    fun runAndFail(vararg args: String, path: String? = null): BuildResult {
        val result = exclusively { rejectingRateLimit { runner(args, path).buildAndFail() } }
        requireConventionsLoaded(result.output)
        return result
    }

    /**
     * Runs [action] while this fixture holds the included-build lock, and returns its result.
     *
     * In the included mode every [run] and [runAndFail] holds an exclusive lock on a file under the build directory of
     * build-logic, so that no two included-mode builds of any test fork compile that directory at the same time. A test
     * whose assertion spans several runs, such as a configuration cache reuse, wraps them in this function, so that no
     * other fork recompiles build-logic between them; the runs inside it do not lock again. In the default mode it only
     * runs [action].
     */
    fun <T> exclusively(action: () -> T): T {
        if (!includeBuildLogic || holdsLock) return action()
        Files.createDirectories(includedBuildLock.parent)
        return FileChannel.open(includedBuildLock, StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { channel ->
            channel.lock().use {
                holdsLock = true
                try {
                    action()
                } finally {
                    holdsLock = false
                }
            }
        }
    }

    /**
     * Runs Gradle with [args] like [run], in an environment whose `PATH` has no directory that contains an executable
     * named [tool].
     */
    fun runWithout(tool: String, vararg args: String): BuildResult = run(*args, path = pathWithout(tool))

    /** Like [runWithout], but expects the build to fail. */
    fun runAndFailWithout(tool: String, vararg args: String): BuildResult = runAndFail(*args, path = pathWithout(tool))

    private fun runner(args: Array<out String>, path: String?): GradleRunner =
        GradleRunner.create()
            .withProjectDir(projectDir.toFile())
            .apply {
                if (!includeBuildLogic) {
                    withPluginClasspath(requiredProperty("pluginClasspath").split(File.pathSeparator).map(::File))
                }
                testKitDir()?.let(::withTestKitDir)
            }
            .withArguments(args.toList() + fixedArguments)
            .withEnvironment(
                System.getenv() +
                    ("GRADLE_RO_DEP_CACHE" to requiredProperty("outerGradleCaches")) +
                    path?.let { mapOf("PATH" to it) }.orEmpty(),
            )

    private fun writeSettings() {
        val includes = includedProjects.joinToString(separator = "\n") { "include(\"$it\")" }
        // In the default mode `courses.settings` resolves from the injected classpath, so no pluginManagement is
        // needed.
        val pluginManagement = if (includeBuildLogic) "pluginManagement { includeBuild(\"$buildLogic\") }" else ""
        file(
            "settings.gradle.kts",
            """
            $HEADER
            $pluginManagement

            plugins { id("courses.settings") }

            dependencyResolutionManagement {
                // A fixture may carry its own gradle/libs.versions.toml, which Gradle imports under the default
                // extension name. Renaming that default keeps it from colliding with the repository catalog below.
                defaultLibrariesExtensionName.set("fixtureLibs")
                versionCatalogs { create("libs") { from(files("$catalog")) } }
            }

            rootProject.name = "fixture"

            $includes
            """
                .trimIndent() + "\n",
        )
    }

    /** Creates fixtures with the project layout every convention test starts from. */
    companion object {
        /** The SPDX header every Kotlin source and script in a fixture starts with. */
        // REUSE-IgnoreStart
        const val HEADER = "// SPDX-License-Identifier: MIT"

        // REUSE-IgnoreEnd

        /** The CI script that puts the Maven Central mirror first in every build, relative to the repository root. */
        const val MAVEN_CENTRAL_MIRROR_SCRIPT = "scripts/ci/maven-central-mirror.init.gradle.kts"

        /**
         * Creates a fixture in [projectDir] with the `courses.formatting` plugin on the root project, the repository's
         * own `:platform` project, and a `:lib` project that applies `courses.kotlin-jvm` and declares no dependencies
         * of its own.
         *
         * The shared Spotless headers, the shared detekt, Prettier, taplo and editor configuration, `.nvmrc`, the
         * dependency licence policy, and a JDK 25 `.java-version` are copied or written as the real repository has
         * them.
         *
         * @param projectDir the empty directory the fixture build is written to.
         * @param daemonJvmArguments the extra JVM arguments of the fixture daemon, as the constructor takes them.
         */
        fun standard(projectDir: Path, daemonJvmArguments: List<String> = emptyList()): GradleFixture =
            GradleFixture(projectDir, daemonJvmArguments = daemonJvmArguments).apply {
                copyFromRepo("config/spotless/license-header.txt")
                copyFromRepo("config/detekt/detekt.yml")
                copyFromRepo("config/detekt/stale-suppression-variants.yml")
                copyFromRepo(".prettierrc.yaml")
                copyFromRepo(".taplo.toml")
                copyFromRepo(".editorconfig")
                copyFromRepo("config/spotless/license-header-shell.txt")
                copyFromRepo(".nvmrc")
                copyFromRepo("governance/dependency-licences.json")
                file(".java-version", "25\n")
                file(
                    "build.gradle.kts",
                    """
                    $HEADER
                    plugins { id("courses.formatting") }

                    """
                        .trimIndent(),
                )
                copyFromRepo("platform/build.gradle.kts")
                file(
                    "lib/build.gradle.kts",
                    """
                        $HEADER
                        plugins { id("courses.kotlin-jvm") }

                        """
                        .trimIndent(),
                )
                file(
                    "lib/src/main/kotlin/fixture/Documented.kt",
                    """
                        $HEADER
                        package fixture

                        /** A documented public class. */
                        class Documented

                        """
                        .trimIndent(),
                )
                include(":platform")
                include(":lib")
            }

        /**
         * Creates a fixture in [projectDir] like [standard], except that `:lib` applies `courses.test-suites`, which
         * adds the `componentTest` and `integrationTest` suites to the three it starts with, and `java-test-fixtures`,
         * which gives it the `testFixtures` source set that every suite then sees. A test that needs a module without
         * fixtures rewrites `lib/build.gradle.kts`.
         *
         * `:lib` has a documented class in `src/main` (`fixture.Library`) and a documented object in `src/testFixtures`
         * (`fixture.fixtures.Samples`); no test exists, so each test adds the ones it needs with [addTest]. A `doFirst`
         * action on every `Test` task prints `FORKS <task>=<maxParallelForks>` when the task really runs.
         */
        fun testSuites(projectDir: Path): GradleFixture =
            standard(projectDir).apply {
                file(
                    "lib/build.gradle.kts",
                    $$"""
                    $$HEADER
                    plugins {
                        id("courses.test-suites")
                        `java-test-fixtures`
                    }

                    tasks.withType<Test>().configureEach {
                        doFirst { println("FORKS $name=$maxParallelForks") }
                    }
                    """
                        .trimIndent() + "\n",
                )
                file(
                    "lib/src/main/kotlin/fixture/Library.kt",
                    """
                    $HEADER
                    package fixture

                    /** A documented public class. */
                    class Library {
                        /** Adds [left] and [right]. */
                        fun add(left: Int, right: Int): Int = left + right
                    }
                    """
                        .trimIndent() + "\n",
                )
                file(
                    "lib/src/testFixtures/kotlin/fixture/fixtures/Samples.kt",
                    """
                    $HEADER
                    package fixture.fixtures

                    /** Sample values shared by the tests of every suite. */
                    object Samples {
                        /** Returns the sample value. */
                        fun sample(): String = listOf("sam", "ple").joinToString("")
                    }
                    """
                        .trimIndent() + "\n",
                )
            }

        /**
         * The outcomes of a task that passed, whether it ran or its result came from the build cache, which TestKit
         * shares with the user's Gradle home.
         */
        val PASSED: Set<TaskOutcome> = setOf(TaskOutcome.SUCCESS, TaskOutcome.FROM_CACHE)

        /**
         * Creates a fixture in [projectDir] whose root project applies only `courses.governance`.
         *
         * Governance checks read plain repository files, so the fixture carries none of them; each test writes the
         * files its check reads. The fixture runs in the default mode.
         */
        fun governance(projectDir: Path): GradleFixture =
            GradleFixture(projectDir).apply {
                file(
                    "build.gradle.kts",
                    """
                    $HEADER
                    plugins { id("courses.governance") }

                    """
                        .trimIndent(),
                )
            }

        private fun requiredProperty(name: String): String =
            checkNotNull(System.getProperty(name)) {
                "System property '$name' is not set; run the fixture through the functionalTest task."
            }
    }
}

/**
 * The JVM arguments of the TestKit daemon that runs the fixture builds (ADR-0033, amendment of 2026-12-24).
 *
 * `org.gradle.jvmargs` replaces Gradle's default daemon arguments wholesale, so the heap defaults to keep are listed:
 * 512 MiB that starts at 256 MiB. Gradle's default heap dump on OutOfMemoryError is left out, because HotSpot wrote it
 * into `build-logic/` as an untracked file of a few hundred MB and nothing reads it. The class-metadata ceiling of 768
 * MiB replaces Gradle's default of 384 MiB, which a fixture daemon ran out of in main run 51528835720. The exit flag
 * ends a build that ran out of memory at once, instead of letting it unwind into the JUnit timeout.
 */
private val FIXTURE_DAEMON_JVM_ARGUMENTS =
    listOf("-Xmx512m", "-Xms256m", "-XX:MaxMetaspaceSize=768m", "-XX:+ExitOnOutOfMemoryError")

/**
 * The start of the line Gradle prints for a request that a server answered with HTTP 429, for example `Received status
 * code 429 from server: Too Many Requests`. `scripts/ci/retry-on-rate-limit.sh` matches the same text on the console,
 * and `GradleFixtureRateLimitFunctionalTest` proves against Gradle itself that its message still carries it.
 */
private const val RATE_LIMIT_MESSAGE = "Received status code 429 from server"

/**
 * Runs [call], a TestKit build, and fails the test when the output of its result, or of the result that a TestKit
 * exception carries, holds [RATE_LIMIT_MESSAGE]. A TestKit exception without that line is rethrown unchanged.
 */
private fun rejectingRateLimit(call: () -> BuildResult): BuildResult {
    val result =
        try {
            call()
        } catch (unexpected: UnexpectedBuildResultException) {
            rejectRateLimit(unexpected.buildResult.output, unexpected)
            throw unexpected
        }
    rejectRateLimit(result.output, null)
    return result
}

/**
 * Throws when [output] holds [RATE_LIMIT_MESSAGE], after it has written each distinct line that holds it to the
 * standard error of the test. Only those lines are written, never the whole output, which stays in the failure message
 * and so in the reports.
 */
private fun rejectRateLimit(output: String, cause: Throwable?) {
    val lines = output.lineSequence().filter { RATE_LIMIT_MESSAGE in it }.distinct().toList()
    if (lines.isEmpty()) return
    lines.forEach { System.err.println(it) }
    val message = buildList {
        add(
            "The fixture build got an HTTP 429 from a repository, so it proves nothing, and CI runs the step once more.",
        )
        add("The lines:")
        addAll(lines)
        add("The output:")
        add(output)
    }
        .joinToString(System.lineSeparator())
    throw IllegalStateException(message, cause)
}

/** Output text that means a fixture build could not load the conventions, which [GradleFixture.runAndFail] rejects. */
private val PLUGIN_LOAD_FAILURES =
    listOf(
        // A plugin id that neither the injected classpath nor the included build provides.
        "was not found in any of the following sources",
        // The typed `libs` accessor of the conventions is not the one the fixture build registered.
        "Extension of type 'LibrariesForLibs' does not exist",
        // Convention classes compiled for a newer JDK than the fixture daemon runs on.
        "UnsupportedClassVersionError",
        // A class missing from the plugin classpath, or rewritten by a nested build while it was loaded.
        "NoClassDefFoundError",
        // A convention that reaches the included build-logic in a fixture that does not include it.
        "Included build 'build-logic' not found",
    )

/**
 * Fails the test when the [output] of a failed fixture build carries one of [PLUGIN_LOAD_FAILURES], because such a
 * build failed before any convention could run and so proves nothing about the failure a test expects.
 */
private fun requireConventionsLoaded(output: String) {
    val signature = PLUGIN_LOAD_FAILURES.firstOrNull { it in output }
    check(signature == null) {
        "The fixture build could not load the conventions ('$signature'), so its failure proves nothing:\n$output"
    }
}

/**
 * The TestKit home named by the optional system property `testKitDir`, or null when it is not set, in which case
 * TestKit keeps its default home. The property must hold an absolute path, so a fixture can never put its home relative
 * to whatever directory the test JVM happens to run in.
 */
private fun testKitDir(): File? =
    System.getProperty("testKitDir")?.let { value ->
        File(value).also { check(it.isAbsolute) { "System property 'testKitDir' must be an absolute path: '$value'" } }
    }

/** The test JVM's `PATH` without every directory that contains an executable named [tool]. */
private fun pathWithout(tool: String): String =
    System.getenv("PATH")
        .orEmpty()
        .split(File.pathSeparator)
        .filterNot { directory -> File(directory, tool).exists() }
        .joinToString(File.pathSeparator)

/**
 * Writes a JUnit test class with one test to the source set of the suite [suite] of the `:lib` project, and returns the
 * absolute path of the file.
 *
 * The class lives in the package `fixture` and carries a one-line KDoc, as every test class in this repository does.
 * The test is named in backticked prose and has a block body, and it has no KDoc, as the tests of the real suites do.
 *
 * @param suite the name of the suite, which is also the name of its source set, for example `componentTest`
 * @param className the simple name of the test class
 * @param testName the prose name of the single test function
 * @param body the single line of Kotlin that makes up the test function
 * @param imports the import lines the [body] needs, without the `import` keyword
 */
fun GradleFixture.addTest(
    suite: String,
    className: String,
    testName: String,
    body: String,
    imports: List<String> = emptyList(),
): Path {
    val importLines = (listOf("org.junit.jupiter.api.Test") + imports).map { "import $it" }
    val lines = buildList {
        add(GradleFixture.HEADER)
        add("package fixture")
        add("")
        addAll(importLines)
        add("")
        add("/** A test in the $suite suite. */")
        add("class $className {")
        add("    @Test")
        add("    fun `$testName`() {")
        add("        $body")
        add("    }")
        add("}")
    }
    return file("lib/src/$suite/kotlin/fixture/$className.kt", lines.joinToString("\n", postfix = "\n"))
}

/** Where [changeCatalog] writes the fixture's own copy of the version catalog, relative to the fixture root. */
private const val CATALOG_COPY = "fixture-libs.versions.toml"

/**
 * Makes the fixture use its own copy of the version catalog, rewritten by [transform], from the next run on.
 *
 * The first call copies the repository's catalog into the fixture; every call applies [transform] to the current text
 * of the copy and points the fixture settings at it. The copy is how a test changes a catalog entry, such as a
 * container image, between two runs of the same fixture without touching the real catalog.
 *
 * @param transform maps the current catalog text to the new one; it must change the text, which this function checks so
 *   that a transformation that matches nothing cannot pass a test for the wrong reason.
 */
fun GradleFixture.changeCatalog(transform: (String) -> String) {
    val current = Files.readString(Path.of(catalog))
    val changed = transform(current)
    check(changed != current) { "The catalog transformation changed nothing" }
    val copy = projectDir.resolve(CATALOG_COPY)
    Files.writeString(copy, changed)
    catalog = copy.toAbsolutePath().toString()
}
