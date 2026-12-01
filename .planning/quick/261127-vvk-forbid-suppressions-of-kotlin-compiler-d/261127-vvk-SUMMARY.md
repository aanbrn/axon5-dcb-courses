---
phase: quick-261127-vvk
plan: 01
subsystem: tooling
tags: [konsist, architecture-test, suppress, kotlin-compiler, gradle-inputs]
requires:
  - phase: quick-261127-va6
    provides: the measurement that no gate reports a stale compiler-diagnostic suppression
provides:
  - SuppressAnnotation, a shared parser of @Suppress annotations
  - CompilerSuppressionArchitectureTest, a rule that forbids compiler-diagnostic suppressions in Kotlin sources and scripts
  - ArchitectureScopes.kotlinSources, kotlinScripts and relativePath
  - the scannedKotlinFiles task input of architectureTest
affects: [tooling/architecture, build-logic, docs/tooling.md]
tech-stack:
  added: []
  patterns:
    - "One shared @Suppress parser over KotlinCodeView for every suppression rule"
    - "Rule scopes mirrored by a declared task input tree, pinned by sanity tests and an end-to-end probe"
key-files:
  created:
    - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt
    - tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotationTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CompilerSuppressionArchitectureTest.kt
  modified:
    - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt
    - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
    - docs/tooling.md
key-decisions:
  - "The allowlist is empty; an entry names one path and one id, needs a non-blank reason, and fails the rule once stale"
  - "scannedKotlinFiles (**/src/**/*.kt and **/*.kts, minus hidden, build and node_modules directories) is a second input tree, because a hidden-directory exclude would drop .planning/REQUIREMENTS.md from the data tree"
patterns-established:
  - "Fixture strings that hold a Kotlin source must not start with an SPDX line, because reuse lint reads the literal as a licence expression"
requirements-completed: [TEST-13]
status: complete
actuals:
  tokens: 40000
  tasks: 3
  commits: 6
plan_head_before: 0c914dfdd0820582e74b0ebd77284d6f308fd287
plan_head_after: 3c007343f51c0dbb28314767cb9a15a4ae3cdf36
duration: 20min
completed: 2026-11-28
---

# Quick 261127-vvk: Forbid suppressions of Kotlin compiler diagnostics

**A Konsist rule, `CompilerSuppressionArchitectureTest`, fails `check` on any `@Suppress` or `@file:Suppress` whose id names a Kotlin compiler diagnostic, in every Kotlin source and script, on top of a shared `SuppressAnnotation` parser.**

## Accomplishments

- `SuppressAnnotation.findIn` reads every `@Suppress` (use-site targets, `kotlin.` qualifier, multi-line, named vararg) through `KotlinCodeView`, so comments and strings never match.
- The classifier follows K2's matching: snake case in any letter case, a capitals word other than `ALL`, the single-word names `DEPRECATION`, `REDECLARATION`, `SYNTAX`, `UNSUPPORTED` in any letter case, and `warnings`, `infos`, `errors`. IntelliJ, detekt and ktlint ids stay untouched.
- Two scopes: `kotlinSources()` (Konsist project scan) and `kotlinScripts()` (a walk that skips hidden, `build` and `node_modules` directories). The vendored spike sources and the agent worktrees are not scanned. The rule is green at HEAD.
- `courses.architecture-tests` declares `scannedKotlinFiles` so an edit of a scanned file re-runs the rules instead of replaying a cached green result.
- `SuppressReasonArchitectureTest` now uses the shared parser and holds no copy of the span logic.
- `docs/tooling.md` states the ban, the reason, the enforcing rule and the allowlist exception path.

## RED output of Task 1

`:tooling:architecture:architectureTest` failed to compile with `Unresolved reference 'kotlinSources'` at CompilerSuppressionArchitectureTest.kt:42. `:tooling:architecture:test` failed with `Unresolved reference 'SuppressAnnotation'` (and `start`, `line`, `ids`, `end`) in SuppressAnnotationTest.kt. Committed as e608df9.

## Final test counts

| Class | Tests | Result |
|-------|-------|--------|
| SuppressAnnotationTest | 9 | 0 failures, 0 skipped |
| CompilerSuppressionArchitectureTest | 9 | 0 failures, 0 skipped |
| ScopeSanityArchitectureTest | 9 | 0 failures, 0 skipped |

## Scope sizes at the final HEAD

Counted with `find` using the same exclusions (hidden, `build`, `node_modules` directories pruned), not read from the scopes themselves: about 190 `.kt` files below a `src` directory (`kotlinSources()`) and 23 `.kts` scripts (`kotlinScripts()`).

## Task 2 probe (end-to-end input wiring)

With `build-logic/src/probe/kotlin/CompilerSuppressionProbe.kt` and `tooling/architecture/compiler-suppression-probe.gradle.kts` in place, `:tooling:architecture:architectureTest` ran (it was not up to date and not from the cache) and failed. Failure lines from the JUnit XML:

- `build-logic/src/probe/kotlin/CompilerSuppressionProbe.kt:2: @Suppress("UNUSED_PARAMETER") suppresses a Kotlin compiler diagnostic ...`
- `tooling/architecture/compiler-suppression-probe.gradle.kts:2: @Suppress("unchecked_cast") suppresses a Kotlin compiler diagnostic ...`

After both probes were deleted, the third run (`architectureTest` together with `:build-logic:functionalTest --tests '*TestSuitesFunctionalTest*'`) executed the task (no `FROM-CACHE` or `UP-TO-DATE` marker) and passed, and the TestKit test passed with the edited plugin. `git status --porcelain` printed no probe file.

## Task 3 probe (SuppressReason refactor)

With `tooling/architecture/src/probe/kotlin/SuppressReasonProbe.kt` in place, `SuppressReasonArchitectureTest` failed and its XML named `SuppressReasonProbe.kt:3` and no other line of the probe. The multi-line annotation with its reason on the closing line was accepted. The probe was deleted.

## Qodana

The final HEAD (3c00734) reports 0 problems. The first run, on 593f04c, reported one `ConvertToStringTemplate` in SuppressAnnotationTest.kt:78, fixed in 3c00734 without a suppression.

## Commits

| Hash | Message |
|------|---------|
| e608df9 | test(quick-261127-vvk): add failing tests for compiler-diagnostic suppressions |
| a0af2a9 | feat(quick-261127-vvk): forbid suppressions of Kotlin compiler diagnostics |
| 726f017 | feat(quick-261127-vvk): extend the compiler-suppression rule to Kotlin scripts |
| 0edb8bc | refactor(quick-261127-vvk): share the Suppress annotation parser with the reason rule |
| 593f04c | docs(quick-261127-vvk): document the ban on compiler-diagnostic suppressions |
| 3c00734 | fix(quick-261127-vvk): build the raw-string fixture with a template |

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Fixture string with an SPDX line broke reuse lint**
- **Found during:** Task 1 (first commit, pre-commit hook)
- **Issue:** A fixture source string began with `// SPDX-License-Identifier: MIT` followed by more text, which `reuse lint` read as an invalid licence expression.
- **Fix:** The fixture starts with `package fixture` instead.
- **Files modified:** CompilerSuppressionArchitectureTest.kt
- **Commit:** e608df9

**2. [Rule 1 - Bug] detekt and Dokka findings in new code**
- **Found during:** Task 1
- **Issue:** `UndocumentedPublicClass` on the `SuppressAnnotation` companion, and an unresolvable KDoc link to `kotlinScripts` before it existed.
- **Fix:** Added the companion KDoc; the Task 1 KDoc says in prose that scripts are not in the scope.
- **Commit:** a0af2a9

**3. [Rule 1 - Bug] Qodana ConvertToStringTemplate in a test fixture**
- **Fix:** built the raw-string fixture with a template. **Commit:** 3c00734

Otherwise the plan was executed as written. The Task 2 probe was run by hand with the commands of the verify chain, split into separate calls because of the worktree sandbox.

## Known Stubs

None.

## Observations for the orchestrator (not acted on)

- `SuppressReasonArchitectureTest` covers only backend and tooling. Several build-logic and script suppressions have no reason comment of their own, and in `build-logic/settings.gradle.kts` the line above `@Suppress("UnstableApiUsage")` is the SPDX header, which the rule would accept as a reason if it scanned that file.
- The `architectureTest` paragraph of `docs/tooling.md` lists only five of its rule classes.
- A stale detekt-id suppression is still reported by no gate (the other follow-up of 261127-va6).
- `:build-logic:detektMain` prints "507 compiler errors found during analysis" (task still succeeds); not caused by this change.
- `@Suppress` lookups in `:tooling:architecture:architectureTest` now run over about 190 sources and 23 scripts on every run.

## Self-Check: PASSED

All created files exist and the six commits are ancestors of HEAD.
