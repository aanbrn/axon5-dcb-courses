---
phase: quick-261128-9ax
plan: 01
subsystem: command-service-retry
tags: [axon, dcb, retry, upstream, axon-server, experiment]
requires:
  - phase: 03-command-walking-skeleton
    provides: ConflictRetry, the concurrent integration tests, UP-0003 record
provides:
  - measured answer on the maintainers' dispatch-side RetryPolicy for axoniq-framework#811
  - UP-0003 record paragraph on the experiment
affects: [UP-0003, ADR-0024, reply to axoniq-framework#811]
status: complete
actuals:
  tokens: 7000
  tasks: 3
  commits: 1
plan_head_before: 3e46a104689b43d37c9048b6f06fd251757e2b65
plan_head_after: b4cb85104dd93a6217c20469de2ca792bdf6c89e
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified: [docs/upstream/0003-remote-conflict-classification.md]
key-decisions:
  - "Keep the handling-side decorator as the code of record; the experiment does not make the dispatch-side policy a drop-in replacement"
requirements-completed: [UPS-01, UPS-03, SUBS-07]
duration: 95min
completed: 2026-11-28
---

# Phase quick-261128-9ax Plan 01: Dispatch-side retry experiment for UP-0003 Summary

The maintainers' dispatch-side policy, a `RetryScheduler` component whose `RetryPolicy` matches the literal
`AppendEventsTransactionRejectedException` in the message of the `CommandExecutionException`, recognised and retried
every DCB conflict from Axon Server 2026.1.8 in the concurrent integration tests, with the same attempt behaviour as the
handling-side decorator. One existing test, `OverloadIntegrationTest`, failed in all five runs because the translated
overload carries the store's exception on its cause chain.

Recommendation line for the orchestrator: the result supports neither switching nor a verdict yet. The dispatch-side
policy works for retrying, so the decorator is no longer the only way to retry a conflict, but it fails the repository's
own overload expectation unchanged; keep the decorator and let the author decide the reply and any ADR-0024 follow-up.

## Answer

- Does the maintainers' dispatch-side policy recognise and retry a DCB conflict from Axon Server (Axon Framework and
  Axoniq Framework 5.4.2, Axon Server 2026.1.8)? Yes. In all 20 test runs of the dispatch arm that exercise the policy,
  every failure it saw had the literal in the top-level message (`literalInTop=true`), and the policy rescheduled every
  one of them that was under the bound. Reschedules equal the recorded attempts above 1 in every run.
- Does the race still end with exactly 10 `Subscribed`, 30 `course-full` and no exception? Yes. `SubscribeRaceIntegrationTest`
  passed in all five runs, with `exceptions=0`. The highest attempt was 7 in every run, against 8, 7, 7, 7, 7 in the
  baseline; the bound of 25 retries was never near.
- Do the bound and the overload behave as in the baseline? The bound, yes: at `maxRetries = 1` no command was dispatched
  more than twice (`maxAttempt=2`, attempt histogram `1=1 2=39` in all five runs, identical to the baseline). The
  overload, no: in the baseline the 38 or 37 exhausted callers received a typed `CommandOverloaded` with no store text,
  while in the dispatch arm all 38 exhausted callers received a `CommandOverloadedException` that keeps the store's
  exception on its cause chain, so `OverloadIntegrationTest` failed 5 of 5 on its "no store text" classification
  (`answers.overloaded=0`, `answers.unexpected=38`). The full-suite sweep otherwise passed: 27 of 28 tests.
- The baseline arm, at HEAD plus observation-only instrumentation, passed every test in all five runs (28 of 28 in the
  full-suite run).

## Setup

- Axon Framework 5.4.2 and Axoniq Framework 5.4.2, Axon Server image `docker.axoniq.io/axoniq/axonserver:2026.1.8-nonroot@sha256:90a477bc9c51d56b18778f16fe1ccd6d0f614e9ec7bcbf0a9b99b3fbad768577`
  (the catalog entry `image-axonserver`), JDK 25, Kotlin 2.4.21, Gradle 9.9.2.
- HEAD: `3e46a104689b43d37c9048b6f06fd251757e2b65` (`SCRATCH/head.txt`), which contains the fix 7941ef2 that made the
  baseline green.
- Isolation: uncommitted edits in the executor's own agent worktree, saved as patches outside the repository, reverted
  with `git restore -- backend/command-service` after each arm. A throwaway commit and a revert would put experiment
  code on the executor branch; a `git archive` copy would cost a cold build of every module for no isolation gain.
- Commands (every run with `--no-build-cache`, never `-Pcourses.axonserver.external`, so Testcontainers started the
  catalog image):
  - FULL: `mise x -- ./gradlew :command-service:integrationTest --rerun --no-build-cache --console=plain`
  - TARGETED: FULL plus `--tests io.github.aanbrn.courses.command.DecisionCaptureIntegrationTest --tests io.github.aanbrn.courses.command.SubscribeRaceIntegrationTest --tests io.github.aanbrn.courses.command.OverloadIntegrationTest`
- Runs per arm: run 1 FULL (28 tests, whole module), runs 2 to 5 TARGETED (4 tests).
- SCRATCH is `~/.cache/axon5-dcb-courses/up0003-dispatch-retry` (expanded: `/Users/afanasyev/.cache/axon5-dcb-courses/up0003-dispatch-retry`).
  It holds `head.txt`, `patches/`, `baseline/run-1..5`, `dispatch/run-1..5` (each with `console.txt`, `exit.txt`, `xml/`),
  one `evidence.tsv` per arm and `run.sh` and `extract.py`. The evidence of the interrupted earlier run (base 96ec9cd,
  red baseline) is kept under `earlier-96ec9cd/`.

## Experiment code

The variant changed two places, nothing else, besides the instrumentation shared by both arms.

The predicate, `ConflictRetry.kt`:

```kotlin
private fun isConflict(failure: Throwable): Boolean =
    failure is org.axonframework.messaging.commandhandling.CommandExecutionException &&
        failure.message?.contains("AppendEventsTransactionRejectedException") == true
```

The registration, `CommandServiceConfigurationEnhancer.kt`, replacing the `CommandBus` decorator at
`CONFLICT_RETRY_DECORATION_ORDER`:

```kotlin
registry.registerComponent(RetryScheduler::class.java) { config ->
    conflictRetryScheduler(config.getComponent(ConflictRetryExecutor::class.java).executor, retry)
}
```

Both users of `isConflict`, the `FilteringRetryPolicy` and `OverloadTranslatingRetryScheduler`, classify by text in this
arm. The executor, `ConflictRetryProperties` defaults (5 ms, 250 ms, 25 retries), `FullJitterRetryPolicy`,
`MaxAttemptsPolicy` and the overload translation are unchanged. Axon's `MessagingConfigurationDefaults` then wraps the
bus in `RetryingCommandBus` at `Int.MIN_VALUE + 1000`.

The instrumentation, identical in both arms, only observes. `ConflictRetryProbe` and `ProbingRetryPolicy`, appended to
`ConflictRetry.kt`, wrap the policy that `AsyncRetryScheduler` receives and record per call: the call count, the count
rescheduled, the calls per command message identifier, the shape of the failure (class names of the cause chain and four
flags: `literalInTop`, `fqnInTop`, `literalInCauses`, `literalInDescriptions`) and one sample per shape. The probe never
records `getServer()`, `toString()` of the remote exception or any client location. The three test classes publish
`records`, `commands`, `conflicts`, `failedRecords`, `maxAttempt`, `attemptHistogram` and the probe entries from an
`@AfterEach` through `TestReporter`; the race test also publishes `exceptions`, the overload test the `answers.*`
entries.

Kept patches in `SCRATCH/patches`: `instrumentation.patch` (used for the baseline), `dispatch-arm.patch` (instrumentation
plus the two variant changes plus the blank-entry fix below), `dispatch-arm-before-ifempty-fix.patch` (the first,
superseded dispatch attempt).

## The text the policy matched

Dispatch arm, from the conflict sample (the same text in all 20 test runs; no host name, user name or client id
occurred in any sample, so nothing needed redaction).

Top-level `CommandExecutionException` message, the text the policy matched:

```text
org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
```

Cause class: `io.axoniq.framework.axonserver.connector.api.command.AxonServerNonTransientRemoteCommandHandlingException`.
Its message:

```text
An exception was thrown by the remote message handling component: org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
```

Exception descriptions (`getExceptionDescriptions()`), three entries:

```text
org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
```

Error code: `AXONIQ-4005`. Shape: `CommandExecutionException > AxonServerNonTransientRemoteCommandHandlingException`.

Where the literal occurs: all four places. `literalInTop=true`, `fqnInTop=true`, `literalInCauses=true`,
`literalInDescriptions=true`, in 20 of 20 runs. The text is fixed: it holds no criteria, tags, markers or identifiers
and was byte-identical in every sample.

Baseline, the typed exception the handling-side policy sees (sample format `<class>: <message>`, cause chain joined by `||`):

```text
org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met. || io.grpc.StatusRuntimeException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
```

So the message of the typed exception is `CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.`,
and its shape is `AppendEventsTransactionRejectedException > StatusRuntimeException`, all four flags false (the hint from the
earlier run is confirmed). The typed message does not contain the class name, but the message the dispatcher receives
does, with the fully qualified name in front. Inference, not measured: the handler fails with a wrapper whose message is
the text of its cause (for example a `CompletionException`), which matches the three description entries (the first
carries the class name, the other two do not) and Spike 001's observation of a `CompletionException` around the
rejection. The match therefore depends on the wrapping and wording on the handling side, not only on the type.

## Results

Columns: status, time in seconds, records, commands, conflicts, maxAttempt, attemptHistogram (`attempts=commands`),
probe calls / reschedules, failuresPerCommand (`failures=commands`). `DC-c` is "a committed attempt records what it saw ...",
`DC-x` is "concurrent creations of one name conflict, are retried and end with exactly one course", `Race` is the
40-way race, `Overload` is the race at `maxRetries = 1`.

### Baseline (handling-side decorator)

| Run | Test | Status | Time | Rec | Cmd | Confl | Max | attemptHistogram | Calls/Resch | failuresPerCommand |
|-----|------|--------|------|-----|-----|-------|-----|------------------|-------------|--------------------|
| 1 | DC-c | PASSED | 0.083 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 1 | DC-x | PASSED | 0.137 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 1 | Race | PASSED | 1.795 | 260 | 40 | 219 | 8 | 1=1 2=1 3=1 4=2 5=2 6=2 7=25 8=6 | 219/219 | 1=1 2=1 3=2 4=2 5=2 6=25 7=6 |
| 1 | Overload | PASSED | 0.796 | 80 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |
| 2 | DC-c | PASSED | 0.113 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 2 | DC-x | PASSED | 0.759 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 2 | Race | PASSED | 1.594 | 243 | 40 | 202 | 7 | 1=1 2=1 3=2 4=2 5=2 6=9 7=23 | 202/202 | 1=1 2=2 3=2 4=2 5=9 6=23 |
| 2 | Overload | PASSED | 1.631 | 80 | 40 | 76 | 2 | 1=1 2=39 | 76/39 | 1=2 2=37 |
| 3 | DC-c | PASSED | 0.093 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 3 | DC-x | PASSED | 0.674 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 3 | Race | PASSED | 1.438 | 236 | 40 | 195 | 7 | 1=1 2=1 3=2 4=2 5=3 6=14 7=17 | 195/195 | 1=1 2=2 3=2 4=3 5=14 6=17 |
| 3 | Overload | PASSED | 1.318 | 80 | 40 | 76 | 2 | 1=1 2=39 | 76/39 | 1=2 2=37 |
| 4 | DC-c | PASSED | 0.094 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 4 | DC-x | PASSED | 0.706 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 4 | Race | PASSED | 1.510 | 231 | 40 | 190 | 7 | 1=1 2=1 3=2 4=2 5=2 6=21 7=11 | 190/190 | 1=1 2=2 3=2 4=2 5=21 6=11 |
| 4 | Overload | PASSED | 1.273 | 80 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |
| 5 | DC-c | PASSED | 0.101 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 5 | DC-x | PASSED | 0.725 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 5 | Race | PASSED | 1.474 | 226 | 40 | 185 | 7 | 1=1 2=1 3=2 4=2 5=3 6=24 7=7 | 185/185 | 1=1 2=2 3=2 4=3 5=24 6=7 |
| 5 | Overload | PASSED | 1.234 | 80 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |

### Dispatch (text-matching `RetryScheduler` component)

| Run | Test | Status | Time | Rec | Cmd | Confl | Max | attemptHistogram | Calls/Resch | failuresPerCommand |
|-----|------|--------|------|-----|-----|-------|-----|------------------|-------------|--------------------|
| 1 | DC-c | PASSED | 0.106 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 1 | DC-x | PASSED | 0.148 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 1 | Race | PASSED | 1.145 | 218 | 40 | 177 | 7 | 1=1 2=1 3=2 4=3 5=3 6=29 7=1 | 177/177 | 1=1 2=2 3=3 4=3 5=29 6=1 |
| 1 | Overload | FAILED | 0.761 | 79 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |
| 2 | DC-c | PASSED | 0.125 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 2 | DC-x | PASSED | 0.744 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 2 | Race | PASSED | 1.430 | 225 | 40 | 184 | 7 | 1=1 2=1 3=2 4=2 5=2 6=27 7=5 | 184/184 | 1=1 2=2 3=2 4=2 5=27 6=5 |
| 2 | Overload | FAILED | 1.108 | 79 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |
| 3 | DC-c | PASSED | 0.110 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 3 | DC-x | PASSED | 0.649 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 3 | Race | PASSED | 1.430 | 220 | 40 | 179 | 7 | 1=1 2=1 3=2 4=2 5=4 6=28 7=2 | 179/179 | 1=1 2=2 3=2 4=4 5=28 6=2 |
| 3 | Overload | FAILED | 1.217 | 79 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |
| 4 | DC-c | PASSED | 0.110 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 4 | DC-x | PASSED | 0.709 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 4 | Race | PASSED | 1.408 | 240 | 40 | 199 | 7 | 1=1 2=1 3=1 4=2 5=2 6=16 7=17 | 199/199 | 1=1 2=1 3=2 4=2 5=16 6=17 |
| 4 | Overload | FAILED | 1.177 | 79 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |
| 5 | DC-c | PASSED | 0.113 | 23 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 5 | DC-x | PASSED | 0.707 | 24 | 12 | 11 | 2 | 1=1 2=11 | 11/11 | 1=11 |
| 5 | Race | PASSED | 1.363 | 228 | 40 | 187 | 7 | 1=1 2=1 3=2 4=2 5=2 6=24 7=8 | 187/187 | 1=1 2=2 3=2 4=2 5=24 6=8 |
| 5 | Overload | FAILED | 1.140 | 79 | 40 | 77 | 2 | 1=1 2=39 | 77/39 | 1=1 2=38 |

The records of the dispatch Overload rows are 79, one fewer than the baseline's 80, because the test aborts at its
first assertion and never runs its final `storedSubscriptions` read, which accounts for the one extra record of every
other row (the race rows are conflicts + 40 commits + 1).

### Attempt distribution of the race, runs 1 to 5 summed (200 commands per arm)

| Highest attempt | Baseline | Dispatch |
|-----------------|----------|----------|
| 1 | 5 | 5 |
| 2 | 5 | 5 |
| 3 | 9 | 9 |
| 4 | 10 | 11 |
| 5 | 12 | 13 |
| 6 | 70 | 124 |
| 7 | 83 | 33 |
| 8 | 6 | 0 |

Highest attempt per run: baseline 8, 7, 7, 7, 7; dispatch 7, 7, 7, 7, 7. Conflicts per run: baseline 219, 202, 195, 190,
185; dispatch 177, 184, 179, 199, 187. Mean race time: baseline 1.562 s, dispatch 1.355 s. Five runs are too few to read
the shift of the tail as a property of the placement; the runs of one arm vary as much as the arms differ.

### Consistency checks

- Baseline and dispatch, race, every run: the reschedules equal the sum of `(attempt - 1) x commands` of the attempt
  histogram (219, 202, 195, 190, 185 and 177, 184, 179, 199, 187), and they equal the conflicts. `failuresPerCommand`
  agrees with `attemptHistogram` in every run (a command with k failures has highest attempt k + 1). So the command
  message identifier, and with it the attempt numbering, survives a re-dispatch through Axon Server in the dispatch arm,
  as in the baseline.
- Overload, both arms, every run: reschedules 39 = sum of `(attempt - 1) x commands`; calls 76 or 77 = reschedules plus
  the commands whose second failure ended the retries (37 or 38).

### Full-suite sweep (run 1, 28 tests)

| Class | Tests | Baseline | Dispatch |
|-------|-------|----------|----------|
| AxonServerSerializationIntegrationTest | 4 | all passed | all passed |
| CommandServiceIntegrationTest | 3 | all passed | all passed |
| ConditionalAppendIntegrationTest | 2 | all passed | all passed |
| DecisionCaptureIntegrationTest | 2 | all passed | all passed |
| DecisionRecordIntegrationTest | 5 | all passed | all passed |
| IdempotencyIntegrationTest | 5 | all passed | all passed |
| NarrowBoundariesIntegrationTest | 2 | all passed | all passed |
| OverloadIntegrationTest | 1 | passed | FAILED |
| RegisterStudentIntegrationTest | 3 | all passed | all passed |
| SubscribeRaceIntegrationTest | 1 | passed | passed |

## Bound and overload

The overload race at `maxRetries = 1`, 40 contenders for 10 seats, bound of two dispatches per command.

| Run | Arm | subscribed | full | overloaded | unexpected | overloadAttempts | highest recorded attempt |
|-----|-----|------------|------|------------|------------|------------------|--------------------------|
| 1 | baseline | 2 | 0 | 38 | 0 | 2 | 2 |
| 2 | baseline | 3 | 0 | 37 | 0 | 2 | 2 |
| 3 | baseline | 3 | 0 | 37 | 0 | 2 | 2 |
| 4 | baseline | 2 | 0 | 38 | 0 | 2 | 2 |
| 5 | baseline | 2 | 0 | 38 | 0 | 2 | 2 |
| 1 to 5 | dispatch | 2 | 0 | 0 | 38 | none | 2 |

The bound holds in both arms: the highest recorded attempt is 2, no command is dispatched a third time, and every
command ends with one or two attempts (`1=1 2=39`).

What an exhausted caller receives in the dispatch arm (`answers.unexpectedSample`, identical in all five runs):
`java.util.concurrent.ExecutionException` wrapping `io.github.aanbrn.courses.command.retry.CommandOverloadedException`
with the message `The command was dispatched 2 times and kept conflicting with concurrent decisions.`, whose cause is the
`CommandExecutionException` with the store's text, whose cause is the
`AxonServerNonTransientRemoteCommandHandlingException`:

```text
org.axonframework.messaging.commandhandling.CommandExecutionException: org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
```

So the store's text does reach the caller, through the cause of the translated overload. The failure is the test's own
classification: it counts an answer as an overload only when the chain holds no store text, and the dispatch arm cannot
satisfy that, because the translation runs on the dispatching side where the remote exception is the cause that
`OverloadTranslatingRetryScheduler` wraps. In the baseline the translation runs on the handling side and the cause does
not cross the wire. The assertion `attempts shouldBe 2` was not reached, so the attempts of the details were not read;
the message names 2 dispatches. I did not change the variant or the test to make it pass.

## Pitfalls

1. The remote failure is a non-transient type: the cause is `AxonServerNonTransientRemoteCommandHandlingException`,
   which extends `RemoteNonTransientHandlingException` and `AxonNonTransientException` (the cause class in every
   sample). A policy that refuses non-transient failures by looking down the cause chain would never retry it. The
   experiment's policy checks only the top-level type and text, so it was not affected. Not run: a policy with such a check.
2. The match depends on the wording and wrapping of the handler-side exception. The typed exception's own message
   (`CANCELLED: ...ConsistencyConditionException: Consistency condition is not met.`) does not contain the class name;
   the top-level message of the dispatched failure does (with the fully qualified name), apparently because the handler's
   top exception is a wrapper whose message is its cause's text (inference, see above). The literal is also in the cause
   message and in all three descriptions, so a match on any of those places would have worked in these runs; the
   contingency arm that matches the chain was not needed and was skipped. Nothing was run with a handler that wraps
   differently.
3. Overload translation on the dispatching side keeps the store's exception on the cause chain, and `OverloadIntegrationTest`
   fails on it (5 of 5). A caller that reads only the `CommandOverloaded` details is unaffected; a test or a log that
   expects no store text is.
4. The command identifier and the attempt numbering survive: `failuresPerCommand` agrees with `attemptHistogram`, and the
   reschedules equal the attempts above 1.
5. Latency: no extra latency per retry showed in the race (mean 1.355 s dispatch against 1.562 s baseline), so none is
   claimed; the retry delays of 5 to 250 ms with full jitter are the same in both arms.
6. Placement: Axon's default decoration puts `RetryingCommandBus` at `Int.MIN_VALUE + 1000`, outside the intercepting
   and the distributed command bus, so a retry traverses the interceptor chain and the wire again. The sweep tests of
   idempotency, decision records and the capture engine passed with that placement. This is from the Axon source read at
   planning time and the passing sweep, not a separate measurement.
7. The sweep (run 1) shows no other test behaving differently; the only failing test of the arm is `OverloadIntegrationTest`.

## Quotable facts

1. Versions: Axon Framework 5.4.2 and Axoniq Framework 5.4.2 (`axon-server-connector`), Axon Server 2026.1.8
   (DCB context, image `2026.1.8-nonroot`), JDK 25, Kotlin 2.4.21, one Axon Server container per test JVM.
2. Setup: a command handler per decision, 12 contenders for one course name, 40 contenders for 10 seats, and the same
   40 contenders at a bound of one retry, run against the real Axon Server in Testcontainers, five runs per arm.
3. The policy as configured: a `RetryScheduler` component registered through `registry.registerComponent`, wrapping an
   `AsyncRetryScheduler` over `MaxAttemptsPolicy(FilteringRetryPolicy(FullJitterRetryPolicy(5 ms, 250 ms), isConflict), 25)`,
   where `isConflict` is `failure is CommandExecutionException && failure.message?.contains("AppendEventsTransactionRejectedException") == true`.
   Axon added `RetryingCommandBus` at `Int.MIN_VALUE + 1000`.
4. The verbatim text the policy saw as the message of the `CommandExecutionException`:
   `org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.`
   The cause is `AxonServerNonTransientRemoteCommandHandlingException`, error code `AXONIQ-4005`, with three exception
   descriptions, the first of which starts with the fully qualified class name. The text was identical in every sample.
5. The literal occurred in the top-level message, the cause message and the descriptions in 20 of 20 test runs.
6. On the handling side the typed exception's message is `CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.`,
   without the class name, over a `StatusRuntimeException` cause.
7. With the dispatch-side policy, the 40-way race ended with exactly 10 `Subscribed`, 30 `course-full` and no exception in
   5 of 5 runs; the highest attempt was 7 in every run (baseline 8, 7, 7, 7, 7); conflicts per run were 177, 184, 179,
   199 and 187 (baseline 219, 202, 195, 190, 185).
8. The 12-way creation test passed in 5 of 5 runs in both arms with 11 conflicts, 11 retries and a highest attempt of 2.
9. At a bound of one retry no command was dispatched more than twice in either arm (attempt histogram `1=1 2=39`).
10. With the dispatch-side policy an exhausted caller receives a `CommandOverloadedException` (a `CommandExecutionException`
    with `CommandOverloaded` details) whose cause chain contains the remote exception with the store's text; the test
    that expects no store text anywhere in the chain failed 5 of 5.
11. The command identifier survived a re-dispatch: the failures per command agree with the highest attempt per command,
    and reschedules equal the attempts above 1, in every run.
12. The full-suite run passed 27 of 28 tests with the dispatch-side policy; the failing one is the overload test above.
13. Not measured: a handler that wraps the conflict differently, a policy that refuses non-transient failures, and
    Axon Server versions other than 2026.1.8.

## Follow-ups for the author

- ADR-0024, Context: "A conflict from Axon Server is only retryable on the handling side" no longer matches the
  evidence. A dispatch-side policy that matches the message text does retry it on 5.4.2 and 2026.1.8, with the same
  attempt behaviour. The claim holds only for a retry by type, and for the typed overload without the store text on the
  cause chain. Also check any ADR sentence that says the dispatch-side policy cannot classify the conflict: it can, by
  text. The ADR is not edited.
- The UP-0003 removal criteria remain valid: the text match works on 5.4.2 but depends on the wording and wrapping of
  the handler's exception, so it still does not meet "without matching message text". The record states the experiment.
- Decide whether the reply to axoniq-framework#811 should acknowledge that the maintainers' suggestion works for retrying,
  and name the two remaining differences (the store's text on the overload's cause chain, and the dependence on wording).
  Nothing was posted.
- If the dispatch placement is ever adopted, the overload translation would need to drop the cause or the test would
  need to accept the store text on the cause; that is a design decision for ADR-0024.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Blank `TestReporter` entry in the instrumentation**
- **Found during:** Task 2, first dispatch attempt
- **Issue:** the overload test published `answers.overloadAttempts` as an empty string when no answer was an overload;
  JUnit rejects blank values, so the test failed with `PreconditionViolationException` before its assertions. This is an
  instrumentation authoring error, not a result of the variant.
- **Fix:** `.ifEmpty { "none" }` on that entry, and the same for every probe entry. Observation-only, no behaviour change.
  All five dispatch runs were repeated from run 1; the figures above are from the repeated runs. The baseline ran with
  the earlier instrumentation, whose entries were never blank (every baseline test passed), so the arms are
  equivalent. The files of the first dispatch attempt were overwritten by the repeated runs before they could be moved
  aside; its numbers matched the repeated runs (`answers.unexpected=38`, 77 conflicts), and its patch is kept.
- **Files modified:** worktree only, never committed
- **Commit:** none

**2. [Resume] Earlier evidence kept**
- The resume instruction asked to keep the earlier evidence, so SCRATCH was not deleted as the plan's step 1 says; it was
  moved to `SCRATCH/earlier-96ec9cd/` and the new runs went into new `baseline/` and `dispatch/` directories.
  `run.sh` was repointed to this worktree.

**3. [Process] SUMMARY not committed, commit ledger not persisted**
- The task constraints say the orchestrator commits the SUMMARY, so only the UP-0003 record was committed, and the
  SUMMARY stays untracked in the worktree. The plan-commit ledger of protocol 0c could not be written because the
  sandbox refuses writes to the worktree's git directory; `plan_head_before` is the base verified at start, and
  `commits: 1` was measured with `git rev-list --count 3e46a10..HEAD`.

## Auth gates

None.

## Known Stubs

None.

## Threat Flags

None.

## Hygiene

- The experiment code was never staged or committed: Tasks 1 and 2 each ended with `git restore -- backend/command-service`
  and an empty `git status --porcelain`.
- Final checks on the executor branch (outputs in the final report of the run): `git status --porcelain` shows only this
  SUMMARY as untracked; `git diff --name-only 3e46a10...HEAD` lists only `docs/upstream/0003-remote-conflict-classification.md`;
  the three-dot diff against `gsd/phase-03-command-walking-skeleton` (which resolves to the base 3e46a10) with the record
  and the quick directory excluded exits 0.
- SCRATCH is kept outside the repository, at `/Users/afanasyev/.cache/axon5-dcb-courses/up0003-dispatch-retry`. Nothing was
  posted to GitHub.
- The record commit is `b4cb85104dd93a6217c20469de2ca792bdf6c89e`.
- Lint: Vale, typos, editorconfig-checker, REUSE, Spotless and `checkUpstreamRecords` passed on the record before the commit.
