---
phase: quick-270101-nb9
plan: 01
subsystem: documentation
tags: [agent-skills, gsd-core, upstream]

requires: []
provides:
  - "contribute-to-gsd-core: gate 4 with a merge and a rebase, the block After a merge of `next` or a rebase, three points of Write an issue and a shorter pointer to ADR-0030"
affects: [upstream work on open-gsd/gsd-core]

actuals:
  tokens: 2020
  tasks: 1
  commits: 1

commits: 1
plan_head_before: 821e93ecea2cee8b3933ef6350d9d67744ac9953
plan_head_after: d53efd7a20a5cf469b4eb191b83717e0479bc548

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/contribute-to-gsd-core/SKILL.md

key-decisions:
  - "Gate 4 names a merge of `next` and a rebase, because the maintainer accepts both"
  - "The `workflow` scope of the token is not written into this skill, because it holds for every fork"
  - "The choice of the impact for a problem that no real run met is left out, because the sources give no clear answer"

patterns-established: []

requirements-completed: [UPS-03]

coverage:
  - id: D1
    description: "Gate 4 names a merge and a rebase, with what has to run again after either one"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "shasum -a 256 .claude/skills/contribute-to-gsd-core/SKILL.md equals the digest of the plan"
        status: pass
    human_judgment: true
    rationale: "The digest proves the planned text, not that a contributor understands it"
  - id: D2
    description: "The block After a merge of `next` or a rebase lists four steps in their order"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "shasum -a 256 .claude/skills/contribute-to-gsd-core/SKILL.md equals the digest of the plan"
        status: pass
    human_judgment: true
    rationale: "The commands of the steps were not run here, and clarity is for the author to judge"
  - id: D3
    description: "Write an issue says where a version that was only read stands, how a report says that no real run met the problem, and what to do with a bug close to an open epic"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "shasum -a 256 .claude/skills/contribute-to-gsd-core/SKILL.md equals the digest of the plan"
        status: pass
    human_judgment: true
    rationale: "The point on epics rests on the practice of the maintainer, not on a rule of the target"
  - id: D4
    description: "Read the rules of the target first points to ADR-0030 and keeps the approval for resolving a thread"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "shasum -a 256 .claude/skills/contribute-to-gsd-core/SKILL.md equals the digest of the plan"
        status: pass
    human_judgment: true
    rationale: "Whether the pointer to ADR-0030 says enough is a judgment on the text"
  - id: D5
    description: "Each of the eight quotes of the new or rewritten text stands at the link beside it"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "env -u GH_TOKEN gh api per linked source, then grep -F of the quote with line breaks joined"
        status: pass
    human_judgment: false
  - id: D6
    description: "No other file outside .planning/ differs from origin/main"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "git diff --exit-code --stat --merge-base origin/main with .planning and the skill excluded"
        status: pass
    human_judgment: false

duration: 2min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-nb9: Lessons of the latest gsd-core contributions Summary

**The skill `contribute-to-gsd-core` now names a merge of `next` besides a rebase, lists what to do after either one,
and says how a bug report marks what was only read and what to do next to an open epic.**

## Performance

- **Duration:** 2 min from the recorded start, which came after the reading of the context files
- **Started:** 2027-01-01T10:17:17Z
- **Completed:** 2027-01-01T10:19:20Z
- **Tasks:** 1 of 1
- **Files modified:** 1

`actuals.tokens` is chars/4 over the realized diff (8078 characters).

## Accomplishments

- Gate 4 names both ways and quotes the maintainer for it.
- A new block, After a merge of `next` or a rebase, gives four steps: delete the leftover compiled files, fit the change
  to the new code, generate the generated files again, run the tests.
- Write an issue has three new points.
- The part on the rules of the target points to ADR-0030 instead of restating it.

## Task Commits

1. **Task 1: Make the five edits in contribute-to-gsd-core** - `d53efd7a` (docs)

The SUMMARY is not committed, because the orchestrator owns that step.

## Not delivered

- **Point 3 of the task is true and is not delivered here.** A push that carries workflow files of `next` needs the
  `workflow` scope of the token. This holds for every fork, so the sentence belongs to `upstream-contribution`, which
  this task does not change.
- **A part of point 4 is left out:** which impact a report chooses when no real run met the problem. The sources give no
  clear answer.

## Corrections of point 2

1. **The settings.** A missing group of a new setting is found by `tests/mcp-command-policy.test.cjs`, so the skill
   names that test instead of asking for a look.
2. **The affected tests.** `npm run test:affected` exists, but nobody ran it here, so the skill does not name it. The
   block "One test file, while you write" stands directly above.

## Open questions for the author

None of these is decided.

1. Does `upstream-contribution`, step Fork, get one sentence on the `workflow` scope?
2. Which impact does a report choose when no real run met the problem?
3. Does a branch that is only behind `next`, without a conflict, need an update? `CONTRIBUTING.md` says it "must be
   rebased before it can merge", and trek-e says in the cited review of #7675 that it "is not a problem by itself
   because `next` uses a merge queue".

Both quotes of question 3 were found at their source: the review of #7675 and `CONTRIBUTING.md` on `next`.

## Verification

All checks below ran on the content of `d53efd7a`.

| Command                                                                                                                                                       | Result                                                              | Ran on                                                      |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------- | ----------------------------------------------------------- |
| `sum=$(shasum -a 256 .claude/skills/contribute-to-gsd-core/SKILL.md) && test "${sum%% *}" = 0a13b3b16a5b1895f8f7bf674ea3f4ff01a37c2213a6d9668e10b7cd2eb6e078` | exit 0                                                              | the working tree before the commit, and again at `d53efd7a` |
| `git diff --exit-code --stat --merge-base origin/main -- . ':(exclude).planning' ':(exclude).claude/skills/contribute-to-gsd-core/SKILL.md'`                  | exit 0, no output                                                   | the working tree before the commit, and again at `d53efd7a` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation`                                                                                  | exit 0, 19 steps passed, 0 failed, 0 skipped, 0 partial, 1 excluded | `d53efd7a`, clean tree                                      |
| pre-commit hook (lefthook)                                                                                                                                    | 5 jobs passed, 3 had no matching file                               | the staged content of `d53efd7a`                            |

Links of the new text, opened read-only: all eight quotes stand at their link. The `#7924` comment names `#7865`, and
the issue is closed as a duplicate. The table in the linked comment on `#7855` holds `#8063` with its note, and ten
reports that are closed as duplicates.

Reading pass on gate 4, the new block and the three points, as the plan asks: one remark. In the
text of the plan gate 4 points to the new block inside the sentence on conflicts in generated files, so a
reader with a conflict in a hand-written file is not sent there by gate 4 itself. The second commit fixes that (Deviations).

## Decisions Made

None beyond the plan.

## Deviations from Plan

The commit holds the five edits word for word as planned. A second commit of the orchestrator changes one sentence of
gate 4, because the planned one sent a reader to the new block only after a conflict in generated files: "After every
merge or rebase go on with section Checks". So the SHA-256 of the plan holds for the first commit only. After the verification a third commit lets step 4 of the new
block name every block of the section that fits the change, because "lint and the full test suite" read as the whole
list. The checks differ
in one point:

- **Lint without the shell tests.** The plan names the full `scripts/lint.sh`. The orchestrator asked for
  `--skip shell-tests-and-isolation`, because no script changes.

Not run, as the plan decides: `spotlessCheck`, which does not read `.claude/`, any other Gradle task and Qodana.
`verify-before-commit` names `spotlessCheck` for every change.

Vale and the editorconfig check do not read `.claude/` by configuration, so no prose linter read the new text.

## Issues Encountered

None. The tracer task was verified again on the commit, and the plan has no task after it.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

The commit is ready for the orchestrator to merge. `.planning/STATE.md`, `ROADMAP.md` and `REQUIREMENTS.md` were not
touched.

## Self-Check: PASSED

The modified skill and this file exist, and `d53efd7a` is an ancestor of `HEAD`.
