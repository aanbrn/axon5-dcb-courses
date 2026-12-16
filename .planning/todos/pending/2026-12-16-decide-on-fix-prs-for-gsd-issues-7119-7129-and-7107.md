---
created: 2026-12-16T02:27:56.993Z
title: Decide on fix PRs for GSD issues 7119, 7129 and 7107
area: upstream
severity: minor
files:
  - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
  - docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md
  - docs/upstream/0029-gsd-claude-md-special-output-target.md
---

## Problem

Each of open-gsd/gsd-core#7119 (Markdown writes add blank lines inside fenced blocks, UP-0028), #7129
(`generate-claude-md` hangs or fails on `/dev/stdout` and a FIFO, UP-0029) and #7107 (`/gsd-map-codebase` leaves the
fallback text in `CLAUDE.md`, UP-0027) ends with our offer to send a fix pull request, and the maintainers confirmed
all three on 2026-12-12. The records leave the decision to prepare those pull requests to the author, and none was
taken, so an offer we made stays unanswered.

## Solution

Recommendation (2026-12-16): prepare them one at a time after the fingerprint pull request of #7206, in the order
#7119, #7129, #7107. All three touch the same module as our open pull requests #7103 and #7127, so starting earlier
would conflict with our own work, and #7107's refresh through `--auto` depends on #7103. Each goes through ADR-0030 with
the author's approval before publication. If the author declines one, say so in its issue so the maintainers do not
wait for our pull request.
