// SPDX-License-Identifier: MIT
@Suppress("UnstableApiUsage")
// Spotless takes every comment above the first statement for the licence header and rewrites it, so this explanation
// sits below that statement's annotation.
//
// CI only. It puts Google's Maven Central mirror first in the plugin repositories and the dependency repositories of
// every build. docs/adr/0016-ci-dependency-downloads.md decides this order, who applies the script and how far the
// mirror is trusted. renovate.json5 names the mirror URL too, because a JSON5 file cannot read it from this script, so
// a new URL goes into both files.
//
// It runs in `beforeSettings`, so the mirror exists before the settings script's own blocks run and before any settings
// plugin is resolved. Repositories the settings scripts declare are appended after it, so their order is kept. The
// Gradle Plugin Portal is added back because Gradle drops this implicit default once the plugin repository list is not
// empty.
//
// It never changes or drops a declared repository, reads no environment variable or system property, and touches no
// project, so it is compatible with isolated projects and the configuration cache.
gradle.beforeSettings {
    // Gradle still marks the repositories API @Incubating (since 6.8), yet it is the documented way to declare
    // repositories centrally; a Gradle upgrade that changes it fails this build in its Renovate pull request.
    fun RepositoryHandler.addMirror() {
        maven {
            name = "MavenCentralMirror"
            setUrl("https://maven-central.storage-download.googleapis.com/maven2/")
            mavenContent { releasesOnly() }
        }
    }

    pluginManagement.repositories {
        addMirror()
        gradlePluginPortal()
    }
    dependencyResolutionManagement.repositories { addMirror() }
}
