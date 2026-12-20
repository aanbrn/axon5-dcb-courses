---
created: 2026-12-20T12:00:00.000Z
title: Split the build-logic packages by concern
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:3-7
  - build-logic/src/main/kotlin/courses.licences.gradle.kts:2
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersions.kt:2
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/VerifyNodeVersion.kt:2
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt:2
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/
---

## Problem

The package `io.github.aanbrn.courses.buildlogic.governance` mixes document checks, Qodana policy, detekt gates and the
licence policy, and some of its types are applied by `courses.kotlin-library` (`courses.kotlin-library.gradle.kts:3-7`)
and `courses.licences` (`courses.licences.gradle.kts:2`), not by the governance plugin. The root package mixes the
compose generator (`ComposeVersions.kt:2`), formatter guards (`VerifyNodeVersion.kt:2`), the test-suite input
(`ContainerImageArguments.kt:2`) and shared helpers. Neither package name states one purpose (questions 1 and 4 of
ADR-0029). ADR-0029 audit T-63.

## Solution

Create sub-packages `detekt`, `qodana`, `licences`, `documents`, `compose` and `formatting`, and keep only shared
helpers in the root package; move the functional tests along. Run this first among the build-logic todos, because they
name the packages it creates.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; `PackageCycleArchitectureTest` of
`:code-rules` (no ring). Size M.
