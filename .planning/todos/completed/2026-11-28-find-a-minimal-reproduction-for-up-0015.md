---
created: 2026-11-28T03:10:00.000Z
title: Find a minimal reproduction for UP-0015
area: docs
severity: minor
files:
  - docs/upstream/0015-conflict-read-before-visibility.md
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
completed: 2026-12-22
status: completed
---

## Problem

UP-0015 records that Axon Server 2026.1.8 rejects a conflicting DCB append before the winning transaction's events are
readable by a Source request, so a single read beyond the consistency marker (ours before commit 7941ef2, and Axon's
own `ConflictDiagnosingEventStorageEngine`) can miss the conflicting event. The project works around it with a bounded
re-read in `DecisionCaptureEngine.firstEventOf`. The issue draft inside the record is withheld because it has no
minimal reproduction: a reproduction outside the project (plain engine plus Axon Server on Testcontainers) produced no
miss in more than 2,000 losing appends across 7 fresh containers. There the server did answer losers before
acknowledging the winner, but every loser's read still finished after the acknowledgement. The server-side cause is
inferred from timing (debug session .planning/debug/resolved/decision-capture-conflict-null.md), not from server source.

## Solution

TBD. Hints from the debug session: reproducing it needs a slower winning write (larger or more events, more tags) or a
faster read; the in-project race (DecisionCaptureIntegrationTest, 11 conflicting creations of one course name behind a
barrier) reproduced ~4/5 before the fix. Scratch code and logs: ~/.cache/axon5-dcb-courses/decision-capture-fix/up0015/.
Once reproducible, publish the draft per ADR-0030 (author approval, AI-assistance disclosure, self-contained text).

## Outcome

Done on 2026-12-22 by the debug session `.planning/debug/resolved/up0015-standalone-repro.md` and quick task 261222-qan
on the branch `gsd/phase-4-up0015-reproduction`: the program on the official Java connector alone and the order the
server showed are recorded in UP-0015 with the reviewed issue draft, which waits for the author's approval.
