---
created: 2026-12-20T12:00:00.000Z
title: Make ArchitectureScopes the owner of the backend suites and relative paths
area: testing
severity: minor
files:
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt:32-39
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt:88
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:43
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:320-323
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:210
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:264-267
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt:145
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt:341
---

## Problem

`ArchitectureScopes` owns the suite suffixes (`:32-39`) and `relativePath` (`:88`), but the set of backend test suites
is written again in `RejectionCatalogue.kt:43`, `RuleCatalogue.kt:210` and `RuleTagArchitectureTest.kt:145`, and the
relative path in `RejectionCatalogue.kt:320-323`, `RuleCatalogue.kt:264-267` and
`EventModelPageArchitectureTest.kt:341`. This breaks question 2 of ADR-0029. ADR-0029 audit T-95.

## Solution

Add a `backendTestSuites` derived from `suiteSuffixes`, and use it and `relativePath` everywhere.

Verification: `./gradlew :architecture-rules:check :code-rules:check` (architecture suites included) and `./gradlew
:architecture-rules:generateCatalogues` with no diff in `docs/catalogues/`; `scripts/qodana.sh`. Size S.
