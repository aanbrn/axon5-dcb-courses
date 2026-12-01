---
phase: quick-261126-jzf
plan: 01
subsystem: tooling
tags: [gsd, gradle, governance, adr]
status: complete
requires: []
provides:
  - "workflow.build_command, workflow.test_command and workflow.test_gate_timeout in the GSD configuration and the policy"
  - "workflow._auto_chain_active pinned at false in both files"
  - "ADR-0004 decision section for the execute-phase gates"
affects: [gsd-execute-phase, checkGsdConfigPolicy]
key-files:
  modified:
    - .planning/config.json
    - governance/gsd-config-policy.json
    - docs/adr/0004-gsd-configuration.md
decisions:
  - "The execute-phase gates run the Gradle build: assemble as build command, build minus the TestKit suite as test command, 1800 s limit"
  - "workflow._auto_chain_active is committed at false so execute-phase's reset write changes no byte"
requirements: [AIDEV-05, AIDEV-06, DOC-03]
actuals:
  tokens: 9000
  tasks: 2
  commits: 2
plan_head_before: 3c1160843e4e8c0bc53df5593920613cf23d9d54
plan_head_after: e97ce3a99a4ab4272b8f1506d0fd6aa02dae4f25
---

# Quick 261126-jzf: GSD gate commands for the Gradle build Summary

The GSD post-merge build gate, post-merge test gate and end-of-phase regression gate now run the real Gradle build
(`assemble`, then `build` minus the TestKit suite, 1800 s limit), and the auto-chain flag is pinned at `false` so the
gated `checkGsdConfigPolicy` stays green.

## Commits

- `4c0af54` chore: four `workflow` keys in `.planning/config.json` and `governance/gsd-config-policy.json`
- `e97ce3a` docs: ADR-0004 decision section, options 5 to 8, Consequences bullet, revisit trigger, amended transient-key paragraph, date 2026-11-26

## Results

| Gate | Command | Exit | Elapsed |
| --- | --- | --- | --- |
| Build gate (through `run-with-timeout 300`) | `mise x -- ./gradlew assemble --console=plain` | 0 | 2 s (warm daemon and build cache) |
| Test gate (as the post-merge gate runs it, limit 1800) | `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` | 0 | 3 s, but mostly replayed from the build cache (67 tasks from cache; `integrationTest` of `command-service` and `tooling:test-support` were `FROM-CACHE`) |
| Test gate, cold (extra measurement, limit 1800) | same command plus `--no-build-cache --rerun-tasks` | 0 | 64 s, 144 of 144 tasks executed, integration suites included |

The ADR quotes the cold figure (64 s), because the 3 s figure measures cache replay and not the build. Logs are in
`build/gsd-gate/` (ignored by git): `test-gate-result.txt` records `exit=0`.

## No-diff proof for the auto-chain flag

The proof used GSD's own `cmdConfigSet` (from `lib/config.cjs` next to `gsd_run`) on a copy of the file in a `mktemp -d`
directory, then `cmp` against the worktree file: byte-identical. This replaces the in-repository `config-set` plus
`git diff --quiet` check, because the project's path-independent `Bash(*config-set*)` ask rule (AIDEV-08) would stop an
isolated executor on a permission prompt, and a copy outside the repository touches no project setting. The node check
also confirmed that `.planning/config.json` equals `JSON.stringify(config, null, 2)` plus a newline, the form
`config-set` writes, and that every other key equals `eacd2a7`.

## Verification

- Node key-order, value and equality check: ok for both JSON files.
- `config-get --raw` returns all four values; `normalize-test-command` returns the test command unchanged.
- `checkGsdConfigPolicy`, `checkPrTemplate`, `spotlessPrettierCheck`, `checkAdrs`: BUILD SUCCESSFUL.
- Task 2 automated checks: all content counts met (`_auto_chain_active` appears in 4 prose lines), date equals `date +%F`.
- No file under `build-logic/`, `scripts/` or `.github/` changed.

## Deviations from Plan

None in behavior. Notes:

- The plan's "Task 2 verify" requires `_auto_chain_active` on at least 4 non-heading lines. The first draft had 3, so the
  revisit bullet names the key explicitly (`the pinned workflow._auto_chain_active flag`).
- The cold test-gate run (64 s) was added because the configured command was served largely from the Gradle build cache;
  the configured values were not changed.

Facts that differed from the planning list: none found. CI `timeout-minutes` (30) for `build` and `integration-test`,
the `check` wiring, and the regression gate reading `workflow.test_command` and `workflow.test_gate_timeout` all matched.

## Governance note

Both JSON files are governed paths: the pull request needs the `governance-approved` label, and merging this branch
triggers the ADR-0015 merge-hook prompt.

## Known Stubs

None.

## Self-Check: PASSED

- `.planning/config.json`, `governance/gsd-config-policy.json`, `docs/adr/0004-gsd-configuration.md` modified and committed.
- Commits `4c0af54` and `e97ce3a` are ancestors of HEAD.
