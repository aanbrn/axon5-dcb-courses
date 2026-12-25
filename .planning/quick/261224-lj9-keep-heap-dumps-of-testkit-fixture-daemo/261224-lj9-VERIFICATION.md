---
phase: quick-261224-lj9
verified: 2026-12-24T09:43:01Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/TESTING.md"
  - ".planning/quick/261224-jk2-raise-the-metaspace-of-the-testkit-fixtu/deferred-items.md"
  - ".planning/quick/261224-lj9-keep-heap-dumps-of-testkit-fixture-daemo/261224-lj9-PLAN.md"
  - ".planning/quick/261224-lj9-keep-heap-dumps-of-testkit-fixture-daemo/261224-lj9-SUMMARY.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureDaemonJvmFunctionalTest.kt"
  - "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
covered_digest: "v4:sha256:e17e96d530fd0cb765b22775af84b8dc56c0cc6eb1ad46a3e66b87d581efa513"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 261224-lj9: Heap dumps of TestKit fixture daemons Verification Report

**Task Goal:** A TestKit fixture daemon that runs out of memory no longer leaves its heap dump as an untracked file in the
source tree, and the map documents (`TESTING.md`, `CONCERNS.md`) describe the fixture daemon arguments as they now are;
jk2's deferred item is closed; each rule has a named owner; behaviour proven where cheap.
**Verified:** 2026-12-24T09:43:01Z, at HEAD `a0354de9`
**Status:** passed
**Re-verification:** Yes, after the wording fix of the one warning (previous run at `7f233aeb`, passed 8/8)

## Scope of this run

`git diff --stat 7f233aeb HEAD` shows one file, `.planning/codebase/TESTING.md`, one line changed. No code, ADR or other
document changed, so the results for them are carried over from the run at `7f233aeb`. "Re-run" below marks what was
executed again.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | Every fixture daemon runs without the heap dump; its other arguments are unchanged; `GradleFixture` is the one owner (D-01) | VERIFIED (carried over) | `FIXTURE_DAEMON_JVM_ARGUMENTS` is `-Xmx512m -Xms256m -XX:MaxMetaspaceSize=768m -XX:+ExitOnOutOfMemoryError`. The only `GradleRunner.create()` is in `GradleFixture`, and its `runner` appends `fixedArguments`, which carry the list. The only `daemonJvmArguments` caller passes `-Djava.io.tmpdir`. |
| 2   | The daemon test reads `HeapDumpOnOutOfMemoryError` as `false` from inside a fixture daemon (D-03) | VERIFIED (carried over) | Run with `--rerun` at `7f233aeb`: 1 test, no failure. The assertion reads the flag from the daemon's own JVM. The red state was not re-induced; the diff shows the previous assertion `"true"` against the previous argument list. |
| 3   | No `.gitignore` entry; both rules have a named owner (D-02) | VERIFIED (carried over) | `.gitignore` has no `hprof` line and is not in the diff. `git grep` finds no JVM argument in the builds that asks for a dump. Owners: the `GradleFixture` list with its KDoc and ADR-0033; ADR-0033 Decision Drivers with `scripts/ci/dump-java-processes.sh`. |
| 4   | ADR-0033's amendment of 2026-12-24 says no dump, why, and why not moved; the other sections agree (D-04) | VERIFIED (carried over) | Argument list, the paragraph on the exit, Consequences, Confirmation and More Information all agree with the code. |
| 5   | `TESTING.md` sends a test with its own daemon to `daemonJvmArguments`, citing the owners on the first line, restating no value (D-05) | VERIFIED (re-run) | Line 362 reads "A test that needs its own daemon passes `daemonJvmArguments` to `GradleFixture` (ADR-0033, The hang diagnostics)." The condition is back, so the bullet no longer reads as advice for every test. 115 characters, within 120. |
| 6   | `CONCERNS.md` drops the lane-2 out-of-memory entry; the SUMMARY's reason claims no more than is established (D-05) | VERIFIED (carried over) | The entry is gone, the two other Known Bugs entries remain and "the two classes below" still resolves. The SUMMARY claims a cause only for 261222-nt3 and CI run 51528835720. No source of a generated `CLAUDE.md` section changed (re-checked). |
| 7   | jk2's deferred item is `status: resolved` with its resolution (D-06) | VERIFIED (carried over) | `deferred-items.md` holds `status: resolved` and the `**Resolution:**` line; no `status: open` remains. |
| 8   | The focused tests, `:build-logic:check` with four lanes, `build`, `checkAdrs`, `spotlessCheck`, both architecture suites, Qodana and lint pass on the committed content (D-07) | VERIFIED | `spotlessCheck` and lint re-run at `a0354de9`. The others carried over: the only later change is one line of a map document. See Behavioral Spot-Checks. |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Advisory (New Scope, Unevidenced)

None.

### Required Artifacts

`gsd-tools query verify.artifacts` passed 6 of 6 at `7f233aeb`. `TESTING.md` still holds `daemonJvmArguments`.

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt` | VERIFIED | Flag removed, KDoc says why and cites ADR-0033 |
| `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureDaemonJvmFunctionalTest.kt` | VERIFIED | Asserts `"false"`, name and class KDoc updated |
| `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md` | VERIFIED | Amendment edited in place |
| `.planning/codebase/TESTING.md` | VERIFIED | New bullet, wording fixed |
| `.planning/codebase/CONCERNS.md` | VERIFIED | Entry removed |
| `.planning/quick/261224-jk2-raise-the-metaspace-of-the-testkit-fixtu/deferred-items.md` | VERIFIED | Item resolved |

### Key Link Verification

`gsd-tools query verify.key-links` verified 3 of 3 at `7f233aeb`.

| From | To | Via | Status |
| ---- | -- | --- | ------ |
| `GradleFixture.kt` | the daemon JVM test | the test runs a fixture build and reads the flag inside the daemon | WIRED |
| `GradleFixture.kt` KDoc | ADR-0033 | citation of the amendment | WIRED |
| `TESTING.md` | `GradleFixture.kt` | `daemonJvmArguments` | WIRED |

### Data-Flow Trace (Level 4)

Not applicable: nothing renders dynamic data.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Text gates on `TESTING.md` (re-run) | `grep -c -F` on `daemonJvmArguments` and `MaxMetaspaceSize` | 1 and 0 | PASS |
| No generated-section source changed (re-run) | `git diff --name-only 650a3e47 -- <four sources>` | empty | PASS |
| Format (re-run) | `./gradlew spotlessCheck` | `BUILD SUCCESSFUL` | PASS |
| Lint (re-run) | `scripts/lint.sh` | 18 passed, 0 failed, 0 skipped | PASS |
| No dump file in the worktree (re-run) | `find . -name '*.hprof'` | none | PASS |
| No dump flag in the daemon; a test's own arguments reach its daemon (carried over) | focused `:build-logic:functionalTest` with `--rerun` | 6 tests, 0 failures | PASS |
| The plan's other document gates (carried over) | `grep -c -F` | all at their expected values | PASS |
| ADR and architecture checks (carried over) | `./gradlew checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest` | `BUILD SUCCESSFUL` | PASS |
| Lanes and regression build (carried over) | `./gradlew :build-logic:check build` | 326 tests, 0 failures, 0 errors, 0 skipped | PASS |
| Qodana (carried over; no analysed code changed) | `scripts/qodana.sh` | exit 0, 0 problems | PASS |

No exhaustion was provoked. HotSpot dumps at an OutOfMemoryError only when the flag that the test reads is on.

### Probe Execution

None declared.

### Requirements Coverage

| Requirement | Description | Status | Evidence |
| ----------- | ----------- | ------ | -------- |
| INFRA-12 | `build-logic` is first-class code | SATISFIED | Behaviour change is tested and documented; gates pass |
| DOC-03 | ADRs record every significant decision | SATISFIED | ADR-0033 records the dump left out and the rejected move |

### Test Quality Audit

Carried over: no disabled tests in the results of the two touched or relied-on classes, no circular expectation,
value-level assertions.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` in the two Kotlin files. The earlier warning on the wording of `TESTING.md` is
resolved by `a0354de9`.

| File | Item | Severity | Impact |
| ---- | ---- | -------- | ------ |
| `docs/adr/0033-...md` | The trigger "Raise the ceiling again when ... a fixture daemon disappears" means the class-metadata ceiling. A heap exhaustion would also make a daemon disappear. The text predates this task, and no heap exhaustion was ever identified. | INFO | None now |
| commits `aa6d47c2`, `ac96bd06` | The trailer is `Claude Sonnet 5.6`, not the requested Opus line. The SUMMARY reports it. | INFO | Not a failure |

### The dropped `maxHeapSize` advice

Carried over: **not a gap of this goal; out of scope.**

- The goal covers the fixture daemons' dumps and the description of their arguments. The advice was about another JVM,
  the lane test JVM, and only as a contingency ("If it is the lane JVM").
- No record shows the lane JVM running out. The two identified occurrences were fixture daemons. That the other dumps
  seen in `build-logic/` came from fixture daemons too is an inference from the flags, not an analysed dump.
- Tracking a fix for a failure that nobody has met would go against "Simplest first". If the author wants it kept, its
  place is a short note with the lane tasks or ADR-0033, not the removed Known Bugs entry.

### Human Verification Required

N/A: build tooling with no user-facing element.

### Gaps Summary

No gaps. Still ahead at ship, as the plan says: the pull request's `Functional tests (build-logic)` job on Linux.
`261224-lj9-SUMMARY.md` and this report are uncommitted.

---

_Verified: 2026-12-24T09:43:01Z_
_Verifier: Claude (gsd-verifier)_
