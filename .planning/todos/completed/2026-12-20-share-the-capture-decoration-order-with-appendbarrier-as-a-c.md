---
created: 2026-12-20T12:00:00.000Z
title: Share the capture decoration order with AppendBarrier as a constant
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:158
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/AppendBarrier.kt:18-21
completed: 2026-12-26
status: completed
---

## Problem

The decoration order of the capture engine is a private constant, `CAPTURE_DECORATION_ORDER = 0`
(`CommandServiceConfigurationEnhancer.kt:158`), and the test fixture `AppendBarrier` (`:18-21`) writes its own order
relative to it by hand. This breaks question 2 of ADR-0029. ADR-0029 audit T-85.

## Solution

Make the constant `internal` and define `APPEND_BARRIER_ORDER = CAPTURE_DECORATION_ORDER + 1` in the fixture.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; `./gradlew
checkTestFixtures`. Size S.

## Outcome

Closed in quick task 261226-q9z on 2026-12-26.

- The companion object of `CommandServiceConfigurationEnhancer` is `internal` now, so the test fixtures of the module
  see `CAPTURE_DECORATION_ORDER`, and the public API of the service does not change.
- `APPEND_BARRIER_ORDER` is derived from it as the capture order plus one.
- Both values are the same as before: the capture decorates at 0 and the barrier at 1.
