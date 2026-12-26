---
phase: quick-261225-usv
plan: 01
subsystem: tooling
tags: [build-logic, kover, coverage, adr-0029]

requires: []
provides:
  - CoverageTiers.kt holds the coverage policy alone
  - One file each for the Kover report reader, the ratio, the measurement and the two coverage tasks
affects: [build-logic, coverage gate]

actuals:
  tokens: 8023
  tasks: 2
  commits: 2
plan_head_before: 3b92ad4c1e3617dd884bf3135f9b26dcc63d213d
plan_head_after: 9eb675461667e9cc1be7e5fea0045e9edd20ac72

tech-stack:
  added: []
  patterns:
    - "A policy object holds values and rules; the reader, the measurement and each task have their own file"

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/KoverXmlReport.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/Ratio.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageSummary.kt
    - .planning/todos/completed/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
    - build-logic/src/main/kotlin/courses.coverage.gradle.kts
    - .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md

key-decisions:
  - "The order of the two scopes and the second application of the exclusions are each stated only in the KDoc of CoverageMeasurement.measure"

requirements-completed: [TEST-08, INFRA-12]

coverage:
  - id: D1
    description: "CoverageTiers.kt holds only the policy, with every bound, pattern and reason unchanged, and each other file of the package has one purpose"
    requirement: "TEST-08"
    verification:
      - kind: other
        ref: "file-list and grep gates of Task 1 (verify: one purpose per file)"
        status: pass
      - kind: other
        ref: "diff of the policy code lines against b016fc60 (verify: every bound, pattern and reason unchanged)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The coverage gate behaves as before on the fixture reports and on the merged report of the backend"
    requirement: "TEST-08"
    verification:
      - kind: integration
        ref: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersFunctionalTest.kt (10 tests)"
        status: pass
      - kind: other
        ref: "./gradlew :koverVerify :checkCoverageTiers :coverageSummary"
        status: pass
    human_judgment: false
  - id: D3
    description: "The comment of courses.coverage.gradle.kts names the two scopes and cites CoverageTiers instead of copying the policy"
    requirement: "INFRA-12"
    verification:
      - kind: other
        ref: "grep gate of Task 1 (verify: the plugin copies no bound)"
        status: pass
    human_judgment: true
    rationale: "The grep proves that no percentage is copied. That the comment restates no exclusion and no rule is judged by reading it."
  - id: D4
    description: "The todo of this item is closed and the report-helper todo cites the moved lines"
    verification:
      - kind: other
        ref: "verify commands of Task 2"
        status: pass
    human_judgment: false

duration: 15min
completed: 2026-12-25
status: complete
---

# Quick 261225-usv: Reduce CoverageTiers.kt to the coverage policy Summary

**`CoverageTiers.kt` now holds only the bounds, class patterns, exclusions and their rules; the Kover report reader,
the measurement and the two tasks have files of their own, and the plugin comment cites the policy.**

## Performance

- **Duration:** 15 min
- **Started:** 2026-12-25T15:45:50Z
- **Completed:** 2026-12-25T16:01:17Z
- **Tasks:** 2
- **Files:** 9 (7 build-logic sources, 2 todos)

## Accomplishments

- `CoverageTiers.kt` has no import and no function. The policy code lines are identical to those at b016fc60.
- `KoverXmlReport` alone knows the report format and alone uses `parseSecurely` in the coverage package.
- `CoverageMeasurement` alone decides which class counts toward which scope.
- The coverage gate passes on the backend: whole backend 97.5 % lines and 90.0 % branches, high tier 98.1 % lines and
  90.0 % branches.

## Task Commits

1. **Task 1: split CoverageTiers.kt by purpose** - `bcb503d1` (refactor)
2. **Task 2: close the todo and repoint the report-helper todo** - `9eb67546` (docs)

## Decisions Made

Two remarks of the plan check, applied while writing the comments:

- "Whole backend first, high tier second" stands only in the KDoc of `CoverageMeasurement.measure`, which produces the
  order. The KDoc of `CoverageSummary` says "each scope".
- "Kover removes the excluded classes" stands only in the same KDoc (planning decision 7). The sentence about Kover's
  filter is not in the plugin comment.
- The KDoc of `CoverageSummary` ends at "The task never fails on coverage.", with no link to `CoverageTiersCheck`.

## Deviations from Plan

- The plan's text for the plugin comment and for the KDoc of `CoverageSummary` was changed as the two remarks above
  require. No code behaviour differs from the plan.
- Both commits end with `Co-Authored-By: Claude Sonnet 5.6`, not the `Claude Opus 5.6` line of the executor brief,
  because Sonnet 5.6 is the model that wrote them.

## Issues Encountered

The first `spotlessCheck` failed on two ktfmt wrappings (`CoverageMeasurement.matchesAny` and two KDoc blocks of
`KoverXmlReport.kt`). Both were fixed with Edit before the commit, without `spotlessApply`, and the check passed.

## Verification

Task 1, on the staged content that became `bcb503d1`:

- `docker info`: succeeded (precondition).
- Grep gate "one purpose per file": `verify: one purpose per file`.
- Diff gate against b016fc60: `verify: every bound, pattern and reason unchanged`.
- Grep gate on the plugin: `verify: the plugin copies no bound`.
- `mise x -- ./gradlew spotlessCheck :build-logic:functionalTest --tests '*CoverageTiersFunctionalTest' --console=plain`:
  first run `BUILD FAILED` (`:spotlessKotlinCheck`), after the fix `BUILD SUCCESSFUL in 28s`, 10 tests, 0 failures.
- `mise x -- ./gradlew :build-logic:check --console=plain`: `BUILD SUCCESSFUL in 7m 57s`.
- `mise x -- ./gradlew build --console=plain`: `BUILD SUCCESSFUL in 3m 37s`, with `checkClaudeAskRules`, both
  architecture suites, `:koverVerify` and `:checkCoverageTiers`.
- `mise x -- ./gradlew :koverVerify :checkCoverageTiers :coverageSummary --console=plain`: `BUILD SUCCESSFUL in 2s`;
  the table lists "Whole backend" and then "High tier", each at or above its bounds.
- Tracer gate, re-run on `bcb503d1`: the three gates above and `BUILD SUCCESSFUL in 2s` (tests up to date).

Task 2, on the content that became `9eb67546`:

- Gate "the todo is closed": `verify: the todo is closed`.
- Gate on the citations: `verify: the todo cites the lines that write the report` (lines 35-38, as planned).
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest
  --console=plain`: `BUILD SUCCESSFUL in 2s`.

Not run by this item: `scripts/qodana.sh` (the orchestrator runs it once on the merged branch) and
`mise x -- scripts/lint.sh` (before the push).

## Follow-up places

These lines lie in hot files and were not changed. One follow-up task applies them after both lanes merge. Nothing here
breaks the build.

- `governance/governed-paths.txt:191-194`: the comment above the coverage entries says that `courses.coverage` "lists
  the excluded classes", which only `CoverageTiers` does, and that an edit to "either" of two files can weaken the gate.
  Needed: `courses.coverage` applies the aggregated Kover verification and registers the tier check that `check` and CI
  run; in the coverage package `CoverageTiers` holds the bounds, the high-tier class patterns and the exclusions with
  their reasons, and the other files read the Kover report, measure the scopes and fail the check, so an edit to any one
  of them alone can lower a bound, add an exclusion, pass without evaluating or drop the tier check while CI stays
  green. The entries on lines 195 and 196 stay.
- `.planning/codebase/STRUCTURE.md:113`: it describes `coverage/` as "the coverage tiers". Needed: the coverage policy,
  the reader and the measurement of the Kover report, and their two tasks.

Checked by planning and still true: `.github/workflows/ci.yml:98-105` and `:156-159` (task names),
`.claude/skills/verify-before-commit/SKILL.md:62` (task names), `docs/adr/0010-test-levels-as-jvm-test-suites.md:60`
and `:88-91`, `.planning/codebase/STACK.md:114-116`, `.planning/codebase/CONVENTIONS.md:43-44` and `:445-449`,
`.planning/codebase/TESTING.md:483-505` and `.gitignore:114-118`. The finished plans, summaries and notes that name
`CoverageTiers.kt` are history and stay. The Pending Todos list of `.planning/STATE.md` still names the closed todo; the
orchestrator regenerates it.

## Known Stubs

None.

## Next Phase Readiness

The changed build-logic files are governed, so the merge asks the author and the pull request needs the
`governance-approved` label.

## Self-Check: PASSED

The seven files named above exist, and `bcb503d1` and `9eb67546` are ancestors of HEAD.
