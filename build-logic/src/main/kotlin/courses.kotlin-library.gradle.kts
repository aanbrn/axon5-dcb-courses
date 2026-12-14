// SPDX-License-Identifier: MIT
import dev.detekt.gradle.Detekt
import io.github.aanbrn.courses.buildlogic.governance.DetektCompilerErrorGate
import io.github.aanbrn.courses.buildlogic.governance.StaleSuppressionCheck
import io.github.aanbrn.courses.buildlogic.governance.StaleSuppressionVariants
import io.github.aanbrn.courses.buildlogic.governance.TestFixturesCheck
import io.github.aanbrn.courses.buildlogic.governance.testFixturesConsumers
import io.github.aanbrn.courses.buildlogic.readJavaMajorVersion
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    `java-library`
    id("org.jetbrains.kotlin.jvm")
    id("dev.detekt")
    id("org.jetbrains.dokka")
    id("courses.licences")
}

// Every `implementation` and `*Implementation` configuration (main, test, and the test suites and
// fixtures later phases add) is aligned through the `:platform` module (INFRA-11).
val platformProject = dependencies.project(":platform")

configurations
    .matching { it.name == "implementation" || it.name.endsWith("Implementation") }
    .configureEach { this.dependencies.add(project.dependencies.platform(platformProject)) }

// The root directory through the isolated-projects view, the only safe way to read root files under isolated
// projects. Gradle still marks `Project.isolated` @Incubating; a Gradle upgrade that changes it fails this build
// in its Renovate pull request.
@Suppress("UnstableApiUsage") val rootDirectory: Directory = isolated.rootProject.projectDirectory

// `.java-version` is the only place the JDK version lives (INFRA-09).
val javaLanguageVersion: Provider<JavaLanguageVersion> =
    providers.fileContents(rootDirectory.file(".java-version")).asText.map { text ->
        JavaLanguageVersion.of(readJavaMajorVersion(text))
    }

kotlin {
    jvmToolchain { languageVersion.set(javaLanguageVersion) }
    compilerOptions {
        allWarningsAsErrors.set(true)
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xjspecify-annotations=strict")
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
}

// Strict analysis without a baseline; the overrides live in one shared file. detekt runs with type resolution on every
// Kotlin compilation of the module (main, test, and the fixtures and suites that `courses.test-suites`,
// `courses.architecture-tests` or `java-test-fixtures` add), and `check` depends on each of those tasks, so rules that
// need type information gate the build. The plain task, which the plugin wires into `check` itself, gets no sources and
// reports NO-SOURCE, so nothing is analysed twice. A task whose analysis reports compiler errors fails too, through
// `DetektCompilerErrorGate` below, because those errors silently weaken the rules that need type information.
detekt {
    buildUponDefaultConfig.set(true)
    config.setFrom(rootDirectory.file("config/detekt/detekt.yml"))
    source.setFrom()
}

// A suppression of a detekt rule that no longer silences a finding is caught by nothing else: Qodana ignores detekt
// ids, detekt has no unused-suppression rule, and detekt drops suppressed findings before any extension can see them.
// So detekt itself decides, by mutation. Per Kotlin compilation, `staleSuppressionVariants<Name>` writes one copy of a
// file per detekt suppression id with only that id switched off, the stock `detektStaleSuppression<Name>` analyses
// the copies with the compilation's own classpath, type resolution and the shared config, and
// `checkStaleSuppressions<Name>` requires a finding of the named rule in each copy. Every compilation gets its own
// set, because the shared config excludes rules per source set. A module without such a suppression has no copies, so
// the analysis task reports NO-SOURCE and costs nothing; an unchanged rerun comes from the build cache. The module
// task `checkStaleSuppressions` bundles the compilations, is part of `check`, and is named on the CI command so that a
// build in which no module registers it fails with task-not-found instead of skipping the gate.
val checkStaleSuppressions =
    tasks.register("checkStaleSuppressions") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Fails when a suppression of a detekt rule no longer silences a finding of that rule."
    }

tasks.named("check") { dependsOn(checkStaleSuppressions) }

/** The value of the `freeCompilerArgs` property of a detekt task, read by name. */
fun compilerArgsOf(task: Task): Provider<List<String>> =
    (task.property("freeCompilerArgs") as ListProperty<*>).map { arguments -> arguments.map { it.toString() } }

// The type-resolved task of each compilation is looked up by the plugin's naming (`detekt` plus the compilation name;
// the plugin's constant for it is internal), and `tasks.named` makes a renamed task fail configuration instead of
// silently dropping the gate. `configureEach` reaches the suites that the conventions applying this one register later.
kotlin.target.compilations.configureEach {
    val compilation = this
    val compilationName = name
    val suffix = compilationName.replaceFirstChar { it.uppercase() }
    val typeResolvedDetekt = tasks.named<Detekt>("detekt$suffix")
    tasks.named("check") { dependsOn(typeResolvedDetekt) }

    // The detekt plugin hands detekt a Kotlin language and API version only when the compile task sets one, and the
    // modules set none, so detekt's own compiler analysed the code at its own version: detekt 2.0.0-alpha.7 runs on
    // Kotlin 2.4.10, while the module compiler runs at the default of the Kotlin Gradle plugin. Code written for the
    // newer language (name-based destructuring, the Uuid factories that need no opt-in at API 2.5) then came back as
    // compiler errors in detekt's analysis. So detekt gets the versions the compile task uses: the explicit ones, or
    // the plugin default, and an API version that follows the language version as the compiler defaults it.
    // `-Xname-based-destructuring=only-syntax` is a bridge for detekt alone, the compiler stays free of experimental
    // flags (#121): Kotlin 2.5 made that mode stable and its default, but Kotlin 2.4.10 still marks it experimental.
    // Remove the flag in the pull request that moves detekt to a release whose analysis runs on Kotlin 2.5 or later
    // (2.0.0-alpha.8 is the first); Kotlin 2.5 accepts it silently, so nothing else forces its removal.
    val compileOptions = compilation.compileTaskProvider.map { it.compilerOptions }
    val effectiveLanguageVersion: Provider<KotlinVersion> =
        compileOptions.flatMap { it.languageVersion }.orElse(KotlinVersion.DEFAULT)
    typeResolvedDetekt.configure {
        // detekt prints a header and stays green when its own analysis hits compiler errors, so rules that need type
        // resolution can miss findings unnoticed; the gate fails the task instead. The suppression variants below are
        // not gated: they repeat the declarations of a file, one copy per suppression id, so detekt reports
        // redeclarations in them by design. The type-resolved task of the same compilation, which has the same
        // classpath and the same options, is gated and covers every error that is not a property of the copies.
        DetektCompilerErrorGate.attachTo(this)
        // UPSTREAM: UP-0035 the detekt plugin forwards no language or API version when the compile task sets none.
        languageVersion.convention(effectiveLanguageVersion.map { it.version })
        apiVersion.convention(
            compileOptions.flatMap { it.apiVersion }.orElse(effectiveLanguageVersion).map { it.version },
        )
        // `freeCompilerArgs` is @Incubating in detekt, and Qodana's UnstableApiUsage gate allows no suppression, so the
        // property is set by name.
        setProperty(
            "freeCompilerArgs",
            compileOptions.flatMap { it.freeCompilerArgs }.map { it + "-Xname-based-destructuring=only-syntax" },
        )
    }

    val workDirectory = layout.buildDirectory.dir("staleSuppressions/$compilationName")
    val variants =
        tasks.register<StaleSuppressionVariants>("staleSuppressionVariants$suffix") {
            group = LifecycleBasePlugin.VERIFICATION_GROUP
            description = "Writes one copy of each file per detekt suppression id of the $compilationName sources."
            sources.from(typeResolvedDetekt.map { it.source })
            detektClasspath.from(typeResolvedDetekt.map { it.detektClasspath })
            moduleDirectory.set(layout.projectDirectory)
            modulePath.set(layout.projectDirectory.asFile.relativeTo(rootDirectory.asFile).invariantSeparatorsPath)
            sourceRoots.set(
                providers.provider {
                    compilation.allKotlinSourceSets
                        .flatMap { it.kotlin.srcDirs }
                        .map { it.relativeTo(layout.projectDirectory.asFile).invariantSeparatorsPath }
                        .sorted()
                },
            )
            variantsDirectory.set(workDirectory.map { it.dir("variants") })
            manifest.set(workDirectory.map { it.file("manifest.json") })
        }

    val variantAnalysis =
        tasks.register<Detekt>("detektStaleSuppression$suffix") {
            description = "Analyses the $compilationName suppression variants with type resolution."
            setSource(variants.flatMap { it.variantsDirectory })
            libraries.from(typeResolvedDetekt.map { it.libraries })
            friendPaths.from(typeResolvedDetekt.map { it.friendPaths })
            apiVersion.convention(typeResolvedDetekt.flatMap { it.apiVersion })
            languageVersion.convention(typeResolvedDetekt.flatMap { it.languageVersion })
            jvmTarget.convention(typeResolvedDetekt.flatMap { it.jvmTarget })
            jdkHome.convention(typeResolvedDetekt.flatMap { it.jdkHome })
            optIn.convention(typeResolvedDetekt.flatMap { it.optIn })
            noJdk.convention(typeResolvedDetekt.flatMap { it.noJdk })
            // `freeCompilerArgs` is @Incubating in detekt, and Qodana's UnstableApiUsage gate allows no suppression,
            // so the property is read and set by name.
            setProperty("freeCompilerArgs", typeResolvedDetekt.flatMap { compilerArgsOf(it) })
            multiPlatformEnabled.convention(typeResolvedDetekt.flatMap { it.multiPlatformEnabled })
            // A variant is meant to produce findings; the verifier reads them from the report. The extra config file
            // switches off the console report, so a green build does not print them; the real tasks never load it.
            config.setFrom(detekt.config, rootDirectory.file("config/detekt/stale-suppression-variants.yml"))
            ignoreFailures.set(true)
            reports.checkstyle.required.set(true)
            reports.checkstyle.outputLocation.set(workDirectory.map { it.file("detekt.xml") })
            reports.html.required.set(false)
            reports.sarif.required.set(false)
            reports.markdown.required.set(false)
        }

    val verifier =
        tasks.register<StaleSuppressionCheck>("checkStaleSuppressions$suffix") {
            group = LifecycleBasePlugin.VERIFICATION_GROUP
            description = "Fails when a detekt suppression in the $compilationName sources silences nothing."
            manifest.set(variants.flatMap { it.manifest })
            detektReport.from(variantAnalysis.flatMap { it.reports.checkstyle.outputLocation })
            this.compilation.set(compilationName)
            report.set(layout.buildDirectory.file("reports/staleSuppressions/$compilationName.txt"))
        }
    checkStaleSuppressions { dependsOn(verifier) }
}

// Test fixtures hold only test helpers that tests of other modules consume (ADR-0010). Code that any `main` needs lives
// in `main` and is consumed with a plain project dependency, and a module whose only code is test fixtures is a design
// error. Every production configuration (`api`, `implementation`, `compileOnly`, `compileOnlyApi`, `runtimeOnly`) feeds
// the compile or the runtime classpath of `main`, so reading the resolved graph of those two classpaths catches a
// test-fixtures variant whatever spelling declared it: the `testFixtures(...)` helper, `requireCapability`, a variable,
// a bundle, a convention, or fixtures that reach `main` through the `api` of another module. The task takes the graph
// as sorted strings from lazy providers, so nothing resolves at configuration time, and it runs per module, so it is
// safe under the configuration cache and isolated projects. It is part of `check` and named on the CI command. It reads
// only `main`: a second production source set must be added here when one appears.
val checkTestFixtures =
    tasks.register<TestFixturesCheck>("checkTestFixtures") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description =
            "Fails when main consumes test fixtures or a module has test fixtures and no main code (ADR-0010)."
        val classpathNames =
            listOf(JavaPlugin.COMPILE_CLASSPATH_CONFIGURATION_NAME, JavaPlugin.RUNTIME_CLASSPATH_CONFIGURATION_NAME)
        for (classpathName in classpathNames) {
            productionConsumers.addAll(
                configurations
                    .named(classpathName)
                    .flatMap { it.incoming.resolutionResult.rootComponent }
                    .map { root -> testFixturesConsumers(classpathName, root) },
            )
        }
        mainSources.from(
            sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).map { it.java },
            kotlin.sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).map { it.kotlin },
        )
        projectPath.set(project.path)
        report.set(layout.buildDirectory.file("reports/testFixtures/test-fixtures.txt"))
    }

pluginManager.withPlugin("java-test-fixtures") {
    checkTestFixtures {
        testFixturesSources.from(
            sourceSets.named("testFixtures").map { it.java },
            kotlin.sourceSets.named("testFixtures").map { it.kotlin },
        )
    }
}

tasks.named("check") { dependsOn(checkTestFixtures) }

dokka { dokkaPublications.html { failOnWarning.set(true) } }

tasks.named("check") { dependsOn(tasks.named("dokkaGeneratePublicationHtml")) }
