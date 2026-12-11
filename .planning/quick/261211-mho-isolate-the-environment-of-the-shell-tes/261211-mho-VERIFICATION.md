---
phase: quick-261211-mho
verified: 2026-12-11T00:00:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - .claude/CLAUDE.md
  - .planning/quick/261211-mho-isolate-the-environment-of-the-shell-tes/261211-mho-PLAN.md
  - .planning/quick/261211-mho-isolate-the-environment-of-the-shell-tes/261211-mho-SUMMARY.md
  - docs/tooling.md
  - scripts/adr/test-reader-test.sh
  - scripts/adr/test-shape-check.sh
  - scripts/ci/test-dump-java-processes.sh
  - scripts/ci/test-functional-test-inputs.sh
  - scripts/ci/test-retry-on-rate-limit.sh
  - scripts/ci/test-wait-for-wrapper-validation.sh
  - scripts/lint.sh
  - scripts/test-apply-github-settings.sh
  - scripts/test-lint.sh
  - scripts/test-qodana.sh
covered_digest: "v4:sha256:8ff15f595cb345bf65088cf344864382cbaf10e174e35090fe88beb7c038c003"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261211-mho: isolate the environment of the shell tests - Verification Report

**Goal:** every tracked shell test under scripts/ starts the repository scripts it runs with `env -i` and an explicit
allowlist; the `shell-tests` step of scripts/lint.sh runs each test with runner-like decoys and a BASH_ENV/DEBUG-trap hook
and fails with `inherited environment: <test> started <script>` lines; scripts/test-lint.sh covers that with positive and
negative fixtures; docs/tooling.md and .claude/CLAUDE.md state the rule; no suppressions or baselines.
**Verified:** 2026-12-11 on branch gsd/phase-4-shell-test-env-isolation (HEAD 9988813f, tracked tree clean)
**Re-verification:** No, initial verification.

All evidence below was produced by this verifier against the code, not copied from SUMMARY.md. Logs are in
`/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad`
(`full-lint.log`, `mut.log`, `direct.log`, `gradle.log`).

## Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | Every shell test starts every repository script with `env -i` plus an allowlist; the eight converted tests have no `env -u`; the wait test has no exported decoys | VERIFIED | Diff 2d99395d..HEAD read in full. Non-comment `env -u` count is 0 in all eight tests; `env -i` count is 1 to 3 in each. Wait test: 0 `^export ` lines, 0 `^export GITHUB_REPOSITORY=decoy`; `run_wait` is `env -i "${assignments[@]}" "$WAIT"` with HOME/TMPDIR into the temp dir. The seven other tests (governance x4, doctor, lint, changed-dependencies) already used `env -i` for every script start (grep). The only remaining `env -u` is inside a negative fixture heredoc in scripts/test-lint.sh, which is intended. |
| 2 | `shell-tests` step runs each test with the runner decoys (including GITHUB_ENV/PATH/STATE) and a BASH_ENV hook, prints `inherited environment: <test> started <script>`, fails on any report, no token reaches a test | VERIFIED | scripts/lint.sh `step_shell_tests` read line by line: decoys GITHUB_ACTIONS, CI, GITHUB_REPOSITORY, GITHUB_SHA (40 hex), GITHUB_BASE_REF, GITHUB_HEAD_REF, GITHUB_EVENT_NAME, GITHUB_OUTPUT, GITHUB_STEP_SUMMARY, GITHUB_ENV, GITHUB_PATH, GITHUB_STATE, RUNNER_TEMP, JAVA_HOME; BASH_ENV, log and test-name variables; no token decoy (lint.sh already unsets both); `failed=1` when the log is non-empty; no CI/workstation branch; list on fd 3 and `</dev/null` per test; work dir removed on EXIT/INT/TERM; hook ends in `:` so a non-zero trap status cannot skip a command. |
| 3 | scripts/test-lint.sh proves the step with positive and negative fixtures | VERIFIED | Fixtures read (diff). Under the hostile environment `scripts/test-lint.sh` reports `164 passed, 0 failed` with /bin/bash 3.2.57 (inside the full lint) and with Homebrew bash 5.3.20 (run separately). Positive fixture (env -i, `bash -c`, non-.sh executable not reported, decoys recorded, tokens absent, target exit 7 unchanged) and four negative fixtures (plain, denylist `env -u`, assignment prefix with shebang, copy in temp dir), each passing on its own and reported once. |
| 4 | Changed tests pass under runner decoys, GH_TOKEN and tunables; mutation evidence | VERIFIED | Direct run with GITHUB_*, CI, GH_TOKEN=decoy-token, WRAPPER_VALIDATION_*, RATE_LIMIT_RETRY_DELAY_SECONDS, QODANA_WORK_DIR, XDG_CACHE_HOME, LINT_ROOT exported: wait 109/0, functional-test-inputs 162/0, retry 57/0, dump-java 37/0, apply-settings 125/0, qodana 30/0, reader 112/0, shape-check 72/0. Mutation 1 (own harness, scratch copy of HEAD with test-wait and test-qodana reverted to `git show 54147210:`): `exit=1`, exactly two lines, `inherited environment: scripts/ci/test-wait-for-wrapper-validation.sh started scripts/ci/wait-for-wrapper-validation.sh` and `... scripts/test-qodana.sh started scripts/qodana.sh`, and both reverted tests ended `0 failed` (109 and 30). Mutation 2 (wait test with the pre-f088a0eb run line `env -u GITHUB_ACTIONS -u WRAPPER_VALIDATION_ATTEMPTS ...` under exported GITHUB_ACTIONS, GITHUB_REPOSITORY, GITHUB_SHA): `103 passed, 6 failed` (the `!GITHUB_REPOSITORY` and `!GITHUB_SHA` cases). |
| 5 | docs/tooling.md Lint section and .claude/CLAUDE.md Build Rules state the rule, enforcement, how to run one test, and the limits | VERIFIED | docs/tooling.md has the `- **Shell tests.**` bullet: rule, allowlist guidance, reason, decoys, hook, report line, token statement, "limits of the check" (scripts started by bash only; not `bash -c`, not non-.sh executables, not grandchildren; a test that removes `BASH_ENV` escapes), single-test command, test-lint proof. .claude/CLAUDE.md Build Rules has the `env -i` bullet linking `../docs/tooling.md#lint`. |
| 6 | Full lint `0 failed, 0 skipped, 0 partial`, spotless and tooling inventory pass, no suppressions or baselines | VERIFIED | `GH_TOKEN=$(gh auth token) mise x -- scripts/lint.sh`: exit 0, all 11 steps `ok` (shell-tests 291 s), `lint summary: 11 steps, 11 passed, 0 failed, 0 skipped, 0 partial`, `lint: all selected steps passed`, 0 `inherited environment:` lines; docker and gh token were available, tree clean. `./gradlew spotlessCheck checkToolingInventory` BUILD SUCCESSFUL. shellcheck on lint.sh, test-lint.sh and the eight tests: clean. Added-lines scan of the diff for `shellcheck disable`, baseline, nolint, noqa: none. |

**Score:** 6/6 truths verified.

## Verify-line results (plan)

| Plan line | Result |
| --------- | ------ |
| Task 1: test-lint.sh, wait test, shellcheck | PASS (164/0, 109/0, clean) |
| Task 1: `BASH_ENV` in lint.sh (non-comment), `env -i` in wait test, `env -u` 0, `^export GITHUB_REPOSITORY=decoy` 0 | PASS |
| Task 2: four tests pass, `env -u` 0 each, `env -i` >= 1 each, shellcheck | PASS |
| Task 3: qodana, reader, shape-check pass; `env -i` present; `**Shell tests.**` bullet; CLAUDE.md `env -i` | PASS |
| Task 3: full lint complete run, gradle spotlessCheck checkToolingInventory | PASS |
| Task 1 and 2 intermediate "report == 7" and "report == 3" counts | Not reproducible at HEAD (superseded by the final state, which has 0). Their effect is covered by Mutation 1, which shows the step still names every reverted test. Not counted as a failure. |

The checker warning about `type="tracer"` was not counted, as instructed.

## Hook and step review (could a test escape unintentionally?)

Probed in a scratch directory on /bin/bash 3.2.57 and on Homebrew bash 5.3.20 with the exact hook text:

| Start style | Reported |
| ----------- | -------- |
| `bash script.sh` | yes |
| script whose first command is a function definition or `set -euo pipefail` | yes |
| direct execution through the shebang (`./script.sh`) | yes |
| `bash -c '( bash script.sh )'` (nested start) | yes |
| script that `exec env -i ...` after starting inherited | yes (it did start inherited) |
| `sh -c "bash script.sh"` (intermediate shell, xargs style) | yes |
| `env -u BASH_ENV bash script.sh` | no (documented limit) |
| `#!/bin/sh` script, `source script.sh`, `bash -s < script.sh` | no |

Findings:

- No unintentional escape in this repository: every executable under scripts/ is a `.sh` file with an `env bash`
  shebang (the two shebang-less files, governed-paths.sh and hook-common.sh, are only sourced), and no test or script
  mentions `BASH_ENV` besides lint.sh and test-lint.sh.
- Residual, documented, non-blocking: the hook proves that the environment was cleared, not that the allowlist is minimal
  (a test could pass a long allowlist); a future `#!/bin/sh` script would be invisible to the hook (the docs say "scripts
  that bash starts"; mentioning `sh` explicitly would be a small improvement).
- CI behaviour: the Lint job runs `scripts/lint.sh --ci --skip zizmor` (ci.yml line 467), which calls the same
  `step_shell_tests`; the step has no `--ci` or workstation branch, the decoys are added per test only, lint.sh's own
  `GITHUB_STEP_SUMMARY` row and `::group::` output are untouched (asserted by the positive fixture), and the Linux
  runner's bash 5.x is covered by the bash 5.3 run of test-lint.sh. A Linux run of the whole step could not be done
  locally; the first CI Lint job run on the pull request is the remaining proof for Linux-specific tool differences. This
  is a confirmation, not a gap: nothing in the step or the converted tests is macOS-specific (`mktemp -d`, `read -d '' -u 3`,
  `sort -u`, `env -i` are portable).

## Anti-patterns

Debt markers (TBD, FIXME, XXX) in changed files: none introduced by the diff. No suppressions or baselines added.

## Human verification

None required. (The branch needs the `governance-approved` label at ship time because scripts/lint.sh and scripts/ci/**
are governed paths; this is a ship step, not a verification gap.)

## Gaps Summary

No gaps. The goal is achieved: the eight inheriting tests are converted, the step detects any inherited start at run time
(proved by fixtures, by two independent mutations and by probes on bash 3.2 and 5.3), the rule and its limits are
documented, and the full lint is a complete, clean run.

---

_Verified: 2026-12-11_
_Verifier: Claude (gsd-verifier)_
