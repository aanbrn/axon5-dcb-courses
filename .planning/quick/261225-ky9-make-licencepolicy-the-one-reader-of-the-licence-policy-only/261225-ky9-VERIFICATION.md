---
phase: quick-261225-ky9
verified: 2026-12-25T12:15:00Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - .planning/quick/261225-ky9-make-licencepolicy-the-one-reader-of-the-licence-policy-only/261225-ky9-PLAN.md
  - .planning/quick/261225-ky9-make-licencepolicy-the-one-reader-of-the-licence-policy-only/261225-ky9-SUMMARY.md
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheckFunctionalTest.kt
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/src/main/kotlin/courses.licences.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt
covered_digest: "v4:sha256:92f282755c3a048fffa3cef21e31f47cef47be6be97b1bd77ce59a08884b9ba5"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261225-ky9: LicencePolicy as the one reader of the licence policy, Verification Report

**Goal:** only `LicencePolicy` reads `governance/dependency-licences.json` and holds its path, and `NoticeCheck` and
`DependencyLicenceCheck` take what they need from it, proven by the tests of both checks and by `checkNotice` and
`checkDependencyLicences` passing.
**Verified on:** lane HEAD `468d58bd` (item commit `86224eb1`)
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|---|---|---|
| 1 | `LicencePolicy.kt` alone of the main sources of build-logic names the policy file, once, and both tasks and both plugins take the path from `LicencePolicy.PATH` | VERIFIED | `git grep` over the tree without `.planning`: the only hit in `build-logic/src/main` is `LicencePolicy.kt:93`. Uses: `NoticeCheck.kt:63`, `DependencyLicenceCheck.kt:93`, `courses.governance.gradle.kts:139-140`, `courses.licences.gradle.kts:33,35` |
| 2 | `checkNotice` takes the exception artifacts from `LicencePolicy.exceptionArtifacts` and holds no JSON parsing | VERIFIED | `NoticeCheck.kt:39`; no `groovy.json` import and no private parser remain; `LicencePolicy.kt:58` |
| 3 | A policy that breaks a rule of its format fails `checkNotice` with the message of `LicencePolicy` | VERIFIED | The new case passes; with the `NoticeCheck.kt` of `2651acfd` planted in a scratch clone, it alone of 24 cases fails |
| 4 | Every earlier case of both functional test classes passes unchanged | VERIFIED | 6 `NOTICE` and 18 licence cases, 0 failures, 0 skipped; the commit adds 13 lines to `NoticeCheckFunctionalTest.kt`, removes none, and does not touch `DependencyLicenceCheckFunctionalTest.kt` |
| 5 | `checkNotice` and `checkDependencyLicences` pass on the repository | VERIFIED | `--rerun` of both in a scratch clone of HEAD: `checkNotice` and the 10 module checks executed, `BUILD SUCCESSFUL` |

**Score:** 5/5 truths verified

No other reader of the policy exists: the other `JsonSlurper` uses of build-logic read the SBOM
(`DependencyLicenceCheck.kt:60`) and files of other checks, and no script or tooling module parses the policy.

### Required Artifacts and Key Links

| Check | Result |
|---|---|
| `gsd-tools query verify.artifacts` | 2/2 passed |
| `gsd-tools query verify.key-links` | 3/3 verified |
| Wiring | `LicencePolicy` is used by both tasks and both plugins; `checkNotice` and `checkDependencyLicences` executed |

Data-flow trace: `checkNotice` reads the real policy file through its `policy` input, proven by faults B and C below.

### Behavioral Spot-Checks and Planted Faults

All runs in a scratch clone of HEAD, `:build-logic:functionalTest --tests '*licences*'`.

| Run | Result | Status |
|---|---|---|
| Unchanged HEAD | 24 tests, 0 failures | PASS |
| A: `NoticeCheck.kt` of `2651acfd` | 1 failed, the invalid-policy case | guard holds |
| B: `exceptionArtifacts` emptied | 2 failed, the two missing-artifact cases | guard holds (T-ky9-01) |
| C: `PATH` changed to another file name | 7 failed, all 6 `NOTICE` cases and the module case of the licence check | guard holds (T-ky9-02) |

The orchestrator's `./gradlew build` on this HEAD ended with `BUILD SUCCESSFUL in 13m 43s`, `build rc 0`, including
`:build-logic:check` with its four functional test lanes, `detektMain` and Dokka. Qodana and `scripts/lint.sh` belong to
the orchestrator and were not run here; the Qodana result in the SUMMARY is not re-checked.

The first run of the licence tests in the lane itself failed with `java.io.EOFException` and zero-byte result files while
other Gradle runs shared the lane. The same classes on the same HEAD passed in the clone, so it counts as no evidence
either way. The likely cause is two builds writing one result directory.

### Probe Execution

Not applicable: the item declares no probe.

### Requirements Coverage

| Requirement | Status | Evidence |
|---|---|---|
| CICD-09 (licence check and `NOTICE`) | SATISFIED, unchanged | Both checks pass on the repository; `checkNotice` is now stricter, as planning decision 3 records |

### Anti-Patterns and Review Questions of ADR-0029

No `TODO`, `FIXME`, `XXX` or placeholder in the six files, and no new suppression.

The four questions, asked about each whole artifact, agree with the table of the plan. Three small "no" answers to
question 2 or 3 that the plan table does not list are all older than this item and block nothing:

| File | Line | Finding |
|---|---|---|
| `build-logic/src/main/kotlin/courses.governance.gradle.kts` | 134-135, 139 | The comment and the description restate the rule of `NoticeCheck` |
| `build-logic/src/main/kotlin/courses.governance.gradle.kts` | 135 | The comment only mentions `courses.licences` |
| `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt` | 20 | The sort order `group:name:version` is also stated at `LicencePolicy.kt:33` |

### Places outside the item

The second copies of the path (`build-logic/build.gradle.kts:321`, `scripts/ci/functional-test-inputs.sh:80`,
`scripts/ci/test-functional-test-inputs.sh:246`, the test fixtures and the documents) and the shifted line citations are
all listed in the SUMMARY. A search for citations of the six files in the pending todos, the codebase map and `docs/`
found none that the SUMMARY misses, and the new line numbers it gives match HEAD.

### Human Verification Required

None.

### Gaps Summary

None. The goal is achieved.

---

_Verified: 2026-12-25T12:15:00Z_
_Verifier: Claude (gsd-verifier)_
