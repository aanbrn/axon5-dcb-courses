---
created: 2026-12-20T12:00:00.000Z
title: Rename the subscribe and unsubscribe slice packages after their commands
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/
  - .planning/codebase/CONVENTIONS.md:20-22
  - docs/adr/0026-one-narrow-decision-model-per-slice.md:99-100
completed: 2026-12-29
status: completed
---

## Problem

The convention puts a slice under `command/slice/<lowercasecommand>/` (`.planning/codebase/CONVENTIONS.md:20-22`), as
`createcourse` and `registerstudent` do, but the subscribe and unsubscribe slices live in `slice/subscribe` and
`slice/unsubscribe` (also in the table of ADR-0026, `:99-100`). This breaks question 4 of ADR-0029. ADR-0029 audit T-93.

## Solution

The author decided on 2026-12-20: rename the packages to `slice.subscribestudent` and `slice.unsubscribestudent`, with
their test packages, and update ADR-0026's table, the convention line and every citation.

Depends on "Rename the subscribe and unsubscribe results after their commands". Verification: `./gradlew
:command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh` (`SliceArchitectureTest`,
`RuleTagArchitectureTest`); `generateCatalogues`. Size S.

## Outcome

Closed in quick task 261229-asq on 2026-12-29.

- The slices and their tests are in `command.slice.subscribestudent` and `command.slice.unsubscribestudent`.
- ADR-0026, the codebase map and the business rules catalogue follow, and the two event model pages link to the moved
  tests.
