---
created: 2026-12-20T12:00:00.000Z
title: Make docs/tooling.md the one owner of the install-and-build steps
area: docs
severity: minor
files:
  - README.md:17-20
  - docs/tooling.md:8-17
completed: 2026-12-30
status: completed
---

## Problem

The install-and-build steps are written in `README.md:17-20` (Quick start) and in `docs/tooling.md:8-17` (Getting
started), against question 2 of ADR-0029. ADR-0029 audit T-28.

## Solution

The author decided on 2026-12-20: `docs/tooling.md` owns the steps, because it is the reference for tools; the README
links to them.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); follow the steps once on a clean checkout. Size S.

## Outcome

Closed in quick task 261230-8si on 2026-12-30.

- The README keeps the clone command, which stands nowhere else, and links Getting started of `docs/tooling.md`. That
  section now says which steps build the project and which prepare a change, and that the build needs Docker.
- Three copies that this todo misses are gone as well: `mise install` and the plugins of Claude Code on the page of the
  local runtime, and `lefthook install` in `.github/CONTRIBUTING.md`. The comment in `lefthook.yml` stays, because the
  file does nothing before that command has run.
