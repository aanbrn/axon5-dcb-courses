---
phase: quick-261226-ea0
plan: 01
subsystem: infra
tags: [github-actions, concurrency, governance, rulesets, required-checks, project-skills]

requires:
  - phase: quick-261226-c7m
    provides: the contribute-to-gsd-core skill and its entries in .claude/CLAUDE.md and governance/unmapped-skills.txt
provides:
  - A concurrency group per governance run, so no run of a pull request cancels another one
  - The governance run that counts in merge-pull-request, with how to find it, read it, rerun it and repair an old state
affects: [merge-pull-request, update-dependencies, ship-pull-request]

actuals:
  tokens: 3332
  tasks: 2
  commits: 2

commits: 2
plan_head_before: 434301e52b8183a41b34656dea6332ccb0568e04
plan_head_after: 449803dc0e0a0e8fb595124e7af4642e4f1c6483

tech-stack:
  added: []
  patterns:
    - "A workflow whose result only counts for the newest run takes a concurrency group per run (github.run_id)"

key-files:
  created: []
  modified:
    - .github/workflows/governance.yml
    - .claude/skills/merge-pull-request/SKILL.md
    - .claude/skills/update-dependencies/SKILL.md
    - governance/unmapped-skills.txt
    - .claude/CLAUDE.md

key-decisions:
  - "governance.yml uses group governance-${{ github.run_id }} and no cancel-in-progress, as the plan decided"
  - "Co-Authored-By names Claude Sonnet 5.6, the model of the executing session"

patterns-established: []

requirements-completed: [AIDEV-06, CICD-08, GH-06]

coverage:
  - id: D1
    description: "governance.yml gives every run a concurrency group of its own, drops cancel-in-progress and states the reason in a comment"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "mise x -- actionlint"
        status: pass
      - kind: other
        ref: "mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions"
        status: pass
      - kind: other
        ref: "grep gates of Task 1: one 'group: governance-${{ github.run_id }}' line, no cancel-in-progress key"
        status: pass
    human_judgment: false
  - id: D2
    description: "Governance runs that start together on a pull request cancel nothing and the newest one decides the merge"
    requirement: "GH-06"
    verification: []
    human_judgment: true
    rationale: "The behaviour belongs to GitHub and shows only on real runs of this task's pull request after the push (see Confirmation on real runs)"
  - id: D3
    description: "merge-pull-request says which governance run counts, how to find it and read its result, when to rerun it and how to repair a cancelled one"
    requirement: "AIDEV-06"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh --skip shell-tests-and-isolation"
        status: pass
    human_judgment: true
    rationale: "Lint proves the form of the skill, not that its steps read true and clear to the person who follows them"
  - id: D4
    description: "The skill description, its row in .claude/CLAUDE.md, update-dependencies and governance/unmapped-skills.txt name the run that counts, and no tracked text outside the planning history names the old procedure"
    requirement: "AIDEV-06"
    verification:
      - kind: other
        ref: "git grep gate of Task 2 for the four old wordings, exit 1 (six matches on the base commit)"
        status: pass
      - kind: other
        ref: "mise x -- scripts/lint.sh claude-md step: every generated section equals its source"
        status: pass
    human_judgment: false

duration: 10min
completed: 2026-12-26
status: complete
---

# Quick Task 261226-ea0: No Governance Run Cancels Another Summary

**`governance.yml` now runs every governance run in a concurrency group of its own, and `merge-pull-request` names the
newest run of the head commit as the one that counts.**

## Performance

- **Duration:** 10 min
- **Started:** 2026-12-26T04:21:52Z
- **Completed:** 2026-12-26T04:31:33Z
- **Tasks:** 2
- **Files modified:** 5

## Accomplishments

- A governance run can no longer be cancelled by another run of the same pull request, running or waiting.
- `merge-pull-request` says which run counts and repairs a pull request whose newest run was cancelled before the fix.
- The routine "governance rerun after the label" is gone from the four places that named it.

## Task Commits

1. **Task 1: Give every governance run a concurrency group of its own** - `e47f5d26` (ci)
2. **Task 2: Say in merge-pull-request which governance run counts** - `449803dc` (docs)

**Plan metadata:** not committed here; the orchestrator commits this summary.

## Files Created/Modified

- `.github/workflows/governance.yml` - group per run, with the reason in its comment
- `.claude/skills/merge-pull-request/SKILL.md` - the run that counts; title and label rules build on it
- `.claude/skills/update-dependencies/SKILL.md` - names the run that counts
- `governance/unmapped-skills.txt` - the comment above `merge-pull-request` names the run that counts
- `.claude/CLAUDE.md` - regenerated by `generate-claude-md`; one row changed

The texts W1, S1, D1, U1 and M1 of the plan are in the files exactly as written (checked by exact substring match).

## Decisions Made

None beyond the plan.

## Deviations from Plan

No change of content or scope. One commit detail differs from the dispatch prompt: the `Co-Authored-By` trailer names
Claude Sonnet 5.6, not Claude Opus 5.6, because the executing session runs on Sonnet 5.6.

## Issues Encountered

- The first Edit for text D1 was refused, because it changes the frontmatter of a protected file and the check must see
  the whole block. The refusal named the way to send it; the same change went in with the complete current and new
  frontmatter. No denial by `gsd-worktree-path-guard` and no declined prompt occurred.

## Verification

Task 1, on the content of `e47f5d26`:

| Command | Result |
|---------|--------|
| `mise x -- actionlint` | exit 0 |
| `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions` | exit 0, no findings to report |
| `mise x -- zizmor --offline --no-progress .github/workflows .github/actions` | exit 0, no findings to report |
| `test "$(grep -cF 'group: governance-${{ github.run_id }}' .github/workflows/governance.yml)" -eq 1` | exit 0 (0 matches on the base commit) |
| `test "$(grep -cE '^  cancel-in-progress:' .github/workflows/governance.yml)" -eq 0` | exit 0 (1 match on the base commit) |

The tracer feedback gate ran the plan's verify commands again after the commit: all exit 0.

Task 2 and the closing gates, on `449803dc` with a clean tree:

| Command | Result |
|---------|--------|
| `test "$(grep -c 'cancel-in-progress' .claude/skills/merge-pull-request/SKILL.md)" -eq 0` | exit 0 (1 match on the base commit) |
| `git grep` gate for the four old wordings | `git grep` exit 1, gate exit 0 (six matches on the base commit) |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0; 17 steps, 17 passed, 0 skipped |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0; 70 passed, 0 failed (429 s) |
| `mise x -- ./gradlew spotlessCheck --console=plain` | exit 0; BUILD SUCCESSFUL |

- The `claude-md` lint step found no GSD installation in the worktree and used the one of the main checkout, as
  `scripts/lint/claude-md.sh` documents. Nothing was installed.
- The `renovate` step printed the RE2 warning (`Cannot find module './build/Release/re2.node'`) and validated the
  configuration; its exit status is the verdict.
- Qodana does not apply: no Kotlin or Gradle file changed.

## Confirmation on real runs

Done by the orchestrator on 2026-12-26 on pull request #328 at head `ce0fd0ee`, with auto-merge off. The verifier asked
for two checks beyond the plan: that the red run blocks after `ci-success` passed, and that a red newest run blocks over
older green ones.

| Step                                                  | Governance runs (`number`)                      | `mergeStateStatus` |
| ----------------------------------------------------- | ----------------------------------------------- | ------------------ |
| Opened without the label, `ci-success` green          | 1433 failure                                    | BLOCKED            |
| The author's approval, `governance-approved` added    | 1434 success                                    | CLEAN              |
| Two labels added in one command                       | 1435 and 1436 ran at the same time, both success | CLEAN              |
| A title without a type                                | 1437 failure, over the green 1434 to 1436       | BLOCKED            |
| The title restored                                    | 1438 success                                    | CLEAN              |

No run was cancelled and none was rerun, so the newest run decided every time, in both directions.

## User Setup Required

None - no external service configuration required. The pull request needs the `governance-approved` label, which only
the author gives.

## Next Phase Readiness

The task is proven on GitHub by the confirmation above and ready to merge.

## Self-Check: PASSED

The five changed files and this summary exist, and commits `e47f5d26` and `449803dc` are ancestors of HEAD.
`gsd-tools uat classify-coverage` reads the coverage block with no errors.
