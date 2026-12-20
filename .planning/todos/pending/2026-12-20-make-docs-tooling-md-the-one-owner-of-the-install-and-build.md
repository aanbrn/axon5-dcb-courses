---
created: 2026-12-20T12:00:00.000Z
title: Make docs/tooling.md the one owner of the install-and-build steps
area: docs
severity: minor
files:
  - README.md:17-20
  - docs/tooling.md:8-17
---

## Problem

The install-and-build steps are written in `README.md:17-20` (Quick start) and in `docs/tooling.md:8-17` (Getting
started), against question 2 of ADR-0029. ADR-0029 audit T-28.

## Solution

The author decided on 2026-12-20: `docs/tooling.md` owns the steps, because it is the reference for tools; the README
links to them.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos); follow the steps once on a clean checkout. Size S.
