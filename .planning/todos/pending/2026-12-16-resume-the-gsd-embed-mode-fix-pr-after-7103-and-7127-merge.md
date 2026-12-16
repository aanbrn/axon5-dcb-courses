---
created: 2026-12-16T02:27:56.993Z
title: Resume the GSD embed-mode fix PR after 7103 and 7127 merge
area: upstream
severity: minor
files:
  - docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md
---

## Problem

The author decided on 2026-12-06 to prepare a fix pull request for each of open-gsd/gsd-core#7039, #7040, #7037 and
#7038, in that order (UP-0023). #7039 is closed, #7040 (pull request #7103) and #7037 (pull request #7127) are in
review. The fix of #7038 (embed mode drops prose, list continuation lines and fenced block contents) was paused on
2026-12-08 after three review rounds, each of which found new Markdown cases that break the block-aware summary (local
branch `fix/7038-embed-keeps-whole-blocks`, section "Paused fix pull request" of UP-0023). Nothing tracks the resume.

Condition that brings this back: #7103 and #7127 are merged into `next`, since all three change
`src/profile-output.cts`.

## Solution

Re-read UP-0023's pause notes and decide the contract first: a closed, documented set of Markdown block shapes that
embed mode keeps whole, answered by that contract rather than by more cases (bounded-contract rule). Then rebase or
redo the branch on `next`, run the reviews, and publish through ADR-0030 with the author's approval.
