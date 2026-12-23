---
created: 2026-12-20T12:00:00.000Z
title: Rename scripts/adr/shape-check.sh to check-coming-from-aggregates.sh
area: ci
severity: minor
files:
  - scripts/adr/shape-check.sh:2
  - docs/templates/adr.md:19
  - docs/templates/adr.md:43
completed: 2026-12-23
status: completed
---

## Problem

`scripts/adr/shape-check.sh` checks one subsection, "Shape check for an ADR with a `### Coming from aggregates`
subsection" (`:2`), but its name promises a check of the ADR's whole shape (question 4 of ADR-0029). ADR-0029 audit
T-52.

## Solution

Rename the script and its test to `check-coming-from-aggregates.sh`; update `docs/templates/adr.md:19`, `:43` and every
caller.

Verification: the renamed shell test (`env -i`); `mise x -- scripts/lint.sh`. Size S.

## Outcome

Done in quick task 261223-cbe (2026-12-23) in quick batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`.

- The check and its shell test are `scripts/adr/check-coming-from-aggregates.sh` and
  `scripts/adr/test-check-coming-from-aggregates.sh`, with unchanged behaviour and output.
- The ADR template, ADR-0044 (with a dated note), the Key Decisions row of PROJECT.md, the conventions row of ROADMAP.md
  and the seed breadcrumb cite the new name.

The plan and the summary are in
`.planning/quick/261223-cbe-rename-scripts-adr-shape-check-sh-to-scripts-adr-check-comin/`.
