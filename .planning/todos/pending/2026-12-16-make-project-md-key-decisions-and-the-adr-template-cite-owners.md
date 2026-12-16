---
created: 2026-12-16T16:00:00.000Z
title: Make the PROJECT.md Key Decisions and the ADR template cite owners
area: planning
severity: minor
files:
  - .planning/PROJECT.md
  - .planning/ROADMAP.md
  - docs/templates/adr.md
---

## Problem

Quick batch 261216-nec (the ADR-0044 item and 261216-nek) found rules restated outside their owners. The clarity rule (findings by
meaning, clarity confirmed by the author alone), now owned by ADR-0044, is restated at `docs/templates/adr.md:45-46`,
`.planning/ROADMAP.md:387` and the Key Decisions row at `.planning/PROJECT.md:117`. Five more Key Decisions rows restate
rules of other owners: line 144 (Renovate exemption, ADR-0041), lines 146 and 151 (Qodana gate and the switched-off
inspection, ADR-0018), line 148 (functional-test skip, ADR-0033) and line 149 (Renovate `rebaseWhen`, the Notes of
`docs/tooling.md`). Line numbers are as of commit 53c02b4e.

## Solution

Turn each restatement into a citation of its owner, as 261216-nek did for the rows of ADR-0037 (decision, one-line
reason, outcome unchanged). Keep the ADR template's prompt to the writer, citing ADR-0044 for the rule.
