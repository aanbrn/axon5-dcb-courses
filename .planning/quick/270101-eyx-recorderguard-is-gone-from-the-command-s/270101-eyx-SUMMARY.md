---
phase: quick-270101-eyx
plan: 01
subsystem: command-service
tags: [axon5, decision-capture, lifecycle, spring-boot, kotlin]

requires: []
provides:
  - The command service wiring without `RecorderGuard`; the capture decorator alone requires a `DecisionRecorder`
affects: [command-service wiring, move-conflictretryexecutor todo, upstream workaround todo]

actuals:
  tokens: 7766
  tasks: 1
  commits: 1
plan_head_before: 6dc935024555d4f0ddd54f19311fefad02eee6a8
plan_head_after: 56609104fd4ee3fca4397a0aa6b4068f6e3a828a

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/CONCERNS.md
    - .planning/codebase/CONVENTIONS.md
    - .claude/CLAUDE.md
    - .planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md
    - .planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md

key-decisions:
  - "`RecorderGuard` is removed and nothing takes its place: the command service builds its storage engine at start, and the capture decorator looks the `DecisionRecorder` up there"

requirements-completed: [DEMO-01]

coverage:
  - id: D1
    description: "The command service with its real slices and without a DecisionRecorder does not start, and the cause is a ComponentNotFoundException that names DecisionRecorder"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "DecisionCaptureTest#the command service does not start without a decision recorder, so capture is never silently off"
        status: pass
    human_judgment: false
  - id: D2
    description: "The Spring application without its recorder fails at start, and the chain of causes ends with EventStore, EventStorageEngine and the missing DecisionRecorder"
    requirement: DEMO-01
    verification:
      - kind: integration
        ref: "temporary componentTest trial EyxSpringTrial on 56609104, never committed"
        status: pass
    human_judgment: false
  - id: D3
    description: "An application that builds no storage engine at start now starts, and its first look-up of the command gateway, the event gateway or the event store fails with the same exception"
    requirement: DEMO-01
    verification:
      - kind: unit
        ref: "temporary unit trial EyxLookupTrial on 56609104, never committed"
        status: pass
    human_judgment: false
  - id: D4
    description: "Every other test of the command service passes unchanged"
    verification:
      - kind: unit
        ref: "./gradlew :command-service:test --rerun (199 tests)"
        status: pass
      - kind: integration
        ref: "./gradlew :command-service:componentTest --rerun (13 tests)"
        status: pass
      - kind: integration
        ref: "./gradlew :command-service:check, integrationTest (31 tests)"
        status: pass
    human_judgment: false
  - id: D5
    description: "No live text names the removed class, and every rule that used it as an example has a true example in the code"
    verification:
      - kind: other
        ref: "git grep -lF RecorderGuard -- . ':!.planning/quick' ':!.planning/phases' (exit 1, no output)"
        status: pass
      - kind: other
        ref: "scripts/lint.sh claude-md claude-md-citations"
        status: pass
    human_judgment: true
    rationale: "The grep proves that the old name is gone. Whether each replacement example is true takes reading the code."

duration: 40min
completed: 2027-01-01
status: complete
---

# Quick task 270101-eyx: remove RecorderGuard Summary

**`RecorderGuard` is gone from the command service, and the service still does not start without a `DecisionRecorder`,
because the capture decorator looks the recorder up when the storage engine is built.**

## Performance

- **Duration:** about 40 min, of which the shell tests of the lint took 21 min on a loaded machine
- **Started:** 2027-01-01T04:07:06Z
- **Completed:** 2027-01-01T04:46Z
- **Tasks:** 1
- **Files modified:** 8

## Accomplishments

- The class, its registration and its start handler are gone, and no other mechanism takes their place.
- The test of a missing recorder now starts the service with its real slices.
- The KDoc, the codebase map, the generated `.claude/CLAUDE.md` and two pending todos say what stops the start now and
  point at the right lines.

## The one case that changes

An application that builds no storage engine at start, such as a plain Axon configuration with nothing registered, now
starts without a recorder. Its first look-up of the command gateway, the event gateway or the event store then fails
with a `ComponentNotFoundException` that names the recorder, so no command can be sent.

The command service is not such an application: its slices, and in Spring the bean of every component, build the engine
at start.

## Trial 1: the Spring application without its recorder

A temporary `componentTest` class started `CommandServiceApplication` with `CommandServiceComponentTest.InMemoryStore`,
`--axon.axonserver.enabled=false` and `--server.port=0`, and removed the bean definition `decisionRecorderEnhancer`.
The start failed with this chain of causes:

1. `BeanCreationException`: bean `org.axonframework.messaging.commandhandling.gateway.CommandGateway`
2. `BeanCreationException`: bean `org.axonframework.messaging.commandhandling.CommandBus`
3. `BeanCreationException`: bean `org.axonframework.eventsourcing.eventstore.EventStore`
4. `BeanCreationException`: bean `org.axonframework.eventsourcing.eventstore.EventStorageEngine`
5. `ComponentNotFoundException`: No component found for type [interface
   io.github.aanbrn.courses.command.capture.DecisionRecorder].
6. `NoSuchBeanDefinitionException`: No qualifying bean of type
   'io.github.aanbrn.courses.command.capture.DecisionRecorder' available

It ends with the four causes that the plan names. Two beans stand before them in this run, where the plan says that one
more bean can. The order in which the start creates beans differs from run to run.

## Trial 2: a plain configuration with nothing registered

A temporary unit test built the configurer of the changed test without its slices, one fresh configuration for each
type. Every configuration started. Each of `CommandGateway`, `EventGateway`, `EventStore` and `CommandBus` then failed
at its first look-up and again at a second one, each time with this single cause:

1. `ComponentNotFoundException`: No component found for type [interface
   io.github.aanbrn.courses.command.capture.DecisionRecorder].

Both trial classes are deleted and were never committed.

## ADR-0029, question 5

The change adds no class, no field that holds state and no helper. It moves no code: the requirement for a recorder
stays with the look-up that the capture decorator already made.

## Task Commits

1. **Task 1: Remove the class and prove that the service still does not start without a recorder** - `56609104`
   (refactor)

The orchestrator commits this SUMMARY.

## Verification

| Command (through `mise x --`, Gradle with `--console=plain --no-watch-fs`) | Result | Ran on |
| --- | --- | --- |
| `./gradlew :command-service:check` | `BUILD SUCCESSFUL`; unit and component tests from the build cache, integration tests executed | the content of `56609104`, before the commit |
| `./gradlew architectureTest :koverVerify :checkCoverageTiers spotlessCheck checkUpstreamRecords` | `BUILD SUCCESSFUL`; the architecture suites from the build cache | the content of `56609104`, before the commit |
| `./gradlew :command-service:test --rerun :command-service:componentTest --rerun :command-service:check` (tracer gate) | `BUILD SUCCESSFUL`; 199 unit and 13 component tests executed, 0 failures | `56609104` |
| `git grep -lF RecorderGuard -- . ':!.planning/quick' ':!.planning/phases'` | exit 1, no output | `56609104` |
| `scripts/lint.sh claude-md claude-md-citations` | 2 steps passed | `56609104` |
| `scripts/qodana.sh` | exit 0, 0 problems, "analysing the committed HEAD 56609104" | `56609104` |
| `git diff --name-only origin/main... -- . ':!.planning/quick' ':!.planning/STATE.md'` | exactly the eight files of `files_modified` | `56609104` |
| `scripts/lint.sh shell-tests-and-isolation` | passed, 117 passed and 0 failed | `56609104` |
| `scripts/lint.sh --skip shell-tests-and-isolation` | 18 of 19 steps passed; `zizmor` failed and passed later (see below) | `56609104` |

## The `zizmor` lint step

`zizmor` could not run its online audit: `HTTP status client error (401 Unauthorized)` while listing the tags of
`gradle/actions`. The `GH_TOKEN` of the session is rejected (`gh api rate_limit` answers `Bad credentials`), and a
second run of the step failed the same way. The executor did not swap in another credential.

The orchestrator ran the step again on the merged lane with the keyring login (`env -u GH_TOKEN`), and it passed.

## Deviations from Plan

No auto-fixed issues. The patch, the twelve replacements and the generator gave exactly what the plan describes.

Additions that change no committed file:

- `checkUpstreamRecords` ran with the other root checks, because `UPSTREAM:` markers moved lines.
- The tracer gate forced the unit and component tests to execute.
- Trial 2 also looked up `CommandBus`, and repeated each look-up.

## Issues Encountered

- The rejected `GH_TOKEN` above.

## Known Stubs

None.

## User Setup Required

None.

---
*Quick task: 270101-eyx*
*Completed: 2027-01-01*

## Self-Check: PASSED

The eight modified files and this SUMMARY exist, and `56609104` is an ancestor of `HEAD`. The
`zizmor` lint step passed later, as recorded above.
