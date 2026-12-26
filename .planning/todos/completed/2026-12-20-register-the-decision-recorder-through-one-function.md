---
created: 2026-12-20T12:00:00.000Z
title: Register the decision recorder through one function
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt:46-59
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt:222-232
completed: 2026-12-26
status: completed
---

## Problem

The registration of the decision recorder is written in `CommandServiceConfiguration.kt:46-59` and copied, with its KDoc
reasoning, into the test application `CommandServiceTestApplication.kt:222-232`. This breaks question 2 of ADR-0029.
ADR-0029 audit T-86.

## Solution

Add one production function in `command.capture` that registers the recorder, and let both the Spring configuration and
the test application call it.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; `./gradlew
checkTestFixtures`. Size S.
