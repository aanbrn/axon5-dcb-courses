---
phase: 03-command-walking-skeleton
reviewed: 2026-12-01T00:00:00Z
depth: standard
files_reviewed: 2
files_reviewed_list:
  - scripts/adr/shape-check.sh
  - scripts/adr/test-shape-check.sh
findings:
  critical: 0
  warning: 0
  info: 0
  total: 0
  necessity: 0
status: clean
---

# Phase 3: Code Review Report

**Reviewed:** 2026-12-01
**Depth:** standard
**Files Reviewed:** 2
**Status:** clean

## Summary

Incremental review of the diff since `79a46ffd` (the fix for WR-24): `context_rest_then` in
`scripts/adr/shape-check.sh` now skips the `### In this project` heading, so a base that is already in the new shape
compares equal to the present file when only the subsection changed. `scripts/adr/test-shape-check.sh` gains a
new-shape-base case.

Traced the awk program on both base shapes:

- Old-shape base: `### In this project` never occurs in the Context, so the new `next` rule is inert. Behaviour is
  unchanged.
- New-shape base: `### Coming from aggregates` sets `s`; at `### In this project` the `s && /^#/` rule clears `s`, the
  new rule then drops the heading line, and the remaining Context lines print. This equals `context_rest_now`, which
  starts after that heading.
- A changed line under `### In this project`, a missing heading, or a moved line still yields `changed`.

The new test cases fail the right way. The reworded-subsection case passes with nine PASS lines. The changed-Context
case fails only `rest-of-context-unchanged`. Both use a unique commit as base, and the fixture dates match where the
case needs them to.

Both scripts ran green under `/bin/bash` 3.2.57 (72 passed, 0 failed). Running the script against 40 existing ADRs
with the diff base gave no crash. The header comment and the test header both describe the new behaviour.

No new bugs, security issues or quality defects were found. IN-38 to IN-41 are not touched by this diff and are not
re-reported.

All reviewed files meet quality standards. No issues found.

---

_Reviewed: 2026-12-01_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
