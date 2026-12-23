---
created: 2026-12-16T16:00:00.000Z
title: Check Markdown anchor links
area: tooling
severity: minor
files:
  - scripts/lint.sh
  - docs/tooling.md
---

## Problem

Quick task 261216-nee found three links into ADR-0018 whose `#anchor` no longer existed after ADR-0018 was split; the
links stayed broken silently because no check reads anchors. The `link-cycles` step resolves link targets as files only.

## Solution

Add anchor resolution to an existing lint step (or a small step of `scripts/lint.sh` with its shell test) that fails
when a relative Markdown link names a heading anchor the target file does not have, using GitHub's slug rules. Plant a
broken anchor in the test to prove it fails.

## Outcome

Done in quick task 261222-x36 (2026-12-23) on the branch `worktree-agent-a877fe8bc270223f4`. The new `link-anchors` step
of `scripts/lint.sh` fails when a relative Markdown link names a heading anchor that its target does not have, by
GitHub's slug rule. The header of `scripts/lint/link-anchors.sh` owns which links and headings count, the Markdown
reading that it shares with `link-cycles` is in `scripts/lib/markdown-links.awk`, and its cases in
`scripts/lint/test-link-anchors.sh` plant broken anchors. The 17 broken anchor links that planning records only quoted
are now in code spans. The plan and the summary are in `.planning/quick/261222-x36-work-plan-unit-d3-the-lint-steps-own-the/`.
