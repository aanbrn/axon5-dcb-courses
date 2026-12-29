// SPDX-License-Identifier: MIT
import dev.detekt.gradle.Detekt
import io.github.aanbrn.courses.buildlogic.detekt.DetektCompilerErrorGate
import io.github.aanbrn.courses.buildlogic.detekt.StaleSuppressionCheck
import io.github.aanbrn.courses.buildlogic.detekt.StaleSuppressionVariants
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("dev.detekt")
}

// The detekt gates of a Kotlin module (ADR-0035): the analysis of every compilation with the one shared rule set, and
// the check that every suppression of a detekt rule still silences a finding.

val repositoryRoot: Directory = layout.settingsDirectory

// Strict analysis without a baseline; the overrides live in one shared file. detekt runs with type resolution on every
// Kotlin compilation of the module, and `check` depends on each of those tasks, so rules that need type information
// gate the build. The plain task, which the detekt plugin wires into `check` itself, gets no sources and reports
// NO-SOURCE, so nothing is analysed twice. A task whose analysis reports compiler errors fails too, through
// `DetektCompilerErrorGate`, because those errors silently weaken the rules that need type information.
//
// The task of a compilation is looked up by the plugin's naming (`detekt` plus the compilation name; the plugin's
// constant for it is internal), and `tasks.named` makes a renamed task fail configuration instead of silently dropping
// the gate. `configureEach` reaches the compilations of the suites and fixtures that are registered later.
//
// build-logic needs the same wiring for its own sources and cannot apply a plugin that it builds, so
// `build-logic/build.gradle.kts` holds a verbatim copy of the region. `QualityGatesFunctionalTest` fails when the two
// regions differ, comments included, so a change goes into both. It compares nothing outside them: a line elsewhere
// that sets a value of detekt again goes unnoticed.
// region DetektWiring
detekt {
    buildUponDefaultConfig.set(true)
    config.setFrom(repositoryRoot.file("config/detekt/detekt.yml"))
    source.setFrom()
}

kotlin.target.compilations.configureEach {
    val typeResolvedDetekt = tasks.named<Detekt>("detekt" + name.replaceFirstChar { it.uppercase() })
    tasks.named("check") { dependsOn(typeResolvedDetekt) }
    typeResolvedDetekt.configure { DetektCompilerErrorGate.attachTo(this) }
}

/** Gives this detekt task the type resolution of [typeResolved]: its classpath and its compiler options. */
fun Detekt.takeTypeResolutionFrom(typeResolved: Provider<Detekt>) {
    libraries.from(typeResolved.map { it.libraries })
    friendPaths.from(typeResolved.map { it.friendPaths })
    apiVersion.convention(typeResolved.flatMap { it.apiVersion })
    languageVersion.convention(typeResolved.flatMap { it.languageVersion })
    jvmTarget.convention(typeResolved.flatMap { it.jvmTarget })
    jdkHome.convention(typeResolved.flatMap { it.jdkHome })
    optIn.convention(typeResolved.flatMap { it.optIn })
    noJdk.convention(typeResolved.flatMap { it.noJdk })
    // `freeCompilerArgs` is @Incubating in detekt, and Qodana's UnstableApiUsage gate allows no suppression, so the
    // property is read and set by name.
    setProperty(
        "freeCompilerArgs",
        typeResolved.flatMap { task ->
            (task.property("freeCompilerArgs") as ListProperty<*>).map { arguments -> arguments.map { it.toString() } }
        },
    )
    multiPlatformEnabled.convention(typeResolved.flatMap { it.multiPlatformEnabled })
}

// endregion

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

val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()

// The variants tasks parse the sources with the Kotlin compiler front end, which build-logic only compiles against. Its
// runtime is a configuration of its own that nothing else reads, so the compiler reaches no classpath of the module and
// is loaded in the isolated worker of those tasks alone. The catalog entry names the version, the one of the compiler
// that builds the module.
val staleSuppressionCompiler =
    configurations.register("staleSuppressionCompiler") {
        description = "The Kotlin compiler front end that the stale-suppression worker parses sources with."
        isCanBeConsumed = false
    }

dependencies { staleSuppressionCompiler(libs.kotlin.compiler.embeddable) }

// Per compilation: the language and API version for its type-resolved task, then the three tasks of the
// stale-suppression check that the comment above `checkStaleSuppressions` describes.
kotlin.target.compilations.configureEach {
    val compilation = this
    val compilationName = name
    val suffix = compilationName.replaceFirstChar { it.uppercase() }
    val typeResolvedDetekt = tasks.named<Detekt>("detekt$suffix")

    // The detekt plugin hands detekt a Kotlin language and API version only when the compile task sets one, and the
    // modules set none, so detekt's own compiler analyses the code at its own version, which can be older than the
    // module compiler's. Code written for the newer language (name-based destructuring, the Uuid factories that need no
    // opt-in at API 2.5) then comes back as compiler errors in detekt's analysis. So detekt gets the versions the
    // compile task uses: the explicit ones, or the plugin default, and an API version that follows the language
    // version as the compiler defaults it.
    val compileOptions = compilation.compileTaskProvider.map { it.compilerOptions }
    val effectiveLanguageVersion: Provider<KotlinVersion> =
        compileOptions.flatMap { it.languageVersion }.orElse(KotlinVersion.DEFAULT)
    typeResolvedDetekt.configure {
        // UPSTREAM: UP-0035 the detekt plugin forwards no language or API version when the compile task sets none.
        languageVersion.convention(effectiveLanguageVersion.map { it.version })
        apiVersion.convention(
            compileOptions.flatMap { it.apiVersion }.orElse(effectiveLanguageVersion).map { it.version },
        )
    }

    val workDirectory = layout.buildDirectory.dir("staleSuppressions/$compilationName")
    val variants =
        tasks.register<StaleSuppressionVariants>("staleSuppressionVariants$suffix") {
            group = LifecycleBasePlugin.VERIFICATION_GROUP
            description = "Writes one copy of each file per detekt suppression id of the $compilationName sources."
            sources.from(typeResolvedDetekt.map { it.source })
            detektClasspath.from(typeResolvedDetekt.map { it.detektClasspath })
            compilerClasspath.from(staleSuppressionCompiler)
            moduleDirectory.set(layout.projectDirectory)
            modulePath.set(
                layout.projectDirectory.asFile.relativeTo(layout.settingsDirectory.asFile).invariantSeparatorsPath,
            )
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

    // The copies repeat the declarations of their file, one copy per suppression id, so detekt reports redeclarations
    // in them by design, and this task stays without `DetektCompilerErrorGate`. The type-resolved task of the same
    // compilation, which has the same classpath and the same options, is gated and covers every error that is not a
    // property of the copies.
    val variantAnalysis =
        tasks.register<Detekt>("detektStaleSuppression$suffix") {
            description = "Analyses the $compilationName suppression variants with type resolution."
            setSource(variants.flatMap { it.variantsDirectory })
            takeTypeResolutionFrom(typeResolvedDetekt)
            // A variant is meant to produce findings; the verifier reads them from the report. The extra config file
            // switches off the console report, so a green build does not print them; the real tasks never load it.
            config.setFrom(detekt.config, repositoryRoot.file("config/detekt/stale-suppression-variants.yml"))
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
