---
phase: quick-261127-8xv
plan: 01
subsystem: build-quality
tags: [detekt, type-resolution, gradle, build-logic, quality-gates]
requires: []
provides:
  - "check depends on detekt<Compilation> for every Kotlin compilation of the main build and of build-logic"
  - "zero findings in every type-resolved detekt task"
affects: [courses.kotlin-library, build-logic/build.gradle.kts, config/detekt/detekt.yml]
tech-stack:
  added: []
  patterns:
    - "detekt<Compilation> wired into check by name with tasks.named, from kotlin.target.compilations.configureEach"
    - "plain detekt task emptied with source.setFrom()"
key-files:
  created:
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounterTest.kt
  modified:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
    - build-logic/build.gradle.kts
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
    - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
    - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/LicencePolicy.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/DiagramsFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheckFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
    - config/detekt/detekt.yml
    - docs/tooling.md
key-decisions:
  - "SpreadOperator gets the 12-entry test-path exclusion (detekt's own default exempts tests); production keeps the rule"
  - "Constructor injection in Spring test classes, not ignoreLateinitVar"
  - "Data classes for value holders, not a LongParameterList change"
  - "Plain detekt task emptied (NO-SOURCE), neither unwired nor turned into an aggregate"
  - "Wiring by compilation name with tasks.named, so a plugin rename fails configuration"
  - "build-logic detektMain limited with setSource(src/main/kotlin) (variant 1; the exclusion-spec fallback was not needed)"
requirements-completed: [TEST-13, TEST-10, INFRA-12]
duration: 75min
completed: 2026-11-27
status: complete
estimate:
  tokens: 110000
  raw_tokens: 110000
  tasks: 3
  confidence: low
actuals:
  tokens: 40000
  tasks: 3
  commits: 3
plan_head_before: 097d1ce175c519e65189545a7867f164d19c9386
plan_head_after: 8bcda5d1da82c6c09b2ff74af4fac0f7ce51fb99
---

# Phase quick-261127-8xv Plan 01: Type-resolved detekt as a real gate Summary

`check` now depends on the type-resolved detekt task of every Kotlin compilation (`detektMain`, `detektTest`,
`detektTestFixtures`, `detektComponentTest`, `detektIntegrationTest`, `detektArchitectureTest`, and build-logic's
`detektFunctionalTest`), and the 60 findings that had accumulated unseen are fixed in code, with no suppression, no
baseline and no rule weakened beyond the justified SpreadOperator test exclusion.

## Tasks

| Task | Commit | Scope |
|------|--------|-------|
| 1 (tracer) | 0335d1d | Main build: 10 findings fixed, AttemptCounterTest written first |
| 2 | abd096f | build-logic: 50 findings resolved, type-resolved detekt gated in its `check` |
| 3 | 8bcda5d | `courses.kotlin-library` wires `check` for every module; TestKit probes; docs |

## Finding counts (before at base 097d1ce, and after)

| Task | Before | After |
|------|--------|-------|
| `:contracts-kernel:detektMain` | 1 | 0 |
| `:command-service:detektMain` | 2 | 0 |
| `:command-service:detektComponentTest` | 7 | 0 |
| `:build-logic:detektMain` | 13 (8 generated + 5 hand-written) | 0 |
| `:build-logic:detektFunctionalTest` | 37 | 0 |

## Decisions Made

- **SpreadOperator in tests: test-path exclusion.** detekt 2.0.0-alpha.6's own default config exempts `**/test/**` and the
  other default test source sets from this performance rule. `config/detekt/detekt.yml` gets the same 12-entry list the
  four existing rules use (detekt defaults plus `*FunctionalTest.kt`, `componentTest`, `integrationTest`,
  `architectureTest`). Production keeps the rule: the one production spread (`CommandServiceApplication`) is fixed in
  code, and `GradleFixture.kt` stays checked, so its spread is fixed in code too (`withArguments(List)`).
- **VarCouldBeVal on injected fields: constructor injection.** Spring's JUnit extension injects through an
  `@Autowired` constructor; six beans keep it within LongParameterList (`Environment` is read through
  `applicationContext.environment`).
- **LongParameterList on value holders: `data class`** for `IndexRow` and `ValidatedRecord` (detekt exempts data
  classes by default); identity comparison keeps working.
- **Plain `detekt` task: no sources** (`source.setFrom()`). Every directory it had been widened to is a Kotlin
  compilation with its own type-resolved task, so nothing is analysed twice. It is not an aggregate of the other tasks
  (`dependsOn` from a task with an action is the Gradle anti-pattern).
- **Wiring by compilation name, fail closed.** `tasks.named("detekt" + compilationName.capitalised)` inside
  `kotlin.target.compilations.configureEach`; a plugin rename fails configuration instead of silently dropping the gate.
- **build-logic generated sources: variant 1.** `detektMain` is limited with `setSource(src/main/kotlin)`, the same root
  Dokka documents. The exclusion-spec fallback was not needed: narrowing the source produced no new findings in the
  precompiled scripts. The 450 "compiler errors found during analysis" notice of detekt is the same with and without the
  narrowing (precompiled-script accessors are not resolvable in its analysis); it predates this change.
- **No ADR amendment.**

## Negative checks (uncommitted, reverted)

1. build-logic: `NegativeProbe.kt` with `"%04d".format(number)`; `:build-logic:check -x :build-logic:functionalTest`
   ended with `> Task :build-logic:detektMain FAILED` and `... uses implicitly default locale for string formatting.
   [ImplicitDefaultLocale]`. The probe was deleted; `git status --short` listed no `NegativeProbe.kt`.
2. `:contracts-kernel`: the same probe; `:contracts-kernel:check` ended with `> Task :contracts-kernel:detektMain
   FAILED` and `[ImplicitDefaultLocale]`. Deleted; clean tree.

## Patterns later plans must follow

- Spring test classes inject through an `@Autowired` constructor, at most six parameters (ktfmt formats it as
  `class X` / `@Autowired` / `constructor(` on separate lines).
- Service `main` functions call the array overload `SpringApplication.run(arrayOf(Application::class.java), args)`.
- `String.format` / `"...".format(...)` takes an explicit locale (`Locale.ROOT`); hex digests use `HexFormat`.
- Value holders with many properties are `data class`es.
- A new Kotlin compilation (suite, fixtures) is gated automatically; no detekt source widening is needed.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Verify gate `@Autowired constructor` is incompatible with ktfmt**
- **Found during:** Task 1
- **Issue:** the plan's grep gate `grep -c '@Autowired constructor' ... -ge 1` cannot hold, because ktfmt
  (Spotless) rewrites `class X @Autowired constructor(` to separate `@Autowired` and `constructor(` lines, and
  `spotlessCheck` is part of the same verification.
- **Fix:** kept the ktfmt layout; the intent of the gate (no `lateinit`, constructor injection) is verified by the
  `lateinit` count of 0 and an `@Autowired` count of 1.
- **Files modified:** none beyond the plan.
- **Commit:** 0335d1d

Otherwise the plan was executed as written.

## Known Stubs

None.

## Threat Flags

None. No network, auth or schema surface was added.

## Verification

- `mise x -- ./gradlew build -x :build-logic:functionalTest` passed (every module's `check` ran its type-resolved
  detekt tasks; the plain `detekt` tasks reported NO-SOURCE).
- The detekt command over all type-resolved tasks of the main build and build-logic passed.
- Targeted TestKit classes passed (Diagrams, AdrCheck, UpstreamRecordCheck, DependencyLicenceCheck, CiMavenMirror;
  QualityGates, TestSuites, Conventions, ContainerImageInputs), and the whole `:build-logic:functionalTest` suite passed
  (BUILD SUCCESSFUL in 7m 33s) on the final commit.
- `checkDiagrams`, `checkAdrs`, `checkUpstreamRecords`, `checkDependencyLicences`, `checkBuildScripts` and
  `spotlessCheck` passed on the real repository.
- Suppression count is still 5 (none added); no baseline file exists.
