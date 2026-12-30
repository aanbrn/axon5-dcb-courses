---
created: 2026-12-20T12:00:00.000Z
title: Rename the file of ADR-0011 to its title
area: docs
severity: minor
files:
  - docs/adr/0011-local-runtime-and-doctor.md:7
  - docs/adr/0011-local-runtime-and-doctor.md:112-113
completed: 2026-12-30
status: completed
---

## Problem

The file name of ADR-0011 still says "and-doctor" after the doctor decision moved to ADR-0034 (`:7`, `:112-113`), so the
name no longer states the record's one decision (question 4 of ADR-0029). ADR-0029 audit T-18.

## Solution

Rename the file to `0011-local-runtime-is-one-compose-project.md` and update every live link (the old path stays only in
completed todos and records).

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles finds no broken link); `git grep -n
0011-local-runtime-and-doctor` finds only records. Size S.

## Outcome

Closed in quick task 261230-puz on 2026-12-30.

- The file has the name that this todo proposed, and its text did not change.
- No live text named the old file, so no reference had to follow.
- `link-cycles` finds cycles and no missing files, so a search for the old name proved that instead.
