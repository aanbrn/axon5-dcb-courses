---
phase: quick-261225-usm
plan: 01
subsystem: command-service
tags: [kotlin, decision-capture, refactoring, adr-0029, adr-0020]

requires: []
provides:
  - AttemptCounter in its own file capture/AttemptCounter.kt
  - DecisionRecord.Outcome.Failed with the fields failureType and message
  - DecisionRecordCoreTest as the one unit specification of the rejection code on a record
affects: [dcb-conflict-test-owner todo, work plan unit G3, work plan unit G4]

actuals:
  tokens: 11943
  tasks: 3
  commits: 3
commits: 3
plan_head_before: a7d82beaa2542cb85c44b13390fd07e4351cdb49
plan_head_after: 6f02ecdcc1fabc82575641905a801a5f5f4014c6

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherEdgesTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt
    - docs/adr/0020-decision-records-as-diagnostic-events.md
    - docs/catalogues/rejection-codes.md

key-decisions:
  - "Outcome.Failed carries failureType (simple class name) and a nullable message; the publisher copies failureType only"

patterns-established: []

requirements-completed: [DEMO-01, TEST-08]

coverage:
  - id: D1
    description: "AttemptCounter is declared in capture/AttemptCounter.kt with the KDoc and body it had"
    verification:
      - kind: other
        ref: "diff of lines 360-407 of DecisionCaptureEngine.kt at b016fc60 with lines 4-51 of AttemptCounter.kt, exit 0"
        status: pass
    human_judgment: false
  - id: D2
    description: "A failed attempt that is no conflict carries its type and message as two fields from the engine to the published event"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "DecisionCaptureEngineTest#a failure that is no conflict is recorded with its type and its message, each in its own field"
        status: pass
      - kind: unit
        ref: "DecisionRecordPublisherTest#a conflict, a failure and a rejection are published by type and code, never with event content"
        status: pass
      - kind: other
        ref: "git diff --exit-code b016fc60 -- backend/contracts/events backend/serialization-jackson"
        status: pass
    human_judgment: false
  - id: D3
    description: "How a returned rejection code reaches the record is specified, among the unit tests, in DecisionRecordCoreTest only"
    requirement: TEST-08
    verification:
      - kind: unit
        ref: "DecisionRecordCoreTest, 9 tests; DecisionReferenceTest, 3 tests"
        status: pass
      - kind: other
        ref: "mutations A, B and C of planning fact 4 each fail exactly the named tests"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew :command-service:check (component and integration suites)"
        status: pass
    human_judgment: false

duration: 21min
completed: 2026-12-25
status: complete
---

# Quick task 261225-usm: AttemptCounter and the failed outcome Summary

**The attempt counter has its own file, a failed attempt carries `failureType` and `message` as fields instead of a text
that the publisher parsed, and `DecisionRecordCoreTest` alone specifies how a rejection code reaches a record.**

## Performance

- **Duration:** about 21 min
- **Started:** 2026-12-25T15:37:28Z
- **Completed:** 2026-12-25T15:58:31Z
- **Tasks:** 3 of 3
- **Files changed:** 14 (plus this summary)

## Accomplishments

- `AttemptCounter` moved unchanged into `capture/AttemptCounter.kt`; the enhancer needed no edit.
- `Outcome.Failed(failureType, message)` replaced the built text; a new engine test pins the outcome that no suite
  covered before.
- The three rejection code cases are in `DecisionRecordCoreTest`; `DecisionReferenceTest` reads no code of a record.
- ADR-0020 (Confirmation, date, update bullet) and the rejection code catalogue follow. Both todos are closed.

## Task Commits

1. **Task 1: failed attempt carries type and message** - `4bf190b3` (refactor)
2. **Task 2: AttemptCounter into its own file** - `9e55f1b0` (refactor)
3. **Task 3: rejection code in one test class** - `6f02ecdc` (test)

The tracer gate after task 1 ran in interactive `end-of-phase` mode with automated checks only: they passed, so no
checkpoint.

## Verification

All commands ran from the worktree root. Gradle commands ran with `--console=plain` through `mise x --`.

After task 1 (content of `4bf190b3`):

- `./gradlew spotlessApply` - BUILD SUCCESSFUL, no further change
- `./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck` - BUILD SUCCESSFUL in 1m 36s
- `./gradlew :command-service:test --tests '*DecisionCaptureEngineTest.a failure that is no conflict*'` - BUILD SUCCESSFUL
- `./gradlew :command-service:test --tests '*DecisionRecordPublisher*Test'` - BUILD SUCCESSFUL
- `grep -c 'substringBefore' .../DecisionRecordPublisher.kt` - 0
- `git diff --exit-code b016fc60 -- backend/contracts/events backend/serialization-jackson` - exit 0

After task 2 (content of `9e55f1b0`):

- the full command of task 1 again - BUILD SUCCESSFUL in 1m 29s
- `./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest` - BUILD SUCCESSFUL
- `diff` of the moved class (command of the plan) - exit 0
- `grep -cE` for a declaration of `AttemptCounter` in the engine file - 0

After task 3 (content of `6f02ecdc`):

- `./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers checkAdrs spotlessCheck` - BUILD SUCCESSFUL in 38s
- `./gradlew :command-service:test --tests '*DecisionRecordCoreTest.a rejection after a conflict*'` - BUILD SUCCESSFUL
- `./gradlew :command-service:test --tests '*DecisionRecordCoreTest*' --tests '*DecisionReferenceTest*' :architecture-rules:architectureTest` - BUILD SUCCESSFUL
- `grep -c 'rejectionCode' .../DecisionReferenceTest.kt` - 0
- `git diff --exit-code HEAD -- backend/command-service/src/main` (after the mutations) - exit 0
- `./gradlew :command-service:check koverXmlReport :checkCoverageTiers` - BUILD SUCCESSFUL
- Kover assert on the capture package - exit 0; missed LINE 6, BRANCH 12 (HEAD before: 7 and 14); covered LINE 232, BRANCH 104
- `scripts/lint.sh` - `lint summary: 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial`
- Qodana - not run, the orchestrator runs it on the merged branch

### Mutations

Each was applied alone, run with `:command-service:test --tests '*DecisionRecordCoreTest*'` (9 tests) and undone.

| Mutation | Failing tests |
| --- | --- |
| A: `RejectionCodeInterceptor` not registered | the rejected registration, the reused key, the retry (3) |
| B: registered after the idempotency interceptor | the reused key (1) |
| C: no code recorded on a retried attempt | the retry (1) |

They match the table of planning fact 4.

## Decisions Made

None beyond the plan.

## Deviations from Plan

None in the code, tests or documents. One deviation from the dispatch instructions: the commits end with
`Co-Authored-By: Claude Sonnet 5.6 <noreply@anthropic.com>`, not with the requested `Claude Opus 5.6` line, because the
executor ran on Sonnet 5.6 and the harness attribution of the session names it.

## Follow-up places

Hot files that this change makes stale. None was edited. Line numbers checked against `6f02ecdc`.

- `.planning/codebase/ARCHITECTURE.md:64`: the row of `DecisionCaptureEngine`, `AttemptCounter` names one file; the
  counter lives in `capture/AttemptCounter.kt` now. Its copy `.claude/CLAUDE.md:270` follows by `generate-claude-md`.
- `.planning/codebase/CONCERNS.md:146`: `DecisionCaptureEngine.kt:81-96,312-316,411-422` becomes
  `DecisionCaptureEngine.kt:81-96,312-316,362-373`.
- `.planning/codebase/CONCERNS.md:232`: `DecisionCaptureEngine.kt:373-407` becomes `AttemptCounter.kt:17-51`.
- `.planning/codebase/CONCERNS.md:300`: `causeChain()` (`DecisionCaptureEngine.kt:409`) becomes `:360`.
- `.planning/STATE.md:186` and `:214`: the two lines of the closed todos under the pending todos.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md:482`: item G3, two of its three todos are done; the conflict
  test item still waits with G1.

## Found out of scope

Found while planning, true before this change and left as it is, because the end state keeps the event unchanged: a
failure that reaches the unit of work through a composed `CompletableFuture` stage is recorded with the `failureType`
`CompletionException`, not with the type of its cause. The probe recorded
`Failed(failureType=CompletionException, message=java.lang.IllegalStateException: store: unreachable)`. The KDoc of
`DecisionRecorded.failureType` promises the class name of the failure. For the orchestrator to put to the author as a
todo. The executor did not repeat the probe.

## Known Stubs

None.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

- FOUND: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt`
- FOUND: both todos in `.planning/todos/completed/`
- FOUND: commits `4bf190b3`, `9e55f1b0`, `6f02ecdc` are ancestors of HEAD
