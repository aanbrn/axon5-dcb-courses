---
created: 2026-12-20T12:00:00.000Z
title: Make an ADR-0046 amendment the owner of the Renovate rebase rule
area: docs
severity: minor
files:
  - .planning/PROJECT.md:149
  - docs/tooling.md:964-975
  - renovate.json5:468-469
---

## Problem

The Renovate rebase rule is owned by no ADR: the decision row `.planning/PROJECT.md:149` states it,
`docs/tooling.md:964-975` states it again, and the last package rule of `renovate.json5` points back to the page,
`:468-469` "(see docs/tooling.md, Notes)". That is a second copy and a back pointer (questions 2 and 3 of ADR-0029).
ADR-0029 audit T-25.

## Solution

The author decided on 2026-12-20: the rule becomes an amendment of ADR-0046, next to the other Renovate rules. The
`renovate.json5` comment cites ADR-0046 instead of the page; the tooling copy goes; the PROJECT.md row keeps the
decision line and ADR-0046.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (renovate step, link-cycles). Size S.
