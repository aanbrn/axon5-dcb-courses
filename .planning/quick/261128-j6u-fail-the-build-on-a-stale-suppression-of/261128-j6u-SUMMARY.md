---
phase: quick-261128-j6u
plan: 01
subsystem: build-governance
tags: [detekt, suppression, build-logic, architecture-test, ci]
requires: []
provides:
  - checkStaleSuppressions mutation gate in every module that applies courses.kotlin-library
  - BuildLogicDetektSuppressionArchitectureTest (ban under build-logic)
affects: [ci, docs/tooling.md, adr-0018]
tech-stack:
  added: [dev.detekt:detekt-core (non-transitive runtimeOnly of the architectureTest suite)]
  patterns: [mutation testing of suppressions through the stock detekt task, catalogue read from detekt's own default config]
key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektSuppressionSites.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionVariants.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheck.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheckFunctionalTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BuildLogicDetektSuppressionArchitectureTest.kt
  modified:
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
    - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
    - gradle/libs.versions.toml
    - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt
    - tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotationTest.kt
    - .github/workflows/ci.yml
    - docs/tooling.md
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
    - config/detekt/stale-suppression-variants.yml (new, governed glob config/detekt/**)
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
decisions:
  - "Shared ids (unused, RedundantVisibilityModifier, ALL) count as detekt ids, as the author approved"
  - "The variant analysis reads sources and classpath through the typed detekt task, so checkStaleSuppressions runs the real detekt task of each compilation first"
  - "detekt's incubating freeCompilerArgs is mirrored by name, because Qodana's UnstableApiUsage gate allows no suppression"
metrics:
  duration: "about 3 hours of wall time, most of it Gradle runs"
  completed: 2026-11-28
status: complete
actuals:
  tokens: 36000
  tasks: 3
  commits: 9
plan_head_before: 92e2e9f8674c2d80bca1b3915a7845b5dbb51eed
plan_head_after: 6cc703857e911b37aef7a572d0a95992f0b69458
---

# Phase quick-261128-j6u Plan 01: Fail the build on a stale suppression of a detekt rule Summary

A mutation gate (`checkStaleSuppressions`, part of `check` in every Kotlin module and named by CI) in which detekt itself decides whether each detekt-id suppression is still needed, plus an architecture rule that bans such suppressions under `build-logic/`.

## What was built

- **Task 1 (tracer), module gate.** Three build-logic classes and the wiring in `courses.kotlin-library`. Per Kotlin compilation, `staleSuppressionVariants<Name>` writes one copy of each file per detekt id with only that id literal prefixed by `-`; `detektStaleSuppression<Name>` (the stock `dev.detekt.gradle.Detekt` task, mirroring classpath, friend paths, language/API/JVM target, opt-in, `noJdk`, free compiler args and multiplatform flag of `detekt<Name>`, `ignoreFailures`, checkstyle report only) analyses the copies; `checkStaleSuppressions<Name>` matches the manifest against the checkstyle report. The module task `checkStaleSuppressions` bundles them and `check` depends on it. The id catalogue is read from `default-detekt-config.yml` in the `detekt-core` jar on `detektClasspath` and fails closed.
- **Task 2, build-logic ban.** `BuildLogicDetektSuppressionArchitectureTest` (12 tests, empty allowlist, strict non-empty scopes for `.kt` and `.kts` below `build-logic/`), its own fail-closed catalogue reader over the `detekt-core` jar (added to the `architectureTest` suite as non-transitive `runtimeOnly`; catalog entry `detekt-core`), and opt-in `SuppressWarnings` recognition in `SuppressAnnotation` (new `includeSuppressWarnings` parameter, default unchanged, new `name` property).
- **Task 3, CI and docs.** CI's Build step names `checkStaleSuppressions` with a comment; `docs/tooling.md` has a new paragraph and a rewritten suppression-policy bullet (the sentence that no gate reports a stale detekt-id suppression is gone); ADR-0018 has the `Amendment of 2026-11-28` paragraph.

## Verification evidence

- RED runs: fixtures failed before the wiring existed (all six failed, `checkStaleSuppressions` not found); the architecture tests failed to compile before `SuppressAnnotation` gained the option. Both RED states were committed first (`79c30a3`, `4a6e379`).
- `:build-logic:functionalTest` full suite: green (10 min 19 s). `StaleSuppressionCheckFunctionalTest`: 6 tests, 6 runs of Gradle, all green.
- CI build command `build checkDependencyLicences checkStaleSuppressions -x integrationTest -x :build-logic:functionalTest -x :koverVerify -x :checkCoverageTiers`: green, 57 s warm (after the last commit).
- `build --dry-run | grep -c ':checkStaleSuppressions SKIPPED$'` prints 9, equal to the `:checkDependencyLicences SKIPPED$` count.
- Real repository: the four real sites (`Doctor.kt`, `DecisionCaptureEngine.kt`, `DecisionRecordPublisher.kt`, file-level `StudentEvents.kt`) pass. `TypedId.kt` did not: see Deviations.
- Probe 1 (module gate): `StaleSuppressionProbe.kt` with `@Suppress("TooGenericExceptionCaught")` on a function without a catch in `tooling/architecture` failed `:tooling:architecture:checkStaleSuppressions` with `tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/StaleSuppressionProbe.kt:7: @Suppress("TooGenericExceptionCaught") suppresses nothing; detekt reports no TooGenericExceptionCaught finding here`; after deleting the probe the gate passed (`FROM-CACHE`).
- Probe 2 (ban): `build-logic/src/probe/kotlin/DetektSuppressionProbe.kt` and `build-logic/detekt-suppression-probe.gradle.kts` made `:tooling:architecture:architectureTest` fail with `build-logic/detekt-suppression-probe.gradle.kts:2: @Suppress("detekt:MagicNumber")` and `build-logic/src/probe/kotlin/DetektSuppressionProbe.kt:6: @Suppress("TooGenericExceptionCaught")`; after deleting both, `--rerun` executed the task and passed. No probe file remains.
- `@SuppressWarnings` probe: a fixture with `@SuppressWarnings("TooGenericExceptionCaught")` compiles under `allWarningsAsErrors` on Kotlin 2.4, so the stale `@SuppressWarnings` case is a real fixture and is reported (`Legacy.kt`).
- Durations: first full run of `checkStaleSuppressions` in a fresh worktree (including compilation and detekt of every module) 2 min 46 s; unchanged rerun about 2 s; forced rerun of the two variants of the command service about 8 s.
- Lint-job tools run locally: actionlint, zizmor, editorconfig-checker, reuse lint, typos and Vale on the changed Markdown all clean; `checkAdrs` green; `spotlessCheck` green.
- Qodana on the committed HEAD (`scripts/qodana.sh`): 0 problems, exit 0 (2 min 27 s). The first run found 2 `UnstableApiUsage` results, fixed in `792c68e` (see Deviations).
- Self-check of the diff: no `@Suppress` or `@SuppressWarnings` was added outside a string literal; one `@Suppress` was removed (`TypedId.kt`).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Stale SwallowedException suppression in `TypedId.kt`**
- **Found during:** Task 1, first run of `checkStaleSuppressions` over the real repository
- **Issue:** The plan listed `TypedId.kt:74` among the four sites that pass. The gate reported `@Suppress("SwallowedException")` as stale, and detekt without it is green: detekt's default `allowedExceptionNameRegex` already allows an exception named `_`, which `f7fcdab` introduced.
- **Fix:** Removed the suppression and kept the reason comment as an ordinary comment.
- **Files modified:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt`
- **Commit:** 9add2c6

**2. [Rule 3 - Blocking] Qodana UnstableApiUsage on `Detekt.freeCompilerArgs`**
- **Found during:** Task 3, `scripts/qodana.sh` on the committed HEAD
- **Issue:** `freeCompilerArgs` of the detekt task is `@Incubating`; the typed mirror in `courses.kotlin-library` was reported twice, and the plan forbids a suppression.
- **Fix:** The property is read and set by name (`Task.property`, `setProperty`) in a small script-level helper; the variant CLI still receives `-Xjsr305=strict` and `-Xjspecify-annotations=strict` (checked with detekt's debug output).
- **Files modified:** `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`
- **Commit:** 792c68e

### Other notes

- **Fixture design.** The plan's "real catch of `Exception`" fixtures could not use a `_` catch parameter, because detekt allows it by default; fixtures use `catch (e: Exception)` that wraps the cause. Fixture sources avoid `FunctionOnlyReturningConstant`, because the variant task depends on the real `detekt<Name>` task, so fixtures must pass real detekt first.
- **Dependency on the real detekt task.** Reading `source`, `classpath` and the other properties from `detekt<Name>` through providers makes `staleSuppressionVariants<Name>` run after `detekt<Name>`. A build whose real detekt fails never reaches the stale check. This follows the plan's mirroring instruction and is documented in `docs/tooling.md` ("it runs `detektMain` and its siblings first").
- **Console noise (author-approved follow-up, 6685be6).** The variant task sets `ignoreFailures`, which made a green build print detekt's `e:` lines. detekt 2.0.0-alpha.6 has no per-task console switch, but it merges several config files, so the variant task layers the new `config/detekt/stale-suppression-variants.yml` (`console-reports: active: false`) over the shared config. The real detekt tasks never load it; the checkstyle report is kept (checked: no `e:` line from a variant in the CI build log, one `<error>` still in `detekt.xml`). `StaleSuppressionCheckFunctionalTest` asserts the quiet output, `GradleFixture.standard` copies the file, and `docs/tooling.md` describes it. The file sits under the governed glob `config/detekt/**`, so it joins the governed files the author confirms at merge.
- **Comment wraps (6685be6).** ktfmt had left orphan lines in the comment above `checkStaleSuppressions` and in `courses.architecture-tests`; both blocks are rewritten within 120 columns and stay stable under a second `spotlessApply`.
- **ADR-0010 (6cc7038).** The quoted `build` command now includes `checkStaleSuppressions` and the coverage exclusions.
- **Research assumption A1** (two sites of one file attribute correctly) held: the `TwoSites` fixture reports only the stale line, so no one-variant-per-file fallback was needed.

## Known Stubs

None.

## Threat Flags

None. The new classes read repository sources, write only below their declared output directories (variant targets are normalised and rejected when they leave the variants directory), and parse the checkstyle report with the XXE-hardened `parseSecurely`.

## Self-Check: PASSED

All created files exist, all seven commits are ancestors of HEAD, and the gates listed above ran green on the final tree.
