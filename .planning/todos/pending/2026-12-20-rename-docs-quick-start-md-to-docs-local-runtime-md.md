---
created: 2026-12-20T12:00:00.000Z
title: Rename docs/quick-start.md to docs/local-runtime.md
area: docs
severity: minor
files:
  - docs/quick-start.md:3
  - README.md:13
  - README.md:22
---

## Problem

`docs/quick-start.md` starts the local runtime (`:3`), while the README has a different "Quick start" (`README.md:13`,
`:22`), so the name states another purpose (question 4 of ADR-0029). ADR-0029 audit T-31.

## Solution

Rename the page to `docs/local-runtime.md` and update its links.

Depends on "Make docs/tooling.md the one owner of the install-and-build steps" (the README section changes too).
Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); `git grep -n quick-start.md` finds only records.
Size S.
