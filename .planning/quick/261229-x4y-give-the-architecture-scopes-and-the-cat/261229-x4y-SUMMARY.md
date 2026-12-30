---
phase: quick-261229-x4y
plan: 01
subsystem: testing
tags: [konsist, architecture-rules, catalogues, kotlin]

requires: []
provides:
  - ArchitectureScopes owns the backend test suites, the scopes of the contracts and the relative path
  - One owner for each shared piece of the catalogue package (PageOrigin, isTest, levels, stability sentence)
affects: [split of :architecture-rules into :backend-rules and :catalogues]

actuals:
  tokens: 20186
  tasks: 3
  commits: 3

commits: 3
plan_head_before: 3b4442d9dfb3c5c200d2ba3742afa4a82bafe084
plan_head_after: 025de54b2059205c2929b906b67cee6f68674a14

tech-stack:
  added: []
  patterns:
    - What the rules and the catalogue generator both read lives in :code-rules

key-files:
  created:
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/TestFunctions.kt
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/PageOrigin.kt
  modified:
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
    - docs/adr/0009-repository-layout-and-project-naming.md

key-decisions:
  - "The scopes of the contracts and the backend test suites are owned by ArchitectureScopes, because the catalogue generator reads them too"
  - "BackendScopes owns only what nothing but the backend rules reads (ADR-0009, updated)"

requirements-completed: [TEST-15, INFRA-02]

coverage:
  - id: D1
    description: "The backend test suites, the scopes of the contracts and the relative path stand once, and every rule reads them there"
    requirement: "TEST-15"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew :architecture-rules:check :code-rules:check :koverVerify :checkCoverageTiers spotlessCheck"
        status: pass
    human_judgment: false
  - id: D2
    description: "The rules find the same violations as at the base, and a new backend suite is one entry of suiteSuffixes"
    requirement: "TEST-15"
    verification:
      - kind: other
        ref: "prove.sh of the plan, base dcecc4a4, head 025de54b"
        status: pass
    human_judgment: false
  - id: D3
    description: "The generator refuses a RejectionCode KDoc that does not say how stable a code is"
    requirement: "TEST-15"
    verification:
      - kind: unit
        ref: "CatalogueArchitectureTest#a rejection code class that promises nothing about its codes fails the generator"
        status: pass
    human_judgment: false
  - id: D4
    description: "The generated catalogue pages are byte-identical"
    requirement: "TEST-15"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew :architecture-rules:generateCatalogues && git diff --exit-code -- docs/catalogues"
        status: pass
    human_judgment: false
  - id: D5
    description: "ADR-0009, the codebase map, the work plan note and the todo of the split say where the owners are"
    requirement: "INFRA-02"
    verification: []
    human_judgment: true
    rationale: "ADR-0009 changes the rule on which module owns a table; no check judges the wording of that rule"

duration: 32min
completed: 2026-12-30
status: complete
---

# Quick task 261229-x4y: Owners of the scopes and the catalogue pieces Summary

**The backend test suites, the contracts scopes, the relative paths and each shared piece of the catalogues now have one
owner, and the architecture rules report the same findings as before.**

## Performance

- **Duration:** 32 min
- **Started:** 2026-12-29T23:55:13Z
- **Completed:** 2026-12-30T00:27:36Z
- **Tasks:** 3 of 3
- **Files changed:** 26

## Accomplishments

- `ArchitectureScopes` owns the backend test suites, the scopes of the contracts and the relative path. The level names
  of the catalogue come from the same suite map.
- `PageOrigin`, `TestFunctions.kt` and the KDoc of `RejectionCode` own what the catalogue files repeated.
- Planted violations fail 35 rules at the base and at the head with the same findings. A new suite is one edit.
- `docs/catalogues` did not change.
- ADR-0009, two map documents, unit G11 of the work plan and the todo of the split follow. Both todos are closed.

## Task Commits

1. **Task 1: ArchitectureScopes owns the suites, the contracts scopes and the relative path** - `1add65ed` (refactor)
2. **Task 2: Each shared piece of the catalogue package has one owner** - `ac3257c2` (refactor)
3. **Task 3: The records follow and the todos close** - `025de54b` (docs)

## Departures from the todos

- The todo of the catalogue package wanted the scopes in `BackendScopes`. The directory and the scopes of the contracts
  are in `ArchitectureScopes` instead, because the generator reads them too and the split in G12 would have to move them
  again. This changes a rule of ADR-0009: a module no longer owns every table its rules check, but only what nothing but
  its rules reads.
- `isTest` is in `:code-rules` and not in the catalogue package, because a rule there held a third copy.
- The note of a generated page is in `PageOrigin.kt` and not in `GenerateCatalogues.kt`, which reads both catalogues.

## Decisions Made

None beyond the plan.

## Deviations from Plan

No code or text differs from the plan: S1, S2 and S3 applied as they stand, and no auto-fix was needed. The runs differ
in two ways:

- Every Gradle call of the executor got `--no-watch-fs`, as the dispatch asked.
- After tasks 1 and 2 had passed their checks from the build cache, both architecture suites ran again with `--rerun`.

## TDD Evidence

- Task 1: with only the new sanity test applied, `:code-rules:compileArchitectureTestKotlin` failed on the unresolved
  `backendTests`, `contracts` and `CONTRACTS_ROOT`.
- Task 2: with only the new test applied, `:architecture-rules:compileArchitectureTestKotlin` failed on the unresolved
  `stability` and on the old signature of `render`.
- Not repeated here: the plan's trial that the new test fails on a `stability` without the refusal.

## Verification

Each Gradle command ran as `mise x -- ./gradlew <tasks> --no-watch-fs --console=plain`. A commit named for a run before
that commit means the run was on exactly the content then committed.

| Command | Result | Commit |
| ------- | ------ | ------ |
| `:architecture-rules:generateCatalogues`, then `git diff --exit-code -- docs/catalogues` | `BUILD SUCCESSFUL`, no difference | `1add65ed` |
| `:architecture-rules:check :code-rules:check :koverVerify :checkCoverageTiers spotlessCheck` | `BUILD SUCCESSFUL`; 95 and 50 architecture tests, none failed | `1add65ed` (before and after the commit) |
| `:architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun` | `BUILD SUCCESSFUL` | content of `1add65ed` |
| `:architecture-rules:generateCatalogues`, then `git diff --exit-code -- docs/catalogues` | `BUILD SUCCESSFUL`, no difference | content of `ac3257c2` |
| `:architecture-rules:check :code-rules:check :koverVerify :checkCoverageTiers spotlessCheck` | `BUILD SUCCESSFUL`; 96 and 50 architecture tests, none failed | content of `ac3257c2` |
| `:architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun` | `BUILD SUCCESSFUL` | content of `ac3257c2` |
| `:architecture-rules:architectureTest :code-rules:architectureTest checkAdrs spotlessCheck` | `BUILD SUCCESSFUL`; the suites were up to date | content of `025de54b` |
| `bash "${TMPDIR:-/tmp}/261229-x4y-proof/prove.sh" "$PWD" "$(git merge-base HEAD origin/main)"` | exit 0 | `025de54b` |
| `scripts/qodana.sh` | exit 0, 0 problems, printed HEAD `025de54b` | `025de54b` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 18 of 18 steps passed | `025de54b` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0, 116 passed, 0 failed | `025de54b` |

Output of `prove.sh`:

```text
base: 35 rules fail
head: 35 rules fail
The findings are the same
A new suite is one entry of suiteSuffixes
```

`failures.py`, run on the passing checkout, exits 1 and names the module that reports no failed rule.

## Acceptance greps

| Check | Expected | Found |
| ----- | -------- | ----- |
| `TEST_SOURCE_SETS` or `relativize` in the sources of `:architecture-rules` | 0 | 0 |
| `BackendScopes` in the catalogue package | 0 | 0 |
| Origin phrases in `main` of `:architecture-rules` | 2, in `PageOrigin.kt` | 2, in `PageOrigin.kt` |
| Tracked paths of the two todos | both under `completed/` | both under `completed/` |
| The old ID pattern in `TESTING.md` | 0 | 0 |
| G11 line of the work plan note cites the task | 1 | 1 |

## Gap closure after the first verification

The verifier found one gap and three places to correct. Commit `30913456` closes them:

- **Gap.** `stability()` took whatever the second paragraph of the KDoc of `RejectionCode` says. With the promise
  deleted, the next paragraph went to the page of the rejection codes. The generator now refuses a second paragraph that
  does not start with "A code", and the test has that case.
- **Sanity tests.** Their KDoc and ADR-0009 said that every scope is checked, but four were not: `tooling()`,
  `contractsProduction()`, `eventsProduction()` and `supportModules()`. Each has a test now, so an empty scope no longer
  lets a rule pass silently.
- **Test functions.** `EventModelPageArchitectureTest` keeps a wider list than `isTest`, because a page may also cite a
  repeated test or a test factory, and a comment says so. ADR-0009 names `TestFunctions.kt`.
- **Left as it is.** `CommandContractArchitectureTest` builds the scope of the commands module itself, because it is the
  only reader of that scope.

`docs/catalogues` did not change. After the fix `:architecture-rules:check :code-rules:check :koverVerify
:checkCoverageTiers checkAdrs spotlessCheck` passed on that commit, and `scripts/qodana.sh` reported 0 problems.

## Issues Encountered

None.

## Left for the orchestrator

- `.planning/STATE.md` still links both closed todos under `todos/pending/`.
- `origin/main` moved to `c3c22b3f` (#378, the Vale update in `mise.toml` and `mise.lock`) while this task ran. It
  touches no file of this task, and the lint above ran with the Vale of this branch.

## Next Phase Readiness

The split of `:architecture-rules` finds every shared piece in `:code-rules` or in the catalogue package, and its todo
says so.

---
*Quick task: 261229-x4y*
*Completed: 2026-12-30*

## Self-Check: PASSED

The created files and the three task commits exist.
