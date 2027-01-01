---
created: 2027-01-01T06:20:00.000Z
title: Report the verify gates of UP-0043 to GSD
area: upstream
severity: minor
files:
  - docs/upstream/0043-gsd-recommended-verify-gates-pass-on-failure.md
completed: 2027-01-01
status: completed
---

## Problem

Two verify gates that GSD recommends to its planner pass when the file they read is missing. UP-0043 holds the gates,
the steps that show it, the cause and the searches. Nothing is reported yet, and UPS-03 asks for a report.

## Solution

End state: the defect is reported to open-gsd/gsd-core with the author's approval, and UP-0043 has the status `reported`
with the link. Follow `upstream-contribution` and `contribute-to-gsd-core`. Search again first: the epic
open-gsd/gsd-core#7868, which turns the rules about plans into checks, can have child issues by then that the report
should join. Size S.

## Outcome

Closed in quick task 270101-le3 on 2027-01-01: published as open-gsd/gsd-core#8168 with the author's approval, and UP-0043
has the status `reported`. The epic had no child issue, so the report is an issue of its own. It offers no pull request.
