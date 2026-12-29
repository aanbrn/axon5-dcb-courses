---
created: 2026-12-19T03:45:00.000Z
title: Review the reference appendices of ADR-0035, ADR-0033 and ADR-0018
area: docs
severity: minor
files:
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/adr/0053-bounded-pull-of-the-qodana-image.md
---

## Problem

These ADRs carry reference data in More Information (for example the detekt rule-by-rule overlap with Qodana in
ADR-0035). Reference inside a decision record mixes kinds of text, but it is data behind the decision, not an agent
procedure, so it is second in line after the procedures move (the note `.planning/notes/documentation-boundary-between-people-and-agents.md`).

The measurements of the image pull moved from ADR-0018 to ADR-0053 on 2026-12-29 (quick task 261229-kng).

Brings it back: the move of the agent procedures into skills is merged.

## Solution

Decide per appendix whether it is evidence of the decision (stays) or a reference that changes on its own (moves to a
reference page that the ADR cites).
