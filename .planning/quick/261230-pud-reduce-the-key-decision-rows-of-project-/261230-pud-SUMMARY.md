---
phase: quick-261230-pud
plan: 01
subsystem: planning
tags: [key-decisions, adr, one-owner]

requires: []
provides:
  - "Twelve Key Decision rows of .planning/PROJECT.md name the ADR that gives the reason instead of retelling it"
affects: [planning]

actuals:
  tokens: 3539
  tasks: 1
  commits: 1
plan_head_before: 00c7d4b1919b3480a1db34476762390ff742e294
plan_head_after: 02efa28ac121f227404dae00ba05d386819a6bb5

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md
  modified:
    - .planning/PROJECT.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "A Key Decision row whose reason an ADR gives holds the ADR id in its Rationale cell"

patterns-established: []

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "Twelve Key Decision rows name their ADR instead of retelling it, and the other 29 rows are unchanged"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "plan verify 1: the row patch applies in reverse"
        status: pass
      - kind: other
        ref: "plan verify 2: every quote of the proof table stands in its ADR, 41 rows of three cells"
        status: pass
      - kind: other
        ref: "plan verify 3: 12 lines replaced in .planning/PROJECT.md and no other line touched"
        status: pass
    human_judgment: false
  - id: D2
    description: "The todo lies in completed with its outcome, and unit F9 of the work plan has its done line"
    verification:
      - kind: other
        ref: "git show --stat --no-renames 02efa28a"
        status: pass
    human_judgment: false
  - id: D3
    description: "The whole lint passes on the task commit, and generate-claude-md leaves .claude/CLAUDE.md as it is"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh, run as its two halves"
        status: pass
    human_judgment: false

duration: 12min
completed: 2026-12-30
status: complete
---

# Quick Task 261230-pud: Key Decision rows name their ADR Summary

**Twelve Key Decision rows of `.planning/PROJECT.md` now hold the decision and the ADR id, and the reason is told by the
ADR alone.**

## Performance

- **Duration:** about 12 min
- **Started:** 2026-12-30T12:08:49Z
- **Completed:** 2026-12-30T12:19:53Z
- **Tasks:** 1
- **Files modified:** 3 (the todo counted once, as a move)

## Accomplishments

- In eleven rows the Rationale cell holds only the id of the ADR, and the row on upstream-first lost the half of its
  reason that ADR-0013 gives. The reasons that no ADR gives stay in the table.
- The todo is closed with its outcome, and unit F9 of the work plan has its done line.
- No decision changed. One outcome cell lost a clause: the governance row no longer says when ADR-0003 is to be
  revisited, which the record states itself.

## Task Commits

1. **Task 1: Reduce the twelve rows, close the todo and mark unit F9 done** - `02efa28a` (docs)

## Verification

All four verify commands of the plan ran on `02efa28a`.

| Command                                                                   | Result                                                      |
| ------------------------------------------------------------------------- | ----------------------------------------------------------- |
| Verify 1: `diff rows` block through `git apply --unidiff-zero --reverse --check` | exit 0                                               |
| Verify 2: `python quotes` block, `grep -cx '25 quotes found'`             | 1, exit 0                                                   |
| Verify 3: `git diff --numstat` of `.planning/PROJECT.md` against the merge base 4d94a7d1 | 12 added and 12 deleted, exit 0              |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`              | exit 0, `lint summary: 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation`                     | exit 0, `lint summary: 1 step, 1 passed, 0 failed, 0 skipped, 0 partial` |

Before the cut, on `00c7d4b1`, verify 2 already held, and verify 1 and verify 3 failed as the plan expects. The `claude-md`
step of the lint passed, so `generate-claude-md` leaves `.claude/CLAUDE.md` unchanged. No Gradle build and no Qodana run,
as the plan says.

## Review questions of ADR-0029 for `.planning/PROJECT.md`

1. **One purpose:** yes. It is the project context that GSD reads.
2. **Each rule written only here:** no. The row on the `Coming from aggregates` sections still tells in its Outcome that
   the reader test was removed on 2026-12-12, which ADR-0044 decides and tells. The same row names the shape check and
   the author's reading, which ADR-0044 decides too. That is outside this task, as the plan says. A row that names an ADR
   still states its decision line, which the record states as well: the form that the todo asks for.
3. **Links point to owners:** yes. The file holds no Markdown link and no path to a record, only ids, and the
   `link-cycles` step passed.
4. **The name states the purpose:** yes. GSD prescribes it.
5. **Place:** yes. Nothing is added or moved. Each cut reason already stood in the record that its row names, which verify
   2 reads, and the readers of the table (the GSD workflows and the documents that cite a row by name) find the same
   columns and the same 41 rows.

The answer to question 2 rests on the Key Decisions table. The other sections of the file were not compared with their
possible owners.

## Decisions Made

None beyond the plan.

## Deviations from Plan

None in the changed texts. The fourth verify command ran as its two halves side by side, as the dispatch of this task
asked, which together are the whole lint. STATE.md, ROADMAP.md and REQUIREMENTS.md are left to the orchestrator.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

- The completed todo, `.planning/PROJECT.md` and the work plan note are in `02efa28a`, and the pending todo is gone.
- `02efa28a` is an ancestor of HEAD.
