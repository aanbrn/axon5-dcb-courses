---
created: 2026-12-16T16:00:00.000Z
title: Remove the reconcile-knowledge copies outside the skill
area: tooling
severity: minor
files:
  - governance/gsd-capabilities/reconcile-knowledge/capability.json
  - .planning/knowledge-reconciliation.md
  - scripts/doctor.sh
---

## Problem

Quick task 261216-neg made the reconcile-knowledge skill cite ADR-0032, but three copies remain outside it: the inline
fragment of `governance/gsd-capabilities/reconcile-knowledge/capability.json:27` (governed) summarises the skill's
steps; the lead of `.planning/knowledge-reconciliation.md:3-6` restates the baseline and naming rule of the skill's Log
format; and the comment at `scripts/doctor.sh:514` (governed) still cites ADR-0004 for the capability, which ADR-0032
now owns.

## Solution

Make the fragment name the skill instead of retelling its steps, make the log lead point to the skill's Log format,
and repoint the doctor comment to ADR-0032. Edit the governed files with the Edit tool; the pull request needs the
`governance-approved` label.

## Outcome

2026-12-17, quick task 261217-kf4: the three copies now point to the skill. The inline fragment of the capability names
the skill and no longer retells its steps, and the capability description does the same; the fragment keeps only its
own instruction to the orchestrator, that the step never blocks the ship and that a skipped run or a missing skill file
is reported in one line. The lead of `.planning/knowledge-reconciliation.md` points to the section "Log format" of the
skill instead of restating the baseline and the naming rule. The comment above `check_gsd_capabilities` in
`scripts/doctor.sh` cites ADR-0032, which owns the capability since quick task 261216-anp.
