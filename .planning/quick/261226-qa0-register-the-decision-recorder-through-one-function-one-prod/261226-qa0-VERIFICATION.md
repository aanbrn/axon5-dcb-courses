---
phase: quick-261226-qa0
verified: 2026-12-26T13:00:53Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/quick/261226-qa0-register-the-decision-recorder-through-one-function-one-prod/261226-qa0-PLAN.md"
  - ".planning/quick/261226-qa0-register-the-decision-recorder-through-one-function-one-prod/261226-qa0-SUMMARY.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorderRegistration.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorderRegistrationTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt"
  - "backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt"
  - "backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt"
covered_digest: "v4:sha256:d14b4526251313dabc29cb6348c2f66466a67f2cc9fe71dd3583696a33cc569a"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261226-qa0: Register the decision recorder through one function. Verification Report

**Goal:** one production function in `command.capture` registers the decision recorder with its lifecycle, holds the
reasoning in its KDoc and is the only registration, called by `CommandServiceConfiguration` and by
`CommandServiceTestApplication`; behaviour unchanged; the todo closed.
**Verified:** on merged HEAD `66a2266636bcc42f8ba759b00f69bc66929b111d` (commits `90364314`, `dc3e1044`)
**Status:** passed
**Re-verification:** No, initial verification

Paths below are relative to `backend/command-service/src`, with `command/` for
`kotlin/io/github/aanbrn/courses/command/`.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `registerDecisionRecorder` in `command.capture` registers the component, closes an `AutoCloseable` recorder in `Phase.OUTBOUND_EVENT_CONNECTORS`, and its KDoc says why | VERIFIED | `main/command/capture/DecisionRecorderRegistration.kt:19-27`; KDoc `:9-18` gives both sides of the order and cites ADR-0020 |
| 2 | It is the only registration; the service, both kinds of factories, the fixture and the retry test call it and name neither definition nor phase | VERIFIED | Source grep over `backend`, `tooling`, `build-logic`: calls at `main/command/CommandServiceConfiguration.kt:49`, `testFixtures/.../CommandServiceTestApplication.kt:222` (all four factories go through `start`), `CommandServiceFixture.kt:42`, `test/command/retry/ConflictRetryTest.kt:239`, and the new test. `ofType(DecisionRecorder` occurs in the new file only; no `registerComponent(DecisionRecorder` is left |
| 3 | The recorder closes after the commands have stopped and before the connections stop, and a unit test fails when the handler is missing or its phase moves past either side | VERIFIED | The test passed in L. In a scratch clone each mutation failed it: no handler gave `commands, connections`; `INBOUND_COMMAND_CONNECTOR + 1` gave `recorder, commands, connections`; `EXTERNAL_CONNECTIONS - 1` gave `commands, connections, recorder` |
| 4 | The recorder is still registered as `DecisionRecorder` and is still mandatory | VERIFIED | `DecisionRecorderRegistration.kt:21`; `RecorderGuard` of the enhancer untouched; `an application without a decision recorder does not start, so capture is never silently off` of `DecisionCaptureTest` passed |
| 5 | The Spring application still publishes its records through `DecisionRecordPublisher` | VERIFIED | `CommandServiceConfiguration.kt:49`; componentTest 13/13 and integrationTest 31/31 passed with both suites unchanged since `9d7749f1` |
| 6 | Why the publisher looks the event store up late is written in `DecisionRecordPublisher` only | VERIFIED | The paragraph is gone from the bean KDoc; it stays in `DecisionRecordPublisher.kt` ("Lazy lookups" and `forConfiguration`) |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Status | Details |
|----------|--------|---------|
| `main/command/capture/DecisionRecorderRegistration.kt` | VERIFIED | Substantive, `internal fun ComponentRegistry.registerDecisionRecorder(`, used by four callers |
| `test/command/capture/DecisionRecorderRegistrationTest.kt` | VERIFIED | One test with the planned name; runs in the `test` suite and kills all three mutations |

### Key Link Verification

| From | To | Via | Status |
|------|----|-----|--------|
| `CommandServiceConfiguration` | the function | `registry.registerDecisionRecorder(DecisionRecordPublisher::forConfiguration)` | WIRED |
| `CommandServiceTestApplication.start` | the function | `registry.registerDecisionRecorder(recorderFactory)` | WIRED |
| the function | `DecisionRecorder` | `ComponentDefinition.ofType(DecisionRecorder::class.java)` | WIRED |

Data-flow trace (Level 4): not applicable, nothing renders data; the publication path is covered by truth 5.

### Behaviour change of the test registrations

Fixed recorder instances now get a shutdown handler. Every instance that a test passes is a
`CollectingDecisionRecorder` or a lambda, and neither is `AutoCloseable`, so nothing new is closed. The four public
factories keep their signatures.

### Commands run on HEAD 66a22666

| Command | Result |
|---------|--------|
| `mise x -- ./gradlew :command-service:test --rerun :command-service:componentTest --rerun :command-service:integrationTest --rerun :command-service:check checkTestFixtures :architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | exit 0, `BUILD SUCCESSFUL in 2m 40s`; `checkTestFixtures` of the other modules from cache |
| test results of that run | test 190, componentTest 13, integrationTest 31, `:architecture-rules` 87, `:code-rules` 46; 0 failures, 0 errors, 0 skipped |
| `./gradlew :command-service:test --tests '*DecisionRecorderRegistrationTest*'` in a scratch clone, three mutations | exit 1 each time, on the `shouldContainExactly` assertion; clone removed |
| `git diff --exit-code 9d7749f1 -- .../integrationTest .../componentTest docs/catalogues` | exit 0 |

`scripts/lint.sh` and Qodana belong to the orchestrator on the merged batch and were not run here.

Step 7c (probes): none declared.

### Requirements Coverage

| Requirement | Source plan | Status | Evidence |
|-------------|-------------|--------|----------|
| DEMO-01 (decision record captured at append time) | 261226-qa0 | SATISFIED | Already complete in phase 3; the refactoring keeps it (truths 4 and 5) |

### ADR-0029 review questions

All four are "yes" for `DecisionRecorderRegistration.kt`, its test, `CommandServiceConfiguration.kt`,
`CommandServiceTestApplication.kt`, `CommandServiceFixture.kt` and `ConflictRetryTest.kt`. No second copy of the
component definition or of the phase exists in code. The todo is in `.planning/todos/completed/` with
`status: completed` and gone from `pending/`.

### Anti-Patterns Found

No debt marker, stub or suppression in the new files.

| File | Line | Observation | Severity |
|------|------|-------------|----------|
| `main/command/capture/DecisionRecorderRegistration.kt` | 12 | "A recorder is registered only through this function" is true today, but no check fails on a new direct `registerComponent` of a recorder | Info |
| `main/command/capture/DecisionRecorderRegistration.kt` | 13-15 | The reason for the phase is also stated in `docs/adr/0020-decision-records-as-diagnostic-events.md:100-101`, the record that the KDoc cites. Deliberate: the goal places it in the KDoc | Info |

### Known follow-up places (not gaps)

Still stale on this HEAD, all named by the SUMMARY for the follow-up inside the batch: `.planning/codebase/ARCHITECTURE.md:58`,
`.claude/CLAUDE.md:264`, `.planning/codebase/CONCERNS.md:170` (`CommandServiceConfiguration.kt:68`, now line 57) and
`CONCERNS.md:179` (`ConflictRetryTest.kt:173,184`, now 174 and 185). For the orchestrator: `.planning/STATE.md:194` and
item G4 of the work plan note. No further place was found.

### Human Verification Required

None.

### Gaps Summary

No gaps. The goal is achieved on the merged HEAD.

---

_Verifier: Claude (gsd-verifier)_
