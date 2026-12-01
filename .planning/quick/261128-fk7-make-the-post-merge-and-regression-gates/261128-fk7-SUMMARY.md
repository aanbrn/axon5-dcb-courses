---
phase: quick-261128-fk7
plan: 01
subsystem: build-governance
tags: [gsd-gates, gradle, build-cache, integration-test, ci, adr]
requires:
  - phase: quick-261128-e19
    provides: the conflict-read fix whose integration test the gates replayed from cache
provides:
  - GSD gate command that re-runs only the command service's Axon Server integration suite
  - CI integration-test and compose-smoke jobs that execute that suite instead of replaying it
  - ADR-0004 gate decision and ADR-0010 amendment with measured costs
affects: [execute-phase gates, ci, adr-0004, adr-0010]
tech-stack:
  added: []
  patterns: ["Gradle built-in --rerun task option on a qualified selector next to build"]
key-files:
  created: []
  modified:
    - .planning/config.json
    - governance/gsd-config-policy.json
    - .github/workflows/ci.yml
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
key-decisions:
  - "workflow.test_command adds :command-service:integrationTest --rerun; build_command and the 2700 s limit are unchanged"
  - "CI keeps timeout-minutes 30 and 20 because --rerun cannot exceed a run in which every task executes"
requirements-completed: [AIDEV-05, AIDEV-06, DOC-03, TEST-11]
status: complete
commits: 3
plan_head_before: f52a74b8cbd32b128647099a385feb37b7eb8120
plan_head_after: 261dc6d2cf4022ef52627380e19df2860b88f031
actuals:
  tokens: 30000
  tasks: 3
  commits: 3
completed: 2026-11-28
---

# Phase quick-261128-fk7 Plan 01: Re-run the command service's integration suite in the gates Summary

The post-merge gate, the regression gate and the two CI jobs that run the command service's Axon Server integration suite now execute it on every run through `:command-service:integrationTest --rerun`, while everything else stays cacheable.

## What changed

- `workflow.test_command` (config and policy copy) is now
  `mise x -- ./gradlew build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`.
  Both files differ from `c0f3a67` in this one value only; `checkGsdConfigPolicy` passes.
- `ci.yml`: `integration-test` runs `./gradlew integrationTest :command-service:integrationTest --rerun` followed by the
  unchanged Kover tasks; `compose-smoke` runs `./gradlew :command-service:integrationTest --rerun` with its unchanged
  `-P` and `--tests` arguments. A comment sentence above each job gives the reason. No pin, timeout or permission changed.
- ADR-0004: options 10 to 18, the gate decision paragraph, the cost, a dated gate measurement, a Consequences bullet and
  revisit triggers. ADR-0010: amended D-19 and D-20 bullets, an "Amendment of 2026-11-28" paragraph, a More Information bullet.

## Proof (same tree, executor worktree)

Control (without the option, after `cleanIntegrationTest` of both suites):

```
> Task :tooling:test-support:integrationTest FROM-CACHE
> Task :command-service:integrationTest FROM-CACHE
34 actionable tasks: 3 executed, 2 from cache, 29 up-to-date
```

Gate run (config-get, normalize-test-command, run-with-timeout 2700, `bash -c`):

```
> Task :command-service:compileKotlin UP-TO-DATE
> Task :tooling:test-support:integrationTest UP-TO-DATE
> Task :command-service:integrationTest
BUILD SUCCESSFUL in 42s
179 actionable tasks: 27 executed, 152 up-to-date
```

The suite executed, the test-support suite and compilation stayed cached or up to date. The whole command ended with
exit 255 after 161 seconds because of the Qodana step (see Deviations).

Costs, all measured locally on Gradle 9.9.2:

| Measurement                                             | Seconds |
| ------------------------------------------------------- | ------- |
| Gradle part of the gate, all cached (baseline)          | 6       |
| Gradle part of the gate with the re-run                 | 41      |
| Difference per gate                                     | about 35 |
| Whole gate command through run-with-timeout (Qodana included, failed on a finding) | 161 |
| `integration-test` job command, warm, with re-run       | 40      |
| `integration-test` job command, cold (`--rerun-tasks`)  | 71      |

The warm CI-command run executed `:command-service:integrationTest` and left `:tooling:test-support:integrationTest`
UP-TO-DATE; the cold run was BUILD SUCCESSFUL with 63 of 63 tasks executed. The compose-smoke command parses with `-m`.
actionlint, zizmor (online, no findings), editorconfig-checker, typos, Vale (0 errors, 0 warnings), `spotlessCheck`,
`checkAdrs` and `checkGsdConfigPolicy` pass.

## Deviations from Plan

### Deviation: gate run exits 255 on a pre-existing Qodana finding (not auto-fixed, out of scope)

- **Found during:** Task 1, step 5 (gate run).
- **Issue:** the Gradle part of the gate succeeded, but `scripts/qodana.sh` failed with one High finding,
  `JavaDefaultMethodsNotOverriddenByDelegation`, at
  `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt:208`
  (`LateVisibilityEngine ... EventStorageEngine by delegate`). The file was last changed by `7941ef2`, which is in the
  planning base; this plan touches none of it.
- **Action:** per plan step 6 no product code, test or configured value was changed and the 2700 s limit was not raised.
  The Task 1 automated verify command therefore cannot pass its `exit=0` assertion; every other assertion of it holds.
  ADR-0004 states the measurement honestly (Gradle part succeeded in 42 s, whole command ended after 161 s on the
  Qodana finding). The finding needs its own fix (suppress or override the delegated default methods in the test
  engine) before the gates can exit 0 again.

### Auto-fixed Issues

None.

### Other notes

- The Task 2 and Task 3 verify commands name `.github/workflows/ci.yml` and `git diff` in forms the worktree isolation
  hook refuses, so the same checks were run piecewise: `git diff c0f3a67 -U0` read directly, `zizmor .` and
  `editorconfig-checker` over the whole repository, and a script of the Task 3 greps.
- Measured baseline (6 s) differs from the planning measurement (2 s) because 22 tasks such as Kover verification re-run
  even when nothing changed; the difference (35 s) is close to the planned 46 s.

## Known Stubs

None.

## Threat Flags

None. The change only alters which tasks the gates and two CI jobs execute.

## Self-Check: PASSED

- Files: the five modified files exist; commits `db9ac21`, `7826210`, `261dc6d` are ancestors of HEAD.
