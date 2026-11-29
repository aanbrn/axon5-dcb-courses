---
phase: 03-command-walking-skeleton
plan: 23
subsystem: docs
tags: [event-modeling, konsist, architecture-test, mermaid, diagrams, documentation]
status: complete

requires:
  - phase: 03-command-walking-skeleton
    provides: "The four slice pages with their diagrams and Test: lines (03-09, 03-19), the ADRs 0020 to 0023 (03-20), and the docs/event-model/** declared input of architectureTest (03-14)"
provides:
  - "docs/event-model/overview.md, overview.mmd and the two SVGs: one board with the four commands and their events on one timeline"
  - "ADR-0020 to ADR-0023 linked from the register-student page"
  - "EventModelPageArchitectureTest: a page, a diagram source and both renderings per @CommandHandler command; a command frame per slice diagram; an overview that links every page and shows exactly the slice frames once; every example names a test that a linked class declares"
affects: [phase-04, phase-05, phase-08, 03-24]

plan_head_before: e7f95dd2decaf034ff49e5a27ea7564907d743ba
plan_head_after: a2990cdbf0d6c294948dbdee13d5755ea2b76c5f

actuals:
  tokens: 8600
  tasks: 1
  commits: 2

tech-stack:
  added: []
  patterns:
    - "A Konsist architecture test that reads documentation files from the repository root next to Kotlin sources, with pure helper functions in the companion that carry their own negative unit tests"
    - "A documentation page names the tests that prove it, and the rule resolves each name against the test classes that the page links"

key-files:
  created:
    - docs/event-model/overview.md
    - docs/event-model/overview.mmd
    - docs/event-model/overview-light.svg
    - docs/event-model/overview-dark.svg
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt
  modified:
    - docs/event-model/register-student.md

key-decisions:
  - "A cited test name is resolved against the test classes that the page links (its Related tests section), not against every test class of the command service: the SubscribeStudent and CreateCourse pages cite tests of integration classes outside the slice package, and the links already name exactly those classes"
  - "The rule also requires the diagram source and both SVGs next to every page, and a cmd frame for the command in the slice diagram, so the empty edge of DOC-05 fails architectureTest as well as checkDiagrams"
  - "Test function names are read with Konsist from the linked file (functions annotated Test, ParameterizedTest, RepeatedTest or TestFactory), so a helper function with a backticked name does not count as a test"

patterns-established:
  - "Overview and slice diagrams must show the same frames (type and name), each frame once on the overview, so a shared event has one timeline position and one type name everywhere"

requirements-completed: [DOC-05]

coverage:
  - id: D1
    description: "One overview board shows all four Phase 3 slices on one timeline, rendered to light and dark SVG through the D-36 pipeline"
    requirement: DOC-05
    verification:
      - kind: unit
        ref: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt#the overview board and its diagrams exist"
        status: pass
      - kind: other
        ref: "./gradlew renderDiagrams, then ./gradlew build (checkDiagrams in check)"
        status: pass
    human_judgment: false
  - id: D2
    description: "A rule fails the build when a handled command has no page, diagram source or rendering, or when an example cites a test that no linked class declares"
    requirement: DOC-05
    verification:
      - kind: unit
        ref: "EventModelPageArchitectureTest.kt#every handled command has a page, a diagram source and both rendered diagrams"
        status: pass
      - kind: unit
        ref: "EventModelPageArchitectureTest.kt#every test that an example cites is a test function of a class that the page links"
        status: pass
      - kind: unit
        ref: "EventModelPageArchitectureTest.kt#a command without a page, a diagram source or a rendered diagram is reported by name"
        status: pass
    human_judgment: false
  - id: D3
    description: "The overview and the slice diagrams agree on every frame, so the shared events appear once with the same type name"
    requirement: DOC-05
    verification:
      - kind: unit
        ref: "EventModelPageArchitectureTest.kt#the overview shows the frames of the slice diagrams and shows each frame once"
        status: pass
    human_judgment: false
  - id: D4
    description: "The register-student page links ADR-0020, ADR-0021, ADR-0022 and ADR-0023 next to ADR-0007 and ADR-0017"
    requirement: DOC-05
    verification:
      - kind: other
        ref: "grep -c 'ADR-0020\\|0020-' docs/event-model/register-student.md prints 1"
        status: pass
    human_judgment: false
  - id: D5
    description: "The overview reads as one timeline in the order a user meets the commands, with a clear one-line boundary per slice"
    verification: []
    human_judgment: true
    rationale: "Whether the board and the boundary lines read well is editorial judgment that no test asserts"

duration: 22min
completed: 2026-11-29
---

# Phase 3 Plan 23: Event model overview and page rule Summary

**One Event Modeling overview board for the four Phase 3 slices, plus a Konsist rule that keeps every command handler, page, diagram file and cited test together**

## Performance

- **Duration:** 22 min (the full build took 14 min of it)
- **Started:** 2026-11-29T02:32:00Z
- **Completed:** 2026-11-29T02:55:00Z
- **Tasks:** 1 (TDD: RED and GREEN commits)
- **Files modified:** 6

## Accomplishments

- `docs/event-model/overview.md` with `overview.mmd` and both SVGs (rendered by `./gradlew renderDiagrams`): eight frames on one timeline (register a student, create a course, subscribe, unsubscribe), a table that links each slice page and states the boundary of each decision in one line.
- `register-student.md` now links ADR-0020, ADR-0021, ADR-0022 and ADR-0023 next to ADR-0007 and ADR-0017.
- `EventModelPageArchitectureTest` (15 tests, 0 skipped, 0 failures) checks the tree and proves its own helpers with negative unit tests:
  - every `@CommandHandler` command of the command service names `docs/event-model/<kebab>.md` and has `<kebab>.mmd`, `<kebab>-light.svg` and `<kebab>-dark.svg`;
  - the slice diagram has a `cmd` frame for its command;
  - the overview has its files, links every page, and shows exactly the frames of the slice diagrams, each once;
  - every example of a page has a `Test:` line, and every cited name is a test function of a class that the page links.
- Both behaviours of the plan were checked locally and reverted: with `create-course.md` renamed the rule fails naming `CreateCourse`; with one cited name changed the rule fails naming the page's command and the missing name.

## Task Commits

1. **Task 1 RED: failing rule for event model pages and cited tests** - `adefe5a` (test). RED evidence: target test `the overview board and its diagrams exist` failed on the planned assertion (`List should be empty but has 4 elements, first being "overview.md"`), classifier verdict `RED_EVIDENCE_OK`; the helper functions were stubs, so 13 of 15 tests failed on assertions or on the missing overview, none on a build or fixture fault.
2. **Task 1 GREEN: overview board, ADR links and the rule** - `a2990cd` (feat). All 15 tests pass; `./gradlew build` is green.

**Plan metadata:** the commit of this SUMMARY (docs).

## TDD Gate Compliance

RED (`test(03-23)`) precedes GREEN (`feat(03-23)`), and GREEN descends from RED. No REFACTOR commit was needed.

## Files Created/Modified

- `docs/event-model/overview.md` - the overview page with the board, the slice table and the checks
- `docs/event-model/overview.mmd` - Mermaid `eventmodeling` source of the board
- `docs/event-model/overview-light.svg`, `docs/event-model/overview-dark.svg` - rendered, stamped diagrams
- `docs/event-model/register-student.md` - ADR links
- `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt` - the rule

## Decisions Made

- Cited test names resolve against the test classes that the page links, which is stricter than "any test class of the slice" and covers the integration classes outside the slice package that two pages cite.
- The rule also requires the `.mmd` and both SVGs next to every page and a `cmd` frame for the command, so a missing diagram file fails `architectureTest`, not only `checkDiagrams`.
- Test functions are read with Konsist from the linked file, not with a regular expression, so only annotated test functions count.

## Deviations from Plan

### Auto-fixed Issues

None needed beyond the plan's own scope. Two interpretations are recorded here so the next reader finds them:

**1. [Interpretation] Test lookup scope**
- **Plan text:** a cited name "exists as a function name in the slice's test classes (`backend/command-service/src/{test,integrationTest}/...`)".
- **Done:** names resolve against the classes that the page links in its Related tests section. The `componentTest` source set is covered too if a page links one.
- **Why:** the slice package holds one test class per slice, but pages cite tests of integration classes in the parent package (for example `SubscribeRaceIntegrationTest`), and the links already name the slice's test classes exactly.

**2. [Interpretation] `Test:` line form**
- **Plan text:** "a line starting with `Test:`". The pages write `- Test:` as a list item.
- **Done:** the rule accepts an optional list marker before `Test:`.

**Total deviations:** 0 auto-fixed, 2 interpretations. **Impact on plan:** none; every file is within `files_modified`, and no governed path was touched.

## Issues Encountered

- `Konsist.scopeFromFile` takes a path relative to the repository root and doubles an absolute one; the rule relativises the path first (found in the first GREEN run).
- A rule test that reads a missing page raised a bare `NoSuchFileException`; `read` now names the missing file.

## Authentication Gates

None.

## Known Stubs

None. The helper stubs of the RED commit were replaced in the GREEN commit.

## Threat Flags

None. The plan adds documentation and a test; it opens no network endpoint, auth path or trust boundary. T-03-24 is mitigated: every example names a test and the rule resolves the names against the linked test sources.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Every Phase 3 slice has an Event Modeling description checked against its handler and tests (DOC-05). A later slice that adds a `@CommandHandler` must add its page, diagram files and overview frames, or `architectureTest` fails.
- The sibling plan 03-24 edits other files; there is no overlap with this plan.

## Self-Check: PASSED

- Files exist: overview.md, overview.mmd, overview-light.svg, overview-dark.svg, the rule, and this SUMMARY.
- Commits `adefe5a` and `a2990cd` are ancestors of HEAD.
- Acceptance criteria: `grep -c 'subscribe-student.md' docs/event-model/overview.md` prints 2, `grep -c 'ADR-0020\|0020-' docs/event-model/register-student.md` prints 1, the rule's XML shows `tests="15" skipped="0" failures="0"`, and `./gradlew build` exited 0.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-29*
