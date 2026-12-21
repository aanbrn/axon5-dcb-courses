---
phase: quick-261220-rqq
plan: 01
subsystem: tooling-docs
tags: [agent-skills, survey, ab-trials, adr-0014]
requires: []
provides:
  - docs/agent-skills-survey.md with the verdict of every installed and planned skill, the architecture track and four A/B trials
  - Review criteria 7 to 16 in docs/tooling.md
  - trial directories T1, T3, T4 and T6 with briefs, checklists, raw answers and costs
affects: [follow-up quick task: select-agent-skills, agent_skills wiring, the todo about agent skills]
tech-stack:
  added: []
  patterns: [print-mode A/B trial scored by a quoted checklist]
key-files:
  created:
    - docs/agent-skills-survey.md
    - .planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/
  modified:
    - docs/tooling.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - config/vale/styles/config/vocabularies/Courses/accept.txt
decisions:
  - Four trials ran (T1, T3, T4, T6), one run per arm, nine runs for USD 2.57 in all; no cap was reached and no run was repeated.
  - No candidate showed a gain that one run can carry; the proposed verdict is reject for codebase-design, the Ousterhout mini, receiving-code-review and event-modeling. All of them await the author.
  - writing-for-agents was rejected unmeasured by the author, and T2, T5 and T7 were dropped.
  - The owner of the per-phase re-selection is a new project skill select-agent-skills, created in the follow-up.
metrics:
  duration: about 3 hours of wall clock over two sessions
  completed: 2026-12-20
status: complete
commits: 2
plan_head_before: 12556f0c96cb811088ccafe77ecb1a4ff058a56c
plan_head_after: 5a33d6571ef73289ae7c5a5a0397c24875e84712
actuals:
  tokens: 55000
  tasks: 3
  commits: 2
---

# Phase quick-261220-rqq Plan 01: Survey agent skills and settle the skill set Summary

A survey page for every installed and planned skill, a selection method in the review criteria, and four print-mode
A/B trials of the three kept candidates, with the results and proposed verdicts recorded for the author to confirm.

## What was done

- **Task 1 (tracer), commit `f0ff12e8`:** Review criteria 7 to 16 in `docs/tooling.md`, the page
  `docs/agent-skills-survey.md` and the dated update note of ADR-0014.
- **Task 2 (checkpoint), answered by the author on 2026-12-20:** the set of candidates, trials and caps. The coordinator
  later removed the ceiling on the total and kept the per-arm caps only. The answers are on the page under Decisions of
  the author.
- **Task 3, commit `5a33d657`:** the trials, the decisions of the author and the trial results on the page.

## Trial results

All four trials are under
`.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/T1`, `T3`, `T4` and `T6`. Each holds
`brief.md`, `checklist.md` with marks and verbatim quotes (checked against the raw answers), and per arm the raw JSON
and the extracted answer with its cost.

| Trial | Arms and items present                                                         | Cost in USD per arm |
| ----- | ------------------------------------------------------------------------------ | ------------------- |
| T1    | baseline 3 of 7, codebase-design 3 of 7, Ousterhout mini 3 of 7                | 0.3372, 0.4571, 0.4446 |
| T3    | baseline 4 of 5, codebase-design 5 of 5                                        | 0.1573, 0.1820      |
| T4    | baseline 5 of 5, receiving-code-review 4 of 5                                  | 0.0506, 0.0569      |
| T6    | baseline 6 of 6, event-modeling 6 of 6                                         | 0.3754, 0.5078      |

Total cost USD 2.57. Findings, none graded and no winner declared:

- T1: no arm moved the test library or the architecture rules under the backend; every arm kept the layout of the ADR
  that was in its workspace. The trial cannot show whether a skill finds the regrouping.
- T3: the skill arm found one more item (the failed outcome built as text in one file and parsed in another).
- T4: both arms refused the wrong finding. The baseline would apply the right finding; the skill arm would not apply it
  as written.
- T6: both arms met every item. The skill arm costs about 35 percent more and adds a per-criterion failure analysis.

The author confirmed the rejection of all four candidates on 2026-12-20 (decision 8 on the page), so part 2 adopts
nothing and needs no ADR-0014 amendment.

## Gap closure

The first verification found two gaps (the architecture track had no candidates or verdict for essential versus
accidental complexity and for trade-off writing; the lead of the page was stale) and three warnings (a sentence of
`docs/tooling.md` that named the survey, a 138-character line, and the unrecorded limit that the design-it-twice lever
of codebase-design could not run in print-mode arms). Commit `a79611b2` closed all of them and recorded decision 8; the
re-verification passed 7 of 7.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The role block of the brief lacks its `@` include line**
- **Found during:** Task 3, building the briefs.
- **Issue:** the role blocks of the agent files start with an `@` include of a GSD reference file under the main
  checkout. An arm with the `Read` tool would follow it outside its workspace.
- **Fix:** the line was removed from the role block of each brief and the removal is recorded in every checklist.
- **Files modified:** `trials/T*/brief.md`.
- **Commit:** `5a33d657`

**2. [Rule 1 - Bug] T4 brief asked for quotes**
- **Found during:** Task 3, before the T4 run.
- **Issue:** the draft asked the arm to quote the lines it relied on, which would have made checklist item 5 (a quote
  of its check) trivial for both arms.
- **Fix:** the brief asks only whether the arm would apply each fix, and why, as the plan describes.
- **Files modified:** `trials/T4/brief.md`.
- **Commit:** `5a33d657`

**3. [Rule 3 - Blocking] Vale vocabulary** (Task 1): five names were added to
`config/vale/styles/config/vocabularies/Courses/accept.txt`, a file outside `files_modified`. Commit `f0ff12e8`.

### Other

- The total ceiling of USD 39 from the checkpoint answer was removed by a later message of the coordinator, so only the
  per-arm caps applied. No run reached its cap.
- The T1 leak term `:doctor` occurs in `settings.gradle.kts` as `":tooling:doctor"`. The file is the input of the
  trial, so it was kept and item 3 of the T1 checklist is marked as not separating the arms.
- A planted `REVIEW.md` for T4 is kept beside its checklist as `trials/T4/ws-REVIEW.md`.

## Known Stubs

None.

## Threat Flags

None. The trial arms ran in safe mode with read-only tools, no session persistence and scratch workspaces outside the
checkout; no arm answer was run as code.

## ADR-0029 review questions

- The survey page, the trial files and the ADR-0014 note each have one owner of their rule and one reason to change.
- `docs/tooling.md` keeps the pre-existing "no" on question 1 (the audit item to trim it). The text of the trial
  instrument on the survey page will move to the project skill select-agent-skills in the follow-up task.

## Verification

- Verify lines of Task 3: every trial directory has `brief.md`, `checklist.md` and at least two `arm-*.md` (4 complete);
  the page names the path `261220-rqq-survey-agent-skills-and-settle-the-skill/trials` (6 times);
  `spotlessCheck checkToolingInventory` BUILD SUCCESSFUL; `scripts/lint.sh` 13 of 14 steps passed on the staged tree
  and the eol step passed on the clean tree; `bash scripts/doctor.sh --ci` exit 0 (8 ok, 3 warn, 0 fail).
- The pre-commit hook passed (format, gitleaks, reuse, typos, vale, editorconfig).
- Nothing was vendored, no skill was created, and `agent_skills` and the todo are unchanged.

## Scratch paths

Working directories are in
`/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad`:
the workspaces `T1/ws-*`, `T3/ws-*`, `T4/ws-*` and `T6/ws-*`, the prompts `T*/prompt-*.md`, the skill copies under
`skills/`, the runner `run-arm.sh` and the raw outputs under `out/`. The log files `/tmp/lint-rqq.log`,
`/tmp/lint-rqq2.log`, `/tmp/lint-rqq3.log`, `/tmp/doctor-rqq.log` and `/tmp/doctor-rqq2.log` are outside the repository
and safe to delete.

## Self-Check: PASSED

- `docs/agent-skills-survey.md`, the four `trials/T*/checklist.md` files and every `arm-*.md` exist.
- Commits `f0ff12e8` and `5a33d657` are ancestors of HEAD.
