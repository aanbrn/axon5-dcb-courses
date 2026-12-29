---
created: 2026-12-20T12:00:00.000Z
title: Rename the subscribe and unsubscribe results after their commands
area: backend
severity: minor
files:
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt:23
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt:31
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt:49
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt:32
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt:45
  - .planning/codebase/CONVENTIONS.md:77
completed: 2026-12-29
status: completed
---

## Problem

The convention (`.planning/codebase/CONVENTIONS.md:77`) names a command's result `<Name>Result`, after the command, as
`CreateCourse` and `RegisterStudent` do. `SubscribeStudent` returns `SubscribeResult` with `SubscribeRejection`
(`SubscribeStudent.kt:23`, `:31`, `:49`), and `UnsubscribeStudent` returns `UnsubscribeResult` with
`UnsubscribeRejection` (`UnsubscribeStudent.kt:32`, `:45`), so the names do not state the command they belong to
(question 4 of ADR-0029). ADR-0029 audit T-92.

## Solution

The author decided on 2026-12-20: rename to the full command noun, `SubscribeStudentResult` and
`SubscribeStudentRejection`, `UnsubscribeStudentResult` and `UnsubscribeStudentRejection`. First check that no stored or
wire type name changes (the sealed results serialize with `@JsonTypeInfo(use = SIMPLE_NAME)` on the inner types, and
idempotency restores outcomes by reflection from stored events); if one would change, stop and report. Update ADR-0026,
the event-model pages, the catalogues and the map documents.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; `./gradlew
:contracts-commands:check :serialization-jackson:check`; `generateCatalogues` with only the renamed names in the diff.
Size M.

## Outcome

Closed in quick task 261229-asq on 2026-12-29.

- The four types carry the full name of their command. The cases and the rejection codes keep their names.
- No stored or wire name changed. A temporary probe on a real Axon Server read the message type and the JSON of the
  decided and restored results of both commands. It passed before the first edit and, with the same text, after the
  rename.
- The golden files did not change.
- The JSON tests of `JsonRoundTripTest` pass, two of them new: they pin the JSON of the unsubscribe result.
