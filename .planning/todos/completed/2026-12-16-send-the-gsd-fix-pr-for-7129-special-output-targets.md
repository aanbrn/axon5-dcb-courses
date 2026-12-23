---
created: 2026-12-16T02:27:56.993Z
title: Send the GSD fix PR for 7129 special output targets
area: upstream
severity: minor
files:
  - docs/upstream/0029-gsd-claude-md-special-output-target.md
completed: 2026-12-23
status: completed
---

## Problem

open-gsd/gsd-core#7129 (UP-0029): `generate-claude-md` and `generate-claude-profile` fail with `EACCES` on
`--output /dev/stdout` and hang on a FIFO. The issue ends with our offer "Happy to send a PR with the regression test.",
the maintainers confirmed the bug on 2026-12-12 (the triage ran on macOS only, while the record's verification asks for
macOS and Linux), and the Agent Brief states the desired behaviour. The author decided on 2026-12-16 to send the pull
request.

Condition that brings this back: the pull request for #7119 is published (the second of the three offered fixes).

## Solution

Implement the behaviour of the Agent Brief on `next`, prove it on macOS and Linux, and publish through the steps of
ADR-0030 with the author's approval before anything is posted.

## Outcome

Closed on 2026-12-23 in quick task 261223-lxf without our own pull request.

- trek-e opened open-gsd/gsd-core#7353 for #7129 at 05:42:15Z on 2026-12-23, so the fix that this todo planned is not
  needed.
- UP-0029 records the pull request and waits for #7353 to merge and ship.
- Unit UG4 of the work plan is marked done by the maintainer.
