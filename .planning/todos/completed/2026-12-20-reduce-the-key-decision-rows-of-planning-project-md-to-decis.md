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
completed: 2026-12-30
status: completed
---

## Problem

Key Decision rows of `.planning/PROJECT.md` (`:146`, `:147`, `:148`, `:150`, `:151`) carry the rationale of ADR-0018,
ADR-0046, ADR-0033 and ADR-0037, which the ADRs own (question 2 of ADR-0029). ADR-0029 audit T-34.

## Solution

Keep in each row the decision line and its ADR ID only, where an ADR exists.

Depends on "Make an ADR-0046 amendment the owner of the Renovate rebase rule" (row `:149`). Verification: `mise x --
scripts/lint.sh`; `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` leaves no diff, or its diff is committed.
Size M.

## Outcome

Closed in quick task 261230-pud on 2026-12-30.

- All 41 rows were read, not only the five named above. In eleven rows the Rationale cell now holds only the id of the
  ADR that gives the reason: ADR-0002, ADR-0003, ADR-0010 with ADR-0058, ADR-0014 with ADR-0043, ADR-0018, ADR-0020 with
  ADR-0021, ADR-0026, ADR-0033, ADR-0037, ADR-0046 and ADR-0050. The row on upstream-first lost the half of its reason
  that ADR-0013 gives.
- The Qodana row (`:146`) stays, and so do seven more rows that name an ADR. Their reason stands in no ADR, so the table
  is its only owner.
- No decision changed, and no generated section of `.claude/CLAUDE.md`.
