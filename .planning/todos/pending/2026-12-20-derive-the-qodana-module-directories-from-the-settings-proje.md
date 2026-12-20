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
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:186-193
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:199
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:225-237
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt:21
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt:74
---

## Problem

The module directories are owned by the `projectDir` mapping of `settings.gradle.kts`, but their build directories are
written in `qodana.yaml:33-45` and again in `courses.governance.gradle.kts:225-237`, which `checkQodanaProfile` compares
only with each other. The instruction to add a module is written twice in `qodana.yaml` (`:24-25`, `:28-29`) and once
more in the plugin comment (`courses.governance.gradle.kts:186-193`), and `qodana.yaml:3` points to the tooling page.
The task name `checkQodanaProfile` (`:199`, `QodanaProfileCheck.kt:21`, `:74`) covers one of the three files it checks.
This breaks questions 2, 3 and 4 of ADR-0029. ADR-0029 audit T-62.

## Solution

Derive the expected build directories from the included projects in the check, so `qodana.yaml` is the single written
list and the plugin holds none; keep the add-a-module instruction once; drop the pointer; rename the task and class to
`checkQodanaConfiguration` and `QodanaConfigurationCheck`.

Verification: the functional test fails when a planted project's directory is missing from `qodana.yaml`; `./gradlew
check` with the configuration cache and isolated projects; `scripts/qodana.sh`. Size M.
