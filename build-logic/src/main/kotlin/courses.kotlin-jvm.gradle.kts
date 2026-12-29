// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.readJavaMajorVersion

plugins {
    `java-library`
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.dokka")
    id("courses.detekt")
    id("courses.licences")
}

// Every `implementation` and `*Implementation` configuration (main, test, and the test suites and
// fixtures later phases add) is aligned through the `:platform` module (INFRA-11).
val platformProject = dependencies.project(":platform")

configurations
    .matching { it.name == "implementation" || it.name.endsWith("Implementation") }
    .configureEach { this.dependencies.add(project.dependencies.platform(platformProject)) }

// `.java-version` is the only place the JDK version lives (INFRA-09).
val javaLanguageVersion: Provider<JavaLanguageVersion> =
    providers.fileContents(layout.settingsDirectory.file(".java-version")).asText.map { text ->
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

dokka { dokkaPublications.html { failOnWarning.set(true) } }

tasks.named("check") { dependsOn(tasks.named("dokkaGeneratePublicationHtml")) }
