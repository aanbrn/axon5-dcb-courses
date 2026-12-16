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

## Outcome

2026-12-16, quick task 261216-nek: the Key Decisions row of 2026-12-02 in `.planning/PROJECT.md` now names the decision
as ADR-0037 titles it, cites ADR-0037 and gives one reason, with its Outcome cell kept, and the Git workflow row no
longer states the approval count that ADR-0037 owns. The Command section of `docs/event-model/create-course.md` keeps
the plain example of names that count as one and cites ADR-0039 for the steps, whose first step, the drop of invisible
and unassigned code points, the page's copy had lost. The review question of ADR-0029 found two findings. Six more Key
Decisions rows of `.planning/PROJECT.md` restate rules that other artifacts own: the reader test and clarity (ADR-0030),
the Renovate exemption (ADR-0041), the Qodana gate and its switched-off inspection (ADR-0018, two rows), the
functional-test skip (ADR-0033) and the Renovate rebase rule (the tooling page). The page restates the bounds of ADR-0022
in its first paragraph. Both went to the SUMMARY of quick task 261216-nek as proposals for the orchestrator, one todo
for the Key Decisions rows and one line for the page, and nothing else was edited.
