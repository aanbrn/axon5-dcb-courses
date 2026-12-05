---
phase: quick-261205-dbi
plan: 01
subsystem: build
tags: [gradle, project-naming, architecture-rules, konsist, adr-0009]
requires:
  - phase: quick-261205-cel
    provides: ADR-0009 amendment of 2026-12-05 that decided the flat names and the regrouping of tooling/
provides:
  - "Flat Gradle project names for every project, no :tooling project"
  - ":test-support in backend/test-support, :architecture-rules in backend/architecture-rules, :code-rules in tooling/code-rules, :doctor in tooling/doctor"
  - "BackendScopes (backend tables) split from ArchitectureScopes (repository-wide tables)"
affects: [phase-3-command-service, query-service, bff, ci-path-filters]
status: complete
plan_head_before: 538b4bc588e4faae314bf3e60a0bd3b5e335f069
plan_head_after: 2a84ea732220c7fef756b42a9de975f9143ec3d7
commits: 4
actuals:
  tokens: 28000
  tasks: 3
  commits: 4
tech-stack:
  added: []
  patterns:
    - "Flat project name plus projectDir for every nested directory"
    - "Helpers for reading Kotlin sources live in main of :code-rules and are consumed with project dependencies, never test fixtures"
key-files:
  created:
    - tooling/code-rules/build.gradle.kts
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BackendScopeSanityArchitectureTest.kt
  modified:
    - settings.gradle.kts
    - build.gradle.kts
    - qodana.yaml
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
    - docs/adr/0009-repository-layout-and-project-naming.md
key-decisions:
  - "AD-1 helpers in main of :code-rules; :architecture-rules reaches them with compileOnly + runtimeOnly (D-21) and architectureTestImplementation project dependencies"
  - "PD-1 backend tables split into BackendScopes"
requirements-completed: [DOC-03, TEST-12]
---

# Phase quick-261205-dbi Plan 01: Move the tooling modules to flat project names Summary

Every Gradle project now has a flat name mapped with `projectDir` (`./gradlew projects` lists 11 projects and none under `:tooling`), the architecture module is split into `:architecture-rules` (backend) and `:code-rules` (tooling) with the shared Kotlin-reading helpers in the `main` of `:code-rules`, and the test library lives in `backend/test-support`.

## What changed

- Task 1 (943242b): `tooling/test-support` moved to `backend/test-support` (`:test-support`); `:tooling:doctor` became `:doctor` (directory unchanged); `settings.gradle.kts`, the command service's integration dependency, the Qodana exclude pair, the root Kover comment, `ContainerImageArguments` KDoc and the tooling-package rule (`supportModules()`) follow.
- Task 2 (b74b103): `tooling/architecture` split by `git mv` into `backend/architecture-rules` and `tooling/code-rules`; `BackendScopes` and `BackendScopeSanityArchitectureTest` created; detekt-core jar moved from the `courses.architecture-tests` convention to `tooling/code-rules/build.gradle.kts`; Qodana pair, `DetektSuppressionSites` KDoc, libs.versions comment, governed-paths comment and the two script tests follow; ADR-0009 updated (Shared helpers corrected in place, scope split recorded, Confirmation).
- Task 3 (1e8c95c): ADR-0009 current-state text, ADR-0004/0010/0011/0026, `docs/tooling.md`, UP-0007 and the verify-touched-modules skill name the new modules; the source todo is in `.planning/todos/completed/` (closed with `gsd-tools query todo.complete`).
- Fix (2a84ea7): Qodana reported `UnnecessaryModuleDependencyInspection` for the `architecture-rules` test source set on `code-rules.main`; see Deviations.

## Decisions (AD-1, PD-1 to PD-9)

| ID | What was done and where |
|----|-------------------------|
| AD-1 | `ArchitectureScopes`, `KotlinCodeView`, `SuppressAnnotation` in `tooling/code-rules/src/main/kotlin/.../coderules`; their two unit tests in `src/test`. `:code-rules` has no test fixtures; nothing depends on test fixtures of it. `:architecture-rules` uses `compileOnly(project(":code-rules"))` + `runtimeOnly(project(":code-rules"))` for the generator in `main` (notation differs from the plan, see Deviations) and `architectureTestImplementation(project(":code-rules"))` for its rules. ADR-0009 Shared helpers bullet corrected in place and updated again in the fix commit. |
| PD-1 | Backend tables, `TEST_SUPPORT_ROOT`, `ARCHITECTURE_RULES_ROOT`, `supportModules()` in `BackendScopes` (main of `:architecture-rules`); repository-wide members stay in `ArchitectureScopes`. `ScopeSanityArchitectureTest` split 5/4 (`BackendScopeSanityArchitectureTest` with 5 methods, original names). ADR-0009 updated. |
| PD-2 | Package `io.github.aanbrn.courses.coderules` in all 11 files of `:code-rules`; `:architecture-rules` keeps `...architecture` and `...architecture.catalogue`; main class of `generateCatalogues` unchanged. |
| PD-3 | `SliceArchitectureTest` "the command service imports no tooling package" reads `BackendScopes.supportModules()` (`tooling/`, `backend/test-support`, `backend/architecture-rules`); test name unchanged; the package-set gate shows `architecture`, `architecture.catalogue`, `doctor`, `testsupport`, `coderules` present. |
| PD-4 | `architectureTestRuntimeOnly(libs.detekt.core) { isTransitive = false }` with its comment moved to `tooling/code-rules/build.gradle.kts`; removed from `courses.architecture-tests`, whose opening comment now says each module applying the plugin scans the whole repository. |
| PD-5 | `:test-support` and `:architecture-rules` stay out of the root Kover aggregation; the comment in `build.gradle.kts` says so. |
| PD-6 | ADR-0002, ADR-0018 kept as dated evidence (see below); other docs renamed in place. |
| PD-7 | Post-merge step for the orchestrator (below); the main checkout was not touched. |
| PD-8 | `:code-rules:check` run early: detekt, stale-suppression, Dokka (`failOnWarning`) and Kover accepted the moved `main` code with no finding. The only code-adjacent change was turning three cross-module KDoc links (`[KotlinCodeView]`) in `:architecture-rules` main into code spans, as PD-8 prescribes. |
| PD-9 | Every post-move comparison diffed the executed test names against the 161-line baseline; no difference. |

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Qodana finding on the first Qodana run (exit 255, 1 problem)**
- **Found during:** final Qodana gate after Task 3.
- **Issue:** `UnnecessaryModuleDependencyInspection`: module `architecture-rules.test` sources do not depend on `code-rules.main`. `implementation(project(":code-rules"))` (AD-1 notation) leaks into the built-in `test` suite, whose tests do not name the helpers.
- **Fix:** declared the generator's dependency as `compileOnly(project(":code-rules"))` plus `runtimeOnly(project(":code-rules"))`, the repository's own pattern for this case (D-21, as `:command-service` does for `:serialization-jackson`). The semantics of AD-1 are unchanged (plain project dependency, no test fixtures, helpers in `main`); only the Gradle notation of the one declaration differs from the literal `implementation(...)` that AD-1 and the plan's Task 2 gate name. ADR-0009's Shared helpers bullet states the actual notation. **The author should confirm this notation**: it departs from the literal text of a locked decision.
- **Files modified:** `backend/architecture-rules/build.gradle.kts`, `docs/adr/0009-repository-layout-and-project-naming.md`
- **Commit:** 2a84ea7

**2. [Rule 3 - Blocking] Duplicate declarations that the plan's single-declaration gate caught**
- **Found during:** Task 2 verify.
- **Issue:** `MessageArchitectureTest` carried a private copy of `DIAGNOSTICS_PACKAGE` (same value as the scope table), and `TestNamingArchitectureTest` a private `sourceSetOf(KoClassDeclaration)` wrapper whose name matched the scope helper `sourceSetOf(`.
- **Fix:** the test now reads `BackendScopes.DIAGNOSTICS_PACKAGE` and the copy is deleted; the wrapper is renamed `sourceSetOfClass`. Behaviour and test names are unchanged.
- **Commit:** b74b103

**3. [Rule 3 - Blocking] Two stale or inapplicable strings**
- The detekt-core error message and a KDoc line in `BuildLogicDetektSuppressionArchitectureTest` named `courses.architecture-tests` as the source of the jar; they now name the build script of `:code-rules`.
- The Task 2 verify gate `j ':tooling:architecture' = 2` ("closing paragraph left for Task 3") is stale once Task 3 lands (the count is 0); the Task 3 gate (`c ... = 0`) supersedes it. The Task 2 gates `implementation(project(":code-rules"))` count 1 and the ADR phrase check were adapted to the compileOnly/runtimeOnly notation locally.

The plan expected three commits; there are four because of deviation 1.

## References deliberately kept

- ADR-0002: records the commands of a CodeQL experiment on the removed convention-sample project at those paths (dated evidence).
- ADR-0018: records a probe suppression placed in the old architecture module (dated evidence).
- ADR-0009: the amendment's own record of the rename (`:tooling:*` to flat names, `tooling/test-support`, `tooling/architecture` as the sources of the moves).

## Verification

Every command ran through `mise x --` from the worktree root, with `--console=plain` for Gradle.

| Command | Result | Commit |
|---------|--------|--------|
| Task 1 verify block: `spotlessCheck :build-logic:check`; `build :command-service:integrationTest --rerun`; `:koverVerify :checkCoverageTiers`; `:tooling:architecture:architectureTest :tooling:architecture:test --rerun` with name diff against the baseline; `projects`/`doctor --dry-run` and the declaration gates; `editorconfig-checker`; `reuse lint` | all BUILD SUCCESSFUL, name diff empty, `T1 OK` | 943242b (ran on the committed content) |
| `:code-rules:check` (PD-8) | BUILD SUCCESSFUL (detekt, stale-suppression, Dokka, Kover, tests, architectureTest) | working tree of b74b103 |
| Task 2 verify block: `spotlessCheck :build-logic:check`; `build :command-service:integrationTest --rerun`; `:koverVerify :checkCoverageTiers`; `:architecture-rules:architectureTest :architecture-rules:test :code-rules:architectureTest :code-rules:test --rerun`; baseline diff over both modules; counts 86 / 32 / 13 / 30; `:architecture-rules:generateCatalogues` with `git diff --exit-code -- docs/catalogues`; flat project list; single-declaration gates; both script tests (176 passed); shellcheck; Vale 0/0/0; typos; shape-check `FAIL (4)` with both PASS lines; added-line width; editorconfig; reuse | BUILD SUCCESSFUL, name diff empty, counts exact, catalogues unchanged, `T2 OK` | b74b103 content, rerun on 2a84ea7 content (`:architecture-rules` build script and ADR-0009 differ) with the one stale gate removed |
| Task 3 verify block: `checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest`; old-path grep leaves only ADR-0002, ADR-0009, ADR-0018; link and file checks; Vale 0 errors 0 warnings on 7 files; typos; shape-check verdicts unchanged (ADR-0004 FAIL (4), ADR-0009 FAIL (4), ADR-0010 FAIL (5), ADR-0011 FAIL (4), ADR-0026 PASS); editorconfig; reuse | BUILD SUCCESSFUL, `T3 OK` | 1e8c95c content, rerun on 2a84ea7 content |
| `scripts/qodana.sh` (first run) | exit 255, 1 problem (UnnecessaryModuleDependency), analysed committed HEAD 1e8c95c | 1e8c95c |
| `scripts/qodana.sh` (after the fix) | exit 0, 0 problems, "analysing the committed HEAD 2a84ea7" | 2a84ea7 |
| CI Lint steps (actionlint, zizmor, shellcheck over tracked `*.sh`, editorconfig-checker, reuse lint, typos over tracked files, Vale over tracked `*.md`, renormalisation check on a copy of the index, renovate-config-validator, `docker compose config --quiet`, every `scripts/test-*.sh` and `scripts/*/test-*.sh`) | all PASS, on 1e8c95c and again on 2a84ea7 | 1e8c95c, 2a84ea7 |

## Post-merge steps for the orchestrator

- In the main checkout, after confirming that `git ls-files <dir>` prints nothing for each, delete `tooling/convention-sample`, `tooling/architecture` and `tooling/test-support` (git-ignored build output only; ADR-0009 `tooling/doctor` bullet, PD-7).
- Remove the closed todo's line from STATE.md "Pending Todos".
- Add the `governance-approved` label to the pull request.

## Known Stubs

None.

## Threat Flags

None. No new endpoint, auth path or trust boundary; the governed files changed only by path renames and comments.

## Self-Check: PASSED

Created files exist: `tooling/code-rules/build.gradle.kts`, `BackendScopes.kt`, `BackendScopeSanityArchitectureTest.kt`. Commits 943242b, b74b103, 1e8c95c and 2a84ea7 are ancestors of HEAD.
