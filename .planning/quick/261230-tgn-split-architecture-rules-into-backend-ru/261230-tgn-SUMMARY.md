---
phase: quick-261230-tgn
plan: 01
subsystem: testing
tags: [gradle, konsist, archunit, modules, catalogues]

requires: []
provides:
  - ":backend-rules holds the architecture rules of the backend, with only an architectureTest suite"
  - ":catalogues holds the generator of docs/catalogues/*.md with its tests"
  - ":architecture-rules is gone"
affects: [dependency-submission, qodana, codebase-map]

actuals:
  tokens: 36361
  tasks: 3
  commits: 4
commits: 4
plan_head_before: 43885383bce5b2bb5ab4827b35cdb5d0b390b19b
plan_head_after: 0fa69f680f04f43f2fe8c7a3794b6b11c0b65bdd

tech-stack:
  added: []
  patterns:
    - "A module without main sources drops the self-dependency that courses.test-suites adds to each suite"

key-files:
  created:
    - backend/catalogues/build.gradle.kts
    - .planning/todos/completed/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md
  modified:
    - backend/backend-rules/build.gradle.kts
    - settings.gradle.kts
    - qodana.yaml
    - .github/workflows/dependency-submission.yml
    - governance/latin-script-allowlist.txt
    - docs/adr/0009-repository-layout-and-project-naming.md

key-decisions:
  - "The Qodana finding on the empty main module is fixed in the build script of :backend-rules, not in the governed convention courses.test-suites"

requirements-completed: [TEST-11, TEST-15]

coverage:
  - id: D1
    description: "The build has :backend-rules and :catalogues, no :architecture-rules, and passes"
    verification:
      - kind: other
        ref: "./gradlew build --console=plain --no-watch-fs on the content of 0fa69f68"
        status: pass
    human_judgment: false
  - id: D2
    description: "The 198 tests of the rule modules run: 79 in :backend-rules, 34 in :catalogues, 85 in :code-rules, each class with its count"
    requirement: "TEST-11"
    verification:
      - kind: other
        ref: "block count of the plan, diffed against block tests"
        status: pass
    human_judgment: false
  - id: D3
    description: "The rules find what they found before"
    verification:
      - kind: other
        ref: "tree IDs of backend and tooling at 8dddb77d equal the ones of the plan"
        status: pass
    human_judgment: true
    rationale: "The planted violations were run at planning time, not repeated during execution; the later fix changes only the build script of :backend-rules"
  - id: D4
    description: "generateCatalogues writes the committed pages without a diff"
    requirement: "TEST-15"
    verification:
      - kind: other
        ref: "./gradlew :catalogues:generateCatalogues --rerun, then git diff --exit-code HEAD -- docs/catalogues"
        status: pass
    human_judgment: false
  - id: D5
    description: "The support module scope holds both new modules, so the command service can import neither"
    verification:
      - kind: unit
        ref: "BackendScopeSanityArchitectureTest and SliceArchitectureTest of :backend-rules"
        status: pass
    human_judgment: false
  - id: D6
    description: "A forgotten entry for a new module fails the build in the Qodana exclude list and the production class list"
    verification:
      - kind: other
        ref: "checkQodanaConfiguration and IdentifierArchitectureTest pass with both entries"
        status: pass
    human_judgment: true
    rationale: "The failure on a missing entry was tried at planning time, not repeated during execution"
  - id: D7
    description: "Neither module is in the submitted dependency graph or in the aggregated coverage"
    verification:
      - kind: other
        ref: "git apply -R --check of the block governed"
        status: pass
    human_judgment: true
    rationale: "The submitted graph can be read only after the workflow ran on the merge commit"
  - id: D8
    description: "Every live text names the owner now; texts of an earlier date keep the old name"
    verification:
      - kind: other
        ref: "git grep for the old name, diffed against the block history"
        status: pass
    human_judgment: false
  - id: D9
    description: "The todo is completed, unit G12 has the done mark, Qodana and the whole lint pass"
    verification:
      - kind: other
        ref: "scripts/qodana.sh and scripts/lint.sh on 0fa69f68"
        status: pass
    human_judgment: false

duration: 66min
completed: 2026-12-31
status: complete
---

# Quick task 261230-tgn: split :architecture-rules into :backend-rules and :catalogues

**`:backend-rules` holds the rules about the structure of the backend, `:catalogues` holds the generator of the catalogue pages with its tests, and `:architecture-rules` is gone.**

## Performance

- **Duration:** 66 min
- **Started:** 2026-12-31T01:02:04Z
- **Completed:** 2026-12-31T02:08:48Z
- **Tasks:** 3 of 3
- **Files:** 64 changed (30 renames, 1 added, 33 modified)

## Task Commits

1. **Task 1: two modules build, each rule and test in its module** - `8dddb77d` (refactor)
2. **Task 2: every live text names the owning module** - `d69889aa` (docs)
3. **Task 3: the todo is closed** - `062b1807` (docs)
4. **Task 3, fix of the Qodana finding** - `0fa69f68` (fix)

The tracer gate after Task 1 ran again on `8dddb77d` (generator, build, test count) and passed.

## Deviations from Plan

**1. [Rule 3 - Blocking] Qodana reported an unnecessary module dependency**

- **Found during:** Task 3, Qodana on `062b1807`: exit 255, 1 problem, `UnnecessaryModuleDependencyInspection`,
  module `backend-rules.architectureTest` does not depend on module `backend-rules.main`.
- **Cause:** `courses.test-suites` adds `implementation(project())` to every suite, and `:backend-rules` is the first
  module with a suite that runs tests and no `main` sources. Planning did not run Qodana.
- **Fix:** `backend/backend-rules/build.gradle.kts` removes that one self-dependency from
  `architectureTestImplementation` with `withDependencies`. No suppression, no change of a gate.
- **Not taken:** a change of `courses.test-suites`, a governed path outside the six of the plan; and `BackendScopes`
  back in `main`, which reverses a decision of the plan.
- **Effect:** `git rev-parse HEAD:backend` is now `be6e9b1c26bc6e885708eb2b7ff7be6ef2614d06`, no longer
  `15fab1bc9f889c4321a5bf9b2bb8a9420b3d3269`. `HEAD:tooling` still matches. Qodana ran twice instead of once, and the
  build and the lint ran again.
- **Committed in:** `0fa69f68`

**Total deviations:** 1 (blocking).

## Verification

Gradle calls ran through `mise x --` with `--console=plain --no-watch-fs`, one build at a time. A check before a commit
ran on the staged content of that commit.

| Command | Result | Commit |
|---|---|---|
| `./gradlew :catalogues:generateCatalogues --rerun`; `git diff --exit-code HEAD -- docs/catalogues` | BUILD SUCCESSFUL, no diff | `8dddb77d` |
| `./gradlew build` | BUILD SUCCESSFUL in 11m 19s | `8dddb77d` |
| `./gradlew :backend-rules:architectureTest --rerun :catalogues:architectureTest --rerun :catalogues:test --rerun :code-rules:architectureTest --rerun :code-rules:test --rerun` | BUILD SUCCESSFUL | `8dddb77d` |
| `python3 -I <count> \| diff - <tests>` | no diff, 26 classes, 198 tests | `8dddb77d`, `0fa69f68` |
| `scripts/lint.sh actionlint zizmor editorconfig reuse typos latin-script link-anchors` | 7 passed | `8dddb77d` |
| `git apply -R --check <governed>` | pass | `8dddb77d`, `0fa69f68` |
| `./gradlew projects` | lists `:backend-rules`, `:catalogues`, no `:architecture-rules` | `8dddb77d` |
| `git apply -R --check <documents>` | pass | `d69889aa` |
| `./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck architectureTest` | BUILD SUCCESSFUL | `d69889aa` |
| `scripts/lint.sh typos vale editorconfig skill-mapping claude-md claude-md-citations link-cycles link-anchors` | 8 passed, Vale 0 errors | `d69889aa` |
| Todo grep, G12 count (1), old-name `git grep` against `history` | pass | `062b1807`, `0fa69f68` |
| `scripts/qodana.sh` | exit 255, 1 problem (deviation 1) | `062b1807` |
| `scripts/lint.sh --skip shell-tests-and-isolation`; `scripts/lint.sh shell-tests-and-isolation` | 19 passed; 1 passed | `062b1807` |
| `./gradlew build` (includes `koverVerify`, `checkCoverageTiers`, `checkQodanaConfiguration`) | BUILD SUCCESSFUL | `0fa69f68` |
| `./gradlew :backend-rules:architectureTest --rerun` | BUILD SUCCESSFUL | `0fa69f68` |
| `scripts/qodana.sh` | exit 0, 0 problems, analysed HEAD `0fa69f68` | `0fa69f68` |
| `scripts/lint.sh --skip shell-tests-and-isolation` | 19 passed | `0fa69f68` |
| `scripts/lint.sh shell-tests-and-isolation` | 1 passed | `0fa69f68` |

No test failed or timed out.

## Tests that ran (Task 1)

```text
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
```

Other modules, by their result files: `:command-service` 243 (199 `test`, 13 `componentTest`, 31 `integrationTest`),
`:contracts-kernel` 125, `:serialization-jackson` 40 and `:test-support` 4, all taken from the build cache because their
inputs did not change; `build-logic` functional tests 344, executed.

## Issues Encountered

- The first build took the results of the moved test tasks from the build cache, so those suites ran again with
  `--rerun` before the count counted.
- The `claude-md` lint step used the GSD installation of the main checkout, read only, as the script does in a worktree.

## Known Stubs

None.

## After the merge, for the orchestrator

- `.planning/STATE.md`: the row of the todo and the row of this quick task.
- The filter of the submission changed, so read the SBOM as the Confirmation of ADR-0045 says, once the workflow ran on
  the merge commit: no `com.lemonappdev` and no `com.tngtech.archunit` package.
- Unchanged from the plan, for the pull request: six governed files changed, so it needs the label
  `governance-approved`.

## Next Phase Readiness

Ready to ship. Nothing was pushed, and `STATE.md` and `ROADMAP.md` were not touched.

## Self-Check: PASSED

The commits `8dddb77d`, `d69889aa`, `062b1807` and `0fa69f68` are ancestors of HEAD, the created files exist and
`backend/architecture-rules` does not.
