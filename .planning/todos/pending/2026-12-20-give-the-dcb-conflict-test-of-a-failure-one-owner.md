---
created: 2026-12-20T12:00:00.000Z
title: Give the DCB conflict test of a failure one owner
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:203
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:319
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:409
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:194
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt:199-200
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt:192
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ConditionalAppendIntegrationTest.kt:127
---

## Problem

The knowledge "this failure is a DCB append conflict" is written five times in production code,
`capture/DecisionCaptureEngine.kt:203`, `:319`, `:409` and `retry/ConflictRetry.kt:194`, `:199-200`, and again in the
tests `DecisionCaptureEngineTest.kt:192` and `ConditionalAppendIntegrationTest.kt:127`. This breaks question 2 of
ADR-0029 (one owner per piece of knowledge). ADR-0029 audit T-82.

## Solution

Add one internal `Throwable.dcbConflict()` (walking the cause chain as the error-handling convention says) in a package
that both `capture` and `retry` may import without a ring, and use it everywhere, the tests included. Coordinate with
the pending todo "Remove the workarounds of UP-0018, UP-0021 and UP-0026": if it brings back Axon's retry chain, the
retry types named here may change or go, so do that todo first and re-read the sites.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`;
`PackageCycleArchitectureTest`. Size S.
