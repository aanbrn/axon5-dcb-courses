---
created: 2026-11-30T06:30:00.000Z
title: Update GSD from 1.23.0 to 1.24.0 after its cooldown
area: tooling
severity: minor
files:
  - governance/gsd-version
  - docs/tooling.md
completed: 2026-12-11
status: completed
---

## Problem

GSD 1.24.0 was published 2026-11-29T19:36Z, so its 7-day npm cooldown ends 2026-12-06. It follows the 1.23.0 update.

## Solution

Not before 2026-12-06 and only after the 1.23.0 update: same procedure as "GSD updates" in docs/tooling.md, with `npx -y @opengsd/gsd-core@1.24.0 --claude --local`, never while a phase wave is running.
