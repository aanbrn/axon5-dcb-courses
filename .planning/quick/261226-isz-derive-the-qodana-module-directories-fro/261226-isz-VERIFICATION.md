---
phase: quick-261226-isz
verified: 2026-12-26T07:26:40Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261226-isz-derive-the-qodana-module-directories-fro/261226-isz-PLAN.md"
  - ".planning/quick/261226-isz-derive-the-qodana-module-directories-fro/261226-isz-SUMMARY.md"
  - ".qodana/entry-points.xml"
  - ".qodana/profiles/courses.xml"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheckFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaExcludeRules.kt"
  - "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
  - "docs/tooling.md"
  - "qodana.yaml"
covered_digest: "v4:sha256:84de050b6572706266f77ab534dafc26b911d34a9abd58077d5bad248a3321fc"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 261226-isz: Derive the Qodana module directories, Verification Report

**Goal:** the Qodana exclude list of build directories follows the included projects of the build.
**Verified:** 2026-12-26T07:26:40Z
**Status:** passed
**Re-verification:** Yes, after the fix commit for findings F1, F2, F3 and F6

HEAD is `2db8b974`, one commit on `b2fa4948`. It changes the functional test, the section "The guard and the IDE" of
ADR-0018 and the comment above `exclude:` of `qodana.yaml`. The closing gates ran on `d35ae47e`, whose tree `b2fa4948`
kept. On `2db8b974` the orchestrator ran `scripts/qodana.sh` (0 problems) and `scripts/lint.sh` (18 of 18 steps); `build` and
`:build-logic:check` were not repeated; the targeted checks below passed.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | An included project whose build directory is not listed fails the check, which names it; the line in `qodana.yaml` alone makes it pass | VERIFIED | Functional test `a new project fails until qodana yaml lists its build directory` passed. On a copy of HEAD with the real list, a planted `:order-service` failed with ``must cover `backend/orders/build` ``, and the one added line passed |
| 2 | A new included build fails until `qodana.yaml` lists its `build`, `.gradle` and `.kotlin` | VERIFIED | Functional test `a new included build fails until qodana yaml lists its build and cache directories` asserts both halves and passed on `2db8b974` |
| 3 | The plugin holds no module directory list; the path entries of `qodana.yaml` are unchanged | VERIFIED | The list is gone from `courses.governance.gradle.kts`; `buildOutput` derives from `allprojects` and `gradle.includedBuilds`. The diff of `qodana.yaml` changes comment lines only |
| 4 | A listed path that the build does not produce still fails | VERIFIED | Functional test of an added path passed. On the copy, `backend/command-service/src` failed with `must not cover` |
| 5 | `check` runs `checkQodanaConfiguration` with configuration cache and isolated projects, no problem | VERIFIED | `check --dry-run` lists the task once; two runs stored and then reused the cache entry; `gradle.properties` sets both features with `problems=fail`; `build.log` of the closing gates is successful |
| 6 | `scripts/qodana.sh` reports zero problems on the committed result | VERIFIED | The executor's gate log records head `d35ae47e`, exit 0, "Analysis results: 0 problem detected". The orchestrator's run on `2db8b974` exited 0 with "0 problem detected" |
| 7 | The add-a-module instruction stands once beside the `All` entry; no pointer to `docs/tooling.md` | VERIFIED | Read `qodana.yaml`; a search over the living files found no second copy of the instruction. `docs/tooling.md` points to it |
| 8 | Every living citation uses the new names; the todo is completed with its outcome | VERIFIED | `git grep` for the three old names outside dated history: no match. The todo lies in `completed/` with `status: completed` and an Outcome section |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 5/5 passed. `verify.key-links`: 3/3 verified. The task is registered in `check`, and its class is
imported and used by the governance plugin. The functional test class is named in the first test lane.

### Behavioral Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Test class of the check | `./gradlew :build-logic:functionalTest --tests '*QodanaConfigurationCheckFunctionalTest'` | With `--rerun` on `2db8b974`: 35 tests, 0 failed, at 07:26:30Z | PASS |
| Check on the repository, twice | `./gradlew checkQodanaConfiguration` | Successful; on `b2fa4948` the second run reused the configuration cache; on `2db8b974` successful with `--rerun` | PASS |
| Removed real line `tooling/doctor/build` (copy) | same | Failed, ``must cover `tooling/doctor/build` `` | PASS |
| Planted project in settings only, cache entry present (copy) | same | Cache entry renewed, failed naming the new directory | PASS |
| Format, ADR, detekt and architecture checks on `2db8b974` | `spotlessCheck checkAdrs :build-logic:detektFunctionalTest` and both `architectureTest` suites | Successful | PASS |
| Red run on the old plugin | executor's `red.log` | 35 tests, 5 failed, the five that planning expected | PASS |
| Closing gates | executor's gate logs on `d35ae47e` | `:build-logic:check`, `build`, `qodana.sh`, `lint.sh` (18/18) exit 0 | PASS |

The mutation copy was made with `git archive` in the scratchpad and removed afterwards.

### Probe Execution

None declared.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-12 | SATISFIED | The change to `build-logic` has TestKit tests, keeps configuration cache and isolated projects, and passed `:build-logic:check` |

### Anti-Patterns

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `@Suppress` in the added lines.

## Findings (none blocks the goal)

| # | Severity | State on `2db8b974` | Finding |
|---|----------|---------------------|---------|
| F1 | Warning | Closed | ADR-0018 said the check "parses both files" and omitted the exclude list. It now names the two parsed files and the `exclude` list of `qodana.yaml` |
| F2 | Info | Closed | The KDoc of `committedFiles()` now says that `qodana.yaml` gets the exclude list of `copyConfig()` |
| F3 | Info | Closed | The included-build test now asserts the pass after the listing |
| F4 | Info | Stays | A subproject of an included build is not derived, and listing it fails (probed: `tools/sub/build`). Not reachable today, because `build-logic` includes no project |
| F5 | Info | Stays | `.planning/STATE.md:162` still links the todo under `pending/`; the record step of the orchestrator writes it |
| F9 | Warning | Open, new | The fix of F1 added one line to ADR-0018, so the todo `2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md` cites `:272`, `:333` and `:405`. The headings are now at `:273`, `:334` and `:406`; `:138` is right. The todo cites them in its front matter and in its text |

### ADR-0029 review questions, whole artifacts

| Artifact | Answer |
|----------|--------|
| `courses.governance.gradle.kts` | Q1, Q3, Q4 yes. Q2: see F6 and F8 |
| `QodanaConfigurationCheck.kt` | Q1, Q3, Q4 yes. Q2: see F6 |
| `QodanaExcludeRules.kt` | Yes, except F8 |
| `QodanaConfigurationCheckFunctionalTest.kt` | Yes |
| `build-logic/build.gradle.kts` | One class name changed. Its copied detekt wiring (Q2) already has a todo |
| `qodana.yaml` | Q1, Q4 yes. Q2: see F6. Q3: see F7 |
| `.qodana/entry-points.xml` | Q1, Q4 yes. Q2: see F8. Q3: see F7 |
| `.qodana/profiles/courses.xml` | Q1, Q4 yes. Q3: the tooling pointer has a todo; see F7 |
| ADR-0018 | Q1 and Q4 no, already a todo (split by decision) |
| `docs/tooling.md` | Its whole-page violations already have todos (trim, review-trigger owner and others) |
| `CONVENTIONS.md`, work plan, pending and completed todos | The changed lines are correct; line numbers: see F9. I did not re-audit the whole codebase map |

| # | Severity | Finding |
|---|----------|---------|
| F6 | Info (Q2) | The wording of `qodana.yaml` now names the included builds. The statement that the expected directories follow the build still stands in the plugin comment, the comment above `exclude:` and `failureMessage` |
| F7 | Info (Q3, older than this task) | "`checkQodanaConfiguration` pins ..." in `qodana.yaml` (twice), `entry-points.xml` and `courses.xml` points from a checked file back to its checker. No todo covers it |
| F8 | Info (Q2, older than this task) | The three file paths are written in the plugin and again as `PROFILE_PATH`, `ENTRY_POINTS_PATH` and `QODANA_CONFIG_PATH`. The rule against Axon entry points stands in the `entry-points.xml` header and the plugin comment |

### Advisory (New Scope, Unevidenced)

None.

## Human Verification Required

None. All eight truths are mechanical. Whether the changed prose and error message are clear was not judged here; the
author sees them at the approval of the pull request.

---

_Verifier: Claude (gsd-verifier)_
