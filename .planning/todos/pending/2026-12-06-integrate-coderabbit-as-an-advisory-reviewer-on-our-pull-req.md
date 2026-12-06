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
