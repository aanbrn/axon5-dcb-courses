---
phase: quick-261128-iov
plan: 01
subsystem: testing
tags: [qodana, kotlin-delegation, axon-5, event-storage-engine, test-double]
requires: []
provides:
  - "LateVisibilityEngine overrides both Java default methods of EventStorageEngine, without a suppression"
affects: [command-service, qodana-gate]
tech-stack:
  added: []
  patterns:
    - "Kotlin delegation to EventStorageEngine overrides both Java defaults explicitly"
key-files:
  created: []
  modified:
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
key-decisions:
  - "One-argument source routes to the double's own hiding source(condition, null), not to delegate.source(condition), so the hiddenReads promise holds"
  - "No suppression, no qodana.yaml or .qodana change (D-27, ADR-0018)"
requirements-completed: [TEST-13, CICD-01, DEMO-01]
duration: 15min
completed: 2026-11-28
status: complete
commits: 1
plan_head_before: 7764ce6cb198db8189e5a2f7d0e35f9c046b7df7
plan_head_after: 3c55ad1048622d390dd6a87949f6e997874847bb
actuals:
  tokens: 1500
  tasks: 2
  commits: 1
---

# Quick 261128-iov: Fix the Qodana JavaDefaultMethodsNotOverriddenByDelegation finding Summary

The `LateVisibilityEngine` test double now overrides both Java default methods of `EventStorageEngine` (`source(condition)` and the `vararg` `appendEvents`), so the High Qodana finding is gone without any suppression.

## What changed

Only `DecisionCaptureEngineTest.kt` changed (27 added lines, commit `3c55ad1`):

- `override fun source(condition: SourcingCondition) = source(condition, null)` calls the double's own two-argument override, so a context-free read still counts towards `hiddenReads`. This is the route the inherited Java default took. The inspection's quick fix would forward to the delegate and skip the hiding, so it was not used.
- `override fun appendEvents(condition, context, vararg events) = delegate.appendEvents(condition, context, events.asList())` passes appends through unchanged, as the inherited default did.
- KDoc on both overrides in the repository's wording ("Kotlin delegation does not forward Java default methods"), plus one sentence on the class KDoc, and the `EventStorageEngine.AppendTransaction` import.
- The test bodies, `qodana.yaml` and `.qodana/` are untouched.

## Verification

| Check | Result |
|-------|--------|
| `:command-service:test --rerun --tests ...DecisionCaptureEngineTest` + `spotlessCheck` | pass; report `tests="5" skipped="0" failures="0" errors="0"` |
| `:command-service:check` (detekt, unit, component, integration) | BUILD SUCCESSFUL |
| `scripts/qodana.sh` on committed HEAD `3c55ad1` | exit 0, SARIF 0 results, invocation exit code 0, 122 s wall-clock |
| Qodana baseline (planning base `2cecd30`, from the plan) | 1 result (`JavaDefaultMethodsNotOverriddenByDelegation`, High, line 208), exit 255 |
| Tracked files changed outside `.planning/` since `2cecd30` | only `DecisionCaptureEngineTest.kt` |

Run logs are in the git-ignored `build/quick-iov/`. The baseline wall-clock time was not measured by this task, because the baseline came from the planning-time run.

## Delegation audit

`git grep -l -E 'EventStorageEngine by [a-z]' -- backend tooling build-logic platform` lists exactly three files:

- `DecisionCaptureEngine.kt` (main): overrides `source(condition)` and the `vararg` `appendEvents`.
- `AppendBarrier.kt` (testFixtures): overrides both.
- `DecisionCaptureEngineTest.kt` (`LateVisibilityEngine`): overrides both as of this task.

`CapturingTransaction : AppendTransaction<R> by transaction` (in `DecisionCaptureEngine.kt`) delegates `AppendTransaction`, which declares no default methods in Axon 5.4.2, so it cannot produce this finding.

The spike-003 probe decorator, in `.planning/spikes/003-axon-server-compose-dcb-hostname/probe/` and its vendored copy under `.claude/skills/spike-findings-axon5-dcb-courses/sources/`, sits in a standalone spike build outside `settings.gradle.kts`. The Qodana run on `3c55ad1` reports no result there, so it carries no finding. It stays unchanged as frozen spike evidence.

## Deviations from Plan

None. The plan was executed as written.

One observation: the Qodana log contains three `level=error` lines, `fatal: not a git repository`, from the tool probing the `git archive` export, which has no `.git`. They are harmless, and the run still exited 0 with 0 results. The baseline run's log was not available to compare.

## Known Stubs

None.

## Self-Check: PASSED

- Modified file exists and contains both overrides: FOUND.
- Commit `3c55ad1` is an ancestor of HEAD: FOUND.
- `build/quick-iov/check.log`, `qodana.log` and `qodana-exit.txt` (`exit=0`): FOUND.
