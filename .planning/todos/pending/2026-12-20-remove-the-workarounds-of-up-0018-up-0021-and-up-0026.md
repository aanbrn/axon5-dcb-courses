---
created: 2026-12-20T03:26:58.400Z
title: Remove the workarounds of UP-0018, UP-0021 and UP-0026
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt:29
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:145
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:93
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:132
  - docs/upstream/0018-command-execution-exception-nullable-cause.md
  - docs/upstream/0021-stacked-message-stream-lost-callback.md
  - docs/upstream/0026-retry-dispatcher-throw-never-completes.md
---

## Problem

The three upstream records have `status: "fixed-upstream"` with `workaround: true`, so the `upstream-removal` step of
`scripts/doctor.sh` warns on every run that their `// UPSTREAM:` markers remain (seen on 2026-12-20 after the GSD
1.25.0 update; the code itself works). The workarounds are dead weight once the framework release that carries each fix
is the one the catalog pins (`axon` key of `gradle/libs.versions.toml`).

- UP-0018: `CommandExecutionException` constructors required a cause (AxonFramework issue 5350, pull request 5359);
  the workaround is in `CommandOverloadedException`.
- UP-0021: stacked message streams lost a callback (pull requests 5322, 5330); the workaround keeps message streams out
  of the retry path (`CommandServiceConfigurationEnhancer`, `ConflictRetry`).
- UP-0026: `AsyncRetryScheduler` never completed a retry whose dispatcher throws (issue 5379, pull request 5380); the
  workaround replaces Axon's retry chain with `ConflictRetryingCommandBus`.

## Solution

For each record: confirm from the upstream pull request which Axon Framework release carries the fix and that the
catalog pins that release or a later one; if not, the record's status is wrong and that is the fix instead. Then replace
the workaround with the framework's own behaviour and remove the marker, keeping every test of promised behaviour green
(conflict retry, `CommandOverloadedException` without a cause per UP-0003, no hang when a dispatcher throws). For
UP-0021 and UP-0026 the replacement may bring back Axon's retry chain, which is an ADR-0024 decision: amend it with the
author's approval before changing the retry path. Close each record as ADR-0013 says (`workaround: false`, resolution
note). Verification: `verify-touched-modules` for `:command-service`, both architecture suites, `checkUpstreamRecords`,
`scripts/qodana.sh`, and `scripts/doctor.sh` without the `upstream-removal` warnings.
