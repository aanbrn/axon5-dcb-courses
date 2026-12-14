---
phase: quick-261213-wqa
verified: 2026-12-14T00:30:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - .planning/quick/261213-wqa-fix-the-compiler-errors-in-detekt-s-anal/261213-wqa-PLAN.md
  - .planning/quick/261213-wqa-fix-the-compiler-errors-in-detekt-s-anal/261213-wqa-SUMMARY.md
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt
  - docs/tooling.md
  - docs/upstream/0017-detekt-precompiled-script-plugins.md
covered_digest: "v4:sha256:28a3e3f3ce79d05346a6f7cf4de834483029bf89b5c44cd24fd416440f4e22ba"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261213-wqa: Verification Report

**Goal:** Fix the compiler errors detekt reports in the analysis of the contracts-kernel test sources (and the same
message elsewhere) in build-logic without suppressions, make the build fail when detekt reports compiler errors during
analysis, and close the todo with an outcome.
**Verified:** 2026-12-14, HEAD a8f4f929 (base e5679ce4)
**Status:** passed
**Re-verification:** No, initial verification

## Observable Truths

| #   | Truth                                                                                                         | Status     | Evidence |
| --- | ------------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| 1   | `:contracts-kernel:detektTest --rerun` prints no "compiler errors found" line                                 | VERIFIED   | Ran it: task executed, `BUILD SUCCESSFUL`, 0 matches of the message. |
| 2   | Every type-resolved detekt task of every module (and the stale-suppression tasks) reports no compiler errors | VERIFIED   | Ran every `detekt*` task name of the root build (excluding Baseline and GenerateConfig) with `--rerun` per task: 47 tasks with sources executed, including all 25 type-resolved and stale-suppression tasks of the plan's table, `BUILD SUCCESSFUL`, 0 matches of the message. build-logic run separately: `detektMain`, `detektFunctionalTest` clean, `detektTest` NO-SOURCE. |
| 3   | Alignment of detekt's language and API version with the compile task, no version literal                       | VERIFIED   | `courses.kotlin-library.gradle.kts` derives them from `compileTaskProvider` options with `KotlinVersion.DEFAULT` as the fallback and adds `-Xname-based-destructuring=only-syntax` to detekt only. No version literal. Observable result is truth 2. |
| 4   | A detekt task whose analysis reports compiler errors fails with a message naming task and count              | VERIFIED   | TestKit `a compiler error in detekt's analysis fails detekt`: ran `:build-logic:functionalTest --tests '*QualityGatesFunctionalTest' --rerun`, 8 tests, 0 failures. Own probe (init script and a `.kt` with an unresolved type, both outside the repository): `:contracts-kernel:detektMain FAILED` with "detekt reported 1 compiler error in the analysis of :contracts-kernel:detektMain ..."; `:build-logic:detektMain FAILED` with the same message for `:build-logic:detektMain`. |
| 5   | build-logic's gate copy equals the original, and a test enforces it, with `build.gradle.kts` as a test input  | VERIFIED   | Extracted both `// region DetektCompilerErrorGate` ... `// endregion` regions: identical except one trailing blank line (the test compares trimmed lines without blanks and comments, so it passes). Test `build-logic's own detekt gate is the convention's gate` passed. `inputs.file("build.gradle.kts")` is present on the functional-test tasks. |
| 6   | The gate counts only its own task (thread filter)                                                              | VERIFIED   | `onOutput` keeps output only when `Thread.currentThread() === thread`. In the probe run the ungated `:build-logic:detektPrecompiledScripts` printed its header at the same time as the failing task, and the clean `:build-logic:detektMain` stayed green in the parallel run. |
| 7   | `detektPrecompiledScripts` is the only task outside the gate, with an `UPSTREAM: UP-0017` marker; `checkUpstreamRecords` passes | VERIFIED | Marker at `build-logic/build.gradle.kts:60`. UP-0017 has `workaround: true`, updated 2026-12-14, and a Workaround section naming the task. `checkUpstreamRecords` passed. The task still prints 612 compiler errors (by design, UP-0017). The record cites 597 for the old `detektMain`, the script grew by about 37 lines since. Not a defect. |
| 8   | docs/tooling.md matches the code; todo is in completed/ with an outcome and gone from pending/                | VERIFIED   | tooling.md describes alignment, bridge flag and removal trigger, gate, thread behaviour, `detekt.use.worker.api` caveat, the build-logic split and the copy test, all matching the code read. Todo is at `.planning/todos/completed/2026-12-12-fix-...md` with `status: completed`, `completed: 2026-12-14` and an Outcome section. Nothing left in `todos/pending/`. |

**Score:** 8/8 truths verified (0 behavior-unverified).

## Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` | VERIFIED | Alignment, bridge flag and `DetektCompilerErrorGate.attachTo(this)` on the type-resolved task of every compilation. |
| `.../governance/DetektCompilerErrorGate.kt` | VERIFIED | Substantive: start/verify actions, thread filter, `VerificationException`, `attachTo`. Wired from the convention and tested. |
| `QualityGatesFunctionalTest.kt` | VERIFIED | Two new tests, both passing. |
| `build-logic/build.gradle.kts` | VERIFIED | `detektMain` on `**/*.kt`, `detektPrecompiledScripts` for `*.gradle.kts`, verbatim region, gate attached to every compilation's type-resolved task. |
| `docs/upstream/0017-...md` | VERIFIED | `workaround: true`. |
| completed todo | VERIFIED | Has outcome. |

## Key Links

| From | To | Status |
| ---- | -- | ------ |
| convention script | gate class | WIRED (`attachTo`, proven by the TestKit test and the probe) |
| `build-logic/build.gradle.kts` | gate original | WIRED (region copy equal, test enforces it) |
| functional test | convention | WIRED |
| `build.gradle.kts` marker | UP-0017 | WIRED (`checkUpstreamRecords` passed) |

## Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| contracts-kernel tests analysed cleanly | `./gradlew :contracts-kernel:detektTest --rerun` | success, 0 messages | PASS |
| All modules clean | per-task `--rerun` of all `detekt*` names | success, 0 messages | PASS |
| Gate fails a module task | init-script probe, unresolved type in `:contracts-kernel:detektMain` | FAILED with gate message | PASS |
| Gate fails build-logic task | init-script probe in `:build-logic:detektMain` | FAILED with gate message | PASS |
| Gate TestKit suite | `:build-logic:functionalTest --tests '*QualityGatesFunctionalTest' --rerun` | 8 tests, 0 failures | PASS |
| Formatting and records | `spotlessCheck checkUpstreamRecords checkToolingInventory` | success | PASS |
| Architecture suites | `:architecture-rules:architectureTest :code-rules:architectureTest` | success (from cache, inputs unchanged since the plan's run) | PASS |

The first probe attempt with an in-package file also produced a detekt finding (`InvalidPackageDeclaration`), and the
task failed on that before the gate ran. This is expected, since the gate runs in `doLast`, and a task that already
fails on findings needs no gate. The second probe used a file with no finding.

## Anti-Patterns

No suppression annotation, baseline, exclude entry, `-x`, `ignoreFailures` or disabled test is added in the diff
(`git diff e5679ce4..HEAD`, outside `.planning`, grepped). The only exclusion-like construct is `setIncludes` to split
`.kt` sources from scripts, which is the designed split recorded in UP-0017. No TBD, FIXME or XXX markers.

## Observations (not gaps)

- The `*SourceSet` detekt tasks of the plugin exist and ran clean; they are not part of the gate and print no errors.
- `detektPrecompiledScripts` prints 612 compiler errors by design (UP-0017). It is the one ungated task, documented in
  code, tooling.md and the record.
- The region copy differs from the original by one blank line before `// endregion`. The test ignores blank lines.
- Not re-run by me: the full `./gradlew build`, `scripts/lint.sh` and `scripts/qodana.sh` (the plan's eighth truth names
  them). I ran spotlessCheck, checkUpstreamRecords, checkToolingInventory and both architecture suites. The orchestrator's
  regression gate covers the rest.
- The baseline claim (12 messages and 181 errors at e5679ce4) was not re-measured on the old commit. The cause claim is
  supported by the fix: aligning the versions removes every message with no classpath change.

---

_Verified: 2026-12-14_
_Verifier: Claude (gsd-verifier)_
