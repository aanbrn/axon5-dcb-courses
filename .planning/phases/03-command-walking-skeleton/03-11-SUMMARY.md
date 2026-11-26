---
phase: 03-command-walking-skeleton
plan: 11
subsystem: command-service-testing
tags: [dcb, concurrency, append-barrier, decision-capture, conflict-retry, axon-server, kotlin]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-05 decision capture and conflict retry; plan 03-07 register-student slice; plan 03-08 create-course slice"
provides:
  - "AppendBarrier: a test-only EventStorageEngine decorator that holds the first append attempt of each command at an ArrivalBarrier (APPEND_BARRIER_ORDER = 1, outside the capture at order 0)"
  - "ArrivalBarrier in its own file, unchanged"
  - "CommandServiceTestApplication factories take appendBarrier; withCapacityHarness, beforeAppend and capacityHarness are gone; CapacityHarness is deleted"
  - "DecisionCaptureTest, DecisionCaptureIntegrationTest and AxonServerSerializationIntegrationTest proven on real create-course and register-student decisions"
  - "The COURSE-02 concurrency proof on Axon Server: 12 concurrent CreateCourse with one normalised name end with one Created and eleven course-name-taken"
affects: [03-12, 03-13, 03-17]

plan_head_before: edcc3c0336219e9fb5f4ca770799b85aed1ff586
plan_head_after: a46d30284637f8bdbe0dd063498cefdeb8c14f34

actuals:
  tokens: 15800
  tasks: 1
  commits: 1

tech-stack:
  added: []
  patterns:
    - "Deterministic contention on real decisions: AppendBarrier holds the first append of each command (by command identifier) at a non-blocking ArrivalBarrier, after the handler has sourced and decided and before the store is asked"
    - "The barrier decorator is registered only when a test passes an appendBarrier supplier (identity check against a private no-barrier default), so default test wiring equals production wiring"
    - "A test that shares one application across runs swaps the barrier per run through an AtomicReference supplier; the supplier returning null means no hold"

key-files:
  created:
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/AppendBarrier.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/ArrivalBarrier.kt
  modified:
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionCaptureIntegrationTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt
  deleted:
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CapacityHarness.kt

key-decisions:
  - "AppendBarrier carries no UPSTREAM marker: it works around no upstream defect and has no record in docs/upstream; the KDoc states that it lives in testFixtures and is registered only when a test passes a barrier (T-03-37)"
  - "Retries are recognised by command identifier (a concurrent set of identifiers that have arrived), because the retry decorator re-dispatches the same command message"
  - "The barrier supplier is asked only for a command that has not arrived, so a supplier that returns null leaves the identifier unrecorded"
  - "AxonServerSerializationIntegrationTest reads back StudentRegistered next to CourseCreated, because StudentSubscribed has no handler until plan 03-12; the four tests and their intents are kept"

patterns-established:
  - "Every concurrency test, including the 40-way race of plan 03-17, holds real decisions at the same point through AppendBarrier"

requirements-completed: [COURSE-02, TEST-01]

coverage:
  - id: D1
    description: "The capacity harness is gone; capture and retry are proven on the real create-course decision with an append barrier"
    requirement: TEST-01
    verification:
      - kind: unit
        ref: "backend/command-service DecisionCaptureTest (6 tests)"
        status: pass
      - kind: integration
        ref: "backend/command-service DecisionCaptureIntegrationTest#a committed attempt records what it saw, what it asked the store and what it appended"
        status: pass
    human_judgment: false
  - id: D2
    description: "N concurrent CreateCourse commands with one normalised name and different IDs on Axon Server end with exactly one CourseCreated and N-1 course-name-taken, with at least one recorded conflict and zero technical failures"
    requirement: COURSE-02
    verification:
      - kind: integration
        ref: "backend/command-service DecisionCaptureIntegrationTest#concurrent creations of one name conflict, are retried and end with exactly one course"
        status: pass
    human_judgment: false
  - id: D3
    description: "Stored payloads, versioned names, TypeID tags and a sealed command result survive Axon Server storage, now through real commands"
    requirement: TEST-01
    verification:
      - kind: integration
        ref: "backend/command-service AxonServerSerializationIntegrationTest (4 tests)"
        status: pass
    human_judgment: false

duration: 75min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 11: Retire the capacity harness Summary

**An `AppendBarrier` storage-engine decorator makes contention between real decisions deterministic, so capture, conflict and retry are proven on `CreateCourse`, and 12 concurrent creations of one name on Axon Server end with exactly one course and eleven `course-name-taken`.**

## Performance

- **Duration:** about 75 min (most of it the full `./gradlew build`, 13 min)
- **Tasks:** 1 of 1
- **Files:** 7 changed (2 created, 4 modified, 1 deleted)

## Accomplishments

- `ArrivalBarrier` moved unchanged to `fixtures/ArrivalBarrier.kt`; `AppendBarrier` composes `arrive()` before the delegate's `appendEvents` for the first attempt of each command identifier, and delegates at once for a retry, a null context or a null supplier. The `vararg` overload routes through the holding overload, the way `DecisionCaptureEngine` does.
- `CommandServiceTestApplication` lost `withCapacityHarness`, `beforeAppend` and `capacityHarness`; every factory takes `appendBarrier: () -> ArrivalBarrier?` and registers the decorator at `APPEND_BARRIER_ORDER` only when a supplier is passed. `submitDecision` stays for `ConditionalAppendIntegrationTest`. `CapacityHarness.kt` is deleted, and no source names it.
- `DecisionCaptureTest` (in memory, 6 tests): committed creation, taken name as nothing appended with the one event it saw, two interleaved creations (one commit, one conflict naming the winner's `CourseCreated`), a conflict that is re-raised unchanged (the loser's second attempt exists and ends `NothingAppended` having seen the winner's event), a throwing recorder, a missing recorder.
- `DecisionCaptureIntegrationTest` (Axon Server, 2 tests): the `@Tag("COURSE-02")` test runs 12 contenders and asserts one `Created`, eleven `Rejected(course-name-taken)`, no `Failed` record, at least one `Conflict` whose conflicting event is the winner's `CourseCreated`, every retry preceded by a conflict of the previous attempt, and exactly one `CourseCreated` stored under the `course-name` tag.
- `AxonServerSerializationIntegrationTest` (4 tests): the sealed-result test sends `CreateCourse` twice and asserts `Created` then `Rejected(course-name-taken)`; the other three read back `CourseCreated` and `StudentRegistered` through real commands.

## Task Commits

1. **Task 1: Retire the capacity harness** - `a46d302` (test)

## Verification

- `./gradlew :command-service:test :command-service:integrationTest` green; report counts: `DecisionCaptureTest` 6, `DecisionCaptureIntegrationTest` 2, `AxonServerSerializationIntegrationTest` 4, zero failures, zero skipped (same counts as before).
- `./gradlew :command-service:check` (spotless, detekt, tests, integration tests) green after fixing one detekt finding.
- `./gradlew build` ran for the whole repository: every task up to `:command-service:detekt` succeeded, and the only failure was the `ReturnCount` finding below. After the fix, `:command-service:check` passed; the rest of the root build was not re-run to the end (13 min), and its tasks before the failure had already passed.
- `CapacityHarness.kt` does not exist, no source names it, `withCapacityHarness` appears 0 times, `class AppendBarrier` 1 time, `@Tag("COURSE-02")` 1 time.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] detekt `ReturnCount` in `AppendBarrier.firstArrival`**
- **Found during:** `./gradlew build`
- **Issue:** three `return` statements exceeded the limit of two.
- **Fix:** one expression with a single return; behavior unchanged.
- **Files modified:** `AppendBarrier.kt`
- **Commit:** `a46d302` (fixed before the commit)

### Plan adjustments

- `AxonServerSerializationIntegrationTest`: the plan says to migrate it to real decisions, and only the sealed-result test is spelled out. `SubscribeStudent` has no handler until plan 03-12, so the other three tests, which used a seeded course and a subscription, now read back `CourseCreated` and `StudentRegistered`, which exist in this worktree. A future plan may add `StudentSubscribed` back once its slice lands.
- `DecisionCaptureTest`: the old "a conflict is re-raised unchanged, so the losing unit of work still fails with the rejection" test asserted the cause chain of a raw unit-of-work failure through `submitDecision`. On real decisions the retry hides the failure from the caller, so the test now proves the same property through its effect: the conflict record exists and the retried second attempt of the same command exists, which happens only when the original rejection reached the retry decorator unchanged.

## Known Stubs

None.

## Issues Encountered

- `command-service/build.gradle.kts` keeps a stale comment ("The capacity harness handles a command ... so its API exposes those too") that names the deleted harness. The file belongs to plan 03-10 (a sibling in this wave), so it was left alone; the comment should be reworded when 03-10 is merged.
- The plan commit ledger file could not be written from this agent (it lives in the shared `.git` directory, which the sandbox refuses to edit), so `plan_head_before` and the commit count were measured against the dispatch base `edcc3c0` directly.

## Threat Flags

None. `AppendBarrier` lives in the `testFixtures` source set (T-03-37) and `CommandServiceTestApplication` registers it only when a test passes a barrier.

## Self-Check: PASSED

- FOUND: `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/AppendBarrier.kt`
- FOUND: `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/ArrivalBarrier.kt`
- MISSING (intended): `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CapacityHarness.kt`
- FOUND: commit `a46d302`
