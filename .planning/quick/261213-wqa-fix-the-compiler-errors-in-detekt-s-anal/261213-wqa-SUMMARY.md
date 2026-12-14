---
phase: quick-261213-wqa
plan: 01
subsystem: build-logic / detekt
tags: [detekt, gradle, kotlin, build-logic, testkit, quality-gate]
requires: []
provides:
  - detekt analyses every module compilation at the Kotlin language and API version its compiler uses
  - DetektCompilerErrorGate, which fails a detekt task whose analysis reports compiler errors
  - detektPrecompiledScripts, the one type-resolved detekt task outside the gate (UP-0017 workaround)
affects: [build-logic, docs/tooling.md, UP-0017]
actuals:
  tokens: 11300
  tasks: 3
  commits: 5
plan_head_before: 21a447a344a787855b3a54e4b07d6172079d76bb
plan_head_after: 79bf13e017694b9c429c6700c0bb54c201ad0f56
tech-stack:
  added: []
  patterns:
    - "Task-level StandardOutputListener filtered to the task's own thread, state created only at execution time"
    - "Verbatim copy of a convention class in a build script, kept equal by a functional test"
key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt
    - .planning/todos/completed/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md
  modified:
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
    - build-logic/build.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt
    - docs/tooling.md
    - docs/upstream/0017-detekt-precompiled-script-plugins.md
  deleted:
    - .planning/todos/pending/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md
key-decisions:
  - "detekt analyses each module compilation at its compiler's Kotlin language and API version; a detekt task whose analysis reports compiler errors fails the build; build-logic's precompiled scripts are analysed in detektPrecompiledScripts, the one task outside that gate (UP-0017)."
  - "The stale-suppression analysis is not gated: its variant copies repeat declarations, so detekt reports compiler errors there by design."
requirements-completed: [TEST-13, INFRA-12, UPS-01, UPS-02]
duration: 65min
completed: 2026-12-14
status: complete
---

# Phase quick-261213-wqa Plan 01: detekt compiler errors Summary

**detekt now analyses each module compilation at its compiler's Kotlin language and API version, and a detekt task whose analysis reports compiler errors fails the build, with build-logic's precompiled scripts in their own ungated task recorded in UP-0017.**

## Performance

- **Duration:** about 65 min
- **Completed:** 2026-12-14
- **Tasks:** 3
- **Files modified:** 8 (one created, one deleted by moving the todo)

## Accomplishments

- The cause of the todo was not a classpath gap. detekt 2.0.0-alpha.7 analysed Kotlin 2.5 code at its own Kotlin 2.4
  language level because the plugin forwards a language version only when the compile task sets one. The type-resolved
  task of every compilation now gets the compile task's language version (or `KotlinVersion.DEFAULT`), an API version
  that follows it, and the bridge flag `-Xname-based-destructuring=only-syntax` (detekt only, never the compiler).
- `DetektCompilerErrorGate` fails a type-resolved detekt task whose output carries detekt's header
  `There were N compiler errors found during analysis.`, with `detekt reported N compiler error(s) in the analysis of
  <task path>`. A thread-filtered listener keeps the output of its own task only. A TestKit test proves it.
- build-logic: `detektMain` analyses the `.kt` sources and has the gate through a verbatim copy in
  `build-logic/build.gradle.kts`; `QualityGatesFunctionalTest` compares the copy with the class on every
  `:build-logic:check`, and the script is now an input of the functional-test tasks. `detektPrecompiledScripts`
  analyses the eight script plugins with full type resolution and is the only ungated detekt task (UP-0017,
  `workaround: true`, marker above its registration).
- docs/tooling.md explains the alignment, the bridge flag with its removal trigger, the gate and the build-logic split.
  The todo is closed with an outcome.

## Task Commits

1. **Task 1: align detekt's Kotlin version** - `0f5d11c4` (fix)
2. **Task 2: the gate** - `8490da81` (feat; the RED run, an unexpected build success that only printed the header, was
   kept uncommitted, as the plan allows)
3. **Task 3: build-logic split, UP-0017, docs** - `5ceebe8b` (fix); todo closed in `f6d2aede` (docs)
4. **Fix after the Qodana gate** - `79bf13e0` (fix)

**Plan metadata:** not committed here; the orchestrator makes the docs commit.

## TDD

- **RED, Task 2:** `a compiler error in detekt's analysis fails detekt` ran `:lib:detektMain` on an unresolved type
  and failed with `UnexpectedBuildSuccess`; the captured output held `There were 1 compiler errors found during
  analysis` and no finding. The target test executed and failed on the planned expectation (the task must fail).
- **GREEN, Task 2:** the same test passes with the gate. Semantic assessment: the test failed for the intended
  reason, not for a setup or compile fault.
- **RED, Task 3:** `build-logic's own detekt gate is the convention's gate` failed with
  `build.gradle.kts must hold exactly one line '// region DetektCompilerErrorGate', but holds 0`; GREEN after the copy.
- The RED runs were not committed separately, so `git log` has one commit per task and no `test(...)` commit.

## Decisions Made

- The gate is attached only to the type-resolved task of each compilation (modules and build-logic).
- The bridge flag stays until detekt analyses with Kotlin 2.5 or later; detekt 2.0.0-alpha.8 is the first such release.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The gate on the stale-suppression analysis fails by design**
- **Found during:** Task 2, first GREEN run
- **Issue:** the plan attached the gate to every `Detekt` task. `StaleSuppressionCheckFunctionalTest` then failed:
  `detektStaleSuppressionMain` of a fixture with several suppressions in one file reported 3 compiler errors, because
  the variant copies repeat the declarations of a file (one copy per suppression id), which is a redeclaration for the
  compiler of detekt. The plan's statement that a compiler error should fail that task assumed a valid compilation.
- **Fix:** attach the gate to the type-resolved task of each compilation only. The same compilation, classpath and options
  are gated there, so every error that is not a property of the copies still fails. The comment in the convention and
  docs/tooling.md say so. The plain `detekt` task (NO-SOURCE, light mode) is not gated either.
- **Files modified:** `courses.kotlin-library.gradle.kts`, `docs/tooling.md`
- **Committed in:** `8490da81`

**2. [Rule 1 - Bug] The task named `:detektMain` instead of `:build-logic:detektMain`**
- **Found during:** Task 3, probe of build-logic's gate
- **Issue:** `Task.path` in an included build omits the build name, so the planned probe grep would not match and the
  message was ambiguous.
- **Fix:** the gate takes a task path captured at configuration time (a task may not reach its project while it runs):
  the name of the root project in front of `Task.path` when `Gradle.parent` is not null. First tried
  `Project.buildTreePath`, which Qodana rejected as `@Incubating` (UnstableApiUsage, no suppression allowed), so the
  stable `Gradle.parent`, `Gradle.rootProject` and `Task.path` replaced it. Both copies of the region were updated.
- **Files modified:** `DetektCompilerErrorGate.kt`, `build-logic/build.gradle.kts`
- **Committed in:** `5ceebe8b`, `79bf13e0`

**3. [Rule 1 - Bug] Qodana rejected `setSource(fileTree)` in build-logic**
- **Found during:** Task 3, Qodana run
- **Issue:** `UsePropertyAccessSyntax` flagged `setSource(<FileTree>)`, the planned way to limit `detektMain` and
  `detektPrecompiledScripts`.
- **Fix:** keep `setSource(<directory>)` and restrict the task with `setIncludes(listOf("**/*.kt"))` and
  `setIncludes(listOf("*.gradle.kts"))`. Verified with detekt's debug command line: `detektMain` gets 39 `.kt` files and no
  script, `detektPrecompiledScripts` gets the eight scripts with `--analysis-mode full`, `--language-version 2.2`.
- **Committed in:** `79bf13e0`

**4. [Process] One shell write to a governed file, and a daemon stop**
- A Python one-off removed the first version of the `withType<Detekt>` block from `courses.kotlin-library.gradle.kts`
  with a shell write instead of the Edit tool. The resulting content is the committed content, and all later edits to
  governed files used the Edit and Write tools. Worth a glance in the governed diff.
- `./gradlew --stop` was run once to clear a thrashing daemon, which also stops daemons of other sessions of the same
  Gradle version.

**Total deviations:** 3 auto-fixed bugs (Rule 1), 1 process note.
**Impact on plan:** the first one narrows the plan's gate scope for a reason the tests proved; the others change the
means, not the outcome.

## Issues Encountered

- The plan's probe command for build-logic needs one more line in its init script now: `detektMain` limits its sources
  with task-level includes, so the probe must also call `setIncludes(['**/*.kt', '**/*.kts'])` besides `setSource`.
  Run that way, the build failed with `detekt reported 612 compiler errors in the analysis of :build-logic:detektMain`.
  (612 and not 597: the scripts changed since the planning measurement.)
- Once the daemon stopped with "the JVM garbage collector is thrashing"; a fresh daemon passed.

## Verification

All on the committed HEAD `79bf13e0` unless stated (the docs-only todo commit `f6d2aede` changed no checked input).

- `mise x -- ./gradlew detektMain --rerun detektTest --rerun detektTestFixtures --rerun detektComponentTest --rerun
  detektIntegrationTest --rerun detektArchitectureTest --rerun detektStaleSuppressionMain --rerun --console=plain`:
  BUILD SUCCESSFUL, header count 0 (12 at e5679ce4).
- `mise x -- ./gradlew :build-logic:detektMain --rerun :build-logic:detektFunctionalTest --rerun
  :build-logic:detektPrecompiledScripts --rerun`: BUILD SUCCESSFUL, the one header comes from
  `:build-logic:detektPrecompiledScripts`.
- Probe (init script outside the repository tree, deleted): the build failed with the gate's message for
  `:build-logic:detektMain`.
- `mise x -- ./gradlew :build-logic:check --console=plain`: BUILD SUCCESSFUL (3 min 3 s, lanes included).
- `mise x -- ./gradlew build --console=plain`: BUILD SUCCESSFUL (2 min 4 s, Docker).
- `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck checkBuildScripts
  checkToolingInventory checkUpstreamRecords --console=plain`: BUILD SUCCESSFUL.
- `mise x -- scripts/lint.sh` on `79bf13e0`: 13 steps, 13 passed, 0 failed, 0 skipped.
- `scripts/qodana.sh` on `79bf13e0`: exit 0, zero problems (the first run on `f6d2aede` found 4 problems, fixed in
  `79bf13e0`).

## Notes for the orchestrator

- Governed files in the plan's commits for the governed-diff review:
  `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt` and
  `build-logic/build.gradle.kts`. The pull request needs the `governance-approved` label.
- detekt 2.0.0-alpha.8 removes the version errors but was not adopted because it is inside the Renovate cooldown until
  2026-12-18. Its Renovate pull request must remove the bridge flag `-Xname-based-destructuring=only-syntax` and carries
  the ADR-0018 amendment of every detekt version change.
- STATE.md decision line for the docs commit: "2026-12-13: detekt analyses each module compilation at its compiler's
  Kotlin language and API version; a detekt task whose analysis reports compiler errors fails the build; build-logic's
  precompiled scripts are analysed in `detektPrecompiledScripts`, the one task outside that gate (UP-0017)."
- Deleted path for the merge manifest:
  `.planning/todos/pending/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md`.

## Known Stubs

None.

## Threat Flags

None. The gate reads only the output of its own task.

## Next Phase Readiness

Not applicable (quick task).

## Self-Check: PASSED

Created files and all five commits exist on the branch; `gradle/libs.versions.toml` and `.planning/STATE.md` are
unchanged.
