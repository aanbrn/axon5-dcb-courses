---
created: 2026-12-14T15:40:54.706Z
title: Make the upstream-issue template follow ADR-0029
area: docs
severity: minor
files:
  - docs/templates/upstream-issue.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The audit of quick task 261214-ssv read `docs/templates/upstream-issue.md` in full (51 lines). Its comment restates
process rules that other artifacts own, which breaks rule 2 of ADR-0029 (one owner, no copy). The skeleton itself (lines
20-51) is the template's own shape and violates nothing.

- Lines 8-12 restate who reviews an issue draft (a fresh agent and Codex), the footer and the review brief (check the
  facts, cut what a user would not write, add only what makes the meaning fuller or clearer). The owners are ADR-0013
  (amendments of 2026-12-10 and 2026-12-12) and `docs/tooling.md` "Reviews".
- Lines 5-7 restate the search-first rule of ADR-0013 (amendment of 2026-12-06), also held by
  `docs/templates/upstream-record.md` lines 45-47.
- Lines 13-17 restate the plain issue text of ADR-0013 (amendment of 2026-12-11) and the check of the entry point.

## Solution

After ADR-0029 merges, in its own change: keep in the comment what shapes the draft (the user's voice, the issue form
that wins, the sections) and replace the process rules with one pointer to their owner, chosen together with the review
brief owner (see the todo for the skill `upstream-contribution`). Review the change with the review question of
ADR-0029.

## Outcome

2026-12-16, quick task 261216-neh: `docs/templates/upstream-issue.md` keeps its skeleton, byte-identical, and a
five-line comment that says who reads the draft, where it is filled and that an issue form's layout wins, the one rule
it owns alone. One sentence points to ADR-0030, which decides how the draft reads (as a user who hit the problem would
write it), what stays in the record and how the draft is searched for, reviewed, approved and published. The restated
approval, forum, search, review, footer and plain-text rules went to ADR-0030, and the privacy rule is written once, in
the Publication paragraph of `docs/templates/upstream-record.md`. The review question of ADR-0029 answered yes to all
three questions; the one place that could read as a mention (the directory `docs/upstream/`, in prose and with no link)
is recorded in the SUMMARY of the task.
