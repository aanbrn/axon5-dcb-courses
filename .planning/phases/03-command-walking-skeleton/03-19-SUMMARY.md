---
phase: 03-command-walking-skeleton
plan: 19
subsystem: docs
tags: [event-modeling, mermaid, svg, picture, docs, dcb]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-09: the slice template, the register-student page and the stamped SVG pipeline"
  - phase: 03-command-walking-skeleton
    provides: "Plans 03-11 and 03-17: the Axon Server proofs the pages cite (concurrent creation, 40-way race, narrow boundaries, overload)"
provides:
  - "docs/event-model/create-course.md with its .mmd source and stamped light and dark SVGs"
  - "docs/event-model/subscribe-student.md with its .mmd source and stamped light and dark SVGs"
  - "docs/event-model/unsubscribe-student.md with its .mmd source and stamped light and dark SVGs"
affects: [03-20 (the ADRs the pages link to by fixed number and slug), 03-23 (resolves the Test: lines and the page-per-handler rule)]

plan_head_before: 5fd62db13b7de473f9d4eeaa98e19e8d884219b3
plan_head_after: f11187dcb64ef859a50d54d81ad15ec2e26c6939

actuals:
  tokens: 16000
  tasks: 3
  commits: 3

tech-stack:
  added: []
  patterns:
    - "Slice page examples end with a Test: line naming the proving test by its exact prose name; every name was checked against the test sources"
    - "Boundary tables copy the criteria of the @EventCriteriaBuilder of the slice; rejection tables copy the codes of its Rejection object"

key-files:
  created:
    - docs/event-model/create-course.md
    - docs/event-model/create-course.mmd
    - docs/event-model/create-course-light.svg
    - docs/event-model/create-course-dark.svg
    - docs/event-model/subscribe-student.md
    - docs/event-model/subscribe-student.mmd
    - docs/event-model/subscribe-student-light.svg
    - docs/event-model/subscribe-student-dark.svg
    - docs/event-model/unsubscribe-student.md
    - docs/event-model/unsubscribe-student.mmd
    - docs/event-model/unsubscribe-student-light.svg
    - docs/event-model/unsubscribe-student-dark.svg
  modified: []

key-decisions:
  - "The subscribe diagram shows StudentRegistered and CourseCreated as leading frames, then cmd SubscribeStudent and evt StudentSubscribed, because the decision reads those two facts; the other two diagrams have only their command and event"
  - "Decision IDs such as D-18 are not cited on the public pages; the not-subscribed rule is explained in words (an unknown student or course falls under it on purpose, so the rule stays narrow)"
  - "Each page notes below its boundary table that the idempotency key criterion is added to every decision by the command service (ADR-0021), because the table lists the criteria of the decision model only"

patterns-established:
  - "Rule-order examples: one example per ordering pair of the fixed rule order, each naming its test"

requirements-completed: [DOC-05]

coverage:
  - id: D1
    description: "The create-course page describes nine cases of CreateCourseTest and DecisionCaptureIntegrationTest, each ending with its Test: line, plus the two-criterion boundary and the three rejection codes"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew checkDiagrams spotlessCheck"
        status: pass
      - kind: other
        ref: "every Test: name of the page found as a fun in backend sources (script check)"
        status: pass
    human_judgment: true
    rationale: "Whether the prose describes the same cases as the tests is checked by reading; plan 03-23 adds the rule that resolves the Test: names"
  - id: D2
    description: "The subscribe-student page describes every rule in order, the freed seat, the narrow boundary, the 40-way race and the overload, with the two-axis boundary and six rejection codes"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew checkDiagrams spotlessCheck"
        status: pass
      - kind: other
        ref: "every Test: name of the page found as a fun in backend sources (script check)"
        status: pass
    human_judgment: true
    rationale: "Whether the prose describes the same cases as the tests is checked by reading; plan 03-23 adds the rule that resolves the Test: names"
  - id: D3
    description: "The unsubscribe-student page describes the seat given up, not-subscribed for every pair without a seat, the narrow boundary and the concurrent disjoint decisions, with the one-criterion boundary and its codes"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew checkDiagrams spotlessCheck"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew build"
        status: pass
    human_judgment: true
    rationale: "Whether the prose describes the same cases as the tests is checked by reading; plan 03-23 adds the rule that resolves the Test: names"

duration: 45min
completed: 2026-11-27
status: complete
---

# Phase 3 Plan 19: Event Modeling pages for create-course, subscribe and unsubscribe Summary

**Three Event Modeling slice pages with stamped light and dark SVG diagrams, Given/When/Then examples that each name the test proving them, boundary tables copied from the decision models, and rejection-code tables**

## Performance

- **Duration:** about 45 min, of which the final `./gradlew build` took 22 min under contention with sibling executors
- **Completed:** 2026-11-27
- **Tasks:** 3
- **Files modified:** 12 (all created; six authored, six generated)

## Accomplishments

- `create-course`: nine examples (success, any valid name, name taken in case and white-space variants, name taken in full-width letters, existing ID, ID rule over name rule, another name outside the boundary, the sourced criteria, the 12-way concurrent creation), a two-criterion boundary (`course=<id>`, `course-name=<normalised name>`, both on `CourseCreated`) and the codes `course-already-exists`, `course-name-taken` and `idempotency-key-reused`.
- `subscribe-student`: the five rules in D-16 order with one example per rule and per ordering pair, the freed seat, the capacity sweep, the narrow boundary, the ten-pairs run, the 40-way race for ten seats and the retry-bound-of-one overload; a two-axis boundary table and a note why the future `CourseRenamed` stays outside it.
- `unsubscribe-student`: the seat given up, `not-subscribed` for a never-subscribed pair, an already-given-up pair, an unknown student and an unknown course, the narrow boundary and the concurrent run with a subscribe of another pair and a course creation; a one-criterion boundary (AND of both tags) and the codes.
- Diagrams rendered by `./gradlew renderDiagrams`; the committed SVGs pass `checkDiagrams`.

## Task Commits

1. **Task 1: Create-course described as a business specification** - `740214f` (docs)
2. **Task 2: Subscribe described as a business specification** - `42c625c` (docs)
3. **Task 3: Unsubscribe described as a business specification** - `f11187d` (docs)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `docs/event-model/create-course.{md,mmd}` and `-light.svg`, `-dark.svg` - the create-course slice
- `docs/event-model/subscribe-student.{md,mmd}` and `-light.svg`, `-dark.svg` - the subscribe slice
- `docs/event-model/unsubscribe-student.{md,mmd}` and `-light.svg`, `-dark.svg` - the unsubscribe slice

## Decisions Made

See `key-decisions` above. The pages link to ADR-0020..ADR-0024 by the file names and titles that plan 03-20 fixes; those files do not exist in this worktree and resolve after the wave merge.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Wrong capacity range drafted for create-course**
- **Found during:** Task 1
- **Issue:** The first draft said the capacity lies between 1 and 10; `Capacity` allows 1 to 1000 (10 is only the capacity the integration tests use).
- **Fix:** Corrected the page to 1 to 1000 before committing.
- **Files modified:** docs/event-model/create-course.md
- **Committed in:** 740214f

**2. [Rule 3 - Blocking] Vale rejected the first subscribe page commit**
- **Found during:** Task 2
- **Issue:** The pre-commit Vale hook flagged "unsubscriptions" (spelling) and two uses of "will" (Google.Will); the commit did not happen.
- **Fix:** Reworded to "seats given up" and present tense, re-ran Vale clean, committed.
- **Files modified:** docs/event-model/subscribe-student.md
- **Committed in:** 42c625c

---

**Total deviations:** 2 auto-fixed (1 bug in a draft, 1 blocking hook failure)
**Impact on plan:** None on scope. The plan's `D-18` mention was kept as an explanation in words rather than a decision ID, because decision IDs are planning artifacts that public readers cannot resolve.

## Issues Encountered

- The plan-level `./gradlew build` took 22 minutes because three sibling executors ran Gradle builds in parallel against the same Docker and Gradle daemons; it finished green.
- The plan ledger (`gsd-plan-head-before-03-19`) was created after the first commit, with the verified base SHA as its value, so `commits: 3` is measured from the base the worktree started on.

## User Setup Required

None - no external service configuration required.

## Known Stubs

None. No stub, placeholder or TODO text in the pages. The links to ADR-0020..ADR-0024 resolve after plan 03-20 merges.

## Threat Flags

None. T-03-40 (a table that differs from its decision model) is mitigated: boundary rows were taken from the `@EventCriteriaBuilder` of each slice, codes from its rejection object, and every `Test:` name was checked against the test sources by script.

## Next Phase Readiness

- Plan 03-23 can add the overview board and the rule that resolves every `Test:` name and keeps one page per handler; all 41 `Test:` names of this plan (9, 23 and 9) already resolve.
- Plan 03-20 must keep the ADR file names the pages link: `0020-decision-records-as-diagnostic-events.md`, `0021-idempotency-keys-inside-the-decision.md`, `0022-valid-by-construction-command-values.md`, `0023-event-catalogue-and-versioning.md` and `0024-bounded-conflict-retry-and-typed-overload.md`.

## Self-Check: PASSED

- Created files exist: all 12 under `docs/event-model/` found.
- Commits `740214f`, `42c625c`, `f11187d` are ancestors of HEAD.
- `mise x -- ./gradlew checkDiagrams spotlessCheck` and `mise x -- ./gradlew build` both BUILD SUCCESSFUL.
- Acceptance criteria: `course-name-taken` 6 (>=1), `Test:` 9 in create-course (>=4), `course-full` 9 (>=1), `SubscribeRaceIntegrationTest` 1 (>=1), `Test:` 23 in subscribe-student (>=7), `not-subscribed` 8 (>=1), 4 `*-dark.svg` files (>=4).

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-27*
