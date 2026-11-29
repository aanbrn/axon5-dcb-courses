---
phase: quick-261129-gpj
plan: 01
subsystem: upstream-records
tags: [upstream, axon, axoniq, adr-0013, drafts]
requires: [UP-0003, UP-0018]
provides: [UP-0019, upstream drafts for AxonIQ/axoniq-framework and AxonIQ/AxonFramework]
affects: [docs/upstream, command-service retry markers]
key-files:
  created:
    - docs/upstream/0019-remote-error-copies-cause-chain.md
  modified:
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
    - docs/upstream/0003-remote-conflict-classification.md
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
decisions:
  - "UP-0019 is a new record and a new axoniq-framework issue, not a comment on #811 or an extension of UP-0003"
  - "The axoniq-framework draft asks whether the whole cause chain is intended and states the #811 dependency; it does not call the behaviour a bug"
  - "The AxonFramework draft drops the unprobed javac claim and covers QueryExecutionException; the pull request stays annotation-only"
status: complete
commits: 3
plan_head_before: 47967280963ea78fd8153152853b9c99ace07f01
plan_head_after: c62909847e53ad84d24e7d161dbd56fd7a91f40f
actuals:
  tokens: 8100
  tasks: 3
  commits: 3
metrics:
  completed: 2026-11-29
---

# Quick Task 261129-gpj: Upstream reports for the Axon defects found closing T-03-10 Summary

Two upstream drafts are ready for the author's approval: a question-style enhancement request for
`AxonIQ/axoniq-framework` (the connector builds the remote error from every cause of the handler's exception), recorded
as the new UP-0019 with a probe run against the cached 5.4.2 jars, and an `AxonIQ/AxonFramework` enhancement request
with a recorded annotation-only pull request plan, added to the corrected UP-0018. Nothing is published.

## Tasks

| Task | Name | Commit | Files |
| ---- | ---- | ------ | ----- |
| 1 | Probe the connector conversion; record UP-0019 with both markers and the UP-0003 see-also | a1bcf3c | `docs/upstream/0019-remote-error-copies-cause-chain.md`, `CommandOverloadedException.kt`, `ConflictRetry.kt`, `docs/upstream/0003-remote-conflict-classification.md` |
| 2 | Add the AxonIQ/axoniq-framework enhancement-request draft to UP-0019 | 56b077f | `docs/upstream/0019-remote-error-copies-cause-chain.md` |
| 3 | Correct UP-0018; add the AxonIQ/AxonFramework issue draft and pull request plan | c629098 | `docs/upstream/0018-command-execution-exception-nullable-cause.md` |

Task 1 was the tracer: its probe ran and matched the expected result before anything was written, and the record and
both markers share one commit (checked with `git log --diff-filter=A`).

## Probe results

Environment: `java -version` reports `openjdk version "25.0.5.1" 2026-11-17 LTS`, Temurin-25.0.5.1+2, macOS arm64;
`kotlinc -version` reports `kotlinc-jvm 2.4.21 (JRE 25.0.5.1+2-LTS)`.

Connector probe (`java -cp <jars> CauseChainProbe.java`, JDK source launcher, no build tool). Classpath: axon-server-connector,
axon-messaging, axon-common, axon-conversion, axon-eventsourcing, axon-modelling 5.4.2, axonserver-connector-java
2026.1.1, protobuf-java 4.36.2, jspecify 1.0.0, slf4j-api 2.0.20. Output without the three SLF4J no-provider lines:

```text
with cause:    code=AXONIQ-4005
with cause:    message=Too busy
with cause:    details=[Too busy, CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.]
without cause: code=AXONIQ-4002
without cause: message=Too busy
without cause: details=[Too busy]
dispatcher:    result=CommandExecutionException
dispatcher:    cause=AxonServerNonTransientRemoteCommandHandlingException
dispatcher:    causeMessage=An exception was thrown by the remote message handling component: Too busy
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
dispatcher:    isExplicitlyNonTransient=true
```

This matches the expected result from RESEARCH.md; no deviation in substance. The probe needed two jars beyond the plan's
precondition list, `axon-modelling` 5.4.2 (the connector's `ExceptionFactory` references `ConcurrencyException`) and
`slf4j-api` 2.0.20, both from the Gradle cache.

Kotlin probe (`kotlinc` against axon-messaging, axon-common, axon-conversion 5.4.2 and jspecify 1.0.0):

- no flag: `error: null cannot be a value of a non-null type 'Throwable'.`
- `-Xjspecify-annotations=strict`: the same error.

So the "strict is the default in Kotlin 2.4.21" claim stands, and UP-0018's Symptom no longer attributes the error to
this repository's flags.

Every line anchor cited in the drafts was re-read in the cached 5.4.2 sources jars before use (ExceptionConverter 94-98,
ErrorCode 103-109 and 117-123, CommandConverter 277-283, QueryConverter 230-231 and 364, ExceptionFactory 154-168,
AxonServerRemoteCommandHandlingException 48, ExceptionUtils 78-81, package-info 20, CommandExecutionException 36-101,
HandlerExecutionException 70-135, QueryExecutionException 41 and 53-94, CommandResult 179, jspecify `@Target(TYPE_USE)` 137).

## `gh` calls

None. No GitHub call of any kind was made in this execution (no GET, no write). The permalinks rest on the cached sources
jars and on the planning-time `gh api` GET checks recorded in the plan and RESEARCH.md.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Task 2 and Task 3 gate counted every line as non-ASCII**
- **Found during:** Task 2 verification
- **Issue:** the plan's gate `perl -ne '$n++ if /[^\x20-\x7E]/; ...'` reads lines with their trailing newline, and `\n`
  is outside the character class, so it counts every line and can never return 0.
- **Fix:** ran the same gate with `chomp` before the match; it returned 0 on both draft blocks. All other gate commands
  ran as written.
- **Files modified:** none (the gate lives in the plan only)

**2. [Rule 3 - Blocking] Vale rejected `JSpecify` and `Nullmarked` in UP-0018 prose**
- **Found during:** Task 3 verification
- **Issue:** `Vale.Spelling` flagged the three occurrences outside code spans; the vocabulary file is a governed path,
  so it was not extended.
- **Fix:** wrapped the word and the pull request title in backticks (code spans are skipped); the draft block was never
  affected.
- **Files modified:** `docs/upstream/0018-command-execution-exception-nullable-cause.md`
- **Commit:** c629098

The verify commands ran through small scratch scripts that evaluate the plan's conditions one by one, because the
sandbox refuses a single long compound command; the conditions are the plan's.

## Known Stubs

None.

## Threat Flags

None. The change adds records, two comment lines and no runtime surface.

## Hand-off for the author

Both records stay `status: "open"`, `upstream: []`, `reported: null`. The approval step (UPS-03) is next:

- UP-0019, section "Upstream issue draft": `AxonIQ/axoniq-framework`, title and block ready. Re-run the listed searches and
  re-read #811 before publishing.
- UP-0018, section "Upstream issue draft": `AxonIQ/AxonFramework`, title, block and the pull request plan ready.

## Self-Check: PASSED

- `docs/upstream/0019-remote-error-copies-cause-chain.md`: present, `UP-0019` index row is `open`.
- Commits a1bcf3c, 56b077f, c629098 are ancestors of HEAD; working tree clean before this file.
- `checkUpstreamRecords`, `spotlessCheck`, `:command-service:detektMain`, Vale (0 errors, 0 warnings), typos and
  editorconfig-checker passed on the final tree.
