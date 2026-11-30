---
phase: quick-261130-irc
plan: 01
subsystem: gsd-configuration
tags: [gsd, config, governance, adr]
requires: []
provides:
  - "runtime=claude and resolve_model_ids=false set explicitly in the GSD configuration and its policy copy"
  - "ADR-0004 decision section and docs/tooling.md explanation of doctor's gsd-defaults step"
affects: [.planning/config.json, governance/gsd-config-policy.json, docs/adr/0004-gsd-configuration.md, docs/tooling.md]
key-files:
  modified:
    - .planning/config.json
    - governance/gsd-config-policy.json
    - docs/adr/0004-gsd-configuration.md
    - docs/tooling.md
decisions:
  - "runtime is claude and resolve_model_ids is false, set explicitly so a machine's ~/.gsd/defaults.json cannot change either"
status: complete
commits: 2
plan_head_before: fd0c61c89001bd926d290d6765104fce1fe2a581
plan_head_after: 4d22a7923cefe23f1c9f3e2c891708b0bca258a0
actuals:
  tokens: 9000
  tasks: 2
  commits: 2
---

# Quick 261130-irc: Set runtime claude and resolve_model_ids false explicitly

`"runtime": "claude"` and `"resolve_model_ids": false` are now explicit in `.planning/config.json` and
`governance/gsd-config-policy.json`, so a machine's `~/.gsd/defaults.json` can no longer change either value for this
project; the decision is recorded in ADR-0004 and `docs/tooling.md`.

## Tasks

| Task | Name                                                               | Commit    | Files                                                     |
| ---- | ------------------------------------------------------------------ | --------- | --------------------------------------------------------- |
| 1    | Set runtime and resolve_model_ids in the configuration and policy  | `5dfdc87` | `.planning/config.json`, `governance/gsd-config-policy.json` |
| 2    | Record the explicit keys in ADR-0004 and explain gsd-defaults      | `4d22a79` | `docs/adr/0004-gsd-configuration.md`, `docs/tooling.md`   |

## Measurements (Task 1 tracer verification)

Hostile-defaults probe with a scratch `GSD_HOME` whose `.gsd/defaults.json` held
`{"resolve_model_ids":"omit","runtime":"opencode"}` (synthetic values; the real file was never read):

| Probe                         | Before (`4be4cd6`, from the plan) | After |
| ----------------------------- | --------------------------------- | ----- |
| `config-get resolve_model_ids` | `omit`                            | `false` |
| `config-get runtime`          | `Key not found: runtime`          | `claude` |

Other checks, all passing:

- Both files differ from `4be4cd6` only by the two keys, in the order `granularity`, `runtime`, `resolve_model_ids`;
  `.planning/config.json` equals `JSON.stringify(config, null, 2)` plus a newline.
- GSD's setter (`cmdConfigSet`) applied to a copy of the configuration for both keys changed no byte.
- `resolve-model`: `gsd-planner` `opus`, `gsd-executor` `sonnet`, `gsd-plan-checker` `haiku` (unchanged).
- `checkGsdConfigPolicy`, `spotlessPrettierCheck`, `checkAdrs`, `checkToolingInventory`, Vale, typos and
  editorconfig-checker pass.

## Deviations from Plan

The plan's automated verify commands were run as the same checks in split form, because the sandbox of the worktree
refuses compound commands that name `git` (the `node -e` check that calls `git show`). The node checks became two
scripts under `/tmp/irc-check/` outside the repository, and the scratch `GSD_HOME` is `/tmp/irc-check/home`. The checks
and their assertions are unchanged. No other deviation.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- FOUND: `.planning/config.json`, `governance/gsd-config-policy.json`, `docs/adr/0004-gsd-configuration.md`,
  `docs/tooling.md`
- FOUND commits: `5dfdc87`, `4d22a79` (2 commits measured from `fd0c61c` to HEAD)
