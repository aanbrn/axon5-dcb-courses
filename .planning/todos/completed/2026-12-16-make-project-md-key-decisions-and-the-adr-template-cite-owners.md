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

Quick batch 261216-nec (the ADR-0044 item and 261216-nek) found rules restated outside their owners. The clarity rule
(findings by meaning, clarity confirmed by the author alone), now owned by ADR-0044, is restated at
`docs/templates/adr.md:45-46`, `.planning/ROADMAP.md:387` and the Key Decisions row at `.planning/PROJECT.md:117`. Five
more Key Decisions rows restate rules of other owners: line 144 (Renovate exemption, ADR-0041), lines 146 and 151
(Qodana gate and the switched-off inspection, ADR-0018), line 148 (functional-test skip, ADR-0033) and line 149
(Renovate `rebaseWhen`, the Notes of `docs/tooling.md`). Line numbers are as of commit 53c02b4e.

## Solution

Turn each restatement into a citation of its owner, as 261216-nek did for the rows of ADR-0037 (decision, one-line
reason, outcome unchanged). Keep the ADR template's prompt to the writer, citing ADR-0044 for the rule.

## Outcome

2026-12-18, quick task 261217-kf2: the Key Decisions row of DOC-03 in `.planning/PROJECT.md`, the DOC-03 row of
`.planning/ROADMAP.md` and the prompt of `docs/templates/adr.md` now cite ADR-0044 for the clarity rule. The prompt
still tells the writer that the author reads the subsection before the ADR is accepted. The five other rows cite their
owners with one reason each and keep their Outcome cells: ADR-0041 for the Renovate exemption, ADR-0018 for the Qodana
gate and for the switched-off inspection (two rows), ADR-0033 for the functional-test skip, and the `rebaseWhen`
setting in `renovate.json5` for the rebase rule, because no ADR states it and the tooling page links back to
`.planning/PROJECT.md`. The review question of ADR-0029 found findings the item did not edit. Rows 121, 141 and 143 of
the Key Decisions restate rules that the version catalog, `platform/build.gradle.kts` with `renovate.json5`, and
`.editorconfig` with the formatter configuration hold, and row 145 restates the test suffix rule of ADR-0010. Row 147
restates the cooldown exception that ADR-0046 and ADR-0018 hold. The tooling page and the `upstream-contribution`
skill cite ADR-0044 with a short gloss. All of them went to the SUMMARY of quick task 261217-kf2 as proposals for the
orchestrator, one todo for the Key Decisions rows, and nothing else was edited.
