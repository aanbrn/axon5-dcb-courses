---
created: 2026-12-20T12:00:00.000Z
title: Guard the detekt wiring that build-logic/build.gradle.kts copies
area: tooling
severity: minor
files:
  - build-logic/build.gradle.kts:52-59
  - build-logic/build.gradle.kts:85-105
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:53-57
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:153-167
completed: 2026-12-29
status: completed
---

## Problem

build-logic cannot apply its own convention plugins, so `build-logic/build.gradle.kts:52-59` and `:85-105` copy the
detekt wiring of `courses.kotlin-library.gradle.kts:53-57` and `:153-167`, with no check that the copies stay equal.
This breaks question 2 of ADR-0029. ADR-0029 audit T-78.

## Solution

Extend the region parity check of `QualityGatesFunctionalTest` to these regions, so a change of one copy without the
other fails; or share the wiring through a script both apply, if Gradle allows it in an included build's own script.

Depends on "Rename courses.kotlin-library to courses.kotlin-jvm and move its gates out" (the wiring moves into
`courses.detekt`). Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its
lanes) and the root `check` with the configuration cache and isolated projects; `scripts/qodana.sh`. Size S.

## Outcome

Closed in quick task 261229-knc on 2026-12-29. The copied wiring is one region, `DetektWiring`, in `courses.detekt` and
in `build-logic/build.gradle.kts`, and `QualityGatesFunctionalTest` compares the two, comments included. A difference
planted in either file fails that test. The lines outside the region are not compared.
