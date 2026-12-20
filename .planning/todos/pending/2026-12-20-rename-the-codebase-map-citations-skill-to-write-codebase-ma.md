---
created: 2026-12-20T12:00:00.000Z
title: Rename the codebase-map-citations skill to write-codebase-map
area: tooling
severity: minor
files:
  - .claude/skills/codebase-map-citations/SKILL.md:3
  - .claude/skills/codebase-map-citations/SKILL.md:22
---

## Problem

The skill's name states one of its three rules (citing the owner); its purpose is how a document of the codebase map is
written (`SKILL.md:3`; `:22` "## 1. Start from the committed document"). This breaks question 4 of ADR-0029. ADR-0029
audit T-10.

## Solution

Rename the skill to `write-codebase-map`, the author's decision of 2026-12-20, through the steps of adding a project
skill (`.gitignore`, doctor list, ADR-0043, `agent_skills` of `gsd-codebase-mapper`, citing texts, regenerated
CLAUDE.md).

Depends on "Make .gitignore the one list of tracked project skills". Verification: `git grep -n codebase-map-citations`
finds only records; `mise x -- scripts/lint.sh`; `scripts/test-doctor.sh`. Size M.
