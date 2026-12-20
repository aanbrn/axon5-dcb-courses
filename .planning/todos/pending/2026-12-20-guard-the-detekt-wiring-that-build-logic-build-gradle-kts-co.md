---
created: 2026-12-20T12:00:00.000Z
title: Guard the detekt wiring that build-logic/build.gradle.kts copies
area: tooling
severity: minor
files:
  - build-logic/build.gradle.kts:33-40
  - build-logic/build.gradle.kts:66-86
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:58-62
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:141-155
---

## Problem

build-logic cannot apply its own convention plugins, so `build-logic/build.gradle.kts:33-40` and `:66-86` copy the
detekt wiring of `courses.kotlin-library.gradle.kts:58-62` and `:141-155`, with no check that the copies stay equal.
This breaks question 2 of ADR-0029. ADR-0029 audit T-78.

## Solution

Extend the region parity check of `QualityGatesFunctionalTest` to these regions, so a change of one copy without the
other fails; or share the wiring through a script both apply, if Gradle allows it in an included build's own script.

Depends on "Rename courses.kotlin-library to courses.kotlin-jvm and move its gates out" (the wiring moves into
`courses.detekt`). Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its
lanes) and the root `check` with the configuration cache and isolated projects; `scripts/qodana.sh`. Size S.
