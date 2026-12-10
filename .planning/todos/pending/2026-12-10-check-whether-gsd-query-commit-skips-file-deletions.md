---
created: 2026-12-10T10:09:30.000Z
title: Check whether GSD query commit skips file deletions
area: tooling
severity: minor
files:
  - docs/upstream/
  - docs/adr/0013-upstream-records-and-workaround-markers.md
---

## Problem

During the UP-0004 work, a `gsd_run query commit ... --files <deleted path>` call answered `nothing_to_commit` and listed
the deletion under `skipped_files`. A commit of a deleted file through the SDK may therefore be dropped silently.

## Solution

- Reproduce it on the pinned GSD in a scratch repository: commit the deletion of a tracked file through
  `gsd_run query commit` and read the answer.
- If it holds, record it under `docs/upstream/` and report it through ADR-0013 (search the upstream issues first).
