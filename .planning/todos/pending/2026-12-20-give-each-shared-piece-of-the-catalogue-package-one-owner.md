---
created: 2026-12-20T12:00:00.000Z
title: Give each shared piece of the catalogue package one owner
area: testing
severity: minor
files:
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:33
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:81-88
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:274
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt:329
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:33
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:46-48
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:75
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:175
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt:256-257
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt:75
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt:88
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt:20
---

## Problem

The catalogue generator copies four pieces between its files, and one file holds a reader for another user (questions 1,
2 and 3 of ADR-0029). ADR-0029 audit T-96.

- The generated-file note: `GENERATED_NOTE` in `RejectionCatalogue.kt:33` equals `RuleCatalogue.kt:33`.
- The test-source reader: `isTest` in `RejectionCatalogue.kt:274` equals `RuleCatalogue.kt:256-257`.
- The scopes: `RejectionCatalogue.kt:81-88` and `RuleCatalogue.kt:75` build their own instead of using `BackendScopes`.
- The prose-name reader in `RuleCatalogue.kt:46-48`, `:175` is used only by `RuleTagArchitectureTest.kt:75`, `:88`.
- The code-stability sentence of `RejectionCatalogue.kt:329` copies the KDoc of `Rejection.kt:20`.

## Solution

Keep the note in `GenerateCatalogues.kt`, the scopes in `BackendScopes`, the test reader in its own file that both
catalogues use, and the prose-name reader where its user can own it; read the stability sentence from the `Rejection`
KDoc or drop it.

Depends on "Make ArchitectureScopes the owner of the backend suites and relative paths". Verification: `./gradlew
:architecture-rules:check :code-rules:check` (architecture suites included) and `./gradlew
:architecture-rules:generateCatalogues` with no diff in `docs/catalogues/`; `scripts/qodana.sh`. Size M.
