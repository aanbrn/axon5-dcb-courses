---
created: 2026-12-05T12:03:18.501Z
title: Investigate the second Axon 5.4.2 retry defect for a UP record
area: docs
severity: minor
files:
  - docs/upstream/0021-stacked-message-stream-lost-callback.md
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
  - .planning/debug/conflict-retry-test-hang.md
  - docs/upstream/0026-retry-dispatcher-throw-never-completes.md
completed: 2026-12-06
status: completed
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

## Findings (2026-12-06)

Quick task 261206-l4k ran the three steps above. Nothing was published, commented on, reacted to or opened upstream.

- Search (read-only calls, 2026-12-06): issues and pull requests of every state of AxonIQ/AxonFramework for
  `AsyncRetryScheduler`, `RetryingCommandBus`, `RetryScheduler`, `scheduleRetry`, `DelayedMessageStream`, `RetryTask`
  and several retry and hang phrases, the discussions, the Axoniq forum, the notes of every 5.x release, the milestones
  "Release 5.4.3" and "Release 5.5.0", the commit history of `AsyncRetryScheduler.java` and `RetryingCommandBus.java` on
  `axon-5.4.x` and `main`, and the 28 open pull requests. Result: no report and no fix of a thrown dispatcher failure
  in `AsyncRetryScheduler`. The only open pull request that touches the retry packages is #5305, which deprecates a
  constant of `RetryingCommandBus`. Queries and hit counts are in the Prior reports section of
  [UP-0026](../../../docs/upstream/0026-retry-dispatcher-throw-never-completes.md).
- Reproduction (a throwaway JUnit fixture outside the checkout, not committed): a retry whose dispatcher throws never
  completes its result, while a dispatcher that returns `MessageStream.failed(...)` completes, and `RetryingCommandBus`
  over a delegate that fails first and throws on the retry never completes. Result per version: 5.4.2 reproduced, 5.4.1
  reproduced (the version this project runs), 5.4.3-SNAPSHOT reproduced (built from the `axon-5.4.x` head, which
  contains #5330) and 5.5.0-SNAPSHOT reproduced (built from `main`). The `run()` body of `AsyncRetryScheduler` is the
  same on all of them.
- Record and marker: UP-0026 is `open` with `workaround: true`, and one `UPSTREAM: UP-0026` marker sits above `attempt`
  in `ConflictRetry.kt`, where `FutureUtils.runFailing` turns a thrown dispatch into a failed attempt. The UP-0021
  markers are unchanged.
- UP-0021 and UP-0026 link each other: removal step 3 and the removal criteria of UP-0021 now say that the decorator
  goes only once the new Axon release also meets the removal criteria of UP-0026. That is a planner decision and the
  author may change it.
- The draft of the bug report is in UP-0026, follows the headings of the live `3_bug_report.md` and is not published.
  The independent fresh-agent review that ADR-0013 prescribes ran on 2026-12-06 with the verdict "needs changes". Quick
  task 261206-mwp applied every item (S1 to S3, N1 to N6, O1, O2) to the draft and to the analysis of the record, with
  the behaviour claims re-run on 5.4.2 and #4697 added to the Prior reports section as related, not as a report of this
  defect.
- Author decisions of 2026-12-06: the issue will be published; the draft ends, just before the footer, with the line
  `Happy to send a fix PR with a regression test once this is confirmed.`; the throw of `RetryingCommandBus.dispatch`
  on the first dispatch is mentioned in one sentence as an observation. The record says that the author decided to
  report and that the draft is not yet published; the author still approves the final text before it is posted.

- Published on 2026-12-06 as [AxonIQ/AxonFramework#5379](https://github.com/AxonIQ/AxonFramework/issues/5379) after
  the author approved the final text; UP-0026 is `reported`. Replies and the fix pull request (offered, sent only after a
  maintainer confirms the bug) are followed in UP-0026.

The investigation and the decision on reporting are done, so this todo is complete.
