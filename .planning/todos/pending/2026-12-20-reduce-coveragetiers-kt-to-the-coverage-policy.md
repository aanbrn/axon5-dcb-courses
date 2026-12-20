---
created: 2026-12-20T12:00:00.000Z
title: Reduce CoverageTiers.kt to the coverage policy
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:17-19
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:114
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:130
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:140
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:170
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:267
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:300
  - build-logic/src/main/kotlin/courses.coverage.gradle.kts:12-16
---

## Problem

`CoverageTiers.kt` is named for the coverage policy (bounds and class patterns), but it also reads the Kover XML report
(`readClasses`, `:114`), measures the scopes (`:130`), renders the summary (`:140`) and the violations (`:170`), and
holds two task classes (`CoverageTiersCheck`, `:267`; `CoverageSummary`, `:300`). The bounds are copied into the comment
of `courses.coverage.gradle.kts:12-16`. This breaks questions 1, 2 and 4 of ADR-0029. ADR-0029 audit T-68.

## Solution

Keep bounds and patterns in `CoverageTiers`; move the reader and the measurement into `KoverXmlReport` and
`CoverageMeasurement`, and each task class into its own file; the plugin comment names the scopes and cites
`CoverageTiers` instead of copying the bounds.

Depends on "Move parseSecurely into a shared secure-XML helper". Verification: `./gradlew :build-logic:check` (detekt,
Dokka, unit and functional tests, run in its lanes) and the root `check` with the configuration cache and isolated
projects; `scripts/qodana.sh`; `./gradlew koverVerify` on the root. Size S.
