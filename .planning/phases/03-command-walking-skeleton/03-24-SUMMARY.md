---
phase: 03-command-walking-skeleton
plan: 24
subsystem: testing
tags: [konsist, catalogue, junit-tag, requirements, markdown, vale, detekt]

requires:
  - phase: 03-command-walking-skeleton
    provides: "The generator and drift pair of 03-22 (MarkdownTable, generatedPages, generateCatalogues) and the requirement-ID @Tag on the decision, race and idempotency tests of 03-12 to 03-21"
provides:
  - "docs/catalogues/business-rules.md, a generated and committed page that lists each tested requirement with its text and its tests by level, file and prose name"
  - "io.github.aanbrn.courses.architecture.catalogue: Requirement, RequirementSection, Requirements (parser) and RuleCatalogue (tag reader, unknown-tag and completeness checks, page renderer)"
  - "RuleTagArchitectureTest: tags and prose names on decision tests, no backticked function names in production sources"
  - "CatalogueArchitectureTest (business-rule part): drift, unknown and wrongly cased IDs, completeness of complete domain requirements, empty catalogue"
  - "IDEM-04 tags on the TypeID vector and property tests"
affects: [DOC-10 rule to test traceability in phase 11, every later phase that tags tests or marks a domain requirement complete]

actuals:
  tokens: 30900
  tasks: 2
  commits: 4
plan_head_before: e7f95dd2decaf034ff49e5a27ea7564907d743ba
plan_head_after: 15a2f3fc6e8d824e5a12a285cc2cde0317c1b3da

tech-stack:
  added: []
  patterns:
    - "A test function inherits the @Tag values of every enclosing class, so a tag on a @Nested class applies to its functions"
    - "Generated pages copy requirement text and test names verbatim, so Vale is switched off around the tables with Markdown comments and stays on for the prose"
    - "A rule that must fail on bad input is tested twice: over the repository and over a synthetic probe source in a @TempDir"

key-files:
  created:
    - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt
    - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
    - tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/RequirementsTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt
    - docs/catalogues/business-rules.md
  modified:
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdVectorsTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
    - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt

key-decisions:
  - "A tag is valid only when it equals a requirement ID of REQUIREMENTS.md character for character; every ID in the file matches ^[A-Z]+-[0-9]{2}$, so subs-05 and SUBS-5 are reported as unknown tags with the file and the test"
  - "The page lists only the requirements that have a tagged test, grouped by the ### sections of REQUIREMENTS.md in file order; a requirement with no test is the completeness check's business, not the page's"
  - "The decision tests of the slice rule are the test classes of the sub-packages of command.slice; the root slice package holds shared helpers (entity ID resolvers, event names) whose tests are infrastructure tests and stay untagged"
  - "The tables of the page sit between Vale off and Vale on comments because they copy requirement text and test names, which the prose rules (spelling, Latin abbreviations) cannot be applied to"

patterns-established:
  - "RuleCatalogue.testFunctions is the one reader of test functions, tags and name facts; the catalogue, the tag rule and the prose-name rule all consume it"
  - "Private helper objects (TestReader, PageTables) keep a catalogue object under detekt's function limit without a suppression"

requirements-completed: [TEST-15, TEST-01]

coverage:
  - id: D1
    description: "The TypeID vector and property tests that prove the format rules carry @Tag(IDEM-04), so the completeness check binds IDEM-04"
    requirement: TEST-15
    verification:
      - kind: unit
        ref: "mise x -- ./gradlew :contracts-kernel:test"
        status: pass
      - kind: other
        ref: "CatalogueArchitectureTest: every domain requirement that is marked complete has a tagged test"
        status: pass
    human_judgment: false
  - id: D2
    description: "Requirements parses requirement lines, sections, deferred lines without a checkbox, ignores the traceability table, rejects duplicate and malformed IDs"
    requirement: TEST-15
    verification:
      - kind: unit
        ref: "tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/RequirementsTest.kt"
        status: pass
    human_judgment: false
  - id: D3
    description: "Every decision, race and idempotency test carries a requirement tag and a backticked prose name; no production source declares a backticked function name"
    requirement: TEST-15
    verification:
      - kind: other
        ref: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt"
        status: pass
    human_judgment: false
  - id: D4
    description: "The committed business-rules page equals the generated page; unknown and wrongly cased tags, an empty catalogue and a complete domain requirement without a tagged test fail"
    requirement: TEST-15
    verification:
      - kind: other
        ref: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew :tooling:architecture:generateCatalogues spotlessApply && git status --short docs/catalogues (no change)"
        status: pass
    human_judgment: false
  - id: D5
    description: "Every test that carries a requirement tag proves that requirement and none is tagged only to fill the catalogue"
    requirement: TEST-01
    verification: []
    human_judgment: true
    rationale: "Whether a test proves the rule it is tagged with is a judgment no check can make; the checks only prove that tags name real requirements and that complete domain requirements have a test"
  - id: D6
    description: "The generated page reads well as a published business specification (the Tests column is wide by design, one table per section)"
    verification: []
    human_judgment: true
    rationale: "Readability of the rendered page is a judgment no test asserts"

duration: 21min
completed: 2026-11-29
status: complete
---

# Phase 3 Plan 24: Business-rule catalogue Summary

**Generated, drift-checked `docs/catalogues/business-rules.md` that lists each tested requirement with its text and the tests that prove it (level, file, prose name), built from `@Tag` requirement IDs by a Konsist reader, with rules for tags, prose names and complete domain requirements**

## Performance

- **Duration:** 21 min
- **Started:** 2026-11-29T02:30:00Z (approximate)
- **Completed:** 2026-11-29T02:52:00Z
- **Tasks:** 2 (task 2 TDD: RED, GREEN and REFACTOR commits)
- **Files modified:** 9 (5 created, 4 modified)

## Accomplishments

- `Requirements` reads the `- [x] **ID**: text` lines of `.planning/REQUIREMENTS.md` into `Requirement` and `RequirementSection` values; the traceability table and prose are ignored, a deferred line without a checkbox counts as not complete, and a duplicate or malformed ID, or a line before any `###` heading, fails with the ID named.
- `RuleCatalogue.testFunctions` reads test functions with the tags of the function and of every enclosing class, the suite level (from the source set), the owner (`Class > Nested`) and two name facts (backticked function, backticked nested classes). `taggedTests`, `unknownTags`, `untestedCompleteRequirements`, `render` and `page` build on it.
- The page lists 14 requirements in four sections (Courses, Students, Subscriptions, Idempotency, which includes IDEM-04 from the TypeID tests) with `unit:`, `component:` or `integration:` links to the test files. `generateCatalogues` writes it through the extended `generatedPages()`.
- `CatalogueArchitectureTest` now has 20 tests: drift, the note line, the content of the page, no unknown tag in the backend, IDEM-04 complete and tagged, and probe tests for unknown and wrongly cased IDs, completeness, nested tags, an empty catalogue and an unknown tag in the generator.
- `RuleTagArchitectureTest` (7 tests) requires a requirement tag and a backticked name on every test of the slice sub-packages and of the race, narrow-boundary, overload and idempotency classes, and forbids backticked function names in production sources; each rule has a probe that violates it.
- IDEM-04 is proved by 8 tagged tests (the official valid and invalid vectors, prefix and suffix validation, the round-trip properties and the UUIDv7 property), so the completeness check binds IDEM-04.

## TDD Gate Compliance

- **RED** (`24330c4`): `RequirementsTest`, the business-rule part of `CatalogueArchitectureTest` and `RuleTagArchitectureTest`, with compiling stubs that return empty results. `gsd-tools check tdd-red-evidence` returned `RED_EVIDENCE_OK` (JUnit XML, target `RequirementsTest#a checked and an unchecked requirement line are read into ID, status and text()`, 7 of 7 failed). Semantic assessment: the target ran and failed on its assertion (expected two `Requirement` values, got the empty list of the stub parser); no build, load or fixture fault. In the architecture suite 15 of 96 tests failed on the stubs for the same reason (the page file did not exist, the stubs returned nothing).
- **GREEN** (`d07206b`): the implementation makes all tests pass and adds the committed page.
- **REFACTOR** (`15a2f3f`): three detekt findings fixed without a suppression (`DoubleMutabilityForCollection`, `TooManyFunctions` on `RuleCatalogue`, `MagicNumber` in a probe test); no behaviour change, tests unchanged and green.

## Task Commits

1. **Task 1: IDEM-04 tags on the TypeID tests** - `316220d` (test)
2. **Task 2 RED: failing tests and stubs** - `24330c4` (test)
3. **Task 2 GREEN: catalogue, page and rules** - `d07206b` (feat)
4. **Task 2 REFACTOR: detekt findings** - `15a2f3f` (refactor)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt` - requirement parser
- `tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt` - tag reader, checks and page renderer
- `tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt` - the second page in `generatedPages()`
- `tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/RequirementsTest.kt` - parser tests
- `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt` - business-rule part
- `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt` - tag and prose-name rules
- `docs/catalogues/business-rules.md` - generated page, never edited by hand
- `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdVectorsTest.kt`, `TypeIdPropertyTest.kt` - IDEM-04 tags

Nothing outside the plan's `files_modified` changed, and no governed path was touched.

## Decisions Made

- A tag counts only when it equals a requirement ID exactly; every ID of the requirements file matches `^[A-Z]+-[0-9]{2}$`, so a lower-case or one-digit tag is simply an unknown tag, reported with the file and the test label.
- The page shows only requirements with a tagged test. Listing all 90 or so requirements would bury the specification in rows without tests, and the completeness check already covers the requirements that must have a test.
- A tag on any enclosing class (not only a `@Nested` one) applies to the functions inside it, which is how JUnit applies a class-level `@Tag`.
- The Vale prose gate is switched off with `<!-- vale off -->` and `<!-- vale on -->` around the tables only. The copied text trips Vale (`unsubscription`, `dedup`, `e.g.`, `maxRetries`), the requirements file is outside the formatting and prose contract, and adding those words to the vocabulary would hide real mistakes in prose. The intro paragraph and the headings stay linted.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Vale rejected the generated page**
- **Found during:** Task 2 (GREEN commit, `vale` pre-commit hook)
- **Issue:** 5 Vale errors on text copied from tests and requirements (`unsubscription`, `maxRetries`, `dedup`, `e.g.`).
- **Fix:** `RuleCatalogue.render` wraps each table in `<!-- vale off -->` and `<!-- vale on -->` comments, and the intro says why; a test asserts both markers. The governed `.vale.ini` and the vocabulary were not changed.
- **Files modified:** `RuleCatalogue.kt`, `CatalogueArchitectureTest.kt`, `docs/catalogues/business-rules.md`
- **Verification:** `vale --no-global --config .vale.ini docs/catalogues/*.md` reports 0 errors; the commit hook passes.
- **Committed in:** `d07206b`

**2. [Rule 1 - Bug] The slice rule flagged infrastructure tests in the root slice package**
- **Found during:** Task 2 (first run of `RuleTagArchitectureTest`)
- **Issue:** Read literally ("every test class under the `command.slice` test packages"), the rule demanded tags on `EntityIdResolversTest` and `EventNamesTest`, which test shared helpers of the root `slice` package and prove no business rule. Tagging them would break the plan's prohibition against tagging infrastructure tests to fill the catalogue.
- **Fix:** The decision tests of the slice rule are the test classes of the sub-packages of `command.slice`, the same definition of a slice that `SliceArchitectureTest` uses (the root package belongs to no slice). The KDoc of the rule says so.
- **Files modified:** `RuleTagArchitectureTest.kt`
- **Verification:** the rule is green, and its scope test names the nine decision test classes that must be found.
- **Committed in:** `d07206b`

**3. [Rule 1 - Bug] detekt findings in the new sources**
- **Found during:** verification of Task 2 (`./gradlew build`)
- **Issue:** `DoubleMutabilityForCollection` in `Requirements.sections`, `TooManyFunctions` (12 of 11) in `RuleCatalogue`, `MagicNumber` in a probe test.
- **Fix:** an immutable reference to a cleared buffer, the table helpers moved into a private `PageTables` object, a named constant in the test.
- **Files modified:** `Requirements.kt`, `RuleCatalogue.kt`, `CatalogueArchitectureTest.kt`
- **Verification:** `./gradlew build -x :build-logic:functionalTest` exits 0.
- **Committed in:** `15a2f3f`

---

**Total deviations:** 3 auto-fixed (1 blocking, 2 bugs)
**Impact on plan:** All three were needed for the gates to pass or for the rules to say what the plan means. No scope creep, no file outside `files_modified`.

## Issues Encountered

- **Plan text out of date.** The plan says IDEM-04 is the only domain requirement already marked complete. In `.planning/REQUIREMENTS.md` at this base, COURSE-07, STUD-02, SUBS-01, SUBS-02, SUBS-03, SUBS-06 and IDEM-04 are complete, because the earlier plans of the wave marked theirs. All of them have tagged tests, so the completeness check is green; the check reads the file at run time and needs no change when later plans mark more requirements complete.
- **Coverage gate and `-x :command-service:integrationTest`.** `./gradlew build` with both `:build-logic:functionalTest` and `:command-service:integrationTest` excluded fails `checkCoverageTiers` (high-tier branch coverage 89.8 % against the bound of 90 %), because the integration suite contributes to coverage. With the integration suite included (Docker is available; the tasks were served from the build cache for identical inputs) the build is green. This plan changes no production code.
- **`typos` flagged "mis-cased"** in a test name; renamed to "wrongly cased".
- **Parallel generator and test run.** One run of `generateCatalogues` together with `architectureTest` in the same invocation failed the drift test once, because the test read the page while the task rewrote it; a separate run is green. The drift test is not a dependency of the generator by design (03-22).
- The sandbox refuses compound commands that mix `git` with other constructs (a heredoc that contained the word "digit" tripped it), so files were edited with the file tools and git commands ran on their own.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-25 and later phases add tagged tests and mark requirements complete; running `./gradlew generateCatalogues` regenerates the page, and `CatalogueArchitectureTest` fails until the committed page matches.
- A domain requirement marked complete at the phase transition (SUBS-05, SUBS-07, COURSE-01, COURSE-02, STUD-01, IDEM-01, IDEM-02) already has tagged tests, so the transition does not break `check`.
- No blockers.

## Self-Check: PASSED

- Created files exist: `Requirements.kt`, `RuleCatalogue.kt`, `RequirementsTest.kt`, `RuleTagArchitectureTest.kt`, `docs/catalogues/business-rules.md` (checked on disk).
- Commits `316220d`, `24330c4`, `d07206b` and `15a2f3f` are ancestors of HEAD.
- Acceptance criteria: `@Tag("IDEM-04")` appears 4 times in each TypeID test file; the page has 5 lines for SUBS-05, COURSE-02, IDEM-01, STUD-02 and COURSE-07, one for COURSE-07, one for STUD-02 and 2 for `SubscribeRaceIntegrationTest` or `last seat`; `CatalogueArchitectureTest` names `REQUIREMENTS.md` 2 times; `RequirementsTest` (7), `CatalogueArchitectureTest` (20) and `RuleTagArchitectureTest` (7) report zero failures and zero skipped; regeneration leaves `docs/catalogues/` unchanged; Vale, typos and the format hook pass.
- `./gradlew build -x :build-logic:functionalTest` exits 0 (see the coverage note above for the variant without the integration suite).

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-29*
