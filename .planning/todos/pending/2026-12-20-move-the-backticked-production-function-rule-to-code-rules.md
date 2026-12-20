---
created: 2026-12-20T12:00:00.000Z
title: Move the backticked-production-function rule to :code-rules
area: testing
severity: minor
files:
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt:27
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt:80-82
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt
---

## Problem

`RuleTagArchitectureTest` is a backend rule-tag test, but it also holds a repository-wide scan, "No production source
declares a function with a backticked name" (`:27`, `:80-82`), a naming rule that `:code-rules` owns for the whole
repository (`TestNamingArchitectureTest`). This breaks questions 1 and 4 of ADR-0029. ADR-0029 audit T-97.

## Solution

Move the rule next to `TestNamingArchitectureTest` in `:code-rules`, with its planted case.

Verification: `./gradlew :architecture-rules:check :code-rules:check` (architecture suites included) and `./gradlew
:architecture-rules:generateCatalogues` with no diff in `docs/catalogues/`; `scripts/qodana.sh`. Size S.
