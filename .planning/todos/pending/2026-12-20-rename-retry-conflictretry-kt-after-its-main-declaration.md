---
created: 2026-12-20T12:00:00.000Z
title: Rename retry/ConflictRetry.kt after its main declaration
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:36
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:55
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:94
---

## Problem

`retry/ConflictRetry.kt` declares `ConflictRetryingCommandBus` (`:94`) as its main type, next to the policy factory
(`:36`, `:55`), but the file name names neither (question 4 of ADR-0029). ADR-0029 audit T-88.

## Solution

Rename the file to `ConflictRetryingCommandBus.kt`, and move the policy factory into its own file. Update the citations
in `.planning/codebase/*.md` and the ADR-0024 links. Coordinate with the pending todo "Remove the workarounds of
UP-0018, UP-0021 and UP-0026": if it brings back Axon's retry chain, the retry types named here may change or go, so do
that todo first and re-read the sites.

Depends on "Move ConflictRetryExecutor into the command.retry package". Verification: `./gradlew :command-service:check`
(all suites, detekt, Dokka, coverage tiers), both architecture suites (`:architecture-rules:architectureTest`,
`:code-rules:architectureTest`), `scripts/qodana.sh`. Size S.
