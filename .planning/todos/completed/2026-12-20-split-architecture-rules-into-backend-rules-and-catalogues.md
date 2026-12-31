---
created: 2026-12-20T12:00:00.000Z
title: Split :architecture-rules into :backend-rules and :catalogues
area: testing
severity: minor
files:
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt:10-11
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt:9
  - settings.gradle.kts
  - backend/architecture-rules/build.gradle.kts
completed: 2026-12-31
status: completed
---

## Problem

`:architecture-rules` holds the backend's architecture rules (`BackendScopes.kt:10-11`), while `:code-rules` holds the
repository-wide ones, so its name does not state its backend scope; it also holds the generator of
`docs/catalogues/*.md` (`catalogue/GenerateCatalogues.kt:9`), a second purpose its name does not state. This breaks
questions 1 and 4 of ADR-0029. ADR-0029 audit T-98.

## Solution

The author decided on 2026-12-20: split the module into `:backend-rules` (the rules) and `:catalogues` (the generator),
mapped in `settings.gradle.kts` (flat project names, ADR-0009), with the Qodana exclude list, the coverage rules, CI
commands, ADRs, map documents and skills updated.

Depends on "Give each shared piece of the catalogue package one owner". Verification: `./gradlew build`; `./gradlew
:catalogues:generateCatalogues` with no diff; `./gradlew checkQodanaConfiguration`; `scripts/qodana.sh`; `mise x --
scripts/lint.sh`. Size L.

## What the split has to know

Noted in quick task 261229-x4y on 2026-12-30, which gave the shared pieces their owners.

- The modules can depend on each other in one direction only: `:backend-rules` on `:catalogues`, and both on
  `:code-rules`. Two rules read the catalogue package: `EventModelPageArchitectureTest` uses `Requirements.ID_FORMAT`,
  and `RuleTagArchitectureTest` uses `RuleCatalogue.testFunctions`. The catalogue package reads nothing of
  `BackendScopes`.
- What both modules need is in `:code-rules` already: the scopes of the contracts, the test suites of the backend and
  the relative paths in `ArchitectureScopes`, and `isTest` in `TestFunctions.kt`.
- `CatalogueArchitectureTest`, `RequirementsTest` and `MarkdownTableTest` test the catalogue package only.
- `BackendScopes.ARCHITECTURE_RULES_ROOT` puts this module into `supportModules()`. Both new modules must be there, or
  the rule that the command service imports no tooling package misses one of them.
- Only the rules read `BackendScopes` now, so nothing in a `main` source set needs it.
- `.planning/codebase/ARCHITECTURE.md` has a row for `BackendScopes` with the generator and one for
  `ArchitectureScopes`. The second one does not name the contracts scopes, the backend suites and `isTest` yet.

## Outcome

Closed in quick task 261230-tgn on 2026-12-31.

- `:backend-rules` (`backend/backend-rules`) holds the rules with `BackendScopes`. It has only an `architectureTest`
  source set, because nothing but the rules reads `BackendScopes`. `:catalogues` (`backend/catalogues`) holds the
  generator, `CatalogueArchitectureTest`, `RequirementsTest` and `MarkdownTableTest`.
- Every test runs as before, and `./gradlew :catalogues:generateCatalogues` leaves no diff.
- The coverage rules needed no change besides a comment: neither module is product code, so neither is aggregated. The
  CI commands name no module; only the exclude list of the dependency submission did.
- Two lists that this todo does not name had the old module too: `governance/latin-script-allowlist.txt` and the pending
  todos that run the architecture suites.
