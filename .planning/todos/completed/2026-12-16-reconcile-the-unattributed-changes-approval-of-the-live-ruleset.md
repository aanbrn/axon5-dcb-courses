---
created: 2026-12-16T12:30:00.000Z
title: Reconcile the unattributed-changes approval of the live main ruleset
area: governance
severity: minor
files:
  - .github/rulesets/main.json
  - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
  - .github/workflows/settings-drift.yml
---

## Problem

On 2026-12-16 the live `main` ruleset (`gh api repos/<owner>/<repo>/rules/branches/main`) carries the pull_request
parameter `require_extra_approval_for_unattributed_changes: true`, which `.github/rulesets/main.json` does not declare.
GitHub seems to have added it as a default; no official documentation of it was found that day, only a secondary post
describing an extra approval for changes made by an agent identity, said to have no effect when the required approval
count is zero. ADR-0037 decides that `main` requires no approval. The settings drift check last passed on 2026-12-14,
before the parameter appeared. It did not block Renovate PRs #186 and #187 (PR #187 was blocked that day by a stale
`governance-success` evaluation that cleared after the PR body was edited).

## Solution

Find GitHub's documentation of the parameter, then either declare it in `.github/rulesets/main.json` with the value
ADR-0037 implies (and apply it), or record in ADR-0037 why the default stays. Check why the drift check did not report
the undeclared parameter, or whether it runs again and catches it, and fix the check if it compares only declared keys.

## Outcome

2026-12-18, quick task 261218-ts3: GitHub documents the parameter as the extra approval for unattributed Copilot pull
requests, on by default and without effect at zero approvals. `.github/rulesets/main.json` now declares it as true,
together with the two other defaults that GitHub returns for the rules (`required_reviewers` and
`do_not_enforce_on_create`), and ADR-0037 records why the default stays. The drift check missed it because it compared
only the keys the file declares; it now compares every parameter of the rules and ignores only the top-level fields the
server adds. Nothing was applied to GitHub, because the declared values equal the live ones.
