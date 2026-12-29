---
created: 2026-12-20T12:00:00.000Z
title: Cite ADR-0041 in governance/governed-paths.txt and drop its consumer list
area: ci
severity: minor
files:
  - governance/governed-paths.txt:3-8
  - governance/governed-paths.txt:24-27
  - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md:53-57
completed: 2026-12-29
status: completed
---

## Problem

`governance/governed-paths.txt` restates the scope boundary of ADR-0041 (`:24-27` against `docs/adr/0041-...md:53-57`)
and lists its consumers (`:3-8`), links that point back to users. This breaks questions 2 and 3 of ADR-0029. ADR-0029
audit T-42. Since quick task 261229-knc the list cites ADR-0041 for the gates of the module convention plugins.

## Solution

Cite ADR-0041 for the boundary and keep a reason per entry; drop the consumer list.

Depends on "Make the shell governed-paths grammar the only implementation" (same header). Verification: `./gradlew
checkClaudeGovernanceSettings`; `mise x -- scripts/lint.sh`. Governed path: the label. Size S.

## Outcome

Closed in quick task 261229-qay on 2026-12-29.

- The header of the list cites `scripts/governance/governed-paths.sh` for the grammar and ADR-0041 for the boundary, and
  names no consumer. Every entry and every exclusion keeps its reason.
- The general rule on what the governance checks need stood only in the header. It moved to the Decision Outcome of
  ADR-0041.
