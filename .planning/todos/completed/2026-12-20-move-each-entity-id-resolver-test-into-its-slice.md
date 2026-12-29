---
created: 2026-12-20T14:00:00.000Z
title: Move each entity ID resolver test into its slice
area: backend
severity: minor
files:
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt:27-32
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt:93
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt:164
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt:106
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt:25
completed: 2026-12-29
status: completed
---

## Problem

Each of the three slices with a composite decision key (create course, subscribe, unsubscribe) holds its own
`EntityIdResolver` in its slice file (ADR-0026: a slice is a self-contained unit). Their tests, however, sit together
in one class `EntityIdResolversTest` in the root `slice` test package: two cases per resolver, the key it builds and the
refusal of another payload. So a slice's tests are split between its own test class and a shared one, and removing or
changing a slice touches a test of the others' file (ADR-0029, one purpose per artifact). The ADR-0029 audit raised
this as T-101; quick task 261220-b9r fixed only the KDoc of `RuleTagArchitectureTest`, which now calls the shared class
an infrastructure test of the root package. The author decided on 2026-12-20 to move the tests as well.

## Solution

Move the two cases of each resolver into the test class of its slice (`CreateCourseTest`, `SubscribeStudentTest`,
`UnsubscribeStudentTest`), tagged like the other cases of that class, delete `EntityIdResolversTest`, and adjust the
`RuleTagArchitectureTest` KDoc (and its rule, if it exempts the root package by name) so the resolver cases count as
slice tests. The slice packages of subscribe and unsubscribe carry the new names since quick task 261229-asq, so only
the rename of the key (todo "Rename SubscriptionId to SubscriptionKey") can still land first; if it does, move the tests
with the new names of the key and its resolver. Verification: `:command-service:check`, both architecture suites, the
generated rule catalogue (`:architecture-rules:generateCatalogues`, no diff other than the intended one),
`scripts/qodana.sh`. Size S.

## Outcome

Closed in quick task 261229-o5h on 2026-12-29.

- The two cases of each resolver are in `CreateCourseTest`, `SubscribeStudentTest` and `UnsubscribeStudentTest`. Their
  shared helper is `ResolvePayload.kt` in the root `command.slice` test package, and `EntityIdResolversTest` is gone.
- The tag rule of `RuleTagArchitectureTest` failed for the six cases until they carried their requirement tags.
- The business rules catalogue gained seven entries: two under COURSE-01, one under COURSE-02, two under SUBS-01 and two
  under SUBS-06.
