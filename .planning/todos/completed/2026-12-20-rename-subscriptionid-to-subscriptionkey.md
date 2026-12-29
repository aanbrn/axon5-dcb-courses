---
created: 2026-12-20T12:00:00.000Z
title: Rename SubscriptionId to SubscriptionKey
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt:40
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt:48
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt:164
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt:37
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt:39
  - docs/adr/0026-one-narrow-decision-model-per-slice.md:99
completed: 2026-12-29
status: completed
---

## Problem

The composite decision keys are named `...Key` (`NewCourseKey`, `CreateCourseSlice.kt:37`; `EnrolmentKey`,
`UnsubscribeStudentSlice.kt:39`), but the subscribe key is `SubscriptionId` with `SubscriptionIdResolver`
(`SubscribeStudentSlice.kt:40`, `:48`, `:164`), a name that suggests an entity ID, which the convention reserves for
TypeID value classes (question 4 of ADR-0029). ADR-0029 audit T-94.

## Solution

The author decided on 2026-12-20: rename to `SubscriptionKey` and `SubscriptionKeyResolver`; `EnrolmentKey` already
follows the rule. ADR-0026's table and the CONVENTIONS line follow.

The rename it waited for, "Rename the subscribe and unsubscribe slice packages after their commands", is done (quick
task 261229-asq). Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both
architecture suites (`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`.
Size S.

## Outcome

Closed in quick task 261229-o5h on 2026-12-29.

- The composite key of the subscribe slice is `SubscriptionKey`, built by `SubscriptionKeyResolver`.
- ADR-0026, UP-0014 and the codebase map follow. No stored or sent name changed.
