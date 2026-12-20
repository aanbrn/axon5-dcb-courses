---
created: 2026-12-20T12:00:00.000Z
title: Rename docs/performance.md to docs/build-performance.md
area: docs
severity: minor
files:
  - docs/performance.md:1
  - .planning/codebase/CONCERNS.md:148
---

## Problem

`docs/performance.md` is titled "# Build performance" (`:1`), but its name suggests the system's runtime performance,
which `.planning/codebase/CONCERNS.md:148` has to tell apart from load tests. This breaks question 4 of ADR-0029.
ADR-0029 audit T-32.

## Solution

Rename the page to `docs/build-performance.md` and update its links, and rename `performance.scenarios` to match if
nothing outside the repository depends on the name.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); the gradle-profiler command in the page still runs
with the renamed scenario file. Size S.
