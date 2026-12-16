---
created: 2026-12-16T16:00:00.000Z
title: State the one-run-reports-every-check rule in ADR-0034
area: docs
severity: minor
files:
  - docs/adr/0034-doctor-diagnoses-the-environment.md
  - docs/tooling.md
  - scripts/doctor.sh
---

## Problem

Finding F-1 of quick task 261216-nee: decision D-28 and the header of `scripts/doctor.sh` say that one doctor run
reports every check instead of stopping at the first failure, and `docs/tooling.md` used to restate it, but ADR-0034,
the owner of the doctor's behaviour, leaves it out of its "Diagnose only" bullet. The rule therefore has no owner that
states it.

## Solution

Add the rule to ADR-0034 (update note with the date), then make `docs/tooling.md` and the `scripts/doctor.sh` header
cite it instead of stating it. Check the ADR path with `ls docs/adr/0034-*` first.
