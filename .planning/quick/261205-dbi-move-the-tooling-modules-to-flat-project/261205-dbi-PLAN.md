---
phase: quick-261205-dbi
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - settings.gradle.kts
  - build.gradle.kts
  - qodana.yaml
  - gradle/libs.versions.toml
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektSuppressionSites.kt
  - backend/command-service/build.gradle.kts
  - backend/test-support/** (moved from tooling/test-support/**)
  - backend/architecture-rules/** (moved from tooling/architecture/**, plus BackendScopes.kt and BackendScopeSanityArchitectureTest.kt)
  - tooling/code-rules/** (new module; files moved from tooling/architecture/**)
  - tooling/architecture/** (deleted by the moves)
  - tooling/test-support/** (deleted by the move)
  - governance/governed-paths.txt
  - scripts/ci/test-functional-test-inputs.sh
  - scripts/governance/test-check-pr.sh
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0009-repository-layout-and-project-naming.md
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0011-local-runtime-and-doctor.md
  - docs/adr/0026-one-narrow-decision-model-per-slice.md
  - docs/tooling.md
  - docs/upstream/0007-shared-testcontainer-latest-image.md
  - .claude/skills/verify-touched-modules/SKILL.md
  - .planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md (moved to .planning/todos/completed/)
autonomous: true
requirements: [DOC-03, TEST-12]

estimate:
  tokens: 180000
  raw_tokens: 180000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Every Gradle project of the build has a flat name: `./gradlew projects` lists exactly :architecture-rules, :code-rules, :command-service, :contracts-commands, :contracts-events, :contracts-kernel, :contracts-queries, :doctor, :platform, :serialization-jackson and :test-support, and no project whose path starts with :tooling (ADR-0009, amendment of 2026-12-05)"
    - "The JVM-backend test library lives in backend/test-support as :test-support, mapped with projectDir; the command service's integration suite depends on it by that name and the regression build with `:command-service:integrationTest --rerun` passes"
    - "backend/architecture-rules (:architecture-rules) holds the ten DCB rule classes, CatalogueArchitectureTest, BackendScopeSanityArchitectureTest, the catalogue generator with generateCatalogues, MarkdownTableTest, RequirementsTest and BackendScopes; tooling/code-rules (:code-rules) holds the six repository-wide hygiene classes, KotlinCodeViewTest, SuppressAnnotationTest and, in its main source set in package io.github.aanbrn.courses.coderules, ArchitectureScopes, KotlinCodeView and SuppressAnnotation (author decision AD-1 of 2026-12-05); every helper and every scope table is declared exactly once"
    - ":architecture-rules reaches the helpers through the plain project dependencies `implementation(project(\":code-rules\"))` (the generator in main) and `architectureTestImplementation(project(\":code-rules\"))` (its rules; a registered suite sees only main's api dependencies); :code-rules has no test fixtures source set, no build script depends on test fixtures of :code-rules, and :code-rules depends on nothing of :architecture-rules (AD-1, ADR-0009 Shared helpers bullet as corrected in Task 2)"
    - "The rule set is identical: the executed test-case names of the architectureTest and test suites of both modules, sorted, equal the 161-line baseline taken at 261e64a (118 architectureTest + 43 test cases), and `generateCatalogues` leaves docs/catalogues unchanged"
    - "The rule that keeps tooling packages out of the command service still covers every package it covered before the move: its scope reads tooling/, backend/test-support and backend/architecture-rules"
    - "`./gradlew doctor` still selects the doctor task, now :doctor:doctor in tooling/doctor, whose files are unchanged"
    - "Outside the historical planning directories and docs/catalogues, only ADR-0002, ADR-0009 and ADR-0018 still name the old project paths or directories (dated evidence and the amendment's own record of the rename); ADR-0009's current-state text and Confirmation name the new modules and record the scope split; the source todo is in .planning/todos/completed/"
    - ":build-logic:check, the regression build, :koverVerify, :checkCoverageTiers, spotlessCheck, the script tests, every CI Lint step and scripts/qodana.sh (exit 0) pass, with no suppression, baseline, exclude or relaxed threshold added"
  artifacts:
    - path: settings.gradle.kts
      provides: "Flat include list with a projectDir line for every project in a nested directory and the layout comment"
      contains: "project(\":code-rules\").projectDir = file(\"tooling/code-rules\")"
    - path: backend/test-support/build.gradle.kts
      provides: "The moved JVM-backend test library"
    - path: backend/architecture-rules/build.gradle.kts
      provides: "The DCB rules module with generateCatalogues and both project dependencies on :code-rules"
      contains: "architectureTestImplementation(project(\":code-rules\"))"
    - path: backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt
      provides: "The backend-only scope tables and scopes, moved out of ArchitectureScopes"
      contains: "object BackendScopes"
    - path: backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BackendScopeSanityArchitectureTest.kt
      provides: "The five scope sanity checks of the backend scopes"
    - path: tooling/code-rules/build.gradle.kts
      provides: "The hygiene rules module with the helpers in main, Konsist as its api dependency and the detekt rule catalogue jar"
      contains: "api(libs.konsist)"
    - path: tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
      provides: "The repository-wide scopes and tables shared by both rule modules"
      contains: "object ArchitectureScopes"
    - path: docs/adr/0009-repository-layout-and-project-naming.md
      provides: "Current-state text, Confirmation and the recorded scope split"
      contains: "The move landed in quick task 261205-dbi"
  key_links:
    - from: backend/architecture-rules/build.gradle.kts
      to: tooling/code-rules/build.gradle.kts
      via: "implementation(project(\":code-rules\")) and architectureTestImplementation(project(\":code-rules\"))"
    - from: backend/command-service/build.gradle.kts
      to: backend/test-support/build.gradle.kts
      via: "integrationTestImplementation(project(\":test-support\"))"
    - from: qodana.yaml
      to: build-logic/src/main/kotlin/courses.governance.gradle.kts
      via: "checkQodanaProfile pins the exclude list of qodana.yaml to the excludes map of the governance plugin"
    - from: backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt
      to: backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt
      via: "BackendScopes.supportModules() supplies the packages the command service must not import"
    - from: settings.gradle.kts
      to: tooling/doctor/build.gradle.kts
      via: "project(\":doctor\").projectDir; ./gradlew doctor selects the task by name"
---

<!-- planner-discipline-allow: :tooling: -->
<!-- planner-discipline-allow: :tooling:architecture -->
<!-- planner-discipline-allow: :tooling:test-support -->
<!-- planner-discipline-allow: :tooling:doctor -->
<!-- planner-discipline-allow: tooling/architecture -->
<!-- planner-discipline-allow: tooling/test-support -->

<objective>
Execute the regrouping of `tooling/` that ADR-0009 decided in its amendment of 2026-12-05 (quick task 261205-cel):
every Gradle project gets a flat name mapped with `projectDir`, and no nested project path remains.

- The JVM-backend test library moves from `tooling/test-support` to `backend/test-support` as `:test-support`.
- `:tooling:doctor` becomes `:doctor` and stays in `tooling/doctor`.
- `:tooling:architecture` splits into `backend/architecture-rules` (`:architecture-rules`: the DCB rules, the catalogue
  generator, `generateCatalogues`, `CatalogueArchitectureTest`) and `tooling/code-rules` (`:code-rules`: the
  repository-wide hygiene rules, with `ArchitectureScopes`, `KotlinCodeView` and `SuppressAnnotation` in its `main`
  source set, consumed with plain project dependencies; AD-1).
- The backend-only tables of `ArchitectureScopes` move to `BackendScopes` in `:architecture-rules` (PD-1).
- Every live reference to the old paths follows, ADR-0009's current-state text and Confirmation included, and the
  source todo is closed.

Purpose: one naming rule for the whole build and no empty intermediate `:tooling` project (Gradle best practice
"Avoid Unintentionally Creating Empty Projects"). Each module owns what it checks, and the move happens while
`:command-service` is the only consumer of the test library.

Output: three commits on the executor branch: the test-support move with the doctor rename, the architecture split,
and the references with the todo close. Then a SUMMARY.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/adr/0009-repository-layout-and-project-naming.md
@.planning/quick/261205-cel-amend-the-adr-0009-rationale-for-flat-gr/261205-cel-SUMMARY.md
@.planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md
@.claude/skills/verify-touched-modules/SKILL.md
@settings.gradle.kts
@tooling/architecture/build.gradle.kts
@tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt
@tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt
@build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
@build-logic/src/main/kotlin/courses.test-suites.gradle.kts

## Authority

- ADR-0009 as amended on 2026-12-05 is authoritative for the project names, the directories and the contents of each
  module. Its amendment records the author's decisions; nothing below changes them, except where AD-1 corrects the
  home and the dependency notation of the shared helpers.
- AD-1 (author decision of 2026-12-05, locked): `ArchitectureScopes` (its repository-wide part after the PD-1 split),
  `KotlinCodeView` and `SuppressAnnotation` live in `tooling/code-rules/src/main/kotlin`, in the package of PD-2, and
  their unit tests stay in the `test` suite of `:code-rules`. `:architecture-rules` consumes them with plain project
  dependencies: `implementation(project(":code-rules"))` for the catalogue generator in `main`, and
  `architectureTestImplementation(project(":code-rules"))` for its rules. The second declaration is needed: the
  `courses.test-suites` convention gives every suite `implementation(project())` (line 75), whose compile classpath
  carries only the `api` dependencies of `main`, and a registered suite such as `architectureTest` does not extend the
  `implementation` configuration of `main` the way the built-in `test` suite does. `:code-rules` gets no test fixtures
  source set, and no build script depends on test fixtures of `:code-rules`. Reason, recorded in ADR-0009 by Task 2:
  the helpers are a small library for reading Kotlin sources that the rules of both modules and the catalogue
  generator use, not test helpers; Java Test Fixtures serve test helpers that the tests of other modules consume, and
  production code must not depend on them. The amendment of 2026-12-05 is unreleased, so Task 2 corrects its Shared
  helpers bullet in place, keeping its date.
- The orchestrator delegated one choice to the plan: whether to split the backend-only tables of `ArchitectureScopes`
  now. PD-1 records the choice. Where a decision changes what ADR-0009 says, the task that implements it updates the
  ADR (Task 2).
- The reference list of the 261205-cel SUMMARY is guidance. The list below comes from a live `git grep` at planning
  time (2026-12-05, HEAD 261e64a): 21 files outside the historical planning directories and `docs/catalogues` named
  the old project paths or the moving directories.

## Planner decisions (discretion; record each in the SUMMARY)

- PD-1 (scope split now): the backend-only tables and scopes leave `ArchitectureScopes` for a new `BackendScopes`
  object in the `main` of `:architecture-rules` (package `io.github.aanbrn.courses.architecture`):
  - `CONTRACTS_ROOT`, `COMMAND_SERVICE_ROOT`, `SLICE_PACKAGE`, `DIAGNOSTICS_PACKAGE`, `contractsModules`,
    `allowedAxonPackages`, `ALLOWED_JACKSON_PACKAGE`, `CROSS_CUTTING_PACKAGES`, `contractsDirectory`, `contracts()`,
    `commandServiceProduction()`;
  - `TEST_SUPPORT_ROOT` and `supportModules()` of PD-3, with `ARCHITECTURE_RULES_ROOT` added.

  Only the backend rules and the generator read them, and the generator in `main` needs `contracts()`. `ArchitectureScopes`
  keeps the repository-wide members, now in the `main` of `:code-rules` (AD-1):
  - `BACKEND_ROOT`, `TOOLING_ROOT`, `BUILD_LOGIC_FUNCTIONAL_TEST_ROOT`, `PRODUCTION_SOURCE_SET`, `suiteSuffixes`;
  - `repositoryRoot`, `backend()`, `tooling()`, `kotlinSources()`, `kotlinScripts()`, `relativePath()`, `testSources()`,
    `sourceSetOf()` and their private helpers.

  The scope sanity test splits along the same line. Its five backend checks (contracts scope, the four contracts
  modules, slice classes, diagnostics package, cross-cutting packages) move verbatim, with their names, to
  `BackendScopeSanityArchitectureTest` in `:architecture-rules`. Its four repository-wide checks (backend scope, Kotlin
  sources, Kotlin scripts, test scope) stay in `ScopeSanityArchitectureTest`, which moves to `:code-rules`.

  Why: each module owns the tables its rules check, no member is duplicated, and DCB knowledge (contracts modules,
  allowed Axon packages, slice packages) does not sit in a tooling module. This also settles the "which module owns
  ScopeSanity" revisit item that ADR-0009 deferred until the scopes are split, so Task 2 updates ADR-0009.
- PD-2: every source of `:code-rules` uses the package `io.github.aanbrn.courses.coderules`, the way `:test-support`
  uses `...testsupport` and `:doctor` uses `...doctor`, so the module boundary shows in every import.
  `:architecture-rules` keeps `io.github.aanbrn.courses.architecture` and `...architecture.catalogue`, and the main
  class of `generateCatalogues` stays `io.github.aanbrn.courses.architecture.catalogue.GenerateCataloguesKt`.
- PD-3: `SliceArchitectureTest` "the command service imports no tooling package" collects its forbidden packages from
  the tooling modules only today. Moving two modules out of `tooling/` would silently drop the packages `...testsupport`,
  `...architecture` and `...architecture.catalogue` from that set. The rule therefore reads `supportModules()`, the
  modules around the product: `tooling/`, `backend/test-support` and `backend/architecture-rules`. The test name stays
  unchanged, so the name baseline still matches, and its KDoc defines a tooling package as a package of such a module.
- PD-4: the non-transitive `runtimeOnly(libs.detekt.core)` of the `architectureTest` suite moves from the
  `courses.architecture-tests` convention to `tooling/code-rules/build.gradle.kts` as
  `architectureTestRuntimeOnly(libs.detekt.core) { isTransitive = false }`, together with its explanatory comment.
  Only `BuildLogicDetektSuppressionArchitectureTest`, which moves to `:code-rules`, reads that jar, and the convention
  says no suite carries a dependency nobody uses (D-21).
- PD-5: `:test-support` and `:architecture-rules` stay out of the root Kover aggregation (`kover(project(...))` in the
  root `build.gradle.kts`). They hold the test library and the structure rules, not product code, and neither was
  aggregated before. The comment above that block says so, because after the move "the backend modules" no longer
  means every module under `backend/`.
- PD-6: two references stay as dated evidence. ADR-0002 records the commands of a CodeQL experiment on the removed
  convention-sample project, and ADR-0018 records a probe suppression placed in the old architecture module. Both
  describe runs that happened at those paths. The other ADRs and docs that name a module get the new name in place,
  with no amendment marker: the rename is ADR-0009's decision, and their own decisions do not change.
- PD-7: `tooling/convention-sample/` is untracked (only git-ignored build output), and a worktree checkout does not
  contain it. The same goes for the git-ignored `build/` directories that stay behind in `tooling/architecture/` and
  `tooling/test-support/` of the main checkout once the merge removes their tracked files. The orchestrator deletes
  these three directories in the main checkout after the merge, after `git ls-files <dir>` prints nothing for each.
  The executor records this in the SUMMARY as a post-merge step. It does not touch the main checkout.
- PD-8 (replaces the earlier Dokka contingency, which AD-1 makes moot because `main` of `:code-rules` is no longer
  empty): the conventions that `:code-rules` gets through `courses.architecture-tests` (`courses.test-suites`,
  `courses.kotlin-library`, Kover) need no change for its real `main` code. The three helpers already live in a
  `main` source set today (`tooling/architecture`), so they already pass the `main` detekt run, the stale-suppression
  check and Dokka with `failOnWarning` (`courses.kotlin-library` line 151). Their KDoc links resolve inside the
  module; the one link that would leave it, `[CONTRACTS_ROOT]` in the KDoc of `contractsModules`, moves to
  `BackendScopes` together with its target. A KDoc reference from one module to a class of the other is a code span,
  never a link, so Dokka of either module resolves every link. Kover instruments the module's test tasks as before,
  and neither rule module joins the root aggregation (PD-5). `checkDependencyLicences` already accepts Konsist on a
  `main` runtime classpath. If any of these gates reports a finding on the moved code anyway, fix it at its cause;
  never touch `failOnWarning`, a detekt config or a convention to make it pass.
- PD-9: the test-name baseline
  `.planning/quick/261205-dbi-move-the-tooling-modules-to-flat-project/261205-dbi-test-baseline.txt` comes from a
  `--rerun` of `:tooling:architecture:architectureTest :tooling:architecture:test` at 261e64a on 2026-12-05: 161
  sorted lines `<suite> :: <testcase name>`, 118 architectureTest and 43 test, with duplicate names kept. Every
  post-move comparison is a `diff` against it.

## Planning-time observations (HEAD 261e64a)

- `./gradlew projects` lists 11 projects. Four of them start with `:tooling`: the synthesized `:tooling`,
  `:tooling:architecture`, `:tooling:doctor` and `:tooling:test-support`.
- Executed test cases per architecture class:
  - Moving to `:architecture-rules` (86 in total with the new class): Catalogue 20, CommandContract 3, Contracts 6,
    DiagnosticsIsolation 3, EventModelPage 15, EventsPackage 5, GoldenFile 6, Identifier 7, Message 3, RuleTag 7,
    Slice 6, and BackendScopeSanity 5 split out of ScopeSanity.
  - Moving to `:code-rules` (32 in total): BuildLogicDetektSuppression 12, CompilerSuppression 9, ContainerImage 4,
    ScopeSanity 4 (what remains of 9), SuppressReason 1, TestNaming 2.
  - Unit tests: KotlinCodeViewTest 18 and SuppressAnnotationTest 12 go to `:code-rules` (30). MarkdownTableTest 6 and
    RequirementsTest 7 go to `:architecture-rules` (13).
- The moved `main` code (test-support, the catalogue, the helpers) contains no UUID factory, no JUG import, no
  `IdentifierFactory`, no `@EventTag` and no message annotation. The backend rules, whose `backend()` scope now also
  covers `backend/test-support` and `backend/architecture-rules`, have nothing new to report on it. If one does, fix it
  at the cause. If the fix needs a rule-scope decision, stop and report it (verify-touched-modules section 5).
- `ContainerImageArchitectureTest`, `SuppressReasonArchitectureTest` and `testSources()` read the union of `backend/`
  and `tooling/`, which is the same set of files before and after the move.
- `checkQodanaProfile` (root `check`) compares the `qodana.yaml` exclude list with the `excludes` map of
  `courses.governance.gradle.kts`. Both lists stay identical, in the same order. `QodanaProfileCheckFunctionalTest`
  copies the real `qodana.yaml` and mutates `tooling/doctor/build`, which stays.
- No CI workflow path filter and no REUSE annotation names a moving path. `scripts/ci/functional-test-inputs.sh` lists
  `settings.gradle.kts` as an input, so the CI functional-test job runs the TestKit suite on this pull request.
- Governed files touched (ADR-0015): `settings.gradle.kts`, `build.gradle.kts`, `qodana.yaml`,
  `build-logic/src/main/kotlin/courses.governance.gradle.kts`, `.../buildlogic/governance/DetektSuppressionSites.kt`,
  `governance/governed-paths.txt`, `scripts/ci/test-functional-test-inputs.sh` and
  `scripts/governance/test-check-pr.sh`. Nothing under the governed `tooling/doctor/**` changes. Change governed files
  with the file tools, never with shell writes. Move directories with `git mv` so history follows.
- Vale reports 0 errors, 0 warnings and 0 suggestions over the seven docs this plan edits. The shape-check verdicts
  are: ADR-0004 `FAIL (4)`, ADR-0009 `FAIL (4)` (with `PASS reads-on-its-own` and `PASS no-aggregates-option`),
  ADR-0010 `FAIL (5)`, ADR-0011 `FAIL (4)`, ADR-0026 `PASS`.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Tracer — `:test-support` in backend/test-support and `:doctor`, both flat, end to end</name>
  <files>tooling/test-support/** to backend/test-support/** (git mv, 6 files), settings.gradle.kts, backend/command-service/build.gradle.kts, build.gradle.kts, qodana.yaml, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt, tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt, tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt</files>
  <precondition>`docker info` succeeds (colima running): the test-support suites, the command service's integration suite and Qodana need Docker; the baseline file of PD-9 exists in the worktree.</precondition>
  <read_first>settings.gradle.kts, backend/command-service/build.gradle.kts (lines 50-64), qodana.yaml (lines 25-55), build-logic/src/main/kotlin/courses.governance.gradle.kts (lines 222-245), tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt, tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt (lines 1-30 and 106-120), build.gradle.kts</read_first>
  <action>
One path through every layer the plan touches: the settings mapping, a consumer build script, the Qodana exclude pair,
an architecture scope and a KDoc. All of it for the test library, plus the doctor rename, which needs only its settings
lines. This proves the flat-name-plus-projectDir mapping end to end before the bigger split. Leave the prose docs to
Task 3. Leave `:tooling:architecture` in place.

1. If a `build/` directory exists under `tooling/test-support`, delete it (git-ignored output). Then
   `git mv tooling/test-support backend/test-support`. The package `io.github.aanbrn.courses.testsupport` and every
   source file stay unchanged.
2. `settings.gradle.kts` (governed, file tools only), per the ADR-0009 Flat names bullet and amendment:
   - In the `include(...)` list, replace `":tooling:test-support"` with `":test-support"` and `":tooling:doctor"` with
     `":doctor"`.
   - Add `project(":test-support").projectDir = file("backend/test-support")` after the `:serialization-jackson` line
     and `project(":doctor").projectDir = file("tooling/doctor")` at the end, in the blank-line-separated style of the
     existing lines.
   - Update the layout comment: list `backend/test-support` among the backend directories with flat names, and state
     the rule that every project gets a flat name and a project in a nested directory is mapped with `projectDir`, so
     Gradle synthesizes no empty intermediate project.
   - Keep `":tooling:architecture"` until Task 2.
3. `backend/command-service/build.gradle.kts`: the dependency on the old project path becomes
   `integrationTestImplementation(project(":test-support"))`.
4. Qodana exclude pair, kept identical in content and order:
   - In `qodana.yaml` (governed), remove the old test-support build entry and add `- backend/test-support/build`
     directly after `- backend/serialization-jackson/build`.
   - Make the same change in the `"All"` list of the `excludes` map in
     `build-logic/src/main/kotlin/courses.governance.gradle.kts` (governed).
   - Add nothing else. Only a module's `build` directory is ever excluded.
5. `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt`: the KDoc names the
   property-name contract with `` `:test-support` ``.
6. PD-3, first half, in the current architecture module:
   - In `ArchitectureScopes`, add `const val TEST_SUPPORT_ROOT = "backend/test-support"` with KDoc ("The directory of
     the JVM-backend test library, relative to the repository root."). Add `fun supportModules(): KoScope` =
     `Konsist.scopeFromDirectories(listOf(TOOLING_ROOT, TEST_SUPPORT_ROOT))`, with KDoc: every source set of the
     modules around the product, the tooling modules and the backend test library, whose packages the command service
     never imports.
   - In `SliceArchitectureTest`, the test "the command service imports no tooling package" reads
     `ArchitectureScopes.supportModules()` instead of `ArchitectureScopes.tooling()`. Keep the test name and the
     `shouldNotBeEmpty()` assertion.
   - Update the class KDoc bullet and the closing sentence: a tooling package is a package of a module around the
     product (the tooling modules and the backend test library).
7. Root `build.gradle.kts` (governed), PD-5: reword the comment above the `kover(project(...))` block. It names the
   product modules of the backend, and says that `:test-support` lives under `backend/` too but holds the suites'
   test library, not product code, so its report stays out of the aggregation. The dependency list is unchanged.
8. Run `mise x -- ./gradlew spotlessApply --console=plain` and then the verify block (section 4 of
   verify-touched-modules for runs that outlast the tool timeout). Fix every finding at its cause, with no suppression
   or exclude. Commit as `refactor(261205-dbi): move test-support to backend/test-support and give it and doctor flat
   names`.
  </action>
  <verify>
    <automated>bash <<'SH'
set -euo pipefail
B=.planning/quick/261205-dbi-move-the-tooling-modules-to-flat-project/261205-dbi-test-baseline.txt
names() { for s in architectureTest test; do for d in "$@"; do cat "$d/build/test-results/$s"/*.xml; done | sed -n 's/.*<testcase name="\([^"]*\)".*/\1/p' | sed "s/^/$s :: /"; done | LC_ALL=C sort; }
mise x -- ./gradlew spotlessCheck :build-logic:check --console=plain
mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain
mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain
rm -rf tooling/architecture/build/test-results
mise x -- ./gradlew :tooling:architecture:architectureTest :tooling:architecture:test --rerun --console=plain
names tooling/architecture | diff - "$B"                                       # executed test names [HEAD=0 EXPECT==0 GUARD MUTATION: deleting one @Test method of any architecture test class makes the diff exit 1]
P=$(mise x -- ./gradlew projects -q --console=plain)
test "$(printf '%s\n' "$P" | grep -c "Project ':test-support'")" = 1          # [HEAD=0 EXPECT==1]
test "$(printf '%s\n' "$P" | grep -c "Project ':doctor'")" = 1                # [HEAD=0 EXPECT==1]
test "$(printf '%s\n' "$P" | grep -c "Project ':tooling:")" = 1               # only :tooling:architecture left [HEAD=3 EXPECT==1]
test "$(mise x -- ./gradlew doctor --dry-run --console=plain | grep -c '^:doctor:doctor SKIPPED$')" = 1   # name selection reaches :doctor [HEAD=0 EXPECT==1]
test ! -e tooling/test-support                                                 # [HEAD=present EXPECT==absent]
test "$(find backend/test-support -type f -not -path '*/build/*' | wc -l | tr -d ' ')" = 6   # [HEAD=0 EXPECT==6]
test "$(grep -v '^ *//' settings.gradle.kts | grep -c -F 'project(":test-support").projectDir = file("backend/test-support")')" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -v '^ *//' settings.gradle.kts | grep -c -F 'project(":doctor").projectDir = file("tooling/doctor")')" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -v '^ *//' backend/command-service/build.gradle.kts | grep -c -F 'integrationTestImplementation(project(":test-support"))')" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -x '      - backend/test-support/build' qodana.yaml)" = 1      # [HEAD=0 EXPECT==1]
test "$(grep -c -F '"backend/test-support/build",' build-logic/src/main/kotlin/courses.governance.gradle.kts)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -F '`:test-support`' build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -F ':test-support' build.gradle.kts)" -ge 1                   # PD-5 comment [HEAD=0 EXPECT>=1]
test "$(grep -c -F 'const val TEST_SUPPORT_ROOT = "backend/test-support"' tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -F 'ArchitectureScopes.supportModules()' tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -rh --include='*.kt' --exclude-dir=build '^package ' backend/test-support | LC_ALL=C sort -u)" = 'package io.github.aanbrn.courses.testsupport'   # the moved library keeps its package [HEAD=error:1 EXPECT==0]
PK=$(grep -rh --include='*.kt' --exclude-dir=build '^package ' tooling | LC_ALL=C sort -u)
for p in architecture architecture.catalogue doctor; do printf '%s\n' "$PK" | grep -qx "package io.github.aanbrn.courses.$p"; done   # support-scope packages under tooling/ kept [HEAD=0 EXPECT==0 GUARD MUTATION: renaming the doctor package makes the loop exit 1]
mise x -- editorconfig-checker
mise x -- reuse lint >/dev/null
echo T1 OK
SH</automated>
  </verify>
  <done>`:test-support` lives in backend/test-support with its history and its suites green. The command service's integration suite uses it by the flat name, and `./gradlew doctor` reaches `:doctor:doctor`. The Qodana exclude pair names the new build directory in both files. The tooling-package rule still covers the test library's package. The executed architecture test names equal the baseline. :build-logic:check, the regression build and the coverage rules pass. The task is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Split the architecture module into `:architecture-rules` (backend) and `:code-rules` (tooling) with the helpers in the main of `:code-rules`</name>
  <files>tooling/architecture/** to backend/architecture-rules/** and tooling/code-rules/** (git mv), backend/architecture-rules/build.gradle.kts, backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt (new), backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BackendScopeSanityArchitectureTest.kt (new), tooling/code-rules/build.gradle.kts (new), settings.gradle.kts, build.gradle.kts, qodana.yaml, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektSuppressionSites.kt, gradle/libs.versions.toml, governance/governed-paths.txt, scripts/ci/test-functional-test-inputs.sh, scripts/governance/test-check-pr.sh, docs/adr/0009-repository-layout-and-project-naming.md</files>
  <read_first>docs/adr/0009-repository-layout-and-project-naming.md (lines 116-153 and 176-182, 255-268), tooling/architecture/build.gradle.kts, tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt, tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt, build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts, backend/test-support/build.gradle.kts (after Task 1; the `api(...)` precedent), build-logic/src/main/kotlin/courses.test-suites.gradle.kts (lines 70-83: every suite gets `implementation(project())`)</read_first>
  <action>
Implement the split that the ADR-0009 bullets `backend/architecture-rules`, `tooling/code-rules`, Shared helpers and
"What Konsist checks does not change" describe, with the helpers placed per AD-1, plus PD-1 to PD-4 and PD-8.

1. Delete `tooling/architecture/build` if it exists (git-ignored output), then
   `git mv tooling/architecture backend/architecture-rules`.
2. Move these files with `git mv` to `tooling/code-rules`, under package directories
   `io/github/aanbrn/courses/coderules`:
   - `src/main/kotlin/io/github/aanbrn/courses/architecture/{ArchitectureScopes,KotlinCodeView,SuppressAnnotation}.kt`
     to `src/main/kotlin/...` (AD-1);
   - `src/test/kotlin/.../{KotlinCodeViewTest,SuppressAnnotationTest}.kt` to `src/test/kotlin/...`;
   - the six hygiene classes `{CompilerSuppression,BuildLogicDetektSuppression,SuppressReason,ContainerImage,TestNaming,ScopeSanity}ArchitectureTest.kt`
     to `src/architectureTest/kotlin/...`.

   Set `package io.github.aanbrn.courses.coderules` in all eleven files (PD-2). They reference each other within the
   package, so they need no imports from each other.
3. `tooling/code-rules/build.gradle.kts` (new, SPDX header `// SPDX-License-Identifier: MIT` as in every build
   script):
   - Plugins: `id("courses.architecture-tests")` only (AD-1: no test fixtures plugin, no test fixtures source set).
   - Dependencies:
     - `api(libs.konsist)`, with a comment that the shared scopes in `main` return Konsist scopes, so every consumer
       compiles against the same Konsist version. This follows the `api(...)` declarations of `:test-support`.
     - `architectureTestRuntimeOnly(libs.detekt.core) { isTransitive = false }` (PD-4), with the detekt-core paragraph
       moved from `courses.architecture-tests` and adapted to this module.
   - Remove that dependency line and its paragraph from the convention. Change the convention's opening comment so it
     says that each module applying the plugin scans the whole repository, instead of "from one module".
4. `BackendScopes` (PD-1), new file
   `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt`:
   - An `object BackendScopes` that receives, with their KDoc and unchanged values, the PD-1 members cut out of
     `ArchitectureScopes`. That includes Task 1's `TEST_SUPPORT_ROOT` and `supportModules()`.
   - Add `const val ARCHITECTURE_RULES_ROOT = "backend/architecture-rules"`. `supportModules()` becomes
     `Konsist.scopeFromDirectories(listOf(ArchitectureScopes.TOOLING_ROOT, TEST_SUPPORT_ROOT, ARCHITECTURE_RULES_ROOT))`.
     Its KDoc names the backend rules module as well.
   - `contractsDirectory` and `commandServiceProduction()` read `ArchitectureScopes.repositoryRoot` and
     `ArchitectureScopes.PRODUCTION_SOURCE_SET`.
   - Class KDoc: the backend tables that only the rules of this module and the catalogue generator read. The
     repository-wide scopes live in `ArchitectureScopes` of `:code-rules`.

   The remaining `ArchitectureScopes` (in the `main` of `:code-rules`) keeps exactly the repository-wide members of PD-1.
   Its class KDoc names it as the repository-wide scopes and tables that both rule modules share. A reference to a
   class of the other module is a code span, never a KDoc link.
5. References in `:architecture-rules`:
   - In its eleven rule classes, its two catalogue tests' sources and its five catalogue sources, replace every
     `ArchitectureScopes.<member>` that moved with `BackendScopes.<member>`.
   - Import `io.github.aanbrn.courses.coderules.ArchitectureScopes` and `io.github.aanbrn.courses.coderules.KotlinCodeView`
     where they are used. The catalogue files change their existing imports.
   - Import `BackendScopes` from `io.github.aanbrn.courses.architecture` in the catalogue files that use it.
   - Remove any import that becomes unused.
6. Split the scope sanity test (PD-1). Create
   `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BackendScopeSanityArchitectureTest.kt`:
   - It holds the five backend test methods, moved verbatim with their backticked names, reading `BackendScopes`.
   - Give it a class KDoc in the style of the original.
   - The `ScopeSanityArchitectureTest` left in `:code-rules` keeps the other four methods, with only their imports
     trimmed. In its script-list method, the expected entry for the old module's build script becomes
     `"tooling/code-rules/build.gradle.kts"`.
7. `backend/architecture-rules/build.gradle.kts`:
   - Keep `implementation(libs.konsist)` and reword its comment: `BackendScopes` and the generator in `main` use
     Konsist.
   - Add `implementation(project(":code-rules"))` and `architectureTestImplementation(project(":code-rules"))` (AD-1),
     with one comment per the corrected ADR-0009 Shared helpers bullet: the generator in `main` calls
     `ArchitectureScopes` and `KotlinCodeView` and runs on the `main` runtime classpath, and the rules of the
     `architectureTest` suite need their own declaration because a registered suite sees only the `api` dependencies
     of `main`.
   - The `generateCatalogues` task stays as it is.
8. `settings.gradle.kts` (governed):
   - Replace `":tooling:architecture"` with `":architecture-rules"` (after `":test-support"`) and `":code-rules"`
     (before `":doctor"`).
   - Add `project(":architecture-rules").projectDir = file("backend/architecture-rules")` and
     `project(":code-rules").projectDir = file("tooling/code-rules")`.
   - Finish the layout comment: the backend directories `serialization-jackson`, `test-support` and
     `architecture-rules` and the services, and `tooling/{code-rules,doctor}`, all with flat names.
9. Qodana exclude pair (both files, same order), governed: replace the old architecture build entry with
   `backend/architecture-rules/build` (after `backend/test-support/build`) and `tooling/code-rules/build` (before
   `tooling/doctor/build`).
10. Code-adjacent references:
    - `DetektSuppressionSites.kt` (governed): its three KDoc mentions name `KotlinCodeView` and `SuppressAnnotation` of
      `tooling/code-rules` and say that build-logic cannot depend on `tooling/code-rules`.
    - `gradle/libs.versions.toml`: the konsist comment says it runs the rules of `:architecture-rules` and
      `:code-rules`.
    - Root `build.gradle.kts` comment (PD-5): extend it to `:architecture-rules`.
    - `governance/governed-paths.txt`: the recorded exclusion of "the architecture tests" names
      `backend/architecture-rules` and `tooling/code-rules`. Comment only; no entry changes.
    - `scripts/governance/test-check-pr.sh`: the ungoverned boundary case names
      `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt`.
    - `scripts/ci/test-functional-test-inputs.sh`: the negative path for the old module's build script becomes
      `tooling/code-rules/build.gradle.kts`.
11. ADR-0009 (the decision of PD-1 changes what the ADR says; per D-01, the Flat names rule):
    - `backend/architecture-rules` bullet: add that it owns the tables only its rules and the generator read, in
      `BackendScopes` in `main` (the contracts and command-service directories, the slice, diagnostics and
      cross-cutting packages, the contracts modules, the allowed Axon and Jackson packages, and the scope of the
      support modules `tooling/`, `backend/test-support` and `backend/architecture-rules`), and that
      `BackendScopeSanityArchitectureTest` checks that those scopes see their modules.
    - `tooling/code-rules` bullet: replace the sentence that defers the owner of the scope sanity test with exactly
      "The scope sanity test is split with the scopes: `ScopeSanityArchitectureTest` keeps the checks of the
      repository-wide scopes, and the checks of the backend scopes move to `BackendScopeSanityArchitectureTest` in
      `:architecture-rules`."
    - Shared helpers bullet (AD-1): the amendment of 2026-12-05 is unreleased, so correct the bullet in place, keep its
      date and add no new marker. Its whole body after the bold label, which today makes the helpers test fixtures of
      `:code-rules` and names the two test fixtures declarations, becomes exactly: "`ArchitectureScopes`, `KotlinCodeView` and
      `SuppressAnnotation` move to the `main` source set of `:code-rules` and are never duplicated. They are a small
      library for reading Kotlin sources that the rules of both modules and the catalogue generator use, not test
      helpers. Java Test Fixtures serve test helpers that the tests of other modules consume, and production code must
      not depend on them, while the generator in `main` calls `ArchitectureScopes`. `:architecture-rules` therefore
      declares `implementation(project(":code-rules"))` for the generator and
      `architectureTestImplementation(project(":code-rules"))` for its rules, because a registered test suite sees only
      the `api` dependencies of `main`." Then add that `ArchitectureScopes` keeps the repository-wide scopes and tables
      while the backend tables live in `BackendScopes` of `:architecture-rules`, so each module owns the tables its
      rules check, and that the helpers use the package `io.github.aanbrn.courses.coderules`. No other sentence of the
      ADR may still describe the helpers as test fixtures or name a test fixtures dependency on `:code-rules`.
    - "What Konsist checks does not change" bullet: add that the rule keeping tooling packages out of the command
      service reads `tooling/`, `backend/test-support` and `backend/architecture-rules`, so it keeps every package it
      covered, and that the detekt rule catalogue jar is a dependency of `:code-rules` only.
    - More Information: replace the closing revisit sentence about the scope sanity test with exactly "The scopes and
      the scope sanity test were split with the move."
    - Confirmation: `ContractsArchitectureTest` in `:architecture-rules`.
    - Leave the closing paragraph before `### Consequences` and the "next change" clause for Task 3. Lines at most 120
      characters. No `will`. Run Vale until it reports 0 errors and 0 warnings.
12. PD-8: run `:code-rules:check` early to confirm that detekt, Dokka and the stale-suppression check accept the
    helpers in their new `main`. Then run `spotlessApply` and the verify block, fixing every finding at its cause. Commit as `refactor(261205-dbi): split the architecture module into architecture-rules and
    code-rules`.
  </action>
  <verify>
    <automated>bash <<'SH'
set -euo pipefail
B=.planning/quick/261205-dbi-move-the-tooling-modules-to-flat-project/261205-dbi-test-baseline.txt
F=docs/adr/0009-repository-layout-and-project-naming.md
AR=backend/architecture-rules; CR=tooling/code-rules
BS=$AR/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt
HL=$CR/src/main/kotlin/io/github/aanbrn/courses/coderules
names() { for s in architectureTest test; do for d in "$@"; do cat "$d/build/test-results/$s"/*.xml; done | sed -n 's/.*<testcase name="\([^"]*\)".*/\1/p' | sed "s/^/$s :: /"; done | LC_ALL=C sort; }
cnt() { cat "$1/build/test-results/$2"/*.xml | grep -o '<testcase ' | wc -l | tr -d ' '; }
c() { grep -v '^<!--' "$F" | grep -c -F -- "$1" || true; }
j() { tr '\n' ' ' < "$F" | tr -s ' ' | grep -o -F -- "$1" | wc -l | tr -d ' '; }
only() { test "$(grep -rlF --include="$2" --exclude-dir=build -- "$1" backend tooling build-logic/src | LC_ALL=C sort | tr '\n' ' ')" = "$3 "; }
mise x -- ./gradlew spotlessCheck :build-logic:check --console=plain
mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain
mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain
rm -rf $AR/build/test-results $CR/build/test-results
mise x -- ./gradlew :architecture-rules:architectureTest :architecture-rules:test :code-rules:architectureTest :code-rules:test --rerun --console=plain
names $AR $CR | diff - "$B"                                                    # rule set identical [HEAD=error:1 EXPECT==0]
test "$(cnt $AR architectureTest)" = 86                                        # [HEAD=0 EXPECT==86]
test "$(cnt $CR architectureTest)" = 32                                        # [HEAD=0 EXPECT==32]
test "$(cnt $AR test)" = 13                                                    # [HEAD=0 EXPECT==13]
test "$(cnt $CR test)" = 30                                                    # [HEAD=0 EXPECT==30]
mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain
git diff --exit-code -- docs/catalogues                                        # catalogue pages unchanged
P=$(mise x -- ./gradlew projects -q --console=plain)
test "$(printf '%s\n' "$P" | sed -n "s/.*Project '\(:[^']*\)'.*/\1/p" | LC_ALL=C sort | tr '\n' ' ')" = ':architecture-rules :code-rules :command-service :contracts-commands :contracts-events :contracts-kernel :contracts-queries :doctor :platform :serialization-jackson :test-support '   # flat project list [HEAD=error:1 EXPECT==0]
test "$(printf '%s\n' "$P" | grep -c "Project ':tooling")" = 0                 # [HEAD=4 EXPECT==0]
test ! -e tooling/architecture                                                 # [HEAD=present EXPECT==absent]
test "$(find $AR -type f -not -path '*/build/*' | wc -l | tr -d ' ')" = 21     # [HEAD=0 EXPECT==21]
test "$(find $CR -type f -not -path '*/build/*' | wc -l | tr -d ' ')" = 12     # [HEAD=0 EXPECT==12]
test "$(grep -v '^ *//' settings.gradle.kts | grep -c -F 'project(":architecture-rules").projectDir = file("backend/architecture-rules")')" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -v '^ *//' settings.gradle.kts | grep -c -F 'project(":code-rules").projectDir = file("tooling/code-rules")')" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -cE '^ *implementation\(project\(":code-rules"\)\)' $AR/build.gradle.kts)" = 1   # AD-1 [HEAD=0 EXPECT==1]
test "$(grep -cE '^ *architectureTestImplementation\(project\(":code-rules"\)\)' $AR/build.gradle.kts)" = 1   # AD-1 [HEAD=0 EXPECT==1]
test "$(grep -cE '^ *api\(libs\.konsist\)' $CR/build.gradle.kts)" = 1      # [HEAD=0 EXPECT==1]
test -f $CR/build.gradle.kts                                                   # [HEAD=error:1 EXPECT==0]
test "$(grep -v '^ *//' $CR/build.gradle.kts | grep -c -e 'java-test-fixtures' -e 'testFixtures')" = 0   # AD-1, no fixtures in :code-rules [HEAD=0 EXPECT==0 GUARD MUTATION: applying the java-test-fixtures plugin in tooling/code-rules/build.gradle.kts makes the count 1]
test -d $HL                                                                    # AD-1, helpers in main [HEAD=error:1 EXPECT==0]
test ! -e $CR/src/testFixtures                                                 # [HEAD=0 EXPECT==0 GUARD MUTATION: a helper moved to src/testFixtures of :code-rules makes the gate exit 1]
test -z "$(grep -rlF --include='*.kts' --exclude-dir=build 'testFixtures(project(":code-rules"))' backend tooling build-logic/src || true)"   # AD-1, no test fixtures dependency on :code-rules [HEAD=0 EXPECT==0 GUARD MUTATION: declaring implementation(testFixtures(project(":code-rules"))) in backend/architecture-rules/build.gradle.kts makes the gate exit 1]
test "$(grep -rlF --include='*.kts' --exclude-dir=build 'libs.detekt.core' build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts backend tooling | tr '\n' ' ')" = "$CR/build.gradle.kts "   # PD-4 [HEAD=error:1 EXPECT==0]
only 'object ArchitectureScopes' '*.kt' "$HL/ArchitectureScopes.kt"           # one home [HEAD=error:1 EXPECT==0]
only 'object KotlinCodeView' '*.kt' "$HL/KotlinCodeView.kt"                   # [HEAD=error:1 EXPECT==0]
only 'data class SuppressAnnotation(' '*.kt' "$HL/SuppressAnnotation.kt"      # [HEAD=error:1 EXPECT==0]
only 'object BackendScopes' '*.kt' "$BS"                                       # [HEAD=error:1 EXPECT==0]
for d in 'val CONTRACTS_ROOT' 'val COMMAND_SERVICE_ROOT' 'val TEST_SUPPORT_ROOT' 'val ARCHITECTURE_RULES_ROOT' 'val SLICE_PACKAGE' 'val DIAGNOSTICS_PACKAGE' 'val contractsModules' 'val allowedAxonPackages' 'val ALLOWED_JACKSON_PACKAGE' 'val CROSS_CUTTING_PACKAGES' 'val contractsDirectory' 'fun contracts()' 'fun commandServiceProduction()' 'fun supportModules()'; do only "$d" '*.kt' "$BS"; done   # PD-1 backend tables, declared once
for d in 'val BACKEND_ROOT' 'val TOOLING_ROOT' 'val BUILD_LOGIC_FUNCTIONAL_TEST_ROOT' 'val PRODUCTION_SOURCE_SET' 'val suiteSuffixes' 'val repositoryRoot' 'fun backend()' 'fun tooling()' 'fun kotlinSources()' 'fun kotlinScripts()' 'fun relativePath(' 'fun testSources()' 'fun sourceSetOf('; do only "$d" '*.kt' "$HL/ArchitectureScopes.kt"; done   # PD-1 shared members, declared once
test "$(grep -rh --include='*.kt' '^package ' $CR/src | LC_ALL=C sort -u)" = "package io.github.aanbrn.courses.coderules"   # PD-2
PK=$(grep -rh --include='*.kt' --exclude-dir=build '^package ' tooling backend/test-support $AR | LC_ALL=C sort -u)
for p in architecture architecture.catalogue doctor testsupport coderules; do printf '%s\n' "$PK" | grep -qx "package io.github.aanbrn.courses.$p"; done   # PD-3 support packages, a superset of the four at HEAD [HEAD=error:1 EXPECT==0]
test "$(awk '/@Test$/ { n++ } END { print n + 0 }' $AR/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BackendScopeSanityArchitectureTest.kt)" = 5   # [HEAD=absent EXPECT==5]
test "$(awk '/@Test$/ { n++ } END { print n + 0 }' $CR/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt)" = 4   # [HEAD=absent EXPECT==4]
test "$(grep -c -F '"tooling/code-rules/build.gradle.kts",' $CR/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -x '      - backend/architecture-rules/build' qodana.yaml)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -x '      - tooling/code-rules/build' qodana.yaml)" = 1        # [HEAD=0 EXPECT==1]
test "$(grep -c -F '"backend/architecture-rules/build",' build-logic/src/main/kotlin/courses.governance.gradle.kts)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -F '"tooling/code-rules/build",' build-logic/src/main/kotlin/courses.governance.gradle.kts)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -F 'tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt ungoverned' scripts/governance/test-check-pr.sh)" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -x '  tooling/code-rules/build.gradle.kts' scripts/ci/test-functional-test-inputs.sh)" = 1   # [HEAD=0 EXPECT==1]
mise x -- bash scripts/ci/test-functional-test-inputs.sh
mise x -- bash scripts/governance/test-check-pr.sh
mise x -- shellcheck scripts/ci/test-functional-test-inputs.sh scripts/governance/test-check-pr.sh
test "$(c 'owns ScopeSanity')" = 0                                              # [HEAD=2 EXPECT==0]
test "$(j 'testFixtures(project(')" = 0                                         # AD-1, Shared helpers bullet corrected [HEAD=2 EXPECT==0]
test "$(c 'The fixtures stay the one home')" = 0                                # [HEAD=1 EXPECT==0]
test "$(j 'move to the `main` source set of `:code-rules`')" = 1               # [HEAD=0 EXPECT==1]
test "$(j 'production code must not depend on them')" = 1                      # [HEAD=0 EXPECT==1]
test "$(j '`implementation(project(":code-rules"))`')" = 1                     # [HEAD=0 EXPECT==1]
test "$(j '`architectureTestImplementation(project(":code-rules"))`')" = 1     # [HEAD=0 EXPECT==1]
test "$(j 'The scope sanity test is split with the scopes')" = 1               # [HEAD=0 EXPECT==1]
test "$(j 'The scopes and the scope sanity test were split with the move.')" = 1   # [HEAD=0 EXPECT==1]
test "$(c 'BackendScopeSanityArchitectureTest')" -ge 2                         # [HEAD=0 EXPECT>=2]
test "$(c 'BackendScopes')" -ge 2                                              # [HEAD=0 EXPECT>=2]
test "$(c 'io.github.aanbrn.courses.coderules')" -ge 1                         # [HEAD=0 EXPECT>=1]
test "$(j 'ContractsArchitectureTest` in `:architecture-rules`')" = 1          # Confirmation [HEAD=0 EXPECT==1]
test "$(j ':tooling:architecture')" = 2                                         # closing paragraph left for Task 3 [HEAD=3 EXPECT==2]
mise x -- vale --no-global --config .vale.ini "$F" | grep -F '0 errors, 0 warnings'
mise x -- typos --isolated --config _typos.toml --force-exclude "$F" $AR $CR
out=$(scripts/adr/shape-check.sh "$F" || true)
printf '%s\n' "$out" | grep -qx 'shape: FAIL (4)'                               # [HEAD=0 EXPECT==0 GUARD MUTATION: the word aggregate in a Considered Options entry makes the verdict FAIL (5)]
printf '%s\n' "$out" | grep -qx 'PASS reads-on-its-own'
printf '%s\n' "$out" | grep -qx 'PASS no-aggregates-option'
DF=$(git diff -U0 HEAD -- "$F")
test "$(printf '%s\n' "$DF" | grep '^+' | grep -v '^+++' | LC_ALL=en_US.UTF-8 awk 'length > 121' | wc -l | tr -d ' ')" = 0   # added ADR lines over 120 [HEAD=0 EXPECT==0 GUARD MUTATION: one added ADR line of 121 characters makes the count 1]
mise x -- editorconfig-checker
mise x -- reuse lint >/dev/null
echo T2 OK
SH</automated>
  </verify>
  <done>The build has only flat project paths (no `:tooling` project). `:architecture-rules` and `:code-rules` hold the ADR-0009 contents. The helpers live in the `main` of `:code-rules` in package `...coderules`, are consumed with `implementation(project(":code-rules"))` and `architectureTestImplementation(project(":code-rules"))`, and are declared once; `:code-rules` has no test fixtures and nothing depends on test fixtures of it (AD-1). ADR-0009's Shared helpers bullet states this and its reason. The backend tables live once in `BackendScopes`. The executed test names of both modules equal the 161-line baseline and the catalogue pages are unchanged. The script tests pass. ADR-0009 records the scope split and its Confirmation names `:architecture-rules`. :build-logic:check, the regression build and the coverage rules pass. The task is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Bring the docs, the skill and ADR-0009's current-state text in line, and close the todo</name>
  <files>docs/adr/0009-repository-layout-and-project-naming.md, docs/adr/0004-gsd-configuration.md, docs/adr/0010-test-levels-as-jvm-test-suites.md, docs/adr/0011-local-runtime-and-doctor.md, docs/adr/0026-one-narrow-decision-model-per-slice.md, docs/tooling.md, docs/upstream/0007-shared-testcontainer-latest-image.md, .claude/skills/verify-touched-modules/SKILL.md, .planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md (to .planning/todos/completed/)</files>
  <read_first>docs/adr/0009-repository-layout-and-project-naming.md (lines 58-79 and 145-153, 255-268), docs/tooling.md (lines 88-100), .claude/skills/verify-touched-modules/SKILL.md (lines 25-64)</read_first>
  <action>
Only prose, the skill and the todo change here, so no Kotlin or Gradle file. Each edit renames a module in place
(PD-6), except in ADR-0009, whose amendment owns the rename.

1. ADR-0009, current-state text:
   - Layout bullet: its last sentence becomes "The shared Jackson module is `backend/serialization-jackson`, the
     JVM-backend test library `backend/test-support` and the module of the backend's structure rules
     `backend/architecture-rules` (amendment of 2026-12-05)."
   - Flat names bullet: its first sentence lists the projects as "`:contracts-kernel`, `:contracts-commands`,
     `:contracts-events`, `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:architecture-rules` and
     `:command-service` under `backend/`, and `:code-rules` and `:doctor` under `tooling/` (amendment of
     2026-12-05)", each mapped with `project(":x").projectDir = file("...")`.
   - Replace the paragraph right before `### Consequences` (the one that still lists the old project paths in
     `settings.gradle.kts`) with: "The move landed in quick task 261205-dbi, in the same pull request as this
     amendment: `settings.gradle.kts` lists only flat names, and the consumers, the Qodana exclude list, the tests of
     the CI filter and of the governance check, the documentation and the Confirmation below name the new modules. No
     CI path filter and no REUSE annotation named the old paths."
   - In the More Information bullet of the amendment, the clause that announces the move as still to come becomes
     "the move followed in quick task 261205-dbi".
   - Keep everything else, including the amendment's own record of the rename. Lines at most 120 characters, no
     `will`.
2. Rename in place:
   - ADR-0004 lines 53, 236 and 237: `:test-support`.
   - ADR-0010 line 49: "the Konsist rules of `:architecture-rules` and `:code-rules` (D-17)". Line 65: "a small
     `:test-support` module in `backend/test-support` (D-18)". Line 95: `:test-support`.
   - ADR-0011 line 75: `` (`:doctor`) ``.
   - ADR-0026 Confirmation: link to
     `../../backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt`,
     with "(Konsist, in `backend/architecture-rules`)".
   - `docs/upstream/0007-shared-testcontainer-latest-image.md`: `:test-support` and the path
     `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt`.
   - Re-wrap a paragraph only where a line would pass 120 characters.
3. `docs/tooling.md`, the paragraph about the architecture suite: it opens with "The `architectureTest` suites of
   `:architecture-rules` and `:code-rules` run from `check`". It says that `:architecture-rules`
   (`backend/architecture-rules`) holds the DCB rules of the backend, among them `ContractsArchitectureTest` and
   `MessageArchitectureTest` with their existing glosses, plus the catalogue generator. It says that `:code-rules`
   (`tooling/code-rules`) holds the repository-wide hygiene rules, among them `TestNamingArchitectureTest`,
   `ContainerImageArchitectureTest` and `ScopeSanityArchitectureTest` with their glosses, and that
   `BackendScopeSanityArchitectureTest` does the same for the backend scopes. Keep the sentence about declared inputs.
4. `.claude/skills/verify-touched-modules/SKILL.md`:
   - Section 1 example: `projectDir` maps the flat names to their directories (`backend/contracts/kernel` is
     `:contracts-kernel`, `tooling/code-rules` is `:code-rules`), and a project without such a line lives at the
     directory its name names (`:platform` is `platform`).
   - Section 2: the architecture suites are
     `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`, run when
     anything under `docs/event-model/`, `docs/catalogues/`, `docs/adr/`, `backend/architecture-rules/` or `tooling/`
     changes, and the fix command is `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain`.
5. Close the source todo with the GSD verb:
   `gsd_run todo complete 2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md`, resolved as in
   `.claude/gsd-core/references/gsd-run-resolver.md`, with `--cwd` set to the worktree root. It moves the file to
   `.planning/todos/completed/` and sets `completed:` and `status: completed`. Stage the move.
6. Run the verify block. Commit as `docs(261205-dbi): name the flat tooling and backend modules in the docs and close
   the todo`.
  </action>
  <verify>
    <automated>bash <<'SH'
set -euo pipefail
F=docs/adr/0009-repository-layout-and-project-naming.md
c() { grep -v '^<!--' "$F" | grep -c -F -- "$1" || true; }
j() { tr '\n' ' ' < "$F" | tr -s ' ' | grep -o -F -- "$1" | wc -l | tr -d ' '; }
D="docs/adr/0004-gsd-configuration.md $F docs/adr/0010-test-levels-as-jvm-test-suites.md docs/adr/0011-local-runtime-and-doctor.md docs/adr/0026-one-narrow-decision-model-per-slice.md docs/tooling.md docs/upstream/0007-shared-testcontainer-latest-image.md"
mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
GL=$(git grep -l -e ':tooling:' -e 'tooling/architecture' -e 'tooling/test-support' -- . ':!.planning/quick' ':!.planning/phases' ':!.planning/debug' ':!.planning/milestones' ':!.planning/spikes' ':!.planning/research' ':!.planning/todos' ':!docs/catalogues')
test "$(printf '%s\n' "$GL" | tr '\n' ' ')" = "docs/adr/0002-codeql-kotlin-analysis.md docs/adr/0009-repository-layout-and-project-naming.md docs/adr/0018-qodana-profile-and-axon-framework-plugin.md "   # PD-6, 21 files at HEAD [HEAD=error:1 EXPECT==0]
test "$(c ':tooling:architecture')" = 0                                         # [HEAD=3 EXPECT==0]
test "$(j 'The move landed in quick task 261205-dbi')" = 1                     # [HEAD=0 EXPECT==1]
test "$(j 'the move followed in quick task 261205-dbi')" = 1                   # [HEAD=0 EXPECT==1]
test "$(j 'the next change')" = 0                                               # [HEAD=1 EXPECT==0]
test "$(j 'the JVM-backend test library `backend/test-support`')" = 1          # Layout [HEAD=0 EXPECT==1]
test "$(j '`:serialization-jackson`, `:test-support`, `:architecture-rules` and `:command-service`')" = 1   # Flat names [HEAD=0 EXPECT==1]
test "$(j '`:code-rules` and `:doctor` under `tooling/`')" = 1                 # [HEAD=0 EXPECT==1]
test "$(j '(amendment of 2026-12-05)')" -ge 23                                 # [HEAD=21 EXPECT>=23]
T=$(grep -o '\.\./\.\./backend/architecture-rules/[^)]*SliceArchitectureTest\.kt' docs/adr/0026-one-narrow-decision-model-per-slice.md)   # [HEAD=error:1 EXPECT==0]
test -f "docs/adr/$T"                                                          # ADR-0026 link resolves
test "$(grep -c -F 'backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt' docs/upstream/0007-shared-testcontainer-latest-image.md)" = 1   # [HEAD=0 EXPECT==1]
test -f backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt
test "$(tr '\n' ' ' < docs/tooling.md | tr -s ' ' | grep -o -F '`architectureTest` suites of `:architecture-rules` and `:code-rules`' | wc -l | tr -d ' ')" = 1   # [HEAD=0 EXPECT==1]
test "$(grep -c -F ':architecture-rules:architectureTest :code-rules:architectureTest' .claude/skills/verify-touched-modules/SKILL.md)" -ge 1   # [HEAD=0 EXPECT>=1]
test "$(grep -c -F ':architecture-rules:generateCatalogues' .claude/skills/verify-touched-modules/SKILL.md)" = 1   # [HEAD=0 EXPECT==1]
TD=2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md
test -f .planning/todos/completed/$TD                                          # [HEAD=error:1 EXPECT==0]
test ! -e .planning/todos/pending/$TD                                          # [HEAD=error:1 EXPECT==0]
test "$(grep -c '^status: completed' .planning/todos/completed/$TD)" = 1       # [HEAD=0 EXPECT==1]
mise x -- vale --no-global --config .vale.ini $D | grep -F '0 errors, 0 warnings'   # [HEAD=0 EXPECT==0 GUARD MUTATION: an exclamation mark ending one sentence makes Vale report 1 error (Google.Exclamation)]
mise x -- typos --isolated --config _typos.toml --force-exclude $D .claude/skills/verify-touched-modules/SKILL.md
sc() { scripts/adr/shape-check.sh "$1" | tail -1; }
test "$(sc docs/adr/0004-gsd-configuration.md || true)" = 'shape: FAIL (4)'    # [HEAD=0 EXPECT==0 GUARD MUTATION: the word aggregate in a Considered Options entry makes the verdict FAIL (5)]
test "$(sc "$F" || true)" = 'shape: FAIL (4)'                                  # [HEAD=0 EXPECT==0 GUARD MUTATION: the word aggregate in a Considered Options entry makes the verdict FAIL (5)]
test "$(sc docs/adr/0010-test-levels-as-jvm-test-suites.md || true)" = 'shape: FAIL (5)'   # [HEAD=0 EXPECT==0 GUARD MUTATION: a Coming from aggregates heading opening the Context makes the verdict FAIL (4)]
test "$(sc docs/adr/0011-local-runtime-and-doctor.md || true)" = 'shape: FAIL (4)'   # [HEAD=0 EXPECT==0 GUARD MUTATION: the word aggregate in a Considered Options entry makes the verdict FAIL (5)]
test "$(sc docs/adr/0026-one-narrow-decision-model-per-slice.md || true)" = 'shape: PASS'   # [HEAD=0 EXPECT==0 GUARD MUTATION: deleting the In this project heading makes the verdict FAIL (1)]
DF=$(git diff -U0 HEAD -- "$F")
test "$(printf '%s\n' "$DF" | grep '^+' | grep -v '^+++' | LC_ALL=en_US.UTF-8 awk 'length > 121' | wc -l | tr -d ' ')" = 0   # added ADR lines over 120 [HEAD=0 EXPECT==0 GUARD MUTATION: one added ADR line of 121 characters makes the count 1]
mise x -- editorconfig-checker
mise x -- reuse lint >/dev/null
echo T3 OK
SH</automated>
  </verify>
  <done>Outside the historical planning directories and docs/catalogues, only ADR-0002, ADR-0009 and ADR-0018 name the old paths. ADR-0009's Layout and Flat names bullets, the closing paragraph and More Information describe the landed move. The other ADRs, docs/tooling.md, UP-0007 and the verify-touched-modules skill name the new modules and commands, and the ADR-0026 link resolves. Vale reports 0 errors and 0 warnings, and every shape-check verdict is unchanged. The todo is in .planning/todos/completed/ with `status: completed`. The task is committed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| PR → governed paths | Settings, root build script, Qodana config, governance plugin, governed-paths list and the CI and governance script tests change; ADR-0003 and ADR-0015 put them behind the `governance-approved` label and the merge-hook prompt |
| Build → quality gates | The architecture rules, the Qodana exclude list and the detekt and Dokka gates decide what CI accepts; a move can weaken them silently |
| Agent worktree → main checkout | The executor works in an agent worktree; untracked residue exists only in the main checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261205-dbi-01 | Elevation of privilege | Governed files listed under Planning-time observations | high | mitigate | File tools only, no shell writes; directories moved with `git mv`; the merge hook asks the author once with the governed list; the PR carries the `governance-approved` label (orchestrator); no governed entry of `governance/governed-paths.txt` changes, only its comment |
| T-261205-dbi-02 | Tampering | Architecture rules lost or weakened by the move (scopes, ScopeSanity split, the tooling-package rule) | high | mitigate | Executed test names of both suites diffed against the 161-line baseline after Task 1 and Task 2; per-module counts 86/32 and 13/30; the support-scope package set checked as a superset of the 4 baseline packages (PD-3); declaration-location gates prove every scope member and helper is declared once; `generateCatalogues` leaves docs/catalogues unchanged |
| T-261205-dbi-03 | Repudiation | Qodana exclude list hides analysed code | medium | mitigate | Only `<module>/build` prefixes change, pinned identical in `qodana.yaml` and the governance plugin by `checkQodanaProfile` and its functional test; Qodana runs once at the end and must exit 0 |
| T-261205-dbi-04 | Tampering | Gate bypass while fixing a finding (suppression, baseline, `-x`, relaxed threshold, edited `failOnWarning`) | high | mitigate | verify-touched-modules section 5 applies; PD-8 fixes Dokka, detekt and stale-suppression findings on the moved `main` code at their cause and never touches `failOnWarning`, a detekt config or a convention; no edit of `config/detekt/**`, `qodana.yaml` beyond the exclude rename, or `.qodana/**` |
| T-261205-dbi-05 | Denial of service | CI path filter and TestKit input list follow the old paths, so a needed CI job is skipped | medium | mitigate | `scripts/ci/test-functional-test-inputs.sh` updated and run; `settings.gradle.kts` is an input of the functional-test job, so the suite runs on this PR; `scripts/governance/test-check-pr.sh` updated and run |
| T-261205-dbi-06 | Information disclosure | Repository text pushed publicly | low | accept | No secret or personal data enters any file; gitleaks runs in the pre-commit hook and CI |
| T-261205-dbi-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; no dependency is added; `libs.konsist` and `libs.detekt.core` are existing catalog entries that only change the module that declares them |
</threat_model>

<verification>
After the Task 3 commit, before the SUMMARY:

1. Qodana, once for the unit of work (verify-touched-modules section 3): `scripts/qodana.sh` with no argument, in the
   foreground or as section 4 says. Exit 0 is required. On exit 255, fix the findings at their cause, commit, and
   rerun until it exits 0. Record the exit status, the problem count and the HEAD it printed.
2. Every step of the CI Lint job, run locally through `mise x --`, read from the `lint` job of
   `.github/workflows/ci.yml`. This covers actionlint, zizmor, shellcheck over every tracked `*.sh`,
   editorconfig-checker, `reuse lint`, typos over every tracked file, Vale over every tracked `*.md`, the
   line-ending renormalisation check on a copy of the index, renovate-config-validator, `docker compose config
   --quiet`, and every `scripts/test-*.sh` and `scripts/*/test-*.sh`. All must pass.
3. `git status --short` is empty, and the three task commits are ancestors of HEAD.
</verification>

<success_criteria>
- `./gradlew projects` shows 11 flat projects and no `:tooling` project. `./gradlew doctor` reaches `:doctor:doctor`.
- The 118 architectureTest and 43 test cases run under their unchanged names, split 86/32 and 13/30 between
  `:architecture-rules` and `:code-rules`.
- The helpers live in the `main` of `:code-rules`, and `:architecture-rules` consumes them with the two plain project
  dependencies of AD-1. No test fixtures exist in `:code-rules`. The backend tables live once in `BackendScopes`.
- Only the three allowed ADRs name the old paths. ADR-0009 records the landed move and the scope split.
- The todo is completed.
- :build-logic:check, the regression build, the coverage rules, the script tests, the CI Lint steps and Qodana (exit
  0) pass with no suppression or baseline.
</success_criteria>

<output>
Create `.planning/quick/261205-dbi-move-the-tooling-modules-to-flat-project/261205-dbi-SUMMARY.md` when done. Besides
the template sections it holds:

- a Verification list as verify-touched-modules section 7 requires (each command verbatim, its result, the commit),
  including the baseline diffs, the per-module test counts and the Qodana exit status, problem count and HEAD;
- a decision table for AD-1 and PD-1 to PD-9: what was done and where, including whether any PD-8 gate reported a
  finding on the moved `main` code and how it was fixed;
- the references deliberately kept (ADR-0002, ADR-0018 and ADR-0009's own record of the rename), with the reason;
- post-merge steps for the orchestrator:
  - in the main checkout, after confirming that `git ls-files <dir>` prints nothing for each, delete
    `tooling/convention-sample`, `tooling/architecture` and `tooling/test-support` (git-ignored build output only;
    ADR-0009 `tooling/doctor` bullet, PD-7);
  - remove the closed todo's line from STATE.md "Pending Todos";
  - add the `governance-approved` label to the pull request.
</output>
