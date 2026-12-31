---
phase: quick-261231-iik
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestcontainersProbeFunctionalTest.kt
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - docs/tooling.md
  - docs/upstream/0040-gradle-configuration-cache-keeps-environment.md
  - scripts/ci/functional-test-inputs.sh
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - tooling/doctor/build.gradle.kts
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
  - .planning/todos/completed/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md
files_deleted:
  - .planning/todos/pending/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md
autonomous: true
requirements: [TOOL-03, TOOL-04, UPS-01, UPS-02]

estimate:
  tokens: 60000
  raw_tokens: 120000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "On colima without any setting the probe fails, and the export command that it prints makes the next probe run pass in the same terminal"
    - "`scripts/doctor.sh`, `./gradlew doctor` and `./gradlew :doctor:testcontainersProbe` all show that command when Testcontainers does not reach the engine"
    - "A variable exported after a failed run reaches the probe and the container suites, although Gradle reuses its configuration cache entry"
    - "The componentTest and integrationTest suites still get the pinned Ryuk image and switch the Axon update checker off"
    - "The testcontainers-config check of `scripts/doctor.sh` says what is set and no longer claims that Testcontainers cannot find the engine"
    - "With DOCKER_HOST on a socket of colima, `scripts/doctor.sh` says that it reached colima through DOCKER_HOST and still checks the DNS configuration of colima"
    - "The KDoc of the probe describes its output without naming `scripts/doctor.sh`"
    - "A pull request that changes only the build script of the probe runs the functional tests on CI"
  artifacts:
    - path: "tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt"
      provides: "The one place that holds the settings of Testcontainers for colima, with their reasons"
      contains: "TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock"
    - path: "docs/upstream/0040-gradle-configuration-cache-keeps-environment.md"
      provides: "The record of the Gradle defect that hides a variable exported between two runs"
      contains: "https://github.com/gradle/gradle/issues/30790"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt"
      provides: "The tests of the environment of the container suites"
      contains: "a container suite sees a variable exported after the configuration cache entry was stored"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestcontainersProbeFunctionalTest.kt"
      provides: "The test of the environment that the real build script gives the probe"
      contains: "the probe gets the pinned Ryuk image and the environment of its own run"
    - path: ".planning/todos/completed/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md"
      provides: "The closed todo"
      contains: "## Outcome"
  key_links:
    - from: "build-logic/build.gradle.kts"
      to: "tooling/doctor/build.gradle.kts"
      via: "the declared input that reruns the functional tests when the script of the probe changes"
      pattern: "tooling/doctor/build\\.gradle\\.kts"
    - from: "scripts/ci/functional-test-inputs.sh"
      to: "tooling/doctor/build.gradle.kts"
      via: "the input list that decides whether the CI job runs the functional tests"
      pattern: "tooling/doctor/build\\.gradle\\.kts"
    - from: "docs/tooling.md"
      to: "tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt"
      via: "the page names the command `./gradlew doctor`, whose output holds the settings"
      pattern: "gradlew doctor"
    - from: "tooling/doctor/build.gradle.kts"
      to: "docs/upstream/0040-gradle-configuration-cache-keeps-environment.md"
      via: "the marker that checkUpstreamRecords compares with the record"
      pattern: "UPSTREAM: UP-0040"
    - from: "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
      to: "docs/upstream/0040-gradle-configuration-cache-keeps-environment.md"
      via: "the marker that checkUpstreamRecords compares with the record"
      pattern: "UPSTREAM: UP-0040"
---

<objective>
Testcontainers needs settings to find the engine of colima. Today the page, the script and the probe each give their own
version of them, and the first advice of all three fails on a machine that has only colima installed. After this task
the probe alone holds the settings, they work, and the other two places name the probe or say what they found.

Purpose: a developer whose check fails gets one fix that works from the terminal, whichever command showed the failure
(ADR-0029, question 2).

Output: a probe with a working fix, a doctor script that reports facts, a shorter page, the record UP-0040 of a Gradle
defect that hid the fix, tests for the changed behaviour, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md
@.claude/skills/verify-before-commit/SKILL.md
@tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
@tooling/doctor/build.gradle.kts
@scripts/doctor.sh
</context>

<planning_decisions>

**The order.** Pull request #402 is on main as 75d0e528 and changes ADR-0033. The execution starts only after main with
that commit is merged into this lane. Every patch is written and proven against 75d0e528.

**The owner is the probe.** Its output is the only text that a developer sees in every way of starting the check, and
ADR-0034 gives each check one implementation that prints its own fix.

| Started with | Page | `testcontainers-config` of the script | Probe |
|---|---|---|---|
| `scripts/doctor.sh` | not shown | shown | shown, because the script runs `./gradlew doctor` |
| `./gradlew doctor` | not shown | not shown | shown |
| `./gradlew :doctor:testcontainersProbe` | not shown | not shown | shown |

**The settings change, because the old ones do not work.** `tc.host=unix:///var/run/docker.sock` needs a link from that
path on the host to the socket of colima. colima 0.10.3 does not create one. Without the link the setting changes
nothing. With the link Testcontainers 2.0.5 finds the engine with no setting at all, so the warning of the script is
false there. The probe now prints `DOCKER_HOST` for the host side and `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE` for the
mount of Ryuk. Creating the link with `sudo` is not the fix: it needs root and can break another Docker server.

**Corrected in the todo.**

- The trim of `docs/tooling.md` (#399) left the container engine section as it was, so all three places still differed.
- The todo asks for one owner of the settings. It did not know that the first setting fails without the link.
- The printed variables had no effect in the next run: Gradle reused the environment of the first one
  (gradle/gradle#30790). The probe and the container suites are both hit. This is the reason for UP-0040.
- With `DOCKER_HOST` set, docker shows the context `default`, and the script then skipped the DNS check of colima
  (UP-0011). The new fix would have led every developer into that gap.

**What each place says afterwards.**

- Probe: the command for each engine. The KDoc of `describeFailure` gives the reason for each variable, and why two
  settings of the Testcontainers documentation are not needed.
- `scripts/doctor.sh`: `testcontainers-config` reports which settings exist and whether Ryuk runs. Its comment names the
  probe for the rest. With `DOCKER_HOST` set, the `docker` check says "through DOCKER_HOST" instead of naming a context,
  because docker ignores every context then.
- `docs/tooling.md`: Docker Desktop needs nothing, colima needs variables, and `./gradlew doctor` prints them. The
  reasons for `network.dns` and the image stores stay in UP-0011 and UP-0012, which hold them already, so neither record
  changes. The page keeps the minimum Docker Engine 29.9.0, because ADR-0008, UP-0012 and the script cite it there. The
  pin of the Ryuk image is told in both build scripts.

**What a developer on colima sees.** Every failure of the probe ends with the same two fix lines:
`fix: colima: colima start && export DOCKER_HOST=unix://$HOME/.colima/default/docker.sock TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`
and `fix: Docker Desktop: start Docker Desktop; Testcontainers detects it automatically`.

| Setup | Script before the probe | Probe |
|---|---|---|
| no setting | `ok  testcontainers-config: DOCKER_HOST unset, no tc.host or docker.host, Ryuk enabled` | `fail  testcontainers: Could not find a valid Docker environment. Please see logs and check configuration` |
| only `DOCKER_HOST` | `ok  testcontainers-config: DOCKER_HOST set (unix), ...` | `fail  testcontainers: Container startup failed for image testcontainers/ryuk:...` |
| engine stopped | `fail  docker: the engine of context colima does not answer`, or `the engine of DOCKER_HOST` when that is set, and `fix: colima start` | as with no setting |
| no Java | `warn  gradle: skipped: ./gradlew doctor needs a Java runtime, see the java check` | does not run |

**What guards the environment of the probe.** A permanent test, because it is cheap: `TestcontainersProbeFunctionalTest`
copies the real `tooling/doctor/build.gradle.kts` into a fixture, as the fixtures already do with the script of
`:platform`, and puts a stand-in for the probe next to it that prints its variables. It needs no Docker and takes about
15 seconds. Patch J makes the copied script an input, so a change of that script alone reruns the test. The verify block
of Task 1 also runs the real probe twice, first with `TESTCONTAINERS_RYUK_DISABLED=true` and then without it. Both lines
are checked, because an older cache entry makes the second one right even without patch C.

**The same input on CI.** The job `functional-test` skips the suite when a pull request changes none of the files that
`scripts/ci/functional-test-inputs.sh` lists. Patch L adds the script of the probe, and the drift guard in the test of
that list fails without it. The header of the list and ADR-0033 said that no fixture reads a module build script, so
patches L and M correct both sentences. The key of the CI dependency cache needs no change: it hashes the catalog, and
the script of the probe names no version of its own.

**No assertion on the text "Reusing configuration cache."** Gradle can stop the reuse for a reason of its own, so
`.planning/codebase/TESTING.md` allows that assertion only in `ConventionsFunctionalTest`. The two new tests that build
twice therefore check the result of the second build alone. When Gradle stops the reuse, they pass without proving
anything in that run, and they do not fail at random.

**Known limits.** The command names the profile `default` of colima, as the old one did. A `tc.host` that names the
socket of colima on the host makes Testcontainers ignore the second variable. Nobody was told to write that, and the
script shows `tc.host set`.

**Searched, no change needed.** `backend/test-support`, `docs/local-runtime.md`, `.github/CONTRIBUTING.md`, the skills,
ADR-0008, ADR-0031, ADR-0034, ADR-0053, UP-0011, UP-0012, UP-0015, the map documents and TOOL-04. The work plan
`.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` has no row for this todo.

**Governed files.** Six: `scripts/doctor.sh`, `scripts/ci/functional-test-inputs.sh`, `tooling/doctor/build.gradle.kts`,
`TestcontainersProbe.kt`, `courses.test-suites.gradle.kts` and `build-logic/build.gradle.kts`. Edit them with the Edit
tool only, and stop and report when a prompt is declined. The pull request needs the label `governance-approved`. The one
deletion is the pending todo, which moves.

**The questions of ADR-0029.** The probe answers all five with "yes": one check, the only owner of its fix, no link back
to the script, a name that says what it does, and a place in the module whose task runs it. The script keeps the facts
it can read without Java. The page keeps the how-to (ADR-0048). UP-0040 owns the Gradle defect, and both markers link to
it (ADR-0013). No generator and no shared file is added, because naming the command is enough. The new test of the probe
stands in `build-logic/src/functionalTest` and not in `:doctor` (question 5), because `:doctor` has no TestKit suite,
`GradleFixture` lives in build-logic, and its neighbour `ContainerImageInputsFunctionalTest` tests the inputs of the
container suites there.

**GSD detectors of plan:pre.** API coverage: ran on this plan, `detected: false`. Assumption delta: the phase query
answered `skipped: true, phase_unresolved`, because a quick task has no roadmap phase. Its detector, run on this plan,
fired only on words in plain prose. Schema gate: no path matches an ORM pattern. Security: the threat model below, ASVS
level 1, blocking on high.

<assumption_delta_decision>
Noun: the Testcontainers settings for colima. Decision: `no-change`. There is still one probe and one way to configure
it, and nothing becomes optional or configurable in the repository.
</assumption_delta_decision>

**Proven in planning**, in a scratch copy with exactly these patches. The checks marked "75d0e528" ran on that commit
after the second check of the plan. The others ran on 44f735e0 or b30e044b, and no later commit touches a file they
cover.

- 75d0e528: `scripts/ci/test-functional-test-inputs.sh` has 186 passed, 0 failed. Without patch L it has 2 failures.
- 75d0e528: with patches A, J and K alone exactly the two tests named in Task 1 fail. With all patches both classes pass.
- 75d0e528: `:build-logic:check`, `:doctor:check`, `doctor`, `spotlessCheck`, `checkUpstreamRecords`, `checkAdrs`,
  `checkToolingInventory` and `architectureTest` pass.
- 75d0e528: 19 of the 20 steps of `scripts/lint.sh` pass, the shell tests included. `claude-md` fails in a plain clone,
  because it finds no GSD installation there. This plan changes no source of `.claude/CLAUDE.md`.
- `scripts/test-doctor.sh`: 448 passed, 0 failed. With patch G alone 8 of them fail. `/bin/bash` 3.2 runs the
  new code of `scripts/doctor.sh` with both sockets of the profile `default`.
- The two runs of the probe pass with patch C. Without it they fail, with an empty cache and with an older entry.
- `:test-support:check` passes.
- The proof command of Task 2: the probe fails without a setting, and passes after its own printed command.
- Not run: `./gradlew build` and Qodana. The rows "engine stopped" and "no Java" of the table are read from the
  code and the shell cases, because planning did not stop the engine of this machine.
</planning_decisions>

<patches>
Every patch applies to 75d0e528. An empty context line stands without its leading space.

### Patch A: `TestSuitesFunctionalTest.kt`

```diff
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
index f6a90193..cad73247 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
@@ -8,6 +8,7 @@ import io.kotest.matchers.ints.shouldBeGreaterThan
 import io.kotest.matchers.shouldBe
 import io.kotest.matchers.string.shouldContain
 import io.kotest.matchers.string.shouldNotContain
+import java.io.File
 import java.nio.file.Files
 import java.nio.file.Path
 import javax.xml.parsers.DocumentBuilderFactory
@@ -19,8 +20,9 @@ import org.w3c.dom.Element

 /**
  * Proves that `courses.test-suites` gives a module three suites that `check` runs, under the configuration cache, and
- * that the JVM of every suite has native access for the classpath, so JDK 25 prints no restricted-method warning, and
- * that `check` runs detekt with type resolution on every compilation of the module.
+ * that the JVM of every suite has native access for the classpath, so JDK 25 prints no restricted-method warning, that
+ * the suites that start containers read the environment of their own run, and that `check` runs detekt with type
+ * resolution on every compilation of the module.
  */
 class TestSuitesFunctionalTest {
     @TempDir lateinit var projectDir: Path
@@ -178,6 +180,41 @@ class TestSuitesFunctionalTest {
         }
     }

+    @Test
+    fun `the container suites get the pinned Ryuk image and switch the Axon update checker off`() {
+        val fixture = GradleFixture.testSuites(projectDir)
+        val suites = listOf("componentTest", "integrationTest")
+        suites.forEach { suite ->
+            fixture.addTest(
+                suite,
+                "${suite.replaceFirstChar(Char::uppercase)}EnvironmentTest",
+                "the suite reads its variables",
+                """check("@sha256:" in System.getenv("$RYUK_IMAGE") && System.getenv("$NO_UPDATES") == "true")""",
+            )
+        }
+
+        val result = fixture.run(*suites.map { ":lib:$it" }.toTypedArray())
+
+        suites.forEach { suite -> outcome(result, ":lib:$suite") shouldBeIn PASSED }
+    }
+
+    @Test
+    fun `a container suite sees a variable exported after the configuration cache entry was stored`() {
+        val fixture = GradleFixture.testSuites(projectDir)
+        fixture.addTest(
+            "integrationTest",
+            "EnvironmentTest",
+            "the suite reads the environment of its own run",
+            """check("exported-later" in System.getenv("PATH"))""",
+        )
+        fixture.runAndFail(":lib:integrationTest")
+
+        val path = listOf(System.getenv("PATH"), projectDir.resolve("exported-later")).joinToString(File.pathSeparator)
+        val second = fixture.run(":lib:integrationTest", path = path)
+
+        withClue(second.output) { outcome(second, ":lib:integrationTest") shouldBeIn PASSED }
+    }
+
     @Test
     fun `the component and integration suites run on a single fork`() {
         val fixture = GradleFixture.testSuites(projectDir)
@@ -356,6 +393,8 @@ class TestSuitesFunctionalTest {
         val DETEKT_TASKS =
             listOf("Main", "Test", "TestFixtures", "ComponentTest", "IntegrationTest").map { ":lib:detekt$it" }
         val LIBRARIES = listOf("kotest-property", "kotest-assertions-core", "junit-jupiter")
+        const val RYUK_IMAGE = "TESTCONTAINERS_RYUK_CONTAINER_IMAGE"
+        const val NO_UPDATES = "AXONIQ_UPDATE_CHECKER_DISABLED"
         const val KOVER_REPORT = "lib/build/reports/kover/report.xml"

         /**
```

### Patch B: `courses.test-suites.gradle.kts` (governed)

```diff
diff --git a/build-logic/src/main/kotlin/courses.test-suites.gradle.kts b/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
index ccbd4bac..d5c4d07c 100644
--- a/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
@@ -62,8 +62,13 @@ fun Test.useContainerImages() {
             axonServerExternal.set(providers.gradleProperty("courses.axonserver.external"))
         },
     )
-    environment("AXONIQ_UPDATE_CHECKER_DISABLED", "true")
-    environment("TESTCONTAINERS_RYUK_CONTAINER_IMAGE", libs.versions.image.ryuk.get())
+    val ryukImage = libs.versions.image.ryuk
+    // UPSTREAM: UP-0040 a variable set at configuration time freezes the whole environment in the configuration cache,
+    // so these are set when the task starts, and a `DOCKER_HOST` exported since the last run counts.
+    doFirst {
+        environment("AXONIQ_UPDATE_CHECKER_DISABLED", "true")
+        environment("TESTCONTAINERS_RYUK_CONTAINER_IMAGE", ryukImage.get())
+    }
 }

 // The JVM Test Suite API is still marked @Incubating. It is the documented way to declare test levels (TEST-11), and a
```

### Patch C: `tooling/doctor/build.gradle.kts` (governed)

```diff
diff --git a/tooling/doctor/build.gradle.kts b/tooling/doctor/build.gradle.kts
index 878aed15..09992947 100644
--- a/tooling/doctor/build.gradle.kts
+++ b/tooling/doctor/build.gradle.kts
@@ -18,7 +18,10 @@ val testcontainersProbe =
         mainClass.set("io.github.aanbrn.courses.doctor.TestcontainersProbeKt")
         classpath = sourceSets.main.get().runtimeClasspath
         // The catalog pins the image (INFRA-09): the probe starts the same Ryuk reaper as the tests.
-        environment("TESTCONTAINERS_RYUK_CONTAINER_IMAGE", libs.versions.image.ryuk.get())
+        val ryukImage = libs.versions.image.ryuk
+        // UPSTREAM: UP-0040 a variable set at configuration time freezes the whole environment in the configuration
+        // cache, so this one is set when the task starts, and a `DOCKER_HOST` exported since the last run counts.
+        doFirst { environment("TESTCONTAINERS_RYUK_CONTAINER_IMAGE", ryukImage.get()) }
         // The result depends on the environment (Docker, user configuration), not on declared inputs, so it runs on
         // every build.
         outputs.upToDateWhen { false }
```

### Patch J: `build-logic/build.gradle.kts` (governed)

```diff
diff --git a/build-logic/build.gradle.kts b/build-logic/build.gradle.kts
index 3d65d5bc..41ac1217 100644
--- a/build-logic/build.gradle.kts
+++ b/build-logic/build.gradle.kts
@@ -319,6 +319,7 @@ tasks
             .files(
                 "../gradle/libs.versions.toml",
                 "../platform/build.gradle.kts",
+                "../tooling/doctor/build.gradle.kts",
                 "../governance/dependency-licences.json",
                 "../NOTICE",
                 "../.prettierrc.yaml",
```

### New file K: `TestcontainersProbeFunctionalTest.kt`, next to the one of patch A

```kotlin
// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import io.kotest.assertions.withClue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves with the real build script of `:doctor` what environment the task `testcontainersProbe` gives the probe. A
 * stand-in for the probe prints the variables, so the test needs no Docker engine.
 */
class TestcontainersProbeFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `the probe gets the pinned Ryuk image and the environment of its own run`() {
        val fixture = GradleFixture.standard(projectDir)
        fixture.copyFromRepo("tooling/doctor/build.gradle.kts")
        fixture.file(
            "tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt",
            """
            ${GradleFixture.HEADER}
            package io.github.aanbrn.courses.doctor

            /** Prints the variables that the task sets and inherits. */
            fun main() {
                println("ryuk=" + System.getenv("TESTCONTAINERS_RYUK_CONTAINER_IMAGE"))
                println("path=" + System.getenv("PATH"))
            }
            """
                .trimIndent() + "\n",
        )
        fixture.include(":tooling:doctor")

        val first = fixture.run(PROBE).output

        withClue(first) {
            first shouldContain Regex("ryuk=testcontainers/ryuk:.+@sha256:")
            first shouldNotContain "exported-later"
        }

        val path = listOf(System.getenv("PATH"), projectDir.resolve("exported-later")).joinToString(File.pathSeparator)
        val second = fixture.run(PROBE, path = path).output

        withClue(second) { second shouldContain "exported-later" }
    }

    private companion object {
        const val PROBE = ":tooling:doctor:testcontainersProbe"
    }
}
```

### Patch L: `scripts/ci/functional-test-inputs.sh` (governed)

```diff
diff --git a/scripts/ci/functional-test-inputs.sh b/scripts/ci/functional-test-inputs.sh
index 7783cef5..06aa32f2 100755
--- a/scripts/ci/functional-test-inputs.sh
+++ b/scripts/ci/functional-test-inputs.sh
@@ -39,8 +39,8 @@
 # checkout (a `tomllib.py`, say) off the import path. Fail-safe rule: a file that either parent lacks, TOML that does
 # not parse, a missing python3 and any other failure of the comparison count the file as a changed input. The
 # comparison prints nothing; a file that does not count is listed with the other changed files, plus one fixed line.
-# Deliberately not inputs: the root build.gradle.kts and the module build scripts (the fixtures never read them and
-# every other Gradle job configures them), documentation, and the other workflows.
+# Deliberately not inputs: the root build.gradle.kts and the module build scripts that no fixture copies (the fixtures
+# never read them and every other Gradle job configures them), documentation, and the other workflows.
 # Maintenance rule: a fixture that reads a new repository file declares it as a `functionalTest` input (the task needs
 # that to stay cacheable), and scripts/ci/test-functional-test-inputs.sh then fails until the file is listed here.
 #
@@ -86,6 +86,7 @@ INPUTS=(
   .qodana
   qodana.yaml
   platform/build.gradle.kts
+  tooling/doctor/build.gradle.kts
   governance/dependency-licences.json
   NOTICE
   .prettierrc.yaml
```

### Patch M: `docs/adr/0033-execution-of-the-build-logic-testkit-suite.md`

```diff
diff --git a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
index 6626afd0..e30f6c50 100644
--- a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
+++ b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
@@ -134,10 +134,10 @@ gives the reason:
   tools that `mise.toml` and `mise.lock` name, so a change of either file counts only when it changes more than the
   entries of the other tools. The script finds that out with the standard library's `tomllib` under `python3 -I`.

-The root build script, the module build scripts, the documentation and the other workflows are deliberately not inputs,
-because the fixtures never read them. The rule for a fixture that reads a new repository file is to declare the file as
-a `functionalTest` input, which Gradle needs anyway for the task to stay cacheable. After that,
-`scripts/ci/test-functional-test-inputs.sh` fails until the script lists the file.
+The root build script, the module build scripts that no fixture copies, the documentation and the other workflows are
+deliberately not inputs, because the fixtures never read them. The rule for a fixture that reads a new repository file
+is to declare the file as a `functionalTest` input, which Gradle needs anyway for the task to stay cacheable. After
+that, `scripts/ci/test-functional-test-inputs.sh` fails until the script lists the file.

 The decision fails safe in these cases:

@@ -629,3 +629,6 @@ logs only then.
   tests in the included mode were copied here from the code. On 2026-12-27, 2026-12-29 and 2026-12-30 a change of the
   code had to edit the copy, although nothing was decided about either. The code holds them now, and this record cites
   it.
+- Updated on 2026-12-31 (quick task 261231-iik): no decision changed. This record said that the fixtures never read a
+  module build script. They have copied the one of `:platform` all along, and now the test of the Testcontainers probe
+  copies the one of `:doctor`. The sentence is now about the scripts that no fixture copies.
```

### New file D: `docs/upstream/0040-gradle-configuration-cache-keeps-environment.md`

````markdown
---
id: "UP-0040"
product: "gradle"
product-version: "9.9.4"
status: "reported"
workaround: true
upstream: ["https://github.com/gradle/gradle/issues/30790"]
reported: "2024-10-04"
updated: "2026-12-31"
---

# UP-0040: A reused configuration cache entry gives a task the environment of an earlier run

## Symptom

A developer on colima runs `./gradlew doctor`, and the Testcontainers probe fails and prints the variables to export. The
developer exports them in the same terminal and runs the command again. The probe fails with the same message, because
it still sees the environment of the first run. The build prints `Reusing configuration cache.` and nothing else that
points to the cause.

It was observed on 2026-12-31 with Gradle 9.9.4 and the configuration cache on, as `gradle.properties` sets it. It hit
every task of this repository whose build script sets an environment variable: the probe (`testcontainersProbe`) and the
suites `componentTest` and `integrationTest`. A variable that is removed after the first run stays in the same way.

## Minimal reproduction

A build with `org.gradle.configuration-cache=true` in `gradle.properties` and this `build.gradle.kts`:

```kotlin
tasks.register<Exec>("show") {
    environment("OTHER", "any value")
    commandLine("printenv", "PROBE")
}
```

```sh
PROBE=first ./gradlew -q show
PROBE=second ./gradlew -q show
```

Both runs print `first`. Without the line `environment("OTHER", "any value")` the second run prints `second`.

## Root cause

A task keeps its environment in a map that Gradle fills at the first access, with a copy of the whole environment of
the current run
([`DefaultProcessForkOptions.java` at `v9.9.4`](https://github.com/gradle/gradle/blob/v9.9.4/platforms/core-runtime/process-services/src/main/java/org/gradle/process/internal/DefaultProcessForkOptions.java#L133-L138)).
A script that sets one variable makes that access while the build is configured, so the copy goes into the configuration
cache entry. Gradle does not record the copied variables as inputs of the entry, so a change of them does not
invalidate it. When no script touches the map, Gradle fills it when the task starts.

## Workaround

The scripts set their variables in `doFirst`, so the map is filled when the task starts. A comment on the issue proposes
the same.

- `tooling/doctor/build.gradle.kts`: the Ryuk image of the probe, carrying `UPSTREAM: UP-0040`.
- `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`: the variables of the `componentTest` and
  `integrationTest` suites, carrying `UPSTREAM: UP-0040`.

## Removal criteria

A Gradle release in which a reused configuration cache entry no longer keeps the inherited variables, named in the
release notes or in the issue.

## How to verify removal

Set the variables in both places outside `doFirst` again and run the tests that cover them:

```sh
./gradlew :build-logic:functionalTest --tests '*TestSuitesFunctionalTest.a container suite sees*' \
  --tests '*TestcontainersProbeFunctionalTest*'
```

They fail with the defect, and the defect is gone when they pass.

## Prior reports

The defect was already reported by someone else, so nothing was published for this record. All searches ran on
2026-12-31.

- **Web**, for `Gradle configuration cache Exec JavaExec Test task environment variables captured at configuration time`:
  a [thread of the Gradle forum](https://discuss.gradle.org/t/how-to-debug-configuration-cache-of-environment-variables/49527)
  that ends with a link to [gradle/gradle#30790](https://github.com/gradle/gradle/issues/30790). The issue describes the
  same defect for `Exec` and `JavaExec` tasks. It was opened on 2024-10-04, is open and carries the labels `a:bug` and
  `has:workaround`. A member of Gradle wrote on 2024-10-07 that it is in the backlog.
- **Issues** of `gradle/gradle` in every state, for `configuration cache environment stale Exec inherited environment`,
  `"environment" configuration cache JavaExec Test environment variables not updated reused`,
  `configuration cache forkOptions environment captured` and `"configuration cache" "environment variables" in:title`.
  Only the last query had hits. Besides #30790, one of the five is close:
  [#27560](https://github.com/gradle/gradle/issues/27560), closed as not planned, asks to store only the variables that a
  build reads, for security.
- **Pull requests** of `gradle/gradle` in every state, for `"configuration cache" environment Exec in:title,body` and
  `30790`: [#30856](https://github.com/gradle/gradle/pull/30856) and its successor
  [#30869](https://github.com/gradle/gradle/pull/30869) propose a fix. Both were closed without a merge, the second on
  2024-11-06.
- **Discussions**: `gradle/gradle` has none enabled. The forum was searched for
  `configuration cache environment variables Exec` and `configuration cache JavaExec environment stale`, without another
  report.
````

### Patch E: `TestcontainersProbe.kt` (governed)

```diff
diff --git a/tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt b/tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
index 504e83c7..7881b719 100644
--- a/tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
+++ b/tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
@@ -5,7 +5,7 @@ import kotlin.system.exitProcess
 import org.testcontainers.DockerClientFactory
 import org.testcontainers.utility.TestcontainersConfiguration

-/** The name of the check as `scripts/doctor.sh` prints it. */
+/** The name of the check in its output. */
 private const val CHECK = "testcontainers"

 /** The Testcontainers setting that disables the Ryuk reaper, read the way Testcontainers reads it. */
@@ -13,9 +13,11 @@ private const val RYUK_DISABLED_KEY = "ryuk.disabled"

 /**
  * Checks that Testcontainers reaches a Docker engine, through the Testcontainers library itself, so that the result is
- * the one every integration test gets. Prints one `ok` or `fail` line in the format of `scripts/doctor.sh` and exits
- * non-zero on failure. It starts nothing besides the Ryuk reaper that Testcontainers starts for any client, and changes
- * nothing.
+ * the one every integration test gets.
+ *
+ * On success it prints one `ok` line with the Docker host, the server version and the state of Ryuk. On a failure it
+ * prints one `fail` line with the reason, followed by an indented `fix:` line for each engine, and exits non-zero. It
+ * starts nothing besides the Ryuk reaper that Testcontainers starts for any client, and changes nothing.
  */
 fun main() {
     val exitCode =
@@ -42,13 +44,20 @@ private fun describeConnection(): String {
 private fun isRyukDisabled(): Boolean =
     TestcontainersConfiguration.getInstance().getEnvVarOrProperty(RYUK_DISABLED_KEY, "false").toBoolean()

+/**
+ * Describes the [failure] and says how to fix it on each engine.
+ *
+ * Testcontainers does not read the docker context, so on colima it needs two variables. `DOCKER_HOST` names the socket
+ * of colima on the host. `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE` names the same socket inside the virtual machine,
+ * because Ryuk mounts it from there. The Testcontainers documentation also starts colima with `--network-address` and
+ * sets `TESTCONTAINERS_HOST_OVERRIDE`. Neither is needed, because colima forwards the published ports to `localhost`.
+ */
 private fun describeFailure(failure: RuntimeException): String {
     val reason = failure.message?.lineSequence()?.firstOrNull { it.isNotBlank() }?.trim() ?: failure::class.simpleName
     return listOf(
             "fail  $CHECK: $reason",
-            "      fix: colima: set tc.host=unix:///var/run/docker.sock (or docker.host) in ~/.testcontainers.properties, " +
-                "or export DOCKER_HOST",
-            "      fix: colima, Ryuk cannot mount the socket: export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock",
+            "      fix: colima: colima start && export DOCKER_HOST=unix://\$HOME/.colima/default/docker.sock " +
+                "TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock",
             "      fix: Docker Desktop: start Docker Desktop; Testcontainers detects it automatically",
         )
         .joinToString("\n")
```

### Patch F: `scripts/doctor.sh` (governed)

```diff
diff --git a/scripts/doctor.sh b/scripts/doctor.sh
index eafc072c..14fd86b8 100755
--- a/scripts/doctor.sh
+++ b/scripts/doctor.sh
@@ -37,7 +37,8 @@ unset library

 CI_MODE=false
 JAVA_OK=false
-# Set by check_docker: whether the engine answered, the name of the docker context in use and the engine's server version.
+# Set by check_docker: whether the engine answered, the name of the docker context of the engine in use and the engine's
+# server version.
 DOCKER_OK=false
 DOCKER_CONTEXT=''
 DOCKER_SERVER_VERSION=''
@@ -210,15 +211,26 @@ check_docker() {
     fi
     return
   fi
-  local context version operating_system engine
+  local context via version operating_system engine
   context=$(docker context show 2>/dev/null || true)
+  via="context ${context:-unknown}"
+  # DOCKER_HOST overrides every context, and docker then shows `default`. The socket of colima still names its profile,
+  # whose context is `colima` for the profile `default` and `colima-<profile>` for any other. The profile `default` also
+  # has a socket directly in ~/.colima.
+  if [[ -n ${DOCKER_HOST:-} ]]; then
+    via=DOCKER_HOST
+    if [[ $DOCKER_HOST =~ ^unix://.*/\.colima/(([^/]+)/)?docker\.sock$ ]]; then
+      context=colima
+      if [[ ${BASH_REMATCH[2]:-default} != default ]]; then context=colima-${BASH_REMATCH[2]}; fi
+    fi
+  fi
   DOCKER_CONTEXT=$context
   if ! version=$(docker info --format '{{.ServerVersion}}' 2>/dev/null) || [[ -z $version ]]; then
     case $context in
-    colima*) report fail docker "the engine of context ${context} does not answer" "colima start" ;;
-    desktop*) report fail docker "the engine of context ${context} does not answer" "start Docker Desktop" ;;
+    colima*) report fail docker "the engine of ${via} does not answer" "colima start" ;;
+    desktop*) report fail docker "the engine of ${via} does not answer" "start Docker Desktop" ;;
     *)
-      report fail docker "no engine answers in context '${context:-unknown}'" \
+      report fail docker "no engine answers through ${via}" \
         "colima start (colima), or start Docker Desktop; list the contexts with: docker context ls"
       ;;
     esac
@@ -232,7 +244,7 @@ check_docker() {
   esac
   DOCKER_OK=true
   DOCKER_SERVER_VERSION=$version
-  report ok docker "$engine reachable through context ${context:-unknown}, server $version"
+  report ok docker "$engine reachable through $via, server $version"
 }

 # The lowest Docker engine that exports the Paketo noble run image on the containerd image store (docs/tooling.md,
@@ -331,9 +343,9 @@ check_colima() {
   fi
 }

-# testcontainers-config: how Testcontainers finds the engine and whether its Ryuk reaper runs. Only key names and the
-# scheme of DOCKER_HOST are printed, never the values of the properties file. Real connectivity is the testcontainers
-# check of ./gradlew doctor.
+# testcontainers-config: what is set for Testcontainers and whether its Ryuk reaper runs. Only key names and the scheme
+# of DOCKER_HOST are printed, never the values of the properties file. Whether Testcontainers reaches the engine with
+# these settings, and what to set when it does not, is the testcontainers check of ./gradlew doctor.
 check_testcontainers_config() {
   local properties=${HOME:-}/.testcontainers.properties host_state keys='' keys_state ryuk_disabled=false
   if [[ -n ${DOCKER_HOST:-} ]]; then
@@ -359,10 +371,6 @@ check_testcontainers_config() {
   if [[ $ryuk_disabled == true ]]; then
     report warn testcontainers-config "Ryuk is disabled, so containers of a crashed test run are never removed" \
       "unset TESTCONTAINERS_RYUK_DISABLED and remove ryuk.disabled from ~/.testcontainers.properties"
-  elif [[ $DOCKER_CONTEXT == colima* && -z ${DOCKER_HOST:-} && -z $keys ]]; then
-    report warn testcontainers-config "colima: no DOCKER_HOST, tc.host or docker.host, so Testcontainers cannot find the engine" \
-      "add the line tc.host=unix:///var/run/docker.sock to ~/.testcontainers.properties" \
-      "or export DOCKER_HOST=unix://\$HOME/.colima/default/docker.sock and TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock"
   else
     report ok testcontainers-config "$host_state, $keys_state, Ryuk enabled"
   fi
```

### Patch G: `scripts/test-doctor.sh`

```diff
diff --git a/scripts/test-doctor.sh b/scripts/test-doctor.sh
index f57d5159..3f4f5fa7 100755
--- a/scripts/test-doctor.sh
+++ b/scripts/test-doctor.sh
@@ -1068,12 +1068,43 @@ fresh
 rm "$ENV/home/.testcontainers.properties"
 run_doctor "$ENV"
 assert_code "colima without a Testcontainers host" 0
-assert_out "colima without a Testcontainers host" "^warn  testcontainers-config: .*no DOCKER_HOST"
+assert_out "colima without a Testcontainers host" \
+  "^ok  testcontainers-config: DOCKER_HOST unset, no tc\\.host or docker\\.host, Ryuk enabled"
+
+# With DOCKER_HOST set, docker shows the context `default`, and doctor recognises colima by its socket. The colima
+# profile `default` has two sockets.
+for socket in default/docker.sock docker.sock; do
+  fresh
+  echo default >"$ENV/docker-context"
+  EXTRA_ENV="DOCKER_HOST=unix:///Users/someone/.colima/$socket"
+  run_doctor "$ENV"
+  assert_out "DOCKER_HOST on .colima/$socket" \
+    "^ok  testcontainers-config: DOCKER_HOST set \\(unix\\), tc\\.host set, Ryuk enabled"
+  assert_out "DOCKER_HOST on .colima/$socket" "^ok  docker: colima reachable through DOCKER_HOST, server 29\\.0\\.0"
+  assert_out "DOCKER_HOST on .colima/$socket" "^ok  colima: network\\.dns lists 2 servers"
+done

 fresh
+echo default >"$ENV/docker-context"
+mv "$ENV/home/.colima/default" "$ENV/home/.colima/work"
+EXTRA_ENV="DOCKER_HOST=unix:///Users/someone/.colima/work/docker.sock"
+run_doctor "$ENV"
+assert_out "DOCKER_HOST of another colima profile" "^ok  colima: network\\.dns lists 2 servers"
+
+fresh
+echo default >"$ENV/docker-context"
+EXTRA_ENV="DOCKER_HOST=unix:///run/user/1000/docker.sock"
+run_doctor "$ENV"
+assert_out "DOCKER_HOST of another engine" "^ok  docker: engine reachable through DOCKER_HOST, server 29\\.0\\.0"
+assert_out "DOCKER_HOST of another engine" "^skip  colima: the engine is not colima"
+
+fresh
+echo default >"$ENV/docker-context"
+: >"$ENV/docker-down"
 EXTRA_ENV="DOCKER_HOST=unix:///Users/someone/.colima/default/docker.sock"
 run_doctor "$ENV"
-assert_out "DOCKER_HOST set" "^ok  testcontainers-config: DOCKER_HOST set \\(unix\\), tc\\.host set, Ryuk enabled"
+assert_out "DOCKER_HOST of a stopped colima" "^fail  docker: the engine of DOCKER_HOST does not answer"
+assert_out "DOCKER_HOST of a stopped colima" "^      fix: colima start"

 # --- the Claude Code version -----------------------------------------------------------------------

```

### Patch H: `docs/tooling.md`

```diff
diff --git a/docs/tooling.md b/docs/tooling.md
index 28a46436..80c5cbde 100644
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -214,29 +214,18 @@ warning is only shown.
 ## Docker engine and Testcontainers

 Any Docker-compatible engine works, because the tests, the compose stack, the buildpack builds and the local Qodana run
-need only a reachable Docker API. colima is the engine this repository was verified on. Docker Desktop is supported
-through the automatic detection of Testcontainers; that half is documented here but not verified, because no Docker
-Desktop is available on the author's machine.
-
-- colima, the verified setup:
-  - `~/.testcontainers.properties` holds `tc.host=unix:///var/run/docker.sock`. Testcontainers has no docker-context
-    discovery, so it gets the colima daemon explicitly. The `/var/run` path is the daemon socket inside the VM, so Ryuk
-    can mount it. `scripts/doctor.sh` reports the `tc.host` and `docker.host` keys by name and never their values.
-  - `network.dns` in the colima configuration lists at least one resolver (`colima start --dns <address>`), because a
-    profile without explicit resolvers once stalled Go DNS lookups in containers for about 10 s each and broke the
-    buildpack downloads; a clean profile did not reproduce it ([UP-0011](upstream/0011-colima-aaaa-dns.md)).
-  - Either image store works. The classic store (`docker.features.containerd-snapshotter: false`) is the one this
-    repository was verified on. The containerd store needs Docker Engine 29.9.0 or newer, because older engines cannot
-    export the Paketo noble run image
-    ([UP-0012](upstream/0012-docker-containerd-platform-export.md)). `doctor` reports which store is active and warns
-    when the containerd store runs on an engine older than 29.9.0 or on a version it cannot compare.
-- colima, the documented Testcontainers alternative: start colima with `--network-address`, export `DOCKER_HOST` with the
-  colima socket (`unix://$HOME/.colima/default/docker.sock`), `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`
-  and `TESTCONTAINERS_HOST_OVERRIDE` with the address from `colima ls -j`.
-- Docker Desktop needs no setting: Testcontainers finds its socket by itself.
-- Ryuk, the reaper that removes the containers of a crashed test run, stays enabled. Its image is pinned in the version
-  catalog (`image-ryuk`) and reaches Testcontainers through `TESTCONTAINERS_RYUK_CONTAINER_IMAGE`, in the test suites and
-  in the `doctor` probe alike. `doctor` warns when Ryuk is disabled.
+need only a reachable Docker API. colima is the engine this repository was verified on. Docker Desktop is documented here
+but not verified, because no Docker Desktop is available on the author's machine.
+
+- **Testcontainers** finds Docker Desktop by itself. On colima it needs environment variables. Start colima and run
+  `./gradlew doctor`: when Testcontainers does not reach the engine, the output holds the command that sets them. Put
+  its `export` part into your shell profile, so that every new terminal has them.
+- **DNS of colima.** Its configuration needs at least one resolver under `network.dns`
+  ([UP-0011](upstream/0011-colima-aaaa-dns.md)). `scripts/doctor.sh` warns when there is none and prints the command that
+  adds one.
+- **Image store.** Either image store of the engine works. The containerd store needs Docker Engine 29.9.0 or newer
+  ([UP-0012](upstream/0012-docker-containerd-platform-export.md)).
+- **Ryuk**, the reaper that removes the containers of a crashed test run, stays enabled.

 ## Environment check (doctor)

```

### Patch I: the todo, after its move to `completed/`

```diff
--- a/.planning/todos/completed/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md
+++ b/.planning/todos/completed/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md
@@ -7,6 +7,8 @@
   - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
   - scripts/doctor.sh
   - docs/tooling.md
+completed: 2026-12-31
+status: completed
 ---

 ## Problem
@@ -35,3 +37,21 @@
 Decide first which place it is. ADR-0034 owns what `doctor` diagnoses, and the page explains the setup to people. Do it
 after the trim of `docs/tooling.md`, which may move that part of the page. Proof: `./gradlew :doctor:check`,
 `bash scripts/test-doctor.sh`, `mise x -- scripts/lint.sh` and Qodana.
+
+## Outcome
+
+Closed in quick task 261231-iik on 2026-12-31.
+
+- The probe owns the settings, because its message is the only text that a developer sees in every way of starting the
+  check: `scripts/doctor.sh`, `./gradlew doctor` and `./gradlew :doctor:testcontainersProbe`. The tooling page names the
+  command, and the `testcontainers-config` check of the script says only what is set. The KDoc of the probe describes its
+  output by itself.
+- The settings were wrong, which this todo did not know. `tc.host=unix:///var/run/docker.sock` works only where a link
+  leads from that path to the socket of colima, and colima does not create one. Without the link the setting changes
+  nothing, and with a link that something else created Testcontainers needs no setting. The probe now prints the two
+  variables that work without a link. `--network-address` and `TESTCONTAINERS_HOST_OVERRIDE` are not needed.
+- The printed variables had no effect in the next run, because Gradle reused the environment of the first one. UP-0040
+  records the defect of Gradle, and the probe and the container suites work around it.
+- With `DOCKER_HOST` set, `scripts/doctor.sh` took colima for another engine and skipped its DNS check. It now
+  recognises colima by its socket, and says that it reached the engine through `DOCKER_HOST`.
+- The tooling page no longer retells UP-0011 and UP-0012.
```

### Script P: `proof.sh`, never committed

It hides `/var/run/docker.sock` from the probe with the macOS sandbox and points `user.home` at an empty directory, so
the probe sees a machine that has only colima. It changes no setting and no engine.

```bash
#!/usr/bin/env bash
# Proves that the command which the probe prints fixes a machine without a link at /var/run/docker.sock.
# Usage: proof.sh <repository root> <empty scratch directory>. macOS with a running colima.
set -euo pipefail
cd "$1"
home=$2
started=$(mise x -- ./gradlew :doctor:testcontainersProbe --info --console=plain 2>&1 |
  grep -E '^Starting process .*TestcontainersProbeKt')
classpath=$(sed -E 's/.* -cp ([^ ]+) .*/\1/' <<<"$started")
TESTCONTAINERS_RYUK_CONTAINER_IMAGE=$(sed -n 's/^image-ryuk = "\(.*\)"$/\1/p' gradle/libs.versions.toml)
export TESTCONTAINERS_RYUK_CONTAINER_IMAGE
unset DOCKER_HOST TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE
hide='(version 1)(allow default)(deny file-read* (literal "/private/var/run/docker.sock") (literal "/var/run/docker.sock"))'
probe() {
  sandbox-exec -p "$hide" mise x -- java "-Duser.home=$home" -cp "$classpath" \
    io.github.aanbrn.courses.doctor.TestcontainersProbeKt 2>/dev/null
}
before=$(probe) && { echo "the probe passed without a setting"; exit 1; }
printf '%s\n' "$before"
fix=$(sed -n 's/^      fix: colima: colima start && //p' <<<"$before")
[[ $fix == export\ * ]] || { echo "no export in the fix"; exit 1; }
eval "$fix"
probe
```
</patches>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: A variable exported after a failed run reaches the probe and the container suites</name>
  <files>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestcontainersProbeFunctionalTest.kt, build-logic/build.gradle.kts, build-logic/src/main/kotlin/courses.test-suites.gradle.kts, tooling/doctor/build.gradle.kts, docs/upstream/0040-gradle-configuration-cache-keeps-environment.md, scripts/ci/functional-test-inputs.sh, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md</files>
  <precondition>`git merge-base --is-ancestor 75d0e528 HEAD` succeeds, `docker info` succeeds, and `git ls-files docs/upstream` lists no record 0040.</precondition>
  <read_first>
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
    - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
    - docs/upstream/0012-docker-containerd-platform-export.md, for the form of a record
  </read_first>
  <behavior>
    - The componentTest and integrationTest suites read the pinned Ryuk image and the switched-off update checker
    - The probe reads the pinned Ryuk image, and a PATH entry that was added after the cache entry was stored
    - An integrationTest suite that failed for a missing PATH entry passes in the next build that has the entry
  </behavior>
  <action>
1. Apply patches A and J, and create file K. Patch J is governed, so use the Edit tool. Run
   `mise x -- ./gradlew :build-logic:functionalTest --tests '*TestSuitesFunctionalTest*' --tests '*TestcontainersProbeFunctionalTest*' --console=plain`
   and see that only two tests fail: the one on the exported variable and the one of the probe.
2. Apply patches B and C with the Edit tool, because both files are governed. The variables move into `doFirst`, so
   Gradle takes the environment when the task starts.
3. Create file D. When 0040 is taken by then, use the next free number in the file name, the record and both markers.
4. Apply patch L with the Edit tool (governed), and patch M. Set `date` of ADR-0033 and the date in its note to the day
   of the run.
5. Run the verify commands one Gradle build at a time, with a tool timeout of 1800000 ms.
6. Commit as `fix(build): give the probe and the container suites the environment of their own run`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line. It runs the three new tests</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew :doctor:check doctor checkUpstreamRecords checkAdrs architectureTest spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or no line that starts with "ok  testcontainers:". checkUpstreamRecords fails when a marker or its record is missing</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>bash scripts/ci/test-functional-test-inputs.sh</automated>
    <fails_when>non-zero exit, or a last line that does not say "0 failed". The two cases of the drift guard fail when the list misses the script of the probe</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>one=$(TESTCONTAINERS_RYUK_DISABLED=true mise x -- ./gradlew :doctor:testcontainersProbe --console=plain) && two=$(mise x -- ./gradlew :doctor:testcontainersProbe --console=plain) && printf '%s\n' "$one" "$two" && grep -qE '^ok  testcontainers: .*, ryuk disabled$' <<<"$one" && grep -qE '^ok  testcontainers: .*, ryuk enabled$' <<<"$two" && grep -qF 'Reusing configuration cache.' <<<"$two"</automated>
    <fails_when>non-zero exit: the first run does not say "ryuk disabled", the second does not say "ryuk enabled", or the second lacks "Reusing configuration cache.", so the probe saw the environment of another run or the check proved nothing. When only that last line is missing, Gradle stopped the reuse by itself: run the pair again</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The three new tests pass, two of them were seen to fail before patches B and C, the two runs of the probe each show their own environment, and one commit holds the eight files.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The probe alone says how to set up colima, and its command works</name>
  <files>tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt, scripts/doctor.sh, scripts/test-doctor.sh, docs/tooling.md</files>
  <precondition>The host runs macOS with colima started on the profile `default`, because the proof script needs both.</precondition>
  <read_first>
    - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
    - scripts/doctor.sh, the functions check_docker, check_colima and check_testcontainers_config
    - scripts/test-doctor.sh, the section "Testcontainers settings"
    - docs/tooling.md, the section "Docker engine and Testcontainers"
  </read_first>
  <behavior>
    - colima without a setting: the script reports `ok  testcontainers-config: DOCKER_HOST unset, no tc.host or docker.host, Ryuk enabled`
    - DOCKER_HOST on either socket of the colima profile `default`, or on the one of the profile `work`: the script reports `ok  docker: colima reachable through DOCKER_HOST` and checks the DNS of that profile
    - DOCKER_HOST on another engine: the DNS check of colima is skipped. DOCKER_HOST on a stopped colima: the script says so and prints `fix: colima start`
    - Probe without a setting: it fails and prints the export command. After that command it passes
  </behavior>
  <action>
1. Apply patch G and run `bash scripts/test-doctor.sh`. Exactly 8 assertions fail, all in the cases that the
   patch changes or adds.
2. Apply patch F with the Edit tool (governed). The script no longer judges whether Testcontainers finds the engine, and
   it recognises colima by the socket in `DOCKER_HOST` and says that it used this variable.
3. Apply patch E with the Edit tool (governed).
4. Apply patch H. Keep the heading, because step 4 of Getting started links to it.
5. The proof command of the verify block takes script P out of this plan, runs it in a temporary directory and deletes
   that directory. Run it as it stands, in one shell call, and commit no copy of the script.
6. Run the verify commands. `scripts/test-doctor.sh` takes about three minutes.
7. Commit as `fix(doctor): print Testcontainers settings that work on colima, in the probe alone`.
  </action>
  <verify>
    <automated>bash scripts/test-doctor.sh</automated>
    <fails_when>non-zero exit, or a last line that does not say "0 failed"</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>D=$(mktemp -d) && mkdir "$D/home" && sed -n '/^### Script P/,/^```$/p' .planning/quick/261231-iik-colima-settings-of-testcontainers-have-o/261231-iik-PLAN.md | sed -e '1,/^```bash$/d' -e '$d' >"$D/proof.sh" && test -s "$D/proof.sh" && bash "$D/proof.sh" "$PWD" "$D/home"; RC=$?; rm -rf "$D"; test "$RC" -eq 0</automated>
    <fails_when>non-zero exit: the plan is not in this checkout, or the probe passed without a setting, printed no export command, or still failed after it. The last line starts with "ok  testcontainers: unix://"</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew :doctor:check doctor checkToolingInventory architectureTest spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>scripts/doctor.sh</automated>
    <fails_when>no "testcontainers-config" line or no "ok  testcontainers:" line. A failure of another check is a finding about the machine: report it</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The printed command turns the failing probe into a passing one, all shell cases pass, the page names the command instead of the settings, and one commit holds the four files.</done>
</task>

<task type="auto">
  <name>Task 3: Run the gates over the whole change and close the todo</name>
  <files>.planning/todos/pending/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md, .planning/todos/completed/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md</files>
  <action>
1. Run the regression-gate build, because a convention plugin changed. Then run `mise x -- scripts/qodana.sh` once on the
   last code commit, as section 3 of `verify-before-commit` says. Fix a finding at its cause and run both again.
2. Move the todo with `git mv` from `pending/` to `completed/` and apply patch I. Put the day of the run into both dates.
3. Commit as `docs(todos): close the todo on the colima settings of Testcontainers`, then run the lint.
4. Leave `.planning/STATE.md` to the orchestrator.
  </action>
  <verify>
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/qodana.sh</automated>
    <fails_when>non-zero exit: 255 means findings, any other status means that no analysis ran</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/lint.sh</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The build, Qodana with zero problems and the lint passed on the committed content, and the todo stands in `completed/` with its outcome.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| output of the probe to the shell of a developer | the developer copies the printed command into a terminal and a shell profile |
| change to the doctor gate | the required CI job Doctor trusts what `scripts/doctor.sh` and `tooling/doctor` check |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-iik-01 | Tampering | the printed fix command | medium | mitigate | It is a constant in the probe and holds no text from the failure, the environment or the engine. The proof script runs exactly this text |
| T-iik-02 | Information Disclosure | `scripts/doctor.sh`, which now reads the path in `DOCKER_HOST` | low | mitigate | It prints the name of the variable and its scheme, never the path. Only the DNS check names the profile, in the path of a configuration that it cannot read |
| T-iik-03 | Tampering | the removed warning of `testcontainers-config` | medium | mitigate | The probe still fails, with a non-zero exit, when Testcontainers does not reach the engine, and the script reports that failure |
| T-iik-04 | Elevation of Privilege | edits of six governed files | medium | mitigate | Edit tool only, so the hooks of ADR-0015 ask the author, and the pull request needs the label |
| T-iik-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no dependency |
</threat_model>

<verification>
- Every verify command passes on exactly the content that is committed, and Qodana exits 0 on the last code commit.
- The proof script shows the failure, the printed command and the pass.
- `git status --porcelain` is empty after the last commit, except for the planning files of this task.
</verification>

<success_criteria>
- One place holds the Testcontainers settings for colima, and they work from the terminal at the first try.
- `scripts/doctor.sh` and `docs/tooling.md` name the probe's command or say only what they found.
- The KDoc of the probe describes its output by itself.
- The todo is closed.
</success_criteria>

<output>
Create `.planning/quick/261231-iik-colima-settings-of-testcontainers-have-o/261231-iik-SUMMARY.md` when done, with the
Verification list of the `verify-before-commit` skill, the output of the proof script with the home folder replaced by
`HOME`, the governed files that were touched and any prompt that was declined.
</output>
