---
created: 2026-12-20T12:00:00.000Z
title: Declare one repositoryRoot extension for the convention plugins
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/courses.licences.gradle.kts:15-18
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:28-31
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts:22-25
  - backend/architecture-rules/build.gradle.kts:76-79
completed: 2026-12-25
status: completed
---

## Problem

The repository root is declared four times, in `courses.licences.gradle.kts:15-18`,
`courses.kotlin-library.gradle.kts:28-31`, `courses.architecture-tests.gradle.kts:22-25` and
`backend/architecture-rules/build.gradle.kts:76-79`, and each copy points to another for its reason (questions 2 and 3
of ADR-0029). ADR-0029 audit T-79.

## Solution

Add `val Project.repositoryRoot: Directory` to build-logic with the reason in its KDoc, and use it in all four places.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`. Size S.

## Outcome

Done in quick task 261225-usx (2026-12-25). The four declarations are gone, but the Solution above was not followed:
there is no extension. The four scripts read `layout.settingsDirectory`. Gradle gives every project the same directory
there, and the call is no longer incubating in Gradle 9.9.4. The expression of the copies still is, which is why each
needed a suppression and a comment. Gradle owns where the directory is, so an extension around one stable call would only have
added a file, an entry in the governed list and an ask rule.
