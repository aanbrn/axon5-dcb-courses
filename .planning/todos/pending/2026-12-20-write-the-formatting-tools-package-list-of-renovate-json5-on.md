---
created: 2026-12-20T12:00:00.000Z
title: Write the formatting-tools package list of renovate.json5 once
area: ci
severity: minor
files:
  - renovate.json5:301-310
  - renovate.json5:341-350
  - renovate.json5:472
---

## Problem

The package list of the formatting tools is written twice in `renovate.json5`, at `:301-310` (the group) and `:341-350`
(the automerge rule). This breaks question 2 of ADR-0029. ADR-0029 audit T-57.

## Solution

Match the automerge rule on the group, for example with `matchJsonata` as `:472` already does.

Verification: `mise x -- scripts/lint.sh` (renovate step); `renovate-config-validator`; a Renovate dry run shows the
same automerge set. Size S.
