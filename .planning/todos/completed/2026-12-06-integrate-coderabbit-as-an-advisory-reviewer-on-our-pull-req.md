---
created: 2026-12-06T12:19:15.382Z
title: Integrate CodeRabbit as an advisory reviewer on our pull requests
area: tooling
severity: minor
files:
  - .github/workflows/ci.yml
  - governance/governed-paths.txt
  - .claude/settings.json
  - docs/adr/
completed: 2026-12-06
status: completed
---

## Problem

This repository's pull requests are written and reviewed by agents. The independent fresh-agent review has proven
weaker than CodeRabbit on pull requests to AxonIQ repositories: the bot found problems the review had missed. Of the
last 30 merged pull requests (checked 2026-12-06), 23 are the author's (agent-prepared) and 7 are Renovate's. No
second, independent reviewer looks at them before merge; CodeQL, Qodana and detekt are rule-based and do not read
intent.

The repository is public, so the CodeRabbit OSS plan applies: "Unlimited public repositories, no credit card
required"; open-source projects "receive Team features with no paid subscription required"
(https://docs.coderabbit.ai/management/plans.md, read 2026-12-06). The author leans towards integrating it
(2026-12-06), as an advisory reviewer only.

Out of scope of the related todo `2026-12-06-add-a-local-coderabbit-review-to-the-upstream-pr-checklist` (quick task
261206-qr3, the CodeRabbit CLI for upstream pull requests), which made this a separate decision. Reuse its research.

## Solution

First, as a go/no-go gate (only free use is acceptable, as for the CLI):

- confirm the OSS plan's pull-request review rate limits (the plans page lists CLI 3/h and IDE 1/h for OSS; the PR
  limits were not checked) and that they fit the volume above;
- list the exact permissions the CodeRabbit GitHub App requests (read code, write pull-request comments, checks,
  anything else) and assess them against the governance model (ADR-0015, the `main` ruleset) and the OpenSSF
  Scorecard checks.

If either is unacceptable, stop, record the finding here and close the todo.

If the gate passes, decide and record in an ADR:

- advisory only: never a required check of the `main` ruleset, so a merge never depends on an external commercial
  service's limits or terms, and removing the app changes nothing else;
- a committed `.coderabbit.yaml` as a governed path (`governance/governed-paths.txt`, ask rule in
  `.claude/settings.json`) that excludes `.planning/`, the byte-for-byte copies (`LICENSES/`,
  `config/vale/styles/Google/`, `config/json-schemas/claude-code-settings.json`, the TypeID test vectors) and
  generated files, and decides whether bot pull requests (Renovate, release-please) are reviewed;
- how findings are handled before merge: each one fixed or answered in the pull request, and by whom (the agent
  session that ships the pull request, the author for judgment calls);
- installing the GitHub App is a human step for the author; the change documents it in `docs/tooling.md`.

## Gate outcome (2026-12-06)

The gate did not pass. The author decided not to install the GitHub App (2026-12-06), and this todo closes without an
integration.

What passed:

- Free: the OSS plan applies to public repositories automatically ("No additional setup is required",
  https://www.coderabbit.ai/pricing). PR reviews are limited to 1–10 per developer per hour, scoped per repository and
  varying by star count (https://docs.coderabbit.ai/management/plans.md).
- Advisory only: the `CodeRabbit` check never blocks by default (`fail_commit_status` is false), it can be switched off,
  and automatic approvals are off by default (https://docs.coderabbit.ai/pr-reviews/status-check.md,
  https://docs.coderabbit.ai/pr-reviews/automatic-approvals.md).
- Scorecard: "Review by bots, including bots powered by artificial intelligence / machine learning (AI/ML), do not
  count as code review" (https://github.com/ossf/scorecard/blob/main/docs/checks.md). The other checks read workflow
  files and ruleset settings, which the app does not change, so no check would regress.

What failed:

- Permissions: `gh api /apps/coderabbitai` (app updated 2026-11-01) lists write access to `contents`, `checks`,
  `statuses`, `issues`, `pull_requests` and `workflows`. A GitHub App's permissions cannot be narrowed per
  installation. The `main` ruleset protects `main`, but write access to `contents` and `workflows` lets the app, or
  anyone who compromises the vendor or its token, create another branch with a push-triggered workflow. That workflow
  would receive the repository secrets `GRADLE_ENCRYPTION_KEY` and `SETTINGS_READ_TOKEN`, because no environment
  restricts them to `main`.
- Value: "For public repositories with less than 10 stars, CodeRabbit requires reviews to be triggered manually"
  (https://docs.coderabbit.ai/management/plans.md). The repository has 0 stars, so every review would be a manual
  `@coderabbitai review`, which adds little over running a CLI by hand.

Options not taken:

- Move both secrets to an environment restricted to `main` first, then install the app with a governed
  `.coderabbit.yaml` and the Finishing Touches (commit-producing features) disabled. The app would still hold write
  access to non-protected branches.
- Install the app as is, accepting the exposure of the secrets.

Revisit when the repository secrets live in environments restricted to `main`, so that a branch push can no longer
reach them.

The pinned CodeRabbit CLI (`mise.upstream.toml`, ADR-0013, second amendment of 2026-12-06) can also review this
repository's own diffs, but here it runs in the limited Free mode, because the app is not installed. Whether to use it
on this repository's pull requests is not decided.
