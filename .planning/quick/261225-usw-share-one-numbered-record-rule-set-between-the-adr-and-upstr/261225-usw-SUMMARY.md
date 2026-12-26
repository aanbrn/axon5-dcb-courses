---
phase: quick-261225-usw
plan: 01
subsystem: infra
tags: [build-logic, gradle, governance, adr, upstream-records]

requires: []
provides:
  - NumberedRecordRules, the one owner of the rules an ADR and an upstream record share
  - RecordProblem, the one owner of how both checks report
  - generateUpstreamIndex, the task that writes the index of the upstream records
affects: [E6 Qodana module directories, marker-rule owner todo, shared report helper todo]

actuals:
  tokens: 21449
  tasks: 3
  commits: 3

commits: 3
plan_head_before: 3b92ad4c1e3617dd884bf3135f9b26dcc63d213d
plan_head_after: fb7577855713dbe6fec22bafd526e5a628b41172

tech-stack:
  added: []
  patterns:
    - "One rules class that each kind of numbered record parameterises with its prefix, keys and sections"

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/RecordProblem.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/GenerateUpstreamIndex.kt
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/upstream/0016-detekt-compiler-plugins.md

key-decisions:
  - "The marker rules keep their code; they import STATUS_WORKAROUND_REMOVED from UpstreamRecordRules instead of a copy"

requirements-completed: [INFRA-12]

coverage:
  - id: D1
    description: "Every rule that an ADR and an upstream record share is written once, in NumberedRecordRules.kt"
    requirement: INFRA-12
    verification:
      - kind: other
        ref: "grep gate of task 1: only documents/NumberedRecordRules.kt matches the shared rules"
        status: pass
    human_judgment: false
  - id: D2
    description: "checkAdrs and checkUpstreamRecords report exactly what they reported before"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "AdrCheckFunctionalTest (26) and UpstreamRecordCheckFunctionalTest (29 unchanged cases)"
        status: pass
      - kind: other
        ref: "planted-file comparison, base b016fc60 against fb757785: diff exit status 0, 87 ADR and 65 upstream problems"
        status: pass
    human_judgment: false
  - id: D3
    description: "generateUpstreamIndex writes the index with every run of the check, a failed one included"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "UpstreamRecordCheckFunctionalTest#a failed check still writes the index of the valid records"
        status: pass
    human_judgment: false

duration: 39min
completed: 2026-12-25
status: complete
---

# Quick task 261225-usw: one rule set for the numbered records Summary

**The rules that ADRs and upstream records share now live once in `NumberedRecordRules`, and the upstream index is
written by its own `generateUpstreamIndex` task that `checkUpstreamRecords` is finalized by.**

## Performance

- **Duration:** 39 min
- **Started:** 2026-12-25T15:46:27Z
- **Completed:** 2026-12-25T16:25:53Z
- **Tasks:** 3
- **Files modified:** 15

## Task Commits

1. **Task 1: shared rules** - `91b5bb4c` (refactor)
2. **Task 2: index task** - `5112762b` (refactor)
3. **Task 3: todo and citations** - `fb757785` (docs)

Branch `worktree-agent-a54718439ee7afc6f`. SUMMARY, STATE and PLAN are not committed.

## Comparison of task 1

`diff exit status 0`, with **87** ADR problems and **65** upstream record problems (lines of `adrs.txt` and
`upstream-records.txt`). Measured on the staged content of task 1 (twice, the second time after the KDoc fix) and again
on `fb757785`. Each time the `new` clone's `build-logic` sources equalled the worktree's before the Gradle runs. The
console failure text was identical too. On `fb757785` the index differs from the base in line 3 alone, which now names
`generateUpstreamIndex`, and lists 37 records in both.

The plant script is my own, `plant.sh` under the scratch directory `usw-exec/261225-usw/`. It covers the list of the
plan, including a missing marker and two surplus markers.

## TDD evidence of task 2

The new test ran before the implementation: 30 tests, 1 failed, `Expected SUCCESS but actual was null` on the outcome
of `:generateUpstreamIndex`. After the implementation: 30 tests, 0 failed. The plan asks for one commit, so there is no
separate RED commit.

## Verification

Task 1, on the content of `91b5bb4c` (and repeated on the commit as the tracer gate, all exit 0):

- The `grep -rlE` gate of the plan - `verify: one file implements the shared rules`
- `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkBuildScripts spotlessCheck :build-logic:functionalTest
  --tests '*AdrCheckFunctionalTest' --tests '*UpstreamRecordCheckFunctionalTest' --console=plain` - BUILD SUCCESSFUL,
  26 and 29 tests, 0 failures
- The clone comparison - `diff exit status 0`
- `mise x -- ./gradlew :build-logic:check --console=plain` - BUILD SUCCESSFUL (first run failed, see Deviations)
- `mise x -- ./gradlew build --console=plain` - BUILD SUCCESSFUL in 7m 16s, both architecture suites ran
- `mise x -- scripts/lint.sh typos vale link-cycles link-anchors` - 4 passed, 0 failed

Task 2, on the content of `5112762b`:

- `mise x -- ./gradlew generateUpstreamIndex checkAdrs checkUpstreamRecords checkBuildScripts spotlessCheck
  --console=plain && grep -q '^| UP-0001 | ' build/reports/governance/upstream-index.md` - BUILD SUCCESSFUL, exit 0
- `mise x -- ./gradlew :build-logic:functionalTest --tests '*UpstreamRecordCheckFunctionalTest' --console=plain && grep
  -q ...` - BUILD SUCCESSFUL, 30 tests, the new test is in the report
- `mise x -- ./gradlew :build-logic:check --console=plain` - BUILD SUCCESSFUL in 3m 57s
- `mise x -- ./gradlew build --console=plain` - BUILD SUCCESSFUL in 2m 11s, both architecture suites ran
- `mise x -- scripts/lint.sh typos vale link-cycles link-anchors` - 4 passed, 0 failed (3 Vale warnings in
  `docs/agent-skills-survey.md`, which this item does not touch)

Task 3, on the content of `fb757785`:

- The two checks of the plan on the todo and on the citations - exit 0 (lines 44, 108, 201 and 239)
- `mise x -- scripts/lint.sh typos link-cycles link-anchors` - 3 passed, 0 failed

Qodana and the full `scripts/lint.sh` were not run; the orchestrator runs them.

## Deviations from Plan

**1. [Rule 3 - Blocking] detekt finding in my own KDoc**
- **Found during:** Task 1, `:build-logic:check`
- **Issue:** `OutdatedDocumentation`: the tags of `RecordContent` did not follow the order of the declaration
- **Fix:** reordered the tags
- **Committed in:** `91b5bb4c`

**2. Verify command of task 1 rewritten with literal paths**
- **Found during:** the tracer gate rerun
- **Issue:** a built-in safety check refused `rm -rf "$C/$k/$R"` and nothing of that command ran. Earlier runs of the
  same line had passed.
- **Fix:** as the refusal suggested, the two report directories of the scratch clones are written as literal absolute
  paths; the rest of the command is unchanged

**3. Attribution line**
- The commits end with `Co-Authored-By: Claude Sonnet 5.6`, the line of this session's attribution reminder and the
  model that wrote them, not the `Claude Opus 5.6` of the batch brief.

**Differences from the planner's prototype:** the marker rule keeps `status is $STATUS_WORKAROUND_REMOVED` (the
prototype printed `$status`); `ValidatedRecord` keeps its field order; `renderIndex` and `cell` moved unchanged; the
title-number rule of an ADR sits beside `Metadata`, which keeps its purpose.

## Follow-up places

Not edited. Checked against the final change.

- `.planning/codebase/STRUCTURE.md:113`: `documents/` also holds the generator of the upstream index.
- `.planning/STATE.md:212`: the pending entry of this todo goes.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`:
  - line 336: the entry of this item in unit E5;
  - line 345 (unit E6): `courses.governance.gradle.kts:188-238` becomes `201-251`;
  - line 351, not in the plan: the record front matter is now read by `UpstreamRecordRules.kt`;
  - line 359, not in the plan: `courses.governance.gradle.kts:43,107-108` becomes `44,108-109`.
- `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`: two more report
  writers, `RecordProblem.kt:26-27` and `GenerateUpstreamIndex.kt:41-42` (the plan estimated 24-25 and 37-39).

Still true, nothing to change: `.claude/CLAUDE.md` lines 208 and 290, `.planning/codebase/CONVENTIONS.md` lines 325,
334-335 and 443-444, `.planning/codebase/ARCHITECTURE.md:88`, ADR-0030 lines 177 and 229, `scripts/doctor.sh` lines
948-986 and `governance/governed-paths.txt:183`.

## Known Stubs

None.

---
*Quick task: 261225-usw*
*Completed: 2026-12-25*

## Self-Check: PASSED

The four created files exist and `91b5bb4c`, `5112762b` and `fb757785` are ancestors of `HEAD`.
