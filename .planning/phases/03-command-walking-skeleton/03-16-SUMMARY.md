---
phase: 03-command-walking-skeleton
plan: 16
subsystem: command-service
tags: [decision-record, correlation-data, handler-interceptor, rejection-code, attempt-counter, dcb, metadata]
status: complete

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-04: DecisionCaptureEngine, DecisionDraft, AttemptCounter and DecisionCaptureKeys.REJECTION_CODE; plan 03-11: DecisionRecorded publication; plan 03-13: the idempotency interceptor and metadata provider registered in the enhancer"
provides:
  - "DecisionReferenceProvider: commandId and attempt in the metadata of every event a command appends, so an event names the record of the attempt that committed it without carrying it (D-04, SC4)"
  - "AttemptCounter as one shared component with peek(commandId): the capture advances it when an attempt ends, the provider reads the number of the running attempt"
  - "RejectionCodeInterceptor: the code of a returned Rejection reaches the record of the attempt, registered outside the idempotency interceptor so idempotency-key-reused reaches it too (D-02)"
  - "CommandServiceConfigurationEnhancer registers the counter, the provider and the interceptor; slices hold no capture code"
affects: [03-17, 03-18]

plan_head_before: 30075afc32713957d6d659e437957b98434cbe15
plan_head_after: e04eaa0a4e57ab8ad2fbe197f5eb6dab88ec207d

actuals:
  tokens: 6500
  tasks: 1
  commits: 2

tech-stack:
  added: []
  patterns:
    - "A correlation data provider reads the running attempt number once, at the start of handling, while the capture advances the counter only when the attempt ends; an event and the record of its attempt therefore agree"
    - "A result hook is a command handler interceptor that maps the result stream with onNext and writes to the processing context; it never alters the result"
    - "Registration order in the HandlerInterceptorRegistry decoration decides wrapping: first registered is outermost"

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceProvider.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/RejectionCodeInterceptor.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounterTest.kt
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt

key-decisions:
  - "AttemptCounter is public, not internal: it is a constructor parameter of the public DecisionCaptureEngine and DecisionReferenceProvider, and Kotlin forbids exposing an internal type there"
  - "The engine takes the counter without a default value, so no code path can build a second, private counter that disagrees with the provider"
  - "The provider peeks (stored conflicts + 1) and never advances; only the capture advances, once per finished attempt"
  - "The rejection hook is registered before the idempotency interceptor in the same registry decoration, so it is outermost and sees the idempotency rejection; DecisionReferenceTest and the component test prove the order"

patterns-established:
  - "Decision reference by metadata: commandId plus attempt on every command-appended event; DecisionRecorded carries them as payload fields and is published outside any unit of work, so it is not stamped"

requirements-completed: [DEMO-01]

coverage:
  - id: D1
    description: "Every event appended by a command carries the metadata commandId (the command message identifier) and attempt (the attempt that committed it); the winner of a conflict carries attempt 1 and the loser's retried record is attempt 2"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service DecisionReferenceTest (first attempt event, interleaved creations)"
        status: pass
    human_judgment: false
  - id: D2
    description: "A rejected command's record carries its rejection code (course-name-taken, student-already-registered, idempotency-key-reused); a committed command's record carries none; the hook never changes a result"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service DecisionReferenceTest (rejected command, reused key, retried loser)"
        status: pass
    human_judgment: false
  - id: D3
    description: "A DecisionRecorded event carries neither idempotencyKey nor commandId metadata and no idempotency tag"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service DecisionReferenceTest (decision record event carries no command metadata)"
        status: pass
    human_judgment: false
  - id: D4
    description: "In the Spring context the command interceptors include IdempotencyInterceptor and RejectionCodeInterceptor in that wrapping order, and a RegisterStudent resent through the gateway with its key returns Registered with one StudentRegistered in the store"
    requirement: IDEM-01
    verification:
      - kind: component
        ref: "backend/command-service CommandServiceComponentTest (the command interceptors include idempotency and rejection code)"
        status: pass
    human_judgment: false

duration: 29 min
completed: 2026-11-27
---

# Phase 3 Plan 16: Decision reference on every event Summary

**Every event a command appends now names its decision record through `commandId` and `attempt` metadata (a correlation data provider over one shared `AttemptCounter`), and every returned rejection code, including `idempotency-key-reused`, reaches the record through an outermost result-hook interceptor.**

## Accomplishments

- `DecisionReferenceProvider` stamps `commandId` (the command message identifier) and `attempt` (`AttemptCounter.peek`) on every event a command appends. Axon asks the provider once when handling starts, when the attempt is running and the capture has not advanced the counter, so an event and the record of its attempt agree on the number. `DecisionRecorded` is published outside any unit of work and carries neither metadata key.
- `AttemptCounter` is one component shared by the capture engine (advances) and the provider (peeks); `DecisionCaptureEngine` takes it as a required constructor parameter and the enhancer registers a single instance.
- `RejectionCodeInterceptor` maps the result stream with `onNext` and puts `code.value` of a `Rejection` payload on the context under `DecisionCaptureKeys.REJECTION_CODE`; the capture copies it into the record when the unit of work ends. It is registered before the idempotency interceptor, so `idempotency-key-reused` reaches the record too.
- `DecisionReferenceTest` (5 tests) proves the first-attempt metadata, the winner at attempt 1 and the retried loser's record at attempt 2 with `course-name-taken`, a rejected and a committed registration, the reused-key code, and the metadata-free `DecisionRecorded`. `CommandServiceComponentTest` proves the Spring wiring order and a resend with its key appending once.

## Task Commits

1. **RED** - `0774d2e` `test(03-16): add failing test for decision reference on events and rejection codes`
2. **GREEN** - `e04eaa0` `feat(03-16): name the decision record on every event and hand rejection codes to it`

No REFACTOR commit: nothing worth changing after GREEN.

## TDD Gate Compliance

- **RED:** `DecisionReferenceTest` run against the unchanged production code: 5 tests, 4 failed on the planned assertions (`commandId` null where the command identifier was expected, `rejectionCode` null where `student-already-registered`, `idempotency-key-reused` and the attempt metadata were expected). The fifth test (a `DecisionRecorded` event carries no command metadata and no idempotency tag) passed before implementation by design: it is a regression guard that the new provider must not stamp the published record. Evidence validated with `gsd-tools check tdd-red-evidence`: `RED_EVIDENCE_OK` (target test `an event of the first attempt names its command and attempt 1()`). Semantic assessment: the target executed and failed on the planned metadata assertion for the intended reason, not on a compile or fixture fault.
- **GREEN:** all 5 tests pass after the implementation; full `./gradlew build` passed.
- **REFACTOR:** none.

## Verification

- `mise x -- ./gradlew :command-service:test --tests '*DecisionReferenceTest*'`: 5 tests, 0 skipped, 0 failures.
- `mise x -- ./gradlew build --console=plain`: BUILD SUCCESSFUL (spotless, detekt, kover, unit, component and Axon Server integration tests, 174 tasks).
- Acceptance greps: `AttemptCounter()` in `DecisionCaptureEngine.kt` = 0; `MetadataKeys.ATTEMPT` in `DecisionReferenceProvider.kt` = 1; `REJECTION_CODE` in `RejectionCodeInterceptor.kt` = 2.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] AttemptCounter made public**
- **Found during:** Task 1 (GREEN)
- **Issue:** The plan makes `AttemptCounter` a constructor parameter of the public `DecisionCaptureEngine` and of `DecisionReferenceProvider`, but the class was `internal`, which Kotlin rejects (exposed type).
- **Fix:** Made `AttemptCounter` public with an expanded KDoc naming its two users.
- **Files modified:** `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`
- **Commit:** `e04eaa0`

**2. [Rule 3 - Blocking] Existing engine test constructed the engine with two arguments**
- **Found during:** Task 1 (GREEN)
- **Issue:** `DecisionCaptureEngineTest` calls `DecisionCaptureEngine(delegate, recorder)`; the new required third parameter broke it. A default value would have re-introduced `AttemptCounter()` in the engine file, which the plan's acceptance criterion forbids.
- **Fix:** The test passes `AttemptCounter()` itself. This file is outside the plan's `files_modified`, but the change is one line forced by the plan's own constructor contract.
- **Files modified:** `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt`
- **Commit:** `e04eaa0`

**2 auto-fixed (both Rule 3).** Also added one unit test for `AttemptCounter.peek` to `AttemptCounterTest.kt` (outside `files_modified`) so the new method has a direct test.

**Impact:** none on scope; no architectural change.

## Authentication Gates

None.

## Known Stubs

None.

## Threat Flags

None. T-03-39 (repudiation of a fact whose deciding command and attempt cannot be traced) is mitigated as planned: the provider stamps `commandId` and `attempt` on every command-appended event, and `DecisionReferenceTest` covers first and retried attempts. Plan 03-18 reads them back from Axon Server.

## Next Phase Readiness

Ready for plan 03-17 and the Axon Server read-back of plan 03-18: the metadata keys `commandId` and `attempt` are on every command-appended event, and records carry the rejection code. The integration suites on Axon Server stayed green, so the correlation data survives the Axon Server path.

## Self-Check: PASSED

- FOUND: `DecisionReferenceProvider.kt`, `RejectionCodeInterceptor.kt`, `DecisionReferenceTest.kt` under `backend/command-service/src`
- FOUND commits: `0774d2e` (RED), `e04eaa0` (GREEN)
