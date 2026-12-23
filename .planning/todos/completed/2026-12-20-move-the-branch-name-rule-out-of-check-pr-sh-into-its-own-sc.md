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
completed: 2026-12-23
status: completed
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

## Outcome

Done in quick task 261223-cbf (2026-12-23) in quick batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`.

- The branch-name rule is `scripts/governance/check-branch-name.sh` with `scripts/governance/test-check-branch-name.sh`,
  run by the step `Check the branch name` of `.github/workflows/governance.yml`.
- `check-pr.sh` keeps its file name and only the governed-file rule, split into named steps with one author comparison.
  The batch coordinator decided to keep the name, instead of taking a new one as the Solution suggested, so that no
  governed file is removed.
- Each never-exempt reason is written in one place: the rule and the printed reason in the case arms of
  `never_exempt_reason` in `scripts/governance/check-pr.sh`, the rationale in ADR-0041, which leaves the Axon Framework
  plugin pin to ADR-0018.
- The places that cite them: the comment above `never_exempt_reason`, the fixture comments of
  `scripts/governance/test-check-pr.sh`, the two comments of `renovate.json5`, the sections `The GSD pin` and
  `The Axon Framework IntelliJ plugin` of the `update-dependencies` skill, `docs/tooling.md` and the comment in
  `governance/governed-paths.txt`.
- ADR-0003 got a dated note.

The plan and the summary are in
`.planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr/`.
