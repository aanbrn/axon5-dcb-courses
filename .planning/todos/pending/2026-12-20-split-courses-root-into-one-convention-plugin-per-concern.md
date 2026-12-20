---
created: 2026-12-20T12:00:00.000Z
title: Split courses.root into one convention plugin per concern
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/courses.root.gradle.kts:21-232
  - build-logic/src/main/kotlin/courses.root.gradle.kts:234-245
  - build-logic/src/main/kotlin/courses.root.gradle.kts:235
  - build-logic/src/main/kotlin/courses.root.gradle.kts:247-281
  - build-logic/src/main/kotlin/courses.root.gradle.kts:287-295
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:106-107
  - build.gradle.kts:3
---

## Problem

`courses.root` (applied at `build.gradle.kts:3`) wires four concerns: Spotless and its formatter guards (`:21-232`), the
compose versions generator (`:234-245`), the diagrams (`:247-281`) and `updateDaemonJvm` (`:287-295`). The checks of two
of these live elsewhere (`:235`; `courses.governance.gradle.kts:106-107`), so a generator and its check are in different
plugins. This breaks questions 1 and 4 of ADR-0029. ADR-0029 audit T-65.

## Solution

Split into `courses.formatting`, `courses.diagrams` and `courses.compose-versions` (generator and check together), and
put the daemon JVM generator next to its check; the root build applies them.

Depends on "Split the build-logic packages by concern". Verification: `./gradlew :build-logic:check` (detekt, Dokka,
unit and functional tests, run in its lanes) and the root `check` with the configuration cache and isolated projects;
`scripts/qodana.sh`. Size M.
