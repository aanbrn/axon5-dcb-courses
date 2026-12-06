---
created: 2026-12-06T05:00:52.343Z
title: Add a local CodeRabbit review to the upstream PR checklist
area: docs
severity: minor
files:
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/templates/upstream-record.md
completed: 2026-12-06
status: completed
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

## Outcome (2026-12-06)

The free-only gate passed (research of 2026-12-06):

- The Free plan does not expire: a new organisation gets a 14-day Advanced trial, then reverts to Free. Free CLI limits:
  3 reviews per hour, 150 files per review; login through the browser (`coderabbit auth login`) or `--api-key`. Source:
  https://docs.coderabbit.ai/management/plans.md
- A Free CLI review is basic static analysis unless the target public repository has CodeRabbit installed; then the CLI
  uses OSS behaviour. Source: https://docs.coderabbit.ai/cli/index.md ("If the repository matches an installed public
  repo but you do not have access to the owning org, the review uses OSS behavior." and "If the repository cannot be
  matched to an installed accessible repo, the CLI falls back to limited/free review behavior until CodeRabbit is
  installed for that repo or org.").
- AxonFramework/AxonFramework has the CodeRabbit bot on every pull request (no `.coderabbit.yaml`); open-gsd/gsd-core has
  its own `.coderabbit.yaml`.
- A local review reads `.coderabbit.yaml` (and `.yml`, `coderabbit.yaml`, `.coderabbit.config.ts`) from the working tree,
  the review directory before the repository root, and `--config` adds files
  (https://docs.coderabbit.ai/cli/reference.md). A review inside the upstream clone therefore honours the upstream
  configuration. Whether organisation dashboard settings apply to an outside contributor is unconfirmed.
- Only the diff of the selected comparison is sent, and code is not used for training
  (https://docs.coderabbit.ai/ide/privacy, https://www.coderabbit.ai/legal/msa).
- Distribution: https://cli.coderabbit.ai/install.sh, Homebrew, and binaries at
  `https://cli.coderabbit.ai/releases/<version>/coderabbit-<os>-<arch>.zip` with `SHA256SUMS` and `SHA256SUMS.sig`; no
  GitHub releases, no aqua or mise registry entry.

Decisions taken (author, 2026-12-06):

1. The CLI alone, no Claude Code plugin and no autofix loop: findings are triaged and each resolution is recorded.
2. The CLI is installed and pinned with the mise `http` backend in the opt-in environment `upstream`
   (`mise.upstream.toml`, `MISE_ENV=upstream`), with sha256 checksums for four platforms in `mise.upstream.lock`,
   verified against the signed `SHA256SUMS`; Renovate proposes updates through a custom regex manager under the
   seven-day cooldown, never automerged.
3. The login token stays in the user's home directory, never in the repository.
4. ADR-0013 got a second amendment of 2026-12-06 under Publication; issue drafts and this repository's own pull requests
   stay out of scope.
5. The record template gained the optional section `Local CodeRabbit review`.
6. The procedure is documented in `docs/tooling.md`, section "Upstream pull request review".

Where each landed (quick task 261206-qr3): the pin and the lockfile (`mise.upstream.toml`, `mise.upstream.lock`, CLI 0.9.7,
released 2026-11-24, npm publish 2026-11-24T11:16:40Z) and the lint treatment of the lockfile in Task 1; the Renovate
manager and rule, and the governed-paths rationale in Task 2; the ADR amendment, the template section, the tooling
procedure and this outcome in Task 3.
