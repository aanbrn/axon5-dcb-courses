---
created: 2026-12-20T12:00:00.000Z
title: Move the branch-name rule out of check-pr.sh into its own script
area: ci
severity: minor
files:
  - scripts/governance/check-pr.sh:3-12
  - scripts/governance/check-pr.sh:85-104
  - scripts/governance/check-pr.sh:167-190
  - scripts/governance/check-pr.sh:207-315
  - scripts/governance/check-pr.sh:252
  - scripts/governance/check-pr.sh:264
  - .github/workflows/governance.yml
---

## Problem

`scripts/governance/check-pr.sh` holds two unrelated rules under a name that states neither (`:3-12`): the governed-file
label rule (`check_governed_files`, `:207-315`) and the branch-name rule (`check_branch_name`, `:167-190`). Quick task
261220-b9r gave each never-exempt path its printed reason (`never_exempt_reason`, `:85-104`), but the reasons are still
written twice in that function, once in its comment and once in the `echo` lines. `check_governed_files` has four jobs
and tests the bot author twice (`:252`, `:264`). This breaks questions 1, 2 and 4 of ADR-0029. ADR-0029 audit T-48.

## Solution

The author decided on 2026-12-20: move the branch-name rule into its own script (`check-branch-name.sh`, with its test)
that the governance workflow runs; `check-pr.sh` keeps the governed-file rule and can then take a name that states it.
Keep each reason once (the `case` arms, with the comment citing ADR-0041 and ADR-0018 without restating them); split
`check_governed_files` into named steps such as `classify_file`, with one bot test.

Verification: `scripts/governance/test-check-pr.sh` and the new test (`env -i`); `mise x -- scripts/lint.sh`
(actionlint, zizmor for the workflow). Governed path: the pull request needs the label. Size M.
