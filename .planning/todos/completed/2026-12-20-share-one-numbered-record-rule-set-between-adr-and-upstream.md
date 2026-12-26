---
created: 2026-12-20T12:00:00.000Z
title: Share one numbered-record rule set between ADR and upstream checks
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:88
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:94-95
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:100
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:107
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:124
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:180-188
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:219-226
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt:251-258
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:40-41
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:84
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:140
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:149-150
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:205-218
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:329-347
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:364-391
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt:522-528
  - build-logic/src/main/kotlin/courses.governance.gradle.kts:184
completed: 2026-12-25
status: completed
---

## Problem

ADRs and upstream records are both numbered records, and `AdrCheck.kt` and `UpstreamRecordCheck.kt` implement the same
rules twice: `AdrCheck.kt:88`, `:94-95`, `:100`, `:107`, `:124`, `:180-188`, `:219-226`, `:251-258` equal
`UpstreamRecordCheck.kt:140`, `:149-150`, `:205`, `:207`, `:218`, `:522-528`, `:364-371`, `:384-391` (question 2 of
ADR-0029). `UpstreamRecordCheck.kt` also generates the upstream index (`:40-41`, `:84`, `:329-347`; wired at
`courses.governance.gradle.kts:184`), a second purpose its name does not state (questions 1 and 4). ADR-0029 audit T-70.

## Solution

Add an internal `NumberedRecordRules` that `AdrRules` and `UpstreamRecords` parameterise; register
`generateUpstreamIndex` as its own task with its own class, next to its check.

Depends on "Split the build-logic packages by concern". Verification: `./gradlew :build-logic:check` (detekt, Dokka,
unit and functional tests, run in its lanes) and the root `check` with the configuration cache and isolated projects;
`scripts/qodana.sh`; `./gradlew checkAdrs checkUpstreamRecords`. Size M.
