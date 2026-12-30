---
phase: quick-261229-x4y
verified: 2026-12-30T09:00:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261229-x4y-give-the-architecture-scopes-and-the-cat/261229-x4y-PLAN.md"
  - ".planning/quick/261229-x4y-give-the-architecture-scopes-and-the-cat/261229-x4y-SUMMARY.md"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/BackendScopeSanityArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CommandContractArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/DiagnosticsIsolationArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventsPackageArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt"
  - "backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt"
  - "backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/PageOrigin.kt"
  - "backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt"
  - "backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt"
  - "docs/adr/0009-repository-layout-and-project-naming.md"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ScopeSanityArchitectureTest.kt"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt"
  - "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt"
  - "tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/TestFunctions.kt"
covered_digest: "v4:sha256:e79f0fa6dedc976d3f9d7646c0ab66f98777d538a24a3dc0b3feca5a91935629"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 7/8
  gaps_closed:
    - "A KDoc of RejectionCode without the paragraph that holds the stability promise fails the generator"
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-x4y: Verification Report

**Goal:** every architecture scope and every shared piece of the catalogue package has one owner, the generated
catalogues stay byte-identical, and every architecture rule still finds what it found before.

**Verified:** HEAD `e0b19e07` of `gsd/phase-4-scope-owners` against base `dcecc4a4`

**Status:** passed

**Re-verification:** Yes, after commit `30913456`

The gap and the warnings W1 to W3 of the first verification (on `2621f244`) are closed.

## Observable truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `ArchitectureScopes` owns the backend suites, the contracts scopes and the relative path | VERIFIED | Searched both modules: one `relativize`, one suite map, one contracts and one contracts production scope. See W4 on the commands scope. |
| 2 | A new backend suite is one entry of `suiteSuffixes` | VERIFIED | Added `soakTest` with a tagged test in `serialization-jackson`; the page listed `soak: [VfySoakTest: a soak rule]`. |
| 3 | Planted violations fail the same rules with the same findings | VERIFIED | Own plants: 20 rules fail at base and at head, and `diff` of the findings is empty after the one wanted change (no leading slash in the misplaced-message text). |
| 4 | The two moved scopes hold their sources, and the sanity tests prove it | VERIFIED | Emptied `contracts()`, `backendTests()` and dropped `integrationTest`; `ScopeSanityArchitectureTest` failed each time. |
| 5 | Each shared piece of the catalogue files is written once | VERIFIED | `PageOrigin`, `LEVELS` and `isTest` have one definition each; the two literal notes in the test are expectations. |
| 6 | The stability sentence comes from the KDoc, and a KDoc without its paragraph fails the generator | VERIFIED | Promise deleted from `Rejection.kt`: `generateCatalogues` fails and says what the second paragraph has to be. |
| 7 | `generateCatalogues` leaves `docs/catalogues` byte-identical | VERIFIED | Same SHA-256 as base after a rerun, and again after deleting both pages and regenerating without the build cache. |
| 8 | The catalogue package reads nothing of `BackendScopes`, and the split todo says what it has to know | VERIFIED | No import of `BackendScopes` under `catalogue/`; the statements of the todo match the code. |

**Score:** 8/8

## Gap closure

- With the promise paragraph deleted in a scratch clone, `generateCatalogues` fails with "The second paragraph of the
  KDoc of RejectionCode has to say how stable a code is and to start with \"A code\", ...".
- With the old condition (`promise.isNotBlank()`) put back, the test fails on its new case, "another second paragraph"
  (21 run, 1 failed).
- W1 and W2: each of the four scopes, emptied, makes its new test fail: `tooling()`, `contractsProduction()`,
  `eventsProduction()` and `supportModules()`.
- The KDoc of `BackendScopeSanityArchitectureTest`, `ScopeSanityArchitectureTest` and `BackendScopes` and ADR-0009 are
  now true: all eight scopes of `ArchitectureScopes` and all scopes and the module directory of `BackendScopes` have a
  test in the sanity test of their object.
- W3: a comment at `TEST_FUNCTION_ANNOTATIONS` says why the list is wider, and ADR-0009 names `TestFunctions.kt`.
- W4 stays: the summary gives the reason, one reader of the commands scope.

## Planted violations (first verification, `2621f244`)

Own plants, not those of `plant.py`, gave 20 failed rules at base and at head: events (permissive types, golden file,
catalogue), command contracts, contracts, slices, messages, diagnostics, rule tags, catalogue and event model pages.
The production code of the rules has since changed only in `stability()`.

## Empty-scope trials

| Scope emptied or narrowed | Failed tests | Noticed by | Head |
|---------------------------|--------------|------------|------|
| `tooling()` | 1 | its new sanity test | `e0b19e07` |
| `contractsProduction()` | 11 | its new sanity test, Contracts, Catalogue | `e0b19e07` |
| `eventsProduction()` | 5 | its new sanity test, EventsPackage, GoldenFile | `e0b19e07` |
| `supportModules()` | 2 | its new sanity test, Slice | `e0b19e07` |
| `contracts()` | 39 | sanity tests and rules | `2621f244` |
| `backendTests()` | 12 | sanity test, RuleTag, Catalogue | `2621f244` |
| `backendTests()` without `integrationTest` | 5 | both sanity tests of the suites, pages | `2621f244` |
| commands scope of `CommandContractArchitectureTest` | 3 | the rules themselves (`strict`) | `2621f244` |

With `integrationTest` dropped from `backendTests()`, a planted untagged integration test passes the tag rule silently,
and only the two sanity tests go red.

## stability()

With the `require` removed, the refusal test failed (first verification). A missing KDoc, a one-paragraph KDoc and
another second paragraph are refused.

## Artifacts and links

| Item | Status |
|------|--------|
| `ArchitectureScopes.kt`, `TestFunctions.kt`, `PageOrigin.kt`, `ScopeSanityArchitectureTest.kt` | VERIFIED, used |
| `RuleCatalogue` to `ArchitectureScopes` (`LEVELS`, `backendTests()`) | WIRED |
| `RejectionCatalogue.stability()` to the KDoc of `RejectionCode` | WIRED, guarded |
| `RuleTagArchitectureTest` reads names from `TestFunction.declaration` | WIRED |

The dropped sentence of the KDoc of `RuleCatalogue` about `KotlinCodeView` was right to go: the object no longer calls
it. Tags and function names now come from Konsist declarations, and the one text read moved to `isNamedInProse`, whose
KDoc says so.

"Departures from the todos" names every departure: the scopes in `ArchitectureScopes`, `isTest` in `:code-rules`, and
`PageOrigin.kt`. The remaining items of both todos are done as written.

Requirements TEST-15 and INFRA-02: nothing in the change weakens them.

## Warnings

None open. W1 to W3 are closed, and W4 is kept with its reason.

## ADR-0029 questions over the whole artifacts

| Question | Answer |
|----------|--------|
| 1, one purpose | yes |
| 2, one owner | yes; the wider list of the page test is a different question and says so. `TestNamingArchitectureTest` repeats the two annotations of `isTest` in its KDoc (info). |
| 3, one-way links | yes; the catalogue reads the contracts and nothing of the backend rules |
| 4, names | yes |
| 5, place | yes; W4 is kept |

## Notes (info)

- `.planning/codebase/STRUCTURE.md:100` lists what `:code-rules` shares without `TestFunctions.kt`. It waits for the
  refresh of the codebase map at the start of phase 4. The gap of `ARCHITECTURE.md` is named in the split todo.
- `.planning/STATE.md` still links both todos under `pending/`. This is the next step of the orchestrator.
- At the first verification `origin/main` was two commits ahead (#378, #379), with no changed file in common.

## Ownership rule of ADR-0009

The plan marks it for a human (D5): a module owns only what nothing but its own rules reads. The orchestrator says that
the pull request goes to the author for approval with this rule named, so it is no item of this report. The verifier did
not see an approval.

## Evidence not repeated

On `30913456` the orchestrator reports the Gradle checks, both architecture suites, `generateCatalogues` without a
difference and Qodana with 0 problems; they were not repeated as a whole. Only the summary changed in `e0b19e07`. The
shell tests were not repeated.

---

_Verifier: Claude (gsd-verifier)_
