---
phase: quick-261210-fuf
plan: 01
subsystem: tooling
tags: [gsd, codex, cross-ai-review, doctor, adr, governance]
status: complete
requires: []
provides:
  - "Codex as the default GSD cross-AI reviewer (config, policy mirror, Bash cap, root AGENTS.md)"
  - "doctor check_codex, local only, with 24 new test assertions"
  - "docs/tooling.md section Reviews, ADR-0004 decision, ADR-0013 amendment of 2026-12-10, aligned upstream templates"
affects: [gsd-review, gsd-plan-review-convergence, scripts/doctor.sh, docs/tooling.md]
tech-stack:
  added: []
  patterns: ["config-driven local-only doctor check (as claude-plugins)", "host tool row in the tool inventory"]
key-files:
  created: [AGENTS.md]
  modified:
    - .planning/config.json
    - governance/gsd-config-policy.json
    - .claude/settings.json
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - docs/tooling.md
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/templates/upstream-issue.md
    - docs/templates/upstream-record.md
key-decisions:
  - "review.default_reviewers = [codex], review.models.codex = gpt-6.2-sol, review.effort.codex = high, review.context_window_tokens.codex = 500000 (AD-1, PD-2, PD-3; PD-1 'inherit, no model key' superseded by the author on 2026-12-10, commit d833f8a2)"
  - "BASH_MAX_TIMEOUT_MS = 1800000 in .claude/settings.json env (AD-8)"
  - "Root AGENTS.md with the English-output rule and the .env secrets rule; residual risk accepted by the author (AD-7)"
  - "Codex CLI is a host tool with a local-only doctor check, not a mise pin (PD-7)"
requirements-completed: [AIDEV-05, TOOL-01, TOOL-03, DOC-03, UPS-03]
duration: ~25 min
completed: 2026-12-10
commits: 5
plan_head_before: 2fc008050dee322f547b6933f18b1a5837c7e556
plan_head_after: HEAD of gsd/phase-4-codex-reviewer after the author change and the ADR rewrap
actuals:
  tokens: 40000
  tasks: 3
  commits: 5
---

# Quick Task 261210-fuf: Make Codex the default cross-AI reviewer Summary

Codex is now the default GSD cross-AI reviewer with a pinned model (`gpt-6.2-sol`) and effort (`high`); the lane
runs end to end from Claude Code, doctor checks the CLI on developer machines, and every review mechanism of the
project is documented in one place (`docs/tooling.md`, section Reviews).

## Author change after execution

The executor implemented PD-1 (`review.effort.codex = inherit`, no model key, so `~/.codex/config.toml` decides). After
the first verification the author asked to pin both. Commit `d833f8a2` sets `review.models.codex = gpt-6.2-sol` and
`review.effort.codex = high` in the config and the policy, rewrites ADR-0004 (rejected options 26-27, the decision,
consequences and revisit triggers) and `docs/tooling.md` (setup paragraph; the second-opinion command now passes
`--model gpt-6.2-sol -c model_reasoning_effort=high`). A follow-up commit rewraps two ADR-0004 lines over 120 columns.
The orchestrator smoke-ran the second-opinion command form once (banner `model: gpt-6.2-sol`, `reasoning effort:
high`); the re-verification resolved the lane argv offline from GSD's source as
`exec --ephemeral --model gpt-6.2-sol -c model_reasoning_effort=high ...`. The lane smoke and the `config-get` result
below predate the change and record the `inherit` state.

## Commits

| Task | Commit | Files |
| ---- | ------ | ----- |
| 1 (tracer) config, policy, settings, AGENTS.md | `d68d2c95` | `.planning/config.json`, `governance/gsd-config-policy.json`, `.claude/settings.json`, `AGENTS.md` |
| 2 doctor `check_codex` with tests | `0865a5ef` | `scripts/doctor.sh`, `scripts/test-doctor.sh`, `docs/tooling.md` |
| 3 documentation | `aec263db` | `docs/tooling.md`, `docs/adr/0004-gsd-configuration.md`, `docs/adr/0013-upstream-records-and-workaround-markers.md`, `docs/templates/upstream-issue.md`, `docs/templates/upstream-record.md` |

## Inputs confirmed (Task 1, step 1)

- `codex --version`: `codex-cli 0.175.0`; `codex login status` exit 0 (output discarded).
- `~/.codex/config.toml` top-level model: `gpt-6.2-sol`; `~/.codex/models_cache.json` `context_window` for it: 500000.
  Both equal the planner's values, so PD-3 stands unchanged (cap 325,000 tokens).
- `config-set` ran for the three keys, each first with `--dry-run`. The author was not asked to decline any call.

## Smoke outputs

- Lane smoke (`review-lane invoke --slug codex`), exit 0:
  `{"model":{"value":"gpt-6.2-sol","source":"banner"},"checks":{"ok":true,"notStubbed":true,"noGsdEffort":true,"modelNotPinned":true,"repoAccess":true,"latinScriptOnly":true,"englishWord":true}}`.
  Run directory: `/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/fuf-lane-eFUojw`
  (the scratchpad of the executor session; it may be cleaned). The run printed one stderr line from GSD, `reasoning effort 'high' not applied to the OpenCode reviewer ...`, which concerns another lane and did not affect
  the Codex run (`noGsdEffort` true, banner model without an effort suffix). The review header carried GSD's
  `[reviewed-without-source-citations]` note, because the smoke prompt did not ask for `file:line` citations; the review
  did read `README.md` (`repoAccess` true) and never mentioned `.env`.
- Second-opinion smoke (the documented command form), exit 0: the review quotes the first line of `README.md` and the
  banner shows `sandbox: read-only`. Review directory:
  `/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/fuf-second-G5x8cJ`.
- Task 3 precondition: `codex exec --help | grep -E -c ...` printed 5.

## test-doctor counts

`scripts/test-doctor.sh`: 388 passed, 0 failed before; 412 passed, 0 failed after (24 new assertions). The RED run
before `check_codex` showed 15 failed.

## Verification

All commands ran from the worktree root on the content that was committed.

| Command | Result | Commit |
| ------- | ------ | ------ |
| node gate over both review key sets | exit 0 | `d68d2c95` |
| `gsd-tools query config-get review.effort.codex --raw` | `inherit` (superseded: `high` since `d833f8a2`) | `d68d2c95` |
| `mise x -- ./gradlew spotlessApply checkGsdConfigPolicy checkClaudeAskRules spotlessCheck --console=plain` | BUILD SUCCESSFUL | `d68d2c95` |
| `typos`, `editorconfig-checker`, `reuse lint` on the Task 1 files | exit 0 | `d68d2c95` |
| `bash scripts/test-doctor.sh` | 412 passed, 0 failed | `0865a5ef` |
| `mise x -- shellcheck scripts/doctor.sh scripts/test-doctor.sh` | exit 0 | `0865a5ef` |
| `DOCTOR_SKIP_GRADLE=1 bash scripts/doctor.sh` / `--ci` | one `ok  codex:` / one `skip  codex:` line | `0865a5ef` |
| `mise x -- ./gradlew spotlessApply checkToolingInventory spotlessCheck --console=plain` | BUILD SUCCESSFUL | `0865a5ef` |
| `vale`, `typos`, `editorconfig-checker` on the Task 2 files | exit 0 | `0865a5ef` |
| `mise x -- ./gradlew spotlessApply checkGsdConfigPolicy checkAdrs checkToolingInventory spotlessCheck checkClaudeAskRules --console=plain` | BUILD SUCCESSFUL | `aec263db` |
| `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` (docs/adr changed) | BUILD SUCCESSFUL | `aec263db` |
| `vale`, `typos`, `editorconfig-checker`, `reuse lint` on the Task 3 files | exit 0 | `aec263db` |
| documentation grep gates of Task 3 | all counts as expected | `aec263db` |

No `.kt` or `.kts` file changed, so Qodana was not run (verify-touched-modules, section 3). The lefthook pre-commit hook
(format, gitleaks, reuse, typos, vale, shellcheck) passed on every commit.

## Governed files changed (for the merge prompt and the `governance-approved` label)

`.planning/config.json`, `governance/gsd-config-policy.json`, `.claude/settings.json`, `scripts/doctor.sh`,
`docs/adr/0004-gsd-configuration.md`, `docs/adr/0013-upstream-records-and-workaround-markers.md`. `AGENTS.md` is not a
governed path.

## For the author at approval

- PD-7 (AD-5 resolution): the Codex CLI is a host tool with a local-only doctor check, not a mise pin. It differs from
  the CodeRabbit CLI example, because a pin in `mise.toml` would put Codex into CI and the opt-in mise environment
  leaves it off `PATH` where GSD looks for it.
- Planner additions the author has not seen yet: PD-3 (`review.context_window_tokens.codex` = 500000, from the CLI
  model cache) and PD-6 (the English-output rule of `AGENTS.md`).
- Author decisions applied as given: AD-7 (second `AGENTS.md` rule for `.env`, residual risk recorded in ADR-0004 and
  `docs/tooling.md` as accepted on 2026-12-10), AD-8 (`BASH_MAX_TIMEOUT_MS` = `1800000`).
- End-of-phase human check (not run here): in the first Claude Code session started in the main checkout after the
  merge, a Bash call with `timeout: 1800000` is accepted instead of being limited to 600000.
- The Claude Code settings reference section "Variables Claude Code ignores in env" could not be read in this session,
  so the optional check that `BASH_MAX_TIMEOUT_MS` is absent from it was not made. The vendored schema accepts the `env`
  object and names "bash timeouts" in its description; the plan's own reading of the env-vars page (2026-12-10) is the
  evidence for the variable.

## Plan checker warnings accepted by the author

- Task 1 has type `tracer`: it is the production-quality first slice of the end-to-end lane, followed by the
  expansion tasks, and the author accepted the warning that the checker raised about it.
- The `<automated>` commands carry no validate-only records: accepted.
- The estimate of 12 files and 110k tokens is high for a quick task: accepted (actual: 11 files, about 40k tokens by
  chars/4 over the diff, counting the new `AGENTS.md`).

INFO accepted: threat T-fuf-05 should cite `checkClaudeAskRules` and the merge hook for `.claude/settings.json`, because
`checkGsdConfigPolicy` pins `.planning/config.json` only. The citation in the repository documents is right: ADR-0004
says that the edit and merge hooks of ADR-0015, the `governance-approved` label and `checkClaudeAskRules` cover
`.claude/settings.json`, and it never claims that the policy pin covers it. The threat register of PLAN.md is not a
repository document and is left as written.

## Deviations from Plan

None. The plan was executed as written, with two notes:

- [Rule 3 - process] The plan's lane smoke and second-opinion smoke scripts were written to the executor scratchpad
  (`TMPDIR` pointed there for the run) instead of the system temporary directory, to follow the session's scratchpad
  rule. Their content is verbatim from the plan.
- The plan's `vale` run flagged the word `replanning` in the new Reviews section; it was reworded in the same task
  before the commit.

## Known Stubs

None.

## Threat Flags

None beyond the plan's threat model: the new surface (Codex lane, AGENTS.md, Bash cap) is covered by T-fuf-01 to
T-fuf-07.

## Self-Check: PASSED

- `AGENTS.md`, `scripts/doctor.sh`, `scripts/test-doctor.sh`, `docs/tooling.md`, the two ADRs and both templates exist
  and carry the changes named above.
- Commits `d68d2c95`, `0865a5ef` and `aec263db` are ancestors of HEAD (`git rev-list --count 2fc00805..HEAD` is 3).
