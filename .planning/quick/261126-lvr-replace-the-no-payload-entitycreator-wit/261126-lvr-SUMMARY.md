---
phase: quick-261126-lvr
plan: 01
subsystem: planning-artifacts, upstream-records
tags: [axon-framework-5, entity-creator, forced-entity-creator, upstream-record, UP-0014]
requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-01 deviation 1 (plain @EntityCreator yields no entity without events)"
provides:
  - "UP-0014 upstream record with unpublished comment draft"
  - "D-26 amended: @ForcedEntityCreator is the only creator of every decision model"
  - "Phase 3 research, patterns and plans 03-08, 03-12, 03-25 consistent with the forced creator"
affects: [03-08, 03-12, 03-25]
key-files:
  created:
    - docs/upstream/0014-entity-creator-without-events.md
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt
    - .planning/phases/03-command-walking-skeleton/03-CONTEXT.md
    - .planning/phases/03-command-walking-skeleton/03-RESEARCH.md
    - .planning/phases/03-command-walking-skeleton/03-PATTERNS.md
    - .planning/phases/03-command-walking-skeleton/03-08-PLAN.md
    - .planning/phases/03-command-walking-skeleton/03-12-PLAN.md
    - .planning/phases/03-command-walking-skeleton/03-25-PLAN.md
    - .planning/STATE.md
key-decisions:
  - "UP-0014 is workaround: true, status reported through AxonIQ/AxonFramework#5124 (opened 2026-10-07)"
  - "The UP-0014 marker sits on its own line directly above @EventSourced, below the UP-0005 comment"
requirements-completed: [UPS-01, UPS-02, UPS-03]
status: complete
commits: 3
plan_head_before: 796d5ef4b63e566dff15dd06781ac64794c3fbf1
plan_head_after: 7aef9c9e616a71d6485d300b2ee706254b3cf9d5
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
duration: 25min
completed: 2026-11-26
---

# Quick 261126-lvr: Replace the no-payload @EntityCreator with @ForcedEntityCreator in the Phase 3 planning artifacts

**Every not-yet-executed Phase 3 artifact now prescribes `@ForcedEntityCreator` as the only creator of a decision model, and the underlying Axon 5.4.2 defect is recorded as UP-0014 with a code marker and an unpublished upstream comment draft.**

## What was done

1. **Task 1 (d880ed6, tracer):** Re-checked the evidence with `gh api` at tag `axon-5.4.2`: `EntityCreator.java` lines 51-53, `AnnotationBasedEventSourcedEntityFactory.java` line 392 and `ForcedEntityCreator.java` lines 36 and 92-97 all matched the planning-time line numbers. PR #5124 is still an open draft on milestone "Release 5.5.0" (opened 2026-10-07, last updated 2026-10-07). The reference guide page was fetched with `curl` and still only says Axon "invokes this constructor to create the initial instance, then replays all events to rebuild state". Amended D-26, created `docs/upstream/0014-entity-creator-without-events.md` (status `reported`, `workaround: true`, all required sections, reference links at `axon-5.4.2`, unpublished draft block) and added the `// UPSTREAM: UP-0014` marker above `@EventSourced` in `RegisterStudentSlice.kt`.
2. **Task 2 (dfe8e18):** Corrected 03-RESEARCH.md (COURSE-01 row, Pattern 2 sample and first key point, Pitfall 3, primary source list) and 03-PATTERNS.md (target shape, excerpt note).
3. **Task 3 (7aef9c9):** Amended plans 03-08, 03-12 (forced identifier-based creators for `CourseCreationDecision`, `SubscriptionDecision`, `EnrolmentDecision`, each with a marker instruction, an UP-0014 bullet instruction, acceptance bullets and the record in the files lists) and 03-25 (probe truth, fallback entry points, probe step). Removed the resolved "[Phase 3, before wave 3]" todo from STATE.md Pending Todos; the "[Phase 3, before wave 4]" todo stays.

## Verification

- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck` ends with BUILD SUCCESSFUL.
- `mise x -- editorconfig-checker` exits 0, `mise x -- reuse lint` reports a compliant project.
- All count gates of the three tasks hold (`@EntityCreator constructor` appears only in the executed plan 03-01 and its SUMMARY; task counts of 03-08, 03-12, 03-25 unchanged at 2, 2, 3).
- `git diff --name-only 796d5ef..HEAD` lists exactly the nine files of `files_modified`, none a SUMMARY or a plan 03-01 to 03-06.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking consistency] 03-08 scope_exception counts follow the new file**
- **Found during:** Task 3
- **Issue:** Adding the upstream record to 03-08's `files_modified` makes it 12 files, and its `scope_exception` front matter still said 11 and described Task 2 as having four files.
- **Fix:** `scope_exception.files_modified` set to 12; the rationale now says Task 2 has five files, naming the record.
- **Files modified:** `.planning/phases/03-command-walking-skeleton/03-08-PLAN.md`
- **Commit:** 7aef9c9

**2. [Wrapping] Hand-wrapped edits to keep lines near 120 columns**
- Plan text in RESEARCH and PATTERNS already exceeded 120 columns in places (table rows, code sample); the new prose lines were wrapped to 120, with the one unavoidable table row and one code-sample comment line longer. Prettier (`proseWrap: preserve`) and `spotlessCheck` accept them.

No other deviations. The UP-0014 draft was not published, commented or reacted to anywhere upstream (UPS-03); `gh` was used read-only.

## Known Stubs

None.

## Threat Flags

None. The record holds no tokens, home-directory paths or e-mail addresses (`grep -c '/Users/'` prints 0).

## Self-Check: PASSED

- FOUND: docs/upstream/0014-entity-creator-without-events.md
- FOUND commits: d880ed6, dfe8e18, 7aef9c9
