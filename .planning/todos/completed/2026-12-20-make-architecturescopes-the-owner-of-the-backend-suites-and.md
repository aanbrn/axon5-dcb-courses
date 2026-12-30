---
created: 2026-12-20T12:00:00.000Z
title: Make ArchitectureScopes the owner of the backend suites and relative paths
area: testing
severity: minor
files:
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt:33-40
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt:90
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:43
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:320-323
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:210
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:264-267
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt:145
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt:341
completed: 2026-12-30
status: completed
---

## Problem

`ArchitectureScopes` owns the suite suffixes (`:33-40`) and `relativePath` (`:90`), but the set of backend test suites
is written again in `RejectionCatalogue.kt:43`, `RuleCatalogue.kt:210` and `RuleTagArchitectureTest.kt:145`, and the
relative path in `RejectionCatalogue.kt:320-323`, `RuleCatalogue.kt:264-267` and
`EventModelPageArchitectureTest.kt:341`. This breaks question 2 of ADR-0029. ADR-0029 audit T-95.

## Solution

Add a `backendTestSuites` derived from `suiteSuffixes`, and use it and `relativePath` everywhere.

Verification: `./gradlew :architecture-rules:check :code-rules:check` (architecture suites included) and `./gradlew
:architecture-rules:generateCatalogues` with no diff in `docs/catalogues/`; `scripts/qodana.sh`. Size S.

## Outcome

Closed in quick task 261229-x4y on 2026-12-30.

- `ArchitectureScopes.backendTestSuites` is `suiteSuffixes` without the suites that test no backend code, and
  `ArchitectureScopes.backendTests()` is the scope of these suites. The three copies of the set are gone, and the level
  names of the catalogue come from the same map, so a new suite is one entry of `suiteSuffixes`.
- Both catalogues and the page test take the path relative to the repository root from
  `ArchitectureScopes.relativePath`. The rules that searched a directory name inside an absolute path compare the
  relative path now.
- The directory and the scopes of the contracts moved from `BackendScopes` to `ArchitectureScopes`, because the
  catalogue generator reads them too.
- Violations planted for every rule whose scope moved fail the same tests with the same findings before and after.
