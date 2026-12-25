---
created: 2026-12-20T12:00:00.000Z
title: Move parseSecurely into a shared secure-XML helper
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaXml.kt:20
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt:74
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:4
completed: 2026-12-25
status: completed
---

## Problem

`parseSecurely` (`qodana/QodanaXml.kt:20`) is a generic hardened XML parser, but its file is named after Qodana.
`StaleSuppressionCheck.kt:74` uses it for detekt reports, and since quick task 261220-b9r `coverage/CoverageTiers.kt:4`
imports it from the `qodana` package for Kover reports. The name does not state the purpose, and the coverage
package depends on qodana for a helper (questions 2 and 4 of ADR-0029). ADR-0029 audit T-69.

## Solution

Rename the file to `SecureXml.kt` and move it to a package that all three users may import (the root `buildlogic`
package of shared helpers); the users import it from there. The renamed file gets its own entry in
`governance/governed-paths.txt` and its ask rule, because `QodanaXml.kt` is governed today and the root package is not.

Depends on "Split the build-logic packages by concern". Verification: `./gradlew :build-logic:check` (detekt, Dokka,
unit and functional tests, run in its lanes) and the root `check` with the configuration cache and isolated projects;
`scripts/qodana.sh`; the functional test with an XML document that declares a DOCTYPE still fails. Size S.
