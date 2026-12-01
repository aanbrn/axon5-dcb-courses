---
created: 2026-11-30T07:30:10.424Z
title: Rename the interim milestone audit to v1.0 at the v1 audit
area: planning
severity: minor
files:
  - .planning/v1-phase-02-MILESTONE-AUDIT.md
  - .claude/gsd-core/workflows/audit-milestone.md:193
  - .claude/gsd-core/bin/lib/artifacts.cjs:40
---

## Problem

The interim milestone audit through Phase 02 (audited 2026-11-23, committed with the Phase 2 PR in `9ae2d94`) was saved
as `.planning/v1-phase-02-MILESTONE-AUDIT.md`. The artifact type is standard (`/gsd-audit-milestone` writes
`v{version}-MILESTONE-AUDIT.md`, step 6 of `audit-milestone.md`), but the name and the partial scope are not:

- GSD expects a version of the form `vX.Y`; `isCanonicalPlanningFile` accepts `v1.0-MILESTONE-AUDIT.md` and rejects
  `v1-phase-02-MILESTONE-AUDIT.md`, so `complete-milestone` and `milestone-summary` will not find it and `/gsd-health`
  may report it as a stray root file.
- `audit-milestone` audits a whole milestone; an "interim audit through Phase 02" scope is not a GSD concept.

## Solution

When `/gsd-audit-milestone` runs for milestone v1, end with only the canonical `.planning/v1.0-MILESTONE-AUDIT.md`:
either rename the interim file to that name before the audit and let the workflow update it, or let the workflow write
the canonical file and remove the interim one in the same change. Keep anything from the interim report that the full
audit still needs (for example its tech-debt items) by folding it into the canonical report.
