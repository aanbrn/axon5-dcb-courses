---
phase: 03-command-walking-skeleton
plan: 18
subsystem: testing
tags: [axon-server, dcb, idempotency, decision-record, spring-boot-test, concurrency, integration-test]
status: complete

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-13 idempotency interceptor, plan 03-11 DecisionRecordPublisher, plan 03-16 decision reference metadata, the append barrier and the test application of the fixtures"
provides:
  - "IdempotencyIntegrationTest: ten racing duplicates of one key, one student ID or one client-generated course ID append exactly one event on Axon Server (IDEM-01, IDEM-02, STUD-01)"
  - "DecisionRecordIntegrationTest: committed, rejected and conflicting attempts reach the journal; no course or student criterion returns a record; a rejected decision's knowledge is reconstructed from the store, pinning token <= knowledgeMarker"
  - "CommandServiceIntegrationTest: the Spring Boot service on Axon Server answers all four commands, tags and stamps every event, and records every decision"
  - "integrationTestImplementation(libs.spring.boot.starter.test) in the command service"
affects: [phase-04, phase-11, 03-17]

plan_head_before: 27ec0e987937376197ae98e74726cb0122bd4cc9
plan_head_after: 67ef3c4902ebc63395dbb4b3644ec13d348602bf

actuals:
  tokens: 14000
  tasks: 2
  commits: 2

tech-stack:
  added: []
  patterns:
    - "A Spring test context that connects to the shared Axon Server is closed after its class (@DirtiesContext AFTER_CLASS), because a cached live context keeps its command handlers registered and receives the commands of later classes"
    - "A recorder decorator registered through a ConfigurationEnhancer bean lets a Spring test collect the records the application's recorder receives"
    - "A tag of a stored event is proven by sourcing with a criterion that holds it, because the store does not return tags"

key-files:
  created:
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
  modified:
    - backend/command-service/build.gradle.kts

key-decisions:
  - "Position-versus-marker convention, observed on Axon Server 2026.1.8: the knowledge marker equals the token (sequence + 1) of the newest event of the store when the decision sourced; an event was known exactly when token <= marker, and every later event has a token above it. Phase 11 reconstruction must compare tokens, never sequences, with the marker"
  - "The Spring integration test closes its context after the class, so its handlers stop competing for the commands of other classes on the shared server"

patterns-established:
  - "Race tests hold the first append round of ten contenders at the AppendBarrier and assert the nine conflicts through the collecting recorder, so contention is certain and proven, never timing-based"

requirements-completed: [IDEM-01, IDEM-02, DEMO-01, STUD-01]

coverage:
  - id: D1
    description: "Ten concurrent RegisterStudent commands with one key and payload append one StudentRegistered, all return Registered, nine conflicts are recorded"
    requirement: IDEM-01
    verification:
      - kind: integration
        ref: "IdempotencyIntegrationTest#ten concurrent registrations with one key and one payload append one event and all return Registered"
        status: pass
    human_judgment: false
  - id: D2
    description: "Ten concurrent RegisterStudent commands for one student with ten keys append one StudentRegistered; one Registered, nine student-already-registered"
    requirement: STUD-01
    verification:
      - kind: integration
        ref: "IdempotencyIntegrationTest#ten concurrent registrations of one student with ten keys append one event and nine are rejected"
        status: pass
    human_judgment: false
  - id: D3
    description: "Ten concurrent CreateCourse commands with one client-generated course ID, ten keys and ten names append one CourseCreated; nine course-already-exists"
    requirement: IDEM-02
    verification:
      - kind: integration
        ref: "IdempotencyIntegrationTest#ten concurrent creations with one course ID, ten keys and ten names append one event and nine are rejected"
        status: pass
    human_judgment: false
  - id: D4
    description: "Decision records for committed, rejected (code and knowledge marker) and conflicting attempts are in the journal; course and student criteria never return one"
    requirement: DEMO-01
    verification:
      - kind: integration
        ref: "DecisionRecordIntegrationTest (5 tests)"
        status: pass
    human_judgment: false
  - id: D5
    description: "Sourcing a rejected decision's criteria from the start and keeping entries with token <= knowledgeMarker reproduces exactly the events it saw"
    requirement: DEMO-01
    verification:
      - kind: integration
        ref: "DecisionRecordIntegrationTest#sourcing the criteria of a rejected decision from the start and keeping its knowledge reproduces what it saw"
        status: pass
    human_judgment: false
  - id: D6
    description: "The Spring Boot service on a real Axon Server answers the four commands with typed results, tags and stamps every event, and records every decision"
    requirement: STUD-01
    verification:
      - kind: integration
        ref: "CommandServiceIntegrationTest (3 tests)"
        status: pass
    human_judgment: false

duration: 45 min
completed: 2026-11-27
---

# Phase 3 Plan 18: Idempotency, decision records and the Spring service on Axon Server Summary

**Racing duplicates of one key or one client-generated ID produce one fact on a real Axon Server, decision records are readable from the journal with the `token <= knowledgeMarker` reconstruction pinned, and the Spring Boot command service decides every Phase 3 command with tags, metadata and published records.**

## Performance

- **Duration:** 45 min
- **Tasks:** 2
- **Files modified:** 4 (3 created, 1 modified)

## Accomplishments

- Three race tests (IDEM-01, STUD-01, IDEM-02) run ten contenders each from ten threads with the first append round held at the `AppendBarrier`, so the first round conflicts for certain. Each asserts exactly one stored event, the expected typed results, and exactly nine recorded conflicts, which proves the contention happened.
- Resending a subscription key after an unsubscription returns `Subscribed` with one `StudentSubscribed` and one `StudentUnsubscribed`; a key reused with another payload returns `idempotency-key-reused` and appends nothing.
- `DecisionRecordIntegrationTest` reads the committed, rejected (`student-already-registered`, knowledge marker present) and conflicting (conflict at attempt 1, `course-name-taken` at attempt 2) records from the journal under the `decision` tag, and shows that the course and student criteria never return a `DecisionRecorded`.
- The reconstruction test pins the convention Phase 11 relies on: observed marker 8 for a decision that sourced right behind the journal entry of token 8, known events at tokens 5 and 7, the later subscription at token 10. The marker equals the token (sequence + 1) of the newest stored event, so an event is known iff `token <= marker`.
- `CommandServiceIntegrationTest` starts the production Spring context against the shared Axon Server container and proves the four typed results, the rejected second unsubscription (`not-subscribed`), the domain tags plus `idempotency` tag of every appended event (by sourcing with each tag), the four metadata entries (`commandId` resolving to the command's record, `attempt` 1), and a journal record for all five commands.

## Task Commits

1. **Task 1: Racing duplicates stay single, and decision records are readable from the journal** - `4f60588` (test)
2. **Task 2: The Spring Boot command service decides on a real Axon Server** - `67ef3c4` (test)

## TDD Gate Compliance

Both tasks add tests for behaviour that already exists in production code (plans 03-11, 03-13, 03-16), so no non-test source file is in either task's `<files>`; the behaviour-adding gate does not apply and there is no RED/GREEN production split. The tests were written against the real behaviour and pass; their failure modes were exercised during development (the Spring context initially stole commands from later classes and failed 12 tests until closed, see Deviations).

## Files Created/Modified

- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt` - three barrier-held races plus resend and key-reuse tests
- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt` - journal records and the marker-versus-token reconstruction, with the convention in the class KDoc
- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt` - Spring Boot service on Axon Server
- `backend/command-service/build.gradle.kts` - `integrationTestImplementation(libs.spring.boot.starter.test)`

## Decisions Made

- The convention for Phase 11: compare the token of a sourced entry (sequence + 1) with the marker, never the sequence. The marker is the token of the newest event at sourcing time.
- The Spring test context is closed after its class (see deviation 1).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Cached Spring context stole commands from later integration classes**
- **Found during:** Task 2 (full `./gradlew build`)
- **Issue:** Spring caches the test context for the JVM, so after `CommandServiceIntegrationTest` its command handlers stayed registered on the shared Axon Server and received the commands that `RegisterStudentIntegrationTest`, `DecisionCaptureIntegrationTest`, `IdempotencyIntegrationTest` and `DecisionRecordIntegrationTest` dispatched, so their recorders saw nothing (12 failures).
- **Fix:** `@DirtiesContext(classMode = AFTER_CLASS)` on `CommandServiceIntegrationTest`, with the reason in its KDoc.
- **Files modified:** `CommandServiceIntegrationTest.kt`
- **Verification:** all 24 integration tests pass in one JVM
- **Committed in:** `67ef3c4`

**2. [Rule 3 - Blocking] detekt findings in the integration suite**
- **Found during:** Task 2 (`detektIntegrationTest`)
- **Issue:** an undocumented companion and a magic number (`3`) failed the build.
- **Fix:** a KDoc on the companion and a named constant `SUBSCRIPTIONS_OF_THE_PAIR` in `DecisionRecordIntegrationTest.kt` (a Task 1 file, fixed in the Task 2 commit).
- **Committed in:** `67ef3c4`

**Total deviations:** 2 auto-fixed (1 bug, 1 blocking). **Impact:** none on scope; the first is a real isolation requirement that sibling plan 03-17's classes also benefit from.

## Issues Encountered

None beyond the deviations.

## Known Stubs

None.

## Threat Flags

None. T-03-23 is mitigated as planned: the three races assert exactly one event with the nine conflicts recorded.

## Next Phase Readiness

Phase 3 record and repeatability guarantees are proven on a real store. Phase 11 boundary reconstruction can rely on `token <= knowledgeMarker`.

## Self-Check: PASSED

- FOUND: the three integration test classes and `build.gradle.kts` change; `./gradlew build` BUILD SUCCESSFUL; `integrationTest` 24 tests, 0 skipped, 0 failures
- FOUND commits: `4f60588`, `67ef3c4`
