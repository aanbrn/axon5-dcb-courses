// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.ExcludedDirectories
import io.github.aanbrn.courses.buildlogic.architecturetests.KotlinScriptArguments

plugins { id("courses.test-suites") }

// The `architectureTest` suite (D-17, INFRA-02, TEST-11): Konsist rules that scan the Kotlin sources of the whole
// repository, from each module that applies this plugin. The suite is wired into `check` like every other suite.
//
// The rules read files outside the module, so those files are declared as inputs of the test task. Without the
// declaration Gradle would serve a cached result after an edit that breaks a rule (RESEARCH Pitfall 5, T-02-22). There
// are two trees. `scannedKotlinFiles` holds the Kotlin files that the rules scan: every `.kt` file below a `src`
// directory of the repository and every `.kts` script. It leaves out hidden directories, which is Konsist's own rule
// for its project scan, and the directories of `ExcludedDirectories`, so it never fingerprints the agent worktrees
// under `.claude/`. The rules take their scripts from this tree too: the test JVM gets them through
// `KotlinScriptArguments`, so the scripts that are scanned and the declared input cannot differ. The `.kt` files are
// found by Konsist, which also looks into the gradle-profiler directories. The tree may leave those out because no
// `.kt` file lies below a `src` directory there and git tracks nothing in them. A gap between the tree and the scans
// would serve a cached green result after an edit that breaks a rule (T-vvk-03).
//
// `scannedDataFiles` holds what the rules read besides Kotlin files: the golden JSON of the events under
// `backend/**/src/test/resources/golden` (the golden-file rule, D-23), and the Event Modeling pages, the catalogues and
// `.planning/REQUIREMENTS.md`, which the rules of plans 03-22, 03-23 and 03-24 read. They are declared now, so an edit
// of one of them re-runs the rules instead of serving a stale cached result (T-03-19).

val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()

val scannedKotlinFiles =
    fileTree(layout.settingsDirectory) {
        include("**/src/**/*.kt", "**/*.kts")
        exclude("**/.*/**")
        exclude(ExcludedDirectories.PATTERNS)
    }

// `.planning/REQUIREMENTS.md` is given as a file of its own, because the tree leaves `.planning` out.
val scannedDataFiles =
    files(
        fileTree(layout.settingsDirectory) {
            include("backend/**/src/test/resources/golden/**", "docs/event-model/**", "docs/catalogues/**")
            exclude(ExcludedDirectories.PATTERNS)
        },
        layout.settingsDirectory.file(".planning/REQUIREMENTS.md"),
    )

// The JVM Test Suite API is still marked @Incubating, see `courses.test-suites`.
@Suppress("UnstableApiUsage")
testing {
    suites {
        register<JvmTestSuite>("architectureTest") {
            dependencies {
                implementation(libs.konsist)
            }
            targets.configureEach {
                testTask.configure {
                    group = "verification"
                    description = "Runs the Konsist architecture rules over the Kotlin sources of the repository."
                    mustRunAfter(tasks.named("integrationTest"))
                    inputs
                        .files(scannedKotlinFiles)
                        .withPropertyName("scannedKotlinFiles")
                        .withPathSensitivity(PathSensitivity.RELATIVE)
                    jvmArgumentProviders.add(
                        KotlinScriptArguments(scannedKotlinFiles.matching { include("**/*.kts") }),
                    )
                    inputs
                        .files(scannedDataFiles)
                        .withPropertyName("scannedDataFiles")
                        .withPathSensitivity(PathSensitivity.RELATIVE)
                }
            }
        }
    }
}

// The convention of `courses.test-suites` wires the suites that exist when it is applied; this one is registered after
// it, so `check` depends on it explicitly.
tasks.named("check") { dependsOn(tasks.named("architectureTest")) }
