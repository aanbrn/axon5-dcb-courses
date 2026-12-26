---
phase: quick-261226-k9m
plan: 01
subsystem: docs
tags: [upstream, axon-framework, kotlin-value-class, UP-0004]

requires: []
provides:
  - UP-0004 sections on the new description of AxonIQ/AxonFramework#5387, the answer on #5421, the held comment on
    #3761 and the two probed ideas
  - A pending todo that waits for a pull request or a started design for #3761
  - The completed todo on the Kotlin property access strategy, settled by #4995
affects: [U1, U2, U3, UP-0004]

actuals:
  tokens: 5238
  tasks: 3
  commits: 3

plan_head_before: 9950580c39a9be9fbf2cac895fe1f3ca011b8031
plan_head_after: 43ce1b6dc3f63f78463de55415f9018f717c996b
commits: 3

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/pending/2026-12-26-check-a-pull-request-for-axonframework-3761-against-stored-t.md
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/completed/2026-12-24-check-and-report-the-kotlin-property-access-strategy-failure.md

key-decisions:
  - "The blocks of the plan were copied as written; no sentence differs from them"
  - "The severity `minor` of the new #3761 todo is a proposal that the author has not confirmed"

requirements-completed: [UPS-01, UPS-03]

coverage:
  - id: D1
    description: "UP-0004 holds the published description of #5387 and the reply on #5421 equal to the live texts, and the held draft byte for byte"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "first <automated> command of Task 1, Task 2 and Task 3 in 261226-k9m-PLAN.md"
        status: pass
    human_judgment: false
  - id: D2
    description: "UP-0004 tells what was said, what was held back and why, and marks the superseded passages"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "block presence check, third <automated> command of Task 3 in 261226-k9m-PLAN.md"
        status: pass
    human_judgment: true
    rationale: "The attributions to the author and to the session, such as the objection of 2026-12-24, rest on session knowledge that no command checks"
  - id: D3
    description: "The new todo and its row in the work plan name the condition to return to #3761"
    verification: []
    human_judgment: true
    rationale: "The condition is a proposal of the session and the severity `minor` is a proposal; both are the author's to confirm"
  - id: D4
    description: "The todo on the property access strategy is completed with an Outcome on #4995"
    verification:
      - kind: other
        ref: "second <automated> command of Task 3 in 261226-k9m-PLAN.md"
        status: pass
    human_judgment: false

duration: 14min
completed: 2026-12-26
status: complete
---

# Quick task 261226-k9m: records of the value-class ids upstream Summary

**UP-0004 now holds what happened in AxonIQ/AxonFramework on the value-class ids up to 2026-12-26, including the comment
on #3761 that was held back and the condition that brings it back.**

## Performance

- **Duration:** about 14 min
- **Started:** 2026-12-26T07:59:44Z
- **Completed:** 2026-12-26T08:13:24Z
- **Tasks:** 3
- **Files changed:** 4 (the completed todo counted once)

## Accomplishments

- UP-0004 has four new sections: the new description of #5387, the answer on #5421, the comment on #3761 that was not
  posted, and the two ideas that were probed and not proposed.
- The superseded passages say so where they stand, and none asks for a separate warning on #3761.
- A pending todo waits for a pull request or a started design for #3761. The work plan names the same condition, the
  condition of #5421 and the findings that the rework of #5387 takes in.
- The todo on the Kotlin property access strategy is completed: #4995 fixed the failure upstream.

## Task Commits

1. **Task 1: the answer on #5421** - `8e323d7e` (docs)
2. **Task 2: the held comment on #3761** - `7496ff6b` (docs)
3. **Task 3: the description of #5387 and the settled todo** - `43ce1b6d` (docs)

SUMMARY.md, STATE.md and PLAN.md are left to the orchestrator.

## Decisions Made

- The severity `minor` of the new todo is a proposal of the planner; the author has not confirmed it.

## Deviations from Plan

None in the content: every block is in its place as written, and no block in the plan was corrected.

A joined paragraph was wrapped with the link text kept on one line, as the record writes links. Some lines of the
standalone blocks are 121 or 122 columns wide. They are copied as the plan gives them; no check measures Markdown line
width, and the record already had such lines.

## Upstream threads

Read with GET requests at about 07:59Z and again at 08:03Z on 2026-12-26. No thread moved since the planning:

- #5421: open, `Priority 4: Would`, Release 5.8.0, assigned to `aanbrn`, last comment 8087164645.
- #3761: open, Release 5.7.0, no assignee, last comment of 2025-10-13. Its timeline cross-references pull requests
  #5374 and #5387, which are for #5328, and none for #3761.
- #5387: open at `241723f188`, updated at 06:27:24Z, no comment or review of `smcvb`.
- #5392: open at `130a8a4522`. `smcvb` requested changes on 2026-12-24 and the author answered the same day, with no
  event after that.
- #4995: merged as `652735362f`; neither `axon-5.4.3` nor the head of #5387 contains the merge.

Nothing was posted or pushed.

## Verification

| Command                                                                                                  | Result                         | Commit                    |
| -------------------------------------------------------------------------------------------------------- | ------------------------------ | ------------------------- |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain`                                 | `BUILD SUCCESSFUL`             | content of each of the 3  |
| `mise x -- scripts/lint.sh typos vale editorconfig latin-script link-cycles link-anchors`                | 6 passed, 0 failed             | content of each of the 3  |
| The `<automated>` commands of Task 1, 2 and 3 that compare texts, hashes, blocks and the completed todo | all exit 0                     | content of their commits  |
| `mise x -- scripts/lint.sh`                                                                              | exit 0, 18 passed, 0 failed    | `43ce1b6d`                |

The `claude-md` step passed in this worktree. Vale reports 3 first-person warnings in `docs/agent-skills-survey.md`,
a file this task does not touch. No Kotlin or Gradle file changed, so Qodana does not apply.

The probes that the records cite were not run again. The two probe reports were compared with the block on the two
ideas, and the review files with the version numbers and round counts.

## Issues Encountered

None.

## Next Phase Readiness

`origin/main` is one commit ahead (#330) and also edits the work plan. A read-only `git merge-tree` of the two heads
reports no conflict.

## Self-Check: PASSED

The record, the work plan, both todos and the commits `8e323d7e`, `7496ff6b` and `43ce1b6d` were found.
