---
created: 2026-12-20T12:00:00.000Z
title: Split the pull request review out of ADR-0045 or rename its file
area: docs
severity: minor
files:
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:11
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:92
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:295-298
completed: 2026-12-30
status: completed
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

## Outcome

Closed in quick task 261229-x4u on 2026-12-30.

- The review of pull requests is ADR-0057, with the wait for the snapshots and the submission of the graph of a pull
  request, because the two decisions change for different reasons.
- ADR-0045 keeps the alerts and has its first title back. Its file name fits again, so it needed no rename.
- No decision changed. A comparison with the old text found every sentence in exactly one of the two records, except the
  24 that the summary of the quick task lists with their new place.
- The header of `dependency-submission.yml`, which this todo did not name, cites both records.
