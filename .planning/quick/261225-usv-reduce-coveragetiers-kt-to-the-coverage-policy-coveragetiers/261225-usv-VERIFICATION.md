---
phase: quick-261225-usv
verified: 2026-12-26T00:59:25Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".planning/quick/261225-usv-reduce-coveragetiers-kt-to-the-coverage-policy-coveragetiers/261225-usv-PLAN.md"
  - ".planning/quick/261225-usv-reduce-coveragetiers-kt-to-the-coverage-policy-coveragetiers/261225-usv-SUMMARY.md"
  - "build-logic/src/main/kotlin/courses.coverage.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageSummary.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/KoverXmlReport.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/Ratio.kt"
covered_digest: "v4:sha256:0859c489845151962be8e76fdd23838642790c532691589caf070711270483cf"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 7/7
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick 261225-usv: Reduce CoverageTiers.kt to the coverage policy, Verification Report

**Goal:** `CoverageTiers` holds only the coverage policy, the reader, the measurement and each task have a file of their
own, the plugin comment cites the policy instead of copying it, and the coverage gate behaves as before.
**Verified:** 2026-12-26T00:59:25Z on HEAD `0db2a9f9fd5e3af593fe52a930c2f56c9de2eccd`
**Status:** passed
**Re-verification:** Yes, the report went stale after the follow-up quick task 261226-05f

## Re-verification

The first run was on `ec795131` (2026-12-25T16:41:23Z). Since then one covered file changed, `CoverageTiersCheck.kt`, in
`c3a00ec5`: two KDoc lines that no longer copy the Kover version. No code line changed, and the line numbers are the
same.

- Re-checked: the diff, the whole file, `verify.artifacts` (7/7, rc 0), `verify.key-links` (5/5, rc 0), the file list of
  the package, no `import` or `fun` in `CoverageTiers.kt`, `parseSecurely` in `KoverXmlReport.kt` alone, and the
  governed entry and ask rule of truth 7 (both files changed since the first run).
- Not re-run: the spot-checks below, which are those of `ec795131`; a KDoc change cannot affect them. The orchestrator's
  `./gradlew build` and `scripts/lint.sh` passed on `cb597ffe`, and Qodana reported 0 problems on `647d1062`; later
  commits change only `.planning`.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | `CoverageTiers.kt` holds only the policy; no import, no function; no bound, pattern or reason changed | VERIFIED | 69 lines, no `import`, no `fun`. Read against `b016fc60`: the four bounds, `ROOT`, the 12 high-tier patterns and the 5 exclusions with their reasons are identical |
| 2   | `KoverXmlReport` is the only code that knows the report format, and the only user of `parseSecurely` in the package | VERIFIED | `KoverXmlReport.kt:4-5,26-42`; no other file of the package names `parseSecurely`, `childElements`, `counter` or the slash form |
| 3   | `CoverageMeasurement` alone decides which class counts toward which scope and takes every bound and pattern from `CoverageTiers` | VERIFIED | `CoverageMeasurement.kt:28-47`; no literal bound or pattern in the file; `measure` has two callers, the two tasks |
| 4   | Each task has a file of its own with the text that only it writes | VERIFIED | `CoverageTiersCheck.kt:47-58` (violations), `CoverageSummary.kt:37-65` (table) |
| 5   | The plugin comment names the two scopes and cites `CoverageTiers`; it states no bound, exclusion or policy rule | VERIFIED | `courses.coverage.gradle.kts:8-15`, read whole |
| 6   | The gate behaves as before: the ten functional tests pass unchanged, `koverVerify` and `checkCoverageTiers` pass | VERIFIED | Test file unchanged since `b016fc60`; 10 tests, 0 failures; planted faults turn them red; line diff of the moved code (below); root `build` rc 0 |
| 7   | Every file of the coverage package is governed as before | VERIFIED | `governance/governed-paths.txt:196` and `.claude/settings.json:58` cover `coverage/**`; all six files are tracked through `.gitignore:117`; `:checkClaudeAskRules`, since renamed `checkClaudeGovernanceSettings`, ran in the root build; re-run on `0db2a9f9`: rc 0 (up to date) |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

The line multiset of the old `CoverageTiers.kt` against the six new files differs only in: the split headers and imports,
`internal`/`private` visibility, the reworded KDoc, the `CoverageTiers.` qualifiers, the two calls of the tasks, and the
removed `replace('/', '.')` of `matchesAny` (the reader already converts, `KoverXmlReport.kt:31`). Every message and
table string is unchanged.

### Required Artifacts and Key Links

- `gsd-tools query verify.artifacts`: 7/7 passed (rc 0). All are wired: the plugin registers both tasks, the tasks call
  the measurement and the reader.
- `gsd-tools query verify.key-links`: 5/5 verified (rc 0).
- `gsd-tools query verify.commits bcb503d1 9eb67546`: both valid. The one later commit on the coverage package,
  `c3a00ec5`, changes KDoc only; none touches the plugin or the coverage test.

### Data-Flow Trace

The merged Kover XML report flows through reader, measurement and both tasks: the table shows real counts (whole backend
97.5 % lines 747/766 and 90.0 % branches 333/370; high tier 98.1 % lines 586/597 and 90.0 % branches 290/322), and
`tier-check.txt` is empty. Status: FLOWING.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Ten coverage tests on HEAD (scratch clone) | `./gradlew :build-logic:functionalTest --tests '*CoverageTiersFunctionalTest' --rerun` | 10 tests, 0 failures | PASS |
| Planted fault: the reader keeps the slashes (scratch clone) | same | 4 of 10 failed | PASS (guard works) |
| Planted fault: the measurement skips the exclusions (scratch clone) | same | 1 of 10 failed (the exclusion test) | PASS (guard works) |
| Gate on the merged report (lane) | `mise x -- ./gradlew :koverVerify :checkCoverageTiers :coverageSummary` | `BUILD SUCCESSFUL in 4s` | PASS |
| Broad checks (orchestrator's run, `e5-build.log`) | `./gradlew build` | `BUILD SUCCESSFUL in 7m 32s`, `build rc 0`; `:build-logic:check` with four test lanes, both architecture suites, `:checkClaudeAskRules`, `:koverVerify`, `:checkCoverageTiers` | PASS |

The scratch clone was removed. `scripts/lint.sh` and Qodana belong to the orchestrator and were not run.

### Probe Execution

Not applicable: the item declares no probe.

### Requirements Coverage

| Requirement | Description | Status | Evidence |
| ----------- | ----------- | ------ | -------- |
| TEST-08 | Aggregated Kover coverage with layered thresholds | SATISFIED | Bounds unchanged, both gates pass |
| INFRA-12 | `build-logic` is first-class code | SATISFIED | `:build-logic:check` in the root build |

### ADR-0029 Review Questions

Asked about each of the seven whole artifacts. Questions 1 and 4 are yes for all. Findings on question 2 and remarks on
question 3 are in the table below. Dependencies run one way (plugin, tasks, measurement and reader, policy and `Ratio`).

Asked again for the whole of `CoverageTiersCheck.kt`: 1 yes; 2 no, for the report-writing lines 35-38, which the pending
todo about one helper file for build-logic task reports owns, and for the Info row on line 41; 3 yes (only the plugin
uses the task, and nothing it uses names it); 4 yes.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK`, placeholder or `@Suppress` in the seven files; no line over 120 characters.

| File | Line | Finding | Severity |
| ---- | ---- | ------- | -------- |
| `build-logic/.../coverage/CoverageTiersCheck.kt` | 41 | The failure message repeats "the bounds only move up" of `CoverageTiers.kt:17`, with its decision ID. Moved text, present at `b016fc60` (question 2) | Info |
| `CoverageMeasurement.kt`, `Ratio.kt`, `CoverageSummary.kt` | 7, 28, 14 | KDoc mentions a user ("the summary table", "the job summary of CI"); moved text (question 3) | Info |
| `build-logic/src/main/kotlin/courses.coverage.gradle.kts` | 12-15 | The plan's step 7 also had a pointer to the KDoc of `CoverageTiersCheck` for why the high tier is not a Kover rule; the comment has none. No must-have needs it | Info |

Resolved by `c3a00ec5`: the second copy of the policy rules in `TESTING.md`, the Kover version in the KDoc of
`CoverageTiersCheck`, the old citation in `CONVENTIONS.md`, the missing `CoverageSummary.kt` in the report-helper todo,
and the follow-up places `governance/governed-paths.txt:191-194` and `.planning/codebase/STRUCTURE.md:113`.

### Human Verification Required

None. The one item the SUMMARY marks for judgment (D3, the plugin comment copies no rule) was judged by reading the
comment.

### Gaps Summary

No gaps. The goal is achieved.

---

_Verified: 2026-12-26T00:59:25Z_
_Verifier: Claude (gsd-verifier)_
