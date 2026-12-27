---
created: 2026-12-25T15:37:49.241Z
title: Record the type of the original failure instead of CompletionException
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt (outcomeOf, causeChain)
  - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt:36
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
completed: 2026-12-27
status: completed
---

## Problem

When a command fails with something other than a DCB conflict, `outcomeOf` in `DecisionCaptureEngine.kt` takes the
failure type from the error that the unit of work hands it. An error that arrives through a composed
`CompletableFuture` stage is wrapped, so the diagnostics event `DecisionRecorded` stores `CompletionException` as its
`failureType`, and the record does not say what really failed. The KDoc of `failureType` promises the simple class name
of the failure. The result of the command is not affected.

The planner of quick task 261225-usm confirmed it with a unit probe on 2026-12-25. The defect is older than that task,
which only splits the failure type from the message and keeps the recorded values.

## Solution

Unwrap the wrapper before the type and the message are read, for example with Axon's `FutureUtils.unwrap`, which
`ConflictRetry.kt` already uses. Check first which wrappers reach this place and what happens with a wrapper that has no
cause. Prove it with a test in `DecisionCaptureEngineTest` in which the failure arrives through a composed stage.

The new values differ from those in events already stored, while the shape of the event stays the same. Decide with
ADR-0023 whether that needs a new event version. ADR-0020 owns the decision record.

## Outcome

Closed in quick task 261227-tjk on 2026-12-27.

- Every failure of the event store was recorded as `CompletionException`: sourcing, the append and the commit each reach
  `outcomeOf` inside that wrapper. A failure that the handler threw or returned directly was recorded correctly.
- `outcomeOf` now takes the type and the message from the first entry of the cause chain that is no
  `CompletionException`, so both name the original failure.
- A wrapper without a cause is recorded as itself. `FutureUtils.unwrap` does not cover it: it returns `null` for such a
  wrapper, so the attempt would have no record.
- `DecisionRecorded` stays version 1. `failureType` was documented as the simple class name of the failure from the
  start, so the fix makes new events match that meaning and does not change it (ADR-0023). A version 2 would need an
  upcaster, and an old event holds nothing from which the lost type could be restored. An old `CompletionException`
  means that the type of the failure was not recorded.
