---
phase: quick-261205-cel
plan: 01
subsystem: docs
tags: [adr, gradle, project-naming, tooling-regrouping]
requires: []
provides:
  - "ADR-0009 rationale for flat Gradle project names corrected, with the fully mirrored option compared"
  - "Flat-name rule widened to every project of the build and the regrouping of tooling/ recorded"
affects: [settings.gradle.kts, tooling/, backend/, docs/adr]
key-files:
  created: []
  modified:
    - docs/adr/0009-repository-layout-and-project-naming.md
decisions:
  - "ADR-0009 keeps flat backend names (D-01) and now rests them on unique leaf names, short task paths and Gradle's empty-projects best practice"
  - "Every Gradle project gets a flat name mapped with projectDir; :tooling:doctor becomes :doctor in the move"
  - "tooling/ regrouped into :test-support, :architecture-rules, :code-rules and :doctor; shared helpers become testFixtures of :code-rules"
requirements: [DOC-03]
status: complete
actuals:
  tokens: 3700
  tasks: 2
  commits: 2
plan_head_before: 9ccd1c7a8b3b6ce21591085bda1e0c59766aed59
plan_head_after: 8dfee0cd291b51917ab86f9dead7f6e56b555136
completed: 2026-12-05
---

# Phase quick-261205-cel Plan 01: Amend the ADR-0009 rationale for flat Gradle project names Summary

ADR-0009 now compares the flat backend names against the fully mirrored `:backend:contracts:kernel` option, rests them on
unique leaf names, short already-referenced task paths and Gradle's "Avoid Unintentionally Creating Empty Projects" best
practice, widens the flat-name rule to every project of the build and records the regrouping of `tooling/` that the next
quick task executes.

## What changed

- Task 1 (`1e7e0e5`): front matter date, three Decision Drivers, four-way Considered Options, narrowed Flat names bullet,
  Pros and Cons (flat names, new `### Fully mirrored nested project paths`, renamed `### Nested project paths that do
  not mirror the tree`), the dated amendment paragraph, a More Information bullet and a new revisit criterion.
- Task 2 (`8dfee0c`): the naming-rule paragraph (every project flat, `:tooling:doctor` rename as the cost), the
  regrouping rationale, seven module and rule bullets, the closing paragraph, two Consequences bullets and the extended
  More Information bullet with the ScopeSanity revisit criterion.
- Only `docs/adr/0009-repository-layout-and-project-naming.md` changed outside `.planning`. The Layout bullet, the
  project list of the Flat names bullet, the title, the status, the decision-makers and the Confirmation line naming
  `:tooling:architecture` are unchanged. The source todo stays in `.planning/todos/pending/` until the move task
  completes.

## Verification

Each verify block of the plan ran from the worktree root on the content that was then committed.

- `bash <Task 1 verify block>` (runs `mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --rerun --console=plain`, vale, typos, editorconfig-checker, `reuse lint`, shape-check and the content gates): `BUILD SUCCESSFUL`, vale 0 errors 0 warnings 0 suggestions, `T1 OK`; commit `1e7e0e5`.
- `bash <Task 2 verify block>` (the same Gradle, vale, typos, editorconfig-checker, reuse and shape-check gates plus the class-placement and token gates): `BUILD SUCCESSFUL`, vale 0 errors 0 warnings 0 suggestions, `T2 OK`; commit `8dfee0c`.
- `mise x -- vale --no-global --config .vale.ini docs/adr/0009-repository-layout-and-project-naming.md`: first run on the Task 2 text found 1 error (`Steiger`) and 1 warning (`will`); fixed by rewording, then `0 errors, 0 warnings and 0 suggestions in 1 file`.
- shape-check (inside both blocks): `shape: FAIL (4)` with `PASS reads-on-its-own` and `PASS no-aggregates-option`, the same verdict as at 93bdc63.
- `git diff --name-only 93bdc63 -- ':!.planning'`: the ADR only.
- lefthook pre-commit (format, gitleaks, reuse, typos, vale): passed on both commits.
- Qodana, the module `check` tasks and the coverage rules do not apply: no Kotlin or Gradle file changed (verify-touched-modules section 3). The architecture suite ran inside the verify blocks because `docs/adr/` changed.

## Decision coverage

| Decision | Where it stands in ADR-0009 |
|----------|-----------------------------|
| D-01 | Decision Outcome: amendment paragraph and Flat names bullet; More Information bullet (decision unchanged) |
| D-02 | Considered Options (four layout options); Pros and Cons `### Fully mirrored nested project paths` |
| D-03 | Flat names bullet (intermediate-project argument narrowed, image-name argument removed as a reason); Pros and Cons `### Nested project paths that do not mirror the tree` |
| D-04 | Decision Drivers (three added drivers); Flat names bullet; Pros and Cons of the flat option; amendment paragraph |
| D-05 | Decision Outcome: naming-rule paragraph; last sentence of the Flat names bullet; Consequences (Good and Bad bullets); More Information |
| D-06 | Regrouping paragraph and the `backend/test-support` bullet |
| D-07 | The `backend/architecture-rules` and `tooling/code-rules` bullets (all 17 classes, generator, name rationale) |
| D-08 | The Shared helpers bullet |
| D-09 | The "What Konsist checks does not change" bullet |
| D-10 | The "The frontend stays out" bullet |
| D-11 | The `tooling/doctor` bullet; naming-rule paragraph (rename cost) |
| D-12 | The `tooling/doctor` bullet (convention-sample deleted with the move) |
| D-13 | Closing paragraph of the amendment; More Information ("the move is the next change") |
| DISC-1 | Shared helpers bullet: `implementation(testFixtures(project(":code-rules")))` next to `architectureTestImplementation(testFixtures(project(":code-rules")))` |
| DISC-2 | `KotlinCodeViewTest` and `SuppressAnnotationTest` in the `:code-rules` bullet; `MarkdownTableTest` and `RequirementsTest` in the `:architecture-rules` bullet |
| DISC-3 | Amendment paragraph, in-place `(amendment of 2026-12-05)` markers, More Information bullet, front matter date |

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Gradle link as a reference-style link.**
- **Found during:** Task 1 verify (added lines over 120 characters).
- **Issue:** the inline link to the best-practice anchor put the line at 150 characters.
- **Fix:** reference-style link `[empty-projects]` with its definition at the end of the file (119 characters).
- **Files modified:** `docs/adr/0009-repository-layout-and-project-naming.md`
- **Commit:** `1e7e0e5`

**2. [Rule 1 - Bug] Vale findings in the Task 2 text.**
- **Found during:** Task 2 verify.
- **Issue:** `Vale.Spelling` rejects `Steiger`, and `Google.Will` warns on "will get".
- **Fix:** `Steiger` in inline code (the plan keeps the token as a gate), "gets test support of its own" for the frontend sentence. No Vale vocabulary change.
- **Commit:** `8dfee0c`

**3. [Rule 2 - Clarity] Plan-local decision IDs left out of the ADR text.**
- **Issue:** the plan cites D-05..D-13 as the source of each sentence, but ADR-0009 already uses D-01, D-02, D-04, D-43 and D-44 for the Phase 2 decisions, so a reader would take D-06 or D-08 for a Phase 2 decision.
- **Fix:** the ADR text carries no D-06..D-13 references; the table above maps each to its place.
- **Commit:** `8dfee0c`

**4. [Instruction conflict] Commit trailer.** The plan asks for `Co-Authored-By: Claude Opus 5.5`. The executor is Sonnet 5.5 and the attribution instruction of this session names that model, so both commits carry `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`.

## Places where leaf names surface that were not shown, and left out

- Per-module Kover report titles: `koverHtmlReport` was not run; the plan allowed naming it only after reading the title.
- IDE module names and Qodana report names: no evidence in this checkout.
- Shown and named in the ADR: the jar names (`contracts-kernel.jar`, `contracts-kernel-test-fixtures.jar`, seen in the
  main checkout's `backend/contracts/kernel/build/libs/`) and the default Maven artifact id, which Gradle's Maven
  publishing documentation derives from `Project.getName()` (no publication exists; the ADR names it only as a later
  consequence).
- The Gradle statement about a missing project directory is limited to what the Gradle 8 upgrade guide says ("Upgrading
  from 8.4 and earlier", "Including projects without an existing directory": warning, and from 9.0.0 no run). The guide
  speaks of an added project and is silent about intermediate projects; the ADR says so and states that the case was not
  exercised.

## Out of scope: references the move task updates (carried forward unchanged)

Live search on 2026-12-05 (`git grep` over tracked files, leaving out the historical planning directories quick,
phases, debug, milestones, spikes, research and todos under `.planning/` and the generated `docs/catalogues`), for the
project paths `:tooling:doctor`, `:tooling:architecture`, `:tooling:test-support` and for the directories that move,
`tooling/architecture` and `tooling/test-support`:

- Project paths:
  - `settings.gradle.kts` lines 8-13 (layout comment) and 22-24 (include list); the new `projectDir` lines (governed).
  - `backend/command-service/build.gradle.kts:61` (`integrationTestImplementation(project(":tooling:test-support"))`).
  - `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt:18` (KDoc).
  - `docs/adr/0004-gsd-configuration.md` lines 53, 236, 237.
  - `docs/adr/0009-repository-layout-and-project-naming.md`: the Confirmation line and the project lists of the Layout
    and Flat names bullets.
  - `docs/adr/0010-test-levels-as-jvm-test-suites.md` lines 49, 65, 95.
  - `docs/adr/0011-local-runtime-and-doctor.md:75` (`:tooling:doctor`).
  - `docs/tooling.md:93`.
  - `docs/upstream/0007-shared-testcontainer-latest-image.md:49`.
  - `gradle/libs.versions.toml:24` (comment).
  - `.claude/skills/verify-touched-modules/SKILL.md` lines 32, 58, 63 (the suite and `generateCatalogues` task paths).
- Directories that move:
  - `build-logic/src/main/kotlin/courses.governance.gradle.kts` lines 235-236 (line 237, `tooling/doctor/build`, stays).
  - `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektSuppressionSites.kt` lines 9, 10,
    207 (KDoc).
  - `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:245`.
  - `docs/adr/0026-one-narrow-decision-model-per-slice.md` lines 123-124 (a link to `SliceArchitectureTest.kt`).
  - `docs/upstream/0007-shared-testcontainer-latest-image.md:54`.
  - `governance/governed-paths.txt:88` (comment).
  - `qodana.yaml` lines 42-43 (governed).
  - `scripts/ci/test-functional-test-inputs.sh:283`.
  - `scripts/governance/test-check-pr.sh:995`.
  - Inside the moving code: `ArchitectureScopes.kt` lines 25, 94, 141 (`TOOLING_ROOT` and the scopes built from it) and
    `ScopeSanityArchitectureTest.kt` lines 96, 115.
- Unchanged by the rename: every `./gradlew doctor` call and every `tooling/doctor` directory path.
- The deletion of `tooling/convention-sample/` (untracked, nothing to commit).

Note for the move task: `ArchitectureScopes` also holds tables that only the backend rules read (`CONTRACTS_ROOT`,
`SLICE_PACKAGE`, `DIAGNOSTICS_PACKAGE`, `allowedAxonPackages`, `CROSS_CUTTING_PACKAGES`, `contractsModules`); as test
fixtures of `:code-rules` they would sit in a tooling module unless the scopes are split (the same split the ADR names for
ScopeSanity).

The source todo `.planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md`
stays in `pending/` until the move task completes.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- `docs/adr/0009-repository-layout-and-project-naming.md` present and modified; `git diff --name-only 93bdc63 -- ':!.planning'` lists only it.
- Commits `1e7e0e5` and `8dfee0c` are ancestors of HEAD (`8dfee0cd291b51917ab86f9dead7f6e56b555136`); `git rev-list --count 9ccd1c7..HEAD` is 2.
- The source todo is still in `.planning/todos/pending/`.
