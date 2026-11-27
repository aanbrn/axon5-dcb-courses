---
phase: 03-command-walking-skeleton
plan: 17
subsystem: testing
tags: [axon-server, dcb, concurrency, integration-test, retry, junit5, kotest, testcontainers]

requires:
  - phase: 03-command-walking-skeleton
    provides: "AppendBarrier and ArrivalBarrier fixtures, bounded conflict retry with CommandOverloaded, subscribe/unsubscribe/create/register slices, decision capture"
provides:
  - "SC2 proof: a 40-way last-seat race on a real Axon Server ends with exactly capacity subscriptions and zero exceptions"
  - "Proof that disjoint decisions never conflict (narrow boundaries)"
  - "Proof that an exhausted retry is a typed CommandOverloaded after the Axon Server hop and never leaks AppendEventsTransactionRejectedException"
  - "CommandServiceTestApplication factories that take ConflictRetryProperties"
affects: [03-18, phase-04-query-side, phase-09-load-tests]

plan_head_before: 27ec0e987937376197ae98e74726cb0122bd4cc9
plan_head_after: 62758a20a539ba430e314a89f936cf36c7a4b4c1
actuals:
  tokens: 8600
  tasks: 1
  commits: 1

tech-stack:
  added: []
  patterns:
    - "Contention proof: fixed pool sized to the contenders, non-blocking ArrivalBarrier on the first append of every command, assertions on decision records and stored events, never on timing"
    - "Result classification by cause chain: runCatching(...).fold(...) into a sealed Answer, with Unexpected asserted empty so that no exception is swallowed"
    - "JUnit TestReporter.publishEntry carries evidence numbers (maxAttempt, conflicts) into the XML report"

key-files:
  created:
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt
  modified:
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt

key-decisions:
  - "The overload test asserts at least one overload, because the bound makes it certain: avoiding every overload needs nine further commits before thirty commands source again, within a 5 ms first-retry delay"
  - "The stored-event count of the overload test equals the number of Subscribed results, which is stronger than the plan's at-most-ten, because a conflict appends nothing"
  - "Race evidence (maximum attempt, conflict count) is published as test report entries instead of printed"

patterns-established:
  - "Seed through commands with the barrier supplier at null, clear the recorder, then set a new ArrivalBarrier for the race and release it in AfterEach"

requirements-completed: [SUBS-05, SUBS-07, TEST-01]

coverage:
  - id: D1
    description: "40 students race for a course of capacity 10 on Axon Server: exactly 10 Subscribed, 30 course-full, 10 stored StudentSubscribed events, at least one conflict, zero exceptions"
    requirement: SUBS-05
    verification:
      - kind: integration
        ref: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt#forty students race for ten seats and exactly ten are subscribed without an error"
        status: pass
    human_judgment: false
  - id: D2
    description: "At maxRetries = 1 every caller receives a result, a course-full rejection or a CommandOverloaded failure with code command-overloaded after the Axon Server hop; no caller sees AppendEventsTransactionRejectedException; capacity is never exceeded"
    requirement: SUBS-07
    verification:
      - kind: integration
        ref: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt#a race at a retry bound of one ends in subscriptions, rejections and typed overloads only"
        status: pass
    human_judgment: false
  - id: D3
    description: "Ten disjoint subscriptions, and an unsubscription plus a subscription of another pair plus a course creation, all held at the barrier, commit at attempt 1 with no conflict"
    requirement: TEST-01
    verification:
      - kind: integration
        ref: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt#ten students subscribe to ten different courses at once and nothing conflicts"
        status: pass
      - kind: integration
        ref: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt#an unsubscription, a subscription of another pair and a course creation conflict with nothing"
        status: pass
    human_judgment: false

duration: 45min
completed: 2026-11-27
status: complete
---

# Phase 03 Plan 17: Subscribe race, narrow boundaries and typed overload on Axon Server Summary

**The 40-way last-seat race ends with exactly 10 subscriptions and no exception on a real Axon Server at the default retry bound, disjoint decisions never conflict, and a retry bound of one yields only typed `CommandOverloaded` failures.**

## Performance

- **Duration:** about 45 min (the start time was not captured; the full `./gradlew build` alone took 14 min on the first run)
- **Completed:** 2026-11-27
- **Tasks:** 1
- **Files modified:** 4 (three created, one modified)

## Accomplishments

- `SubscribeRaceIntegrationTest` (SUBS-05, SUBS-07): forty freshly registered students, one course of capacity 10, every first attempt held at `ArrivalBarrier(CONTENDERS)`; the run ends with 10 `Subscribed`, 30 `course-full`, 10 stored `StudentSubscribed` events for the course, conflicts recorded, no `Failed` record and no exception in any result.
- `NarrowBoundariesIntegrationTest` (SUBS-01, SUBS-06): ten pairs of different courses and students subscribe at once, and an unsubscription, a subscription of another pair and a course creation run at once; every record has attempt 1, no record is a conflict, and every decision committed.
- `OverloadIntegrationTest` (SUBS-07): with `ConflictRetryProperties(maxRetries = 1)` the same race yields only results, `course-full` rejections and `CommandExecutionException`s whose details read `CommandOverloaded(attempts = 2)` with code `command-overloaded`; the store holds exactly as many `StudentSubscribed` events as `Subscribed` results, and no cause or message names `AppendEventsTransactionRejectedException`.
- `CommandServiceTestApplication`: all four factories take `retry: ConflictRetryProperties = ConflictRetryProperties()` and pass it to `CommandServiceConfigurationEnhancer`.

### A8 evidence for the defaults (D-33)

The race at the default bound (`maxRetries = 25`, so at most 26 dispatches per command) was run five times on Axon Server 2026.1.8, the three consecutive `--rerun` runs of the acceptance criterion included. The maximum attempt observed was 7, 7, 8, 7 and 8, against the bound of 26, with 191 to 217 recorded conflicts per run. Every run had zero exceptions. The defaults leave a margin of more than three times over the slowest command seen.

## Task Commits

1. **Task 1: The last seat holds under a 40-way race, disjoint decisions never conflict, and exhaustion is typed** - `62758a2` (test)

**Plan metadata:** the SUMMARY commit that follows this file (docs: complete plan)

## Files Created/Modified

- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt` - SC2 last-seat race, publishes `maxAttempt` and `conflicts` as report entries
- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt` - no false conflicts between narrow boundaries
- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt` - typed overload after the Axon Server hop at a tiny bound
- `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt` - `retry` parameter on every factory

## Decisions Made

- The overload test asserts at least one overload. It is not a race on timing: to see no overload at all, thirty of the thirty-nine commands that failed the first round would have to source after nine further commits, while each of them waits at most 5 ms before its retry. Without this assertion the test could pass without ever reaching the typed failure.
- The overload test compares the stored events with the `Subscribed` count instead of the plan's "at most 10", which is stronger and still correct because a rejected append stores nothing.
- Evidence numbers go through JUnit `TestReporter` into the XML report instead of `println`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] detekt `TooGenericExceptionCaught` in `OverloadIntegrationTest`**
- **Found during:** Task 1, the full `./gradlew build`
- **Issue:** the first version classified results in a `catch (failure: Exception)`, which fails `detektIntegrationTest`.
- **Fix:** `runCatching(send).fold(onSuccess = ..., onFailure = ::classify)`, the form the race test already uses; the classification into `Answer.Unexpected` is unchanged, and the test asserts that no answer is unexpected.
- **Files modified:** `OverloadIntegrationTest.kt`
- **Verification:** `./gradlew build` exits 0; the overload test passes
- **Committed in:** `62758a2` (part of the task commit, the fix preceded the commit)

---

**Total deviations:** 1 auto-fixed (1 blocking)
**Impact on plan:** none on scope.

## TDD Gate Compliance

The task is marked `tdd="true"`, but the plan builds no production code: every mechanism under test (the barrier, the bounded retry, the overload translation, the slices) was delivered by plans 03-02 to 03-16, and `workflow.tdd_mode` is not enabled. The tests are characterisations of existing behaviour, and the one thing that was missing, the `retry` parameter of the test application, is test infrastructure that the overload test cannot compile without. There is therefore no separate failing-test (RED) commit: the only possible RED would be a compile error, which is INVALID_RED, and the task produced one `test(03-17)` commit.

## Issues Encountered

- The first full `./gradlew build` ran for 14 minutes, mostly `:build-logic:functionalTest`, and failed on the detekt finding above; the rerun after the fix succeeded in 49 s with the functional test cached.
- The per-plan commit ledger under the worktree's git directory could not be written (the sandbox allows writes only inside the worktree), so `plan_head_before` is the verified base commit `27ec0e9` and `commits` is measured with `git rev-list --count 27ec0e9..62758a2`, which is 1.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The capacity invariant, the narrow boundaries and the typed overload are proven on Axon Server; plan 03-18 (idempotency, decision-record and command-service integration tests) can use the same `retry` parameter and the barrier pattern.
- The residual assumption stays as the plan flags it: SUBS-05 has no edge category assigned by the probe, and its coverage is the 40-way race, the tiny-bound race and the capacity rules of plan 03-12.

## Self-Check: PASSED

- `SubscribeRaceIntegrationTest.kt`, `NarrowBoundariesIntegrationTest.kt`, `OverloadIntegrationTest.kt` and `CommandServiceTestApplication.kt` exist and are in commit `62758a2`, which is an ancestor of HEAD.
- Acceptance criteria: `ArrivalBarrier(CONTENDERS)` count 1; `maxRetries = 1` count 1; three XML reports with `skipped="0" failures="0"`; the race passed five runs in a row; `mise x -- ./gradlew build` exits 0.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-27*
