---
phase: quick-261226-qa0
plan: 01
subsystem: command-service
tags: [axon5, component-registry, shutdown-phase, decision-recorder, adr-0029]

requires: []
provides:
  - "registerDecisionRecorder in command.capture, the only registration of a DecisionRecorder in the backend"
  - "A unit test that pins the order in which commands, recorder and connections stop"
affects: [command-service, decision capture, batch follow-up of 261226-q9y]

actuals:
  tokens: 5400
  tasks: 2
  commits: 2
commits: 2
plan_head_before: 4d4aae54735e85b40d402af0f74d6a9779465fe4
plan_head_after: dc3e10444a6ac505f33e4ecbc10f12bbc9ceef9a

tech-stack:
  added: []
  patterns:
    - "A component with a lifecycle is registered by one extension function of ComponentRegistry in the package that owns it, which the service and its tests call"

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorderRegistration.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorderRegistrationTest.kt
    - .planning/todos/completed/2026-12-20-register-the-decision-recorder-through-one-function.md
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt

key-decisions:
  - "Followed the plan: one commit per task, so the RED state of Task 1 is recorded as evidence and not as a commit of its own"

requirements-completed: [DEMO-01]

coverage:
  - id: D1
    description: "A recorder registered through registerDecisionRecorder closes after the commands have stopped and before the connections stop"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorderRegistrationTest.kt#a recorder closes after the commands have stopped and before the connections stop"
        status: pass
    human_judgment: false
  - id: D2
    description: "The Spring application still publishes its decision records through DecisionRecordPublisher"
    requirement: DEMO-01
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew :command-service:check (componentTest 13 tests, integrationTest 31 tests, both suites unchanged)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The function is the only registration of a recorder in the backend: the service, the test application, the fixture and the retry test call it"
    verification:
      - kind: other
        ref: "grep -rlE 'registerComponent\\(DecisionRecorder|ofType\\(DecisionRecorder' --include='*.kt' backend names DecisionRecorderRegistration.kt only"
        status: pass
    human_judgment: false
  - id: D4
    description: "An application without a recorder still does not start"
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt#an application without a decision recorder does not start, so capture is never silently off"
        status: pass
    human_judgment: false

duration: 19min
completed: 2026-12-26
status: complete
---

# Quick task 261226-qa0: Register the decision recorder through one function Summary

**The service and its tests now register the decision recorder through one function, `registerDecisionRecorder` in
`command.capture`, which owns the shutdown phase, and a unit test pins that phase.**

## Performance

- **Duration:** 19 min
- **Started:** 2026-12-26T12:30:13Z
- **Completed:** 2026-12-26T12:48:55Z
- **Tasks:** 2 of 2
- **Files:** 7 (2 new, 4 modified, 1 todo moved)

## Accomplishments

- The component definition, the phase `OUTBOUND_EVENT_CONNECTORS` and the reason for it are written once.
- Five registrations became calls. The four public factories of the test application keep their signatures.
- A test now fails when the shutdown handler is missing or its phase moves past either side. No test did before.
- The KDoc of the bean no longer copies why the publisher looks the event store up late.
  `DecisionRecordPublisher` says it.
- The todo is in `.planning/todos/completed/`.

## Task Commits

1. **Task 1: The service registers its recorder through one function** - `90364314` (refactor)
2. **Task 2: The tests register their recorders through the same function, todo closed** - `dc3e1044` (refactor)

SUMMARY.md, STATE.md and PLAN.md are not committed, as the dispatch says.

## TDD Gate Compliance (Task 1)

The plan is `type: execute` and asks for one commit per task, so there is no separate `test(...)` commit.

- **RED:** the test ran against the function without a shutdown handler and failed on its `shouldContainExactly`
  assertion: expected `commands, recorder, connections`, got `commands, connections`.
  `check tdd-red-evidence` returned `RED_EVIDENCE_OK` (`target_test_failed`). The evidence is in
  `.gsd/tdd-evidence/261226-qa0/`, which is ignored and goes away with the worktree.
- **Semantic assessment:** the target test executed and failed for the planned reason, with no load, compile or
  fixture fault.
- **GREEN:** with the handler the test passed.
- **Mutations, not committed:** `Phase.INBOUND_COMMAND_CONNECTOR + 1` gave `recorder, commands, connections` and
  `Phase.EXTERNAL_CONNECTIONS - 1` gave `commands, connections, recorder`. The test failed both times. The file was
  restored before formatting and the checks.
- **Tracer gate:** auto mode off, `end-of-phase`, automated verify only. The verification was run again on `90364314`
  and passed, so the run went on to Task 2.

## Verification

| Command | Result | Commit |
|---------|--------|--------|
| `mise x -- ./gradlew :command-service:test --tests '*DecisionRecorderRegistrationTest*' --console=plain` | RED: 1 test, 1 failed; with the handler `BUILD SUCCESSFUL in 17s` | content of `90364314` |
| `mise x -- ./gradlew spotlessApply --console=plain` | `BUILD SUCCESSFUL` (before each commit) | `90364314`, `dc3e1044` |
| `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers checkTestFixtures spotlessCheck --console=plain` | `BUILD SUCCESSFUL in 2m 16s`; test 190, componentTest 13, integrationTest 31, no failure, none skipped | content of `90364314` |
| the same command | `BUILD SUCCESSFUL in 3m 9s`; test 190, componentTest 13, integrationTest 31, no failure, none skipped | content of `dc3e1044` |
| `mise x -- ./gradlew :command-service:componentTest --console=plain` | `BUILD SUCCESSFUL in 3s` (up to date after the run above) | content of `90364314` |
| `test "$(grep -cE 'Phase\|ComponentDefinition' .../CommandServiceConfiguration.kt)" -eq 0` | count 0 | `90364314` |
| `test "$(grep -rlE 'registerComponent\(DecisionRecorder\|ofType\(DecisionRecorder' --include='*.kt' backend)" = .../DecisionRecorderRegistration.kt` | exit 0, one file | content of `dc3e1044` |
| `mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureTest*' --tests '*DecisionRecordPublisherTest*' --tests '*ConflictRetryTest*' --tests '*SubscribeStudentTest*' --console=plain` | `BUILD SUCCESSFUL in 20s` | content of `dc3e1044` |
| `git diff --exit-code 9d7749f1 -- backend/command-service/src/integrationTest backend/command-service/src/componentTest docs/catalogues` | exit 0 | content of `dc3e1044` |
| `test -f .planning/todos/completed/... && test ! -e .planning/todos/pending/...` | exit 0 | content of `dc3e1044` |
| `mise x -- scripts/lint.sh` | exit 0; `18 steps, 18 passed, 0 failed, 0 skipped, 0 partial` | `dc3e1044` |

Qodana was not run: the orchestrator runs it once on the merged branch of the batch.

The review questions of ADR-0029 were answered for every changed file, with the answers of the plan's `<ownership>`
section. All are yes.

## Decisions Made

None beyond the plan.

## Deviations from Plan

No change of code or scope. Three differences to note:

1. **Commit trailer.** The batch brief asks for `Co-Authored-By: Claude Opus 5.6`. The attribution of this session
   names Claude Sonnet 5.6, which is the model that wrote the commits, so both commits carry the Sonnet 5.6 line.
2. **One follow-up line number.** The plan says `CONCERNS.md:170` moves to `:56`. On `dc3e1044` the
   `coursesJsonModule` bean is on line 57.
3. **Added check.** The two wrong-phase mutations above were run again, to prove the must-have truth on the final code.

**Total deviations:** 0 auto-fixed.

## Issues Encountered

None. Two long commands (the second full check and the lint) were moved to the background by the shell tool and ended
with exit 0.

## Follow-up places

Not edited here, because item 261226-qa1 edits the map and `.claude/CLAUDE.md`. Line numbers checked on `dc3e1044`.

- `.planning/codebase/ARCHITECTURE.md:58`: the row of `CommandServiceConfiguration` says the publisher is closed at
  `Phase.OUTBOUND_EVENT_CONNECTORS`. The phase now belongs to `registerDecisionRecorder` in
  `capture/DecisionRecorderRegistration.kt`, so the row names the function. Its copy `.claude/CLAUDE.md:264` follows by
  `generate-claude-md`.
- `.planning/codebase/CONCERNS.md:170`: `CommandServiceConfiguration.kt:68` becomes `:57`.
- `.planning/codebase/CONCERNS.md:179`: `ConflictRetryTest.kt:173,184` becomes `:174,185`.

For the orchestrator:

- `.planning/STATE.md:194`: the pending-todo line of the closed todo.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md:493-494`: item G4.

## Known Stubs

None.

## User Setup Required

None.

## Self-Check: PASSED

- FOUND: `DecisionRecorderRegistration.kt`, `DecisionRecorderRegistrationTest.kt`, the completed todo.
- FOUND: commits `90364314` and `dc3e1044`, both ancestors of HEAD.
