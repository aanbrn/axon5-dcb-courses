---
created: 2026-12-19T00:31:12.852Z
title: Close the milestone with archive-quick
area: planning
severity: minor
files:
  - .planning/STATE.md:179
  - .claude/gsd-core/workflows/complete-milestone.md:297
  - .claude/gsd-core/workflows/cleanup.md:217
---

## Problem

The `### Quick Tasks Completed` table of `.planning/STATE.md` grows with every quick task of the milestone. On
2026-12-19 STATE.md was 87 KB (about 22k tokens), most of it the table of about 300 rows. Every GSD planner and
executor reads STATE.md, so a quick batch of 18 agents spent about 400k tokens on the table alone.

GSD already handles this: `/gsd-complete-milestone --archive-quick` moves every directory under `.planning/quick/` into
`.planning/milestones/v<X.Y>-quick/`, writes a README index there and clears the data rows of the table
(`complete-milestone.md`, step `archive_milestone`). Without the flag the table stays. Clearing the table by hand before
the milestone closes would bypass that mechanism.

Brings it back: closing the current milestone.

## Solution

Run `/gsd-complete-milestone` with `--archive-quick` when the milestone closes. If the milestone was closed without the
flag, run `/gsd-cleanup`, which offers the same quick-task archival for a closed milestone (`cleanup.md`).
