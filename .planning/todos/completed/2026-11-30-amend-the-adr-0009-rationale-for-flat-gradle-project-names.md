---
created: 2026-11-30T08:33:32.531Z
title: Amend the ADR-0009 rationale for flat Gradle project names and regroup tooling
area: docs
severity: minor
files:
  - docs/adr/0009-repository-layout-and-project-naming.md:14
  - docs/adr/0009-repository-layout-and-project-naming.md:51-57
  - docs/adr/0009-repository-layout-and-project-naming.md:97-113
  - settings.gradle.kts
  - backend/command-service/build.gradle.kts:58
  - tooling/test-support/build.gradle.kts
  - tooling/architecture/build.gradle.kts
  - tooling/convention-sample/
completed: 2026-12-05
status: completed
---

## Problem

ADR-0009 keeps the backend Gradle projects flat (`:contracts-kernel`, `:command-service`, ...) and maps each one to its
`backend/...` directory with `projectDir` in `settings.gradle.kts`. The author confirmed the decision on 2026-11-30
(option A: keep it, fix the reasoning), but its rationale in the "Flat names" bullet and the option list is weak:

1. The intermediate-project argument compares against `:contracts:kernel`, a path that does not mirror the tree. The
   fully mirrored option `:backend:contracts:kernel` maps onto the existing directories `backend/` and
   `backend/contracts/`, so it has no intermediate project without a directory. The ADR never considered it.
2. "The flat names equal the compose service names, so image names derive from them" is imprecise: a Gradle
   `project.name` is the last path segment, so `:backend:command-service` is also named `command-service`.
3. The mixed convention (`:tooling:*` nested, backend flat) is acknowledged but not justified.

The deciding arguments are not written down:

- Unique leaf project names. A mirrored tree gives generic names (`kernel`, `events`, `commands`, `queries`) that flow
  into jar names, IDE modules, publication coordinates, and Kover and Qodana reports.
- Short task paths such as `:command-service:integrationTest`. CI, the GSD gate commands
  (`workflow.test_command`) and the docs already reference them.

The `tooling/` group itself is imprecise. ADR-0009 (line 14) says the layout was decided when only `platform/` and
`tooling/` existed, so `tooling` predates the rule that backend code lives under `backend/`. The rule was never applied
back to it, and it now holds three different kinds of module:

| Module | What it is | Fits "tooling"? |
|---|---|---|
| `:tooling:doctor` | Developer environment check | Yes: a tool around the product |
| `:tooling:architecture` | Konsist tests over the backend structure | Debatable: a test suite about the backend |
| `:tooling:test-support` | Shared backend test infrastructure: Testcontainers, `AxonServerContainer`, PostgreSQL. `:command-service` uses it through `integrationTestImplementation` | No: a backend (test) library. Under ADR-0009's own rule it belongs in `backend/test-support` as `:test-support`, like `:serialization-jackson`. The name `tooling` also hides that it is JVM-backend only, while the frontend will get its own test support |

`tooling/convention-sample/` also holds only a `build/` directory. It is residue of a removed project and is not in
`settings.gradle.kts`.

The author wants this regrouping decided together with the rationale fix (2026-11-30). The move is cheapest now, while
`:command-service` is the only consumer, before the query service and the BFF add more.

## Solution

After Phase 03 completes, add a dated amendment to ADR-0009. It changes only the ADR text, not the decision.

- Add the fully mirrored option (`:backend:contracts:kernel`) with its pros and cons.
- Narrow arguments 1 and 2 to what holds, or remove them.
- State the deciding arguments: unique leaf names and short, already-referenced task paths.
- Explain why `:tooling:*` stays nested, or record a decision to align it.

Also, in the same amendment, decide the regrouping of `tooling/`:

- Move `:tooling:test-support` to `backend/test-support`, named `:test-support` and mapped with `projectDir`. Update its
  consumers, CI path filters, REUSE annotations and docs that name the old path.
- Split `:tooling:architecture` into two modules. The author decided this on 2026-11-30 after an inventory of the 21
  test classes and the `main` code:
  - `backend/architecture-rules`, named `:architecture-rules` and mapped with `projectDir` (author's choice of name,
    2026-11-30). The bare name `architecture` reads as a module that holds the architecture itself. `architecture-tests`
    names the mechanism, which the `architectureTest` suite and the `courses.architecture-tests` plugin already show, and
    it would not cover the catalogue generator. `-rules` pairs with `:tooling:code-rules`. It also fits the generator,
    which builds the business-rule and rejection catalogues from the same rules and `RuleTag` tags. It gets the DCB architecture rules of
    the backend (`ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`,
    `EventsPackageArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `SliceArchitectureTest`,
    `IdentifierArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`,
    `EventModelPageArchitectureTest`). It also gets the catalogue generator: `catalogue/*` in `main`, the
    `generateCatalogues` task and `CatalogueArchitectureTest`. The generator reads backend sources and
    `.planning/REQUIREMENTS.md` and writes `docs/catalogues/`.
  - `tooling/code-rules`, named `:tooling:code-rules`. It gets the repository-wide Kotlin hygiene rules, which also scan
    `build-logic`, `scripts/` and `tooling`: `CompilerSuppressionArchitectureTest`,
    `BuildLogicDetektSuppressionArchitectureTest`, `SuppressReasonArchitectureTest`,
    `ContainerImageArchitectureTest`, `TestNamingArchitectureTest` and `ScopeSanityArchitectureTest`. Revisit which
    module owns `ScopeSanity` once the scopes are split.
  - The shared helpers (`ArchitectureScopes`, `KotlinCodeView`, `SuppressAnnotation`) become `testFixtures` of
    `:tooling:code-rules`, following the project's Java Test Fixtures convention. `:architecture-rules` uses them through
    `architectureTestImplementation(testFixtures(...))`; do not duplicate them. If the catalogue generator in `main`
    needs them as well, give them a home its runtime classpath can reach, and record that choice.
  - Konsist resolves scopes from the repository root, so the split changes ownership and naming, not what is checked.
    Both modules must keep every current rule green, and the scope constants (`TOOLING_ROOT` etc.) must follow the new
    paths.
  - The frontend stays out: Steiger checks its FSD architecture, and Konsist does not read TypeScript.
  - References to update: `settings.gradle.kts` (governed), the CI and GSD gate commands that call
    `generateCatalogues` or the suite, `docs/tooling.md:85`, ADR-0009 line 89, ADR-0010 line 49, and the comment in
    `gradle/libs.versions.toml:24`.
- Keep `:tooling:doctor` in `tooling/`.
- Delete the `tooling/convention-sample/` residue.

`settings.gradle.kts` is a governed path, so the PR needs the `governance-approved` label.

Run it as GSD quick tasks: the ADR amendment first, then the move. Both must pass `checkAdrs`, Vale, typos and the
full build.
