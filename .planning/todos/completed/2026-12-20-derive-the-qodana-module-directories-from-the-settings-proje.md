---
created: 2026-12-20T12:00:00.000Z
title: Derive the Qodana module directories from the settings project list
area: ci
severity: minor
files:
  - settings.gradle.kts
  - qodana.yaml:3
  - qodana.yaml:24-29
  - qodana.yaml:33-45
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:201-208
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:213
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:239-251
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt:22
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt:75
completed: 2026-12-26
status: completed
---

## Problem

The module directories are owned by the `projectDir` mapping of `settings.gradle.kts`, but their build directories are
written in `qodana.yaml:33-45` and again in `courses.governance.gradle.kts:239-251`, which `checkQodanaProfile` compares
only with each other. The instruction to add a module is written twice in `qodana.yaml` (`:24-25`, `:28-29`) and once
more in the plugin comment (`courses.governance.gradle.kts:201-208`), and `qodana.yaml:3` points to the tooling page.
The task name `checkQodanaProfile` (`:213`, `QodanaProfileCheck.kt:22`, `:75`) covers one of the three files it checks.
This breaks questions 2, 3 and 4 of ADR-0029. ADR-0029 audit T-62.

## Solution

Derive the expected build directories from the included projects in the check, so `qodana.yaml` is the single written
list and the plugin holds none; keep the add-a-module instruction once; drop the pointer; rename the task and class to
`checkQodanaConfiguration` and `QodanaConfigurationCheck`.

Verification: the functional test fails when a planted project's directory is missing from `qodana.yaml`; `./gradlew
check` with the configuration cache and isolated projects; `scripts/qodana.sh`. Size M.

## Outcome

Closed in quick task 261226-isz on 2026-12-26.

- The governance plugin takes the build directories from the directories of the projects that `settings.gradle.kts`
  includes (`allprojects`) and of the included builds (`gradle.includedBuilds`). It holds no list, so `qodana.yaml` is
  the one written list, and its path entries did not change.
- An included build, `build-logic` today, adds its `build`, `.gradle` and `.kotlin` directories, the last two because
  Gradle and the Kotlin plugin keep their caches at the root of a build. A project of the main build adds `build` alone.
- `QodanaConfigurationCheckFunctionalTest` proves it with a planted project, which fails the check until `qodana.yaml`
  lists its build directory, and a planted included build, whose three directories the failure names. Both tests failed
  on the old plugin.
- The task and class are `checkQodanaConfiguration` and `QodanaConfigurationCheck`.
- The instruction for a new module stands once, beside the `All` entry of `qodana.yaml`, and the file no longer points
  to `docs/tooling.md`.
