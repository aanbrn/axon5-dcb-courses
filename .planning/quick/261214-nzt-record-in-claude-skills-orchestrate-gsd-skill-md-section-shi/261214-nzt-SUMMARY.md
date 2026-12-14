---
phase: quick-261214-nzt
plan: 01
subsystem: tooling
tags: [orchestrate-gsd, governance, auto-merge, shipping]
requires: []
provides:
  - "Governance rerun rule and auto-merge push rule in the shipping section of the orchestrate-gsd skill"
affects: [orchestrate-gsd]
actuals:
  tokens: 1100
  tasks: 2
  commits: 2
plan_head_before: ce9d75b8443ded3082739b8300c616819fbdb3d5
plan_head_after: 231392c402fe3cf3ac4b46d5722a5f81b7089e95
tech-stack:
  added: []
  patterns: ["rule, mechanism and Reason line per refinement of the orchestrate-gsd skill"]
key-files:
  created: []
  modified: [.claude/skills/orchestrate-gsd/SKILL.md]
key-decisions:
  - "Both rules sit at the end of the shipping section behind a pointer in step 4, so the six numbered steps keep their numbers"
requirements-completed: [GH-07]
duration: 12min
completed: 2026-12-14
status: complete
---

# Phase quick-261214-nzt Plan 01: Shipping rules for governance reruns and auto-merge pushes Summary

**The orchestrate-gsd shipping section now tells the session to rerun the governance run created after a late `governance-approved` label, and to disable auto-merge before pushing to a pull request.**

## Performance

- **Duration:** 12 min
- **Completed:** 2026-12-14T10:41:54Z
- **Tasks:** 2
- **Files modified:** 1

## Accomplishments

- Governance rerun rule: `gh pr checks <N> --required` must show `governance-success` passing; otherwise the newest
  run created after the label is rerun with `gh run rerun <id>`, never a run created before the label. The rule names
  the mechanism (the `labeled` type, the label list read from the event payload, a rerun replaying that payload,
  `cancel-in-progress`), asks the author when no run started after the label and forbids adding the label.
- Auto-merge push rule: `gh pr merge <N> --disable-auto`, then confirm `OPEN` with no auto-merge request before a push;
  a `MERGED` pull request sends the commits to a new pull request. The rule names the head-branch deletion
  (`delete_branch_on_merge`) that lets a late push recreate the branch with no pull request.
- Step 4 points to both rules with the sentence "The rules at the end of this section hold until it merges."

## Task Commits

1. **Task 1 (tracer): governance rerun rule, step-4 pointer** - `3fd75680` (docs)
2. **Task 2: auto-merge push rule** - `231392c4` (docs)

## Files Created/Modified

- `.claude/skills/orchestrate-gsd/SKILL.md` - two rules, each with situation, commands, mechanism and a `Reason:` line

## Decisions Made

Planner choices reported for approval: the rules sit at the end of the section behind a pointer in step 4; the
governance rule adds "ask the author when no run started after the label" and "never add the label yourself"; the push
rule adds the recovery path through a new pull request that pull request #169 took.

## Deviations from Plan

None - plan executed exactly as written. One line of the second rule was 121 columns after the first draft and was
rewrapped before the Task 2 commit, as the plan's 120-column guard requires.

## Verification

The tracer feedback gate ran in the default mode with an automated-only `<verify>`: the verify block passed
(gate printed 0 misses, guard exit 0, `spotlessCheck` passed), so expansion continued.

- Task 1 gate (11 literals): `miss=0`; guard (front matter SHA-256, earlier sections SHA-256, steps `1.2.3.4.5.6.`):
  exit 0; on the working tree before commit `3fd75680`.
- Task 2 gate (5 literals plus 2 `Reason:` lines): `miss=0`; guard (no line over 120 columns, no local path or user
  name, front matter and earlier sections unchanged): exit 0, after rewrapping the one 121-column line; on the content
  of `231392c4`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL, on `231392c4`.
- `mise x -- scripts/lint.sh`: `lint summary: 13 steps, 13 passed, 0 failed, 0 skipped, 0 partial`, exit 0, on
  `231392c4`.
- `git diff --quiet ce9d75b8 HEAD -- . ':(exclude)...SKILL.md' ':(exclude).planning/quick/261214-nzt-...'`: exit 0, on
  `231392c4`.
- `git status --porcelain --untracked-files=all` scoped to the skill and this planning directory: 0 lines, before this
  SUMMARY was written.
- No Kotlin or Gradle file changed, so no module `check`, architecture suite, coverage rule or Qodana run applies.
- Precondition of Task 2: `gh api 'repos/{owner}/{repo}' --jq .delete_branch_on_merge` printed `true`.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Known Stubs

None.

## For the batch coordinator

Correct the `Last activity` line of `.planning/STATE.md` (line 33 at the batch base), which ends with "unpublished";
UP-0035 was published as detekt issue #9992 and pull request #9993 on 2026-12-14. This plan did not touch STATE.md.

## Self-Check: PASSED

- FOUND: `.claude/skills/orchestrate-gsd/SKILL.md`
- FOUND commits `3fd75680` and `231392c4` on `HEAD`
