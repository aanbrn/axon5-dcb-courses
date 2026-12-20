---
created: 2026-12-20T12:00:00.000Z
title: Share one manifest type between the stale-suppression tasks
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionVariants.kt:94
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionVariants.kt:100-107
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheck.kt:70-80
---

## Problem

The manifest that `StaleSuppressionVariants` writes (`:94`, `:100-107`) and `StaleSuppressionCheck` reads (`:70-80`) has
its format written on both sides. This breaks question 2 of ADR-0029. ADR-0029 audit T-75.

## Solution

Add an internal `StaleSuppressionManifest` with `write` and `read`, used by both tasks. Coordinate with "Replace the
hand-written Kotlin lexers with the Kotlin compiler front end", which changes the variants task.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; the stale-suppression functional tests.
Size S.
