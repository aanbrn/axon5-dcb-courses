---
phase: quick-261225-mhx
plan: 01
subsystem: testing
tags: [axon-server, dcb, nfkc, course-name, kernel, value-types]

requires:
  - phase: 03-command-walking-skeleton
    provides: CreateCourse slice, the course-name tag and normalizeCourseName (ADR-0039)
provides:
  - Integration test that proves a typed result for the longest course name key (1800 code points) on a real Axon Server
  - requireValidName, the one validity rule of a display name in contracts-kernel
affects: [course-name, student-name, contracts-kernel]

actuals:
  tokens: 13800
  tasks: 2
  commits: 2
plan_head_before: 50058d160ada53eb639fec832c48b5e456f98f6b
plan_head_after: 364fc132898c3f41f5737da219a257346a6a8532
commits: 2

tech-stack:
  added: []
  patterns:
    - "A display name value type states only its MAX_LENGTH and label; the rule is requireValidName"

key-files:
  created:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/ValidName.kt
  modified:
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePoints.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
    - docs/catalogues/rejection-codes.md

key-decisions:
  - "The store takes the longest course name key with a typed result, so no bound and no other key form is needed and ADR-0039 is unchanged"

patterns-established: []

requirements-completed: [COURSE-02]

coverage:
  - id: D1
    description: "A course whose name is MAX_LENGTH copies of U+FDFA gets a typed result on a real Axon Server; its one event is found by the 1800 code point course-name tag and a second course is rejected as course-name-taken"
    requirement: "COURSE-02"
    verification:
      - kind: integration
        ref: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt#the longest key a valid course name can have is stored once, found by its tag and taken for a second course"
        status: pass
    human_judgment: false
  - id: D2
    description: "requireValidName owns the validity rule; CourseName and StudentName pass their limit and label and refuse the same texts with the same messages"
    requirement: "COURSE-02"
    verification:
      - kind: unit
        ref: "mise x -- ./gradlew :contracts-kernel:check :serialization-jackson:check"
        status: pass
      - kind: other
        ref: "git grep -l 'must not start or end with whitespace' -- backend/contracts/kernel/src/main (names ValidName.kt only)"
        status: pass
    human_judgment: false
  - id: D3
    description: "No KDoc of the kernel's production sources copies the rule of a valid name or the list of the ignorable code points"
    verification:
      - kind: other
        ref: "grep -cE 'CourseName|StudentName' IgnorableCodePoints.kt (0)"
        status: pass
      - kind: other
        ref: "grep -cE 'Default_Ignorable_Code_Point|variation selector' CourseName.kt (0)"
        status: pass
    human_judgment: true
    rationale: "The greps cover two known copies only; whether any other KDoc restates the rule is a reading judgment"

duration: 38min
completed: 2026-12-25
status: complete
---

# Quick Task 261225-mhx: Longest course name key and one name validity rule Summary

**A real Axon Server stores and finds the 1800 code point key of the longest course name with a typed result, and one
function, `requireValidName`, now holds the validity rule of a display name.**

## Performance

- **Duration:** 38 min (19 min of it the first Qodana import)
- **Started:** 2026-12-25T10:19:03Z
- **Completed:** 2026-12-25T10:57:00Z
- **Tasks:** 2
- **Files modified:** 8

## Accomplishments

- A new integration test proves the longest key: created, found by its tag once, and taken for a second course. The
  stop condition of the plan did not apply. Testcontainers reuse is not enabled on this machine, so the server was fresh
  and the append under the longest key ran.
- `ValidName.kt` holds `requireValidName` and `isRefusedInName`; both name types call it with their limit and label.
- The whole refusal message of both types is pinned by a test, run first on the old production code.

## Task Commits

1. **Task 1: longest key on a real Axon Server** - `55c3b8e9` (test)
2. **Task 2: one owner of the validity rule** - `364fc132` (refactor)

The SUMMARY.md is not committed, as the dispatch asked.

## Verification

| Command | Result | Commit |
| ------- | ------ | ------ |
| `mise x -- ./gradlew :command-service:integrationTest --tests '*AxonServerSerializationIntegrationTest.the longest key a valid course name can have*' :architecture-rules:architectureTest --console=plain` | BUILD SUCCESSFUL, 1 test, 0 failures | 55c3b8e9 content; rerun with `--rerun` after the commit, BUILD SUCCESSFUL |
| `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain` | BUILD SUCCESSFUL, only `rejection-codes.md` changed | 55c3b8e9 content |
| `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | BUILD SUCCESSFUL | 55c3b8e9 content |
| `mise x -- ./gradlew :contracts-kernel:test --console=plain` (labels pinned, old production code) | BUILD SUCCESSFUL | 55c3b8e9 plus the two test edits |
| `mise x -- ./gradlew :contracts-kernel:check :serialization-jackson:check :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | BUILD SUCCESSFUL | 364fc132 content |
| `mise x -- ./gradlew :contracts-kernel:check :serialization-jackson:check :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | 364fc132 |
| `git grep -l` gate on the whitespace message | pass, `ValidName.kt` only | 364fc132 |
| `grep -cE 'CourseName\|StudentName'` gate on `IgnorableCodePoints.kt` | pass, 0 | 364fc132 |
| `grep -cE 'Default_Ignorable_Code_Point\|variation selector'` gate on `CourseName.kt` | pass, 0 | 364fc132 |
| `scripts/qodana.sh` (own `QODANA_WORK_DIR`) | exit 0, 0 problems, analysed HEAD 364fc132 | 364fc132 |
| `mise x -- scripts/lint.sh` | exit 0, 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial | 364fc132 |

## Decisions Made

None beyond the plan. The store gave a typed result, so ADR-0039 stays as it is.

## Deviations from Plan

No code deviation. The commit messages end with `Co-Authored-By: Claude Sonnet 5.6`, the model that wrote them, and not
with the `Claude Opus 5.6` line of the batch brief.

## Places outside the task that copy or cite the moved rule

All still true and left unchanged:

- `docs/adr/0022-valid-by-construction-command-values.md`: owner of the decision; states the bounds and the refusal.
- `docs/adr/0039-one-normalisation-for-course-names.md`: cites ADR-0022 for what the value types refuse.
- `backend/contracts/kernel/src/test/kotlin/.../IgnorableSamples.kt`: restates the refused code points on purpose.
- `backend/contracts/kernel/src/test/kotlin/.../IgnorableCodePointsTest.kt`: calls `isRefusedInName`.
- `backend/serialization-jackson/src/test/kotlin/.../JsonRoundTripTest.kt`: pins the end of the refusal message.
- `backend/serialization-jackson/src/main/kotlin/.../CoursesJsonModule.kt`: relies on a stored name being trimmed.
- `.planning/codebase/ARCHITECTURE.md`, `STRUCTURE.md` and the copy in `.claude/CLAUDE.md`: the kernel file lists do not
  name `ValidName.kt` yet. They are hot files; the next map refresh adds it.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

Both pending todos can move to done after the merge: "Test or bound the NFKC course name length on Axon Server" and
"Share one validity rule between CourseName and StudentName".

## Self-Check: PASSED

- `ValidName.kt` and this SUMMARY.md exist in the worktree.
- Commits `55c3b8e9` and `364fc132` are ancestors of HEAD.
