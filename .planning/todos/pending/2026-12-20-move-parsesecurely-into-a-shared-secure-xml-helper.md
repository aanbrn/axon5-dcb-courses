---
created: 2026-12-20T12:00:00.000Z
title: Move parseSecurely into a shared secure-XML helper
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaXml.kt:20
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheck.kt:88
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt:4
---

## Problem

`parseSecurely` (`governance/QodanaXml.kt:20`) is a generic hardened XML parser, but its file is named after Qodana.
`StaleSuppressionCheck.kt:88` uses it for detekt reports, and since quick task 261220-b9r `coverage/CoverageTiers.kt:4`
imports it from the `governance` package for Kover reports. The name does not state the purpose, and the coverage
package depends on governance for a helper (questions 2 and 4 of ADR-0029). ADR-0029 audit T-69.

## Solution

Rename the file to `SecureXml.kt` and move it to a package that all three users may import (the root `buildlogic`
package of shared helpers); the users import it from there.

Depends on "Split the build-logic packages by concern". Verification: `./gradlew :build-logic:check` (detekt, Dokka,
unit and functional tests, run in its lanes) and the root `check` with the configuration cache and isolated projects;
`scripts/qodana.sh`; the functional test with an XML document that declares a DOCTYPE still fails. Size S.
