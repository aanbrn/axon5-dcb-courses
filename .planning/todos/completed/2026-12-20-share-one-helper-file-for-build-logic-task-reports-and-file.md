---
created: 2026-12-20T12:00:00.000Z
title: Share one helper file for build-logic task reports and file reads
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt:69-77
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt:44-52
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt:42-50
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt:45-53
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt:55-63
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheck.kt:49-57
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt:116-119
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ImageReferenceCheck.kt:74-81
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt:57-60
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt:103-104
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt:147-148
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt:35-38
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageSummary.kt:31-34
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/RecordProblem.kt:26-27
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/GenerateUpstreamIndex.kt:40-43
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersions.kt:108-111
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheck.kt:53-56
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt:49-52
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt:55-58
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt:90-96
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheck.kt:53-56
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt:55-58
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt:61-64
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionManifest.kt:44-45
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt:126
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ConfigPolicyCheck.kt:76
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt:62
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt:84
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt:120
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt:61-62
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt:99-100
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheck.kt:50-51
completed: 2026-12-30
status: completed
---

## Problem

Four small helpers are copied across the build-logic tasks, against question 2 of ADR-0029. ADR-0029 audit T-72.

- Writing the task report: `ClaudeSettingsGovernanceCheck.kt:69-77`, `ConfigPolicyCheck.kt:44-52`, `DependencyLicenceCheck.kt:42-50`,
  `NoticeCheck.kt:45-53`, `PrTemplateCheck.kt:55-63`, `ToolingTableCheck.kt:49-57`, `TestFixturesCheck.kt:116-119`,
  `ImageReferenceCheck.kt:78-81`, `diagrams/CheckDiagrams.kt:57-60`, `coverage/CoverageTiersCheck.kt:35-38`,
  `coverage/CoverageSummary.kt:31-34`, `documents/RecordProblem.kt:26-27`, `documents/GenerateUpstreamIndex.kt:40-43`,
  `images/ComposeVersions.kt:108-111`, `generatedfiles/GeneratedFileCheck.kt:53-56`,
  `formatting/VerifyFormatterBinary.kt:49-52`, `formatting/VerifyNodeVersion.kt:55-58`,
  `qodana/QodanaConfigurationCheck.kt:90-96`, `buildscripts/BuildScriptLintCheck.kt:53-56`,
  `daemonjvm/DaemonJvmConsistencyCheck.kt:55-58`, `detekt/StaleSuppressionCheck.kt:61-64`,
  `detekt/StaleSuppressionManifest.kt:44-45`.
- The error text of a JSON read: `ClaudeSettingsGovernanceCheck.kt:126`, `ConfigPolicyCheck.kt:76`, `DependencyLicenceCheck.kt:62`,
  `PrTemplateCheck.kt:84`, `LicencePolicy.kt:120`.
- `existing(files, path)`, the one file of a file collection: `DaemonJvmConsistencyCheck.kt:61-62`,
  `QodanaConfigurationCheck.kt:99-100`.
- The repository-relative path: `GeneratedFileCheck.kt:50-51`, `ImageReferenceCheck.kt:74`,
  `diagrams/CheckDiagrams.kt:103-104`, `diagrams/RenderDiagrams.kt:147-148`.

## Solution

Create `TaskReports.kt` in the root `buildlogic` package with the four helpers, and let every task use it.

Depends on "Split the build-logic packages by concern". Verification: `./gradlew :build-logic:check` (detekt, Dokka,
unit and functional tests, run in its lanes) and the root `check` with the configuration cache and isolated projects;
`scripts/qodana.sh`. Size S.

## Outcome

Closed in quick task 261229-x4w on 2026-12-30.

- The helpers are two files, because reports and file reads change for different reasons. `ProblemReport.kt` holds
  `reportProblems` and `failOnProblems`, and `InputFiles.kt` holds `requiredFile` and `parseJson`. Both are governed.
- The repository-relative path got no helper. The four copies became `relativeTo(...).invariantSeparatorsPath` of the
  Kotlin standard library, which the convention plugins already used. A fifth, in `StaleSuppressionVariants`, which
  the list above misses, uses `invariantSeparatorsPathString` for the same purpose.
- Tasks that write a text of their own keep their own write: `CoverageSummary`, `GenerateUpstreamIndex`,
  `ExportUpstreamRecords`, `ComposeVersions`, `GeneratedFileCheck`, `VerifyFormatterBinary`, `VerifyNodeVersion`,
  `QodanaConfigurationCheck`, `DaemonJvmConsistencyCheck` and `StaleSuppressionManifest`. They share no form that could
  drift apart.
- `LicencePolicy` had a further copy of the failure form, which the list above misses.
