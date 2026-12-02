// SPDX-License-Identifier: MIT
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
    // Required for the typed `libs` accessor inside precompiled script plugins (still needed on
    // Gradle 9.9.2).
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
}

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
// `build/generated-sources`; nobody writes them, so detektMain analyses the hand-written sources
// only, while the compiled output stays on detekt's classpath for type resolution.
tasks.named<dev.detekt.gradle.Detekt>("detektMain") {
    setSource(layout.projectDirectory.dir("src/main/kotlin"))
}

// The detekt plugin wires only its plain task into `check`. The type-resolved task of each Kotlin
// compilation is looked up by the plugin's naming (`detekt` plus the compilation name; the plugin's
// constant for it is internal), and `tasks.named` makes a renamed task fail configuration instead of
// silently dropping the gate. `configureEach` also covers the `functionalTest` compilation.
kotlin.target.compilations.configureEach {
    val typeResolvedDetekt = tasks.named("detekt" + name.replaceFirstChar { it.uppercase() })
    tasks.named("check") { dependsOn(typeResolvedDetekt) }
}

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
 * Hands an optional TestKit home for the fixtures to the test JVM as the system property `testKitDir`, and nothing when
 * [directory] has no value. Gradle calls it when the Test task runs, so the value is read then and never at
 * configuration time. The location is `@Internal`: where the fixtures keep their dependency cache does not change what
 * the tests prove, so it must not enter the Test task's cache key.
 */
class TestKitHome(@get:Internal val directory: Provider<String>) : CommandLineArgumentProvider {
    override fun asArguments(): List<String> = directory.map { listOf("-DtestKitDir=$it") }.getOrElse(emptyList())
}

// A frozen copy of this build's jar for the TestKit fixtures that load the conventions from an injected classpath.
// Fixtures that include this directory as a build rebuild its `build/libs` and `build/classes` while other forks run,
// so the injected forks read this copy, which only this task writes, and before the Test task starts.
val syncPluginUnderTest =
    tasks.register<Sync>("syncPluginUnderTest") {
        description = "Copies the build-logic jar to the frozen plugin-under-test classpath of the TestKit fixtures."
        from(tasks.named("jar"))
        into(layout.buildDirectory.dir("plugin-under-test"))
    }

// What the conventions need next to their own classes. It carries the typed accessor classes from the outer Gradle
// home, which is why the typed `libs` accessor resolves under an injected classpath.
val pluginDependencies: FileCollection = sourceSets["main"].runtimeClasspath - sourceSets["main"].output

// TestKit suite proving the conventions in isolation (INFRA-12). It runs in four forks, which is safe because
// default-mode fixtures read only the snapshot jar, which only syncPluginUnderTest writes and before the Test task
// starts; the few fixtures that include this directory as a build hold an exclusive lock across forks; and the shared
// TestKit home is safe for several processes. Four because a fork mostly waits on its fixture daemon; the measured
// numbers and memory are in the ADR-0010 amendment of 2026-12-02. Lower it to 3 or 2 if CI shows memory pressure.
// Gradle still marks the JVM Test Suite API @Incubating; it is the documented way to declare test levels (TEST-11), and
// a
// Gradle upgrade that changes it fails this build in its Renovate pull request.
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
                    shouldRunAfter("test")
                    maxParallelForks = 4
                    // Declared as inputs so that the task stays cacheable. Files that later plans
                    // create are simply absent until then.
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
                    inputs
                        .dir("../.qodana")
                        .withPropertyName("repoQodana")
                        .withPathSensitivity(PathSensitivity.RELATIVE)
                    inputs
                        .dir("src/main/kotlin")
                        .withPropertyName("conventionSources")
                        .withPathSensitivity(PathSensitivity.RELATIVE)
                    systemProperty("buildLogic", layout.projectDirectory.asFile.absolutePath)
                    systemProperty(
                        "repoRoot",
                        layout.projectDirectory.dir("..").asFile.absolutePath,
                    )
                    systemProperty(
                        "catalog",
                        layout.projectDirectory.file("../gradle/libs.versions.toml").asFile.absolutePath,
                    )
                    // The snapshot jar first, then the plugin dependencies. The jar comes from the outputs of
                    // syncPluginUnderTest, so Gradle infers that the sync runs before this task.
                    jvmArgumentProviders +=
                        PluginClasspath(files(files(syncPluginUnderTest).asFileTree, pluginDependencies))
                    // Every fixture build reads the outer Gradle home's dependency cache read-only through
                    // GRADLE_RO_DEP_CACHE, so a fresh TestKit home does not download what the outer build already
                    // has. ADR-0010 records the trade-off against Gradle's guidance on live caches.
                    systemProperty("outerGradleCaches", gradle.gradleUserHomeDir.resolve("caches").absolutePath)
                    // CI only: the `functional-test` job sets COURSES_TESTKIT_DIR and restores the `caches/modules-2`
                    // of that TestKit home, because on the runner the read-only cache above serves the fixtures
                    // nothing (the ADR-0010 amendment of 2026-12-02 says why). Local runs leave the variable unset,
                    // so the fixtures keep TestKit's default home under the Test task's temporary directory.
                    jvmArgumentProviders += TestKitHome(providers.environmentVariable("COURSES_TESTKIT_DIR"))
                }
            }
        }
    }
}

gradlePlugin { testSourceSets(sourceSets["functionalTest"]) }

tasks.named("check") { dependsOn("functionalTest") }
