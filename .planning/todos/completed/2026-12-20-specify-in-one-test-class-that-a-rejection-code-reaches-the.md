---
created: 2026-12-20T12:00:00.000Z
title: Specify in one test class that a rejection code reaches the record
area: backend
severity: minor
files:
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt:92
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt:89
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt:109
completed: 2026-12-25
status: completed
---

## Problem

That a returned rejection code reaches the decision record is specified in `DecisionReferenceTest.kt:92` and again in
`DecisionRecordCoreTest.kt:89`, `:109`, while `DecisionReferenceTest` is about the reference from an appended event to
its record. This breaks questions 1 and 2 of ADR-0029. ADR-0029 audit T-100.

## Solution

Keep the rejection-code tests in `DecisionRecordCoreTest`; `DecisionReferenceTest` keeps the event-to-record reference.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; Kover coverage of the
capture package unchanged or higher. Size S.
