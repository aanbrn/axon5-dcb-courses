---
created: 2026-12-16T05:40:00.000Z
title: Remove the copies of ADR-0037 and ADR-0039 rules
area: docs
severity: minor
files:
  - .planning/PROJECT.md:150
  - docs/event-model/create-course.md:16-18
  - .planning/quick/261216-gi1-repoint-the-citations-that-the-adr-0029-/261216-gi1-SUMMARY.md
---

## Problem

Quick task 261216-gi1 repointed the citations that the ADR-0029 batch 2 made stale, and found two restated copies of
moved rules that no pending todo covers (ADR-0029, Rule 2):

- `.planning/PROJECT.md:150`, a Key Decisions row, copies the settings of the `main` ruleset (no bypass actor,
  `dismiss_stale_reviews_on_push`, approval counts) that ADR-0037 now owns.
- `docs/event-model/create-course.md:16-18` restates the order of the course-name normalisation (NFKC, lower case, NFKC
  again, white space collapsed and trimmed), which ADR-0039 owns; the page already cites ADR-0039 there.

## Solution

Reduce each copy to what its reader needs plus a citation of the owner: the Key Decisions row names the decision and
cites ADR-0037 (check first how `.planning/PROJECT.md` Key Decisions are meant to record a decision, and follow that
form); the event-model page keeps the plain example of names that count as one and cites ADR-0039 for the steps. Apply
the review question of ADR-0029.
