---
created: 2026-12-20T12:00:00.000Z
title: Give the excluded-directory list of the build one owner
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/courses.root.gradle.kts:22
  - build-logic/src/main/kotlin/courses.root.gradle.kts:40-43
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:44
  - build-logic/src/main/kotlin/courses.root.gradle.kts:260
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts:10-12
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts:39
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts:53
  - backend/architecture-rules/build.gradle.kts:91
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt:105-107
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt:59
---

## Problem

The directories that the build's file scans exclude are written in `courses.root.gradle.kts:22` and `:40-43` and again
as `scanExcludes` in `courses.governance.gradle.kts:44`; the copies have already drifted (`.gsd`, `gradle-user-home` and
`profile-out*` are missing from the governance scans). Parts of the list are written too in
`courses.root.gradle.kts:260` (the diagram files), `courses.architecture-tests.gradle.kts:10-12`, `:39` and `:53` (the
inputs of the architecture tests), `backend/architecture-rules/build.gradle.kts:91` (the inputs of the catalogue
generator) and `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt:105-107`,
whose script walk skips the same directories as the tree of `courses.architecture-tests.gradle.kts:39`. `ScopeSanityArchitectureTest.kt:59` restates the rule that it
skips hidden and `build` directories. This breaks
question 2 of ADR-0029. ADR-0029 audit T-67.

## Solution

Keep the list in one build-logic constant that every build script that holds the list reads. `:code-rules` cannot read
it, so the plan of this todo decides how its copy is kept equal.

Depends on "Split courses.root into one convention plugin per concern". Verification: `./gradlew :build-logic:check`
(detekt, Dokka, unit and functional tests, run in its lanes) and the root `check` with the configuration cache and
isolated projects; `scripts/qodana.sh`. Size S.
