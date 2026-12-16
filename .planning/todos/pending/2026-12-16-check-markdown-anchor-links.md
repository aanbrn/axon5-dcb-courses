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
