---
created: 2026-12-14T15:40:54.706Z
title: Make docs/tooling.md follow ADR-0029
area: docs
severity: minor
files:
  - docs/tooling.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The audit of quick task 261214-ssv found that `docs/tooling.md` (about 1,260 lines) holds several procedures that other
artifacts own. The reading covered the headings of the whole file and lines 378-385, 626-716, 752-795 and 837-875.

Rule 2 (one owner, no copy):

- "The procedure in brief" (lines 778-791) restates the procedure of the skill `reconcile-knowledge`, and lines 785-786
  restate its frequency rule. The same rule sits in ADR-0004 lines 483-486.
- The Shell tests bullet of the Lint section (lines 381-385 and following) restates the Build Rule of
  `.claude/CLAUDE.md` (line 469).
- "Reviews" restates the review brief of an upstream issue draft (lines 640-645 and 696-712), owned by ADR-0013
  (amendment of 2026-12-12). Four other artifacts hold the same sentences.
- "Vendored skills" (lines 864-870) restates the update procedure of the README of `dynamic-consistency-boundaries`
  (check when Renovate proposes an Axon update, review the diff, copy the files, record the approval).

Rule 1 (one purpose): the file is the tooling inventory, and it also holds the procedures of the reviews, the knowledge
reconciliation, the skill admission and the upstream pull request review (headings at lines 626, 752, 796, 979 and
1018). They change when the process changes, not when a tool changes.

## Solution

After ADR-0029 merges, in its own change: keep in the file the tools, their versions, their commands and the check each
one has. Move each procedure to its owner (the skill, the ADR or the README) and leave a pointer, or move the
procedure sections into a page of their own when no other owner exists. Review the change with the review question of
ADR-0029, and read the whole file for that review, because this audit read parts of it.
