---
created: 2026-12-20T12:00:00.000Z
title: Rename the verify-touched-modules skill to verify-before-commit
area: tooling
severity: minor
files:
  - .claude/skills/verify-touched-modules/SKILL.md:3
  - .claude/skills/verify-touched-modules/SKILL.md:69
  - .claude/skills/verify-touched-modules/SKILL.md:137
completed: 2026-12-21
status: completed
---

## Problem

The skill's name says "touched modules", but its purpose is the verification of any change before a commit: its
description says "Verification that every code-changing agent of this repository runs before it commits" (`SKILL.md:3`),
it covers "A file outside every module (`docs/`, `governance/`, `scripts/`, `.github/`, root configuration)" (`:69`) and
the fix order of prose findings (`:137`). An agent that looks for "what do I run before committing" does not meet it by
name. This breaks question 4 of ADR-0029 (the name states the one purpose). ADR-0029 audit T-01.

## Solution

Rename the skill directory and its `name` to `verify-before-commit` (the author's decision of 2026-12-20). Follow the
steps of adding a project skill (today the section "Adding a project skill" of `reconcile-knowledge`, after its todo the
skill `add-project-skill`): the `.gitignore` exception, the doctor allow-list and its test (or the one list that "Make
.gitignore the one list of tracked project skills" leaves), ADR-0043, AIDEV-02/03 in `.planning/REQUIREMENTS.md`,
`agent_skills` in `.planning/config.json`, every skill, plan template and `.planning/codebase/*.md` line that cites the
old name, then `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`. Find every citation with `git grep -n
verify-touched-modules` and leave only completed records (quick-task and phase history) untouched.

Depends on "Make .gitignore the one list of tracked project skills" (it shrinks the ripple). Verification: `git grep`
shows the old name only in records; `mise x -- scripts/lint.sh` (claude-md and link-cycles steps);
`scripts/test-doctor.sh`; the root `check` for the governance tasks that read the skill paths. Size M.

## Outcome

Done in quick task 261221-f3l (2026-12-21) on the branch `gsd/phase-4-verify-before-commit-skill`. The skill lives at
`.claude/skills/verify-before-commit/SKILL.md`. The `.gitignore` exception, `agent_skills` (with its policy), ADR-0043,
ADR-0004, AIDEV-02 and every live citation name it, and the old name remains only in completed records. The plan and the
summary are in `.planning/quick/261221-f3l-rename-the-verify-touched-modules-skill-/`.
