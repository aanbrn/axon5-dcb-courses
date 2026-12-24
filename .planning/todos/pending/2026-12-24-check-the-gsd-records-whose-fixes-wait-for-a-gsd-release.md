---
created: 2026-12-24T08:00:04.493Z
title: Check the GSD records whose fixes wait for a GSD release
area: upstream
severity: minor
files:
  - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
  - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
  - docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md
  - docs/upstream/0029-gsd-claude-md-special-output-target.md
  - docs/upstream/0031-gsd-plan-checker-tracer-task-type.md
  - docs/upstream/0033-gsd-commit-drops-file-deletion.md
---

## Problem

The fixes of six GSD records wait for a GSD release. Those of UP-0025 (pull request 7103, merged into `next` on
2026-12-16), UP-0028 (7367), UP-0029 (7353) and UP-0033 (7369) are merged into `next`; those of UP-0027 (7379) and
UP-0031 (7359) are open pull requests of the maintainer. v1.25.0, the version that `governance/gsd-version` pins,
contains none of them. No advisory matches a GSD record (ADR-0031, Consequences), so nothing else brings their check
back.

Condition that brings this back: Renovate proposes a GSD release in `governance/gsd-version` (the pull request that the
`update-dependencies` skill takes in) that contains the fix of one of these records.

## Solution

For each record whose merge commit the release contains (the compare from the release tag to the merge commit that the
record's last section names reads `behind` or `identical`), run How to verify removal of the record with that release,
record the result in the record and move it to `fixed-upstream` (ADR-0013), as UP-0024 did on 2026-12-23. A record whose
fix the release lacks keeps waiting.

The last sections of UP-0027 and UP-0031 name no merge commit, because their pull requests were still open: for those two
records read the pull request state first and take its merge commit, and if it closed without a merge, record that in the
record, because our own fix pull request may be due again.

Once all six are `fixed-upstream`, complete this todo and drop its row of the Waits table of the work plan.
