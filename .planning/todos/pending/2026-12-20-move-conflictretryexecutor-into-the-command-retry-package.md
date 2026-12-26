---
created: 2026-12-20T12:00:00.000Z
title: Move ConflictRetryExecutor into the command.retry package
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:142-145
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:177
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/ConflictRetryExecutorTest.kt
---

## Problem

`ConflictRetryExecutor`, the thread pool of the conflict retries, is declared in the root package inside
`CommandServiceConfigurationEnhancer.kt` (`:177`, registered at `:142-145`), and its test lives in the root test
package, while the retry types live in `command.retry`. The wiring file thus holds a retry component, and the retry
package depends on a type outside it (questions 1 and 3 of ADR-0029). ADR-0029 audit T-84.

## Solution

Move the class into `command.retry` (its own file) and its test next to the tests of `ConflictRetryingCommandBus`.
Coordinate with the pending todo "Remove the workarounds of UP-0018, UP-0021 and UP-0026": if it brings back Axon's
retry chain, the retry types named here may change or go, so do that todo first and re-read the sites.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`;
`PackageCycleArchitectureTest`. Size S.
