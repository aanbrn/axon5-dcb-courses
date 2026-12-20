---
created: 2026-12-20T12:00:00.000Z
title: Reduce the Key Decision rows of .planning/PROJECT.md to decision and ADR
area: planning
severity: minor
files:
  - .planning/PROJECT.md:146
  - .planning/PROJECT.md:147
  - .planning/PROJECT.md:148
  - .planning/PROJECT.md:150
  - .planning/PROJECT.md:151
---

## Problem

Key Decision rows of `.planning/PROJECT.md` (`:146`, `:147`, `:148`, `:150`, `:151`) carry the rationale of ADR-0018,
ADR-0046, ADR-0033 and ADR-0037, which the ADRs own (question 2 of ADR-0029). ADR-0029 audit T-34.

## Solution

Keep in each row the decision line and its ADR ID only, where an ADR exists.

Depends on "Make an ADR-0046 amendment the owner of the Renovate rebase rule" (row `:149`). Verification: `mise x --
scripts/lint.sh`; `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` leaves no diff, or its diff is committed.
Size M.
