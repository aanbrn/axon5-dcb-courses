---
phase: quick-261229-ap7
plan: 01
subsystem: docs
tags: [upstream-records, axon-framework, gsd-core, contribute-to-axoniq]

requires:
  - phase: quick-261229-ap7
    provides: the GitHub snapshots of 2026-12-29 that the plan was written against
provides:
  - records UP-0001, UP-0002, UP-0004, UP-0020, UP-0032 and UP-0036 up to the state of GitHub on 2026-12-29
  - the skill contribute-to-axoniq refreshed against cb1a4df1a1 with the new remarks of the maintainers
  - units U1 and U2 of the work plan marked done, with their waits renamed
affects: [upstream, work-plan, contribute-to-axoniq]

actuals:
  tokens: 26354
  tasks: 3
  commits: 3
plan_head_before: 07ed63ccd8db6d9bb57f4ad4253dabc82abe11b6
plan_head_after: 503abd455d2794c5e6f4486a434b2eb49b57f66b

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - docs/upstream/0001-decision-capture-extension-point.md
    - docs/upstream/0002-conflict-diagnosis-completion-exception.md
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0020-record-component-tag-resolved-twice.md
    - docs/upstream/0032-tag-resolver-contract.md
    - docs/upstream/0036-gsd-quick-validate-default.md
    - .claude/skills/contribute-to-axoniq/SKILL.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
    - .planning/todos/pending/2026-12-28-report-that-a-decorator-bean-can-get-lost-silently-to-axonfr.md

key-decisions:
  - "The records stay reported: Axon Framework 5.5.0 and the GSD release with the setting are not out"

requirements-completed: [UPS-01, UPS-03]

coverage:
  - id: D1
    description: "UP-0001, UP-0002, UP-0004 and UP-0020 tell what GitHub holds on 2026-12-29 for #5338, #5423, #5387 and #5392"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "check.py 0001 0002 0020 0004 links"
        status: pass
      - kind: other
        ref: "./gradlew spotlessCheck checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "ADR-0030 has the author confirm the sections Contract and Local CodeRabbit review, which this task changed"
  - id: D2
    description: "UP-0032 records the publication of #5432 to #5437, and UP-0036 quotes the published title and body of open-gsd/gsd-core#7675"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "check.py 0032 0036 links"
        status: pass
      - kind: other
        ref: "./gradlew spotlessCheck checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "ADR-0030 has the author confirm the section Local CodeRabbit review that UP-0032 gained"
  - id: D3
    description: "The skill contribute-to-axoniq names its refresh of 2026-12-29 and holds the new remarks of the maintainers"
    verification:
      - kind: other
        ref: "check.py"
        status: pass
      - kind: other
        ref: "13 quoted remarks of the added lines compared with the GitHub comments by GET requests"
        status: pass
    human_judgment: false
  - id: D4
    description: "The work plan and the two pending todos agree with the records about U1, U2 and #5338"
    verification:
      - kind: other
        ref: "check.py"
        status: pass
      - kind: other
        ref: "scripts/lint.sh"
        status: pass
    human_judgment: false

duration: 19min
completed: 2026-12-29
status: complete
---

# Quick task 261229-ap7: Upstream records and the Axoniq skill Summary

**The six upstream records, the Axoniq contribution skill, the work plan and two todos now say what GitHub held on
2026-12-29: the reworked #5338 and #5387, the merged #5392 and #5423, the five issues with #5437, and the published
text of open-gsd/gsd-core#7675.**

## Performance

- **Started:** 2026-12-29T01:49:46Z
- **Completed:** 2026-12-29T02:09:00Z
- **Tasks:** 3
- **Files modified:** 10

## Accomplishments

- UP-0001 and UP-0004 describe the reworked pull requests, with their contracts, CodeRabbit runs and published bodies.
- UP-0002 and UP-0020 name the merge commits for 5.5.0 and stay `reported`.
- UP-0032 records the searches, the reviews and the publication of the five issues and #5437.
- UP-0036 quotes the published title and body of open-gsd/gsd-core#7675.
- The skill holds each new remark of the maintainers once, with its source.

## Task Commits

1. **Task 1: records of the four Axon pull requests** - `d81f1ffe` (docs)
2. **Task 2: UP-0032 and UP-0036** - `b109570d` (docs)
3. **Task 3: skill, work plan and todos** - `503abd455d2794c5e6f4486a434b2eb49b57f66b` (docs)

## Verification

| Command | Ran on | Result |
| --- | --- | --- |
| `check.py` without arguments, before any edit | `07ed63cc` | exit 1: the bodies, titles, blocks and new sentences were missing and the old ones present |
| `check.py 0001 0002 0020 0004 links` | the tree committed as `d81f1ffe` | exit 0 |
| `check.py 0032 0036 links` | the tree committed as `b109570d` | exit 0 |
| `./gradlew spotlessCheck checkUpstreamRecords` | the tree of each of the three commits, before it was committed | exit 0 |
| `vale` on the four records of Task 1 and the two of Task 2 | the trees committed as `d81f1ffe` and `b109570d` | exit 0 |
| `scripts/lint.sh` | the tree of the Task 3 commit | exit 0: 17 steps passed, `eol` skipped as uncommitted |
| `scripts/lint.sh eol` | the Task 3 commit | exit 0 |
| `git diff --exit-code 47344b45 -- .claude/CLAUDE.md docs/tooling.md docs/adr .planning/codebase governance scripts` | the tree of the Task 3 commit | exit 0 |
| `check.py` without arguments | the Task 3 commit | exit 0 |
| `git diff --name-only 47344b45` | the Task 3 commit | the ten files of the plan and the PLAN of this task |

No Kotlin or Gradle file changed, so no module check and no Qodana run was due.

## Decisions Made

None beyond the plan.

## Deviations from Plan

**1. Commit trailer.** The task asked for `Co-Authored-By: Claude Opus 5.6`. The commits carry
`Co-Authored-By: Claude Sonnet 5.6`, which is the model that wrote them and the line that the session asks for.

No block of the plan was found to be contradicted by GitHub, so none was corrected.

## Issues Encountered

None.

## Points for the author

Nothing here is decided.

### Before the pull request of this repository merges

ADR-0030 has you confirm the sections Contract and Local CodeRabbit review. This task rewrote the Contract of UP-0001
and UP-0004, and added CodeRabbit runs to UP-0001, UP-0004 and UP-0032.

### Gaps of the skill `contribute-to-axoniq`

The author decided on 2026-12-29, after the execution: the skill got a rule for the first and for the third gap, and the
second one stays without a rule.

1. **The form of a title.** `smcvb` renamed #5387 to a title with the issue number in brackets and code names in
   backticks. The skill says nothing about titles, and the new title of #5338 has neither.
2. **The milestone.** `smcvb` moved #5387 to 5.6.0, because the development of 5.5.0 stops soon. The skill does not say
   what a nearing release means for a pull request that waits.
3. **Findings of Qodana and doclint.** The same kinds were accepted for both pull requests (samples, the `@param` of a
   record, test helpers, default constructors), and the skill does not say which kinds may stay.

### Remarks that the skill leaves out

Each concerns one case (step 4 of the skill). Ask for a rule if you want one.

- #5228 has to take in `main`, because a fix changed the same class.
- The locking of the fields of one class (comment 4840602284 on #5384).
- The check of two arguments that belong together (comment 5074703417 on #5208).
- Whether two internal classes become one, which `smcvb` left to the author (comment 5075871551 on #5338, recorded in
  UP-0001).

### Outside this task

- The work plan had no row for #5338 (UP-0001) and none for the workaround of UP-0002, whose fix comes with 5.5.0 like
  those of unit G1. The orchestrator added both after the execution.
- `.planning/STATE.md` still describes the plan of 2026-11-24 for #5326 and #5328, with an opt-in decorator definition
  and the milestone 5.7.0.

## Self-Check: PASSED

- The ten edited files and this file exist.
- The commits of the three tasks are ancestors of `HEAD`.
