---
created: 2026-12-05T03:18:08.363Z
title: Reject testFixtures consumed from production configurations
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - .planning/quick/261205-dbi-move-the-tooling-modules-to-flat-project/261205-dbi-PLAN.md
---

## Problem

The project shares test helpers through Java Test Fixtures (ADR-0010). Nothing stops a build script from consuming a
project's test fixtures from a production configuration. On 2026-12-05 the first plan of quick task 261205-dbi put the
shared architecture helpers (`ArchitectureScopes`, `KotlinCodeView`, `SuppressAnnotation`) into the test fixtures of
`:code-rules` and wired the catalogue generator in `main` of `:architecture-rules` through
`implementation(testFixtures(project(":code-rules")))`. It also needed a Dokka workaround because `:code-rules` would
have had an empty `main`. The author caught it in review and moved the helpers to `main`: they are a small library for
reading Kotlin sources used by both the rules and the generator, not test helpers, and production code must not depend
on test fixtures. A rule would have caught both signs automatically.

## Solution

Add a check, as a quick task right after 261205-dbi:

- `testFixtures(...)` may only be consumed from test configurations: `testImplementation` and the other configurations
  of the JVM test suites (`integrationTestImplementation`, `architectureTestImplementation`, ...) and
  `testFixturesApi`/`testFixturesImplementation`. A production configuration (`implementation`, `api`, `compileOnly`,
  `runtimeOnly` and the like) that resolves a test-fixtures capability fails the build.
- Optionally flag a project whose `testFixtures` source set holds code while its `main` source set is empty.

Choose between a check in `build-logic` (inspecting resolved configurations for the test-fixtures capability, which also
catches dependencies declared without the `testFixtures(...)` helper) and a Konsist rule over `*.gradle.kts`; record the
choice. Prove the rule with a probe that fails on a production configuration consuming test fixtures and passes on the
current build. No suppressions.
