---
created: 2026-12-20T12:00:00.000Z
title: Split :architecture-rules into :backend-rules and :catalogues
area: testing
severity: minor
files:
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt:10-11
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt:9
  - settings.gradle.kts
  - backend/architecture-rules/build.gradle.kts
---

## Problem

`:architecture-rules` holds the backend's architecture rules (`BackendScopes.kt:10-11`), while `:code-rules` holds the
repository-wide ones, so its name does not state its backend scope; it also holds the generator of
`docs/catalogues/*.md` (`catalogue/GenerateCatalogues.kt:9`), a second purpose its name does not state. This breaks
questions 1 and 4 of ADR-0029. ADR-0029 audit T-98.

## Solution

The author decided on 2026-12-20: split the module into `:backend-rules` (the rules) and `:catalogues` (the generator),
mapped in `settings.gradle.kts` (flat project names, ADR-0009), with the Qodana exclude list, the coverage rules, CI
commands, ADRs, map documents and skills updated.

Depends on "Give each shared piece of the catalogue package one owner" and "Move the backticked-production-function rule
to :code-rules". Verification: `./gradlew build`; `./gradlew :catalogues:generateCatalogues` with no diff; `./gradlew
checkQodanaConfiguration`; `scripts/qodana.sh`; `mise x -- scripts/lint.sh`. Size L.
