---
phase: quick-261207-hwp
plan: 01
subsystem: tooling
tags: [mise, renovate, lock-file-maintenance, cooldown, CICD-04]
requires: []
provides:
  - "minimum_release_age = 7d in mise.toml: seven-day cutoff for mise version resolution and `mise lock --bump`"
  - "renovate.json5 rule that removes Renovate's own age check from mise lock file maintenance"
  - "renovate.json5 rule that switches Gradle lock file maintenance off until Gradle lockfiles exist"
  - "docs/tooling.md Notes bullet recording the decision, the Gradle handling and the safe-mode limit"
affects: [renovate lock file maintenance pull request 20, Phase 6 Gradle dependency locking]
tech-stack:
  added: []
  patterns:
    - "Cooldown enforced in the tool that resolves the versions (mise), not in Renovate, for updates without a release timestamp"
key-files:
  created: []
  modified: [mise.toml, renovate.json5, docs/tooling.md]
key-decisions:
  - "Decision 1: minimum_release_age = 7d under [settings] in mise.toml"
  - "Decision 2: package rule with minimumReleaseAge null for lockFileMaintenance of the mise manager, commented that the cooldown moved and was not waived"
  - "Task 2 (author, resolved before dispatch): disable-gradle-lfm, a rule that disables lockFileMaintenance for the gradle manager"
  - "prBodyNotes on the mise rule (executor discretion): asks the reviewer to confirm node and java stay in mise.lock and nothing younger than seven days is added, because mise reads the setting only outside safe mode"
metrics:
  duration: 35min
  completed: 2026-12-07
status: complete
actuals:
  tokens: 2200
  tasks: 3
  commits: 2
plan_head_before: 42a5c06c1f6089c04bde6db1d59bc07ca9e508ee
plan_head_after: d4f2340494f77579d05206132dc39eb8b41d9003
---

# Phase quick-261207-hwp Plan 01: Move the lock file maintenance cooldown to mise Summary

mise now holds every version resolution and `mise lock --bump` to seven days (`minimum_release_age = "7d"`), and Renovate's duplicate, never-passing age check is removed from mise lock file maintenance, with Gradle lock file maintenance switched off.

## What changed

- `mise.toml` (commit 48cae7c): `minimum_release_age = "7d"` under `[settings]`, with a comment.
- `renovate.json5` and `docs/tooling.md` (commit d4f2340):
  - rule 1, `matchManagers: ["mise"]`, `matchUpdateTypes: ["lockFileMaintenance"]`, `minimumReleaseAge: null`, with `prBodyNotes`;
  - rule 2, `matchManagers: ["gradle"]`, `matchUpdateTypes: ["lockFileMaintenance"]`, `enabled: false`, commented with the reason (Renovate 45 creates an update per Gradle build file even without `gradle.lockfile`, the shared `renovate/lock-file-maintenance` branch, a timestamp-less update keeps `renovate/stability-days` pending, Gradle has no cooldown of its own) and the pending todo `.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md` (Phase 6);
  - the header and ordering comments cover the new rules; both rules sit directly after the npm cooldown rule;
  - one Notes bullet with five sub-bullets (where the cooldown lives, the rule, Gradle, the safe-mode limit, the evidence).

## Task 2

Resolved by the author before dispatch: `disable-gradle-lfm`.

## Evidence

Scratch copies were made from `git archive HEAD` (with `mise.toml` overlaid for the setting copies), never in the worktree. `git stash create` was not used, because the executor rules forbid every `git stash` subcommand; the overlay is equivalent.

- Today's refresh (2026-12-07 06:23 UTC), `MISE_TRUSTED_CONFIG_PATHS=<scratch> mise lock --bump`.
  - with-setting: node 26.13.1 to 26.14.0; `jose` 6.2.19 to 6.2.18, `undici` 7.30.3 to 7.30.2 (older, because the locked versions are younger than seven days), `import-in-the-middle` 3.7.1 to 3.7.0, the `npm:renovate` sidecar moved to older versions, uv `exclude-newer` 2026-11-30T06:23:58Z.
  - control (no setting): node 26.14.0, `jose` 6.3.0, `undici` 7.30.5, uv `exclude-newer` 2026-12-06T06:24:06Z. This is the content of pull request 20.
- Node.js 26.14.0 chosen by the refresh: nodejs.org date 2026-11-30, GitHub publish time 2026-11-30T23:07:33Z (`gh api repos/nodejs/node/releases/tags/v26.14.0`). mise compares by day, so it is exactly seven days old on 2026-12-07.
- Dry-run cutoffs on a fresh extraction (`mise lock --bump --dry-run --json --minimum-release-age <age>`): `8d` printed `[]` (node stays at 26.13.1), `7d` and `1d` both printed node 26.13.1 to 26.14.0. The cutoff filters node and the day-based dating explains the 7-day result.
- Safe mode (`MISE_SAFE=1 mise lock --bump`): the refresh pruned `java` and `node` from `mise.lock` ("Pruned 2 stale tool entries ... java, node"), and `MISE_SAFE=1 mise settings get minimum_release_age` failed with `Setting [minimum_release_age] is not set`.
- `lfm-check.sh` (scratch, not committed; npm registry, nodejs.org and PyPI lookups):
  - with-setting, exit 0: `summary: 40 items, 0 YOUNG, 0 CHECK`. Notable lines: `npm jose 6.2.18 2026-11-18 ok`, `npm undici 7.30.2 2026-11-05 ok`, `npm undici 8.14.0 2026-11-27 ok`, `tool node 26.14.0 2026-11-30 ok`, `uv ... exclude-newer 2026-11-30T06:23:58Z ok`, `pypi charset-normalizer 3.5.3 2026-11-23 ok`, `pypi tomlkit 0.15.3 2026-11-24 ok`.
  - control, exit 1: `npm jose 6.3.0 2026-12-05T09:42Z YOUNG`, `npm undici 7.30.5 2026-12-04T13:04Z YOUNG`, `uv ... exclude-newer 2026-12-06T06:24Z YOUNG`, `tool node 26.14.0 2026-11-30 ok`, `summary: 6 items, 3 YOUNG, 0 CHECK`.
- Replay (`MISE_DATA_DIR=<scratch>/data mise install node npm:@upstash/context7-mcp`): `jose` 6.2.19 and `undici` 7.30.3 installed for the context7 MCP server (the locked versions, both younger than seven days), node 26.13.1 (the locked one). The worktree stayed clean of lockfile changes.
- Renovate lookup (`renovate --platform=local --dry-run=lookup --enabled-managers=mise,gradle`, fixtures rfx-base with HEAD `renovate.json5` and rfx-after with the edited file):

  ```text
  == base
  mise null lockFileMaintenance minimumReleaseAge=7 days automerge=false rebaseWhen=conflicted branch=renovate/lock-file-maintenance
  gradle null lockFileMaintenance minimumReleaseAge=7 days automerge=false rebaseWhen=conflicted branch=renovate/lock-file-maintenance
  mise npm:@upstash/context7-mcp patch minimumReleaseAge=7 days automerge=false rebaseWhen=conflicted branch=renovate/dev-tools
  == after
  mise npm:@upstash/context7-mcp patch minimumReleaseAge=7 days automerge=false rebaseWhen=conflicted branch=renovate/dev-tools
  mise null lockFileMaintenance minimumReleaseAge=null automerge=false rebaseWhen=conflicted branch=renovate/lock-file-maintenance
  ```

  The jq gate of Task 3 exits 0 on rfx-after.log and 1 on rfx-base.log. The Gradle catalog entry produced no update line in either run, so the gradle manager shows only through its lock file maintenance update in the base log.

## Deviations from Plan

- **[Rule 3 - Blocking issue] Scratch snapshots without `git stash create`.** The executor rules forbid every `git stash` subcommand, so the setting copies are `git archive HEAD` plus the edited `mise.toml`, copied into the scratch directories. Same content, no change to the proof.
- **[Rule 3 - Blocking issue] Plan commit ledger not written.** The sandbox refused the compound git redirect that would have recorded `gsd-plan-head-before-*`. The base is known (`42a5c06`), so `commits:` is measured with `git rev-list --count 42a5c06c1f6089c04bde6db1d59bc07ca9e508ee..HEAD` = 2.
- **Line-ending renormalisation gate.** It runs on an index copy, so it reports the uncommitted change as a difference; it was run on the committed content after each commit and exits 0. This is how the CI step works on a clean checkout.
- **Extra observation (no plan change).** With the setting, a refresh can move some locked versions backwards (for example `jose` 6.2.19 to 6.2.18), because the locked versions are younger than seven days. Pull request 20's reviewer should expect a few downgrades in the sidecar lockfiles.

## Verification

Commands run on commit 48cae7c (`mise.toml`) unless stated; all results as listed.

- `mise settings get minimum_release_age` printed `7d`; `MISE_ENV=upstream mise settings get minimum_release_age` printed `7d`.
- `mise lock --check` and `MISE_ENV=upstream mise lock --check`: exit 0. `MISE_ENV=upstream mise ls --current` lists `http:coderabbit` 0.9.7.
- CI Lint steps over the content of 48cae7c: `mise x -- actionlint`, `mise x -- zizmor --no-progress .github/workflows .github/actions`, shellcheck over `git ls-files -z '*.sh'`, `mise x -- editorconfig-checker`, `mise x -- reuse lint`, typos and Vale as docs/tooling.md runs them, `mise x -- renovate-config-validator --strict renovate.json5`, `docker compose config --quiet`, every tracked `scripts/test-*.sh` and `scripts/*/test-*.sh`: all PASS. The renormalisation check: exit 0 after commit.
- `scripts/doctor.sh --ci`: exit 0, `8 ok, 2 warn, 0 fail, 8 skip`; `mise` ok and `tools` ok (the two warnings are the existing UP-0018 and UP-0021 workaround markers, `gsd` skipped in `--ci`).
- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain`: BUILD SUCCESSFUL.
- `git diff --quiet 42a5c06 HEAD -- mise.lock mise.upstream.lock .mise/locks` after commit 48cae7c: exit 0.

Commands run on commit d4f2340 (`renovate.json5`, `docs/tooling.md`; all steps first ran on the identical working-tree content):

- The same Lint steps: all PASS (Vale first reported `jose` and `undici` as misspelled and a range warning; both fixed in the text before the commit, then 0 errors, 0 warnings in 72 files). The pre-commit hook of the commit also passed format, gitleaks, reuse, typos and vale. Renormalisation check after the commit: exit 0.
- `mise x -- renovate-config-validator --strict renovate.json5`: PASS.
- `scripts/doctor.sh --ci`: exit 0, `8 ok, 2 warn, 0 fail, 8 skip`; `mise` ok and `tools` ok.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory :build-logic:check --console=plain`: BUILD SUCCESSFUL in 3m 16s (the TestKit suite ran).
- Renovate lookup and jq gate: see Evidence.
- `git diff --quiet 42a5c06 HEAD -- mise.lock mise.upstream.lock .mise/locks`: exit 0. `git status --porcelain`: empty.

No Kotlin or Gradle file changed, so Qodana was not run. The orchestrator still runs the full `scripts/doctor.sh` in the main checkout after the merge-back.

## Human follow-up after the merge

Tick the rebase/retry checkbox of Renovate's lock file maintenance pull request (20) and check that the new head commit has no pending `renovate/stability-days`, that the pull request no longer carries `deps:gradle`, that every version in its diff is at least seven days old, and that `mise.lock` still lists `node` and `java`.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- `mise.toml`, `renovate.json5`, `docs/tooling.md` exist and carry the changes.
- Commits 48cae7c and d4f2340 are ancestors of HEAD.
