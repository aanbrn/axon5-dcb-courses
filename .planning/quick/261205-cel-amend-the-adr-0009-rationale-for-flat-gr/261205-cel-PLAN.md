---
phase: quick-261205-cel
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0009-repository-layout-and-project-naming.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 70000
  raw_tokens: 70000
  tasks: 2
  confidence: low

must_haves:
  truths:
    - "ADR-0009 keeps its decision that backend projects have flat Gradle names mapped with projectDir (D-01) and widens it, by the author's decision of 2026-12-05, to every project of the build (D-05); title, status, decision-makers and the current-state text (the Layout bullet, the project list of the Flat names bullet and the Confirmation line that names `:tooling:architecture`) are unchanged; only the front matter date moves to 2026-12-05"
    - "The fully mirrored option (`:backend:contracts:kernel`, `:backend:command-service`) is a Considered Option and has its own Pros and Cons subsection: it mirrors the tree, needs no projectDir line, has a directory for every path segment and keeps the image names, but gives generic leaf names, longer task paths than the ones already referenced, and synthesized empty `:backend` and `:backend:contracts` projects (D-02)"
    - "The intermediate-project argument is narrowed to nested paths that do not mirror the tree, the image-name argument no longer counts as a reason for flat names (CICD-10 derives image names from project.name, the last path segment, in either layout), and the deciding arguments are stated: unique leaf project names, short task paths that CI, the GSD gate command and the docs already reference, and Gradle's best practice 'Avoid Unintentionally Creating Empty Projects' (flat name plus Project.projectDir, no empty intermediate project) (D-03, D-04)"
    - "A dated amendment in Decision Outcome records the regrouping: `:test-support` in backend/test-support; `:architecture-rules` in backend/architecture-rules with the ten DCB rule classes, CatalogueArchitectureTest and the catalogue generator; `:code-rules` in tooling/code-rules with the six repository-wide hygiene classes; the shared helpers as testFixtures of `:code-rules`; `:tooling:doctor` renamed `:doctor` in tooling/doctor; the frontend stays out; the convention-sample residue is deleted (D-06..D-12)"
    - "The amendment records the author's decision of 2026-12-05 that every Gradle project gets a flat name mapped with projectDir and no nested project path remains, with Gradle's best practice as the deciding argument (one naming rule for the whole build, no empty intermediate `:tooling` project) and the rename of `:tooling:doctor` as the cost, stated as the live references show it; no paragraph defends nested tooling paths (D-05)"
    - "The amendment says where the catalogue generator in `main` of `:architecture-rules` reaches ArchitectureScopes: `implementation(testFixtures(project(\":code-rules\")))`, next to `architectureTestImplementation(testFixtures(project(\":code-rules\")))` for the rules, so the helpers keep one home and are never duplicated (D-08, DISC-1)"
    - "Every technical claim the amendment adds is backed by this checkout, the Gradle documentation or the planning-time observations of this plan; a place where leaf names surface that cannot be shown is left out and listed in the SUMMARY"
    - "Only docs/adr/0009-repository-layout-and-project-naming.md changes outside .planning; checkAdrs, spotlessCheck, the architecture suite, Vale (0 errors, 0 warnings), typos, editorconfig-checker and reuse lint pass, and shape-check prints the same verdict as at 93bdc63"
  artifacts:
    - path: docs/adr/0009-repository-layout-and-project-naming.md
      provides: "Corrected rationale for flat project names, widened to every project, and the dated regrouping decision for tooling/"
      contains: "Amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, quick task 261205-cel):"
  key_links:
    - from: docs/adr/0009-repository-layout-and-project-naming.md
      to: settings.gradle.kts
      via: "The Flat names bullet and the amendment describe the include list and the projectDir mapping that the next quick task changes"
    - from: docs/adr/0009-repository-layout-and-project-naming.md
      to: tooling/architecture/build.gradle.kts
      via: "The amendment assigns the generateCatalogues task, the catalogue generator and each architectureTest class of this module to :architecture-rules or :code-rules"
    - from: docs/adr/0009-repository-layout-and-project-naming.md
      to: .planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md
      via: "Author decisions of 2026-11-30 (D-01..D-13 of this plan, with D-05 replaced on 2026-12-05)"
---

<objective>
Amend ADR-0009 with a dated amendment that corrects the rationale for flat Gradle project names (D-01), widens the
flat-name rule to every project of the build (D-05) and records the author's regrouping of `tooling/`, without moving
any module (D-13).

The rationale fix adds the fully mirrored option `:backend:contracts:kernel` (D-02), narrows the intermediate-project
and image-name arguments to what holds (D-03) and states the deciding arguments: unique leaf names, short
already-referenced task paths and Gradle's best practice against empty intermediate projects (D-04). The regrouping
decision moves `:tooling:test-support` to `backend/test-support` as `:test-support` (D-06), splits
`:tooling:architecture` into `:architecture-rules` and `:code-rules` with the shared helpers as test fixtures (D-07,
D-08), keeps what Konsist checks unchanged (D-09), keeps the frontend out (D-10), renames `:tooling:doctor` to `:doctor`
in its directory (D-11) and deletes the convention-sample residue (D-12).

Purpose: the ADR is the record the next quick task implements and the reference a reader coming to this repository
trusts; its current rationale compares against a non-mirroring path only and gives an image-name reason that holds for
both layouts.
Output: one edited file, `docs/adr/0009-repository-layout-and-project-naming.md`, in two commits.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md
@docs/adr/0009-repository-layout-and-project-naming.md
@docs/templates/adr.md
@.claude/skills/verify-touched-modules/SKILL.md
@settings.gradle.kts
@tooling/architecture/build.gradle.kts

## Decisions (author; locked)

From the source todo (2026-11-30), except D-05, D-07's hygiene-module name, D-08's fixture owner and D-11, which the
author's decision of 2026-12-05 replaced (the orchestrator relayed it as the answer to the planner's recommendation).

- D-01: Keep the flat backend names (option A, confirmed by the author on 2026-11-30). The amendment corrects the
  rationale; the decision for the backend stands.
- D-02: Add the fully mirrored option (`:backend:contracts:kernel`) with its pros and cons.
- D-03: Narrow the intermediate-project argument and the image-name argument to what holds, or remove them.
- D-04: State the deciding arguments: unique leaf project names (a mirrored tree gives generic names such as `kernel`,
  `events`, `commands`, `queries`); short task paths such as `:command-service:integrationTest` that CI, the GSD gate
  command (`workflow.test_command`) and the docs already reference; and Gradle's best practice "Avoid Unintentionally
  Creating Empty Projects" (a flat name with `Project.projectDir` for a project in a nested directory, no empty
  intermediate project).
- D-05 (author, 2026-12-05; replaces the nested `:tooling:*` names of 2026-11-30): every Gradle project gets a flat
  name mapped with `projectDir`; no nested project path remains in the build; directories stay where they are. The
  amendment cites Gradle's best practice as a deciding argument: one naming rule for the whole build, no empty
  intermediate `:tooling` project. It contains no paragraph that defends nested tooling paths and no revisit criterion
  for them. The cost it records is that the next task also renames `:tooling:doctor`, written as the live references
  show it (see Planning-time observations).
- D-06: Move `:tooling:test-support` to `backend/test-support`, named `:test-support` and mapped with `projectDir`, like
  `:serialization-jackson`. It is a JVM-backend test library (Testcontainers, `AxonServerEnvironment`, PostgreSQL) that
  `:command-service` uses through `integrationTestImplementation`; the name `tooling` hides that it is backend-only while
  the frontend will get its own test support. The move is cheapest now, while `:command-service` is its only consumer,
  before the query service and the BFF add more.
- D-07: Split `:tooling:architecture` (decided after an inventory of the 21 test classes and the `main` code):
  - `backend/architecture-rules`, named `:architecture-rules`, mapped with `projectDir`. Name rationale (author): bare
    `architecture` reads as a module that holds the architecture itself; `architecture-tests` names the mechanism, which
    the `architectureTest` suite and the `courses.architecture-tests` plugin already show, and would not cover the
    catalogue generator; `-rules` pairs with `:code-rules` and fits the generator, which builds the business-rule and
    rejection catalogues from the same rules and `RuleTag` tags. It gets `ContractsArchitectureTest`,
    `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`,
    `DiagnosticsIsolationArchitectureTest`, `SliceArchitectureTest`, `IdentifierArchitectureTest`,
    `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `EventModelPageArchitectureTest`, and the catalogue
    generator: `catalogue/*` in `main`, the `generateCatalogues` task and `CatalogueArchitectureTest`. The generator reads
    backend sources and `.planning/REQUIREMENTS.md` and writes `docs/catalogues/`.
  - `tooling/code-rules`, named `:code-rules` (2026-12-05; the 2026-11-30 name was nested under `:tooling`), mapped with
    `projectDir`. It gets the repository-wide Kotlin hygiene rules, which also scan `build-logic`, `scripts/` and
    `tooling`: `CompilerSuppressionArchitectureTest`, `BuildLogicDetektSuppressionArchitectureTest`,
    `SuppressReasonArchitectureTest`, `ContainerImageArchitectureTest`, `TestNamingArchitectureTest`,
    `ScopeSanityArchitectureTest`. Revisit which module owns ScopeSanity once the scopes are split.
- D-08: The shared helpers `ArchitectureScopes`, `KotlinCodeView` and `SuppressAnnotation` become `testFixtures` of
  `:code-rules` (the project's Java Test Fixtures convention); `:architecture-rules` uses them through
  `architectureTestImplementation(testFixtures(...))`; they are never duplicated. If the catalogue generator in `main`
  needs them as well, give them a home its runtime classpath can reach, and record that choice.
- D-09: Konsist resolves scopes from the repository root, so the split changes ownership and naming, not what is
  checked. Both modules keep every current rule green, and the scope constants (`TOOLING_ROOT` etc.) follow the new paths.
- D-10: The frontend stays out: Steiger checks its FSD architecture, and Konsist does not read TypeScript.
- D-11 (2026-12-05): `tooling/doctor` stays in its directory, a developer environment check and a tool around the
  product, and is renamed `:doctor`, mapped with `projectDir`.
- D-12: Delete the `tooling/convention-sample/` residue.
- D-13: Two quick tasks: this one changes the ADR text only; the move (settings, build scripts, sources, CI filters,
  REUSE, docs, `settings.gradle.kts` with the `governance-approved` label) is the next quick task. The todo stays in
  `pending/` until the move is done.

## Planner discretion (recorded here, flagged to the orchestrator)

- DISC-1 (the conditional of D-08 resolved by fact, kept by the author on 2026-12-05): the generator does need a
  helper. `RejectionCatalogue.kt` and `RuleCatalogue.kt` in `tooling/architecture/src/main/.../catalogue/` call
  `ArchitectureScopes.contracts()`, `backend()`, `sourceSetOf(...)`, `repositoryRoot` and `PRODUCTION_SOURCE_SET`, and
  `generateCatalogues` runs on `sourceSets.main.get().runtimeClasspath`. Chosen home: the same test fixtures, reached
  from `main` through `implementation(testFixtures(project(":code-rules")))` in `:architecture-rules`. It is the only
  choice that keeps D-08's single home and its no-duplication rule; Gradle lets any configuration consume a project's
  test fixtures. Rejected: the helpers in `main` of `:code-rules` (contradicts D-08's test fixtures), or
  `ArchitectureScopes` in `main` of `:architecture-rules` (the tooling module would depend on a backend module, and the
  hygiene rules need the scopes too).
- DISC-2: unit tests follow the code they test: `KotlinCodeViewTest` and `SuppressAnnotationTest` go with the helpers to
  `:code-rules`; `MarkdownTableTest` and `RequirementsTest` go with the generator to `:architecture-rules`.
  21 = 17 `architectureTest` classes + these 4.
- DISC-3: amendment form follows the house convention seen in ADR-0003, ADR-0010, ADR-0013 and ADR-0018: a paragraph
  that opens `Amendment of <date> (...)` at the end of Decision Outcome, in-place corrections marked
  `(amendment of <date>)`, a More Information bullet `The amendment of <date> (..., recorded by quick task <id>)`, and the
  front matter `date` set to the amendment day (the template: an update note and a new date go together).
- Note for the move task, not for this ADR: `ArchitectureScopes` also holds tables that only the backend rules read
  (`CONTRACTS_ROOT`, `SLICE_PACKAGE`, `DIAGNOSTICS_PACKAGE`, `allowedAxonPackages`, `CROSS_CUTTING_PACKAGES`,
  `contractsModules`); as test fixtures of `:code-rules` they would sit in a tooling module unless the scopes are split
  (the same split D-07 names for ScopeSanity). Carry this note into the SUMMARY.

## Planning-time observations (2026-12-05, live, read-only)

- Branch `gsd/phase-4-tooling-regrouping` at 93bdc63 (= main). ADR-0009 blob at 93bdc63:
  0404e18f028a18eeddb0101fe182640065b5963a, last changed in d1cfa67.
- `scripts/adr/shape-check.sh docs/adr/0009-repository-layout-and-project-naming.md` at 93bdc63 prints
  `shape: FAIL (4)`: opens-context, one-subsection, rest-under-in-this-project and two-to-four-paragraphs fail because
  the ADR has no `### Coming from aggregates` subsection, which the template leaves out for tooling and infrastructure
  decisions; reads-on-its-own and no-aggregates-option pass. The reader test (`scripts/adr/reader-test.sh`) applies only
  to that subsection, so it does not apply here.
- Vale on ADR-0009 at 93bdc63: 0 errors, 0 warnings, 0 suggestions. Prettier runs with `proseWrap: preserve`, so line
  breaks are the writer's; the house style of recent amendments keeps lines at 120 characters or fewer (older lines of
  ADR-0009 reach 125; leave them).
- `docs/adr/**` is not governed (`governance/governed-paths.txt`, comment at line 67); this task needs no label.
- `git ls-files 'tooling/architecture/src/architectureTest/*.kt'` lists 17 classes, exactly the 10 + 1 of D-07's
  `:architecture-rules` list and the 6 of its `:code-rules` list. `tooling/architecture/src/test` holds
  `KotlinCodeViewTest`, `SuppressAnnotationTest`, `catalogue/MarkdownTableTest`, `catalogue/RequirementsTest`. The three
  helpers live in `src/main` today.
- `git ls-files tooling/convention-sample` prints nothing; the directory holds only `build/`, ignored by the `build/`
  rule at `.gitignore:29`, and is not in `settings.gradle.kts`.
- `tooling/` has no build script, so Gradle synthesizes `:tooling` as an empty project for the three nested paths.
- Gradle best practice (page for Gradle 9.9.3, read by the planner and the orchestrator):
  https://docs.gradle.org/current/userguide/best_practices_structuring_builds.html#avoid_empty_projects. It says that
  Gradle creates empty projects for each element in every hierarchical path; that unused projects, even if empty, can
  surprise maintainers, clutter reports and make the build harder to understand; that "you can provide a flat name when
  including the project and explicitly set the Project.projectDir property"; "Always use an identical logical project
  name and physical project location to avoid confusion"; "the pathless project name should clearly indicate where the
  project is located"; and that builds with only a few projects should keep the structure flat. No sentence requires
  the flat name to equal the directory name.
- Precision point: most flat names equal their directory name (`platform`, `serialization-jackson`, `command-service`,
  and after the move `test-support`, `architecture-rules`, `doctor`, `code-rules`). The contracts join the last two
  segments (`:contracts-kernel` for `backend/contracts/kernel`): the name still says where the project lives, as the
  practice asks, but it is not identical to the directory name. The ADR must not claim more.
- Secondary source only (verify before use): Gradle 8.7 deprecated a project directory that does not exist and Gradle
  9.0 refuses to run such a build (line/armeria pull request 5664, which links the Gradle 8.7 upgrade guide).
- Leaf names that surface today: `backend/contracts/kernel/build/libs/` holds `contracts-kernel.jar` and
  `contracts-kernel-test-fixtures.jar` (the archive base name is `project.name`). No `maven-publish` is applied in
  `build-logic/src/main`. The root Kover report is titled with the root project name; `build/reports/kover/summary.md`
  lists scopes, not projects. Per-module Kover report titles, IDE module names and Qodana report names were not
  checked.
- Task-path references: `.planning/config.json` `test_command` names `:command-service:integrationTest`; so do
  `.github/workflows/ci.yml` (2 lines), `docs/quick-start.md`, ADR-0004, ADR-0010, ADR-0018, eleven `docs/upstream`
  records and the verify-touched-modules skill.
- The rename of `:tooling:doctor` (cost for D-05): the doctor runs as `./gradlew doctor` in `scripts/doctor.sh`
  (lines 15, 174, 331, 896, 910), `scripts/test-doctor.sh:315`, the `.github/workflows/ci.yml:504` comment of the doctor
  job, `docs/quick-start.md:25`, `docs/tooling.md:316` and `docs/adr/0011-local-runtime-and-doctor.md:73`. That form
  selects the task named `doctor` (registered in `tooling/doctor/build.gradle.kts:27`) by name in every project, so the
  rename does not change it. The project path itself appears only in `settings.gradle.kts:24` and
  `docs/adr/0011-local-runtime-and-doctor.md:75`; `.planning/config.json` names no tooling project, and no CI step or GSD
  gate command names the path. `tooling/doctor/**` paths (governed paths, `courses.governance.gradle.kts:237`,
  `QodanaProfileCheckFunctionalTest.kt:331`) name the directory, which stays.
- CICD-10 derives image names from `<rootProject.name>-<project.name>` (ADR-0009 Decision Drivers); `project.name` is
  the last path segment, so `:backend:command-service` is also named `command-service`.

## Exact lead-ins (block cel-leads)

Each line below is the exact start of a line in the ADR; the gates match them literally. Counting from the top, they
are L1 to L11: L1 the amendment paragraph (Task 1), L2 the More Information bullet (Task 1), L3 to L9 the regrouping
bullets in this order (Task 2), L10 and L11 the Consequences bullets (Task 2). Each stays on one line, followed by the
rest of its sentence.

```text
Amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, quick task 261205-cel):
- The amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, recorded by quick task 261205-cel)
- **`backend/test-support` (`:test-support`).**
- **`backend/architecture-rules` (`:architecture-rules`).**
- **`tooling/code-rules` (`:code-rules`).**
- **Shared helpers.**
- **What Konsist checks does not change.**
- **The frontend stays out.**
- **`tooling/doctor` (`:doctor`).**
- Good, because every project of the build follows one naming rule
- Bad, because the move also renames `:tooling:doctor`
```

## Out of scope: references the move task updates (do not touch here)

Live search on 2026-12-05 (`git grep` over tracked files, leaving out the historical planning directories quick,
phases, debug, milestones, spikes, research and todos under `.planning/` and the generated `docs/catalogues`), for the
project paths `:tooling:doctor`, `:tooling:architecture`, `:tooling:test-support` and for the directories that move,
`tooling/architecture` and `tooling/test-support`:

- Project paths:
  - `settings.gradle.kts` lines 8-13 (layout comment) and 22-24 (include list); the new `projectDir` lines (governed).
  - `backend/command-service/build.gradle.kts:61` (`integrationTestImplementation(project(":tooling:test-support"))`).
  - `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt:18` (KDoc).
  - `docs/adr/0004-gsd-configuration.md` lines 53, 236, 237.
  - `docs/adr/0009-repository-layout-and-project-naming.md`: the Confirmation line (89 at 93bdc63) and the project
    lists of the Layout and Flat names bullets.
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
- Unchanged by the rename, listed so the move task does not chase them: every `./gradlew doctor` call (see
  Planning-time observations) and every `tooling/doctor` directory path.
- The deletion of `tooling/convention-sample/` (untracked, nothing to commit).

## Planner contributions

- ai-integration (API coverage): this plan integrates no external API; the detector returned `detected:false`.
- assumption-delta: `assumption-delta scan 261205-cel` returned `skipped` (`phase_unresolved`); no checkpoint.
- schema-gate: no ORM schema file in scope; skipped.
- security: `<threat_model>` below, ASVS level 1, block on high.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Correct the ADR-0009 rationale for flat project names end to end (front matter, options, outcome, pros and cons, More Information, gates)</name>
  <files>docs/adr/0009-repository-layout-and-project-naming.md</files>
  <precondition>The worktree descends from 93bdc63 and the plan commit, and `git hash-object docs/adr/0009-repository-layout-and-project-naming.md` prints 0404e18f028a18eeddb0101fe182640065b5963a (observed at planning on 2026-12-05); otherwise stop and report.</precondition>
  <reversibility rating="reversible">One documentation commit on the phase branch; the decision for the backend does not change.</reversibility>
  <read_first>
    - docs/adr/0009-repository-layout-and-project-naming.md (whole file, once)
    - docs/templates/adr.md lines 14-28 (front matter and date rule)
    - docs/adr/0010-test-levels-as-jvm-test-suites.md lines 56-64 and 89-96, and lines 422-437 (house style of in-place
      amendment markers, amendment paragraphs and More Information bullets)
    - this plan's Decisions, Planner discretion, Planning-time observations and cel-leads blocks
  </read_first>
  <action>
Implements D-01, D-02, D-03 and D-04 (DISC-3). Write in the voice of the ADR: plain declarative English, no first
person, one claim per sentence, inline code for project paths, task names, files and class names. Keep every line you
add or change at 120 characters or fewer. Do not change `.vale.ini`, the Vale vocabulary, `_typos.toml` or the Prettier
configuration; fix a lint finding by rewording.

Step A, evidence. Check the precondition. Then read the Gradle 8 upgrade guide section on project directories that do
not exist (WebFetch https://docs.gradle.org/current/userguide/upgrading_version_8.html, the 8.7 deprecation) and write
about Gradle's handling of a missing project directory only what that guide states, including whether it covers an
intermediate project. Quote or paraphrase the best-practice page only as the Planning-time observations record it, or
after reading it again. Check where generic leaf names would surface before naming a place: the jar names are observed;
the Maven publication default artifact id may be named if Gradle's maven-publish documentation states it, as a
consequence for a later publication (no publication exists); a per-module Kover report title may be named only after
running `mise x -- ./gradlew :contracts-kernel:koverHtmlReport --console=plain` and reading the title of
`backend/contracts/kernel/build/reports/kover/html/index.html`; IDE module names and Qodana reports may be named only with
evidence from this checkout. Leave out every place you cannot show and list it with the reason in the SUMMARY.

Step B, front matter. Set `date` to "2026-12-05". Leave `status`, `decision-makers` and the title unchanged. If the
execution day differs from 2026-12-05, use the execution day everywhere this plan says 2026-12-05 and adjust the gates.

Step C, Decision Drivers. Append three drivers, each ending with `(amendment of 2026-12-05)`: every leaf project name is
unique in the build, because the leaf name, not the path, reaches the places shown in Step A (a mirrored tree would give
`kernel`, `commands`, `events`, `queries`); the task paths stay short and stable, because CI
(`.github/workflows/ci.yml`), the GSD gate command (`workflow.test_command` in `.planning/config.json`) and the docs
already reference paths such as `:command-service:integrationTest`; and the build follows Gradle's best practice
"Avoid Unintentionally Creating Empty Projects" (link the observed URL with the `avoid_empty_projects` anchor): a
project in a nested directory gets a flat name and an explicit `projectDir`, so Gradle synthesizes no empty
intermediate project.

Step D, Considered Options. Rewrite the first bullet so it lists four layout options: `backend/` directories with flat
project names mapped by `projectDir` (chosen); fully mirrored nested paths such as `:backend:contracts:kernel` and
`:backend:command-service`; nested paths that do not mirror the tree, such as `:contracts:kernel`; a flat top-level
layout without a `backend/` directory. Leave the other three bullets unchanged.

Step E, the Flat names bullet of Decision Outcome. Keep its first sentence (the project list and the `projectDir`
mapping) and its prototype sentence unchanged. Replace the sentences that follow, up to but not including the last
sentence about the existing tooling projects, which Task 2 replaces, with this narrowed content and end it with
`(amendment of 2026-12-05)`: (1) a nested path that does not mirror the tree, such as `:contracts:kernel`, needs an
intermediate `:contracts` project with no `contracts/` directory at the root, with the Gradle behaviour as Step A found
it; the fully mirrored `:backend:contracts:kernel` has a directory for every segment (`backend/`, `backend/contracts/`),
so this argument does not count against it; (2) Gradle creates a project for every segment of a nested path, an empty
one where the segment has no build script, so a mirrored tree would add empty `:backend` and `:backend:contracts`
projects, which its best practice advises against; (3) image names do not decide between the layouts: CICD-10 derives
them from `project.name`, the last path segment, so `:backend:command-service` would give the same image name as
`:command-service`; this sentence replaces the old Phase 6 image-name sentence of the bullet; (4) the deciding
arguments are the three drivers of Step C, with the places Step A confirmed. Where the text relates names to
directories, follow the precision point of the Planning-time observations: the contracts' flat names join the last two
directory segments and say where the project lives; they are not identical to the directory name.

Step F, Pros and Cons of the Options.
- In the subsection on `backend/` directories with flat project names: replace its first Good bullet with two Good
  bullets for the first two deciding arguments (unique leaf names; short task paths equal to the names CI, the gate
  command and the docs use) and replace its Good bullet about the intermediate project with one saying that Gradle
  synthesizes no empty intermediate project, the layout its best practice recommends. Keep the Bad bullet.
- Directly after it, add the subsection `### Fully mirrored nested project paths` with: Good, because project paths
  mirror the directory tree and no module needs a `projectDir` line; Good, because every path segment has a directory;
  Good, because image names stay the compose service names, since `project.name` is the last segment; Bad, because the
  leaf names are generic (`kernel`, `commands`, `events`, `queries`) and reach the places Step A confirmed; Bad, because
  the task paths grow (`:backend:command-service:integrationTest`) and every path CI, the gate command and the docs
  reference today would change; Bad, because Gradle synthesizes `:backend` and `:backend:contracts` as empty projects,
  which its best practice advises against.
- Rename the old second layout subsection to `### Nested project paths that do not mirror the tree`. Replace its Good
  bullet (it claimed the paths mirror the tree, which is false for `:contracts:kernel`) with: Good, because the contracts
  share one `:contracts` path segment. Replace its Bad bullet with: Bad, because the intermediate `:contracts` project
  has no directory (with the Gradle behaviour as Step A found it); Bad, because the paths mirror neither the tree nor the
  directory names; Bad, because the leaf names are as generic as in the mirrored option. Drop the image-name claim; it
  does not hold.
- Leave the flat top-level layout subsection and every subsection after it unchanged.

Step G, the amendment paragraph. After the bullet on the command service starting as a library and before
`### Consequences`, add a paragraph whose first line begins with lead-in L1 of block cel-leads. It says: the author
confirmed on 2026-11-30 that the flat backend names stay; the earlier rationale compared only against a nested path that
does not mirror the tree, never considered the fully mirrored option, and gave an image-name reason that holds for both
layouts; the deciding arguments are unique leaf names, short task paths that are already referenced, and Gradle's best
practice against empty intermediate projects. Task 2 continues this amendment with the naming rule for every project
and the regrouping of `tooling/`.

Step H, More Information. Add a bullet whose first line begins with lead-in L2 of block cel-leads and says that it
corrects the rationale for the flat names (D-01 unchanged for the backend). In the last bullet, replace the revisit
criterion for the flat names with one that follows from the new rationale, for example when the backend's leaf names
would stay unique under mirrored paths and the referenced task paths change anyway, or when the number of projects makes
a flat list hard to read (Gradle advises a flat structure for builds with only a few projects). Keep the clause on the
test-scope allowance word for word, on one line.

Step I, verify and commit. Run the verify block from the worktree root and fix every failure at its cause (rewording;
`mise x -- ./gradlew spotlessApply --console=plain` when Prettier reports a format change, then rerun the whole block).
Commit only the ADR with the message `docs(adr): correct the ADR-0009 rationale for flat Gradle project names` and the
trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
  </action>
  <verify>
    <automated>bash <<'SH'
set -euo pipefail
F=docs/adr/0009-repository-layout-and-project-naming.md
c() { grep -v '^<!--' "$F" | grep -c -F -- "$1" || true; }
cx() { grep -c -x -F -- "$1" "$F" || true; }
mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --rerun --console=plain
mise x -- vale --no-global --config .vale.ini "$F" | grep -F '0 errors, 0 warnings'
mise x -- typos --isolated --config _typos.toml --force-exclude "$F"
mise x -- editorconfig-checker
mise x -- reuse lint >/dev/null
out=$(scripts/adr/shape-check.sh "$F" || true)
printf '%s\n' "$out" | grep -qx 'shape: FAIL (4)'                  # shape-check failing checks [HEAD=4 EXPECT==4 @93bdc63 GUARD MUTATION: a Considered Option that names aggregates makes it FAIL (5)]
printf '%s\n' "$out" | grep -qx 'PASS reads-on-its-own'
printf '%s\n' "$out" | grep -qx 'PASS no-aggregates-option'
D=$(git diff -U0 93bdc63 -- "$F")
test "$(printf '%s\n' "$D" | grep '^+' | grep -v '^+++' | LC_ALL=en_US.UTF-8 awk 'length > 121' | wc -l | tr -d ' ')" = 0   # added lines over 120 [HEAD=0 EXPECT==0 @93bdc63 GUARD MUTATION: one added line of 121 characters]
N=$(git diff --name-only 93bdc63 -- ':!.planning')
test "$N" = "$F"                                                    # changed files outside .planning [HEAD=0 EXPECT==1]
test "$(c 'date: "2026-12-05"')" = 1                                # [HEAD=0 EXPECT==1]
test "$(c '# ADR-0009: Backend code lives under `backend/` with flat Gradle project names and contracts split by message kind')" = 1   # invariance [HEAD=1 EXPECT==1 @93bdc63 GUARD MUTATION: any edit of the title line]
test "$(awk '/^## Decision Outcome$/{d=1} /^### Consequences$/{d=0} d' "$F" | grep -c -F 'Amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, quick task 261205-cel):' || true)" = 1   # [HEAD=0 EXPECT==1]
test "$(c '- The amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, recorded by quick task 261205-cel)')" = 1   # [HEAD=0 EXPECT==1]
test "$(c '(amendment of 2026-12-05)')" -ge 3                       # [HEAD=0 EXPECT>=3]
test "$(c ':backend:contracts:kernel')" -ge 2                       # [HEAD=0 EXPECT>=2]
test "$(c 'best_practices_structuring_builds.html#avoid_empty_projects')" -ge 1   # [HEAD=0 EXPECT>=1]
test "$(c ':command-service:integrationTest')" -ge 1                # [HEAD=0 EXPECT>=1]
test "$(c 'workflow.test_command')" -ge 1                           # [HEAD=0 EXPECT>=1]
test "$(cx '### Fully mirrored nested project paths')" = 1          # [HEAD=0 EXPECT==1]
test "$(cx '### Nested project paths that do not mirror the tree')" = 1   # [HEAD=0 EXPECT==1]
test "$(cx '### Nested Gradle project paths')" = 0                  # [HEAD=1 EXPECT==0]
test "$(c 'derived from a nested')" = 0                             # [HEAD=1 EXPECT==0]
test "$(c 'so Phase 6 can derive image names')" = 0                 # [HEAD=1 EXPECT==0]
test "$(c 'nested paths without intermediate directories practical')" = 0   # [HEAD=1 EXPECT==0]
test "$(c 'A prototype configured and ran with that')" = 1          # invariance [HEAD=1 EXPECT==1 @93bdc63 GUARD MUTATION: rewriting the prototype sentence of the Flat names bullet]
test "$(c 'ContractsArchitectureTest` in `:tooling:architecture`')" = 1   # invariance, the move task changes it [HEAD=1 EXPECT==1 @93bdc63 GUARD MUTATION: renaming the module in the Confirmation line ahead of the move]
test "$(c 'the test-scope allowance if a contracts module ever needs a test library beyond the one the vector test uses')" = 1   # invariance [HEAD=1 EXPECT==1 @93bdc63 GUARD MUTATION: rewording or re-wrapping the test-scope clause]
echo T1 OK
SH</automated>
  </verify>
  <done>ADR-0009 is dated 2026-12-05; the fully mirrored option is a Considered Option with its own Pros and Cons
  subsection; the intermediate-project and image-name arguments are narrowed; the three deciding arguments stand in
  Decision Drivers, the Flat names bullet, Pros and Cons and the amendment paragraph; the decision for the backend and
  the current-state text are unchanged; every gate of the verify passes and the commit changes only the ADR.</done>
</task>

<task type="auto">
  <name>Task 2: Record the flat-name rule for every project and the regrouping of tooling/ in the ADR-0009 amendment</name>
  <files>docs/adr/0009-repository-layout-and-project-naming.md</files>
  <precondition>Task 1 is committed and its verify passed on that commit.</precondition>
  <reversibility rating="costly">The amendment fixes module names and paths that CI filters, REUSE annotations, governance and the docs will reference after the move; the author settled them on 2026-11-30 and 2026-12-05, the next quick task executes them.</reversibility>
  <read_first>
    - docs/adr/0009-repository-layout-and-project-naming.md after Task 1 (Decision Outcome to the end, once)
    - .planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md lines 37-99
    - tooling/architecture/build.gradle.kts (the generateCatalogues task)
    - this plan's Decisions, Planner discretion, Planning-time observations and cel-leads blocks
  </read_first>
  <action>
Implements D-05, D-06, D-07, D-08, D-09, D-10, D-11, D-12 and D-13 (DISC-1, DISC-2). Same writing rules as Task 1.
Change no file other than the ADR, and none of the text listed under "Out of scope" in this plan. Write the hygiene
module only by its flat name `:code-rules`; the nested name of the 2026-11-30 decision does not appear in the ADR.

Step A, re-check the inventory the author's split rests on. `git ls-files 'tooling/architecture/src/architectureTest/*.kt'`
must list exactly the 17 classes of D-07; `git ls-files tooling/architecture/src/test` must list the four unit tests of
DISC-2; `git grep -n ArchitectureScopes -- tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue`
must show the generator's calls; `git ls-files tooling/convention-sample` must print nothing; and
`git grep -n -F ':tooling:doctor' -- settings.gradle.kts docs .github scripts .planning/config.json` must list only
`settings.gradle.kts:24` and `docs/adr/0011-local-runtime-and-doctor.md:75`. On any mismatch stop and report it; do not
adapt the decisions.

Step B, continue the amendment of Task 1 in Decision Outcome, after its paragraph and before `### Consequences`.
- A paragraph on the naming rule (D-05): on 2026-12-05 the author decided that every Gradle project gets a flat name
  mapped with `projectDir`, that no nested project path remains in the build and that the directories stay where they
  are; this replaces the nested `:tooling:*` names that the decision of 2026-11-30 kept. The deciding argument is
  Gradle's best practice "Avoid Unintentionally Creating Empty Projects": one naming rule for the whole build, and no
  empty intermediate `:tooling` project, which Gradle synthesizes today because `tooling/` has no build script. Quote or
  paraphrase the page only as the Planning-time observations record it, including that the flat name should say where
  the project lives. State the cost as the live references show it: the move also renames `:tooling:doctor` to
  `:doctor`; the project path appears in `settings.gradle.kts` and in ADR-0011, while `./gradlew doctor`, which CI,
  `scripts/doctor.sh` and the docs run, selects the task by name and keeps working; the project paths no longer group
  the tools, which only the `tooling/` directory still does. Write no defence of nested tooling paths.
- A paragraph on why `tooling/` is regrouped: the layout was fixed when only `platform/` and `tooling/` existed (the
  Context), so `tooling/` predates the rule that backend code lives under `backend/` and the rule was never applied back;
  it holds three kinds of module (a developer environment check, a test suite about the backend's structure, a backend
  test library); the move is cheapest now, while `:command-service` is the only consumer of the test library, before the
  query service and the BFF add more (D-06).
- Seven top-level bullets, in this order, each first line beginning with its lead-in L3 to L9 of block cel-leads:
  - L3, the test library: the JVM-backend test library (Testcontainers, `AxonServerEnvironment`, PostgreSQL) moves from
    `tooling/test-support` and is mapped with `projectDir` like `:serialization-jackson`; the name `tooling` hid that it
    serves the JVM backend only, while the frontend will get its own test support (D-06).
  - L4, the backend rules: mapped with `projectDir`. Name every one of its eleven classes of D-07 (the ten DCB rules and
    `CatalogueArchitectureTest`) and the catalogue generator (`catalogue/*` in `main`, the `generateCatalogues` task,
    which reads the backend sources and `.planning/REQUIREMENTS.md` and writes `docs/catalogues/`); give the author's
    name rationale of D-07 in one or two sentences; say that `MarkdownTableTest` and `RequirementsTest` move with the
    generator (DISC-2). Name none of the six hygiene classes in this bullet.
  - L5, the code rules: mapped with `projectDir` (D-05). Name every one of its six classes of D-07, say that these rules
    scan `build-logic`, `scripts/` and `tooling` as well as the backend, that the module owning ScopeSanity is revisited
    once the scopes are split, and that `KotlinCodeViewTest` and `SuppressAnnotationTest` move with the helpers
    (DISC-2). Name none of the eleven classes of the bullet before, nor the generator or its unit tests.
  - L6, the shared helpers: `ArchitectureScopes`, `KotlinCodeView` and `SuppressAnnotation` leave `main` and become
    `testFixtures` of `:code-rules`, following the Java Test Fixtures convention, and are never duplicated;
    `:architecture-rules` reaches them through `architectureTestImplementation(testFixtures(project(":code-rules")))`;
    its generator in `main` calls `ArchitectureScopes` and `generateCatalogues` runs on the `main` runtime classpath, so
    it also declares `implementation(testFixtures(project(":code-rules")))`; the fixtures stay the one home (D-08,
    DISC-1). Keep each of the two dependency notations on one line, in inline code.
  - L7, the checks: Konsist resolves its scopes from the repository root, so the split changes ownership and naming, not
    what is checked; both modules keep every current rule green, and `TOOLING_ROOT` and the other scope constants follow
    the new paths (D-09).
  - L8, the frontend: Steiger checks its FSD architecture, and Konsist does not read TypeScript (D-10).
  - L9, the doctor: it stays in `tooling/doctor`, checks the developer environment, a tool around the product, and is
    mapped with `projectDir` (D-11). After the move `tooling/` holds `doctor` and `code-rules`.
    `tooling/convention-sample/` holds only git-ignored build output of a removed project, is no project in
    `settings.gradle.kts`, and is deleted with the move (D-12).
- A closing paragraph (D-13): the move is a separate change after this amendment; until it lands, the Layout and Flat
  names bullets and the Confirmation name the current projects (`:tooling:test-support`, `:tooling:architecture`,
  `:tooling:doctor`), and the move updates them together with `settings.gradle.kts`, the consumers, CI path filters,
  REUSE annotations and the docs that name the old paths.

Step C, the Flat names bullet. Replace its last sentence (the one about the existing tooling projects) with one sentence
saying that the rule covers every project of the build, the tooling projects included, as the amendment decides,
ending with `(amendment of 2026-12-05)`.

Step D, Consequences. Add two bullets, each ending with `(amendment of 2026-12-05)`: one whose first line begins with
lead-in L10 of block cel-leads (and goes on to say that no empty intermediate project remains and that everything that
builds, tests or checks the backend lives under `backend/`), and one whose first line begins with lead-in L11 (the
rename cost as Step B states it).

Step E, More Information. Extend the amendment bullet of Task 1 so it also says that the amendment widens the flat
names to every project (author decision of 2026-12-05), decides the regrouping of `tooling/`, that the move is the next
change, and the revisit criterion for which module owns ScopeSanity once the scopes are split. Add no revisit criterion
for nested tooling paths.

Step F, verify and commit. Run the verify block from the worktree root and fix every failure at its cause as in Task 1.
Commit only the ADR with the message `docs(adr): name every project flat and regroup tooling/ in ADR-0009` and the
trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. Do not move the source todo; it closes after the move
(D-13).
  </action>
  <verify>
    <automated>bash <<'SH'
set -euo pipefail
F=docs/adr/0009-repository-layout-and-project-naming.md
c() { grep -v '^<!--' "$F" | grep -c -F -- "$1" || true; }
cx() { grep -c -x -F -- "$1" "$F" || true; }
bullet() { awk -v lead="$1" 'index($0, lead) == 1 {s=1; print; next} s && (/^- / || /^$/ || /^#/) {exit} s' "$F"; }
mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --rerun --console=plain
mise x -- vale --no-global --config .vale.ini "$F" | grep -F '0 errors, 0 warnings'
mise x -- typos --isolated --config _typos.toml --force-exclude "$F"
mise x -- editorconfig-checker
mise x -- reuse lint >/dev/null
out=$(scripts/adr/shape-check.sh "$F" || true)
printf '%s\n' "$out" | grep -qx 'shape: FAIL (4)'                  # shape-check failing checks [HEAD=4 EXPECT==4 @93bdc63 GUARD MUTATION: a Considered Option that names aggregates makes it FAIL (5)]
printf '%s\n' "$out" | grep -qx 'PASS reads-on-its-own'
printf '%s\n' "$out" | grep -qx 'PASS no-aggregates-option'
D=$(git diff -U0 93bdc63 -- "$F")
test "$(printf '%s\n' "$D" | grep '^+' | grep -v '^+++' | LC_ALL=en_US.UTF-8 awk 'length > 121' | wc -l | tr -d ' ')" = 0   # added lines over 120 [HEAD=0 EXPECT==0 @93bdc63 GUARD MUTATION: one added line of 121 characters]
N=$(git diff --name-only 93bdc63 -- ':!.planning')
test "$N" = "$F"                                                    # changed files outside .planning [HEAD=0 EXPECT==1]
AR=$(bullet '- **`backend/architecture-rules` (`:architecture-rules`).**')
CR=$(bullet '- **`tooling/code-rules` (`:code-rules`).**')
test -n "$AR" && test -n "$CR"                                      # lines in the two module bullets [HEAD=0 EXPECT>0]
for k in ContractsArchitectureTest CommandContractArchitectureTest MessageArchitectureTest EventsPackageArchitectureTest DiagnosticsIsolationArchitectureTest SliceArchitectureTest IdentifierArchitectureTest GoldenFileArchitectureTest RuleTagArchitectureTest EventModelPageArchitectureTest CatalogueArchitectureTest generateCatalogues MarkdownTableTest RequirementsTest; do
  printf '%s\n' "$AR" | grep -q -F "$k" || { echo "missing in architecture-rules: $k"; exit 1; }
  if printf '%s\n' "$CR" | grep -q -F "$k"; then echo "misplaced in code-rules: $k"; exit 1; fi
done
for k in CompilerSuppressionArchitectureTest BuildLogicDetektSuppressionArchitectureTest SuppressReasonArchitectureTest ContainerImageArchitectureTest TestNamingArchitectureTest ScopeSanityArchitectureTest KotlinCodeViewTest SuppressAnnotationTest; do
  printf '%s\n' "$CR" | grep -q -F "$k" || { echo "missing in code-rules: $k"; exit 1; }
  if printf '%s\n' "$AR" | grep -q -F "$k"; then echo "misplaced in architecture-rules: $k"; exit 1; fi
done
test "$(c '- **`backend/test-support` (`:test-support`).**')" = 1    # [HEAD=0 EXPECT==1]
test "$(c '- **`tooling/doctor` (`:doctor`).**')" = 1               # [HEAD=0 EXPECT==1]
test "$(c '`architectureTestImplementation(testFixtures(project(":code-rules")))`')" -ge 1   # [HEAD=0 EXPECT>=1]
test "$(c '`implementation(testFixtures(project(":code-rules")))`')" -ge 1   # [HEAD=0 EXPECT>=1]
test "$(c ':tooling:code-rules')" = 0                               # superseded nested name [HEAD=0 EXPECT==0 @93bdc63 GUARD MUTATION: writing the 2026-11-30 nested name of the hygiene module]
for k in ArchitectureScopes KotlinCodeView SuppressAnnotation TOOLING_ROOT Steiger '`:code-rules`' '`:doctor`' 'convention-sample' 'backend/test-support' './gradlew doctor'; do
  test "$(c "$k")" -ge 1 || { echo "missing: $k"; exit 1; }       # each token [HEAD=0 EXPECT>=1]
done
test "$(awk '/^### Consequences$/{d=1} /^### Confirmation$/{d=0} d' "$F" | grep -c -F -- '- Good, because every project of the build follows one naming rule' || true)" = 1   # [HEAD=0 EXPECT==1]
test "$(awk '/^### Consequences$/{d=1} /^### Confirmation$/{d=0} d' "$F" | grep -c -F -- '- Bad, because the move also renames `:tooling:doctor`' || true)" = 1   # [HEAD=0 EXPECT==1]
test "$(awk '/^## More Information$/{d=1} d' "$F" | grep -c -F 'ScopeSanity' || true)" -ge 1   # [HEAD=0 EXPECT>=1]
test "$(c 'keep their nested form, because the `tooling/` directory exists')" = 0   # [HEAD=1 EXPECT==0]
test "$(c '(amendment of 2026-12-05)')" -ge 6                       # [HEAD=0 EXPECT>=6]
test "$(c 'date: "2026-12-05"')" = 1                                # [HEAD=0 EXPECT==1]
test "$(awk '/^## Decision Outcome$/{d=1} /^### Consequences$/{d=0} d' "$F" | grep -c -F 'Amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, quick task 261205-cel):' || true)" = 1   # [HEAD=0 EXPECT==1]
test "$(c ':backend:contracts:kernel')" -ge 2                       # [HEAD=0 EXPECT>=2]
test "$(cx '### Fully mirrored nested project paths')" = 1          # [HEAD=0 EXPECT==1]
test "$(cx '### Nested Gradle project paths')" = 0                  # [HEAD=1 EXPECT==0]
test "$(c 'derived from a nested')" = 0                             # [HEAD=1 EXPECT==0]
test "$(c 'so Phase 6 can derive image names')" = 0                 # [HEAD=1 EXPECT==0]
test "$(c 'A prototype configured and ran with that')" = 1          # invariance [HEAD=1 EXPECT==1 @93bdc63 GUARD MUTATION: rewriting the prototype sentence of the Flat names bullet]
test "$(c 'ContractsArchitectureTest` in `:tooling:architecture`')" = 1   # invariance, the move task changes it [HEAD=1 EXPECT==1 @93bdc63 GUARD MUTATION: renaming the module in the Confirmation line ahead of the move]
test "$(c '# ADR-0009: Backend code lives under `backend/` with flat Gradle project names and contracts split by message kind')" = 1   # invariance [HEAD=1 EXPECT==1 @93bdc63 GUARD MUTATION: any edit of the title line]
test -f .planning/todos/pending/2026-11-30-amend-the-adr-0009-rationale-for-flat-gradle-project-names.md   # todo stays pending [HEAD=present EXPECT==present @93bdc63 GUARD MUTATION: moving the todo to completed]
echo T2 OK
SH</automated>
  </verify>
  <done>The amendment records the flat-name rule for every project with Gradle's best practice as its deciding argument
  and the `:tooling:doctor` rename as its cost, stated as the live references show it; every regrouping decision of
  D-06..D-13 with each architectureTest class in the right module bullet, the helper home for the rules and for the
  generator, and the unit tests' new owners; no defence of nested tooling paths; Consequences and More Information carry
  the amendment; all gates pass; the commit changes only the ADR; the source todo stays pending.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| author decision record -> ADR text | The todo (2026-11-30) and the author's answer of 2026-12-05 hold the locked decisions; the ADR is the record the move task implements and readers trust |
| agent -> docs.gradle.org | Read-only fetches of the Gradle upgrade guide and best-practice page; nothing is sent beyond the URL |
| ADR -> public repository | The ADR is pushed with this repository |

## STRIDE Threat Register

ASVS level 1, block on high. Quick-task IDs use the `T-261205-cel-NN` namespace.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261205-cel-01 | Repudiation | The amendment narrows, drops or alters an author decision (D-01..D-13, D-05 and D-11 as replaced on 2026-12-05) | medium | mitigate | Every action step cites its D-ID; the class-placement gate checks all 17 classes and 4 unit tests in the right module bullet; the superseded nested name of the hygiene module is gated to zero; lead-in, token and invariance gates; the SUMMARY maps each D-ID and DISC item to its place in the ADR |
| T-261205-cel-02 | Tampering | Unverified technical claims (Gradle behaviour, where leaf names surface, what the rename of `:tooling:doctor` touches) enter the record | medium | mitigate | Claims only from this checkout, the Gradle documentation or the planning-time observations; the Gradle 9 statement only as the official upgrade guide states it; the rename cost re-checked by `git grep` in Task 2 Step A; places that cannot be shown are left out and listed in the SUMMARY |
| T-261205-cel-03 | Elevation of privilege | The move is started early and governed files (settings.gradle.kts, qodana.yaml, governed-paths.txt, build-logic) change without the governance-approved label | high | mitigate | Files-changed gate: exactly the ADR outside .planning; the Confirmation and title invariance gates; the Out of scope list names every reference the move task owns |
| T-261205-cel-04 | Information disclosure | ADR text pushed publicly | low | mitigate | No personal data (decision-makers stay "repository author"); gitleaks in the pre-commit hook |
| T-261205-cel-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; only tools pinned in mise.toml run through mise x |
</threat_model>

<verification>
- Task 2's verify exits 0 and prints T2 OK on the final commit (it repeats the lint and Gradle gates of Task 1).
- `git diff --name-only 93bdc63 -- ':!.planning'` lists exactly `docs/adr/0009-repository-layout-and-project-naming.md`.
- Qodana does not apply: no Kotlin or Gradle file changes (verify-touched-modules section 3).
</verification>

<success_criteria>
- ADR-0009 states a rationale for flat project names that holds against both nested alternatives, with the deciding
  arguments named and Gradle's best practice cited, and the rule widened to every project of the build by the author's
  decision of 2026-12-05.
- The regrouping of `tooling/` is recorded as the author decided it, with the generator's helper home recorded, so the
  next quick task can execute the move from the ADR and this plan's Out of scope list alone.
- All gates pass on the committed content; only the ADR changes; the source todo stays pending.
</success_criteria>

<output>
Create `.planning/quick/261205-cel-amend-the-adr-0009-rationale-for-flat-gr/261205-cel-SUMMARY.md` when done. Besides
the template sections it holds:
- a Verification list as verify-touched-modules section 7 requires (each command verbatim, its result, the commit);
- a decision coverage table: D-01..D-13 and DISC-1..DISC-3, each with the ADR section where it now stands;
- the places where leaf names surface that Step A of Task 1 could not show and therefore left out, with the reason;
- the Out of scope list of this plan and the note on the backend-only tables in `ArchitectureScopes`, carried forward
  unchanged as input for the move task;
- the note that the source todo stays in `.planning/todos/pending/` until the move task completes.
</output>
