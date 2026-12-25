---
created: 2026-12-16T02:27:56.993Z
title: Send the GSD fix PR for 7107 map-codebase CLAUDE.md refresh
area: upstream
severity: minor
files:
  - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
completed: 2026-12-24
status: completed
---

## Problem

open-gsd/gsd-core#7107 (UP-0027): after `/gsd-map-codebase`, `.claude/CLAUDE.md` keeps the Stack, Conventions and
Architecture fallback text, and the Stack text promises that mapping will populate it. The issue ends with our offer to
send a pull request, and the maintainers confirmed the bug on 2026-12-12 with the ruling of an offer at the end of the
map to run `generate-claude-md --auto` when a section still holds fallback text and the user agrees. The author decided
on 2026-12-16 to send the pull request.

Condition that brings this back: #7103 is merged (the refresh through `--auto` needs it) and the pull request for #7129
is published (the last of the three offered fixes).

## Solution

Implement the maintainers' ruling on `next` (the `offer_next` question in `map-codebase.md` and the fallback text that
promises population), and publish through the steps of ADR-0030 with the author's approval before anything is posted.

## Condition changed (2026-12-23)

trek-e opened open-gsd/gsd-core#7353 for #7129 on 2026-12-23 (UP-0029), so our own pull request for #7129 is not sent
and its todo is closed. This todo keeps the order of our offered fixes: it follows the pull request for #7119, unit UG5
after unit UG3 of the work plan, and stays pending until its pull request is published.

## Outcome

Closed on 2026-12-24 in quick task 261224-k17 without our own pull request.

- trek-e opened open-gsd/gsd-core#7379 for #7107 at 12:44:21Z on 2026-12-23, so the fix that this todo planned is not
  needed and the order of its section Condition changed no longer applies.
- UP-0027 records the pull request and waits for #7379 to merge and ship.
- Unit UG5 of the work plan is marked done by the maintainer.
