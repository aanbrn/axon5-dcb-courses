---
phase: quick-261224-jk2
verified: 2026-12-24T09:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  [
    ".planning/quick/261224-jk2-raise-the-metaspace-of-the-testkit-fixtu/261224-jk2-PLAN.md",
    ".planning/quick/261224-jk2-raise-the-metaspace-of-the-testkit-fixtu/261224-jk2-SUMMARY.md",
    "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt",
    "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt",
    "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureDaemonJvmFunctionalTest.kt",
    "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md",
  ]
covered_digest: "v4:sha256:8676f375faaf9fae40d66d67fa7f7ee0f814a9e79c18afea2334ba5a95a88480"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261224-jk2: Raise the metaspace of the TestKit fixture daemons - Verification Report

**Goal:** the TestKit fixture daemons of the build-logic functional tests no longer run out of class metadata, with the
ceiling raised in the one place that owns the fixture daemon JVM, a behaviour test proving it, a fast failure on
exhaustion decided and recorded, and ADR-0033 amended.

**Verified:** 2026-12-24 on HEAD `3fdd0d34`
**Status:** passed, with two warnings and one check left for ship
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth                                                                     | Status     | Evidence                                                                                                                                                                                                                                                                                                                                                                      |
| --- | ------------------------------------------------------------------------- | ---------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | Every fixture daemon gets the 768 MiB ceiling and keeps TestKit defaults  | VERIFIED   | `GradleFixture.kt` adds `-Dorg.gradle.jvmargs=` to the fixed arguments; it is the only `GradleRunner.create` in `build-logic`. Daemon logs of the focused run list all five flags. A scratch TestKit probe showed that the command line beats a project `gradle.properties` that sets 200 MiB (the daemon reported 768 MiB)                                                     |
| 2   | A test reads the flags inside a fixture daemon                            | VERIFIED   | `GradleFixtureDaemonJvmFunctionalTest` re-run: 1 test, 0 failures, 0 skipped. It asserts `MaxMetaspaceSize > 384 MiB`, which TestKit's default (seen in the CI artifact's daemon logs) cannot satisfy                                                                                                                                                                          |
| 3   | An exhausted daemon exits and its build fails within seconds              | VERIFIED   | Independent TestKit probe in the scratchpad at a 256 MiB ceiling: `DaemonDisappearedException` after 11 s; the daemon log holds no `OutOfMemoryError: Metaspace` line, as the ADR says                                                                                                                                                                                        |
| 4   | A test's own daemon arguments reach its daemon                            | VERIFIED   | `ExecutableOnPathFunctionalTest` re-run: 5 tests, 0 failures. Its daemon log carries `-Djava.io.tmpdir=<per-test dir>` after the fixed flags                                                                                                                                                                                                                                  |
| 5   | Every daemon of a full four-lane run has the flags and none runs out      | VERIFIED   | The property follows from truth 1 (one launch site, command-line precedence). The three lane runs themselves were not repeated, and their daemon logs went with the executor's worktree, so the readings of 44, 42 and 40 percent are reported by the executor, not re-observed                                                                                                   |
| 6   | ADR-0033 carries the 2026-12-24 amendment                                 | VERIFIED   | Front matter, current-state paragraph, amendment, trigger, Consequences, Confirmation and More Information are present. The run figures match the `functional-test-diagnostics` artifact of run 51528835720 (attempt 1): 58, 67 and 74 percent at builds 26, 126 and 216; 381.67 MB, 73,667 classes, 2,064 loaders; heap at most 4 percent; 53 to 76 percent on daemon 13341 |
| 7   | The local gates pass on the committed content                             | VERIFIED   | Re-run: `:build-logic:check` without the lanes, both architecture suites, `checkAdrs`, `spotlessCheck` (BUILD SUCCESSFUL), `scripts/lint.sh` (18 of 18 steps), `scripts/qodana.sh` (exit 0, 0 problems on `3fdd0d34`). The regression-gate `build` was not repeated, because it runs the whole functional suite                                                                                   |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### Required Artifacts

`verify.artifacts`: 4 of 4 passed.

| Artifact                                                                       | Status   | Details                                                                  |
| ------------------------------------------------------------------------------ | -------- | ------------------------------------------------------------------------ |
| `build-logic/src/functionalTest/kotlin/.../GradleFixture.kt`                   | VERIFIED | Owns the arguments, with KDoc citing ADR-0033, and `daemonJvmArguments`  |
| `build-logic/src/functionalTest/kotlin/.../GradleFixtureDaemonJvmFunctionalTest.kt` | VERIFIED | Real assertions on values read inside the daemon; runs in lane 4 by rule |
| `build-logic/src/functionalTest/kotlin/.../ExecutableOnPathFunctionalTest.kt`  | VERIFIED | Own `gradle.properties` removed, argument routed through the fixture     |
| `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md`               | VERIFIED | Amendment present                                                        |

### Key Link Verification

`verify.key-links`: 3 of 3 verified (probe test to fixture arguments, `ExecutableOnPathFunctionalTest` to
`daemonJvmArguments`, fixture comment to ADR-0033).

### Behavioral Spot-Checks

| Behavior                                   | Command                                                                 | Result                                              | Status |
| ------------------------------------------ | ----------------------------------------------------------------------- | --------------------------------------------------- | ------ |
| Fixture daemon flags and own arguments     | `:build-logic:functionalTest --tests` for the two classes, `--rerun`    | 6 tests, 0 failures                                 | PASS   |
| Command line beats project properties      | scratch TestKit build, project file sets 200 MiB, command line 768 MiB  | 805306368 bytes                                     | PASS   |
| Fast failure on class-metadata exhaustion  | scratch TestKit build at 256 MiB                                        | `DaemonDisappearedException`, 11 s                  | PASS   |

No `scripts/*/tests/probe-*.sh` applies.

### Requirements Coverage

| Requirement | Status    | Evidence                                                              |
| ----------- | --------- | --------------------------------------------------------------------- |
| INFRA-12    | SATISFIED | The change keeps the TestKit tests of the convention plugins and adds one |
| CICD-01     | SATISFIED | Locally; the CI job itself is checked at ship                         |
| DOC-03      | SATISFIED | ADR-0033 amendment                                                    |

### Anti-Patterns Found

No debt marker, suppression or stub in the changed files.

| File                                             | Line    | Finding                                                                                                                                                                                                                                                                                                                                                       | Severity |
| ------------------------------------------------ | ------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------- |
| `.planning/codebase/TESTING.md`                  | 359-364 | Stale guidance. It tells a test that needs its own daemon to set `-Djava.io.tmpdir` in `org.gradle.jvmargs` with `-Xmx512m -XX:MaxMetaspaceSize=384m`. A fixture `gradle.properties` written that way is now silently overridden by the command line, so the test would share a daemon and could pass vacuously. It should name `GradleFixture`'s `daemonJvmArguments` | WARNING  |
| `deferred-items.md` of this task                 | -       | Open item: an exhausted daemon's heap dump lands untracked in the client's working directory (`build-logic/`), which `.gitignore` does not cover. Confirmed by the verifier's probe (its own dump was deleted). It predates the task, but the Working Rules of `.claude/CLAUDE.md` do not allow shipping with a known open item of own work: fix it or ask the author | WARNING  |
| `.planning/codebase/CONCERNS.md`                 | 92      | Records a local `OutOfMemoryError: Metaspace` of the same test on 2026-12-22 with "No cause is established"; it can now point to the ADR-0033 amendment                                                                                                                                                                                                           | INFO     |

### Left for Ship

One item, not a gap: the pull request's `Functional tests (build-logic)` job runs the suite and passes, its diagnostics
upload step is skipped, and the run has no `functional-test-diagnostics` artifact. It cannot be checked before the push.

### Human Verification Required

None.

### Gaps Summary

No gaps. The goal is achieved in the code.

---

_Verified: 2026-12-24_
_Verifier: Claude (gsd-verifier)_
