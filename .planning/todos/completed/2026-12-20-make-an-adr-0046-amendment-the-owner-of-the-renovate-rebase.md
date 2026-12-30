---
created: 2026-12-20T12:00:00.000Z
title: Make an ADR-0046 amendment the owner of the Renovate rebase rule
area: docs
severity: minor
files:
  - .planning/PROJECT.md:149
  - docs/tooling.md:964-975
  - renovate.json5:468-469
completed: 2026-12-30
status: completed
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

## Outcome

Closed in quick task 261230-8si on 2026-12-30.

- The owner is ADR-0050 and not ADR-0046. The audit recommended ADR-0046 "next to the other Renovate rules, because no
  ADR owned it", and the author accepted that. ADR-0050 was written later, on 2026-12-26, and the author agreed to the
  change on 2026-12-30. ADR-0046 does hold more Renovate settings than the wait of seven days, but each follows from the
  age of an update. ADR-0050 decides what an update costs in review and CI time and lists the updates that merge
  themselves, on which the rebase rule depends.
- `docs/tooling.md` keeps one line on how a person has such a pull request merged. `renovate.json5`, the decision row of
  `.planning/PROJECT.md` and the update-dependencies skill, which this todo misses, cite ADR-0050.
- In `renovate.json5` only comments changed: both versions parse to the same configuration.
