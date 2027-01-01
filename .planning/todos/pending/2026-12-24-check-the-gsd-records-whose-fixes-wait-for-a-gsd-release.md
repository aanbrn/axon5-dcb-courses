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
  - docs/upstream/0041-gsd-quick-batch-missing-completed-section.md
---

## Problem

The fixes of seven GSD records are not in the GSD release that this repository pins. Those of UP-0025 (pull request
7103), UP-0027 (7379), UP-0028 (7367), UP-0029 (7353), UP-0031 (7359) and UP-0033 (7369) are in v1.26.0 of 2026-12-26;
that of UP-0041 (8151) is an open pull request of the maintainer. v1.25.0, the version that `governance/gsd-version`
pins, contains none of them. No advisory matches a GSD record (ADR-0031, Consequences), so nothing else brings their
check back.

Condition that brings this back: Renovate proposes a GSD release in `governance/gsd-version` (the pull request that the
`update-dependencies` skill takes in) that contains the fix of one of these records.

## Solution

For each record whose merge commit the release contains (the compare from the release tag to the merge commit that the
record's last section names reads `behind` or `identical`), run How to verify removal of the record with that release,
record the result in the record and move it to `fixed-upstream` (ADR-0013), as UP-0024 did on 2026-12-23. A record whose
fix the release lacks keeps waiting.

The last section of UP-0041 names no merge commit, because its pull request was still open: read the pull request state
first and take its merge commit, and if it closed without a merge, record that in the record, because the defect may
need an issue of its own.

Once all seven are `fixed-upstream`, complete this todo and drop its row of the Waits table of the work plan.
