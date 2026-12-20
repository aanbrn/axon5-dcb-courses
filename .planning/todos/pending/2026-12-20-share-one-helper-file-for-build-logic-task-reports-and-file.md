---
created: 2026-12-20T12:00:00.000Z
title: Share one helper file for build-logic task reports and file reads
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AskRulesCheck.kt:69-77
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt:44-52
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DependencyLicenceCheck.kt:46-54
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/NoticeCheck.kt:47-55
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/PrTemplateCheck.kt:52-60
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ToolingTableCheck.kt:49-57
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt:116-119
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ImageReferenceCheck.kt:74-81
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt:61-64
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt:106-107
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt:147-148
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:280-283
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AskRulesCheck.kt:126
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt:76
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DependencyLicenceCheck.kt:66
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/NoticeCheck.kt:67
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/PrTemplateCheck.kt:81
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/LicencePolicy.kt:114
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmConsistencyCheck.kt:60-61
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt:98-99
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GeneratedFileCheck.kt:50-51
---

## Problem

Four small helpers are copied across the build-logic tasks, against question 2 of ADR-0029. ADR-0029 audit T-72.

- Writing the task report: `AskRulesCheck.kt:69-77`, `ConfigPolicyCheck.kt:44-52`, `DependencyLicenceCheck.kt:46-54`,
  `NoticeCheck.kt:47-55`, `PrTemplateCheck.kt:52-60`, `ToolingTableCheck.kt:49-57`, `TestFixturesCheck.kt:116-119`,
  `ImageReferenceCheck.kt:78-81`, `diagrams/CheckDiagrams.kt:61-64`, `coverage/CoverageTiers.kt:280-283`.
- The error text of a JSON read: `AskRulesCheck.kt:126`, `ConfigPolicyCheck.kt:76`, `DependencyLicenceCheck.kt:66`,
  `NoticeCheck.kt:67`, `PrTemplateCheck.kt:81`, `LicencePolicy.kt:114`.
- `existing(files, path)`, the one file of a file collection: `DaemonJvmConsistencyCheck.kt:60-61`,
  `QodanaProfileCheck.kt:98-99`.
- The repository-relative path: `GeneratedFileCheck.kt:50-51`, `ImageReferenceCheck.kt:74`,
  `diagrams/CheckDiagrams.kt:106-107`, `diagrams/RenderDiagrams.kt:147-148`.

## Solution

Create `TaskReports.kt` in the root `buildlogic` package with the four helpers, and let every task use it.

Depends on "Split the build-logic packages by concern". Verification: `./gradlew :build-logic:check` (detekt, Dokka,
unit and functional tests, run in its lanes) and the root `check` with the configuration cache and isolated projects;
`scripts/qodana.sh`. Size S.
