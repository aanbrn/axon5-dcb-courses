---
created: 2026-12-10T10:09:00.000Z
title: Extract the learnings of phases 1, 2 and 3 before planning Phase 4
area: planning
severity: minor
files:
  - .planning/phases/
  - docs/adr/0004-gsd-configuration.md
---

## Problem

No phase has a `LEARNINGS.md` yet. The reconciliation step that runs at each phase ship (`reconcile-knowledge`, ADR-0004)
extracts the learnings of the phase that ships, so it cannot cover phases 1, 2 and 3, which shipped before it existed.
GSD's graduation scan promotes recurring learnings across phases, and it becomes active only once three phases hold at
least five items.

## Solution

- Run `/gsd-extract-learnings` for phases 1, 2 and 3 on one branch.
- Keep `features.global_learnings` unset (off, ADR-0004).
- Review the three `LEARNINGS.md` files with the author and commit them.
- This is the catch-up for the reconciliation step. Do it before the agent skills survey and before Phase 4 planning.

## Outcome (2026-12-14)

- `/gsd-extract-learnings` ran for phases 1, 2 and 3; slice agents read every plan and summary in full and per-phase
  agents merged them with every verification, UAT and review disposition (773 learnings).
- With the author, the extraction became an interim retrospective in `.planning/RETROSPECTIVE.md` (GSD template, kept
  compatible with the milestone-end step), and the `LEARNINGS.md` files keep only the 155 items that would change a
  future plan and that no owner records yet; the full extraction is commit 74ee40ad.
- `features.global_learnings` stays unset.
- Routing the kept items to their owners is the todo "Route the learnings of phases 1-3 to their owners".
