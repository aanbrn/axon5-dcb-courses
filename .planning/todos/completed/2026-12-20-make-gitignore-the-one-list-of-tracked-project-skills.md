---
created: 2026-12-20T12:00:00.000Z
title: Make .gitignore the one list of tracked project skills
area: tooling
severity: minor
files:
  - .gitignore:26-49
  - scripts/doctor.sh:935-936
  - scripts/doctor.sh:947
  - scripts/doctor.sh:954
completed: 2026-12-21
status: completed
---

## Problem

The tracked project skills are listed by the exceptions of `.gitignore:26-49` and again in `scripts/doctor.sh`: a
comment (`:935-936`), a regex of ten skill names (`:947`) and the failure message (`:954`) of the `claude-tracking`
check. Adding or renaming a skill edits several places (question 2 of ADR-0029). The check also judges repository
content, not the environment, which is not doctor's purpose (question 1). ADR-0029 audit T-13.

## Solution

Move the tracking rule into a check that reads the tracked set from `.gitignore` or `git ls-files` (a lint step or a
build-logic task, whichever owns similar repository checks); doctor drops `claude-tracking`. Every later skill rename
then edits one list.

Verification: the new check fails on a planted untracked skill directory in its test (shell test with `env -i` or a
TestKit case); `scripts/test-doctor.sh`; `mise x -- scripts/lint.sh`. Size M.

## Outcome

Done in quick task 261221-ccr (2026-12-21) on the branch `gsd/phase-4-skill-tracking-check`. The exceptions of
`.gitignore` are the one list of the tracked `.claude/` files. The `claude-tracking` step of `scripts/lint.sh` checks the
tree against them, with its cases in `scripts/test-lint.sh`, and doctor no longer has the check. The plan and the
summary are in `.planning/quick/261221-ccr-make-gitignore-the-one-list-of-tracked-p/`.
