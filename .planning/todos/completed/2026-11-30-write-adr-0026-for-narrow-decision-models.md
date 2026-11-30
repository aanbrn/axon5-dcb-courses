---
created: 2026-11-30T06:00:57.271Z
title: Write ADR-0026 for narrow decision models per slice
area: docs
severity: major
files:
  - .planning/phases/03-command-walking-skeleton/03-CONTEXT.md (D-26)
  - docs/templates/adr.md
  - .planning/debug/adrs-lack-aggregate-bridge.md
completed: 2026-11-30
status: completed
---

## Problem

Phase 3 decision D-26 ("one narrow decision model per slice; a shared model is rejected because it recreates the
aggregate") lives only in `03-CONTEXT.md`. It is the decision closest to the "Killing the Aggregate" thesis the project
exists to show, yet no ADR records it. The diagnosis of UAT gap G-03-20 found this outside that gap's scope during the
phase 03 UAT session of 2026-11-30, and the author decided to record it as its own ADR before phase 03 is closed.

## Solution

Run after `/gsd-execute-phase 03 --gaps-only`, so the ADR template already carries the guidance added by plan 03-26.
Use `/gsd-quick` on branch `gsd/phase-03-command-walking-skeleton`, before the phase is closed. Write ADR-0026 (or the
next free number after ADR-0025) for D-26 in MADR form, with a "Coming from aggregates" subsection in Context: what a
shared model would look like with aggregates, why it recreates the aggregate's contention and coupling, and how one
narrow decision model per slice keeps each consistency boundary minimal. Link it from the slice pages' related
decisions if the page format calls for it.
