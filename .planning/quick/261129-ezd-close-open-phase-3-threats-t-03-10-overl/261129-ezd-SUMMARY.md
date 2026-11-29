---
phase: quick-261129-ezd
plan: 01
subsystem: command-service
tags: [axon, dcb, security, overload, retry, upstream]
requires:
  - phase: 03-command-walking-skeleton
    provides: "ADR-0024 typed overload, CommandServiceComponentTest, catalogues, upstream records"
provides:
  - "CommandOverloadedException without a cause, transient after the Axon Server hop (closes T-03-10)"
  - "Subscribe and unsubscribe component tests through the Spring CommandGateway (closes T-03-33)"
  - "UP-0018 (open, local only) with its marker"
affects: [phase-03-security-register, ADR-0024, UP-0003, catalogues]
tech-stack:
  added: []
  patterns:
    - "Failure with details and no cause extends HandlerExecutionException (UP-0018)"
    - "Store failure logged through System.Logger at WARNING inside the service"
key-files:
  created:
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
    - docs/catalogues/business-rules.md
    - docs/catalogues/rejection-codes.md
    - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
    - docs/upstream/0003-remote-conflict-classification.md
key-decisions:
  - "Overload built from the attempt count only; extends HandlerExecutionException because CommandExecutionException requires a cause (UP-0018)"
  - "Store failure is logged at WARNING by OverloadTranslatingRetryScheduler; the decision record still records the conflict"
requirements-completed: [SUBS-07, SUBS-01, SUBS-02, SUBS-06, TEST-03, TEST-15, UPS-01, UPS-02, DOC-03]
status: complete
duration: 70min
completed: 2026-11-29
actuals:
  tokens: 28000
  tasks: 3
  commits: 3
plan_head_before: 0d4f6eeb7b4c32e67a40afb2924624f1c8dfd7ca
plan_head_after: cdc1063b17274a7c16d171baa77fede64e976128
---

# Phase quick-261129-ezd Plan 01: Close open Phase 3 threats T-03-10 and T-03-33 Summary

**The overload crosses Axon Server with no cause, only its own message and as a transient error, and all four command slices now run through the Spring-wired `CommandGateway`.**

## Accomplishments

- T-03-10: `CommandOverloadedException(attempts)` extends `HandlerExecutionException` with a null cause. `OverloadTranslatingRetryScheduler` logs the store failure at WARNING (`System.Logger`, command type and attempt count, no payload) and fails the stream with the causeless overload.
- T-03-33: two component tests (`SUBS-01`/`SUBS-02`, `SUBS-06`) send subscribe and unsubscribe through the Spring `CommandGateway`; the second sends return `already-subscribed` and `not-subscribed`.
- Catalogues regenerated (7 component links in `business-rules.md`, 4 component tests in `rejection-codes.md`).
- ADR-0024 and UP-0003 corrected; UP-0018 recorded as `open` with the `UPSTREAM: UP-0018` marker. Nothing was published upstream.

## Task Commits

1. Task 1 (tracer): `66a6479` fix, causeless overload and hop proof
2. Task 2: `cd83045` test, component tests and catalogues
3. Task 3: `cdc1063` docs, ADR-0024, UP-0003, UP-0018 and marker

## RED evidence (Task 1, on the unchanged production code)

`ConflictRetryTest` (a temporary one-argument secondary constructor was added only so the integration test compiled; it was removed in the GREEN change):

```text
the overload names the attempts and carries neither the store's text nor its exception (ConflictRetryTest.kt:141)
  Expected value to be null, but was org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException:
  store-internal: transaction rejected for tag course=42.
the overload is transient for a dispatcher because nothing on its chain is Axon non-transient (ConflictRetryTest.kt:130)
  expected:<false> but was:<true>
```

`OverloadIntegrationTest` on a real Axon Server. The dispatcher-side failure chain was `CommandExecutionException` caused
by `io.axoniq.framework.axonserver.connector.api.command.AxonServerNonTransientRemoteCommandHandlingException`, so the
overload was sent as non-transient AXONIQ-4005 (it is not a `RemoteHandlingException`). Assertion failure:

```text
"An exception was thrown by the remote message handling component: ...CommandOverloadedException: The command was
dispatched 2 times and kept conflicting with concurrent decisions.
Caused by The command was dispatched 2 times and kept conflicting with concurrent decisions.
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met."
should not include substring "ConsistencyConditionException"
```

After the change both suites are green: the failure is a single `RemoteHandlingException`
(`AxonServerRemoteCommandHandlingException`, AXONIQ-4002) whose descriptions and message end with the overload message.

## Gate results

- `mise x -- ./gradlew build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain`: BUILD SUCCESSFUL in 1m 29s. `> Task :command-service:integrationTest`, `:command-service:componentTest`, `:tooling:architecture:architectureTest` and `> Task :checkCoverageTiers` executed and passed.
- Qodana (`mise x -- scripts/qodana.sh`): "Analysis results: 0 problem detected".
- CI lint steps, run locally on tracked files: actionlint, zizmor (`--offline`, the online audits need a job token), shellcheck, reuse, typos, Vale, line-ending renormalisation, Renovate validator, `docker compose config` and shell tests pass. `editorconfig-checker` reports one error, see Deferred Issues.
- Task checks: unit, integration, component, detekt (Main, Test, IntegrationTest, ComponentTest), `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords`, Vale, typos and the grep assertions of the plan all pass.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] `:command-service:spotlessApply` and `:command-service:spotlessCheck` do not exist**
- **Found during:** Task 1
- **Issue:** Spotless is configured on the root project only.
- **Fix:** Ran the root `spotlessApply` and `spotlessCheck`, which cover the module.
- **Commit:** none (command only)

**2. [Rule 1 - Bug] The plan's assertion `RemoteHandlingException` is absent on the old failure**
- **Found during:** Task 1 RED
- **Issue:** On the old code the dispatcher failure is `AxonServerNonTransientRemoteCommandHandlingException`, which is not a `RemoteHandlingException`, so `.single()` threw `NoSuchElementException` before reaching the store-text checks.
- **Fix:** The helper in `OverloadIntegrationTest` checks the store text on the chain messages and the transient classification first, and only then reads the single `RemoteHandlingException`. The red run now names the offending text.
- **Commit:** `66a6479`

**3. [Observation] Word wrap of the catalogue tables**
- `generateCatalogues` realigned whole table columns, so the diff of the two pages is wider than the new entries. The content changes are the planned component entries.

## Deferred Issues

- `editorconfig-checker` fails on `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt:213` ("wrong amount of left-padding spaces (want multiple of 4)"). The file is not part of this task and is unchanged since the base commit; the lefthook hook does not run editorconfig-checker (known gap), and the CI Lint job will flag it. Out of scope and not fixed.

## Known Stubs

None.

## Threat Flags

None. The WARNING log (T-ezd-01) stays inside the command service, and no new network surface was added.

## Next Step

Run `/gsd-secure-phase 3` to re-verify the register and close T-03-10 and T-03-33 in `03-SECURITY.md`. UP-0018 stays `open`; publishing it upstream needs the author's approval (UPS-03).

## Self-Check: PASSED

- Files: UP-0018 record, all modified sources, tests, ADR, UP-0003 and catalogues exist.
- Commits `66a6479`, `cd83045`, `cdc1063` are ancestors of HEAD; `commits: 3` was measured from the ledger base `0d4f6ee`.
