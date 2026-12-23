---
created: 2026-12-20T12:00:00.000Z
title: Write the formatting-tools package list of renovate.json5 once
area: ci
severity: minor
files:
  - renovate.json5:301-310
  - renovate.json5:341-350
  - renovate.json5:472
completed: 2026-12-23
status: completed
---

## Problem

The package list of the formatting tools is written twice in `renovate.json5`, at `:301-310` (the group) and `:341-350`
(the automerge rule). This breaks question 2 of ADR-0029. ADR-0029 audit T-57.

## Solution

Match the automerge rule on the group, for example with `matchJsonata` as `:472` already does.

Verification: `mise x -- scripts/lint.sh` (renovate step); `renovate-config-validator`; a Renovate dry run shows the
same automerge set. Size S.

## Outcome

Done in quick task 261223-cbg (2026-12-23) in quick batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`.

- The package list of the formatting and analysis tools stands only in their group rule of `renovate.json5`, and the
  patch automerge rule matches the group with `matchJsonata` on `groupName`.
- Renovate's rule engine (45.38.0) gave the same automerge value and group for all 85 cases of the matrix, and a lookup
  dry run on two fixtures proposed the same upgrades.
- The `renovate` lint step passes.

The plan and the summary are in
`.planning/quick/261223-cbg-write-the-formatting-tools-package-list-of-renovate-json5-on/`.
