---
created: 2026-12-20T12:00:00.000Z
title: Share one major-version rule and one binary-version probe in build-logic
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt:7-8
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt:16-17
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt:63-72
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt:62-83
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt:87-88
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt:92-94
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt:48-50
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt:59-73
completed: 2026-12-25
status: completed
---

## Problem

`JavaVersionFile` (`:7-8`, `:16-17`) owns how a major version is read, but `DaemonJvmConsistencyCheck.kt:63-72` and
`VerifyNodeVersion.kt:92-94` parse it again. `VerifyNodeVersion` (`:62-83`, `:87-88`) also repeats the binary-version
probe of `VerifyFormatterBinary` (`:48-50`, `:59-73`). This breaks question 2 of ADR-0029. ADR-0029 audit T-74.

## Solution

Call the owner for the major version; make `VerifyNodeVersion` a `VerifyFormatterBinary` with an optional major check.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; `./gradlew verifyNodeVersion` with a
wrong `.nvmrc` in a functional test still failing. Size S.
