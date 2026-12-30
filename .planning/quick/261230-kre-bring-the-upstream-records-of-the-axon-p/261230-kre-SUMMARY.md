---
phase: quick-261230-kre
plan: 01
subsystem: docs
tags: [upstream, axon-framework, records]

requires:
  - phase: quick-261229-ap7
    provides: the upstream records and the work plan as of the morning of 2026-12-29
provides:
  - UP-0001, UP-0004 and UP-0032 as of 2026-12-30
  - waits rows without merges that have happened, and the closed todo on the contract of AnnotationBasedTagResolver
affects: [upstream follow-up, work plan]

actuals:
  tokens: 5475
  tasks: 2
  commits: 2

commits: 2
plan_head_before: c512a9c971f0dfd4519f148c19758727bfec96da
plan_head_after: 49f9149bd99f69a2acd95564d180a639888aab90

key-files:
  created:
    - .planning/todos/completed/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
  modified:
    - docs/upstream/0001-decision-capture-extension-point.md
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0032-tag-resolver-contract.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "None - followed plan as specified"

requirements-completed: [UPS-01, UPS-03]

coverage:
  - id: D1
    description: "UP-0001 records the review of 2026-12-29, the fix 54954cdf25, both replies, runs 20 and 21 and what #5338 waits for"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "check `published` of the plan against the snapshots; ./gradlew checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "The author confirms the sections Contract and Local CodeRabbit review before the merge (ADR-0030)"
  - id: D2
    description: "UP-0004 records the contract at 88e376f211, KT-92977, runs 29 and 30, the push that takes in #5439 and the current body"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "check `published` of the plan against the snapshots; ./gradlew checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "The author confirms the sections Contract and Local CodeRabbit review before the merge (ADR-0030)"
  - id: D3
    description: "UP-0032 says that #5439 and #5440 are merged and the five issues closed, and stays reported until a release"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "git apply -R --check of the patch `records`; ./gradlew checkUpstreamRecords"
        status: pass
    human_judgment: false
  - id: D4
    description: "The waits rows of UP-0032 and U2 name no merge that has happened"
    verification:
      - kind: other
        ref: "git apply -R --check of the patch `planning`; scripts/lint.sh"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo on the contract of the resolver lies under completed with the reason, and no copy is left under pending"
    verification:
      - kind: other
        ref: "git diff --name-status -M a22f1b52 HEAD shows the rename"
        status: pass
    human_judgment: false

duration: 16min
completed: 2026-12-30
status: complete
---

# Quick Task 261230-kre: Upstream records of the Axon pull requests Summary

**UP-0001, UP-0004 and UP-0032 now end on 2026-12-30: the review of #5338 with its fix and replies, the push of #5387 that takes in #5439, and the merged event tag fixes that wait for a release.**

## Performance

- **Duration:** 16 min
- **Started:** 2026-12-30T08:16:29Z
- **Completed:** 2026-12-30T08:32:19Z
- **Tasks:** 2
- **Files modified:** 5, one of them moved

## Accomplishments

- The three records name what is published, answered, merged and awaited, and all three stay `reported`.
- The work plan no longer waits for the merge of #5439, and the todo on the contract of the resolver is closed.
- Both patches of the plan applied as they stand.

## Task Commits

1. **Task 1: Bring UP-0001, UP-0004 and UP-0032 to 2026-12-30** - `e719da79` (docs)
2. **Task 2: Bring the waits rows in line, close the todo and run the full lint** - `49f9149b` (docs)

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

No snapshot contradicts a text of the plan. Two points for the reader:

- UP-0004 says what `88e376f211` adds about arrays and `Optional`s. The commit also changes "once per event" to "once
  per resolution" in a Javadoc and drops "or an enum entry" from a KDoc comment, which the sentence does not mention.
- `facts.md` of the snapshots dates the push of #5387 to 23:48Z, the time of the commits. The record says 23:50Z, when
  the CI of the push started according to `pr-5387.json`.

`.planning/STATE.md` still links the todo under `pending` until the orchestrator does the block `after_the_merge`.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| `git apply -R --check` of the patch `records` | exit 0 | `e719da79`, `49f9149b` |
| check `published` of the plan (`python3 -I -`) | `not in the records: []`, exit 0 | `e719da79`, `49f9149b` |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain --no-watch-fs` | BUILD SUCCESSFUL | `e719da79`, `49f9149b` |
| `mise x -- scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles` | 6 steps, 6 passed | `e719da79` |
| `git apply -R --check` of the patch `planning` | exit 0 | `49f9149b` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 18 steps, 18 passed | `49f9149b` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step, 1 passed | `49f9149b` |
| `git diff --name-status -M a22f1b52 HEAD` | the four edited files, the rename and the PLAN | `49f9149b` |

Vale reports 0 errors and 5 warnings, all in files that this task does not change. Qodana did not run, because no code
changed.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

The author confirms the sections Contract and Local CodeRabbit review of UP-0001 and UP-0004 before the merge
(ADR-0030). The block `after_the_merge` of the plan is left to the orchestrator.

---
*Quick task: 261230-kre*
*Completed: 2026-12-30*

## Self-Check: PASSED

The five files of the tasks exist, the pending copy of the todo is gone, and `e719da79` and `49f9149b` are ancestors of
HEAD.
