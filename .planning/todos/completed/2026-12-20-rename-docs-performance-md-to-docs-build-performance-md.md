---
created: 2026-12-20T12:00:00.000Z
title: Rename docs/performance.md to docs/build-performance.md
area: docs
severity: minor
files:
  - docs/performance.md:1
  - .planning/codebase/CONCERNS.md:142
completed: 2026-12-30
status: completed
---

## Problem

`docs/performance.md` is titled "# Build performance" (`:1`), but its name suggests the system's runtime performance,
which `.planning/codebase/CONCERNS.md:142` has to tell apart from load tests. This breaks question 4 of ADR-0029.
ADR-0029 audit T-32.

## Solution

Rename the page to `docs/build-performance.md` and update its links, and rename `performance.scenarios` to match if
nothing outside the repository depends on the name.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); the gradle-profiler command in the page still runs
with the renamed scenario file. Size S.

## Outcome

Closed in quick task 261230-pv1 on 2026-12-30.

- The page is `docs/build-performance.md` and the scenario file is `build-performance.scenarios`. Nothing outside the
  repository depends on the old names: gradle-profiler has no default scenario file, and the OpenSSF Best Practices
  entry links neither file.
- The live references stood in three map documents, not only in `CONCERNS.md`: `STACK.md` and `STRUCTURE.md` follow too.
- The header of the scenario file no longer repeats the command of the page and no longer points back to it (question 3
  of ADR-0029).
- The page said that every test task runs in parallel forks. It now says that the component and integration tests run in
  one fork, as `courses.test-suites` sets it.
