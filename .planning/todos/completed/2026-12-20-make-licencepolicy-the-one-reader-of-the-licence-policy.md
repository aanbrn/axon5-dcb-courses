---
created: 2026-12-20T12:00:00.000Z
title: Make LicencePolicy the one reader of the licence policy
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt:97-107
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt:61-71
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt:87
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt:102
completed: 2026-12-25
status: completed
---

## Problem

`LicencePolicy` (`LicencePolicy.kt:97-107`) reads `governance/dependency-licences.json`, but `NoticeCheck` reads the
same file again (`NoticeCheck.kt:61-71`, `:87`), and the path constant is written again in
`DependencyLicenceCheck.kt:102`. This breaks question 2 of ADR-0029. ADR-0029 audit T-73.

## Solution

Add `LicencePolicy.exceptionArtifacts` for what `NoticeCheck` needs, and keep one path constant.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; `./gradlew checkNotice
checkDependencyLicences`. Size S.
