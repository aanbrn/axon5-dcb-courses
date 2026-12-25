---
created: 2026-12-20T12:00:00.000Z
title: Move AttemptCounter out of DecisionCaptureEngine.kt and type the failed outcome
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:321
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:363-364
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:373
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:98
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt:212
completed: 2026-12-25
status: completed
---

## Problem

`DecisionCaptureEngine.kt` also declares `AttemptCounter` (`:363-364`, `:373`), a component of its own that the enhancer
registers (`CommandServiceConfigurationEnhancer.kt:98`), so the file name states one of two types (questions 1 and 4 of
ADR-0029). The failed outcome is built as text at `:321` and parsed back at `capture/DecisionRecordPublisher.kt:212`, so
the format of the failure is known on both sides (question 2). ADR-0029 audit T-83.

## Solution

Move `AttemptCounter` into `capture/AttemptCounter.kt`. Let `Outcome.Failed` carry `failureType` and the message as
separate fields (owner `DecisionRecord`), so the publisher reads them instead of parsing text; the `DecisionRecorded`
event and its golden file stay unchanged unless the event shape must change, which then needs a new event version.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`. Size S.
