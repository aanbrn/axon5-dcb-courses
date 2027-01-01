---
phase: quick-270101-fvu
plan: 01
subsystem: tooling
tags: [skills, upstream-records, gsd, todo]

requires: []
provides:
  - add-project-skill with five steps and without the one-line description rule
  - UP-0024 without its two sentences about the skill
  - the closed todo with its outcome
affects: [project-skills]

actuals:
  tokens: 1464
  tasks: 1
  commits: 1
commits: 1
plan_head_before: 2ae86446224331f655d8ed26d791972c50ef461a
plan_head_after: 9ba9935fe0269f88389f4bbe094b0ecb4023e6c4

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md
  modified:
    - .claude/skills/add-project-skill/SKILL.md
    - docs/upstream/0024-gsd-skill-description-folded-scalar.md

key-decisions:
  - "The one-line description step is dropped, not reworded, because no reader needs one line and a new reason would have to be invented"

patterns-established: []

requirements-completed: []

coverage:
  - id: D1
    description: "add-project-skill asks for no one-line description; the other steps read as before and are numbered 1 to 5"
    verification:
      - kind: other
        ref: "git hash-object .claude/skills/add-project-skill/SKILL.md equals 69c8e678a805db54d1dab479892f1446cb7bd09b"
        status: pass
    human_judgment: false
  - id: D2
    description: "UP-0024 makes no claim about the skill, and its account of the defect, the fix and the rerun is unchanged"
    verification:
      - kind: other
        ref: "git hash-object docs/upstream/0024-gsd-skill-description-folded-scalar.md equals bb19dd4b293003b00ed47be0bd6d1fd99af2d709"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo is closed and holds the result of the trial"
    verification:
      - kind: other
        ref: "test ! -e <pending todo> && grep -q '^## Outcome$' <completed todo>"
        status: pass
    human_judgment: false
  - id: D4
    description: "No skill description changed, so generate-claude-md still writes the committed .claude/CLAUDE.md"
    verification:
      - kind: other
        ref: "env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation, step claude-md"
        status: pass
    human_judgment: false

duration: 3min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-fvu: Drop the one-line description rule from add-project-skill

**`add-project-skill` no longer asks for a one-line description for the sake of a defect that the pinned GSD 1.25.0 has
fixed, and UP-0024 no longer says it does.**

## Performance

- **Duration:** about 3 min
- **Started:** 2027-01-01T05:11:35Z
- **Completed:** 2027-01-01T05:13:44Z
- **Tasks:** 1
- **Files modified:** 3 (one of them moved)

## Accomplishments

- Step 3 of the skill is gone, and the three later steps moved up to 3, 4 and 5.
- UP-0024 lost the clause about the skill in Workaround and the last sentence of the record.
- The todo is closed with an `## Outcome` section.

## The trial

Run by the planner while planning, in a scratch clone at 64e53b54, and not run again by the executor. The description of
`add-project-skill` was rewritten in seven forms with the same words: folded (`>` and `>-`), literal (`|`), wrapped
plain text, text that starts on the next line, and both kinds of quotes. For each form `generate-claude-md` of the
installed GSD 1.25.0 wrote a `.claude/CLAUDE.md` that was byte for byte the committed one. The plan's table found no
other reader that needs one line.

## Task Commits

1. **Task 1: Drop the one-line requirement from the skill and its two mentions in UP-0024** - `9ba9935f` (docs)

## Verification

Every command below ran on commit `9ba9935f`.

| Command                                                                                                                          | Result                                                      |
| -------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------- |
| `test "$(git hash-object .claude/skills/add-project-skill/SKILL.md)" = 69c8e678a805db54d1dab479892f1446cb7bd09b`                 | exit 0                                                      |
| `test "$(git hash-object docs/upstream/0024-gsd-skill-description-folded-scalar.md)" = bb19dd4b293003b00ed47be0bd6d1fd99af2d709` | exit 0                                                      |
| `test ! -e .planning/todos/pending/<todo> && grep -q '^## Outcome$' .planning/todos/completed/<todo>`                            | exit 0                                                      |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation`                                                     | exit 0; 19 steps, 19 passed, 0 failed, 0 skipped, 0 partial |

Not run, because the machine is shared by several executors and the orchestrator runs them once on the merged branch of
all items:

- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain --no-watch-fs`
- the whole `mise x -- scripts/lint.sh`, with its step `shell-tests-and-isolation`

No Qodana, because no Kotlin or Gradle file changed. The pre-commit hook passed on the commit, which is narrower
evidence than the Gradle command above.

## ADR-0029, question 5

The task adds no function, test case, class, state field or helper, so there is no line to give. The one file that moved,
the todo, went from `pending/` to `completed/` by `gsd-tools query todo complete`, where GSD keeps every closed todo.

## Decisions Made

None beyond the plan.

## Deviations from Plan

None in the changed files. Two points of execution differ from the plan's verify block and protocol:

- The two long commands of the verify block were replaced as the batch rules say (see Verification).
- The plan commit ledger file was not written; `commits` is `git rev-list --count` from the base the orchestrator
  supplied, `2ae86446`.

## Issues Encountered

None.

## Left to the orchestrator

- `.planning/STATE.md` still lists the closed todo under Pending Todos, with a link to its old `pending/` path.

## Self-Check: PASSED

- FOUND: `.claude/skills/add-project-skill/SKILL.md`
- FOUND: `docs/upstream/0024-gsd-skill-description-folded-scalar.md`
- FOUND: `.planning/todos/completed/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md`
- FOUND: commit `9ba9935f`, an ancestor of HEAD

## After the verification

The verifier found two older statements of UP-0024 that no longer held: that no existing description was changed because of
the defect, and that two rows of `.claude/CLAUDE.md` still show it. A further commit on the batch branch corrects both. The
literal that the plan asked for in the record changed with them.
