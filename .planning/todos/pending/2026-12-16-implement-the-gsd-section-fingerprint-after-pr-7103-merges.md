---
created: 2026-12-16T02:27:56.993Z
title: Implement the GSD section fingerprint after PR 7103 merges
area: upstream
severity: minor
files:
  - docs/upstream/0034-gsd-claude-md-section-fingerprint.md
---

## Problem

The maintainers approved open-gsd/gsd-core#7206 on 2026-12-15 (UP-0034, ruling comment 7752191057): `generate-claude-md`
stamps a fingerprint of what it wrote into each managed section's start marker, so `--auto` can tell a hand edit from
a section it wrote itself. The ruling sequences it after the fix of #7040 (our pull request #7103), and nobody else will
write it: the proposal is ours.

Condition that brings this back: #7103 is merged into `next`.

## Solution

Prepare the pull request on `next` after #7103 lands, through the steps of ADR-0030, with the author's approval before
anything is published. The design is in UP-0034 (Root cause, Recommendation and the approved issue text): one ordered
marker pair per fingerprint, skipped and untouched sections kept byte for byte, an unrecognized fingerprint or unpaired
markers fall back to today's comparison. The keep-on-mismatch proposal follows as its own enhancement once the
fingerprint is settled.

## Condition met (2026-12-16)

#7103 merged into `next` at 15:52:37Z on 2026-12-16 (UP-0025), so the work is due. It is scheduled as unit UG2 of the
work plan, and the todo stays pending until the pull request is published.
