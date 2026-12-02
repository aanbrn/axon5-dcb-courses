---
phase: quick-261202-eop
plan: 01
subsystem: infra
tags: [gsd, gradle, testkit, qodana, adr]
status: complete

requires:
  - phase: quick-261202 (ADR-0010 amendment of 2026-12-02)
    provides: build-logic TestKit suite in four forks, about four minutes
provides:
  - GSD post-merge test gate and end-of-phase regression gate run `:build-logic:functionalTest`
  - measured cost of the suite in the gate (replay and real run) recorded in ADR-0004
  - verify-touched-modules regression-gate build aligned with the gate
affects: [execute-phase gates, regression gate, verify-touched-modules skill, ADR-0004]

actuals:
  tokens: 3600
  tasks: 3
  commits: 3
plan_head_before: f0d25f408c7e12a509c166b3197f6e2f04966e4f
plan_head_after: 8be35a3fbdb76a1ed3a86f54c5525138cb7a24ee

tech-stack:
  added: []
  patterns:
    - "Gate commands change as a two-file edit (config and policy), one line each, never through the config writer verb"

key-files:
  created: []
  modified:
    - .planning/config.json
    - governance/gsd-config-policy.json
    - docs/adr/0004-gsd-configuration.md
    - .claude/skills/verify-touched-modules/SKILL.md

key-decisions:
  - "workflow.test_command drops only the exclusion of :build-logic:functionalTest; --rerun stays on :command-service:integrationTest"
  - "The suite's build-cache entries belong to one checkout path (absolute system properties), so the main checkout replays only its own pass"
  - "CI's functional-test job, its skip rule and the build job's exclusion stay unchanged (ADR-0010)"

requirements-completed: [AIDEV-05, AIDEV-06, DOC-03, INFRA-12]

duration: 55min
completed: 2026-12-02
---

# Quick Task 261202-eop: Include the build-logic TestKit suite in the GSD test gate Summary

**The GSD test gate now runs `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`, which reaches `:build-logic:functionalTest` through the root `check`. The gate passed end to end in 242 s. The suite costs about 204 s when it executes and nothing measurable when it replays. ADR-0004 and the verify-touched-modules skill record both facts.**

## Commits

| Task | Commit | Message |
| ---- | ------ | ------- |
| 1 | `06f5075` | chore(quick-261202-eop): run the build-logic TestKit suite in the GSD test gate |
| 2 | `2baf376` | docs(quick-261202-eop): record the TestKit suite in the GSD test gate in ADR-0004 |
| 3 | `8be35a3` | docs(quick-261202-eop): run the TestKit suite in the regression-gate build of verify-touched-modules |

Nothing was pushed. The SUMMARY is left for the orchestrator's docs commit, as the quick workflow says.

## Gate run (Task 1, step 4)

The configured command ran as post-merge gate Step B runs it: `config-get workflow.test_command`, then
`normalize-test-command`, then `run-with-timeout 2700 -- bash -c "$TEST_CMD"`, with an own
`QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/quick-261202-eop/qodana`.

- **Run 1** (fresh worktree, `build/gsd-gate/test-gate-run1.log`): `exit=137`, `seconds=1739`. The Gradle part passed:
  `> Task :build-logic:functionalTest` (executed), `> Task :command-service:integrationTest` (executed),
  `BUILD SUCCESSFUL in 6m 3s`, `268 actionable tasks: 105 executed, 150 from cache, 13 up-to-date`. Qodana on HEAD
  `06f5075` was killed with `Qodana was terminated after running out of memory` (exit 137). Two other agents' Qodana
  containers (quick tasks 261202-dsd and 261202-edw) were running in the same 16 GB colima VM. The k3s pods in that VM
  restarted at the same time, and the load average was up to 72. This is a launcher/Docker failure, not a finding.
- **Run 2** (`build/gsd-gate/test-gate.log`, started when no other Qodana container was running): `exit=0`,
  `seconds=242`, `date=2026-12-02`. Outcome lines: `> Task :build-logic:functionalTest UP-TO-DATE` and
  `> Task :command-service:integrationTest` (executed). `BUILD SUCCESSFUL in 56s`,
  `258 actionable tasks: 27 executed, 231 up-to-date`. Qodana: `qodana: analysing the committed HEAD 06f5075`,
  `Analysis results: 0 problem detected`.

## Cost measurements (Task 1, step 5)

All runs are on the same tree (HEAD `06f5075`, unchanged inputs), with `--console=plain` and logs under `build/gsd-gate/`.

| Name | Command | Suite outcome | Gradle output | Seconds |
| ---- | ------- | ------------- | ------------- | ------- |
| replay | `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain` | UP-TO-DATE | `BUILD SUCCESSFUL in 1m 19s`, `258 actionable tasks: 27 executed, 231 up-to-date` | 79 |
| old | `mise x -- ./gradlew -x :build-logic:functionalTest build :command-service:integrationTest --rerun --console=plain` (after one untimed warm-up) | excluded | `BUILD SUCCESSFUL in 50s`, `256 actionable tasks: 27 executed, 229 up-to-date` | 51 |
| cache | replay command after deleting the suite's test results and reports | FROM-CACHE | `BUILD SUCCESSFUL in 49s`, `258 actionable tasks: 27 executed, 1 from cache, 230 up-to-date` | 49 |
| real | replay command with `:build-logic:functionalTest --rerun` added | executed | `BUILD SUCCESSFUL in 4m 13s`, `268 actionable tasks: 29 executed, 239 up-to-date` | 255 |

`build/gsd-gate/cost.txt`: `replay_seconds=79`, `old_seconds=51`, `cache_seconds=49`, `real_seconds=255`.

Differences: real minus old = 204 s, replay minus old = 28 s, cache minus old = -2 s (no measurable time).

Replay, old and cache executed the same 27 tasks; only the suite's outcome differs. The 28 s of the replay therefore
come from load, not from the suite: the first replay ran right after gate run 1 with load averages of about 20. A second
sample in interleaved order (`build/gsd-gate/cost-sample2.txt`) gave old 52 s, replay 43 s and cache 55 s. Gate run 2
also replayed the suite with a Gradle part of 56 s. ADR-0004 states the plan-prescribed first sample and adds the second
sample to show the noise.

Concurrent load: quick tasks 261202-dsd and 261202-edw ran Gradle builds, TestKit runs and Qodana in their own worktrees
during every measurement. Load averages ranged from 10 to 72.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Qodana out of memory in gate run 1, gate re-run once**
- **Found during:** Task 1, step 4
- **Issue:** The first gate run exited 137. Qodana was killed for running out of memory while two other agents' Qodana
  containers shared the colima VM's 16 GB. Step 6 of the plan names test failures, exit 255 and exit 124, not a
  launcher/Docker failure. Skill section 3 classes such an exit as one where no analysis ran.
- **Fix:** I kept the run-1 logs as `test-gate-run1.log` and `test-gate-run1-result.txt`, waited until no other Qodana
  container was running and re-ran the gate once with the same script, without changing configuration or code. Run 2
  exited 0 in 242 s with 0 Qodana problems. ADR-0004's Timeouts item records both runs, because run 1 (1739 s) is the
  closest a gate came to the 2700-second limit.
- **Files modified:** none (the logs are under the git-ignored `build/gsd-gate/`)
- **Commit:** n/a

**2. [Rule 1 - Accuracy] Second sample of the replay measurements**
- **Found during:** Task 1, step 5
- **Issue:** The first sample showed replay 28 s slower than old, although both executed the same task set. Taken alone,
  that number would overstate the cost of a replay.
- **Fix:** I took a second interleaved sample (old, replay, cache) and recorded it in `cost-sample2.txt`. ADR-0004 keeps
  the prescribed sentence with the first sample, adds the second sample and says a replay costs no measurable time.
  The Consequences bullet gives the replay range over both samples (no measurable time to 28 s) instead of the bare
  "P minus O" figure.
- **Files modified:** docs/adr/0004-gsd-configuration.md
- **Commit:** `2baf376`

**3. [Rule 1 - Wording] Vale spelling and line length in ADR-0004**
- **Found during:** Task 2
- **Issue:** Vale flagged "relocatability" (`Vale.Spelling`), and two reflowed lines exceeded 120 columns.
- **Fix:** I reworded the sentence to "keeps a test task from reusing cache entries across checkout locations" and
  rewrapped the lines. No rule was disabled.
- **Files modified:** docs/adr/0004-gsd-configuration.md
- **Commit:** `2baf376`

### Notes

- The plan-commit ledger (protocol 0c) could not be written under the worktree's git dir, because the sandbox refused
  the compound command. The base `f0d25f4` was kept in the session scratchpad instead, and the commit count is measured
  with `git rev-list --count f0d25f4..HEAD` = 3.
- `docs/tooling.md` needed no change. It never names the gate's exclusion: its lines 81-86 say `check` and `build` run
  the TestKit suite, and lines 167-168 say the gates run `scripts/qodana.sh` after the Gradle build. Both stay true.
  Leaving the file alone also avoids a merge conflict with 261202-dsd and 261202-edw, which edit next to both places.
- ADR-0010 needed no change. It never says the gate excludes the suite. Its gate mentions stay true, and its
  `functional-test` job, skip rule and `build`-job exclusion are unchanged. Quick task 261202-dsd edits it concurrently.
- `.github/workflows/ci.yml` is unchanged.

## Verification

| Command | Result | Commit |
| ------- | ------ | ------ |
| Task 1 node check (writer form, both `test_command` values, key order, parsed equality) | `ok` | `06f5075` |
| `gsd_run query config-get workflow.test_command --raw` / `build_command` / `test_gate_timeout` | new command / `mise x -- ./gradlew assemble --console=plain` / `2700` | `06f5075` |
| `gsd_run query normalize-test-command "$NEW" --cwd .` | returns the command unchanged | `06f5075` |
| `mise x -- ./gradlew checkGsdConfigPolicy --console=plain` | `BUILD SUCCESSFUL` | `06f5075` |
| `git diff --numstat fedc2c2 -- .planning/config.json governance/gsd-config-policy.json` | `1 1` for each file | `06f5075` |
| Gate run 2: `gsd_run run-with-timeout 2700 -- bash -c "$TEST_CMD"` | exit 0, 242 s, Gradle `BUILD SUCCESSFUL in 56s`, Qodana exit 0 with 0 problems on HEAD `06f5075` | `06f5075` |
| Task 1 full automated verify chain | exit 0 | `06f5075` |
| Task 2 full automated verify chain (text checks, `vale` on ADR-0004, `typos`, `editorconfig-checker`, `./gradlew checkAdrs checkGsdConfigPolicy :tooling:architecture:architectureTest spotlessCheck`) | exit 0; Vale `0 errors, 0 warnings and 0 suggestions`; `BUILD SUCCESSFUL` | `2baf376` |
| Task 3 full automated verify chain (skill text checks, `typos` on the four files, `editorconfig-checker`, `reuse lint`, Vale on ADR-0004, `./gradlew checkAdrs checkGsdConfigPolicy :tooling:architecture:architectureTest spotlessCheck`) | exit 0; REUSE compliant (962/962); Vale clean; `BUILD SUCCESSFUL` | `8be35a3` |
| `git diff --stat fedc2c2` | only `.claude/skills/verify-touched-modules/SKILL.md`, `.planning/config.json`, `docs/adr/0004-gsd-configuration.md`, `governance/gsd-config-policy.json` and the quick-task PLAN | `8be35a3` |
| lefthook pre-commit (format, gitleaks, reuse, typos, vale) | passed on each of the three commits | all |

The task 2 and task 3 commits change only Markdown, so skill section 3 needs no further Qodana run. The gate's Qodana
run on `06f5075` covers the configuration change.

## Self-Check: PASSED

- FOUND: `.planning/config.json`, `governance/gsd-config-policy.json`, `docs/adr/0004-gsd-configuration.md`,
  `.claude/skills/verify-touched-modules/SKILL.md`
- FOUND: commits `06f5075`, `2baf376`, `8be35a3` on the branch (`git rev-list --count f0d25f4..HEAD` = 3)
