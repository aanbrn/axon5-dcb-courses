---
created: 2026-12-20T12:00:00.000Z
title: Rename the complete-hand-made-pull-request skill to handle-outside-pull-request
area: tooling
severity: minor
files:
  - .claude/skills/complete-hand-made-pull-request/SKILL.md:3
  - .claude/skills/complete-hand-made-pull-request/SKILL.md:6
  - .claude/skills/complete-hand-made-pull-request/SKILL.md:69
  - .claude/skills/complete-hand-made-pull-request/SKILL.md:77
---

## Problem

The skill handles every pull request from outside the repository, and it merges a pull request prepared through Claude
Code without completing it (`SKILL.md:3`, `:69`, `:77`). Its own title says so, "# Handle a pull request from outside
the repository" (`:6`), but its name says it completes hand-made pull requests. This breaks question 4 of ADR-0029.
ADR-0029 audit T-06.

## Solution

Rename the skill to `handle-outside-pull-request`, the author's decision of 2026-12-20, through the steps of adding a
project skill (`.gitignore`, doctor list, ADR-0043, `agent_skills`, every citing skill and map document, regenerated
CLAUDE.md); leave completed records untouched.

Depends on "Make .gitignore the one list of tracked project skills". Verification: `git grep -n
complete-hand-made-pull-request` finds only records; `mise x -- scripts/lint.sh`; `scripts/test-doctor.sh`. Size M.
