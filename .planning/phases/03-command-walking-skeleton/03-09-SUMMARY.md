---
phase: 03-command-walking-skeleton
plan: 09
subsystem: docs
tags: [event-modeling, mermaid, svg, picture, adr, docs]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-06: renderDiagrams and checkDiagrams, the stamped SVG pipeline"
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-02: RegisterStudentTest, the cases the page describes"
provides:
  - "docs/templates/event-model-slice.md fixed: rendered SVG through <picture> with prefers-color-scheme, a Source link to the .mmd, and a Test: line per example"
  - "docs/event-model/register-student.md: the first slice page, with its .mmd source and the stamped light and dark SVGs"
  - "ADR-0017: the diagram pipeline decision with its revisit condition"
affects: [03-20 (ADR-0018..0022 follow without a gap), 03-23 (resolves the Test: lines and the page-per-handler rule), every later slice page]

plan_head_before: 7e506680967b8a7d5c0aa626ad9c8c140d5ac927
plan_head_after: 603aa522161d924bd42b39d5316abaebf381847c

actuals:
  tokens: 9000
  tasks: 1
  commits: 1

tech-stack:
  added: []
  patterns:
    - "Slice page: command, <picture> diagram with a Source link, examples that each end with a Test: line naming the proving test, boundary table, rejection codes, related tests and ADRs"
    - "Diagram files per page: <name>.mmd plus generated <name>-light.svg and <name>-dark.svg, never edited by hand"

key-files:
  created:
    - docs/event-model/register-student.md
    - docs/event-model/register-student.mmd
    - docs/event-model/register-student-light.svg
    - docs/event-model/register-student-dark.svg
    - docs/adr/0017-diagrams-rendered-to-svg.md
  modified:
    - docs/templates/event-model-slice.md

key-decisions:
  - "The diagram of register-student has only the frames the slice has today (cmd RegisterStudent, evt StudentRegistered); no UI or read model frame exists in Phase 3"
  - "The page has four examples, one per RegisterStudentTest case, including the boundary case 'the decision sources the registrations of the student and nothing else'"
  - "ADR-0017 records that cross-architecture byte identity is not required by the stamp design and that the committed SVG reflects the architecture of whoever rendered it last"

patterns-established:
  - "Every example of a slice page ends with a line `Test:` and the backticked prose name of the test, which plan 03-23 resolves against the test sources"

requirements-completed: [DOC-05]

coverage:
  - id: D1
    description: "The slice template embeds both SVG variants through <picture> with prefers-color-scheme, links the .mmd source, has no Mermaid block, and says the Phase 2 template was never checked for rendering"
    requirement: "DOC-05"
    verification:
      - kind: command
        ref: "grep -c '<picture>' docs/templates/event-model-slice.md prints 2; grep -c '```mermaid' prints 0"
        status: pass
    human_judgment: false
  - id: D2
    description: "The register-student page describes the four cases of RegisterStudentTest, each ending with its Test: line, plus the boundary, the rejection code and the related ADRs"
    requirement: "DOC-05"
    verification:
      - kind: command
        ref: "grep -c 'RegisterStudentTest' docs/event-model/register-student.md prints 1"
        status: pass
    human_judgment: true
    rationale: "Whether the prose describes the same cases as the tests is checked by reading; plan 03-23 adds the rule that resolves the Test: names"
  - id: D3
    description: "The committed SVGs are produced by renderDiagrams from register-student.mmd with the pinned mermaid-cli image and pass checkDiagrams"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew checkDiagrams checkAdrs spotlessCheck"
        status: pass
      - kind: command
        ref: "head -c 30 docs/event-model/register-student-dark.svg | grep -c 'diagram source-sha256' prints 1"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0017 passes checkAdrs and records context, four options, outcome, consequences, confirmation and the revisit condition (GitHub renders Mermaid 11.15+ without an overlapping toolbar)"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew checkAdrs"
        status: pass
    human_judgment: false

duration: 25min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 09: Register-student Event Modeling page and ADR-0017 Summary

**The slice template now embeds rendered, stamped SVGs through `<picture>` instead of a Mermaid block, the register-student page describes the four cases of `RegisterStudentTest` with a diagram that renders everywhere, and ADR-0017 records the pipeline decision with its revisit condition.**

## Performance

- **Duration:** about 25 min (most of it waiting for the full build on a heavily loaded machine)
- **Completed:** 2026-11-26
- **Tasks:** 1
- **Files modified:** 6 (5 created, 1 modified)

## Accomplishments

- `docs/templates/event-model-slice.md`: the fenced Mermaid block is replaced by a `## Diagram` section with a `<picture>` (dark source on `prefers-color-scheme: dark`, light SVG as `<img>` with alt text) and a "Source" link; the instruction comment explains the `.mmd` source, `./gradlew renderDiagrams`, the `checkDiagrams` drift check, why a Mermaid block does not render everywhere, and that the Phase 2 template was never checked for rendering (D-36). Each example gained a `Test:` line (D-35).
- `docs/event-model/register-student.mmd` is an `eventmodeling` diagram with `cmd RegisterStudent` and `evt StudentRegistered`; `./gradlew renderDiagrams` produced `register-student-light.svg` and `register-student-dark.svg` with the real pinned image, committed as produced (stamp comment first).
- `docs/event-model/register-student.md`: command and caller, embedded diagram, four Given/When/Then examples that are the four tests of `RegisterStudentTest` (each with its `Test:` line), the boundary table (`student=<id>` restricted to `StudentRegistered`, and why), the `student-already-registered` rejection (STUD-01), and links to the test class, ADR-0007 and ADR-0017.
- `docs/adr/0017-diagrams-rendered-to-svg.md` (accepted): context (Mermaid version gap, GitHub toolbar, Phase 2 template never checked), four options (native blocks, rendered SVG with byte comparison, rendered SVG with stamps, PlantUML), outcome with consequences (Docker needed to render, not to check; arm64 runs byte-identical, cross-architecture identity not required), confirmation and the revisit condition. It is the first ADR of the phase, so ADR-0018..0022 and ADR-0023 follow without a gap.

## Task Commits

1. **Task 1: fixed template, first page, rendered SVGs and ADR-0017** - `603aa52` (docs)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `docs/templates/event-model-slice.md` - fixed template (picture, Source link, Test: lines, instructions)
- `docs/event-model/register-student.md` - the page
- `docs/event-model/register-student.mmd` - Mermaid source
- `docs/event-model/register-student-light.svg`, `register-student-dark.svg` - generated, stamped
- `docs/adr/0017-diagrams-rendered-to-svg.md` - ADR for D-36

## Decisions Made

- The page has four examples, not three: the fourth test of `RegisterStudentTest` (the decision sources the registrations of the student and nothing else) is the boundary case and is described as one, so the page covers exactly the cases of the test class.
- The diagram holds the two frames the slice has today. The template comment tells later authors to keep only the frames the slice has, which replaces the five-frame sample of the old template.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

- `docs/tooling.md` still does not list the mermaid-cli image in its inventory (noted by plan 03-06's summary as belonging to this plan, but `docs/tooling.md` is not in this plan's file list and no check fails on it). Left unchanged; it is a candidate for a later documentation plan.
- The full `./gradlew build` ran for several minutes because the machine was under heavy load from parallel executors (load average above 30).

## Known Stubs

None.

## Threat Flags

None. No new endpoint, auth path or file access. T-03-36 is mitigated: every example names its proving test on a `Test:` line, and plan 03-23 resolves the names. No package installs happened (T-03-SC).

## User Setup Required

None. Docker is needed only to run `./gradlew renderDiagrams`.

## Next Phase Readiness

- Later slice pages copy the fixed template and add a `.mmd`; `./gradlew renderDiagrams` renders it and `checkDiagrams` guards it.
- Plan 03-23 can resolve the `Test:` lines of this page against `RegisterStudentTest` and add the page-per-handler rule (`register-student` exists).
- `DOC-05` stays open: sibling plans of the phase still declare it.

## Self-Check: PASSED

- Files found on disk: register-student.md, register-student.mmd, register-student-light.svg, register-student-dark.svg, 0017-diagrams-rendered-to-svg.md, event-model-slice.md.
- Commit found on this branch: `603aa52` (`git rev-list --count 7e50668..HEAD` = 1 before the SUMMARY commit).
- Acceptance criteria re-run: `<picture>` count in the template 2 (one in the instruction comment, one in the body); `mermaid` fence count 0; stamp check on the dark SVG 1; `RegisterStudentTest` in the page 1; `mise x -- ./gradlew build` exit 0 (BUILD SUCCESSFUL in 13m 41s).
- Plan verification: `checkDiagrams checkAdrs spotlessCheck` green; `editorconfig-checker` exit 0.
