---
created: 2026-12-20T12:00:00.000Z
title: Drop the link back to the README from .github/SECURITY.md
area: docs
severity: minor
files:
  - .github/SECURITY.md:4
  - README.md:29
---

## Problem

`.github/SECURITY.md:4` links to the README, which links to it at `README.md:29`: a two-way link that only mentions the
other artifact (question 3 of ADR-0029). ADR-0029 audit T-30.

## Solution

Keep the words, drop the link.

Verification: `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size S.
