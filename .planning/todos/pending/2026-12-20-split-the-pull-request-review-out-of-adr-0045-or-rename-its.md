---
created: 2026-12-20T12:00:00.000Z
title: Split the pull request review out of ADR-0045 or rename its file
area: docs
severity: minor
files:
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:11
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:92
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:295-298
---

## Problem

The title of ADR-0045 grew to the pull request review (`:11`) while the file name still says alerts from a submitted
graph; it holds eleven rules on separate questions (`:92`), and the `Dependency review` job and its wait script change
for other reasons than alert sourcing (`:295-298`). This breaks questions 1 and 4 of ADR-0029. ADR-0029 audit T-21.

## Solution

Split the `Dependency review` job and `scripts/ci/wait-for-dependency-snapshots.sh` into their own ADR; when the split
leaves ADR-0045 with one decision, its file name already matches. Update the citations in `ci.yml`, the wait script
header and the map documents.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos). Size M.
