---
created: 2026-12-16T02:27:56.993Z
title: Send the GSD fix PR for 7119 fenced-block blank lines
area: upstream
severity: minor
files:
  - docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md
---

## Problem

open-gsd/gsd-core#7119 (UP-0028): GSD's shared Markdown write adds blank lines inside fenced code blocks, so
`generate-claude-md` changes the code it copies into `CLAUDE.md`. The issue ends with our offer "Happy to send a PR with
a regression test for the option you pick.", the maintainers confirmed the bug on 2026-12-12, and the Agent Brief states
the desired behaviour. The author decided on 2026-12-16 to send the pull request.

Condition that brings this back: the fingerprint pull request of #7206 is published, so this one does not conflict
with our own open work in `src/profile-output.cts` and the shared write. This is the first of the three offered fixes
(#7119, #7129, #7107).

## Solution

Implement the behaviour of the Agent Brief on `next`, with the regression tests the record's reproduction gives, and
publish through the steps of ADR-0030 with the author's approval before anything is posted.
