---
created: 2026-12-20T12:00:00.000Z
title: Guard the container-image property contract between build-logic and test-support
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt:18-20
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt:43-44
  - backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt:14
  - backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt:17
  - backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt:20
  - gradle/libs.versions.toml:34
  - gradle/libs.versions.toml:37-38
completed: 2026-12-25
status: completed
---

## Problem

The system property names `courses.image.<name>` and `courses.axonserver.external` are the contract between
`ContainerImageArguments` (build-logic, `:43-44`) and `ContainerImages` (`:test-support`, `:14`, `:17`, `:20`); they are
spelled in two builds with no test that ties them (question 2 of ADR-0029). The catalog comment at
`gradle/libs.versions.toml:34`, `:37-38` restates today's members of `NON_COMPOSE_IMAGES` and what `checkDiagrams`
compares, which those owners hold. The KDoc about `ryuk` was corrected by quick task 261220-b9r (`:18-20`). ADR-0029
audit T-76.

## Solution

Add a functional or integration test that feeds the provider's arguments to `ContainerImages` and asserts each image is
read, or keep the names in a shared case list both test suites read. Reduce the catalog comment to the entry format and
cite the consumers.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; `./gradlew :test-support:check`; an
integration test run that starts the containers. Size S.
