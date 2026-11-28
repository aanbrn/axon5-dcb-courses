// SPDX-License-Identifier: MIT
plugins { id("courses.test-suites") }

// The `architectureTest` suite (D-17, INFRA-02, TEST-11): Konsist rules that scan the Kotlin sources of the whole
// repository from one module. The suite is wired into `check` like every other suite.
//
// The rules read files outside the module, so those files are declared as inputs of the test task. Without the
// declaration Gradle would serve a cached result after an edit that breaks a rule (RESEARCH Pitfall 5, T-02-22). There
// are two trees. `scannedKotlinFiles` holds the Kotlin files that the rules scan: every `.kt` file below a `src`
// directory of the repository and every `.kts` script. It skips hidden directories, build output and `node_modules`,
// the same directories that Konsist's project scan and the script walk of `ArchitectureScopes` skip, so it never
// fingerprints the agent worktrees under `.claude/`. A gap between the tree and the scans would serve a cached green
// result after an edit that breaks a rule (T-vvk-03).
//
// `BuildLogicDetektSuppressionArchitectureTest` reads the rule catalogue of detekt, `default-detekt-config.yml`, from
// the
// classpath. The `detekt-core` jar that serves it is a non-transitive `runtimeOnly` dependency of the suite: the jar
// alone is enough, and its compiler dependency tree must not meet Konsist's on the test classpath. The test runtime
// classpath is an input of the test task, so a detekt upgrade, which changes that jar, runs the rules again. The jar is
// licensed Apache-2.0, which `checkDependencyLicences` reads from every runtime classpath.
//
// `scannedDataFiles` holds what the rules read besides Kotlin files: the golden JSON of the events under
// `backend/**/src/test/resources/golden` (the golden-file rule, D-23), and the Event Modeling pages, the catalogues and
// `.planning/REQUIREMENTS.md`, which the rules of plans 03-22, 03-23 and 03-24 read. They are declared now, so an edit
// of one of them re-runs the rules instead of serving a stale cached result (T-03-19).

val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()

// The root directory through the isolated-projects view, the same way `courses.kotlin-library` reads root files. Gradle
// still marks `Project.isolated` @Incubating; a Gradle upgrade that changes it fails this build in its Renovate pull
// request.
@Suppress("UnstableApiUsage") val rootDirectory: Directory = isolated.rootProject.projectDirectory

// The JVM Test Suite API is still marked @Incubating, see `courses.test-suites`.
@Suppress("UnstableApiUsage")
testing {
    suites {
        register<JvmTestSuite>("architectureTest") {
            dependencies {
                implementation(libs.konsist)
                runtimeOnly(libs.detekt.core) { isTransitive = false }
            }
            targets.configureEach {
                testTask.configure {
                    group = "verification"
                    description = "Runs the Konsist architecture rules over the Kotlin sources of the repository."
                    mustRunAfter(tasks.named("integrationTest"))
                    inputs
                        .files(
                            fileTree(rootDirectory) {
                                include("**/src/**/*.kt", "**/*.kts")
                                exclude("**/.*/**", "**/build/**", "**/node_modules/**")
                            },
                        )
                        .withPropertyName("scannedKotlinFiles")
                        .withPathSensitivity(PathSensitivity.RELATIVE)
                    inputs
                        .files(
                            fileTree(rootDirectory) {
                                include(
                                    "backend/**/src/test/resources/golden/**",
                                    "docs/event-model/**",
                                    "docs/catalogues/**",
                                    ".planning/REQUIREMENTS.md",
                                )
                                exclude("**/build/**")
                            },
                        )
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
