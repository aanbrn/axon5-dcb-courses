---
phase: quick-261225-usv
verified: 2026-12-25T16:41:23Z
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
covered_digest: "v4:sha256:b17d78f7a1519e8de38e81a4293d79eecb1741e099ddf84e533000ca335b370d"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261225-usv: Reduce CoverageTiers.kt to the coverage policy, Verification Report

**Goal:** `CoverageTiers` holds only the coverage policy, the reader, the measurement and each task have a file of their
own, the plugin comment cites the policy instead of copying it, and the coverage gate behaves as before.
**Verified:** 2026-12-25T16:41:23Z on HEAD `ec795131359735691a28c58f2ed8629d1ae85be6`
**Status:** passed
**Re-verification:** No, initial verification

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
| 7   | Every file of the coverage package is governed as before | VERIFIED | `governance/governed-paths.txt:196` and `.claude/settings.json:58` cover `coverage/**`; all six files are tracked through `.gitignore:117`; `:checkClaudeAskRules` ran in the root build |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

The line multiset of the old `CoverageTiers.kt` against the six new files differs only in: the split headers and imports,
`internal`/`private` visibility, the reworded KDoc, the `CoverageTiers.` qualifiers, the two calls of the tasks, and the
removed `replace('/', '.')` of `matchesAny` (the reader already converts, `KoverXmlReport.kt:31`). Every message and
table string is unchanged.

### Required Artifacts and Key Links

- `gsd-tools query verify.artifacts`: 7/7 passed (rc 0). All are wired: the plugin registers both tasks, the tasks call
  the measurement and the reader.
- `gsd-tools query verify.key-links`: 5/5 verified (rc 0).
- `gsd-tools query verify.commits bcb503d1 9eb67546`: both valid. No later commit touches the coverage package, the
  plugin or the coverage test.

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

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK`, placeholder or `@Suppress` in the seven files; no line over 120 characters.

| File | Line | Finding | Severity |
| ---- | ---- | ------- | -------- |
| `.planning/codebase/TESTING.md` | 494-497 | Second copy of the policy rules (bounds only move up, exclusions by pattern with reason and their list in short, no exclusion annotation, no coverage bought without assertions), outside the files of the task. Predates the item, is still true, and is not among the follow-up places | Warning |
| `build-logic/.../coverage/CoverageTiersCheck.kt` | 18 | The KDoc copies the Kover version `0.9.11`, owned by `gradle/libs.versions.toml:10`; a version update leaves it stale (question 2). Moved text, not new; the plan's question table does not name it | Warning |
| `.planning/codebase/CONVENTIONS.md` | 445-449 | The example of "a build-logic task over the tool's report" cites `CoverageTiers.kt` and the plugin; the task now lives in `CoverageTiersCheck.kt`. The sentence stays true, the SUMMARY does not list it as a follow-up place | Info |
| `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md` | 35 | The list of report writers names `CoverageTiersCheck.kt:35-38` but not the same statements of `CoverageSummary.kt:31-34` (also not listed before the split) | Info |
| `CoverageMeasurement.kt`, `Ratio.kt`, `CoverageSummary.kt` | 7, 28, 14 | KDoc mentions a user ("the summary table", "the job summary of CI"); moved text (question 3) | Info |
| `build-logic/src/main/kotlin/courses.coverage.gradle.kts` | 12-15 | The plan's step 7 also had a pointer to the KDoc of `CoverageTiersCheck` for why the high tier is not a Kover rule; the comment has none. No must-have needs it | Info |

The follow-up places of the SUMMARY were checked: `governance/governed-paths.txt:191-194` and
`.planning/codebase/STRUCTURE.md:113` are indeed out of date and listed.

### Human Verification Required

None. The one item the SUMMARY marks for judgment (D3, the plugin comment copies no rule) was judged by reading the
comment.

### Gaps Summary

No gaps. The goal is achieved.

---

_Verified: 2026-12-25T16:41:23Z_
_Verifier: Claude (gsd-verifier)_
