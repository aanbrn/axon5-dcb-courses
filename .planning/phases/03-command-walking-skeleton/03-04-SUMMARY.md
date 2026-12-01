---
phase: 03-command-walking-skeleton
plan: 04
subsystem: command-service
tags: [axon-framework-5, dcb, decision-capture, consistency-marker, kotlin]

requires:
  - phase: 03-command-walking-skeleton
    provides: the decision capture engine, the record and the in-memory test application of plan 03-01
provides:
  - DecisionRecord.knowledgeMarker, the position a decision's knowledge ends at, also when nothing was appended
  - DecisionRecord.rejectionCode, filled from the processing context
  - DecisionCaptureKeys.REJECTION_CODE, the processing-context key the rejection-code hook (plan 03-16) writes
affects: [03-07 decision record publisher, 03-16 rejection-code hook, 03-18 reconstruction from the journal]

actuals:
  tokens: 5500
  tasks: 1
  commits: 2

plan_head_before: 597f3ccb4ac6d4d2fb9bdc71de833cf6816f260c
plan_head_after: 7339cb2f4950a15da295e8a83d8684ad2b762eb6

tech-stack:
  added: []
  patterns:
    - "Lowest-marker fold over the source streams with the semantics of DefaultEventStoreTransaction.updateAppendPosition"
    - "The capture reads a rejection code from a processing-context resource instead of seeing the handler result"

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureKeys.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt

key-decisions:
  - "knowledgeMarker folds exactly like Axon's append position (first marker kept, ORIGIN replaced, otherwise lowerBound), so a decision that appends has knowledgeMarker equal to its consistencyMarker"
  - "rejectionCode is read from the context at finish whenever present, not filtered by outcome; the writer (plan 03-16) only sets it for a returned Rejected"

patterns-established:
  - "New record fields are pinned by a separate infrastructure test file (DecisionRecordCoreTest), not by editing DecisionCaptureEngineTest, which plan 03-08 migrates"

requirements-completed: [DEMO-01]

coverage:
  - id: D1
    description: "A decision that appended nothing records the position its knowledge ends at (knowledgeMarker), and a committed decision records a knowledgeMarker equal to its append marker"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt#a rejected registration records the position its knowledge ends at although it appended nothing"
        status: pass
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt#a committed registration records a knowledge marker equal to the marker of its append condition"
        status: pass
    human_judgment: false
  - id: D2
    description: "A decision with two source calls records the lowest of the two markers"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt#a decision that sources twice records the lowest of the two markers it saw"
        status: pass
    human_judgment: false
  - id: D3
    description: "The record carries the code held by DecisionCaptureKeys.REJECTION_CODE, and null when the context holds none"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt#the rejection code in the processing context is carried by the record"
        status: pass
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt#a decision whose processing context holds no rejection code records none"
        status: pass
    human_judgment: false

duration: 45min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 04: Decision record knowledge marker and rejection-code slot Summary

**The decision capture now folds the lowest consistency marker seen while sourcing into `DecisionRecord.knowledgeMarker` (also for decisions that append nothing) and copies a rejection code from the processing context into `DecisionRecord.rejectionCode`.**

## Performance

- **Duration:** about 45 min, of which about 16 min was the full `./gradlew build`
- **Completed:** 2026-11-26T08:20:35Z
- **Tasks:** 1 (TDD, two commits)
- **Files modified:** 4

## Accomplishments

- `DecisionCaptureEngine.source` no longer discards the entry that carries the consistency marker: it folds it into the draft with the rule of `DefaultEventStoreTransaction.updateAppendPosition`, and still keeps it out of `sourcedEvents`.
- A rejected `RegisterStudent` now produces a record with `NothingAppended`, `appendCriteria == null`, `consistencyMarker == null` and a non-null `knowledgeMarker`; a committed one has `knowledgeMarker == consistencyMarker`.
- `DecisionCaptureKeys.REJECTION_CODE` is the key through which the hook of plan 03-16 will tell the capture the code of a returned `Rejected`; `DecisionDraft` reads it at finish.
- The `// UPSTREAM: UP-0001` and `UP-0002` markers, `appendEvents`, diagnosis and `AttemptCounter` are unchanged.

## TDD Gate Compliance

- **RED (`06cbdd5`)**: `DecisionRecordCoreTest` with six tests. Run with `./gradlew :command-service:test --tests '*DecisionRecordCoreTest*'`: 6 tests, 4 failed on the planned assertions (`knowledgeMarker shouldNotBe null` for the rejected and the committed registration, the two-source lowest-marker comparison, `rejectionCode shouldBe REJECTION_CODE`); the 2 "records none" tests passed because the scaffolding yields `null`, which is the intended behaviour for those cases. Semantic assessment: the target tests executed, compiled and failed on the planned assertion for the intended reason (the engine did not fill the new fields); no syntax, discovery or fixture fault. The RED commit also carries compile scaffolding (the two record fields, `DecisionCaptureKeys`, the engine passing `knowledgeMarker = null`), because a test cannot reach an assertion without the API it names. The plan is `type: execute` with one `tdd="true"` task, so `gsd_run check tdd-red-evidence` was not run; the evidence is the JUnit XML report of that run.
- **GREEN (`7339cb2`)**: engine change; the six tests pass, as do `DecisionCaptureTest` and `DecisionCaptureEngineTest`.
- **REFACTOR**: none needed.

## Task Commits

1. **Task 1: The record knows what the decision knew**
   - `06cbdd5` (test): failing `DecisionRecordCoreTest` plus compile scaffolding
   - `7339cb2` (feat): knowledge-marker fold and rejection-code read in the capture

**Plan metadata:** the SUMMARY commit that follows this file (docs).

## Files Created/Modified

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureKeys.kt` - the `REJECTION_CODE` processing-context key
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt` - `knowledgeMarker` and `rejectionCode`, `consistencyMarker` KDoc reworded
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt` - `noteSourcedUpTo` fold in `DecisionDraft`, key read at finish
- `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt` - six tests over the in-memory test application

## Decisions Made

- The fold keeps Axon's exact rule, including replacing an `ORIGIN` marker by the next one, so the knowledge marker and the append marker of one decision can never disagree.
- The key is read whenever the context holds it. The plan states only that the record carries the code when the context holds one; limiting it to `NothingAppended` is the writer's responsibility (plan 03-16 writes it only for a returned `Rejected`).

## Deviations from Plan

None - plan executed exactly as written. (The RED commit includes compile scaffolding so the test can fail on an assertion instead of on compilation; this is how the TDD cycle was applied, not a change of scope.)

## Issues Encountered

None. `./gradlew build` (unit, integration on Axon Server, Kover, detekt, Dokka, build-logic functional tests) passed in 15m 53s.

## Known Stubs

None.

## Threat Flags

None. T-03-34 (a record that misstates what a decision knew) is mitigated by the lowest-marker fold and the tests for one source call, two source calls and a decision that appended nothing; reconstruction from the journal on Axon Server remains with plan 03-18.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-07 (publisher) can persist `knowledgeMarker` and `rejectionCode` as the record core.
- Plan 03-16 only has to write `DecisionCaptureKeys.REJECTION_CODE` on the processing context of a command that returns `Rejected`.
- `DecisionRecord` gained a constructor parameter `knowledgeMarker` without a default; no other code constructed a record, but a later plan that does must pass it.

## Self-Check: PASSED

- Created files exist: `DecisionCaptureKeys.kt`, `DecisionRecordCoreTest.kt`.
- Commits `06cbdd5` and `7339cb2` are on the branch.
- Acceptance criteria: `knowledgeMarker` occurs 2 times in `DecisionRecord.kt` (needs 1+) and 3 times in `DecisionCaptureEngine.kt` (needs 2+); `UPSTREAM: UP-0001` occurs once, `UP-0002` once; `DecisionRecordCoreTest` reports `tests="6" skipped="0" failures="0"`; `DecisionCaptureTest` and `DecisionCaptureEngineTest` green; `mise x -- ./gradlew build` exits 0.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-26*
