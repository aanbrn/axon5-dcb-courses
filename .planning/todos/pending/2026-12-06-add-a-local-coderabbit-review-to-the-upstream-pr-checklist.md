---
created: 2026-12-06T05:00:52.343Z
title: Add a local CodeRabbit review to the upstream PR checklist
area: docs
severity: minor
files:
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/templates/upstream-record.md
---

## Problem

Our review before an upstream publication has proven weaker than CodeRabbit on pull requests to AxonIQ repositories:
the bot found problems the independent fresh-agent review had missed. Two upstreams we contribute to run CodeRabbit on
pull requests (checked 2026-12-06):

- `AxonFramework/AxonFramework`: CodeRabbit commented on all of its 30 most recent pull requests; the repository has no
  `.coderabbit.yaml`, so it runs on organisation or default settings.
- `open-gsd/gsd-core`: has its own `.coderabbit.yaml` (docstring coverage check and ESLint turned off).

The publication checklist of ADR-0013 (amended 2026-12-06: search first, self-contained drafts, fresh-agent review,
footer, replies in the issue) has no step that reproduces the upstream bot's review before a pull request goes up.

## Solution

Amend the Publication section of ADR-0013 with a dated amendment: before opening a pull request in an upstream
repository that runs CodeRabbit, run a local CodeRabbit review of the patch in addition to (not instead of) the
independent fresh-agent review, and resolve or answer its findings before the pull request goes up.

Tooling: [coderabbitai/skills](https://github.com/coderabbitai/skills) (MIT; skills `coderabbit-review`,
`coderabbit-autofix`, `coderabbit-config`, `coderabbit-secure`; Claude Code plugin `coderabbit@claude-plugins-official`)
wraps the CodeRabbit CLI, which reviews a local diff, and a hosted MCP server. It needs a CodeRabbit account and a
separate CLI login, and it sends the reviewed code to CodeRabbit (acceptable for an upstream patch, which becomes
public anyway).

First, as a go/no-go gate: only free use is acceptable for this project (author decision, 2026-12-06); a paid plan
is not an option. Check whether CodeRabbit offers free local CLI reviews (or another free path, such as a free plan
for open-source contributors), what its limits are, and whether they cover the expected volume of upstream pull
requests. If there is no free path that fits, stop there, record the finding in this todo and close it without
amending ADR-0013; nothing below is worth deciding.

Only if the gate passes, decide in the change:

- plugin plus CLI, or the CLI alone;
- how the CLI is installed and pinned (mise, with lock entry and checksum), and how the login is kept out of the
  repository;
- whether a local review honours the upstream repository's `.coderabbit.yaml` or organisation settings, and how to get
  as close as possible to the review the upstream bot will run;
- how the review result (date, revision, findings and their resolution) is recorded in the UP record, and whether the
  record template gains a field for it.

Out of scope: CodeRabbit on this repository's own pull requests (a separate decision), and issue drafts (CodeRabbit
reviews code, not issue text; those stay with the fresh-agent review).
