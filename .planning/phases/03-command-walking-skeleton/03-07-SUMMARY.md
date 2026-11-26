---
phase: 03-command-walking-skeleton
plan: 07
subsystem: command-service
tags: [axon-framework-5, dcb, decision-record, diagnostics-event, bounded-queue, awaitility, konsist]

requires:
  - phase: 03-command-walking-skeleton
    provides: plan 03-02 AxonTestFixture and the command-service test fixtures (CommandServiceTestApplication, CollectingDecisionRecorder)
  - phase: 03-command-walking-skeleton
    provides: plan 03-04 DecisionRecord with the knowledge marker and the rejection-code resource key
provides:
  - "`DecisionRecorded` (`courses-diagnostics.DecisionRecorded#1`), `AppendedEvent`, `AppendedTag` and `DecisionOutcomes` in contracts-events, tagged only with `decision=<commandId>`"
  - "`DecisionRecordPublisher`: non-blocking `DecisionRecorder` that publishes every command attempt through `EventStore.publish(null, batch)` from a bounded queue, with `forConfiguration`, `publishedCount`, `droppedCount` and `failedCount`"
  - "Namespace rule in `MessageArchitectureTest`: `MessageNamespace.DIAGNOSTICS` is accepted only in the diagnostics package, `COURSES` everywhere else"
  - "`CommandServiceTestApplication.inMemory(recorderFactory)` and `onAxonServer(address, recorderFactory)`, which close an AutoCloseable recorder before the event store stops"
  - "Awaitility (`awaitility` catalog alias) in every JVM test suite"
affects: [03-10 (Spring bean that makes the publisher the service recorder), 03-16 (per-event reference to the record), Phase 4 (projection of DecisionRecorded), Phase 11 (rejection explorer)]

actuals:
  tokens: 11890
  tasks: 1
  commits: 2

plan_head_before: 7e506680967b8a7d5c0aa626ad9c8c140d5ac927
plan_head_after: 80c9a604238eff7145f0f9da905225d9c29ef2cc

tech-stack:
  added: [org.awaitility:awaitility (Spring Boot BOM managed, test scope)]
  patterns:
    - "Best-effort journal: record() only maps and offers to a bounded ArrayBlockingQueue, one daemon worker drains batches, drops and failures are counted, never thrown"
    - "Diagnostics outside the unit of work: publish(null, ...) so the record of a decision is never itself captured and never widens a domain boundary"
    - "Lazy store lookup through Configuration suppliers to break the recorder/engine/store cycle"
    - "Recorder factory in the test application, closed in the outbound-event-connectors phase so a publisher can flush before the connections stop"

key-files:
  created:
    - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt
  modified:
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt
    - gradle/libs.versions.toml
    - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
    - docs/adr/0010-test-levels-as-jvm-test-suites.md

key-decisions:
  - "`DecisionRecorded` holds the record core only (types, tags, criteria, markers, codes); outcome is a plain string from `DecisionOutcomes`, and a failure is reduced to its simple class name, so no payload, sourced event or typed name is stored"
  - "The recorder is closed in `Phase.OUTBOUND_EVENT_CONNECTORS`: after command handling stops (its last records are queued) and before the Axon Server connection stops (the publisher can still flush)"
  - "A record without a command id or command type is skipped, because the event is tagged with the command id and would have no identity"
  - "Awaitility is added as `org.awaitility:awaitility` only; the Kotlin DSL artifact is not needed, tests use `Awaitility.await()`"

patterns-established:
  - "Konsist namespace rule keyed by package: DIAGNOSTICS only under `...contracts.events.diagnostics`"
  - "Test double of an Axon interface through `java.lang.reflect.Proxy` that fails on any call the code under test must not make"

requirements-completed: [DEMO-01]

coverage:
  - id: D1
    description: "Every command attempt with a command id is published as a payload-free DecisionRecorded event into the DCB context, appended through EventStore.publish(null, ...) outside the unit of work and tagged only decision=<commandId>"
    requirement: "DEMO-01"
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt#a committed registration publishes one record with its outcome, attempt and appended event"
        status: pass
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt#a published record is invisible to a domain criterion"
        status: pass
    human_judgment: false
  - id: D2
    description: "Edge DEMO-01 empty, adjacency and ordering: no record without a command id; two attempts of one command share the decision tag and keep their order; one worker drains one FIFO queue"
    requirement: "DEMO-01"
    verification:
      - kind: unit
        ref: "DecisionRecordPublisherTest#events appended outside a command publish no record"
        status: pass
      - kind: unit
        ref: "DecisionRecordPublisherTest#two attempts of one command publish two records with one decision tag, in the order they finished"
        status: pass
    human_judgment: false
  - id: D3
    description: "record() never blocks or throws: a full queue drops and counts, a failed publish is counted and the publisher keeps accepting records"
    requirement: "DEMO-01"
    verification:
      - kind: unit
        ref: "DecisionRecordPublisherTest#a record that finds the queue full is dropped and counted, and record returns at once"
        status: pass
      - kind: unit
        ref: "DecisionRecordPublisherTest#a publish that fails is counted and the publisher keeps accepting records"
        status: pass
    human_judgment: false
  - id: D4
    description: "The namespace rule admits MessageNamespace.DIAGNOSTICS only in the diagnostics package"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew :tooling:architecture:architectureTest --console=plain"
        status: pass
    human_judgment: false
  - id: D5
    description: "The prohibition on payloads and user-entered names in a record and in publisher logs holds, including for course-name tag values of later slices"
    verification: []
    human_judgment: true
    rationale: "The structural gate greps the event for payload fields and a test asserts a typed name never reaches a record, but whether a normalised course-name tag value counts as a user-entered name is a policy call (see Threat Flags)"

duration: 62min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 07: Decision Record Publication Summary

**Every command attempt is published as a payload-free `courses-diagnostics.DecisionRecorded` event, tagged only with `decision=<commandId>`, from a bounded queue and one daemon worker through `EventStore.publish(null, batch)`, so a record never blocks a command, is never captured itself and never selects into a domain criterion.**

## Performance

- **Duration:** 62 min
- **Started:** 2026-11-26T08:44:00Z
- **Completed:** 2026-11-26T09:47:00Z
- **Tasks:** 1 (TDD: RED commit, then GREEN commit)
- **Files modified:** 8 (3 created, 5 modified)

## Accomplishments

- `DecisionRecorded` event (`@Event(namespace = MessageNamespace.DIAGNOSTICS, name = "DecisionRecorded", version = "1")`) with the record core: command type and id, attempt, sourcing criteria, knowledge marker, append criteria and marker, outcome with rejection code, marker after commit or failure type, and the type and sorted tags of each appended event.
- `DecisionRecordPublisher`: `record()` maps and offers to an `ArrayBlockingQueue` (default capacity 10 000), one daemon thread `decision-record-publisher` drains up to 100 records per `publish(null, batch)` call, drops and failures are counted and logged without payload, `close()` drains for at most 5 s and then interrupts.
- Namespace rule in `MessageArchitectureTest`: `DIAGNOSTICS` only in `io.github.aanbrn.courses.contracts.events.diagnostics`, `COURSES` everywhere else, with failure reasons naming the class and the expected namespace.
- Test application recorder-factory overloads and Awaitility in the shared test toolchain (catalog alias `awaitility`).
- Eight tests in `DecisionRecordPublisherTest` over an in-memory event store: committed and rejected registrations, no record outside a command, isolation from a `student` criterion, attempt order, full queue, failed publish, and a conflict/failure/rejection record that never carries event content.

## TDD Record

- **RED** (`45757dd`): the test, the event, the namespace rule, the factory overloads, Awaitility and a no-op publisher skeleton with the final shape. Run: 8 tests, 6 failed, 1 passed (no-record-outside-a-command is a negative test and is green against a no-op by construction), the target suite compiled. Semantic assessment: the four store-backed tests failed with `ConditionTimeoutException` at the polling line (no `DecisionRecorded` reached the store), the queue-full test failed on the drop counter (expected 1, was 0) and the failed-publish test on the failure counter. No compile, load or fixture fault. The GSD `tdd-red-evidence` classifier was not run: the plan is `type: execute` and `workflow.tdd_mode` is off, so the evidence is the JUnit report of the run.
- **GREEN** (`80c9a60`): the publisher. The first draft failed one test, my own over-assertion (a rejection code from a real `RegisterStudent`, which the slice does not set yet, see deviations); then 8 of 8 passed.
- **REFACTOR:** none; one detekt `ReturnCount` fix was folded into GREEN.

## Task Commits

1. **Task 1: Publish every attempt as DecisionRecorded** - `45757dd` (test, RED) and `80c9a60` (feat, GREEN)

**Plan metadata:** the commit that adds this SUMMARY (docs).

## Files Created/Modified

- `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt` - the diagnostics event, its two value types and `DecisionOutcomes`
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt` - the non-blocking recorder
- `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt` - the eight tests
- `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt` - the namespace rule
- `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt` - `recorderFactory` overloads of `inMemory` and `onAxonServer`
- `gradle/libs.versions.toml`, `build-logic/src/main/kotlin/courses.test-suites.gradle.kts` - Awaitility alias and suite dependency
- `docs/adr/0010-test-levels-as-jvm-test-suites.md` - the library list now says Awaitility joined in Phase 3

## Decisions Made

- The outcome stays a string (`DecisionOutcomes`) and the failure a simple class name, so the stored shape is permissive and free of messages that could carry user text (D-20, T-03-04).
- The recorder closes in `Phase.OUTBOUND_EVENT_CONNECTORS` (shutdown runs highest phase first): after the command connectors stop and before `EXTERNAL_CONNECTIONS`, the phase that closes the Axon Server connection.
- Logging uses `System.Logger` like `DecisionDraft`, and a failed publish logs the exception type only, not the throwable (its message may echo a payload).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] `shutdownTimeout` constructor parameter**
- **Found during:** Task 1 (GREEN design, queue-full test)
- **Issue:** the plan fixes `SHUTDOWN_TIMEOUT = 5 s`; a test with a store that never answers would wait 5 s to close its publisher.
- **Fix:** a fifth, defaulted constructor parameter `shutdownTimeout: Duration = SHUTDOWN_TIMEOUT`; the four planned parameters and defaults are unchanged.
- **Files modified:** `DecisionRecordPublisher.kt`
- **Commit:** `45757dd`, `80c9a60`

**2. [Rule 1 - Bug in the plan's test wording] The queue-full test is made deterministic**
- **Found during:** Task 1 (RED design)
- **Issue:** "capacity 2, the third `record()` returns at once and the drop counter is 1" races the worker: whether the worker has already taken the first record decides whether the third offer is refused.
- **Fix:** the fake store counts down a latch when `publish` is called; the test records one record, waits for the latch (the worker is now stuck in a publish that never completes and the queue is empty), then records three more with batch size 1: two fill the queue and the third is dropped. The drop counter is 1 and the three calls return within one second (`assertTimeoutPreemptively`). The behaviour (a full queue never blocks, drops and counts) is as planned.
- **Files modified:** `DecisionRecordPublisherTest.kt`

**3. [Rule 2 - Missing critical] Eighth test for T-03-04**
- **Found during:** Task 1
- **Issue:** the plan's mitigation of the information-disclosure threat is a grep for payload fields; nothing proved that a typed name or a failure message never reaches a published record.
- **Fix:** `a conflict, a failure and a rejection are published by type and code, never with event content` publishes records whose sourced events, conflicting event and failure message contain a typed name, and asserts the published events name only outcome, failure type and rejection code and do not contain the name.
- **Files modified:** `DecisionRecordPublisherTest.kt`

**4. [Rule 1 - Bug] Rejection code is not asserted on a real `RegisterStudent`**
- **Found during:** Task 1 (GREEN)
- **Issue:** my first draft asserted `rejectionCode == student-already-registered` after a real duplicate registration, but no slice sets `DecisionCaptureKeys.REJECTION_CODE` yet, so the captured record has `null`.
- **Fix:** the assertion was removed from the registration test; the code mapping is proven by publishing a record that carries a code (the eighth test). The slice-side wiring of the code belongs to the plans that add the slices' rejections.
- **Files modified:** `DecisionRecordPublisherTest.kt`

**5. [Rule 3 - Blocking] ADR-0010 library sentence**
- **Found during:** Task 1
- **Issue:** the ADR said Awaitility was added "if needed", which this plan made true.
- **Fix:** one sentence in `docs/adr/0010-test-levels-as-jvm-test-suites.md`.
- **Commit:** `80c9a60`

---

**Total deviations:** 5 (2 Rule 3, 2 Rule 1, 1 Rule 2)
**Impact on plan:** no scope creep; every deviation keeps the planned behaviour and acceptance criteria.

## Issues Encountered

- The first full `./gradlew build` failed in `:command-service:detekt` (`ReturnCount` on the first `toEvent`); fixed in GREEN. The second full build used `-x :build-logic:functionalTest` (the project's own `test_command`) because that task had already passed in the first run (13 min) and the plan did not touch build-logic sources beyond the unit test suite wiring it covers. The second build, which includes `integrationTest` on a real Axon Server and Kover verification, was green.

## Acceptance Criteria

All run after the GREEN commit:

- `grep -c 'MessageNamespace.DIAGNOSTICS'` on `DecisionRecorded.kt`: 1 (PASS)
- `grep -c '@EventTag'` on `DecisionRecorded.kt`: 1 (PASS)
- `grep -c 'publish(null'` on `DecisionRecordPublisher.kt`: 2, at least 1 (PASS, one is the KDoc)
- `grep -c 'DIAGNOSTICS'` on `MessageArchitectureTest.kt`: 4, at least 1 (PASS)
- `grep -cE 'val (sourcedEvents|payload|name|conflictingEvent)\b'` on `DecisionRecorded.kt`: 0 (PASS)
- `DecisionRecordPublisherTest` XML: `tests="8" skipped="0" failures="0"` (PASS)
- `:tooling:architecture:architectureTest` and `./gradlew build -x :build-logic:functionalTest`: BUILD SUCCESSFUL (PASS)

## Known Stubs

None. The red-phase skeleton of `DecisionRecordPublisher` was replaced in GREEN.

## Threat Flags

| Flag | File | Description |
|------|------|-------------|
| threat_flag: information-disclosure | backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt | `sourcingCriteria`, `appendCriteria` and the appended-event tags are published as text. When the create-course slice adds the `course-name` tag, its normalised name value will appear in a record. The plan permits tags and criteria (record core) and forbids names; a later plan should decide whether to redact `course-name` values in the record. |

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-10 can register `DecisionRecordPublisher.forConfiguration` (or a Spring bean built from the same constructor) as the service's `DecisionRecorder`; the recorder-factory overloads of the test application already close it in the right phase.
- Plan 03-16 can reference the same record from each appended event; the `decision=<commandId>` tag and `attempt` are the key.
- Phase 4 can project `courses-diagnostics.DecisionRecorded#1` from a streaming processor filtered on the namespace.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-26*

## Self-Check: PASSED

- FOUND: backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt
- FOUND: backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt
- FOUND: backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt
- FOUND commit 45757dd (test) and 80c9a60 (feat), both ancestors of HEAD
