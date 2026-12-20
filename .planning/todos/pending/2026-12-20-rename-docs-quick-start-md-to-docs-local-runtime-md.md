---
created: 2026-12-20T12:00:00.000Z
title: Rename docs/quick-start.md to docs/local-runtime.md
area: docs
severity: minor
files:
  - docs/quick-start.md:3
  - docs/quick-start.md:11
  - README.md:13
  - README.md:22
---

## Problem

`docs/quick-start.md` starts the local runtime (`:3`), while the README has a different "Quick start" (`README.md:13`,
`:22`), so the name states another purpose (question 4 of ADR-0029). It also copies a plugin count, `:11` "the project's
two plugins", which `.claude/settings.json` owns (question 2). ADR-0029 audit T-31.

## Solution

Rename the page to `docs/local-runtime.md` and update its links; write "the project's plugins".

Depends on "Make docs/tooling.md the one owner of the install-and-build steps" (the README section changes too).
Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); `git grep -n quick-start.md` finds only records.
Size S.
