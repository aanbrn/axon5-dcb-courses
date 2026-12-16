---
created: 2026-12-16T04:53:13.310Z
title: Split the governed-list scope out of ADR-0003
area: docs
severity: minor
files:
  - docs/adr/0003-governance-gate-trust-boundary.md
  - .planning/quick/261216-dob-make-adr-0003-follow-adr-0029-todo-planning-todos-pending-20/261216-dob-SUMMARY.md
---

## Problem

The ADR-0029 review of quick task 261216-dob (section "ADR-0029 review" of its SUMMARY) answers two questions with no
for `docs/adr/0003-governance-gate-trust-boundary.md`, which decides that the governance gate runs from the pull
request's own tree:

- Question 1: the Consequences bullets of 2026-11-24 (the Renovate version-only exemption and the two bullets on what
  the governed list covers) decide the scope of `governance/governed-paths.txt` and of `check-pr.sh`. They change when a
  required job's configuration or an exemption changes, not when the trigger or the checkout of the gate changes
  (ADR-0029, Rule 1).
- Question 2: the Context bullet on the declared ruleset repeats "zero approving reviews and no code-owner review",
  which ADR-0037 now owns (ADR-0029, Rule 2).

The item kept both unchanged on purpose (its decision D-B kept the other text byte for byte).

## Solution

Move the three Consequences bullets into a new ADR on the scope of the governed list and the Renovate exemption, and let
ADR-0003 cite it. Shorten the Context bullet to "the declared ruleset requires a pull request into `main` and squash
merging (ADR-0037 holds the review settings)". List and repoint every citation of ADR-0003 for the moved rules,
including `scripts/governance/check-pr.sh:36` (governed path). Apply the review question of ADR-0029.

## Outcome

Done on 2026-12-16 (quick task 261216-k90).

- The three Consequences bullets of 2026-11-24 moved to the new ADR-0041, "Scope of the governed list and of the Renovate
  exemption", stated once in their current form: the list covers the configuration of every job that `ci-success`
  requires and its launchers, `courses.kotlin-library` is governed for its gate wiring, and no path in
  `NEVER_EXEMPT_PATHS` takes the `renovate[bot]` version-only exemption (the GSD pin and, through ADR-0018, the Axon
  Framework plugin pin), with reasons, consequences and confirmation.
- ADR-0003 keeps the trigger and the checkout of the governance gate. Its Context bullet on the declared ruleset now
  cites ADR-0037 for the review settings, and More Information holds a dated update note that cites ADR-0041.
- The citations of ADR-0003 and the copies of the moved rules, `scripts/governance/check-pr.sh:36` included, are listed in
  the SUMMARY of the quick task and not repointed, because the batch item kept `scripts/governance/check-pr.sh`,
  `governance/` and the other documents out of its scope.
- Findings of the ADR-0029 review: ADR-0041 has no "no". ADR-0003 has one, in question 2: its Reasons bullet on the ask
  rules and hooks restates the coverage and limits of the hooks that ADR-0015 owns. The proposal is to cut the bullet to
  one sentence that cites ADR-0015. It stays unchanged here, because the item keeps every other part of ADR-0003.
