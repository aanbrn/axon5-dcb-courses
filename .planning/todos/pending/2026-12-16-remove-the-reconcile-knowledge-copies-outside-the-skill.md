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
