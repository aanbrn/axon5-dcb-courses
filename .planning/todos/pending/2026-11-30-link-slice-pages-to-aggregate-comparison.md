---
created: 2026-11-30T06:00:57.271Z
title: Link slice pages to the aggregate comparison in DOC-07
area: docs
severity: minor
files:
  - docs/event-model/register-student.md
  - docs/event-model/create-course.md
  - docs/event-model/subscribe-student.md
  - docs/event-model/unsubscribe-student.md
  - .planning/REQUIREMENTS.md (DOC-07)
---

## Problem

The Event Modeling slice pages in `docs/event-model/*.md` describe each slice but do not connect it to how the same
scenario would look with aggregates. The per-scenario comparison with Axon 4 aggregates is DOC-07, planned for Phase 13.
The author decided during the phase 03 UAT session of 2026-11-30 not to add bridge text to the slice pages before
DOC-07, so that the comparison is written once.

## Solution

Requirement note for DOC-07 (Phase 13): when the per-scenario aggregate comparison is written, every slice page links
to the comparison for its scenario. Carry this into the Phase 13 plan for DOC-07; add no bridge text to the slice pages
before then.
