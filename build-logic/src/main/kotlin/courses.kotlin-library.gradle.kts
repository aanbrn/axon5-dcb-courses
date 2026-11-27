// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.readJavaMajorVersion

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
// reports NO-SOURCE, so nothing is analysed twice.
detekt {
    buildUponDefaultConfig.set(true)
    config.setFrom(rootDirectory.file("config/detekt/detekt.yml"))
    source.setFrom()
}

// The type-resolved task of each compilation is looked up by the plugin's naming (`detekt` plus the compilation name;
// the plugin's constant for it is internal), and `tasks.named` makes a renamed task fail configuration instead of
// silently dropping the gate. `configureEach` reaches the suites that the conventions applying this one register later.
kotlin.target.compilations.configureEach {
    val typeResolvedDetekt = tasks.named("detekt" + name.replaceFirstChar { it.uppercase() })
    tasks.named("check") { dependsOn(typeResolvedDetekt) }
}

dokka { dokkaPublications.html { failOnWarning.set(true) } }

tasks.named("check") { dependsOn(tasks.named("dokkaGeneratePublicationHtml")) }
