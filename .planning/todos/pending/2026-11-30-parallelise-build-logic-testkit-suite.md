---
created: 2026-11-30T06:30:00.000Z
title: Parallelise the build-logic TestKit suite
area: tooling
severity: minor
files:
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - build-logic/build.gradle.kts
---

## Problem

The build-logic TestKit suite runs with `maxParallelForks = 1` because the fixtures include the real build-logic through `includeBuild` (`GradleFixture.writeSettings`). It takes about 9 minutes locally and in the CI `functional-test` job (quick task 261125-bha moved the suite into that parallel job).

## Solution

Switch the fixtures from `includeBuild` of the real build-logic to `withPluginClasspath()` or a pre-built plugin, then set `maxParallelForks > 1` on `functionalTest` in `build-logic/build.gradle.kts` (governed). Expected about 9 -> 3-4 minutes. Do it when convenient.
