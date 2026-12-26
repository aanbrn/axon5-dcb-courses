---
created: 2026-12-20T12:00:00.000Z
title: Rename courses.kotlin-library to courses.kotlin-jvm and move its gates out
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:59-189
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:69
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:191-232
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:201
  - tooling/doctor/build.gradle.kts:2
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts:5
  - governance/governed-paths.txt:225
---

## Problem

`courses.kotlin-library` is applied to applications and tools too (`tooling/doctor/build.gradle.kts:2`,
`courses.test-suites.gradle.kts:5`), so "library" does not state its purpose (question 4 of ADR-0029). It also owns two
gates with their own reasons to change: the stale-suppression mechanism of `checkStaleSuppressions` (`:59-189`, task at
`:69`) and `checkTestFixtures` (`:191-232`, task at `:201`) (question 1). ADR-0029 audit T-66.

## Solution

The author decided on 2026-12-20: rename the plugin to `courses.kotlin-jvm`. Move the detekt wiring and the
stale-suppression gate into a `courses.detekt` plugin that `courses.kotlin-jvm` applies, and move `checkTestFixtures`
next to the test wiring in `courses.test-suites`. Update every `plugins {}` block, the governed list entry
(`governance/governed-paths.txt:225`), ADR-0041 and the map documents.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; `./gradlew checkClaudeGovernanceSettings` for the
governed list. The plugin is a governed path: the pull request needs the label. Size M.
