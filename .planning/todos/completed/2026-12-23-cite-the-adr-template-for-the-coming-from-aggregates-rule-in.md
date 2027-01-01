---
created: 2026-12-23T07:59:08.035Z
title: Cite the ADR template for the Coming from aggregates rule in the DOC-03 roadmap row
area: docs
severity: minor
files:
  - .planning/ROADMAP.md:387
  - docs/templates/adr.md:32-50
---

## Problem

The `DOC-03, UPS-01..04` row of `.planning/ROADMAP.md:387` restates the `Coming from aggregates` rule that
`docs/templates/adr.md:32-50` owns: when the subsection is added, its length, its reader, what it tells, the DCB terms,
the `In this project` heading, the check script and the author's reading. The row then also says "as
`docs/templates/adr.md` describes". This is a "no" to question 2 of ADR-0029, and the copy can drift.

The row also holds planning rules that the template does not own: the plan puts the subsection into its must-haves,
routes the research rows that contrast aggregates into `read_first`, and gives the writer no drafted text.

## Solution

End state: the row cites the template for the rule and keeps only what concerns planning and the phase, each of which
is written nowhere else. Proof: a search of the row finds no length, reader or term condition of the subsection,
`scripts/adr/test-check-coming-from-aggregates.sh` and `mise x -- scripts/lint.sh` pass. Change the row through the GSD
verb that covers a roadmap edit, or ask the author if none does. Size S.

## Outcome

Closed by a `/gsd-fast` edit on 2027-01-01. The row cites the template for the rule and keeps what concerns planning. What
DOC-07 and DOC-08 add stands in the template and in `.planning/REQUIREMENTS.md`.
