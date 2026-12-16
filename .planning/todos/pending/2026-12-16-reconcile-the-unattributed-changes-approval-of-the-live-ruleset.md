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
