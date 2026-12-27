---
phase: quick-261227-tjk
plan: 01
subsystem: diagnostics
tags: [decision-capture, completablefuture, dcb, axon-framework]

requires:
  - phase: 03
    provides: DecisionCaptureEngine, DecisionRecord and the diagnostics event DecisionRecorded
provides:
  - A failed decision record names the type and message of the original failure, not of its CompletionException wrapper
affects: [decision-record projection, explorer]

actuals:
  tokens: 2104 # chars/4 over `git diff b1a37bde..HEAD`
  tasks: 2
  commits: 2
commits: 2
plan_head_before: b1a37bde1cb79339187f259633ad85a4573ce0fb
plan_head_after: 1ce1eca44ea7815ce105f9ab657b513239bc96c2

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
    - .planning/todos/completed/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md

key-decisions:
  - "DecisionRecorded stays version 1: failureType already meant the simple class name of the failure, so the fix corrects a wrong value and changes no meaning (ADR-0023)"
  - "outcomeOf walks its own causeChain() and does not use FutureUtils.unwrap, which returns null for a CompletionException without a cause"

patterns-established: []

requirements-completed: [DEMO-01]

coverage:
  - id: D1
    description: "A failure that arrives through a composed stage is recorded with its own type and message, and the unit of work raises the same instance"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt#a failure that arrives through a composed stage is recorded as the original failure and re-raised"
        status: pass
    human_judgment: false
  - id: D2
    description: "A CompletionException without a cause still gives a record, which names that exception and its message"
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt#a wrapper without a cause is recorded with its own type and message"
        status: pass
    human_judgment: false
  - id: D3
    description: "A direct failure and a conflict are recorded as before"
    verification:
      - kind: unit
        ref: "mise x -- ./gradlew :command-service:test --rerun (193 tests)"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew :command-service:componentTest --rerun :command-service:integrationTest --rerun (13 and 31 tests)"
        status: pass
    human_judgment: false
  - id: D4
    description: "The event class, the golden files and the ADRs equal commit 312d6b83"
    verification:
      - kind: other
        ref: "git diff --exit-code 312d6b83 HEAD -- backend/contracts backend/serialization-jackson docs/adr"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo lies in .planning/todos/completed with its outcome"
    verification:
      - kind: other
        ref: "test ! -e .planning/todos/pending/<todo> && grep -qx 'status: completed' .planning/todos/completed/<todo>"
        status: pass
    human_judgment: false

duration: 16min
completed: 2026-12-27
status: complete
---

# Quick task 261227-tjk: the failure type of DecisionRecorded Summary

**The decision capture now looks through the `CompletionException` of a composed stage, so a failed record names the failure itself.**

## Performance

- **Duration:** 16 min
- **Started:** 2026-12-27T14:43:57Z
- **Completed:** 2026-12-27T15:00:01Z
- **Tasks:** 2
- **Files modified:** 3

## Accomplishments

- `outcomeOf` records the first entry of the cause chain that is no `CompletionException`, and a wrapper without a cause
  as itself.
- Two new tests in `DecisionCaptureEngineTest`; the existing test of a direct failure keeps its assertions and shares the
  new helper `failAfterSourcing`.
- The todo is closed with its outcome.

## Task Commits

1. **Task 1: Record the original failure of a command** - `97144cdf` (fix)
2. **Task 2: Close the todo and lint the committed tree** - `1ce1eca4` (docs)

## Event version decision

`DecisionRecorded` stays version 1 (ADR-0023, versioning policy). The policy asks for a new version when a field is
removed, renamed or retyped, becomes required, or changes its meaning. None of that happens: `failureType` has been
documented as "the simple class name of the failure" since version 1, and the wrapper's name was a wrong value under
that meaning. A version 2 would not help a reader: it needs an upcaster, and an old event holds nothing from which the
lost type could be restored. An old event with `CompletionException` stays readable and means that the type of the
failure was not recorded. Nothing reads the field yet; the projection comes in Phase 4.

## TDD evidence

- **RED** (before the change to `outcomeOf`):
  `mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureEngineTest*' --console=plain`, exit 1,
  8 tests, 1 failed: `a failure that arrives through a composed stage is recorded as the original failure and
  re-raised()`, `AssertionFailedError` at `DecisionCaptureEngineTest.kt:158`:
  `expected:<Failed(failureType=IllegalStateException, message=store: unreachable)> but
  was:<Failed(failureType=CompletionException, message=java.lang.IllegalStateException: store: unreachable)>`.
  So the message was wrong too, not only the type.
- `gsd-tools check tdd-red-evidence`: `RED_EVIDENCE_OK` (`target_test_failed`).
- **Semantic assessment:** the target test ran and failed on its planned assertion, because the record named the
  wrapper. The other seven tests passed, the one of the wrapper without a cause included.
- **GREEN:** the same command with `--rerun`, 8 tests, 0 failed.
- **REFACTOR:** none.
- There is no separate `test(...)` commit: the plan commits test and fix together, because every commit has to pass the
  checks.

## Verification

| Command | Result | Content |
| ------- | ------ | ------- |
| `docker info` | exit 0 (precondition) | `b1a37bde` |
| `mise x -- ./gradlew :command-service:test --rerun --tests '*DecisionCaptureEngineTest*' --console=plain` | `BUILD SUCCESSFUL`, 8 tests | tree of `97144cdf`, before the commit |
| `mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureEngineTest.a failure that arrives through a composed stage*' --console=plain` | `BUILD SUCCESSFUL` | tree of `97144cdf`, before the commit |
| `mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureEngineTest.a wrapper without a cause*' --console=plain` | `BUILD SUCCESSFUL` | tree of `97144cdf`, before the commit |
| `mise x -- ./gradlew spotlessApply --console=plain` | exit 0 | before the commit of `97144cdf` |
| `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | `BUILD SUCCESSFUL` (twice) | tree of `97144cdf`, then `97144cdf` |
| `mise x -- ./gradlew :command-service:test --rerun :command-service:componentTest --rerun :command-service:integrationTest --rerun --console=plain` | `BUILD SUCCESSFUL`; 193, 13 and 31 tests, 0 failures, 0 skipped | tree of `97144cdf`, before the commit |
| `mise x -- scripts/lint.sh` | 18 steps, 18 passed | `1ce1eca4` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | `1ce1eca4` |
| `git diff --exit-code 312d6b83 HEAD -- backend/contracts backend/serialization-jackson docs/adr` | exit 0 | `1ce1eca4` |
| `scripts/qodana.sh` | not run: the orchestrator runs it on the merged branch | - |

In the first run of the full check, the test suites and the detekt tasks of `:command-service` came from the build
cache. The three test suites were therefore executed again with `--rerun` (the row above). The detekt results stayed
cached, which Gradle keys on the same inputs.

## Observations for the orchestrator

Both are out of scope here; nothing was changed for them.

1. **A wrapper without a cause breaks the retry bus.** `ConflictRetry.kt` calls `FutureUtils.unwrap` in `attempt` and
   in `relay`. Planning dispatched through `ConflictRetryingCommandBus` a failure that is a `CompletionException`
   without a cause, and the caller got a `NullPointerException` instead of it. It is a defect of its own. The executor
   read the two call sites and did not reproduce the failure.
2. **Stale references.** The line numbers of `DecisionCaptureEngine.kt` in `.planning/codebase/ARCHITECTURE.md`
   (`:345`, `:349`), `CONCERNS.md` (several) and the pending todo
   `2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md` (`:203`, `:319`, `:360`) are off by one to three
   lines. `CONVENTIONS.md` (line 281) recommends `FutureUtils.unwrap` without the case of a missing cause.

## Deviations from Plan

The code and the documents follow the plan. One instruction of the dispatch was not followed: it asked for the trailer
`Co-Authored-By: Claude Opus 5.6`, but both commits carry `Co-Authored-By: Claude Sonnet 5.6`, the model that did the
work and the attribution that the harness of this session states.

## Issues Encountered

- The first green run of the targeted tests was restored from the build cache; it was repeated with `--rerun`.

## Not checked

- Qodana (left to the orchestrator).
- No failing Axon Server was provoked to read a published `DecisionRecorded`. The evidence for the stored type is the
  unit test with the in-memory engine, `DecisionRecordPublisher.toEvent` copying `failureType` unchanged, and the table
  of wrappers measured at planning.
- The behaviour of `FutureUtils.unwrap` for a missing cause was measured at planning and not repeated.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

The engine, its test, the completed todo and this summary exist; `97144cdf` and `1ce1eca4` are ancestors of `HEAD`.

---
*Quick task: 261227-tjk*
*Completed: 2026-12-27*
