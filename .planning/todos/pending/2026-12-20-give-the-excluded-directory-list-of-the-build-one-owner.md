---
created: 2026-12-20T12:00:00.000Z
title: Give the excluded-directory list of the build one owner
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/courses.root.gradle.kts:22
  - build-logic/src/main/kotlin/courses.root.gradle.kts:40-43
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:43
---

## Problem

The directories that the build's file scans exclude are written in `courses.root.gradle.kts:22` and `:40-43` and again
as `scanExcludes` in `courses.governance.gradle.kts:43`; the copies have already drifted (`.gsd`, `gradle-user-home` and
`profile-out*` are missing from the governance scans). This breaks question 2 of ADR-0029. ADR-0029 audit T-67.

## Solution

Keep the list in one build-logic constant that both plugins read.

Depends on "Split courses.root into one convention plugin per concern". Verification: `./gradlew :build-logic:check`
(detekt, Dokka, unit and functional tests, run in its lanes) and the root `check` with the configuration cache and
isolated projects; `scripts/qodana.sh`. Size S.
