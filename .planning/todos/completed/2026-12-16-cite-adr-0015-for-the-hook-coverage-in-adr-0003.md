---
created: 2026-12-16T09:30:00.000Z
title: Cite ADR-0015 for the hook coverage in ADR-0003
area: docs
severity: minor
files:
  - docs/adr/0003-governance-gate-trust-boundary.md
  - .planning/quick/261216-k90-split-the-governed-list-scope-out-of-adr-0003-todo-planning/261216-k90-SUMMARY.md
---

## Problem

The ADR-0029 review of quick task 261216-k90 answers question 2 with no for ADR-0003: its Reasons bullet on ask rules
and hooks restates which edits the hooks of ADR-0015 cover and which they do not match. ADR-0015 owns that.

## Solution

Cut the bullet to one sentence that keeps the reason ADR-0003 needs and cites ADR-0015 for the hook coverage. Apply the
review question of ADR-0029.

## Outcome

Done on 2026-12-17 (quick task 261217-kf5).

- The Reasons bullet of ADR-0003 on the ask rules and hooks is now one sentence. It keeps why the residual is acceptable
  (the ask rules and the governance hooks ask the author to confirm agent changes to governed paths, the gate included,
  so an unconfirmed change to the gate is unlikely, AIDEV-08) and cites ADR-0015 for which changes they catch and which
  they miss.
- Applying the review question of ADR-0029 to the whole ADR found one more copy of that coverage: the first Consequences
  bullet named a change the ask rules do not match. It now says "even one the author confirmed", and its point stays:
  `governance-success` does not stop an agent change that edits the gate, and the maintainer's diff review covers it.
- ADR-0003 carries the date of the day and a dated update note that cites ADR-0015 and ADR-0029.
- Review result for ADR-0003: question 1 yes (the trigger and the checkout of the gate are the one reason to change),
  question 2 yes (the ruleset settings stay with ADR-0037, the governed-list scope with ADR-0041, the hook coverage with
  ADR-0015), question 3 yes (the one Markdown link goes to ADR-0015, the owner of the hooks the second reason uses).
