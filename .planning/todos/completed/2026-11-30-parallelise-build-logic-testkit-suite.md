---
created: 2026-11-30T06:30:00.000Z
title: Parallelise the build-logic TestKit suite
area: tooling
severity: minor
files:
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - build-logic/build.gradle.kts
completed: 2026-12-02
status: completed
---

## Problem

The build-logic TestKit suite runs with `maxParallelForks = 1` because the fixtures include the real build-logic through `includeBuild` (`GradleFixture.writeSettings`). It takes about 9 minutes locally and in the CI `functional-test` job (quick task 261125-bha moved the suite into that parallel job).

## Solution

Switch the fixtures from `includeBuild` of the real build-logic to `withPluginClasspath()` or a pre-built plugin, then set `maxParallelForks > 1` on `functionalTest` in `build-logic/build.gradle.kts` (governed). Expected about 9 -> 3-4 minutes. Do it when convenient.

## Partial mitigation (2026-12-01)

Quick task 261201-u51 made the CI `functional-test` job skip the suite on a pull request that changes none of its inputs (`scripts/ci/functional-test-inputs.sh`, ADR-0010 amendment of 2026-12-01). The suite still takes about 14 minutes on every push to main and on every pull request that touches build-logic, the version catalog, the Gradle build or the job's tools, so parallelising it still pays off. The input list in the script does not change when the fixtures switch to `withPluginClasspath()`, unless they read different repository files.

## Resolution (2026-12-02)

Quick task 261201-x4k runs the suite in four forks. By default a fixture loads build-logic through `withPluginClasspath` from a frozen snapshot jar (`syncPluginUnderTest`); six tests keep `includeBuild` under a cross-fork lock, and every fixture build reads the outer dependency cache read-only through `GRADLE_RO_DEP_CACHE`. Measured locally (10-core Mac, 32 GB): one fork, cold TestKit home, 13 minutes 25 seconds for 307 tests; four forks, cold 3 minutes 41 seconds and warm 3 minutes 51 seconds for 308 tests (the canary added). The CI wall time is to be read from the first CI run that executes the suite. Details: the ADR-0010 amendment of 2026-12-02. On 2026-12-02, quick task 261202-dsd moved the daemon JVM mismatch test to the default mode, so five tests keep `includeBuild`, gave the CI job a TestKit dependency cache written from main only, and made it upload the XML results of every executed run as the `functional-test-results` artifact.
