---
phase: quick-261207-w5k
plan: 01
subsystem: upstream
tags: [upstream, gsd, UP-0023, ADR-0013]
requires: []
provides:
  - "Local, unpublished fix branch fix/7038-embed-keeps-whole-blocks in the upstream clone, kept as the starting point of a reduced fix"
  - "Three independent review reports and the evidence of the block-aware summary under /Users/afanasyev/.cache/gsd-7038/"
affects: [UP-0023]
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified: []
key-decisions:
  - "Author, 2026-12-08: fenced blocks are omitted whole in all three sections (review round 1, M1: the shared write adds blank lines inside kept fenced blocks)"
  - "Author, 2026-12-08: conservative list-item end rule after two review rounds with a major finding"
  - "Author, 2026-12-08: pause this pull request; first ask the maintainers on #7038 about the two root problems (no CommonMark parser, a write that is not fence-aware) and report the write defect as its own issue, then prepare a reduced fix after their answer"
metrics:
  completed: 2026-12-08
status: incomplete
---

# Quick task 261207-w5k: upstream fix pull request for #7038 (UP-0023), paused

## Outcome

Paused before Checkpoint A closed, by the author's decision of 2026-12-08. Nothing reached GitHub: no push, no pull
request, no comment. The clone holds the local branch `fix/7038-embed-keeps-whole-blocks` at `1c820f69d` on
`upstream/next` `9463e34dd`, one `fix(#7038)` commit; `fix/7040-auto-unedited-sections` keeps `9b8d3817b`.

## What was done

- Task 1: the competing pull request search found none (evidence `search.txt`); the issue's reproduction failed on
  the base and passed with a block-aware summary (`summarizeCodebaseDocument`, reusing `matchFenceDelimiter`).
- Task 2: 26 `#7038:` tests (fix rows, characterization rows, two fast-check properties); on a base build 15 fail and
  11 pass, on the head all 53 tests of the file pass; lint and lint:ci exit 0; docs row and changeset (`pr: 0`).
- Checkpoint A, three review rounds:
  - Round 1: 2 Major, 4 Minor, 2 Nit. M1 (the write adds blank lines inside a kept fenced block) led to omitting
    fenced blocks whole; M2 (a wrapped `2024.` prose line kept as a numbered item) fixed with paragraph state.
  - Round 2: 1 Major, 5 Minor, 3 Nit. M1 (continuation lines starting with `<` or `=` cut the item) led to the
    conservative item-end rule.
  - Round 3: 1 Major, 3 Minor, 3 Nit. M1: fences on an item's first line or in nested items are not tracked; m1: a
    `1)` item merges with a following row because the write's list rule knows only `N.`.
  - Dispositions of rounds 1 and 2: `/Users/afanasyev/.cache/gsd-7038/evidence/round-*-dispositions.md`; reports:
    `/Users/afanasyev/.cache/gsd-7038/reviews/`.

## Why paused

Every round found a further layer of the same two root problems, which one fix pull request cannot remove:

1. gsd-core has no CommonMark parser, so any hand-written block reader approximates CommonMark and edge cases keep
   appearing.
2. The shared Markdown write (`_normalizeMd` in `src/shell-command-projection.cts`) is not fence-aware: it adds blank
   lines inside fenced blocks, collapses blank-line runs and recognises only `N.` ordered markers; the Agent Brief was
   written without this.

## Deviations

- The fix reused `matchFenceDelimiter` from `src/markdown-sectionizer.cts` (one new import line), which the plan had
  not foreseen; the `no-adhoc-markdown-parsing` lint guards that seam.
- Two mid-task questions were put to the author (fenced blocks; a third round); the author asked that execution
  details be decided without such menus from now on.

## Follow-ups

- Next quick task: a comment on #7038 about the two root problems and the scope the maintainers want, and an issue
  for the write's fence handling (ADR-0013 steps, author approval before posting).
- After the maintainers answer: a reduced fix (fence lines skipped, continuation lines kept with their bullet,
  numbered items kept, no whole-document fallback) from this branch.
