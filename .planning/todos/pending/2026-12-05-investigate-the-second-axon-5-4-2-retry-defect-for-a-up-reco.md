---
created: 2026-12-05T12:03:18.501Z
title: Investigate the second Axon 5.4.2 retry defect for a UP record
area: docs
severity: minor
files:
  - docs/upstream/0021-stacked-message-stream-lost-callback.md
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
  - .planning/debug/conflict-retry-test-hang.md
---

## Problem

While debugging the `ConflictRetryTest` hang (UP-0021, pull request #73), the debugger's probe of the old retry chain
(`RetryingCommandBus` with `AsyncRetryScheduler`, Axon Framework 5.4.2) showed a second, separate defect: when the
dispatcher that `AsyncRetryScheduler` calls for a retry throws instead of returning a failed message stream, the
scheduler never completes the retry's result, so the caller of `RetryingCommandBus` waits for good. AxonIQ/AxonFramework
#5322 and its 5.4.x backport #5330 fix the lost callback of UP-0021 and do not appear to cover this case. The project's
interim `ConflictRetryingCommandBus` already handles a thrown failure like a returned one, so the project is not
exposed while the workaround stands; the exposure comes back when the removal steps of UP-0021 restore
`RetryingCommandBus` with `AsyncRetryScheduler` (removal step 3 of UP-0021 mentions it). The probe
(`OldChainBehaviourProbeTest.kt`) lived in the session scratchpad and is not kept, so the case must be reproduced
again from the Axon sources.

## Solution

Do it together with the other upstream topics (planned for 2026-12-06), following the upstream post checklist:

1. Search first: open and closed issues and pull requests of AxonIQ/AxonFramework, discussions, and the release notes
   of 5.4.x and 5.5.0 for an existing report or fix of a thrown dispatcher failure in `AsyncRetryScheduler`.
2. Reproduce it minimally against Axon 5.4.2 (and against the 5.4.x branch if reachable) and record it as its own UP
   record per ADR-0013, linked from UP-0021.
3. Decide with the author whether to report it upstream; any draft goes through the independent review before the
   author sees it, and carries the ADR-0013 footer.
