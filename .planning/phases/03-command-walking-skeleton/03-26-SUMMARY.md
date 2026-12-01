---
phase: 03-command-walking-skeleton
plan: 26
subsystem: docs
tags: [adr, madr, aggregates, dcb, documentation, uat-gap-closure]

requires:
  - phase: 03-command-walking-skeleton
    provides: ADR-0020 to ADR-0024 (plan 03-20) and UAT gap G-03-20 with its diagnosis
provides:
  - "Coming from aggregates subsection at the end of the Context of ADR-0020 to ADR-0024"
  - "Dated no-decision-changed update note in the More Information of each of the five ADRs"
  - "ADR template guidance that asks every later ADR departing from aggregate practice for the same subsection"
  - "DOC-03 content clause in the ROADMAP Cross-Cutting Conventions"
affects: [phase-04-onward ADR plans, DOC-07, DOC-08, UAT test 20 re-verification]

actuals:
  tokens: 3500
  tasks: 2
  commits: 2

tech-stack:
  added: []
  patterns:
    - "ADR bridge: a level-3 subsection Coming from aggregates as the last part of Context, three to five sentences, never a Considered Option"
    - "Non-decision ADR edit: keep status and date, append a dated More Information note"

key-files:
  created: []
  modified:
    - docs/adr/0020-decision-records-as-diagnostic-events.md
    - docs/adr/0021-idempotency-keys-inside-the-decision.md
    - docs/adr/0022-valid-by-construction-command-values.md
    - docs/adr/0023-event-catalogue-and-versioning.md
    - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
    - docs/templates/adr.md
    - .planning/ROADMAP.md

key-decisions:
  - "Each bridge uses the per-ADR contrast of the G-03-20 diagnosis; ADR-0022 and ADR-0023 say first which half is the same practice with aggregates"
  - "Aggregates stay out of every Considered Options section; the full comparison remains with DOC-07 and DOC-08 (Phase 13)"
  - "The recurrence guard lives in two places, the ADR template and the DOC-03 row of the ROADMAP conventions, so plan-phase carries it into later ADR plans"

patterns-established:
  - "Coming from aggregates subsection: what an aggregate design does, why that is worse here, what DCB does instead"

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "ADR-0021 ends its Context with a Coming from aggregates subsection of three to five sentences and carries a dated update note, with status and date unchanged"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "awk subsection count, last-part, sentence-count and front matter checks on docs/adr/0021-idempotency-keys-inside-the-decision.md"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck; vale; typos"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0020, ADR-0022, ADR-0023 and ADR-0024 carry the same subsection and update note in the same place, with no Considered Option naming aggregates"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "for f in docs/adr/002[0-4]-*.md: subsection count 1 in Context, last part of Context, 3 to 5 sentences, G-03-20 note once, date 2026-11-27 unchanged"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew build --console=plain (BUILD SUCCESSFUL in 15m 17s)"
        status: pass
    human_judgment: false
  - id: D3
    description: "docs/templates/adr.md and the DOC-03 row of the ROADMAP Cross-Cutting Conventions carry the recurrence guard"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "grep -c 'Coming from aggregates' docs/templates/adr.md prints 3; grep '^| DOC-03' .planning/ROADMAP.md | grep -c 'Coming from aggregates' prints 1"
        status: pass
    human_judgment: false
  - id: D4
    description: "Each of the five subsections explains, to a reader who knows aggregates, why the aggregate habit does not carry over"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Vale, typos, Prettier and checkAdrs cannot judge whether the explanation serves a reader from aggregates; the author decides at re-verification of UAT test 20"

duration: 18min
completed: 2026-11-30
plan_head_before: 776d5bcb1d6cae0205516b8f8d41bac2264c5d39
plan_head_after: e734192537b5cfdc142a7eec899ce5fabf86aeef
status: complete
---

# Phase 3 Plan 26: Aggregate bridge for ADR-0020 to ADR-0024 Summary

**Five Phase 3 ADRs now end their Context with a "Coming from aggregates" subsection, and the ADR template and the DOC-03 roadmap row make later ADRs ask the same question.**

## Performance

- **Duration:** 18 min (full build 15 min of it)
- **Started:** 2026-11-30T07:26:35Z
- **Completed:** 2026-11-30T07:44:16Z
- **Tasks:** 2
- **Files modified:** 7

## Accomplishments

- ADR-0021 (tracer) proves the format: a one-paragraph, five-sentence bridge that contrasts a processed-keys set or a deduplication table with the key tag inside the decision's own boundary, plus a dated update note.
- ADR-0020, ADR-0022, ADR-0023 and ADR-0024 follow the same shape with their per-ADR contrasts: knowledge marker versus aggregate sequence number (0020), set validation via lookup table, registry aggregate or saga versus the course-name tag in the append condition (0022), one event per aggregate stream versus one fact tagged with every entity it concerns (0023), stream-version conflict versus criteria conflict (0024).
- `docs/templates/adr.md` now tells an ADR author to add the subsection when the decision departs from aggregate practice and to leave it out otherwise, with a placeholder in the body.
- The DOC-03 row of the ROADMAP Cross-Cutting Conventions carries the content clause, so plan-phase writes the subsection into must-haves of later ADR plans and routes the research rows that contrast aggregates into `read_first`.

## Task Commits

1. **Task 1: ADR-0021, template guidance and DOC-03 clause (tracer)** - `a526708` (docs)
2. **Task 2: ADR-0020, ADR-0022, ADR-0023 and ADR-0024** - `e734192` (docs)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `docs/adr/0020-decision-records-as-diagnostic-events.md` - bridge on implicit versus recorded knowledge
- `docs/adr/0021-idempotency-keys-inside-the-decision.md` - bridge on key memory
- `docs/adr/0022-valid-by-construction-command-values.md` - bridge on course-name uniqueness
- `docs/adr/0023-event-catalogue-and-versioning.md` - bridge on multi-entity facts
- `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md` - bridge on criteria conflicts
- `docs/templates/adr.md` - recurrence guard in the comment block and the body
- `.planning/ROADMAP.md` - DOC-03 content clause (row edit only)

## Decisions Made

- Used the diagnosis wording per ADR, trimmed to three to five sentences each and kept to general aggregate practice that the DCB skill references and the research support; no Axon 4 API names and no person names.
- Placed each subsection directly before `## Decision Drivers`, so it is the last part of Context in all five ADRs (the diagnosis offered mid-Context placements; the plan fixed the end).

## Deviations from Plan

None - plan executed exactly as written.

Two mechanical notes, neither a deviation: a first Edit for ADR-0020, ADR-0024 matched the wrong line break and failed with no change, and was redone with the correct anchor; and the per-plan commit ledger file under the shared git directory could not be written from the worktree (the file tool refuses shared-checkout paths), so the commit count is measured against the dispatch base `776d5bc`, which equals `plan_head_before`.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The author can re-run UAT test 20 against the edited ADRs (D4 is the human judgment item).
- Plan 03-27 closes the wave-1 boundary with its own green full build.
- Out of scope but flagged by the diagnosis: D-26 (one narrow decision model per slice) has no ADR, and the Event Modeling slice pages carry no aggregate bridge.

## Self-Check: PASSED

- All seven modified files exist and carry the expected content (acceptance criteria of both tasks re-run: PASS).
- Commits `a526708` and `e734192` exist on the branch; `git diff --stat 776d5bc -- docs/adr/` lists exactly the five files 0020 to 0024.
- `mise x -- ./gradlew build --console=plain`: BUILD SUCCESSFUL in 15m 17s.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-30*
