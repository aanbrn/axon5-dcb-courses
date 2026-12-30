---
created: 2026-12-30T13:45:00.000Z
title: Check the pull request path of a contributor on the first one from a fork
area: docs
severity: minor
files:
  - .github/CONTRIBUTING.md
  - .claude/skills/ship-pull-request/SKILL.md
---

## Problem

`.github/CONTRIBUTING.md` lets a contributor type "Open a pull request." into Claude Code, and the `ship-pull-request`
skill then follows its section "A contributor's pull request". On 2026-12-30 a fresh session did this in a throwaway
clone with a fake `gh`. Nobody has done it with a real fork on GitHub, because every pull request so far came from a
branch of this repository or from Renovate.

## Solution

Wait condition: the first pull request from a fork that a contributor prepared through Claude Code. It carries planning
files under `.planning/`. One made by hand does not take this path.

End state: it is known whether that pull request came from the fork, targeted `main` of this repository, had the title
and the description that the page asks for, and turned no auto-merge on. Correct the page or the skill where it did not.
Ask the contributor in a friendly comment what was unclear. The pull request itself is handled as the
`handle-incoming-pull-request` skill says.
