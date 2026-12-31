---
status: "accepted"
date: "2026-12-31"
decision-makers: ["repository author"]
---

# ADR-0009: Backend code lives under `backend/` with flat Gradle project names and contracts split by message kind

## Context and Problem Statement

Phase 1 laid the repository out by role and left the backend layout open. Phase 2 creates the first backend modules, so the
layout has to be fixed before the paths spread into CI filters, Renovate, REUSE, IDE run configurations and the
documentation. Decision D-01 amends the Phase 1 decision (D-03) and calls itself costly to reverse, and the cheapest point
to change it is now, because only `platform/` and `tooling/` existed.

Three questions followed:

- Where does backend code live, and how are the directories and Gradle projects named?
- How are the message types (commands, events, queries) packaged, and what do they depend on?
- Where does the Axon wiring proven by the spikes live while no Spring Boot service exists?

## Decision Drivers

- The CQRS boundaries must be visible in the module dependency graph.
- Directory names equal the compose service names and image names, so one name identifies a service everywhere.
- Image names derive from `<rootProject.name>-<project.name>` (CICD-10), so a Gradle project name is also an image name.
- Every leaf project name is unique in the build, because the leaf name, not the path, reaches the jar names of a module
  (`contracts-kernel.jar`) and the default artifact id of a Maven publication; a mirrored tree would give `kernel`,
  `commands`, `events` and `queries` (amendment of 2026-12-05).
- The task paths stay short and stable, because CI (`.github/workflows/ci.yml`), the GSD gate command
  (`workflow.test_command` in `.planning/config.json`) and the docs already reference paths such as
  `:command-service:integrationTest` (amendment of 2026-12-05).
- The build follows Gradle's best practice ["Avoid Unintentionally Creating Empty Projects"][empty-projects]: a
  project in a nested directory gets a flat name and an explicit `projectDir`, so Gradle synthesizes no empty
  intermediate project (amendment of 2026-12-05).

## Considered Options

- `backend/` directories with flat Gradle project names mapped by `projectDir` (chosen), versus fully mirrored nested
  paths such as `:backend:contracts:kernel` and `:backend:command-service`, versus nested paths that do not mirror the
  tree, such as `:contracts:kernel`, versus a flat top-level layout without a `backend/` directory (amendment of
  2026-12-05).
- Contracts split by message kind into four modules (chosen), versus one contracts module with a kernel and packages whose
  boundaries only Konsist enforces, versus modules by domain area (course, student, subscription).
- The Axon wiring in `backend/command-service`, a plain library in Phase 2 (chosen), versus keeping it in the spike directory
  until the Spring Boot command service exists.

## Decision Outcome

Chosen option: "`backend/` directories with flat project names, mapped by `projectDir`", together with four contracts
modules and the wiring in a plain library, because each choice keeps one concern in one
place and makes the dependency graph readable.

- **Layout (D-01).** `backend/contracts/{kernel,commands,events,queries}` and the service directories
  `backend/command-service`, `backend/query-service`, `backend/automation-service` and `backend/bff` carry the names of
  the compose services and images. `platform/`, `build-logic/`, `frontend/`, `docs-site/` and `tooling/` stay at the top
  level. The shared Jackson module is `backend/serialization-jackson`, the JVM-backend test library
  `backend/test-support` (amendment of 2026-12-05), the module of the backend's structure rules
  `backend/backend-rules` and the module of the catalogue generator `backend/catalogues` (update of 2026-12-31).
- **Flat names.** Gradle projects are `:contracts-kernel`, `:contracts-commands`, `:contracts-events`,
  `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:backend-rules`, `:catalogues` and
  `:command-service` under `backend/`, and `:code-rules` and `:doctor` under `tooling/`, each mapped to its directory
  with `project(":x").projectDir = file("...")` in `settings.gradle.kts`. A prototype configured and ran with that
  mapping and no intermediate project. A nested path that does not mirror the tree, such as `:contracts:kernel`, needs
  an intermediate `:contracts` project with no `contracts/` directory at the root; the Gradle 8 upgrade guide says that
  Gradle warns when the directory of an added project does not exist and that Gradle 9.0.0 does not run such a build,
  but it does not say whether this covers an intermediate project, and that case was not exercised here. The fully
  mirrored `:backend:contracts:kernel` has a directory for every segment (`backend/` and `backend/contracts/`), so this
  argument does not count against it. Gradle does create a project for every segment of a nested path, an empty one
  where the segment has no build script, so a mirrored tree would add empty `:backend` and `:backend:contracts`
  projects, which Gradle's best practice advises against. Image names do not decide between the layouts: CICD-10 derives
  them from `project.name`, the last path segment, so `:backend:command-service` would give the same image name as
  `:command-service`. The deciding arguments are the three drivers added on 2026-12-05: unique leaf project names, short
  task paths that CI, the gate command and the docs already reference, and the best practice against empty intermediate
  projects. The flat names say where a project lives, as the best practice asks, but they are not always identical to
  the directory name: the contracts join the last two directory segments (`:contracts-kernel` for
  `backend/contracts/kernel`) (amendment of 2026-12-05). The rule covers every project of the build, the tooling
  projects included, as the amendment below decides (amendment of 2026-12-05).
- **Contracts by message kind (D-02).** The kernel holds the TypeID IDs, the tag registry and the shared `Rejection` and
  result base types. Commands, events and queries are three more modules. The graph shows the CQRS boundaries: the
  query service depends on events and queries, and the BFF on commands and queries but not on events. Which framework a
  contracts module may carry is decided in ADR-0038.
- **The command service starts as a library (D-43).** The `KotlinTagResolver`, the decision-capture decorator, the
  handling-side retry and the permanent Axon Server tests live in `backend/command-service`, a plain Kotlin library in
  Phase 2. Phase 3 turns it into the Spring Boot command service.

Amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, quick task 261205-cel): the author confirmed on
2026-11-30 that the flat backend names stay. The earlier rationale compared them only against a nested path that does
not mirror the tree, never considered the fully mirrored option (`:backend:contracts:kernel`), and gave an image-name
reason that holds for both layouts, so the amendment corrects the rationale and leaves the decision for the backend as
it was. The deciding arguments are unique leaf project names, short task paths that CI, the gate command and the docs
already reference, and Gradle's best practice against empty intermediate projects.

On 2026-12-05 the author decided that every Gradle project gets a flat name mapped with `projectDir`, that no nested
project path remains in the build and that the directories stay where they are. This replaces the nested `:tooling:*`
names that the decision of 2026-11-30 kept. The deciding argument is Gradle's best practice "Avoid Unintentionally
Creating Empty Projects": it gives one naming rule for the whole build and leaves no empty intermediate `:tooling`
project, which Gradle synthesizes today because `tooling/` has no build script. The practice also asks that the pathless
project name clearly indicate where the project is located. The cost is that the move also renames `:tooling:doctor` to
`:doctor`. The project path appears in `settings.gradle.kts` and in ADR-0011, while `./gradlew doctor`, which CI,
`scripts/doctor.sh` and the docs run, selects the task by name and keeps working. The project paths no longer group the
tools; only the `tooling/` directory does.

`tooling/` is regrouped because the layout was fixed when only `platform/` and `tooling/` existed (see the context), so
`tooling/` predates the rule that backend code lives under `backend/`, and the rule was never applied back to it. It
holds three kinds of module: a developer environment check, a test suite about the backend's structure and a backend
test library. The move is cheapest now, while `:command-service` is the only consumer of the test library, before the
query service and the BFF add more.

- **`backend/test-support` (`:test-support`).** The JVM-backend test library (Testcontainers, `AxonServerEnvironment`,
  PostgreSQL) moves from `tooling/test-support` and is mapped with `projectDir`, like `:serialization-jackson`. The name
  `tooling` hid that it serves the JVM backend only, while the frontend gets test support of its own.
- **`backend/backend-rules` (`:backend-rules`).** Mapped with `projectDir`. It gets ten DCB rules,
  `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`,
  `EventsPackageArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `SliceArchitectureTest`,
  `IdentifierArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest` and
  `EventModelPageArchitectureTest`. The name pairs with `:code-rules` and says whose structure the rules check. Bare
  `architecture` reads as a module that holds the architecture itself, while `architecture-tests` names the mechanism,
  which the `architectureTest` suite and the `courses.architecture-tests` plugin already show. It owns the tables that
  only its rules read, in `BackendScopes`: the command-service directory, the slice, diagnostics and cross-cutting
  packages, the contracts modules, the allowed Axon and Jackson packages, the scope of the events, and the scope of the
  support modules. `BackendScopeSanityArchitectureTest` checks that those scopes see their modules. Nothing but the
  rules reads these tables, so the module has no source set besides `architectureTest`.
- **`backend/catalogues` (`:catalogues`).** Mapped with `projectDir`. It holds the catalogue generator in `main`, the
  `generateCatalogues` task, which reads the backend sources and `.planning/REQUIREMENTS.md` and writes
  `docs/catalogues/`, and the tests of the generator: `CatalogueArchitectureTest`, `MarkdownTableTest` and
  `RequirementsTest`. `CatalogueArchitectureTest` also enforces the rules on what the pages list: each rejection code is
  declared once, is lower-case kebab-case, states its rule and is referenced by a test, each tag of a backend test names
  a requirement, and each domain requirement that is marked complete has a tagged test. These rules stand here, because
  they read the same literals and tags as the generator. The module lives under `backend/`, because it reads the sources
  of the backend only. `:backend-rules` depends on it, because its rules check the tests, the tags and the requirement
  IDs that the generator reads; the generator reads nothing of the rules.
- **`tooling/code-rules` (`:code-rules`).** Mapped with `projectDir`. It gets the repository-wide Kotlin hygiene rules,
  `CompilerSuppressionArchitectureTest`, `BuildLogicDetektSuppressionArchitectureTest`,
  `SuppressReasonArchitectureTest`, `ContainerImageArchitectureTest`, `TestNamingArchitectureTest` and
  `ScopeSanityArchitectureTest`. These rules scan `build-logic`, `scripts/` and `tooling` as well as the backend. The
  scope sanity test is split with the scopes: `ScopeSanityArchitectureTest` checks the scopes of `ArchitectureScopes`,
  and `BackendScopeSanityArchitectureTest` in `:backend-rules` checks those of `BackendScopes`.
  `KotlinCodeViewTest` and `SuppressAnnotationTest` move with the helpers.
- **Shared helpers.** `ArchitectureScopes`, `KotlinCodeView` and `SuppressAnnotation` move to the `main` source set of
  `:code-rules` and are never duplicated. They are a small library for reading Kotlin sources that the rules of
  all three modules and the catalogue generator use, not test helpers. Java Test Fixtures serve test helpers that
  several test suites share, and production code must not depend on them, while the generator in `main` calls
  `ArchitectureScopes`. `:catalogues` therefore declares `compileOnly(project(":code-rules"))` and
  `runtimeOnly(project(":code-rules"))` for the generator, which keeps the module off the compile classpath of its unit
  tests that do not name it (D-21). It and `:backend-rules` declare
  `architectureTestImplementation(project(":code-rules"))` for their `architectureTest` suites, because a registered
  test suite sees only the `api` dependencies of `main`. `ArchitectureScopes` holds the repository-wide
  scopes and tables, and those that the generator shares with the rules: the directory and the scopes of the contracts,
  and the test suites of the backend. `TestFunctions.kt` says which functions are tests. What only the backend rules
  read lives in `BackendScopes` of `:backend-rules`. The helpers use the package
  `io.github.aanbrn.courses.coderules`.
- **What Konsist checks does not change.** Konsist resolves its scopes from the repository root, so the split changes
  ownership and naming, not what is checked. All three modules keep every current rule green, and `TOOLING_ROOT` and the
  other scope constants follow the new paths. The rule that keeps tooling packages out of the command service reads
  `tooling/`, `backend/test-support`, `backend/catalogues` and `backend/backend-rules`, so it keeps every package it
  covered. The detekt rule catalogue jar is a dependency of `:code-rules` only.
- **The frontend stays out.** `Steiger` checks its FSD architecture, and Konsist does not read TypeScript.
- **`tooling/doctor` (`:doctor`).** It stays in `tooling/doctor`: it checks the developer environment and is a tool
  around the product. It is mapped with `projectDir`. After the move `tooling/` holds `doctor` and `code-rules`.
  `tooling/convention-sample/` holds only git-ignored build output of a removed project, is no project in
  `settings.gradle.kts`, and is deleted with the move.

The move landed in quick task 261205-dbi, in the same pull request as this amendment: `settings.gradle.kts` lists only
flat names, and the consumers, the Qodana exclude list, the tests of the CI filter and of the governance check, the
documentation and the Confirmation below name the new modules. No CI path filter and no REUSE annotation named the old
paths.

### Consequences

- Good, because a service and its directory, compose service and image carry one name, and a reader finds a module
  by the name in the build output.
- Good, because the dependency graph is the CQRS picture, and a wrong dependency is visible in one `build.gradle.kts`.
- Bad, because the flat names mean that the directory tree and the project paths differ, and every new module needs its
  `projectDir` line.
- Bad, because the paths are referenced from CI filters, Renovate, REUSE and IDE run configurations, so a later move is
  expensive.
- Good, because every project of the build follows one naming rule, no empty intermediate project remains, and the
  backend's build, tests and structure rules live under `backend/`, while `tooling/` keeps the repository-wide tools
  (amendment of 2026-12-05).
- Bad, because the move also renames `:tooling:doctor` to `:doctor`: the project path appears in `settings.gradle.kts`
  and in ADR-0011, and `./gradlew doctor` keeps working because it selects the task by name (amendment of 2026-12-05).

### Confirmation

- `ContractsArchitectureTest` in `:backend-rules` checks that exactly the four contracts modules have a build script.
  `check` runs it with every other suite.
- `MessageArchitectureTest` checks that a production message lives in the contracts module of its kind.
- The layout comment in `settings.gradle.kts` states the mapping, and a new module that breaks it fails review.

## Pros and Cons of the Options

### `backend/` directories with flat project names

- Good, because directory, project, compose service and image names agree.
- Good, because every leaf project name is unique, so a name such as `contracts-kernel` identifies one module in the jar
  names and in a later publication (amendment of 2026-12-05).
- Good, because the task paths are short and equal the ones that CI, the gate command and the docs use, such as
  `:command-service:integrationTest` (amendment of 2026-12-05).
- Good, because Gradle synthesizes no empty intermediate project, which is the layout its best practice recommends
  (amendment of 2026-12-05).
- Bad, because directories and project paths differ, and each module needs a `projectDir` line.

### Fully mirrored nested project paths

- Good, because project paths such as `:backend:contracts:kernel` mirror the directory tree, and no module needs a
  `projectDir` line (amendment of 2026-12-05).
- Good, because every path segment has a directory (amendment of 2026-12-05).
- Good, because image names stay the compose service names: `project.name` is the last segment, so
  `:backend:command-service` is named `command-service` (amendment of 2026-12-05).
- Bad, because the leaf names are generic (`kernel`, `commands`, `events`, `queries`) and reach the jar names and the
  default artifact id of a publication (amendment of 2026-12-05).
- Bad, because the task paths grow (`:backend:command-service:integrationTest`), and every path that CI, the gate
  command and the docs reference today would change (amendment of 2026-12-05).
- Bad, because Gradle synthesizes `:backend` and `:backend:contracts` as empty projects, which its best practice advises
  against (amendment of 2026-12-05).

### Nested project paths that do not mirror the tree

- Good, because the contracts share one `:contracts` path segment (amendment of 2026-12-05).
- Bad, because the intermediate `:contracts` project has no directory, and the Gradle 8 upgrade guide says that Gradle
  9.0.0 does not run a build with a missing project directory, without saying whether an intermediate project counts
  (amendment of 2026-12-05).
- Bad, because the paths mirror neither the tree nor the directory names (amendment of 2026-12-05).
- Bad, because the leaf names are as generic as in the mirrored option (amendment of 2026-12-05).

### A flat top-level layout

- Good, because it is the shallowest tree.
- Bad, because contracts, services and libraries would sit in one list next to `platform/`, `build-logic/` and `tooling/`,
  and the grouping of the contracts would not show. The author's refinement, contracts grouped and services flat, removed
  the objection against `backend/` that a deeper tree costs depth.

### Contracts split by message kind

- Good, because the CQRS boundaries are visible in the dependency graph, with no rule needed to keep them.
- Bad, because four modules need four build scripts.

### One contracts module with a kernel

- Good, because it is the least build configuration.
- Bad, because every consumer would depend on every message kind, so the boundaries would rest on Konsist alone.

### Contracts by domain area

- Bad, because DCB decisions span entities, so a course or student module would cut across the decisions it serves.

### The wiring in `backend/command-service`

- Good, because the permanent safeguards (the conflict test, the round trip and the decision-capture test) need a real module
  that `check` runs.
- Bad, because a module exists before the service it becomes. Keeping the wiring in the spike directory would leave the
  safeguards outside the build.

## More Information

- Decisions: D-01 (amends Phase 1 D-03), D-02, D-43.
- The amendment of 2026-12-05 (author decisions of 2026-11-30 and 2026-12-05, recorded by quick task 261205-cel)
  corrects the rationale for the flat names; the decision for the backend (D-01) is unchanged. It also widens the
  flat names to every project (author decision of 2026-12-05) and decides the regrouping of `tooling/`; the move
  followed in quick task 261205-dbi. The scopes and the scope sanity test were split with the move.
- Revisit the flat names when the backend's leaf names would stay unique under mirrored paths and the referenced task
  paths change anyway, or when the number of projects makes a flat list hard to read (Gradle advises a flat structure
  for builds with only a few projects).
- Update of 2026-12-16 (quick task 261216-doc): the framework policy of the contracts (D-04, D-44), with its
  test-scope allowance, the import and configuration scope of `ContractsArchitectureTest` and the author's acceptance of
  2026-11-23, moved to ADR-0038, which supersedes that part of this record, so that each ADR has one reason to change
  (ADR-0029). No decision changed.
- Update of 2026-12-30 (quick task 261229-x4y): the rule on who owns a table changed. Until then each module owned the
  tables its rules check. Now `BackendScopes` owns only what nothing but the backend rules reads, and
  `ArchitectureScopes` also owns what the catalogue generator reads with them: the directory and the scopes of the
  contracts, and the test suites of the backend. So the generator does not read a table of the rules (ADR-0029). The
  modules, their names and their rules did not change; only the sanity test of the contracts scope moved with the scope.
- Update of 2026-12-30 (quick task 261230-ctg): the sentence on Java Test Fixtures follows the wording of ADR-0058, which
  now holds their rule. No decision changed.
- Update of 2026-12-31 (quick task 261230-tgn, author decision of 2026-12-20): `:architecture-rules`, which the
  amendment of 2026-12-05 made one module, is split into `:backend-rules` and `:catalogues`, because it had two reasons
  to change: the rules about the structure of the backend, and the pages of `docs/catalogues/` (ADR-0029, question 1).
  Its name also fitted `:code-rules`, whose rules are architecture tests too. The rules check what they checked before,
  and texts that record an earlier date keep the old name.

[empty-projects]: https://docs.gradle.org/current/userguide/best_practices_structuring_builds.html#avoid_empty_projects
