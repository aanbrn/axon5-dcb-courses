---
phase: quick-261230-tgn
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/CLAUDE.md
  - .claude/skills/verify-before-commit/SKILL.md
  - .github/workflows/dependency-submission.yml
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STACK.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/TESTING.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md
  - .planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md
  - .planning/todos/pending/2026-12-20-make-fulljitterretrypolicy-the-one-owner-of-the-back-off-val.md
  - .planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md
  - .planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md
  - .planning/todos/pending/2026-12-20-rename-retry-conflictretry-kt-after-its-main-declaration.md
  - backend/backend-rules/build.gradle.kts
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopeSanityArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/CommandContractArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/DiagnosticsIsolationArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/EventModelPageArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/EventTagValueArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/EventsPackageArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/GoldenFileArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/IdentifierArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/MessageArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/RuleTagArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/RuntimeClasspathArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/AliasProbes.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/IdentifierFactoryProbes.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/JugProbes.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/QualifiedProbes.kt
  - backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/identifierprobes/UuidFactoryProbes.kt
  - backend/catalogues/build.gradle.kts
  - backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt
  - backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt
  - backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/MarkdownTable.kt
  - backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/PageOrigin.kt
  - backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/RejectionCatalogue.kt
  - backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/Requirements.kt
  - backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/RuleCatalogue.kt
  - backend/catalogues/src/test/kotlin/io/github/aanbrn/courses/catalogues/MarkdownTableTest.kt
  - backend/catalogues/src/test/kotlin/io/github/aanbrn/courses/catalogues/RequirementsTest.kt
  - build.gradle.kts
  - docs/adr/0009-repository-layout-and-project-naming.md
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - docs/adr/0026-one-narrow-decision-model-per-slice.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
  - docs/agent-skills-survey.md
  - docs/tooling.md
  - docs/upstream/0037-axoniq-testcontainer-compile-scope.md
  - governance/governed-paths.txt
  - governance/latin-script-allowlist.txt
  - gradle/libs.versions.toml
  - qodana.yaml
  - settings.gradle.kts
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
files_deleted:
  - .planning/todos/pending/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md
  - backend/architecture-rules/build.gradle.kts
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BackendScopeSanityArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CommandContractArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/DiagnosticsIsolationArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventsPackageArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/AliasProbes.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/IdentifierFactoryProbes.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/JugProbes.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/QualifiedProbes.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/UuidFactoryProbes.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/MarkdownTable.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/PageOrigin.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
  - backend/architecture-rules/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/MarkdownTableTest.kt
  - backend/architecture-rules/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/RequirementsTest.kt
autonomous: true
requirements: [TEST-11, TEST-15]

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The build has :backend-rules and :catalogues and no :architecture-rules, and ./gradlew build passes"
    - "The 198 tests that ran in :architecture-rules and :code-rules before still run and pass: 79 in :backend-rules, 34 in :catalogues and 85 in :code-rules, each class with the count it had"
    - "The rules find what they found before: the build fails on a violation of a backend rule in :backend-rules and on a stale catalogue page in :catalogues"
    - "./gradlew :catalogues:generateCatalogues writes the committed pages of docs/catalogues without a diff"
    - "The command service can import a package of neither new module without a failing build"
    - "A forgotten entry for one of the two modules fails the build in the Qodana exclude list and in the list of the production classes"
    - "Neither module is in the submitted dependency graph or in the aggregated coverage, as before"
    - "Every live text names the module that owns the thing now, and the texts that record an earlier date keep the old name"
  artifacts:
    - path: "backend/backend-rules/build.gradle.kts"
      provides: "The module of the backend rules: the compiled classes and the shipped classpath that its suite reads, and the one dependency on :catalogues"
      contains: "architectureTestImplementation(project(\":catalogues\"))"
    - path: "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt"
      provides: "The scopes and tables that only the backend rules read, with both new modules among the support modules"
      contains: "CATALOGUES_ROOT, BACKEND_RULES_ROOT"
    - path: "backend/catalogues/build.gradle.kts"
      provides: "The module of the generator and its task generateCatalogues"
      contains: "io.github.aanbrn.courses.catalogues.GenerateCataloguesKt"
    - path: "backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt"
      provides: "The checks of the generated pages and of what they are generated from"
      contains: "package io.github.aanbrn.courses.catalogues"
    - path: "docs/adr/0009-repository-layout-and-project-naming.md"
      provides: "The decision on both modules, their names, directories and the direction of the dependency"
      contains: "quick task 261230-tgn"
    - path: ".planning/todos/completed/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md"
      provides: "The closed todo"
      contains: "status: completed"
  key_links:
    - from: "settings.gradle.kts"
      to: "backend/catalogues/build.gradle.kts"
      via: "include and projectDir of :catalogues"
      pattern: "project\\(\":catalogues\"\\)\\.projectDir"
    - from: "backend/backend-rules/build.gradle.kts"
      to: "backend/catalogues/build.gradle.kts"
      via: "architectureTestImplementation, the one direction between the two modules"
      pattern: "architectureTestImplementation\\(project\\(\":catalogues\"\\)\\)"
    - from: "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/RuleTagArchitectureTest.kt"
      to: "backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/RuleCatalogue.kt"
      via: "RuleCatalogue.testFunctions, so the rule on tags and the page read the same tests"
      pattern: "import io\\.github\\.aanbrn\\.courses\\.catalogues\\.RuleCatalogue"
    - from: "qodana.yaml"
      to: "settings.gradle.kts"
      via: "checkQodanaConfiguration, which demands one exclude entry per project"
      pattern: "backend/catalogues/build"
---
<objective>
`:architecture-rules` has two purposes. It holds the rules about the structure of the backend, and it holds the
generator of `docs/catalogues/*.md`. Split it into `:backend-rules` and `:catalogues`, move every rule and
test to the module it belongs to without changing what it checks, and let every live text name the new owner.

Purpose: each module has one reason to change, and its name says what it holds (ADR-0029, questions 1 and 4).
Output: two modules under `backend/`, the lists that name modules, the records and pages, the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md
@backend/architecture-rules/build.gradle.kts
@settings.gradle.kts
@docs/adr/0009-repository-layout-and-project-naming.md
@.claude/skills/verify-before-commit/SKILL.md

Every path is relative to the root of the checkout, and every command runs from there.

## What was measured

Measured on 2026-12-30 at cd8db2e4 in scratch clones, with exactly the texts of this plan.

| Question | Answer |
|---|---|
| Who reads the generator among the rules? | Two of fourteen test classes. `EventModelPageArchitectureTest` uses `Requirements.ID_FORMAT`, and `RuleTagArchitectureTest` uses `RuleCatalogue.testFunctions` and `TestFunction`. The generator reads nothing of the rules, so there is no ring |
| Who reads `BackendScopes`? | Only the rules. Nothing in a `main` source set does |
| Do all tests still run? | Yes: 26 classes and 198 tests before and after, no failure, no skip. The names of the tests are the same except one that listed the support modules. The block `tests` holds the counts |
| Do the rules still find violations? | Yes. With violations planted in the product, the same 36 rules fail before and after, with the same findings. The only difference is the package name of the generator in the finding that the command service imports it |
| Does the generator write the same pages? | Yes, `docs/catalogues` has no diff. The pages name neither the module nor a path of it |
| Does the build pass? | `./gradlew build` passes after Task 1 alone and after Task 3. So do all 20 lint steps after Task 1 except `claude-md`, which needs a GSD installation that a clone does not have, and every step that reads a file of Tasks 2 and 3 after Task 3 |
| What does `./gradlew architectureTest` run? | Exactly the three suites `:backend-rules`, `:catalogues` and `:code-rules` |

Qodana did not run. Task 3 runs it once.

## Where each thing goes

| What | Module and source set |
|---|---|
| `GenerateCatalogues.kt`, `MarkdownTable.kt`, `PageOrigin.kt`, `RejectionCatalogue.kt`, `Requirements.kt`, `RuleCatalogue.kt`, the task `generateCatalogues` | `:catalogues`, `main` |
| `MarkdownTableTest`, `RequirementsTest` | `:catalogues`, `test` |
| `CatalogueArchitectureTest`: the tests of the generated pages, and the rules on what the pages list (rejection codes, the requirements that tags name, completed domain requirements), which read the same literals and tags as the generator | `:catalogues`, `architectureTest` |
| `BackendScopes.kt`, the thirteen other rule classes, `identifierprobes/` | `:backend-rules`, `architectureTest`, its only source set |

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| `:backend-rules` depends on `:catalogues`, with one `architectureTestImplementation` line | The two rules check the tests, tags and IDs that the catalogue reads, so they have to read them with the same code | Without the edge the modules would be independent. That needs `ID_FORMAT` and about 110 lines of `RuleCatalogue` in `:code-rules`, which would then own the form of a requirement ID and the reading of tags for one page. Moving `RuleTagArchitectureTest` to `:catalogues` closes a ring, because it reads `BackendScopes` |
| `:backend-rules` has only `src/architectureTest`, and `BackendScopes` moves there | Nothing outside the suite reads it. A `main` source set would exist for one file and be on no other classpath. So `BackendScopes` leaves the source sets that the identifier rules read, which are the `main` ones | `:code-rules` keeps its scopes in `main`. There the generator and two other suites read them |
| Directories `backend/backend-rules` and `backend/catalogues` | ADR-0009 names a flat project like its directory, and the generator reads backend sources only | `backend/rules` would not say "backend" twice. ADR-0009 joins the segments only for the contracts, whose directory groups four modules, and one name finds the module in every list |
| Packages `backendrules` and `catalogues` | The package follows the module, as `coderules` and `testsupport` do | Keeping `architecture` would make the diff smaller. It would leave the old name in every file, and both modules would share a package |
| The texts say `./gradlew architectureTest` for the suites | It runs every module that has the suite, so no text lists the modules | A list of task paths shows what runs. The skill, the map and four todos had such a copy, and each would have to change with the next module |

## What each list does when a module is forgotten

| List | What fails | Tried |
|---|---|---|
| `qodana.yaml`, exclude `All` | `checkQodanaConfiguration` names the missing and the superfluous entry | yes |
| `backendProductionClasses` in the build script of `:backend-rules` | `IdentifierArchitectureTest` names the module, because it has Kotlin sources in `main` | yes, without `:catalogues` |
| `BackendScopes.supportModules()` | `BackendScopeSanityArchitectureTest`, for the modules it names, both new ones among them. A later support module that is added to neither the scope nor the test fails nothing, as today | yes, without `CATALOGUES_ROOT` |
| `governance/latin-script-allowlist.txt` | The lint step `latin-script`, for the stale path and for the letters under the new one | yes |
| Scopes of `:code-rules`, `ScopeSanityArchitectureTest`, `RuleTagArchitectureTest`, the inputs of `courses.architecture-tests` | Nothing to forget: they go by the directories `backend` and `tooling` | yes, by the planted violations |
| Root `build.gradle.kts`, aggregated coverage | Nothing. Both modules stay out on purpose, as the old one did, so only the comment changes | the report names no package of theirs |
| `dependency-submission.yml`, exclude list | Nothing. ADR-0045 accepts that: a forgotten tooling module only adds alerts. Matched against the projects of the build, the new list submits the same seven projects as before | yes |

No list gets a new check. For the two modules of this plan every list that matters fails already, and the two that do
not fail are left open by decision. The gap of `supportModules()` for a later module stays as it is: production code
can import such a module only after a project dependency in the build script of the service, which the review sees.

## What the todo says, and what is true today

- It asks to update the coverage rules. None names the module. Only a comment of the root build script does.
- It asks to update the CI commands, and the work plan expects a change of `ci.yml`. No command of CI names the
  module. The only workflow that does is `dependency-submission.yml`, in its exclude list.
- It misses `governance/latin-script-allowlist.txt`, the comments of `governance/governed-paths.txt` and
  `gradle/libs.versions.toml`, the removal check of UP-0037 and five pending todos that run the architecture suites.
- The section "What the split has to know" holds. The row of `ArchitectureScopes` in the map gets the contracts
  scopes, the test suites of the backend and `isTest`, as its last bullet asks.

These keep the old name, because each records a date: the measurement of 2026-12-19 in ADR-0029, the alpha.7 commit in
ADR-0035 ("both architecture suites"), the observation of UP-0035, the trial record in `docs/agent-skills-survey.md`,
both notes of 2026-12-20, completed todos, quick task records, resolved debug sessions and phase plans.

## Outside the repository

Nothing depends on the old name. The required checks of the ruleset are `ci-success` and `governance-success`. The
SBOM of the dependency graph has no package of that name, because the submission left the module out. No label and no
open issue or pull request names it.

## Governed files

Edited, six files: `.github/workflows/dependency-submission.yml`, `build.gradle.kts`, `governance/governed-paths.txt`,
`governance/latin-script-allowlist.txt`, `qodana.yaml` and `settings.gradle.kts`. Edit them with the Edit tool only,
never with `git apply` or another shell write. Each edit asks the author. When one is declined, stop and report. The
pull request needs the label `governance-approved`.

Moved or deleted: none. Every moved file was matched against `governance/governed-paths.txt` with its old and its new
path. Module build scripts and architecture tests are outside the boundary on purpose (ADR-0041).

## Owners of the rules

| Rule | Owner |
|---|---|
| Which modules exist, their names, directories and why they are split | ADR-0009; `settings.gradle.kts` holds the mapping |
| What a test level is, and that `architectureTest` is one | ADR-0010 |
| Which directories Qodana leaves out | ADR-0018, checked by `checkQodanaConfiguration` |
| Which projects the dependency graph leaves out | ADR-0045 |
| What the backend rules alone read | `BackendScopes`; everything shared is in `ArchitectureScopes` (ADR-0009) |
| The form of a requirement ID, and which tests and tags a page lists | `Requirements` and `RuleCatalogue` of `:catalogues` |
| Which checks run before a commit | the skill `verify-before-commit` |
| How the generated sections of `.claude/CLAUDE.md` are written | ADR-0028 |

## Review questions of ADR-0029

1. One purpose: `:backend-rules` changes with the structure of the backend, `:catalogues` with the pages.
2. One owner: no code is copied, and the two rules read the format and the tests from the generator. The lists of
   modules in the texts give way to a task name.
3. Links: one direction, `:backend-rules` to `:catalogues` to `:code-rules`. `PackageCycleArchitectureTest` finds no
   ring, and the ring between the two packages that ADR-0029 describes when source sets are merged is gone with the
   split.
4. Names: each module, directory and package says the same word.
5. Place: compared were `backend/` and `tooling/` for the generator. ADR-0009 keeps `tooling/` for what serves the
   whole repository, and the generator reads the backend only.

## After the merge, for the orchestrator

- `.planning/STATE.md`: the row of the todo and the row of this quick task.
- The filter of the submission changed, so read the SBOM as the Confirmation of ADR-0045 says, once the workflow ran on
  the merge commit: no `com.lemonappdev` and no `com.tngtech.archunit` package.

## Capability checks at planning time

- security: enforcement is on (ASVS level 1, block on high), so the plan has a threat model.
- api-coverage: the detector ran on this plan and answered `detected: false`. No external API is integrated.
- ai-integration and schema-gate: the change builds no AI system and touches no database schema or ORM file.
- assumption-delta: skipped by the tool (`phase_unresolved`), because a quick task has no phase section.
</context>

<texts>

Each block between its fences is the exact text or the exact patch. Take it out of this plan instead of typing it. With
`plan=.planning/quick/261230-tgn-split-architecture-rules-into-backend-ru/261230-tgn-PLAN.md` this writes the block NAME
into the new directory `${TMPDIR:-/tmp}/261230-tgn`:
`awk -v name=NAME '/^````$/{p=0} p; /^````/ && $2==name{p=1}' "$plan" > "${TMPDIR:-/tmp}/261230-tgn/NAME"`.

### Task 1: the move of 29 files and their packages

````bash move
#!/usr/bin/env bash
# Moves the sources of :architecture-rules to :backend-rules and :catalogues and renames their packages. Run it once,
# from the root of the checkout.
set -euo pipefail
package=kotlin/io/github/aanbrn/courses
old=backend/architecture-rules
rules=backend/backend-rules/src/architectureTest/$package/backendrules
catalogues=backend/catalogues/src

mkdir -p "$rules" "$catalogues"/{main,test,architectureTest}/"$package"/catalogues
mv "$old/build.gradle.kts" backend/backend-rules/
mv "$old/src/architectureTest/$package/architecture/CatalogueArchitectureTest.kt" "$catalogues/architectureTest/$package/catalogues/"
mv "$old/src/main/$package/architecture/catalogue/"*.kt "$catalogues/main/$package/catalogues/"
mv "$old/src/test/$package/architecture/catalogue/"*.kt "$catalogues/test/$package/catalogues/"
mv "$old/src/main/$package/architecture/BackendScopes.kt" "$rules/"
mv "$old/src/architectureTest/$package/architecture/"* "$rules/"

# The test of the catalogues now shares the package of the generator, so its imports of that package go.
find "$catalogues" -name '*.kt' -exec perl -pi -e \
  '$_ = "" if /^import io\.github\.aanbrn\.courses\.architecture\.catalogue\./; s/courses\.architecture(\.catalogue)?\b/courses.catalogues/' {} +
find "$rules" -name '*.kt' -exec perl -pi -e \
  's/courses\.architecture\.catalogue\b/courses.catalogues/; s/courses\.architecture\b/courses.backendrules/; s{backend/architecture-rules}{backend/backend-rules}g' {} +

# Only empty directories and git-ignored build output may be left.
if find "$old/src" -type f | grep .; then
  echo "files are left in $old" >&2
  exit 1
fi
rm -r "$old/src"
rm -rf "$old/build"
rmdir "$old"
````

### Task 1: what the move alone does not settle

````diff code
diff --git a/backend/backend-rules/build.gradle.kts b/backend/backend-rules/build.gradle.kts
index 3aa3adea..6a93f299 100644
--- a/backend/backend-rules/build.gradle.kts
+++ b/backend/backend-rules/build.gradle.kts
@@ -1,6 +1,4 @@
 // SPDX-License-Identifier: MIT
-import io.github.aanbrn.courses.buildlogic.ExcludedDirectories
-
 plugins { id("courses.architecture-tests") }
 
 // A resolvable configuration for the class directories of the backend modules. The dependencies are not transitive and
@@ -19,17 +17,13 @@ val backendProductionClasses: Configuration by configurations.creating {
 }
 
 dependencies {
-    // `BackendScopes` and the catalogue generator in `main` use Konsist.
-    implementation(libs.konsist)
-
-    // The generator in `main` calls `ArchitectureScopes` and `KotlinCodeView`, and `generateCatalogues` runs on the
-    // `main` runtime classpath. `compileOnly` plus `runtimeOnly` instead of `implementation` keeps the module off the
-    // compile classpath of the unit tests, which do not name it (D-21). The rules of the `architectureTest` suite
-    // need their own declaration, because a registered suite sees only the `api` dependencies of `main`.
-    compileOnly(project(":code-rules"))
-    runtimeOnly(project(":code-rules"))
+    // The rules find and read the Kotlin sources through the shared scopes and source views.
     architectureTestImplementation(project(":code-rules"))
 
+    // `RuleTagArchitectureTest` checks the tests and tags that the catalogue of the business rules reads, and
+    // `EventModelPageArchitectureTest` looks for requirement IDs of the form that the catalogue accepts.
+    architectureTestImplementation(project(":catalogues"))
+
     // The identifier rules read compiled classes with ArchUnit (ADR-0025). The probes subclass `IdentifierFactory`, and
     // ArchUnit follows the superclass chain of `DefaultIdentifierFactory` through the classpath.
     architectureTestImplementation(libs.archunit)
@@ -47,20 +41,24 @@ dependencies {
     backendProductionClasses(project(":contracts-queries"))
     backendProductionClasses(project(":serialization-jackson"))
     backendProductionClasses(project(":test-support"))
+    backendProductionClasses(project(":catalogues"))
     backendProductionClasses(project(":command-service"))
 }
 
 // The runtime classpath that ships: the jars of the backend modules listed above and of every library that they bring.
-// `:test-support` ships nowhere. `RuntimeClasspathArchitectureTest` looks for test libraries in these jars. The list is
-// read when the classpath is resolved, so a module that a later block adds is in it too. The name does not end in
-// `RuntimeClasspath`, because `courses.licences` puts every configuration with that ending into the SBOM of the module.
+// `:test-support` and `:catalogues` ship nowhere. `RuntimeClasspathArchitectureTest` looks for test libraries in these
+// jars. The list is read when the classpath is resolved, so a module that a later block adds is in it too. The name
+// does not end in `RuntimeClasspath`, because `courses.licences` puts every configuration with that ending into the
+// SBOM of the module.
 val shippedLibraries: Configuration =
     configurations.create("shippedLibraries") {
         isCanBeConsumed = false
         isCanBeResolved = true
         attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME)) }
         dependencies.addAllLater(
-            provider { backendProductionClasses.dependencies.filter { it.name != "test-support" } },
+            provider {
+                backendProductionClasses.dependencies.filter { it.name !in setOf("test-support", "catalogues") }
+            },
         )
     }
 
@@ -79,42 +77,6 @@ tasks.named<Test>("architectureTest") {
     description =
         "Runs the Konsist rules over the sources of the repository, the ArchUnit identifier rules over the " +
             "compiled backend production classes and the test library rule over the runtime classpath that ships."
-    jvmArgumentProviders.add(
-        ClasspathProperty(
-            "courses.backendProductionClasses",
-            files(backendProductionClasses, sourceSets.main.get().output.classesDirs),
-        ),
-    )
+    jvmArgumentProviders.add(ClasspathProperty("courses.backendProductionClasses", backendProductionClasses))
     jvmArgumentProviders.add(ClasspathProperty("courses.shippedRuntimeClasspath", shippedLibraries))
 }
-
-// The catalogues (D-17, D-34, TEST-15) are Markdown pages that the generator in `main` derives from the Kotlin sources
-// and writes below `docs/catalogues`. The pages are committed, and `CatalogueArchitectureTest` fails `check` when a
-// committed page differs from what the generator produces now, so this task is the fix command and is not a
-// dependency of `check`.
-val cataloguesDirectory: Directory = layout.settingsDirectory.dir("docs/catalogues")
-
-tasks.register<JavaExec>("generateCatalogues") {
-    group = "documentation"
-    description = "Writes the generated catalogue pages below docs/catalogues from the contracts and the tests."
-    classpath = sourceSets.main.get().runtimeClasspath
-    mainClass = "io.github.aanbrn.courses.architecture.catalogue.GenerateCataloguesKt"
-    // Konsist finds the sources by walking up from the working directory to the repository root.
-    workingDir = layout.settingsDirectory.asFile
-    args(cataloguesDirectory.asFile.path)
-    // The generator reads the Kotlin sources of the backend and the requirement list that the business-rule
-    // catalogue needs. The classpath of the generator itself is an input of the task already.
-    inputs
-        .files(
-            fileTree(layout.settingsDirectory) {
-                include("backend/**/src/**/*.kt")
-                exclude(ExcludedDirectories.PATTERNS)
-            },
-            layout.settingsDirectory.file(".planning/REQUIREMENTS.md"),
-        )
-        .withPropertyName("catalogueSources")
-        .withPathSensitivity(PathSensitivity.RELATIVE)
-    outputs.dir(cataloguesDirectory).withPropertyName("catalogues")
-    // INFRA-10: a new task is cacheable, with declared inputs and outputs.
-    outputs.cacheIf { true }
-}
diff --git a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopeSanityArchitectureTest.kt b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopeSanityArchitectureTest.kt
index 3357c5a3..b265ca50 100644
--- a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopeSanityArchitectureTest.kt
+++ b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopeSanityArchitectureTest.kt
@@ -47,10 +47,10 @@ class BackendScopeSanityArchitectureTest {
     }
 
     @Test
-    fun `the support modules scope holds the tooling, test support and architecture rules sources`() {
+    fun `the support modules scope holds the tooling, test support, catalogues and backend rules sources`() {
         val paths = BackendScopes.supportModules().files.map { ArchitectureScopes.relativePath(it.path) }
 
-        listOf("tooling/", "backend/test-support/", "backend/backend-rules/").forEach { prefix ->
+        listOf("tooling/", "backend/test-support/", "backend/catalogues/", "backend/backend-rules/").forEach { prefix ->
             withClue("the support modules scope holds no file below $prefix") {
                 paths.any { it.startsWith(prefix) } shouldBe true
             }
diff --git a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt
index 1b90f3b4..9d7aca9d 100644
--- a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt
+++ b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt
@@ -22,7 +22,10 @@ object BackendScopes {
     const val TEST_SUPPORT_ROOT = "${ArchitectureScopes.BACKEND_ROOT}/test-support"
 
     /** The directory of this module, relative to the repository root. */
-    const val ARCHITECTURE_RULES_ROOT = "${ArchitectureScopes.BACKEND_ROOT}/architecture-rules"
+    const val BACKEND_RULES_ROOT = "${ArchitectureScopes.BACKEND_ROOT}/backend-rules"
+
+    /** The directory of the catalogue generator, relative to the repository root. */
+    const val CATALOGUES_ROOT = "${ArchitectureScopes.BACKEND_ROOT}/catalogues"
 
     /** The package that holds one sub-package per decision slice of the command service (D-26). */
     const val SLICE_PACKAGE = "io.github.aanbrn.courses.command.slice"
@@ -68,12 +71,12 @@ object BackendScopes {
         )
 
     /**
-     * Every source set of the modules around the product: the tooling modules, the backend test library and this rules
-     * module. The command service never imports a package of these modules.
+     * Every source set of the modules around the product: the tooling modules, the backend test library, the catalogue
+     * generator and this rules module. The command service never imports a package of these modules.
      */
     fun supportModules(): KoScope =
         Konsist.scopeFromDirectories(
-            listOf(ArchitectureScopes.TOOLING_ROOT, TEST_SUPPORT_ROOT, ARCHITECTURE_RULES_ROOT),
+            listOf(ArchitectureScopes.TOOLING_ROOT, TEST_SUPPORT_ROOT, CATALOGUES_ROOT, BACKEND_RULES_ROOT),
         )
 
     /** The production sources (`src/main/kotlin`) of the command service. */
diff --git a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt
index a47d68bb..f3d12ec3 100644
--- a/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt
+++ b/backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt
@@ -20,8 +20,8 @@ import org.junit.jupiter.api.Test
  * - A slice holds exactly one decision model, the class annotated `@EventSourced`.
  * - Every command handler injects the decision model of its own slice, and only that: a handler never reaches into the
  *   model of another slice.
- * - The command service imports no tooling package, meaning a package of a module around the product (the tooling
- *   modules and the backend test library), and the contracts import nothing of the command service, so the dependency
+ * - The command service imports no tooling package, meaning a package of a module around the product
+ *   (`BackendScopes.supportModules`), and the contracts import nothing of the command service, so the dependency
  *   between the modules points one way.
  *
  * The rules scan the production sources of the command service, whose scope is non-empty through the slices, the
diff --git a/backend/catalogues/build.gradle.kts b/backend/catalogues/build.gradle.kts
new file mode 100644
index 00000000..10e8abaf
--- /dev/null
+++ b/backend/catalogues/build.gradle.kts
@@ -0,0 +1,48 @@
+// SPDX-License-Identifier: MIT
+import io.github.aanbrn.courses.buildlogic.ExcludedDirectories
+
+plugins { id("courses.architecture-tests") }
+
+dependencies {
+    // The generator in `main` finds and reads the Kotlin sources with Konsist.
+    implementation(libs.konsist)
+
+    // The generator in `main` calls `ArchitectureScopes` and `KotlinCodeView`, and `generateCatalogues` runs on the
+    // `main` runtime classpath. `compileOnly` plus `runtimeOnly` instead of `implementation` keeps the module off the
+    // compile classpath of the unit tests, which do not name it (D-21). The `architectureTest` suite needs its own
+    // declaration, because a registered suite sees only the `api` dependencies of `main`.
+    compileOnly(project(":code-rules"))
+    runtimeOnly(project(":code-rules"))
+    architectureTestImplementation(project(":code-rules"))
+}
+
+// The catalogues (D-17, D-34, TEST-15) are Markdown pages that the generator in `main` derives from the Kotlin sources
+// and writes below `docs/catalogues`. The pages are committed, and `CatalogueArchitectureTest` fails `check` when a
+// committed page differs from what the generator produces now, so this task is the fix command and is not a
+// dependency of `check`.
+val cataloguesDirectory: Directory = layout.settingsDirectory.dir("docs/catalogues")
+
+tasks.register<JavaExec>("generateCatalogues") {
+    group = "documentation"
+    description = "Writes the generated catalogue pages below docs/catalogues from the contracts and the tests."
+    classpath = sourceSets.main.get().runtimeClasspath
+    mainClass = "io.github.aanbrn.courses.catalogues.GenerateCataloguesKt"
+    // Konsist finds the sources by walking up from the working directory to the repository root.
+    workingDir = layout.settingsDirectory.asFile
+    args(cataloguesDirectory.asFile.path)
+    // The generator reads the Kotlin sources of the backend and the requirement list that the business-rule
+    // catalogue needs. The classpath of the generator itself is an input of the task already.
+    inputs
+        .files(
+            fileTree(layout.settingsDirectory) {
+                include("backend/**/src/**/*.kt")
+                exclude(ExcludedDirectories.PATTERNS)
+            },
+            layout.settingsDirectory.file(".planning/REQUIREMENTS.md"),
+        )
+        .withPropertyName("catalogueSources")
+        .withPathSensitivity(PathSensitivity.RELATIVE)
+    outputs.dir(cataloguesDirectory).withPropertyName("catalogues")
+    // INFRA-10: a new task is cacheable, with declared inputs and outputs.
+    outputs.cacheIf { true }
+}
diff --git a/gradle/libs.versions.toml b/gradle/libs.versions.toml
index 66073283..8070745a 100644
--- a/gradle/libs.versions.toml
+++ b/gradle/libs.versions.toml
@@ -21,13 +21,13 @@ testcontainers = "2.0.5"
 jackson = "3.3.1"
 # Not in any imported BOM, so :platform constrains it explicitly. Generates the UUIDv7 values behind entity IDs.
 java-uuid-generator = "5.2.0"
-# Not in any imported BOM, so :platform constrains it explicitly. Runs the architecture rules of :architecture-rules and :code-rules.
+# Not in any imported BOM, so :platform constrains it explicitly. Reads the Kotlin sources for :backend-rules, :catalogues and :code-rules.
 konsist = "1.0.0-beta.1"
 # In no imported BOM, and no module depends on it directly. :platform constrains it, and the comment there gives the
 # reason and the removal condition. It is the -android flavour because gRPC requests that one. Guava's Gradle module
 # metadata gives a JVM project the -jre jar for either flavour, and Renovate keeps the flavour (workarounds:guavaVariants).
 guava = "33.8.0-android"
-# Not in any imported BOM, so the library entry names the version itself. Reads the compiled production classes of the backend for the identifier rules of :architecture-rules (ADR-0025).
+# Not in any imported BOM, so the library entry names the version itself. Reads the compiled production classes of the backend for the identifier rules of :backend-rules (ADR-0025).
 archunit = "1.5.1"
 # Container images (INFRA-09): one full reference with tag and digest per entry, in the form that checkImageReferences
 # enforces. The digest is the one of the multi-architecture index of the tag, so the same reference resolves on arm64
diff --git a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt
index b8419773..6cae9cb9 100644
--- a/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt
+++ b/tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt
@@ -11,7 +11,7 @@ import org.junit.jupiter.api.Test
 /**
  * Proves that the scopes of `ArchitectureScopes` see the modules they are meant to see. A Konsist rule on an empty or
  * misplaced scope passes silently, so this test names the module that is missing from a scope (RESEARCH Pitfall 4). The
- * scopes of `BackendScopes` are checked by `BackendScopeSanityArchitectureTest` of `:architecture-rules`.
+ * scopes of `BackendScopes` are checked by `BackendScopeSanityArchitectureTest` of `:backend-rules`.
  */
 class ScopeSanityArchitectureTest {
     @Test
diff --git a/tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt b/tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
index 4a91ebbe..9b278010 100644
--- a/tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
+++ b/tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
@@ -10,7 +10,7 @@ import kotlin.io.path.invariantSeparatorsPathString
 
 /**
  * The scopes, directories and naming tables that the rules and the catalogue generator share. What only the backend
- * rules read lives in `BackendScopes` of `:architecture-rules`.
+ * rules read lives in `BackendScopes` of `:backend-rules`.
  *
  * Every path is relative to the repository root, which Konsist finds by walking up from the working directory of the
  * test task until it meets `gradlew` and `settings.gradle.kts`. A scope that points at a wrong directory is empty, so
````

### Task 1: the governed files, for the Edit tool

````diff governed
diff --git a/.github/workflows/dependency-submission.yml b/.github/workflows/dependency-submission.yml
index ee17778d..95b551b0 100644
--- a/.github/workflows/dependency-submission.yml
+++ b/.github/workflows/dependency-submission.yml
@@ -58,7 +58,7 @@ jobs:
           # ADR-0045 names the excluded projects. They are a list of what does not ship, so a new service or library
           # is covered with no edit here.
           dependency-graph-include-configurations: runtimeClasspath
-          dependency-graph-exclude-projects: ":(build-logic|test-support|architecture-rules|code-rules|doctor)"
+          dependency-graph-exclude-projects: ":(build-logic|test-support|backend-rules|catalogues|code-rules|doctor)"
 
   submit:
     name: Dependency graph submission
diff --git a/build.gradle.kts b/build.gradle.kts
index 7680aeb3..521b3134 100644
--- a/build.gradle.kts
+++ b/build.gradle.kts
@@ -8,8 +8,8 @@ plugins {
 }
 
 // The product modules of the backend whose Kover reports merge into the one aggregated report (TEST-08).
-// `:test-support` and `:architecture-rules` live under `backend/` too, but they hold the test library and the structure
-// rules, not product code, so their reports stay out of the aggregation.
+// `:test-support`, `:backend-rules` and `:catalogues` live under `backend/` too, but they hold the test library, the
+// structure rules and the catalogue generator, not product code, so their reports stay out of the aggregation.
 dependencies {
     kover(project(":contracts-kernel"))
     kover(project(":contracts-events"))
diff --git a/governance/governed-paths.txt b/governance/governed-paths.txt
index c42caa89..90c82fe4 100644
--- a/governance/governed-paths.txt
+++ b/governance/governed-paths.txt
@@ -60,7 +60,8 @@
 #     so an inspection profile committed under `.idea/` fails the gate; the gate's own profile lives
 #     under the governed `.qodana/`, and the launcher installs only the committed entry-point list there;
 #   - the shell tests outside scripts/governance and scripts/lint (scripts/test-doctor.sh, scripts/test-lint.sh) and the
-#     architecture tests under backend/architecture-rules and tooling/code-rules: test code, like the functional tests;
+#     architecture tests under backend/backend-rules, backend/catalogues and tooling/code-rules: test code, like the
+#     functional tests;
 #   - scripts/upstream/**: the upstream-records job is advisory and never fails on a match (UPS-04).
 #
 # Accepted residual. Build code can always subvert in-build checks by other means, for example
diff --git a/governance/latin-script-allowlist.txt b/governance/latin-script-allowlist.txt
index 477fe038..f87e562c 100644
--- a/governance/latin-script-allowlist.txt
+++ b/governance/latin-script-allowlist.txt
@@ -12,7 +12,7 @@
 
 # Test data: a cell of Cyrillic letters and a cell of double-width Han characters, which prove that MarkdownTable pads by
 # display width.
-backend/architecture-rules/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/MarkdownTableTest.kt U+041F U+0432 U+0435 U+0438 U+043C U+0440 U+0442 U+65E5 U+672C
+backend/catalogues/src/test/kotlin/io/github/aanbrn/courses/catalogues/MarkdownTableTest.kt U+041F U+0432 U+0435 U+0438 U+043C U+0440 U+0442 U+65E5 U+672C
 
 # The KDoc of CAPITAL_LUNATE_SIGMA_SYMBOL names the final and the small sigma that NFKC and lower casing produce.
 backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt U+03C2 U+03C3
diff --git a/qodana.yaml b/qodana.yaml
index 6e3810e5..585797ea 100644
--- a/qodana.yaml
+++ b/qodana.yaml
@@ -38,7 +38,8 @@ exclude:
       - backend/contracts/queries/build
       - backend/serialization-jackson/build
       - backend/test-support/build
-      - backend/architecture-rules/build
+      - backend/backend-rules/build
+      - backend/catalogues/build
       - backend/command-service/build
       - tooling/code-rules/build
       - tooling/doctor/build
diff --git a/settings.gradle.kts b/settings.gradle.kts
index 07518d1d..4dae09ea 100644
--- a/settings.gradle.kts
+++ b/settings.gradle.kts
@@ -7,7 +7,8 @@ rootProject.name = "axon5-dcb-courses"
 
 // Role-based layout (D-01, D-03). Backend code lives under `backend/`:
 //   backend/contracts/{kernel,commands,events,queries}                  flat projects `:contracts-*`
-//   backend/{serialization-jackson,test-support,architecture-rules}     flat projects named like their directories
+//   backend/{serialization-jackson,test-support}                        flat projects named like their directories
+//   backend/{backend-rules,catalogues}                                  flat projects named like their directories
 //   backend/{command-service,query-service,automation-service,bff}      flat projects named like their compose
 //                                                                       services and images
 //   tooling/{code-rules,doctor}                                         flat projects named like their directories
@@ -23,7 +24,8 @@ include(
     ":contracts-queries",
     ":serialization-jackson",
     ":test-support",
-    ":architecture-rules",
+    ":backend-rules",
+    ":catalogues",
     ":code-rules",
     ":doctor",
     ":command-service",
@@ -41,7 +43,9 @@ project(":serialization-jackson").projectDir = file("backend/serialization-jacks
 
 project(":test-support").projectDir = file("backend/test-support")
 
-project(":architecture-rules").projectDir = file("backend/architecture-rules")
+project(":backend-rules").projectDir = file("backend/backend-rules")
+
+project(":catalogues").projectDir = file("backend/catalogues")
 
 project(":command-service").projectDir = file("backend/command-service")
 
````

### Task 1: the tests that must have run

````python count
"""Prints the tests that ran in the rule modules: module, suite, class and number, and fails on a failed or skipped one."""
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path

rows = []
for module in ("backend/architecture-rules", "backend/backend-rules", "backend/catalogues", "tooling/code-rules"):
    for report in Path(module, "build/test-results").glob("*/TEST-*.xml"):
        suite = ElementTree.parse(report).getroot()
        if any(int(suite.get(kind)) for kind in ("failures", "errors", "skipped")):
            sys.exit(f"{report} holds a failed or skipped test")
        rows.append((module, report.parent.name, suite.get("name").rsplit(".", 1)[-1], int(suite.get("tests"))))
for row in sorted(rows):
    print(*row)
print("total", len(rows), "classes", sum(row[3] for row in rows), "tests")
````

````text tests
backend/backend-rules architectureTest BackendScopeSanityArchitectureTest 6
backend/backend-rules architectureTest CommandContractArchitectureTest 3
backend/backend-rules architectureTest ContractsArchitectureTest 6
backend/backend-rules architectureTest DiagnosticsIsolationArchitectureTest 3
backend/backend-rules architectureTest EventModelPageArchitectureTest 23
backend/backend-rules architectureTest EventTagValueArchitectureTest 3
backend/backend-rules architectureTest EventsPackageArchitectureTest 5
backend/backend-rules architectureTest GoldenFileArchitectureTest 6
backend/backend-rules architectureTest IdentifierArchitectureTest 8
backend/backend-rules architectureTest MessageArchitectureTest 3
backend/backend-rules architectureTest RuleTagArchitectureTest 5
backend/backend-rules architectureTest RuntimeClasspathArchitectureTest 2
backend/backend-rules architectureTest SliceArchitectureTest 6
backend/catalogues architectureTest CatalogueArchitectureTest 21
backend/catalogues test MarkdownTableTest 6
backend/catalogues test RequirementsTest 7
tooling/code-rules architectureTest BuildLogicDetektSuppressionArchitectureTest 13
tooling/code-rules architectureTest CompilerSuppressionArchitectureTest 11
tooling/code-rules architectureTest ContainerImageArchitectureTest 4
tooling/code-rules architectureTest PackageCycleArchitectureTest 9
tooling/code-rules architectureTest ProductionFunctionNamingArchitectureTest 2
tooling/code-rules architectureTest ScopeSanityArchitectureTest 8
tooling/code-rules architectureTest SuppressReasonArchitectureTest 3
tooling/code-rules architectureTest TestNamingArchitectureTest 2
tooling/code-rules test KotlinCodeViewTest 18
tooling/code-rules test SuppressAnnotationTest 15
total 26 classes 198 tests
````

### Task 2: the records, the pages, the skill, the map and the pending todos

````diff documents
diff --git a/.claude/skills/verify-before-commit/SKILL.md b/.claude/skills/verify-before-commit/SKILL.md
index d2b07471..3959c17d 100644
--- a/.claude/skills/verify-before-commit/SKILL.md
+++ b/.claude/skills/verify-before-commit/SKILL.md
@@ -52,5 +52,4 @@ task or `spotlessCheck` is no evidence that a module passes its gates.
   `:build-logic:functionalTest --tests ...` run is narrower evidence (section 6).
-- The architecture suites,
-  `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`, when
-  anything under `docs/event-model/`, `docs/catalogues/`, `docs/adr/`, `backend/architecture-rules/` or `tooling/`
+- The architecture suites, `mise x -- ./gradlew architectureTest --console=plain`, when anything under
+  `docs/event-model/`, `docs/catalogues/`, `docs/adr/`, `backend/backend-rules/`, `backend/catalogues/` or `tooling/`
   changes. Run them also when any `.kt` file below a `src` directory, any `.kts` script, golden JSON under
@@ -58,3 +57,3 @@ task or `spotlessCheck` is no evidence that a module passes its gates.
   those files across the whole repository and no other module's check runs them. Fix a stale catalogue page with
-  `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain` and commit the regenerated pages,
+  `mise x -- ./gradlew :catalogues:generateCatalogues --console=plain` and commit the regenerated pages,
   never edit them by hand.
diff --git a/.planning/codebase/ARCHITECTURE.md b/.planning/codebase/ARCHITECTURE.md
index 44c57160..f4c30419 100644
--- a/.planning/codebase/ARCHITECTURE.md
+++ b/.planning/codebase/ARCHITECTURE.md
@@ -13,3 +13,3 @@ The repository holds the **command side** of a CQRS system built on Axon Framewo
 
-`settings.gradle.kts` includes `:platform`, `:contracts-kernel`, `:contracts-events`, `:contracts-commands`, `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:architecture-rules`, `:code-rules`, `:doctor` and `:command-service`. `:contracts-queries` has a `build.gradle.kts` and no sources.
+`settings.gradle.kts` includes `:platform`, `:contracts-kernel`, `:contracts-events`, `:contracts-commands`, `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:backend-rules`, `:catalogues`, `:code-rules`, `:doctor` and `:command-service`. `:contracts-queries` has a `build.gradle.kts` and no sources.
 
@@ -47,3 +47,3 @@ Shared libraries:  `backend/contracts/{kernel,commands,events,queries}`, `backen
 Test libraries:    `backend/test-support`, testFixtures of `:command-service` and `:contracts-kernel`
-Governance:        `backend/architecture-rules` (Konsist DCB rules + catalogue generator),
+Governance:        `backend/backend-rules` (Konsist DCB rules), `backend/catalogues` (catalogue generator),
                    `tooling/code-rules` (repo-wide Konsist rules), `build-logic` (convention plugins, checks)
@@ -72,4 +72,5 @@ PostgreSQL:        runs in `compose/infra.yaml` for the planned query/automation
 | `AxonServerEnvironment`, `PostgresEnvironment`, `ContainerImages` | JVM-wide Testcontainers singletons with catalog-pinned images; external Axon Server via `-Pcourses.axonserver.external` | `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/` |
-| `BackendScopes`, catalogue generator | Konsist scopes of the backend; generator of `docs/catalogues/*.md` from contracts and test tags | `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/` |
-| `ArchitectureScopes`, `KotlinCodeView`, `SuppressAnnotation` | Repository-wide Konsist scopes and source views shared by the rule suites | `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/` |
+| `BackendScopes` | Konsist scopes and tables that only the backend rules read | `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt` |
+| Catalogue generator (`GenerateCatalogues.kt`) | Writes `docs/catalogues/*.md` from contracts and test tags | `backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/` |
+| `ArchitectureScopes`, `KotlinCodeView`, `SuppressAnnotation`, `isTest` | Repository-wide Konsist scopes, the scopes of the contracts, the test suites of the backend and the source views, shared by the rule suites and the catalogue generator | `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/` |
 
@@ -123,6 +124,6 @@ PostgreSQL:        runs in `compose/infra.yaml` for the planned query/automation
 
-**Governance modules (`:architecture-rules`, `:code-rules`, `:doctor`, `build-logic`):**
+**Governance modules (`:backend-rules`, `:catalogues`, `:code-rules`, `:doctor`, `build-logic`):**
 - Purpose: Enforce structure, generate catalogues, check the developer environment, and supply convention plugins plus repository checks.
-- Location: `backend/architecture-rules/`, `tooling/code-rules/`, `tooling/doctor/`, `build-logic/`
-- Depends on: Konsist (`:architecture-rules`, `:code-rules`), Testcontainers (`:doctor`). Product code never imports them (`SliceArchitectureTest` "the command service imports no tooling package").
+- Location: `backend/backend-rules/`, `backend/catalogues/`, `tooling/code-rules/`, `tooling/doctor/`, `build-logic/`
+- Depends on: Konsist (`:backend-rules`, `:catalogues`, `:code-rules`), Testcontainers (`:doctor`). `:backend-rules` depends on `:catalogues` and both on `:code-rules`. Product code never imports them (`SliceArchitectureTest` "the command service imports no tooling package").
 
@@ -238,3 +239,3 @@ class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId pr
 - `./gradlew build`: every module's `check`, including all test suites, coverage rules and governance checks.
-- `./gradlew :architecture-rules:generateCatalogues`: regenerates `docs/catalogues/*.md` (`backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt`).
+- `./gradlew :catalogues:generateCatalogues`: regenerates `docs/catalogues/*.md` (`backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt`).
 - `./gradlew generateComposeVersions`: writes `compose/versions.env` from `gradle/libs.versions.toml` (`checkComposeVersions` guards drift).
@@ -261,3 +262,3 @@ class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId pr
 - **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`).
-- **Architecture rules fail the build:** Konsist suites in `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `RuntimeClasspathArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `CatalogueArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`) and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
+- **Architecture rules fail the build:** Konsist suites in `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `RuntimeClasspathArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`), the catalogue checks in `backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt` and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
 
diff --git a/.planning/codebase/CONCERNS.md b/.planning/codebase/CONCERNS.md
index dcfa5f70..531ed364 100644
--- a/.planning/codebase/CONCERNS.md
+++ b/.planning/codebase/CONCERNS.md
@@ -81,3 +81,3 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 **Stale pointers in planning artefacts:**
-- Issue: `.planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md:7-8` points at `tooling/architecture/...`, which does not exist. The files are now `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt` and `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinCodeView.kt`. Eight `.planning/debug/*.md` sessions still have `status: diagnosed`. Some of their fixes have landed, for example `identifiers-not-uuidv7.md` (fixed by `UuidGeneratorIdentifierFactory` and its `META-INF/services` entry) and `node-binary-resolved-from-daemon-path.md`.
+- Issue: `.planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md:7-8` points at `tooling/architecture/...`, which does not exist. The files are now `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/IdentifierArchitectureTest.kt` and `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinCodeView.kt`. Eight `.planning/debug/*.md` sessions still have `status: diagnosed`. Some of their fixes have landed, for example `identifiers-not-uuidv7.md` (fixed by `UuidGeneratorIdentifierFactory` and its `META-INF/services` entry) and `node-binary-resolved-from-daemon-path.md`.
 - Impact: Planners who follow these pointers waste effort.
@@ -215,3 +215,3 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 - Why fragile: INFRA-09 forbids a container image named in a source. The rule masks comments and string contents, then matches the text of `DockerImageName.parse(` or a `*Container(` constructor with a string literal as its first argument. An image name assigned to a variable first and passed on later is not caught. Konsist (catalog key `konsist`) has no call-expression model that would see the argument.
-- Safe modification: Replace the text scan with a check over compiled classes that follows the calls and their arguments, as `IdentifierArchitectureTest` does for the identifier rules (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`).
+- Safe modification: Replace the text scan with a check over compiled classes that follows the calls and their arguments, as `IdentifierArchitectureTest` does for the identifier rules (`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/IdentifierArchitectureTest.kt`).
 - Test coverage: The four tests of the rule cover the literal forms and the masking of comments, strings and globs. None covers an image held in a variable.
@@ -228,3 +228,3 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 - Limit: The store grows by at least one diagnostic event per attempt. The publisher queue holds 10,000 records (`DEFAULT_CAPACITY`). Beyond that it drops records and logs a warning every 1,000 drops.
-- Scaling path: Phase 4 projections must filter out the diagnostics namespace. `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/DiagnosticsIsolationArchitectureTest.kt` guards the criteria. For longer runs, consider a separate Axon Server context for diagnostics.
+- Scaling path: Phase 4 projections must filter out the diagnostics namespace. `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/DiagnosticsIsolationArchitectureTest.kt` guards the criteria. For longer runs, consider a separate Axon Server context for diagnostics.
 
diff --git a/.planning/codebase/CONVENTIONS.md b/.planning/codebase/CONVENTIONS.md
index 5ce0382c..a89e0bc3 100644
--- a/.planning/codebase/CONVENTIONS.md
+++ b/.planning/codebase/CONVENTIONS.md
@@ -32,3 +32,3 @@ the checks that enforce a rule are named where they exist.
   (`backend/serialization-jackson/src/test/resources/golden/events/`, enforced by
-  `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt`).
+  `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/GoldenFileArchitectureTest.kt`).
 - Name an Event Modeling page after the kebab-case of its command class: `docs/event-model/<kebab>.md` with
@@ -40,3 +40,4 @@ the checks that enforce a rule are named where they exist.
 - Use the root package `io.github.aanbrn.courses.<module>`: `contracts.kernel`, `contracts.commands`,
-  `contracts.events`, `command`, `serialization`, `testsupport`, `architecture`, `coderules`, `doctor`, `buildlogic`.
+  `contracts.events`, `command`, `serialization`, `testsupport`, `backendrules`, `catalogues`, `coderules`, `doctor`,
+  `buildlogic`.
 - Put test fixtures in a `fixtures` sub-package
@@ -80,3 +81,3 @@ the checks that enforce a rule are named where they exist.
   `StateChangingCommand<Result>`. The rejection-code table `object <Name>Rejection` lives in the file of its command
-  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CommandContractArchitectureTest.kt`).
+  (`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/CommandContractArchitectureTest.kt`).
 - Write rejection codes as unique, lower-case kebab-case strings (`RejectionCode("course-full")`). A released code never
@@ -163,3 +164,3 @@ the checks that enforce a rule are named where they exist.
 - Contracts carry framework annotations as metadata only (ADR-0038,
-  `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt`).
+  `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt`).
 - A slice imports nothing from another slice and nothing from the cross-cutting packages `capture`, `retry` and
@@ -168,3 +169,3 @@ the checks that enforce a rule are named where they exist.
   command service
-  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt`).
+  (`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt`).
 - Production messages live in the contracts module of their kind: commands in `:contracts-commands`, events in
@@ -173,3 +174,3 @@ the checks that enforce a rule are named where they exist.
   `compileOnly(project(...))` plus `runtimeOnly(project(...))`, and comment the reason
-  (`backend/command-service/build.gradle.kts`, `backend/architecture-rules/build.gradle.kts`).
+  (`backend/command-service/build.gradle.kts`, `backend/catalogues/build.gradle.kts`).
 
diff --git a/.planning/codebase/STACK.md b/.planning/codebase/STACK.md
index 2daefca2..76f34367 100644
--- a/.planning/codebase/STACK.md
+++ b/.planning/codebase/STACK.md
@@ -93,5 +93,5 @@ last_mapped_at: 2026-12-06
 - Spring Boot test starter - `componentTest` and `integrationTest` suites of `:command-service`.
-- Konsist (catalog key `konsist`) - architecture rules in the `architectureTest` suites of `:architecture-rules`
-  (`backend/architecture-rules`) and `:code-rules` (`tooling/code-rules`); also drives the catalogue generator
-  (`generateCatalogues` task writing `docs/catalogues/`).
+- Konsist (catalog key `konsist`) - architecture rules in the `architectureTest` suites of `:backend-rules`
+  (`backend/backend-rules`) and `:code-rules` (`tooling/code-rules`); also drives the catalogue generator of
+  `:catalogues` (`backend/catalogues`, `generateCatalogues` task writing `docs/catalogues/`).
 - Gradle TestKit - functional tests of `build-logic` (`build-logic/src/functionalTest/**`), run in four balanced
@@ -161,3 +161,3 @@ last_mapped_at: 2026-12-06
 - `ch.qos.logback:logback-classic` - test runtime logging (`backend/command-service/src/*Test/resources/logback-test.xml`).
-- `com.lemonappdev:konsist` - architecture rule engine and catalogue generator (`:architecture-rules`, `:code-rules`).
+- `com.lemonappdev:konsist` - architecture rule engine and catalogue generator (`:backend-rules`, `:catalogues`, `:code-rules`).
 - `org.jetbrains.kotlin:kotlin-compiler-embeddable` - front end of the suppression checks (`:code-rules`, build-logic).
diff --git a/.planning/codebase/STRUCTURE.md b/.planning/codebase/STRUCTURE.md
index 8afb86a5..107c65ab 100644
--- a/.planning/codebase/STRUCTURE.md
+++ b/.planning/codebase/STRUCTURE.md
@@ -21,3 +21,4 @@ axon5-dcb-courses/
 │   ├── test-support/                # :test-support       Testcontainers singletons (Axon Server, PostgreSQL)
-│   └── architecture-rules/          # :architecture-rules Konsist DCB rules + catalogue generator
+│   ├── backend-rules/               # :backend-rules      Konsist DCB rules of the backend
+│   └── catalogues/                  # :catalogues         generator of docs/catalogues + its tests
 ├── tooling/
@@ -94,5 +95,9 @@ Planned top-level and backend directories that do not exist yet (ADR-0009, `sett
 
-**`backend/architecture-rules`:**
-- Purpose: Backend structure rules (Konsist) and the catalogue generator.
-- Key files: `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt`, `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt` (`RuleCatalogue.kt`, `RejectionCatalogue.kt`, `Requirements.kt`, `MarkdownTable.kt`, `PageOrigin.kt`), `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt`
+**`backend/backend-rules`:**
+- Purpose: Backend structure rules (Konsist, ArchUnit). The module has only the `architectureTest` source set.
+- Key files: `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt`, `SliceArchitectureTest.kt`
+
+**`backend/catalogues`:**
+- Purpose: The generator of `docs/catalogues/*.md` and its tests. `:backend-rules` reads its tests, tags and requirement ID format.
+- Key files: `backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt` (`RuleCatalogue.kt`, `RejectionCatalogue.kt`, `Requirements.kt`, `MarkdownTable.kt`, `PageOrigin.kt`), `backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt`
 
@@ -139,3 +144,3 @@ Planned top-level and backend directories that do not exist yet (ADR-0009, `sett
 - `compose.yaml`: `docker compose up -d --wait` starts Axon Server and PostgreSQL
-- `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt`: `generateCatalogues` task main
+- `backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt`: `generateCatalogues` task main
 - `tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`: `testcontainersProbe` main
@@ -196,3 +201,3 @@ Planned top-level and backend directories that do not exist yet (ADR-0009, `sett
 - Event-model page: `docs/event-model/<command-kebab>.md` from `docs/templates/event-model-slice.md`, plus `.mmd`, rendered SVGs (`./gradlew renderDiagrams`) and a link from `docs/event-model/overview.md`
-- Regenerate catalogues: `./gradlew :architecture-rules:generateCatalogues`
+- Regenerate catalogues: `./gradlew :catalogues:generateCatalogues`
 
@@ -210,3 +215,3 @@ Planned top-level and backend directories that do not exist yet (ADR-0009, `sett
 - Database: `compose/postgres/init/01-service-databases.sh` already creates `query_service` and `automation_service`; `PostgresEnvironment` in `backend/test-support` serves component tests.
-- Architecture rules: extend `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt` and add rules under `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/`.
+- Architecture rules: extend `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt` and add rules in the same package.
 
diff --git a/.planning/codebase/TESTING.md b/.planning/codebase/TESTING.md
index c90dd5ed..b8007413 100644
--- a/.planning/codebase/TESTING.md
+++ b/.planning/codebase/TESTING.md
@@ -17,3 +17,3 @@ last_mapped_at: 2026-12-06
   given-when-then decision tests.
-- Konsist (catalog key `konsist`) for architecture tests (`backend/architecture-rules`, `tooling/code-rules`).
+- Konsist (catalog key `konsist`) for architecture tests (`backend/backend-rules`, `backend/catalogues`, `tooling/code-rules`).
 - Gradle TestKit for build-logic functional tests
@@ -47,4 +47,4 @@ mise x -- ./gradlew test --console=plain                       # Fast loop: unit
 mise x -- ./gradlew :command-service:integrationTest --console=plain  # Real Axon Server (needs Docker)
-mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
-mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain  # Regenerate docs/catalogues after a tag or code change
+mise x -- ./gradlew architectureTest --console=plain           # The architecture suites of every module
+mise x -- ./gradlew :catalogues:generateCatalogues --console=plain  # Regenerate docs/catalogues after a tag or code change
 mise x -- ./gradlew :build-logic:check --console=plain         # TestKit functional suite in four lanes
@@ -58,3 +58,3 @@ scripts/qodana.sh                                              # Zero-problem ga
 `check` runs every suite of a module. There is no `quickCheck` or `fullCheck` (ADR-0010). Run
-`:architecture-rules:generateCatalogues` on its own before the architecture suite: in one invocation with
+`:catalogues:generateCatalogues` on its own before the architecture suites: in one invocation with
 `architectureTest` the catalogue drift test can fail.
@@ -206,6 +206,7 @@ the same shape in `SubscribeStudentTest.kt`, `CreateCourseTest.kt`, `RegisterStu
   `.planning/REQUIREMENTS.md`
-  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt`,
-  `CatalogueArchitectureTest.kt`). Infrastructure tests carry no requirement tag.
+  (`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/RuleTagArchitectureTest.kt`,
+  `backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt`).
+  Infrastructure tests carry no requirement tag.
 - Reference every rejection code from at least one test. The business-rules and rejection-code pages in
-  `docs/catalogues/` are generated from the tags and the codes with `./gradlew :architecture-rules:generateCatalogues`.
+  `docs/catalogues/` are generated from the tags and the codes with `./gradlew :catalogues:generateCatalogues`.
   Never edit them by hand.
@@ -291,3 +292,3 @@ class SubscribeRaceIntegrationTest {
   (`tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt`,
-  `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt`) and assert with
+  `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt`) and assert with
   `assertTrue(strict = true) { ... addFailureReason(...) }` or with Kotest matchers on a list of violation strings
@@ -298,3 +299,3 @@ class SubscribeRaceIntegrationTest {
   ```
-  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt`)
+  (`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt`)
 - Give each rule a scope-sanity test that names the classes that must be in scope, so an empty scope cannot pass
@@ -515,3 +516,3 @@ mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain
 - Pure helpers of the tooling modules (`KotlinCodeViewTest.kt`, `SuppressAnnotationTest.kt` in `tooling/code-rules`,
-  `MarkdownTableTest.kt`, `RequirementsTest.kt` in `backend/architecture-rules`).
+  `MarkdownTableTest.kt`, `RequirementsTest.kt` in `backend/catalogues`).
 - Test each JSON edge that a message crosses explicitly. A top-level JSON `null` never reaches a Jackson deserializer,
@@ -538,4 +539,4 @@ mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain
 - Konsist rules over the whole repository's Kotlin sources, scripts, golden files, Event Modeling pages, catalogues and
-  `.planning/REQUIREMENTS.md` (`backend/architecture-rules/src/architectureTest/`,
-  `tooling/code-rules/src/architectureTest/`).
+  `.planning/REQUIREMENTS.md` (`backend/backend-rules/src/architectureTest/`,
+  `backend/catalogues/src/architectureTest/`, `tooling/code-rules/src/architectureTest/`).
 
@@ -589,3 +590,3 @@ withClue("an event class or version has no golden file under $GOLDEN_DIRECTORY (
 (`ConflictRetryTest.kt`, `SubscribeStudentTest.kt`,
-`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt`)
+`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/GoldenFileArchitectureTest.kt`)
 
diff --git a/.planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md b/.planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md
index 23b13ae3..9475009a 100644
--- a/.planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md
+++ b/.planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md
@@ -29,4 +29,4 @@ retry types named here may change or go, so do that todo first and re-read the s
 
-Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
-(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`;
+Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), the architecture suites
+(`./gradlew architectureTest`), `scripts/qodana.sh`;
 `PackageCycleArchitectureTest`. Size S.
diff --git a/.planning/todos/pending/2026-12-20-make-fulljitterretrypolicy-the-one-owner-of-the-back-off-val.md b/.planning/todos/pending/2026-12-20-make-fulljitterretrypolicy-the-one-owner-of-the-back-off-val.md
index 2c1dccc3..28642a88 100644
--- a/.planning/todos/pending/2026-12-20-make-fulljitterretrypolicy-the-one-owner-of-the-back-off-val.md
+++ b/.planning/todos/pending/2026-12-20-make-fulljitterretrypolicy-the-one-owner-of-the-back-off-val.md
@@ -22,4 +22,4 @@ back Axon's retry chain, the retry types named here may change or go, so do that
 
-Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
-(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; a component test that a
+Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), the architecture suites
+(`./gradlew architectureTest`), `scripts/qodana.sh`; a component test that a
 bad `courses.command.retry.*` value still stops startup with a message naming the property. Size S.
diff --git a/.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md b/.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md
index 299dc69c..8cab9b7c 100644
--- a/.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md
+++ b/.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md
@@ -24,4 +24,4 @@ retry chain, the retry types named here may change or go, so do that todo first
 
-Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
-(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`;
+Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), the architecture suites
+(`./gradlew architectureTest`), `scripts/qodana.sh`;
 `PackageCycleArchitectureTest`. Size S.
diff --git a/.planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md b/.planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md
index 919c2be0..7a420010 100644
--- a/.planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md
+++ b/.planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md
@@ -37,3 +37,3 @@ UP-0021 and UP-0026 the replacement may bring back Axon's retry chain, which is
 author's approval before changing the retry path. Close each record as ADR-0013 says (`workaround: false`, resolution
-note). Verification: `verify-before-commit` for `:command-service`, both architecture suites, `checkUpstreamRecords`,
+note). Verification: `verify-before-commit` for `:command-service`, the architecture suites, `checkUpstreamRecords`,
 `scripts/qodana.sh`, and `./gradlew checkUpstreamRecords` without the warnings about these records.
diff --git a/.planning/todos/pending/2026-12-20-rename-retry-conflictretry-kt-after-its-main-declaration.md b/.planning/todos/pending/2026-12-20-rename-retry-conflictretry-kt-after-its-main-declaration.md
index f9b35886..aec6a240 100644
--- a/.planning/todos/pending/2026-12-20-rename-retry-conflictretry-kt-after-its-main-declaration.md
+++ b/.planning/todos/pending/2026-12-20-rename-retry-conflictretry-kt-after-its-main-declaration.md
@@ -24,3 +24,3 @@ that todo first and re-read the sites.
 Depends on "Move ConflictRetryExecutor into the command.retry package". Verification: `./gradlew :command-service:check`
-(all suites, detekt, Dokka, coverage tiers), both architecture suites (`:architecture-rules:architectureTest`,
-`:code-rules:architectureTest`), `scripts/qodana.sh`. Size S.
+(all suites, detekt, Dokka, coverage tiers), the architecture suites (`./gradlew architectureTest`),
+`scripts/qodana.sh`. Size S.
diff --git a/docs/adr/0009-repository-layout-and-project-naming.md b/docs/adr/0009-repository-layout-and-project-naming.md
index ee93cbfc..e5b35a6e 100644
--- a/docs/adr/0009-repository-layout-and-project-naming.md
+++ b/docs/adr/0009-repository-layout-and-project-naming.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-30"
+date: "2026-12-31"
 decision-makers: ["repository author"]
@@ -57,7 +57,7 @@ place and makes the dependency graph readable.
   level. The shared Jackson module is `backend/serialization-jackson`, the JVM-backend test library
-  `backend/test-support` and the module of the backend's structure rules `backend/architecture-rules` (amendment of
-  2026-12-05).
+  `backend/test-support` (amendment of 2026-12-05), the module of the backend's structure rules
+  `backend/backend-rules` and the module of the catalogue generator `backend/catalogues` (update of 2026-12-31).
 - **Flat names.** Gradle projects are `:contracts-kernel`, `:contracts-commands`, `:contracts-events`,
-  `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:architecture-rules` and `:command-service` under
-  `backend/`, and `:code-rules` and `:doctor` under `tooling/` (amendment of 2026-12-05), each mapped to its directory
+  `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:backend-rules`, `:catalogues` and
+  `:command-service` under `backend/`, and `:code-rules` and `:doctor` under `tooling/`, each mapped to its directory
   with `project(":x").projectDir = file("...")` in `settings.gradle.kts`. A prototype configured and ran with that
@@ -112,3 +112,3 @@ query service and the BFF add more.
   `tooling` hid that it serves the JVM backend only, while the frontend gets test support of its own.
-- **`backend/architecture-rules` (`:architecture-rules`).** Mapped with `projectDir`. It gets ten DCB rules,
+- **`backend/backend-rules` (`:backend-rules`).** Mapped with `projectDir`. It gets ten DCB rules,
   `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`,
@@ -116,13 +116,18 @@ query service and the BFF add more.
   `IdentifierArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest` and
-  `EventModelPageArchitectureTest`, plus `CatalogueArchitectureTest` and the catalogue generator: `catalogue/*` in
-  `main` and the `generateCatalogues` task, which reads the backend sources and `.planning/REQUIREMENTS.md` and writes
-  `docs/catalogues/`. `MarkdownTableTest` and `RequirementsTest` move with the generator. The author named it so because
-  bare `architecture` reads as a module that holds the architecture itself, while `architecture-tests` names the
-  mechanism, which the `architectureTest` suite and the `courses.architecture-tests` plugin already show, and would not
-  cover the generator; `-rules` pairs with `:code-rules` and fits the generator, which builds the business-rule and
-  rejection catalogues from the same rules and `RuleTag` tags. It owns the tables that only its rules read, in
-  `BackendScopes` in `main`: the command-service directory, the slice, diagnostics and cross-cutting packages, the
-  contracts modules, the allowed Axon and Jackson packages, the scope of the events, and the scope of the support
-  modules `tooling/`, `backend/test-support` and `backend/architecture-rules`. `BackendScopeSanityArchitectureTest`
-  checks that those scopes see their modules.
+  `EventModelPageArchitectureTest`. The name pairs with `:code-rules` and says whose structure the rules check. Bare
+  `architecture` reads as a module that holds the architecture itself, while `architecture-tests` names the mechanism,
+  which the `architectureTest` suite and the `courses.architecture-tests` plugin already show. It owns the tables that
+  only its rules read, in `BackendScopes`: the command-service directory, the slice, diagnostics and cross-cutting
+  packages, the contracts modules, the allowed Axon and Jackson packages, the scope of the events, and the scope of the
+  support modules. `BackendScopeSanityArchitectureTest` checks that those scopes see their modules. Nothing but the
+  rules reads these tables, so the module has no source set besides `architectureTest`.
+- **`backend/catalogues` (`:catalogues`).** Mapped with `projectDir`. It holds the catalogue generator in `main`, the
+  `generateCatalogues` task, which reads the backend sources and `.planning/REQUIREMENTS.md` and writes
+  `docs/catalogues/`, and the tests of the generator: `CatalogueArchitectureTest`, `MarkdownTableTest` and
+  `RequirementsTest`. `CatalogueArchitectureTest` also enforces the rules on what the pages list: each rejection code is
+  declared once, is lower-case kebab-case, states its rule and is referenced by a test, each tag of a backend test names
+  a requirement, and each domain requirement that is marked complete has a tagged test. These rules stand here, because
+  they read the same literals and tags as the generator. The module lives under `backend/`, because it reads the sources
+  of the backend only. `:backend-rules` depends on it, because its rules check the tests, the tags and the requirement
+  IDs that the generator reads; the generator reads nothing of the rules.
 - **`tooling/code-rules` (`:code-rules`).** Mapped with `projectDir`. It gets the repository-wide Kotlin hygiene rules,
@@ -132,21 +137,22 @@ query service and the BFF add more.
   scope sanity test is split with the scopes: `ScopeSanityArchitectureTest` checks the scopes of `ArchitectureScopes`,
-  and `BackendScopeSanityArchitectureTest` in `:architecture-rules` checks those of `BackendScopes`.
+  and `BackendScopeSanityArchitectureTest` in `:backend-rules` checks those of `BackendScopes`.
   `KotlinCodeViewTest` and `SuppressAnnotationTest` move with the helpers.
 - **Shared helpers.** `ArchitectureScopes`, `KotlinCodeView` and `SuppressAnnotation` move to the `main` source set of
-  `:code-rules` and are never duplicated. They are a small library for reading Kotlin sources that the rules of both
-  modules and the catalogue generator use, not test helpers. Java Test Fixtures serve test helpers that
+  `:code-rules` and are never duplicated. They are a small library for reading Kotlin sources that the rules of
+  all three modules and the catalogue generator use, not test helpers. Java Test Fixtures serve test helpers that
   several test suites share, and production code must not depend on them, while the generator in `main` calls
-  `ArchitectureScopes`. `:architecture-rules` therefore declares `compileOnly(project(":code-rules"))` and
+  `ArchitectureScopes`. `:catalogues` therefore declares `compileOnly(project(":code-rules"))` and
   `runtimeOnly(project(":code-rules"))` for the generator, which keeps the module off the compile classpath of its unit
-  tests that do not name it (D-21), and `architectureTestImplementation(project(":code-rules"))` for its rules, because
-  a registered test suite sees only the `api` dependencies of `main`. `ArchitectureScopes` holds the repository-wide
+  tests that do not name it (D-21). It and `:backend-rules` declare
+  `architectureTestImplementation(project(":code-rules"))` for their `architectureTest` suites, because a registered
+  test suite sees only the `api` dependencies of `main`. `ArchitectureScopes` holds the repository-wide
   scopes and tables, and those that the generator shares with the rules: the directory and the scopes of the contracts,
   and the test suites of the backend. `TestFunctions.kt` says which functions are tests. What only the backend rules
-  read lives in `BackendScopes` of `:architecture-rules`. The helpers use the package
+  read lives in `BackendScopes` of `:backend-rules`. The helpers use the package
   `io.github.aanbrn.courses.coderules`.
 - **What Konsist checks does not change.** Konsist resolves its scopes from the repository root, so the split changes
-  ownership and naming, not what is checked. Both modules keep every current rule green, and `TOOLING_ROOT` and the
+  ownership and naming, not what is checked. All three modules keep every current rule green, and `TOOLING_ROOT` and the
   other scope constants follow the new paths. The rule that keeps tooling packages out of the command service reads
-  `tooling/`, `backend/test-support` and `backend/architecture-rules`, so it keeps every package it covered. The detekt
-  rule catalogue jar is a dependency of `:code-rules` only.
+  `tooling/`, `backend/test-support`, `backend/catalogues` and `backend/backend-rules`, so it keeps every package it
+  covered. The detekt rule catalogue jar is a dependency of `:code-rules` only.
 - **The frontend stays out.** `Steiger` checks its FSD architecture, and Konsist does not read TypeScript.
@@ -179,4 +185,4 @@ paths.
 
-- `ContractsArchitectureTest` in `:architecture-rules` checks that exactly the four contracts modules have a build
-  script. `check` runs it with every other suite.
+- `ContractsArchitectureTest` in `:backend-rules` checks that exactly the four contracts modules have a build script.
+  `check` runs it with every other suite.
 - `MessageArchitectureTest` checks that a production message lives in the contracts module of its kind.
@@ -269,2 +275,7 @@ paths.
   now holds their rule. No decision changed.
+- Update of 2026-12-31 (quick task 261230-tgn, author decision of 2026-12-20): `:architecture-rules`, which the
+  amendment of 2026-12-05 made one module, is split into `:backend-rules` and `:catalogues`, because it had two reasons
+  to change: the rules about the structure of the backend, and the pages of `docs/catalogues/` (ADR-0029, question 1).
+  Its name also fitted `:code-rules`, whose rules are architecture tests too. The rules check what they checked before,
+  and texts that record an earlier date keep the old name.
 
diff --git a/docs/adr/0010-test-levels-as-jvm-test-suites.md b/docs/adr/0010-test-levels-as-jvm-test-suites.md
index 9c3ff67b..fa818d43 100644
--- a/docs/adr/0010-test-levels-as-jvm-test-suites.md
+++ b/docs/adr/0010-test-levels-as-jvm-test-suites.md
@@ -48,3 +48,4 @@ settle the details:
   The boundary between component and integration is Axon Server. A fourth suite, `architectureTest`, holds the Konsist
-  rules of `:architecture-rules` and `:code-rules` (D-17), and the build logic keeps its TestKit tests in
+  rules of `:backend-rules` and `:code-rules` (D-17) and the checks of `:catalogues` on the backend sources and the
+  committed catalogue pages, and the build logic keeps its TestKit tests in
   `functionalTest`.
diff --git a/docs/adr/0025-uuidv7-identifiers-from-one-generator.md b/docs/adr/0025-uuidv7-identifiers-from-one-generator.md
index 624bbce3..67821f21 100644
--- a/docs/adr/0025-uuidv7-identifiers-from-one-generator.md
+++ b/docs/adr/0025-uuidv7-identifiers-from-one-generator.md
@@ -189,3 +189,3 @@ Three options were weighed for that check:
 The costs of the choice are these. ArchUnit 1.5.1 (the core library, no JUnit engine of its own, so JUnit stays the one
-runner) is a test dependency of the `architectureTest` suite of `:architecture-rules`. That suite now builds the backend
+runner) is a test dependency of the `architectureTest` suite of `:backend-rules`. That suite now builds the backend
 modules first, because the build script hands their class directories to the test JVM. The module list in that script is
diff --git a/docs/adr/0026-one-narrow-decision-model-per-slice.md b/docs/adr/0026-one-narrow-decision-model-per-slice.md
index e2bcdf74..e628325e 100644
--- a/docs/adr/0026-one-narrow-decision-model-per-slice.md
+++ b/docs/adr/0026-one-narrow-decision-model-per-slice.md
@@ -127,4 +127,4 @@ tests exercise, and shows the framework without a layer of the project's own bet
 
-- [`SliceArchitectureTest`](../../backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt)
-  (Konsist, in `backend/architecture-rules`) enforces the structure with the rules
+- [`SliceArchitectureTest`](../../backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt)
+  (Konsist, in `backend/backend-rules`) enforces the structure with the rules
   `a slice imports nothing from another slice`, `a slice holds exactly one decision model` and
diff --git a/docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md b/docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
index 15bba3fd..6bee1bd2 100644
--- a/docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
+++ b/docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@@ -239,3 +239,3 @@ release in `gradle/libs.versions.toml` (2.0.0-alpha.8) was read, and `config/det
 profile `.qodana/profiles/courses.xml` names no cycle inspection, and both gate configurations stay as they are. ArchUnit
-has a slice cycle assertion, but it is on the classpath of `:architecture-rules` only, and that suite reads only the
+has a slice cycle assertion, but it is on the classpath of `:backend-rules` only, and that suite reads only the
 compiled `main` classes of the backend modules (`IdentifierArchitectureTest`, ADR-0025). Tooling, build-logic and every
diff --git a/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md b/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
index 7f2cbfba..4e5585d9 100644
--- a/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
+++ b/docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
@@ -46,3 +46,3 @@ version and tags on its own type while the contracts carry no framework at runti
 
-- `ContractsArchitectureTest` in `:architecture-rules` checks the import rules and the allowed configurations in the
+- `ContractsArchitectureTest` in `:backend-rules` checks the import rules and the allowed configurations in the
   contracts build scripts. `check` runs it with every other suite.
diff --git a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
index 7d30f61a..e0eec91b 100644
--- a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
+++ b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
@@ -88,8 +88,8 @@ Ten rules follow.
 - **The submission.** `.github/workflows/dependency-submission.yml` runs on every push to `main` and submits the
-  `runtimeClasspath` of every project of the root build except `:test-support`, `:architecture-rules`, `:code-rules` and
-  `:doctor`, and nothing of the included build `:build-logic`. The plugin also reports the Gradle version that ran the
-  build. The filter is an exclude list, so a new service or library is covered with no edit, and a forgotten new tooling
-  module only adds alerts. The graph reports what ships, so it is filtered no further by group or artifact. Each
-  submitted graph is a snapshot with a job key: the workflow name with the id of the `generate` job, so a rename of
-  either changes it. The workflow also runs for pull requests, which ADR-0057 decides.
+  `runtimeClasspath` of every project of the root build except `:test-support`, `:backend-rules`, `:catalogues`,
+  `:code-rules` and `:doctor`, and nothing of the included build `:build-logic`. The plugin also reports the Gradle
+  version that ran the build. The filter is an exclude list, so a new service or library is covered with no edit, and a
+  forgotten new tooling module only adds alerts. The graph reports what ships, so it is filtered no further by group or
+  artifact. Each submitted graph is a snapshot with a job key: the workflow name with the id of the `generate` job, so a
+  rename of either changes it. The workflow also runs for pull requests, which ADR-0057 decides.
 - **Test libraries stay out.** No test library is on the runtime classpath of a product project, so none ships and none
@@ -162,3 +162,3 @@ Ten rules follow.
   `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependency-graph/sbom --jq '[.sbom.packages[].externalRefs[]?.referenceLocator | select(startswith("pkg:maven/"))] | length'`.
-- `RuntimeClasspathArchitectureTest` of `:architecture-rules` reads the jars on the runtime classpath of the product
+- `RuntimeClasspathArchitectureTest` of `:backend-rules` reads the jars on the runtime classpath of the product
   projects and fails when one holds a test library, whichever dependency brings it. Its list of packages says which
diff --git a/docs/agent-skills-survey.md b/docs/agent-skills-survey.md
index a9fea44a..3516c14c 100644
--- a/docs/agent-skills-survey.md
+++ b/docs/agent-skills-survey.md
@@ -188,3 +188,3 @@ No skill is built for fitness functions. The search found none whose subject the
 is the `moeedhy` assessment above, which lists them as one step of a broad review and is rejected for its licence and
-scripts. The Konsist suites of `:architecture-rules` and `:code-rules` are the fitness functions of this project, and no
+scripts. The Konsist suites of `:backend-rules` and `:code-rules` are the fitness functions of this project, and no
 skill is more specific than that.
diff --git a/docs/tooling.md b/docs/tooling.md
index ff2e0550..3d1d433c 100644
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -117,13 +117,17 @@ or hung run also uploads thread dumps of every JVM, the TestKit daemon logs and
 
-The `architectureTest` suites of `:architecture-rules` and `:code-rules` run from `check` and scan the Kotlin sources of
-the whole repository with Konsist. `:architecture-rules` (`backend/architecture-rules`) holds the DCB rules of the
-backend, among them `ContractsArchitectureTest` (no framework logic in the contracts) and `MessageArchitectureTest`
-(explicit message names and versions, registry tag keys), plus the catalogue generator. `:code-rules`
-(`tooling/code-rules`) holds the repository-wide hygiene rules, among them `TestNamingArchitectureTest` (test suffix per
-suite, block-bodied tests), `ContainerImageArchitectureTest` (no image literals) and `ScopeSanityArchitectureTest`
-(every rule sees the modules it must); `BackendScopeSanityArchitectureTest` does the same for the backend scopes. The
-scanned files are declared task inputs. Two rules read compiled code instead, so the suite of
-`:architecture-rules` builds the backend modules first. `IdentifierArchitectureTest` reads their `main` classes with
-ArchUnit ([ADR-0025](adr/0025-uuidv7-identifiers-from-one-generator.md)), and `RuntimeClasspathArchitectureTest` looks
-for test libraries in the jars that ship
+The `architectureTest` suites of `:backend-rules`, `:catalogues` and `:code-rules` run from `check` and scan the Kotlin
+sources of the repository with Konsist; `./gradlew architectureTest` runs all three. `:backend-rules`
+(`backend/backend-rules`) holds the DCB rules of the backend, among them `ContractsArchitectureTest` (no framework logic
+in the contracts) and `MessageArchitectureTest` (explicit message names and versions, registry tag keys). `:catalogues`
+(`backend/catalogues`) holds the generator of the pages below `docs/catalogues/` and the rules on what they list, which
+read the same literals and tags as the generator. Its `CatalogueArchitectureTest` fails when a committed page is stale,
+when a rejection code is declared twice, is not lower-case kebab-case, does not state its rule or is referenced by no
+test, when a tag of a backend test names no requirement, and when a domain requirement that is marked complete has no
+tagged test. `:code-rules` (`tooling/code-rules`) holds the repository-wide hygiene rules, among them
+`TestNamingArchitectureTest` (test suffix per suite, block-bodied tests), `ContainerImageArchitectureTest` (no image
+literals) and `ScopeSanityArchitectureTest` (every rule sees the modules it must); `BackendScopeSanityArchitectureTest`
+does the same for the backend scopes. The scanned files are declared task inputs. Two rules read compiled code instead,
+so the suite of `:backend-rules` builds the backend modules first. `IdentifierArchitectureTest` reads their `main`
+classes with ArchUnit ([ADR-0025](adr/0025-uuidv7-identifiers-from-one-generator.md)), and
+`RuntimeClasspathArchitectureTest` looks for test libraries in the jars that ship
 ([ADR-0045](adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)).
diff --git a/docs/upstream/0037-axoniq-testcontainer-compile-scope.md b/docs/upstream/0037-axoniq-testcontainer-compile-scope.md
index 3b760a35..6c324861 100644
--- a/docs/upstream/0037-axoniq-testcontainer-compile-scope.md
+++ b/docs/upstream/0037-axoniq-testcontainer-compile-scope.md
@@ -92,3 +92,3 @@ with test scope, or not at all. The POM at its release tag shows it.
 On that release, remove the exclusion and its marker and run
-`./gradlew :architecture-rules:architectureTest --tests '*RuntimeClasspathArchitectureTest'`. It passes when the starter
+`./gradlew :backend-rules:architectureTest --tests '*RuntimeClasspathArchitectureTest'`. It passes when the starter
 brings none of the test libraries any more. On 5.4.3 without the exclusion it fails and names the jars.
````

### Task 3: the unit in the work plan

````diff unit-g12
diff --git a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
index 8f509e04..3a7dcaf4 100644
--- a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
+++ b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@@ -578,7 +578,11 @@ owner; the rules find the same violations, and the generated catalogues did not
   ~0.7M.
 
-**G12. Quick: Split :architecture-rules into :backend-rules and :catalogues** — `settings.gradle.kts`, module build
-scripts, `qodana.yaml`, coverage rules, CI commands, ADRs, map documents **[map]**, skills. Depends on G4, G11, E5
-(repository root), E6 (Qodana list). Size L. Label (settings.gradle.kts, qodana.yaml, ci.yml). Qodana. ~0.9M.
+**G12. Quick: Split :architecture-rules into :backend-rules and :catalogues** — done on 2026-12-31: quick task
+261230-tgn moved the rules to `:backend-rules`, which has only an `architectureTest` suite, and the generator with its
+tests to `:catalogues`; every test runs as before, and the generated catalogues did not change.
+
+- `settings.gradle.kts`, module build scripts, `qodana.yaml`, coverage rules, CI commands, ADRs, map documents
+  **[map]**, skills. Depends on G4, G11, E5 (repository root), E6 (Qodana list). Size L. Label (settings.gradle.kts,
+  qodana.yaml, ci.yml). Qodana. ~0.9M.
 
 ### Stage H. CI cache and investigations
````

### Task 3: the end of the closed todo

````markdown outcome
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
````

### Task 3: the files that keep the old name

````text history
.planning/notes/2026-12-20-adr-0029-audit-decisions.md
.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
docs/adr/0009-repository-layout-and-project-naming.md
docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
docs/agent-skills-survey.md
docs/upstream/0035-detekt-plugin-default-language-version.md
````
</texts>

<tasks>

<task type="tracer">
  <name>Task 1: Two modules build, and every rule and test runs in the module it belongs to</name>
  <files>backend/backend-rules/**, backend/catalogues/**, backend/architecture-rules/** (gone), settings.gradle.kts, build.gradle.kts, qodana.yaml, .github/workflows/dependency-submission.yml, governance/latin-script-allowlist.txt, governance/governed-paths.txt, gradle/libs.versions.toml, tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt</files>
  <read_first>backend/architecture-rules/build.gradle.kts in full; settings.gradle.kts in full; the sections "Decisions of this plan" and "Governed files" above; .claude/skills/verify-before-commit/SKILL.md</read_first>
  <precondition>`git rev-parse HEAD:backend` prints cdf062bef97ae1d3e27191cb76cbf4bd91292119 and `git rev-parse HEAD:tooling` prints f0879e7423328748a8852feaf53c76dc98246ac2, so the sources are the ones the texts were made for. `docker info` succeeds, because the build starts containers.</precondition>
  <action>
    Take all blocks out of this plan as `<texts>` says; Tasks 2 and 3 use the same files. Run the block move with bash.
    It uses no git command and touches no governed file. Then apply the block code with `git apply`.

    Make the changes of the block governed with the Edit tool, file by file, in the order of the block. When the author
    declines one, stop and report.

    When a patch is refused or a precondition does not hold, stop and report instead of editing by hand.

    Stage with `git add -u` and `git add backend`, and look at `git status`: git must show 29 renames, one new file
    (`backend/catalogues/build.gradle.kts`) and nine modified files, and nothing below `.planning/`.

    Run the Gradle and lint commands of verify on the content you commit, one at a time. The generator runs before the
    build, because it writes pages that the suites read. The build is the whole one, because the settings script, the
    root build script and the version catalog changed. Give it a timeout of 1800000 ms.

    Commit as `refactor(backend): split the architecture rules into backend rules and catalogues`, with the trailer that
    the attribution reminder of your own session gives.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :catalogues:generateCatalogues --rerun --console=plain</automated>
    <automated>git diff --exit-code HEAD -- docs/catalogues</automated>
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <automated>python3 "${TMPDIR:-/tmp}/261230-tgn/count" | diff "${TMPDIR:-/tmp}/261230-tgn/tests" - # 26 classes, 198 tests, each in its module</automated>
    <automated>mise x -- scripts/lint.sh actionlint zizmor editorconfig reuse typos latin-script link-anchors</automated>
    <automated>test "$(git rev-parse HEAD:backend)" = 15fab1bc9f889c4321a5bf9b2bb8a9420b3d3269 && test "$(git rev-parse HEAD:tooling)" = 720db8a7a19b50b25659d86e37a7c6257f0b55da # after the commit: the committed sources are the ones that were proven</automated>
    <automated>git apply -R --check "${TMPDIR:-/tmp}/261230-tgn/governed" # the governed files are as the plan writes them</automated>
  </verify>
  <done>`./gradlew projects` lists `:backend-rules` and `:catalogues` and no `:architecture-rules`. The build passes,
  the 198 tests ran in their modules, and the pages have no diff.</done>
</task>

<task type="auto">
  <name>Task 2: Every live text names the module that owns the thing now</name>
  <files>docs/adr/0009-repository-layout-and-project-naming.md, docs/adr/0010-test-levels-as-jvm-test-suites.md, docs/adr/0025-uuidv7-identifiers-from-one-generator.md, docs/adr/0026-one-narrow-decision-model-per-slice.md, docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md, docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md, docs/tooling.md, docs/agent-skills-survey.md, docs/upstream/0037-axoniq-testcontainer-compile-scope.md, .claude/skills/verify-before-commit/SKILL.md, .planning/codebase/{ARCHITECTURE,CONCERNS,CONVENTIONS,STACK,STRUCTURE,TESTING}.md, .claude/CLAUDE.md, five pending todos of .planning/todos/pending/</files>
  <read_first>docs/adr/0009-repository-layout-and-project-naming.md in full; .claude/skills/write-codebase-map/SKILL.md; the list "These keep the old name" above</read_first>
  <action>
    Apply the block documents with `git apply`. When it is refused, stop and report.

    Read ADR-0009 once from start to end. It must describe both modules where it described one, and give the reason of
    the split only in its last update note.

    Generate CLAUDE.md with
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`, run in
    the root of your checkout. In planning nine of its old lines changed: eight about Konsist, the scopes, the generator
    or the architecture rules, and the empty line below the component table, which the generator drops. When another
    line changes, find out why before you commit. Never edit a generated section by hand.

    Commit as `docs: name the backend rules and the catalogues where the architecture rules stood`, with the same
    trailer.
  </action>
  <verify>
    <automated>git apply -R --check "${TMPDIR:-/tmp}/261230-tgn/documents" # the texts are as the plan writes them</automated>
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh typos vale editorconfig skill-mapping claude-md claude-md-citations link-cycles link-anchors</automated>
  </verify>
  <done>The records, the tooling page, the skill, the map with `.claude/CLAUDE.md` and the pending todos name
  `:backend-rules` or `:catalogues`, whichever owns the thing, and every link resolves.</done>
</task>

<task type="auto">
  <name>Task 3: The todo is closed, and every gate passes on the committed tree</name>
  <files>.planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/completed/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md</files>
  <read_first>.planning/todos/pending/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md; units G11 and G12 of the work plan note</read_first>
  <action>
    Apply the block unit-g12 with `git apply`.

    Close the todo with the GSD verb from the root of the checkout: `node
    /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete
    2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md`. The verb moves the file and writes
    `completed` and `status`; do neither by hand. Append the block outcome to the moved file after an empty line. When
    the verb wrote another date than 2026-12-31, use that date in the outcome, in unit G12, and in ADR-0009 in its
    front matter, its Layout bullet and its last update note. The verb stages nothing, so stage the deleted
    and the new path of the todo. Leave `.planning/STATE.md` alone.

    Commit as `docs(planning): close the split of the architecture rules`, with the same trailer.

    Run the verify commands on the clean committed tree, the lint and Qodana with a timeout of 1800000 ms. Qodana runs
    once, because Kotlin and Gradle files changed. Fix a finding at its cause, commit, and repeat the build and the
    command that found it. After such a fix the tree IDs of Task 1 no longer match; say so in the summary. Remove
    `${TMPDIR:-/tmp}/261230-tgn` when all commands passed. Push nothing: the orchestrator ships the branch.
  </action>
  <verify>
    <automated>t=2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md; grep -q '^status: completed$' ".planning/todos/completed/$t" && grep -q '^## Outcome$' ".planning/todos/completed/$t" && test ! -e ".planning/todos/pending/$t"</automated>
    <automated>grep -c '^\*\*G12\. .*— done on ' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md # unit G12 marked done [HEAD=0 EXPECT==1]</automated>
    <automated>git grep -lE '[:/`]architecture-rules|courses[./]architecture([./`]|$)' -- . ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/debug' ':!.planning/todos/completed' ':!.planning/STATE.md' | diff "${TMPDIR:-/tmp}/261230-tgn/history" - # only the six texts of an earlier date keep the old name; an empty answer of git fails too</automated>
    <automated>scripts/qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>The todo lies in completed with its outcome, unit G12 has the done mark in the form of the other units, Qodana
  reports no problem and the whole lint passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high. The change moves tests and a generator that ship nowhere. No production
class of a service changes.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Contributor -> `main` | The rules decide which code reaches `main`. A rule that stops running lets a violation through |
| Build -> dependency graph of GitHub | The submitted projects decide which advisories raise an alert |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261230-tgn-01 | Tampering | A rule or test gets lost in the move, or a suite is not wired into `check`, and the build stays green | medium | mitigate | Task 1 compares the tests that ran with the block `tests`, class by class and module by module. The planted violations fail the same 36 rules as before |
| T-261230-tgn-02 | Tampering | A scope no longer sees a module, so a rule passes a violation: the command service imports a class of `:catalogues` | medium | mitigate | `supportModules()` and its sanity test name both modules, and the planted import is reported |
| T-261230-tgn-03 | Information Disclosure | A service that ships leaves the submitted graph through a wrong exclude pattern, so its advisories raise no alert | medium | mitigate | The pattern was matched against the projects of the build and submits the same seven as before. The orchestrator reads the SBOM after the merge |
| T-261230-tgn-04 | Elevation of Privilege | A governed file changes without the author | medium | mitigate | No governed file moves. The six edits go through the Edit tool, whose hook asks the author, and the pull request needs the label |
| T-261230-tgn-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing and adds no dependency from outside the build |
</threat_model>

<verification>
- `./gradlew build` passes with the two modules (Task 1).
- The 198 tests ran, each class with its count in its module (Task 1, blocks `count` and `tests`).
- The generator leaves no diff (Task 1).
- The committed sources are the ones whose rules were compared with planted violations (Task 1, tree IDs).
- The records, links and generated sections are consistent (Task 2, `checkAdrs`, `checkUpstreamRecords`, lint).
- Only the texts of an earlier date keep the old name (Task 3, block `history`).
- Qodana reports no problem, and `scripts/lint.sh` passes every step on the committed tree (Task 3).
</verification>

<success_criteria>
- Who looks for a rule about the structure of the backend finds it in `:backend-rules`. Who changes a catalogue page
  finds all of it in `:catalogues`, with the rules on what the page lists.
- Every rule and test runs as before, and the generated pages are the same.
- The todo is completed, and unit G12 is marked done.
</success_criteria>

<output>
Create `.planning/quick/261230-tgn-split-architecture-rules-into-backend-ru/261230-tgn-SUMMARY.md` when done. It holds
the Verification list of verify-before-commit section 7, the printed tests of Task 1, the block "After the merge, for
the orchestrator" with anything that changed in it, and every deviation from this plan. The orchestrator commits it.
</output>