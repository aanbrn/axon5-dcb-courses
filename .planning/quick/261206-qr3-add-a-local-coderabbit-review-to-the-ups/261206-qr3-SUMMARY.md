---
phase: quick-261206-qr3
plan: 01
subsystem: tooling
tags: [coderabbit, mise, renovate, adr-0013, upstream]
requires: []
provides:
  - "Opt-in `upstream` mise environment pinning the CodeRabbit CLI 0.9.7 with per-platform checksums"
  - "Renovate custom manager and never-automerge rule for the CLI pin"
  - "ADR-0013 second amendment of 2026-12-06 (local CodeRabbit review before upstream pull requests)"
  - "Optional `Local CodeRabbit review` section in the upstream record template"
  - "docs/tooling.md procedure `Upstream pull request review`"
affects: [docs/adr/0013, docs/templates/upstream-record.md, docs/tooling.md, renovate.json5]
tech-stack:
  added: ["CodeRabbit CLI 0.9.7 (mise http backend, opt-in environment)"]
  patterns: ["mise environment file with its own checksummed lockfile", "Renovate regex manager over an npm installer package used only as version and timestamp source"]
key-files:
  created: [mise.upstream.toml, mise.upstream.lock]
  modified: [.gitattributes, _typos.toml, .editorconfig-checker.json, renovate.json5, governance/governed-paths.txt, docs/adr/0013-upstream-records-and-workaround-markers.md, docs/templates/upstream-record.md, docs/tooling.md]
decisions:
  - "Pin CodeRabbit CLI 0.9.7: the newest release at least seven days old (0.9.8 of 2026-12-03 is inside the cooldown until 2026-12-10 15:11 UTC)"
  - "Environment lockfile mise.upstream.lock enforced by locked = true from mise.toml; mise.lock untouched"
  - "Record each local review in the template section, not in front matter, so checkUpstreamRecords stays unchanged"
metrics:
  duration: "about 1 hour"
  completed: 2026-12-06
status: complete
commits: 5
plan_head_before: b959f9d0e48a98dbb5e5c85c13df4071f59881e3
plan_head_after: d3169fedf6cae1af59b421752b305826e0ac446c
actuals:
  tokens: 60000
  tasks: 3
  commits: 5
---

# Phase quick-261206-qr3 Plan 01: Local CodeRabbit review in the upstream PR checklist Summary

The CodeRabbit CLI 0.9.7 is pinned with sha256 checksums for four platforms in an opt-in `upstream` mise environment, Renovate proposes its updates under the seven-day cooldown without automerge, and ADR-0013, the record template and `docs/tooling.md` now require and document a local CodeRabbit review before a pull request goes to an upstream repository that runs CodeRabbit.

## Task 1: Pin and the decision-2 STOP gate (commit 1197953)

The STOP gate of author decision 2 passed (G1 to G5), so the governed edits followed.

- **Pin.** `releases/latest/VERSION` is 0.9.8. HTTP `Last-Modified` of `releases/<v>/SHA256SUMS`: 0.9.8 on 2026-12-03 15:11:38 UTC (inside the cooldown), 0.9.7 on 2026-11-24 11:08:39 UTC, 0.9.6 on 2026-11-19 12:09:29 UTC. The npm registry `time` entry of `coderabbit`: 0.9.7 at 2026-11-24T11:16:40.243Z, 0.9.8 at 2026-12-03T15:47:42.541Z. Pin: 0.9.7 (12 days old at execution, 2026-12-06 12:33 UTC).
- **Signature.** `install.sh` of 0.9.7 hashed to its own `SHA256SUMS` line (`748d55d7...`). The PEM key of its `write_release_public_keys` function verified `SHA256SUMS` against `SHA256SUMS.sig`: `Verified OK`. `VERSION` is 0.9.7.
- **npm anchor.** The tarball of `coderabbit@0.9.7`, extracted without running anything, carries `release-trust.json` with the same P-256 public key as the installer, and its `SHA256SUMS` and `SHA256SUMS.sig` are byte-identical to the vendor's.
- **Checksums** (equal to the signed `SHA256SUMS` and to `mise.upstream.lock`): linux-arm64 `33382874cbdb201109ea140f4b41f14143491c3a116458d471e92640a87e6a67`, linux-x64 `1382d81b6b98bfbde6e7afbd529c3ab1f3154cbb6cbdf5d8beb388318ab59c5c`, macos-arm64 (darwin) `3195debaf9c685bc835c793a1d306c25848699c68100cc8692a132faa2520bd1`, macos-x64 (darwin) `f32bbf673de1292b30107ae892da32fa65c1a1f1bb790047da99fd7a3a7f0668`. mise parsed the `./`-prefixed `SHA256SUMS` through `checksum_url`, so no fallback was needed. The zip holds the binary at the archive root, so no `bin_path`.
- **Refusal without a lock entry.** `MISE_ENV=upstream mise install` printed `mise ERROR Failed to install http:coderabbit@0.9.7: http:coderabbit@0.9.7 is not in the lockfile` (`locked = true` from `mise.toml` applies to the tool of `mise.upstream.toml`). `mise trust` was not needed.
- **Lock.** `MISE_ENV=upstream mise lock http:coderabbit --platform linux-arm64,linux-x64,macos-arm64,macos-x64` wrote only `mise.upstream.lock`; `mise.lock` is unchanged against the base.
- **Install and no self-update.** After the lock, `MISE_ENV=upstream mise install` installed it and `coderabbit --version` printed `0.9.7`. The binary hash `34c1a814325e5eebf66854c1f7f5783d4a3dbfdaf69ffa4566ab2c69350603dc` was identical before and after `--version`, `review --help` and `auth --help`.
- **Help facts for the documentation.** `review` has `--committed`, `--uncommitted`, `--base`, `--base-commit`, `--agent`, `--fresh`, `--gate`, `--dir`, `-c/--config`, `--api-key`; `auth` has `login`, `logout`, `status`, `org`. Neither help text states where the login is stored or whether the output shows OSS or Free behaviour, so the documentation says so. `coderabbit doctor` and `coderabbit usage` exist.
- **Isolation.** Without `MISE_ENV`, `mise ls --current --json` has no `http:coderabbit` key (21 tools); with `MISE_ENV=upstream` it has. `scripts/doctor.sh --ci` reports `tools: all 21 pinned tools` by default and `all 22` with the environment.
- **Renovate lookup** (scratch directory, copy of `renovate.json5` with the additions, `renovate --platform=local --dry-run=lookup`, validator `--strict` passed): the `custom.regex` dependency `coderabbit` from `mise.upstream.toml`, datasource npm, `currentValue` 0.9.7, `currentVersionTimestamp` 2026-11-24T11:16:40.243Z. The update to 0.9.8 carries `releaseTimestamp` 2026-12-03T15:47:42.541Z and `pendingChecks: true`, so the seven-day cooldown holds it back. A control run with the cooldown lowered to one day dropped `pendingChecks`, which shows the cooldown is what holds it. The mise manager lists `http:coderabbit` only with `skipReason: unsupported-datasource`.
- **Lint treatment.** `mise.upstream.lock linguist-generated -diff` in `.gitattributes`, `"/mise.upstream.lock",` in `_typos.toml`, `"^mise\\.upstream\\.lock$",` in `.editorconfig-checker.json`.

## Task 2: Renovate (commit 9b23a83)

`renovate.json5` gained a regex custom manager for `mise.upstream.toml` (npm datasource, package `coderabbit`, regex anchored on the `version` line directly under the `[tools."http:coderabbit"]` header) with an explanatory comment, and a package rule after the Qodana rule and before the rebase rule: `automerge: false`, label `deps:mise`, and a pull request note with the lockfile refresh, the signature check and the install steps. No later rule sets `minimumReleaseAge`; the npm rule at the top gives the seven days (lookup evidence above, repeated on the edited file). `governance/governed-paths.txt` names the environment lockfiles in the mise-environment bullet; no entry changed and `.claude/settings.json` is unchanged.

## Task 3: Documentation and todo (commits b8bfd3c, 40d026d, d3169fe)

- ADR-0013: "Second amendment of 2026-12-06 (author decision)" under Publication, with the rule, the CLI-alone decision, the free-only gate result with its sources, the case in point (AxonIQ/AxonFramework#5374, UP-0004, quick task 261204-t8e) and a More Information bullet.
- `docs/templates/upstream-record.md`: guidance paragraph in the comment block and the `## Local CodeRabbit review` section between Prior reports and Upstream issue draft. Front matter and `UpstreamRecordCheck` unchanged; `checkUpstreamRecords` passes.
- `docs/tooling.md`: Tools table row, the paragraph on environment tools, and the section `Upstream pull request review` (plan and limits, install, login, review command, recording, updates, privacy, scope). Vale reported no CodeRabbit spelling error, so the accept list is untouched.
- Todo: outcome section appended, then closed with `query todo.complete`; it now lives in `.planning/todos/completed/`. The other CodeRabbit todo stays pending.

## Deviations from Plan

None. The plan executed as written.

Notes: the commit hooks run by lefthook (gitleaks, reuse, typos, vale, format) passed on every commit. The architecture suites came from the build cache on the final HEAD, with identical inputs to my earlier executed run.

## Verification

All commands ran from the worktree root through `mise x --`; the commit is the final HEAD d3169fe unless stated.

- `mise x -- ./gradlew spotlessApply spotlessCheck --console=plain`: BUILD SUCCESSFUL (Task 1 content, before commit 1197953).
- `mise x -- editorconfig-checker`, `git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude`, `mise x -- reuse lint`: exit 0 each (on 1197953).
- `mise x -- renovate-config-validator --strict renovate.json5`: validated (9b23a83 and d3169fe).
- `mise x -- ./gradlew spotlessCheck checkClaudeAskRules --console=plain`: BUILD SUCCESSFUL (9b23a83).
- `mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords checkToolingInventory checkClaudeAskRules checkGsdConfigPolicy checkBuildScripts checkDaemonJvm checkPrTemplate checkComposeVersions checkImageReferences checkNotice checkQodanaProfile --console=plain`: BUILD SUCCESSFUL (d3169fe).
- `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL (d3169fe, FROM-CACHE with unchanged inputs after an executed run on b8bfd3c's content).
- CI Lint steps on d3169fe: `mise x -- actionlint` OK; `mise x -- zizmor --no-progress .github/workflows .github/actions` OK; shellcheck over `git ls-files '*.sh'` OK; `mise x -- editorconfig-checker` OK; `mise x -- reuse lint` OK; typos over all tracked files OK; `vale --no-global --config .vale.ini` over tracked `*.md` OK; renormalisation check of the Lint job (copy of the index) rc 0; `renovate-config-validator --strict renovate.json5` OK; `docker compose config --quiet` OK; every tracked `scripts/test-*.sh` and `scripts/*/test-*.sh` OK.
- `scripts/doctor.sh --ci`: exit 0, 8 ok, 2 warn (the existing upstream-removal reminders for UP-0018 and UP-0021), 0 fail; `tools: all 21 pinned tools are installed and active`.
- `MISE_ENV=upstream scripts/doctor.sh --ci`: exit 0, same counts; `tools: all 22 pinned tools are installed and active` (covers `http:coderabbit`).
- Plan automated greps (Task 1 and Task 2 blocks): all at their expected values; `git diff --quiet 3c72fc4 -- mise.lock` and `-- .claude/settings.json` unchanged.
- `scripts/qodana.sh` (run with `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-qr3`): exit 0, "0 problem detected", no baseline, analysing the committed HEAD d3169fe.

## Known Stubs

None.

## Threat Flags

None. The new surface (a third-party binary, a Renovate metadata source) is the one the plan's threat model covers: T-qr3-01 (checksums equal the signed `SHA256SUMS`, locked install refused without an entry), T-qr3-02 (npm package read only as metadata, never automerged), T-qr3-05 (default environment unchanged), T-qr3-06 (binary hash unchanged after use).

## Notes for the shipping step

The pull request touches governed paths (`renovate.json5`, `.gitattributes`, `_typos.toml`, `.editorconfig-checker.json`, `governance/governed-paths.txt`) and needs the `governance-approved` label. `mise.upstream.toml` and `mise.upstream.lock` are ungoverned by design (ADR-0013 rationale in `governance/governed-paths.txt`).
