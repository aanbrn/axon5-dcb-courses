---
created: 2026-12-20T12:00:00.000Z
title: Share one manifest type between the stale-suppression tasks
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt:94
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt:100-107
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt:72-82
completed: 2026-12-23
status: completed
---

## Problem

The manifest that `StaleSuppressionVariants` writes (`:94`, `:100-107`) and `StaleSuppressionCheck` reads (`:72-82`) has
its format written on both sides. This breaks question 2 of ADR-0029. ADR-0029 audit T-75.

## Solution

Add an internal `StaleSuppressionManifest` with `write` and `read`, used by both tasks. Coordinate with "Replace the
hand-written Kotlin lexers with the Kotlin compiler front end", which changes the variants task.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; the stale-suppression functional tests.
Size S.

## Outcome

Done in quick task 261223-nj3. `StaleSuppressionManifest`, an internal object in build-logic, owns the manifest format:
the variants worker calls its `write` and `StaleSuppressionCheck` its `read`. Every module manifest is byte-identical
to the one written before the change.
