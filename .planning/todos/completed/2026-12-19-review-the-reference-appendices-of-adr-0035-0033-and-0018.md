---
created: 2026-12-19T03:45:00.000Z
title: Review the reference appendices of ADR-0035, ADR-0033 and ADR-0018
area: docs
severity: minor
files:
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/adr/0053-bounded-pull-of-the-qodana-image.md
completed: 2026-12-31
status: completed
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

## Outcome

Closed in quick task 261231-iig on 2026-12-31.

- No reference page was needed. Nearly all of the reference data is evidence of a decision and stays, with the day it
  was measured. What did change on its own was a copy, and its owner already existed.
- ADR-0018 no longer copies the version and the checksum of the plugin from `.qodana/axon-plugin.properties`, or the
  length of the cooldown from ADR-0046.
- ADR-0033 no longer lists the contents of the input groups, which `scripts/ci/functional-test-inputs.sh` holds, or the
  number of tests in the included mode. Its measurements of the lanes and the caches stay.
- ADR-0035 keeps the overlap tables as the evidence of 2026-11-28 and 2026-12-07. The duty to run the probe corpus again
  for every release of detekt or Qodana is gone, as the agent recommended and the author agreed. The files of the
  corpus are gone too, so the record no longer points to them. Its title now names all that it decides.
- The revisit of the compiler-duplicate rules for detekt 2.0.0-alpha.8 was overdue and ran with this task. All four
  rules stay.
- Most of what moved stood in the decision sections and not in More Information, where this todo looked for it.
- ADR-0053 needed nothing: it holds the dated measurements behind its own decision.
