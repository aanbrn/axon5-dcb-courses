// SPDX-License-Identifier: MIT
import dev.detekt.gradle.Detekt
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    `kotlin-dsl`
    alias(libs.plugins.detekt)
    alias(libs.plugins.dokka)
}

dependencies {
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.foojay.resolver.plugin)
    implementation(libs.spotless.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.dokka.gradle.plugin)
    implementation(libs.kover.gradle.plugin)
    implementation(libs.cyclonedx.gradle.plugin)
    // UPSTREAM: UP-0008 Gradle exposes no typed `libs` accessor to precompiled script plugins (gradle/gradle#15383).
    // Required for the typed `libs` accessor inside precompiled script plugins.
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
}

// The compiler front end of the stale-suppression worker is for compiling alone: a second Kotlin compiler on the
// plugin classpath can clash with the embedded one of Gradle and with the Kotlin Gradle plugin, so its runtime is the
// per-module configuration that `courses.kotlin-library` puts on the classpath of the isolated worker. It is not
// `compileOnly` either. The `kotlin-dsl` plugin generates the accessors of the precompiled script plugins in a build of
// its own, which loads the main classpath as it was when that plugin applied, and the Kotlin Gradle plugin of that
// build warns when it finds a compiler there. The addition to the source set below reaches the compilation, detekt and
// the IDE, and not that build. It goes first, because the jar of the Kotlin Gradle plugin carries copies of some
// compiler classes built against relocated types. Not transitive: the Kotlin libraries stay the ones of `kotlin-dsl`.
val suppressionCompiler =
    configurations.register("suppressionCompiler") {
        description = "The Kotlin compiler front end that the stale-suppression worker compiles against."
        isCanBeConsumed = false
        isTransitive = false
    }

dependencies { suppressionCompiler(libs.kotlin.compiler.embeddable) }

sourceSets.main { compileClasspath = files(suppressionCompiler) + compileClasspath }

// build-logic follows the module rule that compiler warnings are errors (INFRA-12). The project-level convention
// reaches every compilation: main with the bodies of the precompiled script plugins, test and functionalTest. The
// kotlin-dsl plugin keeps its own Kotlin language and API version (2.2, the settings of Kotlin DSL scripts), so the
// compiler does not report the unnecessary `!!`, the unnecessary `?.` or the impossible cast here, and detekt is the
// gate for them. See ADR-0018.
kotlin { compilerOptions { allWarningsAsErrors.set(true) } }

// build-logic is analysed under the same rules as every module (INFRA-12): the strict detekt
// configuration is shared and Dokka fails the build on warnings.
detekt {
    buildUponDefaultConfig.set(true)
    config.setFrom(layout.projectDirectory.file("../config/detekt/detekt.yml"))
    // The plain task gets no sources, because every source set is a Kotlin compilation whose
    // type-resolved task (`detektMain`, `detektTest`, `detektFunctionalTest`) runs all rules, type
    // resolution included, and analysing twice adds nothing.
    source.setFrom()
}

// The kotlin-dsl plugin generates plugin adapters (such as `Courses_rootPlugin`) and accessors under
// `build/generated-sources`; nobody writes them, so detektMain analyses the hand-written `.kt` sources
// only, while the compiled output stays on detekt's classpath for type resolution. The precompiled script
// plugins (`*.gradle.kts`) are analysed by `detektPrecompiledScripts` below, because detekt cannot resolve
// them and the compiler-error gate that covers this task would fail on them.
val detektMain =
    tasks.named<Detekt>("detektMain") {
        setSource(layout.projectDirectory.dir("src/main/kotlin"))
        setIncludes(listOf("**/*.kt"))
    }

// detekt has no Gradle script definition, so for the implicit `Project` receiver, the default imports and the
// generated accessors of a precompiled script plugin it reports compiler errors, hundreds of them in the eight scripts.
// Rules that need type information still report the script code whose types resolve without the receiver, so the
// scripts keep type-resolved analysis, in a task of their own that stays outside the compiler-error gate. The task
// takes its type resolution from `detektMain`, the way the stale-suppression analysis of a module takes it from the
// type-resolved task. `*.gradle.kts` matches only the files directly under `src/main/kotlin`, which is where the
// plugins are.
// UPSTREAM: UP-0017 detekt has no Gradle script definition, so this task stays outside the compiler-error gate.
val detektPrecompiledScripts =
    tasks.register<Detekt>("detektPrecompiledScripts") {
        description = "Analyses the precompiled script plugins with type resolution, outside the compiler-error gate."
        setSource(layout.projectDirectory.dir("src/main/kotlin"))
        setIncludes(listOf("*.gradle.kts"))
        config.setFrom(detekt.config)
        buildUponDefaultConfig.convention(detekt.buildUponDefaultConfig)
        libraries.from(detektMain.map { it.libraries })
        friendPaths.from(detektMain.map { it.friendPaths })
        apiVersion.convention(detektMain.flatMap { it.apiVersion })
        languageVersion.convention(detektMain.flatMap { it.languageVersion })
        jvmTarget.convention(detektMain.flatMap { it.jvmTarget })
        jdkHome.convention(detektMain.flatMap { it.jdkHome })
        optIn.convention(detektMain.flatMap { it.optIn })
        noJdk.convention(detektMain.flatMap { it.noJdk })
        // `freeCompilerArgs` is @Incubating in detekt, and Qodana's UnstableApiUsage gate allows no suppression, so the
        // property is read and set by name.
        setProperty(
            "freeCompilerArgs",
            detektMain.flatMap { task ->
                (task.property("freeCompilerArgs") as ListProperty<*>).map { arguments ->
                    arguments.map { it.toString() }
                }
            },
        )
        multiPlatformEnabled.convention(detektMain.flatMap { it.multiPlatformEnabled })
    }

// The detekt plugin wires only its plain task into `check`. The type-resolved task of each Kotlin
// compilation is looked up by the plugin's naming (`detekt` plus the compilation name; the plugin's
// constant for it is internal), and `tasks.named` makes a renamed task fail configuration instead of
// silently dropping the gate. `configureEach` also covers the `functionalTest` compilation. Each of these tasks
// fails on compiler errors in detekt's analysis, as the tasks of every module do; `detektPrecompiledScripts` does
// not (UP-0017).
kotlin.target.compilations.configureEach {
    val typeResolvedDetekt = tasks.named<Detekt>("detekt" + name.replaceFirstChar { it.uppercase() })
    tasks.named("check") { dependsOn(typeResolvedDetekt) }
    typeResolvedDetekt.configure { DetektCompilerErrorGate.attachTo(this) }
}

tasks.named("check") { dependsOn(detektPrecompiledScripts) }

dokka {
    dokkaPublications.html { failOnWarning.set(true) }
    // The `kotlin-dsl` plugin generates adapters with unresolvable KDoc links; documenting only
    // the hand-written sources keeps `failOnWarning` meaningful.
    dokkaSourceSets.configureEach {
        sourceRoots.setFrom(layout.projectDirectory.dir("src/main/kotlin"))
    }
}

tasks.named("check") { dependsOn(tasks.named("dokkaGeneratePublicationHtml")) }

/**
 * Hands the plugin-under-test classpath of the TestKit fixtures to the test JVM as the system property
 * `pluginClasspath`. Gradle calls it when the Test task runs, so the runtime classpath is resolved then and never at
 * configuration time, and the `@Classpath` input keeps the Test task's cache key exact. A plain `systemProperty` would
 * stringify a provider instead of resolving it.
 */
class PluginClasspath(@get:Classpath val classpath: FileCollection) : CommandLineArgumentProvider {
    override fun asArguments(): List<String> =
        listOf("-DpluginClasspath=" + classpath.files.joinToString(File.pathSeparator))
}

/**
 * Hands the TestKit home of the fixtures to the test JVM as the system property `testKitDir`. Gradle calls it when the
 * Test task runs, so the value is read then and never at configuration time. The location is `@Internal`: where the
 * fixtures keep their dependency cache does not change what the tests prove, so it must not enter the Test task's cache
 * key.
 */
class TestKitHome(@get:Internal val directory: Provider<String>) : CommandLineArgumentProvider {
    override fun asArguments(): List<String> = listOf("-DtestKitDir=" + directory.get())
}

/**
 * Hands the Maven Central mirror switch of the fixtures to the test JVM as the system property `mavenCentralMirror`.
 * Gradle calls it when the Test task runs, so the value is read then and never at configuration time. Unlike the
 * TestKit home, the switch is an `@Input`: it decides which repositories the fixture builds resolve from, so a result
 * proven with the switch off must never stand in for a run with it on.
 */
class MavenCentralMirrorSwitch(@get:Input val enabled: Provider<Boolean>) : CommandLineArgumentProvider {
    override fun asArguments(): List<String> = listOf("-DmavenCentralMirror=" + enabled.get())
}

// The compiler-error gate that the module conventions attach to the detekt tasks of every module, here for the
// type-resolved detekt tasks of build-logic itself. The original is `DetektCompilerErrorGate` in
// `src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt`. This build script cannot
// load classes of the build it configures, so the region below is a verbatim copy. A shared class would need a third
// build to host it, and `QualityGatesFunctionalTest` fails when the two regions differ, so a change goes into both. The
// copy needs no imports, because the Gradle Kotlin DSL imports the packages of its types by default.
// region DetektCompilerErrorGate
/**
 * Fails a detekt task whose analysis reported compiler errors.
 *
 * detekt analyses with its own Kotlin compiler. When that compiler cannot resolve code, because the project is newer
 * than detekt's Kotlin, a classpath entry is missing or the code relies on a compiler plugin that detekt does not
 * apply, the rules that need type resolution can miss findings. detekt has no option to fail on such errors and writes
 * them to no report: it prints one header line, `There were N compiler errors found during analysis.`, and the task
 * stays green. The gate reads that line from the output of its own task and fails the task with a message that names
 * the task and the count.
 *
 * Gradle hands a task-level output listener the output of every task that runs at the same time, so the gate keeps only
 * what is written on the thread that runs the actions of its task. Its state exists only during execution, because the
 * configuration cache serializes the gate with its task and a JDK buffer captured at configuration time does not
 * serialize. Use [attachTo] to wire a gate to a task. One gate is shared by the two actions of its task, which keeps
 * its identity under the configuration cache.
 *
 * The gate works only while detekt runs in the Gradle process: with the Gradle property `detekt.use.worker.api` set to
 * `true` the output would arrive on another thread and the gate would stay silent. It also depends on the text of
 * detekt's header. The functional test `a compiler error in detekt's analysis fails detekt` pins both, and the suite
 * runs again on every change of the version catalog and the Gradle version.
 *
 * `build-logic/build.gradle.kts` holds a verbatim copy of this region, because a build script cannot load classes of
 * the build it configures. `QualityGatesFunctionalTest` fails when the two differ, so a change goes into both.
 */
class DetektCompilerErrorGate private constructor(private val taskPath: String) : StandardOutputListener {
    @Volatile private var thread: Thread? = null
    @Volatile private var buffer: StringBuilder? = null

    /** Keeps [output] when it is written on the thread that runs the actions of the gated task. */
    override fun onOutput(output: CharSequence) {
        val current = buffer
        if (current != null && Thread.currentThread() === thread) {
            synchronized(current) { current.append(output) }
        }
    }

    private fun start(task: Task) {
        thread = Thread.currentThread()
        buffer = StringBuilder()
        task.logging.addStandardOutputListener(this)
        task.logging.addStandardErrorListener(this)
    }

    private fun verify(task: Task) {
        task.logging.removeStandardOutputListener(this)
        task.logging.removeStandardErrorListener(this)
        val current = checkNotNull(buffer) { "The compiler-error gate of $taskPath did not start." }
        val text = synchronized(current) { current.toString() }
        val count = HEADER.find(text)?.groupValues?.get(1)?.toInt() ?: return
        val noun = if (count == 1) "error" else "errors"
        throw VerificationException(
            "detekt reported $count compiler $noun in the analysis of $taskPath, so rules that need type " +
                "resolution can miss findings. List them by setting `debug` to true on the task and running it with " +
                "`--rerun`; docs/tooling.md names the known causes.",
        )
    }

    private class StartAction(private val gate: DetektCompilerErrorGate) : Action<Task> {
        override fun execute(task: Task) {
            gate.start(task)
        }
    }

    private class VerifyAction(private val gate: DetektCompilerErrorGate) : Action<Task> {
        override fun execute(task: Task) {
            gate.verify(task)
        }
    }

    /** The detekt header that the gate looks for, and the entry point that wires a gate to a task. */
    companion object {
        /** The first sentence of detekt's header; its first group is the number of compiler errors. */
        private val HEADER = Regex("There were (\\d+) compiler errors found during analysis\\.")

        /**
         * Adds a gate to [task]: its start action runs first and its verify action runs after the other actions. The
         * gate names the task by its path, with the name of its build in front when that build is an included one, read
         * now because a task may not reach its project while it runs. So the task of build-logic reads
         * `:build-logic:detektMain` and not `:detektMain`.
         */
        fun attachTo(task: Task) {
            val gradle = task.project.gradle
            val buildPrefix = if (gradle.parent == null) "" else ":" + gradle.rootProject.name
            val gate = DetektCompilerErrorGate(buildPrefix + task.path)
            task.doFirst(StartAction(gate))
            task.doLast(VerifyAction(gate))
        }
    }
}

// endregion

// A frozen copy of this build's jar for the TestKit fixtures that load the conventions from an injected classpath.
// Fixtures that include this directory as a build rebuild its `build/libs` and `build/classes` while other test JVMs
// run, so the injected ones read this copy, which only this task writes, and before any functional-test task starts.
val syncPluginUnderTest =
    tasks.register<Sync>("syncPluginUnderTest") {
        description = "Copies the build-logic jar to the frozen plugin-under-test classpath of the TestKit fixtures."
        from(tasks.named("jar"))
        into(layout.buildDirectory.dir("plugin-under-test"))
    }

// What the conventions need next to their own classes. It carries the typed accessor classes from the outer Gradle
// home, which is why the typed `libs` accessor resolves under an injected classpath.
val pluginDependencies: FileCollection = sourceSets["main"].runtimeClasspath - sourceSets["main"].output

// TestKit suite proving the conventions in isolation (INFRA-12). `check` and CI run it through `functionalTestLanes`
// below, in four single-fork lanes that run at the same time; `functionalTest` runs the whole suite in four round-robin
// forks, for a focused `--tests` run. Several test JVMs at once are safe because default-mode fixtures read only the
// snapshot jar, which only syncPluginUnderTest writes and before any functional-test task starts; the few fixtures that
// include this directory as a build hold an exclusive lock across test JVMs; and the shared TestKit home is safe for
// several processes. Four because a test JVM mostly waits on its fixture daemon; the measured numbers and memory are in
// the ADR-0010 amendments of 2026-12-02. Gradle still marks the JVM Test Suite API @Incubating; it is the documented
// way to declare test levels (TEST-11), and a Gradle upgrade that changes it fails this build in its Renovate pull
// request.
@Suppress("UnstableApiUsage")
testing {
    suites {
        register<JvmTestSuite>("functionalTest") {
            useJUnitJupiter(libs.versions.junit)
            dependencies {
                implementation(gradleTestKit())
                implementation(platform(libs.kotest.bom))
                implementation(libs.kotest.assertions.core)
            }
            targets.configureEach {
                testTask.configure {
                    description = "Runs the whole TestKit suite in four round-robin forks, for focused --tests runs."
                    maxParallelForks = 4
                }
            }
        }
    }
}

gradlePlugin { testSourceSets(sourceSets["functionalTest"]) }

// What every task that runs functional tests shares: `functionalTest` and the four lanes. `named` with a filter keeps
// the tasks unrealised until Gradle needs them.
tasks
    .withType<Test>()
    .named { it == "functionalTest" || it.startsWith("functionalTestLane") }
    .configureEach {
        shouldRunAfter("test")
        // Declared as inputs so that the tasks stay cacheable. Files that later plans create are simply absent until
        // then.
        inputs
            .files(
                "../gradle/libs.versions.toml",
                "../platform/build.gradle.kts",
                "../governance/dependency-licences.json",
                "../NOTICE",
                "../.prettierrc.yaml",
                "../.taplo.toml",
                "../.editorconfig",
                "../qodana.yaml",
                "../.nvmrc",
                "../renovate.json5",
                "../scripts/ci/maven-central-mirror.init.gradle.kts",
            )
            .withPropertyName("repoFiles")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.dir("../config").withPropertyName("repoConfig").withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.dir("../.qodana").withPropertyName("repoQodana").withPathSensitivity(PathSensitivity.RELATIVE)
        inputs
            .dir("src/main/kotlin")
            .withPropertyName("conventionSources")
            .withPathSensitivity(PathSensitivity.RELATIVE)
        // The copy of the compiler-error gate lives in this script, and a test compares it with the one in
        // `conventionSources`, so a change of the script alone must rerun the tests instead of reusing a result.
        inputs.file("build.gradle.kts").withPropertyName("buildScript").withPathSensitivity(PathSensitivity.RELATIVE)
        systemProperty("buildLogic", layout.projectDirectory.asFile.absolutePath)
        systemProperty("repoRoot", layout.projectDirectory.dir("..").asFile.absolutePath)
        systemProperty("catalog", layout.projectDirectory.file("../gradle/libs.versions.toml").asFile.absolutePath)
        // The snapshot jar first, then the plugin dependencies. The jar comes from the outputs of syncPluginUnderTest,
        // so Gradle infers that the sync runs before these tasks.
        jvmArgumentProviders += PluginClasspath(files(files(syncPluginUnderTest).asFileTree, pluginDependencies))
        // Every fixture build reads the outer Gradle home's dependency cache read-only through GRADLE_RO_DEP_CACHE, so
        // a fresh TestKit home does not download what the outer build already has. ADR-0010 records the trade-off
        // against Gradle's guidance on live caches.
        systemProperty("outerGradleCaches", gradle.gradleUserHomeDir.resolve("caches").absolutePath)
        // One TestKit home for every fixture of all these tasks. CI sets COURSES_TESTKIT_DIR and restores the
        // `caches/modules-2` of that home, because on the runner the read-only cache above serves the fixtures nothing
        // (the ADR-0010 amendments of 2026-12-02 say why). Elsewhere the lanes and `functionalTest` share the default
        // home below, the directory in which TestKit kept its default home for the forks of the one task before.
        jvmArgumentProviders +=
            TestKitHome(
                providers
                    .environmentVariable("COURSES_TESTKIT_DIR")
                    .orElse(
                        layout.buildDirectory.dir("tmp/functionalTest/work/.gradle-test-kit").map {
                            it.asFile.absolutePath
                        },
                    ),
            )
        // The console shows the standard error of a test next to the failure, so that the line GradleFixture writes
        // there for a build that met an HTTP 429 reaches scripts/ci/retry-on-rate-limit.sh. Gradle's lifecycle default
        // is `FAILED` alone, which prints the class and place of a failure but never its message. No functional test
        // writes to standard error otherwise, so a passing run stays quiet. Standard output, which holds the thread
        // dumps of the JUnit timeout, stays off the console. ADR-0016 records the decision (amendment of 2026-12-17).
        testLogging { events(TestLogEvent.FAILED, TestLogEvent.STANDARD_ERROR) }
        // Hands the mirror switch to GradleFixture. Only the `Functional tests` step of the CI job sets
        // COURSES_TESTKIT_MAVEN_MIRROR, to `true`; unset means false, so local runs resolve from the declared
        // repositories, and any other text fails the build. With the switch on, GradleFixture adds the Maven Central
        // mirror init script to every fixture build, except those of a test that opts out. ADR-0016 (amendment of
        // 2026-12-17) records the decision.
        jvmArgumentProviders +=
            MavenCentralMirrorSwitch(
                providers
                    .environmentVariable("COURSES_TESTKIT_MAVEN_MIRROR")
                    .map { it.toBooleanStrict() }
                    .orElse(false),
            )
    }

// The lanes. Gradle deals the test classes of one Test task to its forks round-robin and up front, so in every CI run
// from 271 to 281 the fork that got CiMavenMirrorFunctionalTest ended at 1.3 to 1.8 times the balanced bound. Every
// test JVM takes a worker lease, so at most max-workers of them run at once across all Test tasks, four on the 4-vCPU
// runner; four single-fork lanes therefore run together there, each with the classes listed for it. The lists come
// from the normalised per-class times of those CI runs, assigned longest first, with the two included-mode classes in
// lane 1 so that they never wait for each other's lock. Lane 4 runs every class the lists do not name, so a new or
// renamed class still runs. Rebalance the lists when the `functional-test-results` windows show one lane ending far
// after the others (ADR-0010).
val functionalTestLaneClasses: List<List<String>> =
    listOf(
        listOf(
            "CiMavenMirrorFunctionalTest",
            "DiagramsFunctionalTest",
            "ExecutableOnPathFunctionalTest",
            "DaemonJvmCheckFunctionalTest",
            "PrTemplateCheckFunctionalTest",
            "QodanaConfigurationCheckFunctionalTest",
            "ToolingTableCheckFunctionalTest",
        ),
        listOf(
            "TestSuitesFunctionalTest",
            "FormattingFunctionalTest",
            "QualityGatesFunctionalTest",
            "UpstreamRecordCheckFunctionalTest",
            "AdrCheckFunctionalTest",
            "GeneratedFileCheckFunctionalTest",
            "ClaudeSettingsGovernanceCheckInputShapeFunctionalTest",
        ),
        listOf(
            "DependencyLicenceCheckFunctionalTest",
            "ConventionsFunctionalTest",
            "ContainerImageInputsFunctionalTest",
            "StaleSuppressionCheckFunctionalTest",
            "LineWidthFunctionalTest",
            "NoticeCheckFunctionalTest",
            "ConfigPolicyCheckFunctionalTest",
        ),
    )

val listedFunctionalTestClasses = functionalTestLaneClasses.flatten()

check(listedFunctionalTestClasses.size == listedFunctionalTestClasses.toSet().size) {
    "A functional test class is listed for two lanes: " +
        listedFunctionalTestClasses.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
}

// The class file patterns of a test class by simple name, its nested and anonymous classes included.
fun classFilePatterns(simpleName: String): List<String> = listOf("**/$simpleName.class", $$"**/$$simpleName$*.class")

val functionalTestLaneTasks =
    (1..functionalTestLaneClasses.size + 1).map { lane ->
        tasks.register<Test>("functionalTestLane$lane") {
            val listed = functionalTestLaneClasses.getOrNull(lane - 1)
            group = "verification"
            description =
                if (listed == null) {
                    "Runs functional-test lane $lane: every TestKit test class the other lanes do not list, in one fork."
                } else {
                    "Runs functional-test lane $lane: the TestKit test classes listed for it, in one fork."
                }
            testClassesDirs = sourceSets["functionalTest"].output.classesDirs
            classpath = sourceSets["functionalTest"].runtimeClasspath
            useJUnitPlatform()
            maxParallelForks = 1
            if (listed == null) {
                listedFunctionalTestClasses.forEach { exclude(classFilePatterns(it)) }
            } else {
                listed.forEach { include(classFilePatterns(it)) }
            }
        }
    }

val functionalTestLanes =
    tasks.register("functionalTestLanes") {
        group = "verification"
        description = "Runs the TestKit suite in four balanced single-fork lanes; `check` and CI run it this way."
        dependsOn(functionalTestLaneTasks)
    }

tasks.named("check") { dependsOn(functionalTestLanes) }
