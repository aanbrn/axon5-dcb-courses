// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.generatedfiles.GeneratedFileCheck
import io.github.aanbrn.courses.buildlogic.images.ComposeVersions
import io.github.aanbrn.courses.buildlogic.images.GenerateComposeVersions
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins { base }

// The container images of the version catalog reach Docker Compose through the committed `compose/versions.env`
// (INFRA-09, D-23). `generateComposeVersions` writes that file, and `checkComposeVersions` fails `check` when the file
// differs from the rendering of the same images, which both tasks take from `ComposeVersions.images`. The catalog is
// read here, at configuration time, as a plain value outside the task action, because `the` inside it would look the
// extension up on the task. Its contents are settings-level constants, and a changed catalog already invalidates the
// configuration cache.
val composeImages = ComposeVersions.images(the<VersionCatalogsExtension>().named("libs"))

tasks.register<GenerateComposeVersions>("generateComposeVersions") {
    group = "build setup"
    description = "Writes compose/versions.env from the image references in the version catalog."
    images.set(composeImages)
    target.set(layout.projectDirectory.file("compose/versions.env"))
}

val checkComposeVersions =
    tasks.register<GeneratedFileCheck>("checkComposeVersions") {
        group = "verification"
        description = "Fails when compose/versions.env differs from the image references in the version catalog."
        expected.set(ComposeVersions.render(composeImages))
        actual.set(layout.projectDirectory.file("compose/versions.env"))
        fixCommand.set("./gradlew generateComposeVersions")
        report.set(layout.buildDirectory.file("reports/governance/compose-versions.txt"))
    }

tasks.named("check") { dependsOn(checkComposeVersions) }
