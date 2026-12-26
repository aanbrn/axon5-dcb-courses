---
phase: quick-261225-usx
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/courses.licences.gradle.kts
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
  - backend/architecture-rules/build.gradle.kts
  - .planning/todos/completed/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md
  - .planning/todos/pending/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md
  - .planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md
files_deleted:
  - .planning/todos/pending/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md
autonomous: true
requirements: [INFRA-10, INFRA-12]

must_haves:
  truths:
    - "No build script of the root build and no convention plugin that it applies declares the repository root for itself; the cases of planning decision 4 are outside: the plugins of the root project, which use their own project directory, the two scripts of the build-logic build, which reach it through `..`, and `ArchitectureScopes.repositoryRoot` of `:code-rules`, which a test JVM finds without Gradle"
    - "`courses.licences`, `courses.kotlin-library`, `courses.architecture-tests` and `backend/architecture-rules/build.gradle.kts` read root files through Gradle's `layout.settingsDirectory`, without a local value, a comment or a suppression for it"
    - "Every task gets the same root files as before: `:build-logic:check` and the root `build` pass with the configuration cache and isolated projects on, and a forced `generateCatalogues` leaves the committed pages unchanged"
    - "The closed todo says why no extension was written"
    - "Every line citation in `.planning/todos/pending` into `courses.kotlin-library.gradle.kts` names the lines that hold the cited code"
  artifacts:
    - path: "build-logic/src/main/kotlin/courses.licences.gradle.kts"
      provides: "The licence policy file, read from the settings directory"
      contains: "layout.settingsDirectory.file(LicencePolicy.PATH)"
    - path: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      provides: "`.java-version`, the detekt configuration and the module path, read from the settings directory"
      contains: "layout.settingsDirectory.file(\"config/detekt/detekt.yml\")"
    - path: "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts"
      provides: "The two scanned file trees below the settings directory"
      contains: "fileTree(layout.settingsDirectory)"
    - path: "backend/architecture-rules/build.gradle.kts"
      provides: "The directory of the catalogues below the settings directory"
      contains: "layout.settingsDirectory.dir(\"docs/catalogues\")"
    - path: ".planning/todos/completed/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md"
      provides: "The closed todo with the reason for the other solution"
      contains: "## Outcome"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.licences.gradle.kts"
      to: "governance/dependency-licences.json"
      via: "the policy input of `checkDependencyLicences`"
      pattern: "policy\\.set\\(layout\\.settingsDirectory\\.file\\(LicencePolicy\\.PATH\\)\\)"
    - from: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      to: "config/detekt/detekt.yml"
      via: "the configuration of every detekt task"
      pattern: "layout\\.settingsDirectory\\.file\\(\"config/detekt/detekt\\.yml\"\\)"
    - from: "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts"
      to: ".planning/REQUIREMENTS.md"
      via: "the scanned data files, an input of the `architectureTest` suite"
      pattern: "fileTree\\(layout\\.settingsDirectory\\)"
    - from: "backend/architecture-rules/build.gradle.kts"
      to: "docs/catalogues/business-rules.md"
      via: "the output directory of `generateCatalogues`"
      pattern: "layout\\.settingsDirectory\\.dir\\(\"docs/catalogues\"\\)"
---

<objective>
Remove the four declarations of the repository root. Three convention plugins and the build script of
`:architecture-rules` each declare `val rootDirectory` with the same incubating expression, the same suppression and
nearly the same comment, and two of the comments point to another copy (questions 2 and 3 of ADR-0029, audit item T-79).
Gradle has a stable name for that directory, `layout.settingsDirectory`, and the four scripts read it from there.

Purpose: Gradle is the one owner of where the root is, so the build neither explains it nor suppresses anything for it.

Output: four scripts without a declaration of the root, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md
@.claude/skills/verify-before-commit/SKILL.md
@build-logic/src/main/kotlin/courses.licences.gradle.kts
@build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
@build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
@backend/architecture-rules/build.gradle.kts

A quick item has no CONTEXT.md, so the decisions below are the planning decisions of this plan, taken at b016fc60, the
base of the lane branch. Planning built the whole change of task 1 on a scratch clone of that commit.

- Five functional test classes passed: `ConventionsFunctionalTest`, `DependencyLicenceCheckFunctionalTest`,
  `StaleSuppressionCheckFunctionalTest`, `QualityGatesFunctionalTest` and `TestSuitesFunctionalTest`. Their fixtures
  apply the changed plugins to a nested module, with the configuration cache and isolated projects.
- `detektMain` and `detektPrecompiledScripts` of build-logic, `spotlessCheck`, `checkBuildScripts` and the `check` of
  `:code-rules`, `:architecture-rules` and `:contracts-kernel` passed. A forced `generateCatalogues` left
  `docs/catalogues` unchanged.
- An init script compared the new and the old expression in the root project and in each of the 11 modules under isolated
  projects: the two directories are equal everywhere.
- Planning did not run the whole `:build-logic:check` on this change, nor the root `build`, nor Qodana.
</context>

<planning_decisions>
1. **The scripts use `layout.settingsDirectory`, and there is no extension.** This differs from the text of the todo, by
   decision of the orchestrator. The todo asked for `Project.repositoryRoot` because the expression was long, incubating
   and explained in four copies. That cause is gone: `ProjectLayout.getSettingsDirectory()` gives the same directory, is
   safe under isolated projects, exists since Gradle 8.13 and is not incubating in 9.9.4 (javadoc of 9.9.4 and the
   annotations of the installed jar), and the user guide shows it for files that a multi-project build shares. Gradle is
   the one owner of where that directory is. A one-line wrapper around a stable call would only add a file, an entry in
   the governed list and an ask rule (the working rule "Simplest first" and ADR-0029).
2. **Every use is inline, in all four files.** A local value would declare the root again, one copy per file.

   | File | Uses |
   |---|---|
   | `courses.licences.gradle.kts` | 1 |
   | `courses.kotlin-library.gradle.kts` | 4; the call that sets `modulePath` passes 120 characters, so Spotless puts its argument on a line of its own |
   | `courses.architecture-tests.gradle.kts` | 2 |
   | `backend/architecture-rules/build.gradle.kts` | 3; `cataloguesDirectory` stays, because it names another directory and has two uses |
3. **The scripts get no new comment.** The name of the call says what it is, and a read through the root project fails
   the build at once under isolated projects. The convention stands in `.planning/codebase/CONVENTIONS.md` (follow-up
   place 1).
4. **No other build script declares the repository root.** Planning searched every Kotlin script and source:
   - `courses.root`, `courses.governance`, `courses.coverage` and the tasks they register use `layout.projectDirectory`.
     They are applied to the root project alone, so this is their own project directory, and nothing changes there.
   - `build-logic/build.gradle.kts` and `build-logic/settings.gradle.kts` reach the repository through `..`. The settings
     directory of that build is `build-logic/`, so the call does not help there.
   - `ArchitectureScopes.repositoryRoot` of `:code-rules` is a `Path` that a test JVM finds without Gradle.
5. **No new test.** The functional tests already read `.java-version`, the detekt configuration and the licence policy of
   the fixture root from the module `:lib`, so a wrong directory fails them.
6. **Two commits.** The second holds only planning records, so the slow gates run once.

`courses.licences` and `courses.kotlin-library` are governed paths. The pull request needs the `governance-approved`
label, and an edit can ask the author. No new path has to be governed.

Review questions of ADR-0029 for each whole artifact after the change:

| Artifact | Answers |
|---|---|
| `courses.licences.gradle.kts` | yes to all four |
| `courses.kotlin-library.gradle.kts` | questions 2 and 3 yes; questions 1 and 4 no, which the open todo "Rename courses.kotlin-library to courses.kotlin-jvm and move its gates out" owns |
| `courses.architecture-tests.gradle.kts` | yes to all four |
| `backend/architecture-rules/build.gradle.kts` | questions 2 and 3 yes; questions 1 and 4 no for the module, which the open todo "Split :architecture-rules into :backend-rules and :catalogues" owns |
</planning_decisions>

<follow_up_places>
These places become stale with this item and are closed to this lane. The executor changes none of them and copies the
list into the SUMMARY. The line numbers of the places are those of b016fc60.

1. `.planning/codebase/CONVENTIONS.md:402-403`: root files are read through `layout.settingsDirectory` in place of
   `isolated.rootProject.projectDirectory`. The reason in that sentence stays.
2. `.planning/codebase/CONVENTIONS.md:142-145`: `Project.isolated` leaves the list of incubating Gradle types, and
   `backend/architecture-rules/build.gradle.kts` leaves the examples, because it suppresses nothing any more. What
   remains are the JVM test suites (`courses.test-suites.gradle.kts`) and the repositories block
   (`courses.settings.settings.gradle.kts`).
3. `.planning/codebase/CONCERNS.md:193`: `courses.licences.gradle.kts:30-39` becomes `:25-34`, and
   `courses.kotlin-library.gradle.kts:66-77,142` becomes `:64-75,180`. The second citation is wrong at b016fc60 already:
   the code it was written for on 2026-12-06 stands at `:69-80,183` there.
4. `.claude/CLAUDE.md:229` is generated from the first line of the bullet of place 1. Run `generate-claude-md` after the
   edits; the line stays as it is when that first line stays.

`.planning/STATE.md:162` lists the todo as pending. The orchestrator removes the line when it closes the batch.
</follow_up_places>

<detector_outcomes>
- API coverage checkpoint: the detector ran over this plan and returned `detected: false`, so no `COVERAGE.md` is
  needed. On the first draft it fired once, on Gradle's own name for its test-suite DSL. That is no external service,
  and the sentence was reworded.
- Assumption-delta checkpoint: `assumption-delta scan` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP section, so it does not fire.
- Schema push gate: no schema file is in scope, so it does not fire.
- Security: the `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: Read the root files through layout.settingsDirectory in the three plugins and in :architecture-rules</name>
  <files>build-logic/src/main/kotlin/courses.licences.gradle.kts, build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts, build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts, backend/architecture-rules/build.gradle.kts</files>
  <precondition>`docker info` succeeds, because the root `build` starts containers.</precondition>
  <read_first>
    - the three plugin scripts and backend/architecture-rules/build.gradle.kts, whole
  </read_first>
  <action>
Edit every file with the file tools, never with a shell write: two of the plugins are governed paths. When the author
declines a prompt, stop and report.

1. In `courses.licences`, `courses.kotlin-library` and `courses.architecture-tests`, delete the declaration of the root
   directory together with its comment, its `@Suppress` line and one of the two blank lines around it. Write
   `layout.settingsDirectory` at every place that used the deleted value: one in `courses.licences`, four in
   `courses.kotlin-library`, two in `courses.architecture-tests`. The `@Suppress` above `testing` in
   `courses.architecture-tests` stays, because Gradle still marks the JVM test suites as incubating.
2. In `courses.kotlin-library`, the argument of `modulePath.set` goes on a line of its own with a trailing comma, the
   form that ktfmt gives it.
3. Do the same as in step 1 in `backend/architecture-rules/build.gradle.kts`, with three uses: `cataloguesDirectory`,
   `workingDir` and the file tree of `generateCatalogues`. The paragraph about the root directory leaves the comment
   block with the empty comment line above it, so that the text about the catalogues stands directly above
   `cataloguesDirectory`.
4. Add no comment, no local value and no helper for the directory. Change nothing else in these files: no include or
   exclude pattern, no path and no other comment. Leave the places of planning decision 4 alone.
5. Stage the four paths by name and run the checks of the verify block on exactly that content, one Gradle build at a
   time. `generateCatalogues` needs its own invocation: together with an `architectureTest` task Gradle stops with an
   implicit dependency between the two, on b016fc60 too.
6. Make one commit with the subject `refactor(build-logic): read root files through Gradle's settings directory`.
  </action>
  <verify>
    <automated>git grep -l -e 'isolated\.rootProject' -e 'rootProject\.layout' -e 'rootProject\.file' -e 'rootProject\.projectDir' -e rootDir -- '*.kts' '*.kt'; test "$?" = 1</automated>
    <!-- exit status of git grep, 1 means no match and 128 an error [HEAD=0 EXPECT==1]; at HEAD it lists the four scripts; no test can prove that a declaration is absent -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- detekt, Dokka and the whole TestKit suite in its lanes, every fixture build with the configuration cache and isolated projects; about 8 minutes on a busy machine, tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build with the settings of gradle.properties (configuration cache with problems=fail, isolated projects): checkDependencyLicences, detekt and architectureTest of every module; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew :architecture-rules:generateCatalogues --rerun --console=plain && git diff --exit-code -- docs/catalogues</automated>
    <!-- the one use that `build` does not run; it passes at HEAD too, because the output must not change -->
  </verify>
  <done>One commit changes the four scripts. None of them declares the root directory, comments on it or suppresses `UnstableApiUsage` for it. `:build-logic:check`, the root `build` and `generateCatalogues` pass on the committed content, and the catalogue pages did not change.</done>
</task>

<task type="auto">
  <name>Task 2: Close the todo with its reason and repoint the pending todos that cite courses.kotlin-library by line</name>
  <files>.planning/todos/completed/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md, .planning/todos/pending/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md, .planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md</files>
  <read_first>
    - the three todo files, whole
    - .planning/todos/completed/2026-12-20-split-the-build-logic-packages-by-concern.md, for the front matter and the Outcome section of a closed todo
  </read_first>
  <action>
1. Move the todo of this item from `.planning/todos/pending/` to `.planning/todos/completed/` with `git mv`, and add
   `completed: <today's date>` and `status: completed` at the end of its front matter. Leave the Problem and Solution
   sections as they are: they describe the state they were written for. Add a section `## Outcome` at the end that says:
   - Done in quick task 261225-usx. The four declarations are gone, but the Solution above was not followed: there is
     no extension.
   - The four scripts read `layout.settingsDirectory`. Gradle gives every project the same directory there, and the call
     is stable since Gradle 8.13. The expression of the copies was incubating, which is why each needed a suppression and
     a comment.
   - Gradle owns where the directory is, so an extension around one stable call would only have added a file, an entry in
     the governed list and an ask rule.
2. Repoint the citations of `courses.kotlin-library.gradle.kts` in the front matter and in the prose of the two pending
   todos. Task 1 removes five lines above all of them and adds two at `modulePath`:
   - "Guard the detekt wiring": `58-62` becomes `53-57`, and `156-170` becomes `153-167`. Its citations of
     `build-logic/build.gradle.kts` stay.
   - "Rename courses.kotlin-library": `64-192` becomes `59-189`, `74` becomes `69`, `194-235` becomes `191-232`, and
     `204` becomes `201`. Its citations of other files stay.
   Open the plugin at the new lines and compare. When Spotless or an edit left other lines, use the real ones.
3. Make one commit with the subject `docs(planning): close the repository root todo and repoint two todos`.
  </action>
  <verify>
    <automated>t=2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md; test ! -e ".planning/todos/pending/$t" && grep -q '^status: completed$' ".planning/todos/completed/$t" && sed -n '/^## Outcome$/,$p' ".planning/todos/completed/$t" | grep -q 'layout\.settingsDirectory'</automated>
    <!-- fails at HEAD: the todo is pending -->
    <automated>f=build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts; sed -n 53p "$f" | grep -q '^detekt {' && sed -n 69p "$f" | grep -q '^val checkStaleSuppressions' && sed -n 153p "$f" | grep -q 'detektStaleSuppression' && sed -n 201p "$f" | grep -q '"checkTestFixtures"'</automated>
    <!-- the new lines hold the cited code; fails at HEAD -->
    <automated>test "$(grep -hE ':(58-62|156-170|64-192|74|194-235|204)([^0-9-]|$)' .planning/todos/pending/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md .planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md | wc -l | tr -d ' ')" = 0</automated>
    <!-- lines with an old citation [HEAD=9 EXPECT==0] -->
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
  </verify>
  <done>The todo is in `completed/` with its date, its status and the reason why no extension was written, and the two pending todos cite the lines that hold the code they describe.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request to the required build gates | the changed lines decide from which directory every module takes the licence policy, the detekt configuration and `.java-version` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-usx-02 | Tampering | the call resolves to another directory, so the trees of `architectureTest` are empty and an edit that breaks a rule gets a cached green result | low | mitigate | planning compared the old and the new directory in every project; the functional tests and the root `build` read root files through the call |
| T-usx-SC | Tampering | npm/pip/cargo installs | low | accept | the item installs no package and adds no dependency |

T-usx-01 of the first draft concerned a new file outside the governed list. This plan adds no file, and the lines that
choose the policy files stay in the two governed plugins.
</threat_model>

<verification>
- Every command of both verify blocks passes on exactly the content that is committed.
- `git status --porcelain` is empty after the second commit except for the planning files of the batch.
- The orchestrator runs `scripts/qodana.sh` once on the merged branch, and `mise x -- scripts/lint.sh` before the push.
</verification>

<success_criteria>
- No build script of the root build and no convention plugin that it applies declares the repository root for itself. The
  four places read it from `layout.settingsDirectory`. Outside this are the cases of planning decision 4: the plugins of
  the root project, the two scripts of the build-logic build, and `ArchitectureScopes.repositoryRoot` of `:code-rules`.
- No suppression of `UnstableApiUsage` remains for it, and the comments that point from copy to copy are gone.
- The build works with isolated projects and the configuration cache as before.
- The SUMMARY holds the list of `<follow_up_places>` and says that the solution differs from the text of the todo.
</success_criteria>

<output>
Create `.planning/quick/261225-usx-declare-one-repositoryroot-extension-for-the-convention-plug/261225-usx-SUMMARY.md`
when done, with the Verification list of the verify-before-commit skill, decision 1 as the difference from the todo, and
the list of `<follow_up_places>`.
</output>
