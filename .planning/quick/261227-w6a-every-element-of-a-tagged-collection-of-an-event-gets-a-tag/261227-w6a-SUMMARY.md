---
phase: quick-261227-w6a
plan: 01
subsystem: command-service
tags: [dcb, event-tags, kotlin-reflect, axon-framework]

requires: []
provides:
  - "KotlinTagResolver gives one tag for each non-null element of a tagged collection"
  - "UP-0004 describes what the workaround does with a collection"
affects: [events with a tagged collection, UP-0004 removal]

actuals:
  tokens: 1494
  tasks: 2
  commits: 2

commits: 2
plan_head_before: 63d0d79391318012f2068dadddffd478aa1f0c82
plan_head_after: 16fd173b74a4807295c6104bdfe0f92b24c41e6f

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt
    - docs/upstream/0004-tag-resolver-value-classes.md

key-decisions:
  - "A tagged Iterable yields one tag for each non-null element, as Axon's resolver does; maps stay unexpanded and a value class is judged by itself"

patterns-established: []

requirements-completed: [IDEM-04]

coverage:
  - id: D1
    description: "A tagged collection gets one tag for each non-null element, an empty one gets none, with the tags of Axon's own resolver in these three cases"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "KotlinTagResolverTest#every element of a tagged collection gets a tag of its own, as Axon's own resolver tags it"
        status: pass
      - kind: unit
        ref: "KotlinTagResolverTest#a null element of a tagged collection yields no tag, as in Axon's own resolver"
        status: pass
      - kind: unit
        ref: "KotlinTagResolverTest#an empty tagged collection yields no tag, as in Axon's own resolver"
        status: pass
    human_judgment: false
  - id: D2
    description: "Single values, null properties and nullable value-class properties that hold null are tagged as before"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "the ten earlier tests of KotlinTagResolverTest and EventTagsTest, in :command-service:test"
        status: pass
      - kind: integration
        ref: ":command-service componentTest and integrationTest suites"
        status: pass
    human_judgment: false
  - id: D3
    description: "The KDoc of KotlinTagResolver names the two kinds of values that Axon's resolver tags differently (a map, a value class) and why"
    verification: []
    human_judgment: true
    rationale: "No test reads the wording of a KDoc; Dokka and detekt only prove that it builds"
  - id: D4
    description: "UP-0004 says what the resolver does with a collection, and nothing from Removal criteria on changed"
    verification:
      - kind: other
        ref: "sed -n '/^## Workaround/,/^## Removal/p' docs/upstream/0004-*.md | grep -c 'collection'"
        status: pass
      - kind: other
        ref: "diff of the part from '## Removal criteria' to the end against 801ceb5b"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain"
        status: pass
    human_judgment: true
    rationale: "The commands prove presence and unchanged sections, not that the new paragraph is right and clear"

duration: 6min
completed: 2026-12-28
status: complete
---

# Quick task 261227-w6a: Every element of a tagged collection of an event gets a tag

**`KotlinTagResolver` now tags each non-null element of a tagged collection, so the criteria of each course find an event
that holds a `List<CourseId>`; before, it wrote one tag with the text of the whole list.**

## Performance

- **Duration:** about 6 min
- **Started:** 2026-12-27T23:38:44Z
- **Completed:** 2026-12-27T23:44:31Z (2026-12-28 local time, the date of both commits)
- **Tasks:** 2
- **Files modified:** 3

## Accomplishments

- One tag for each non-null element of a tagged `Iterable`; an empty collection gives no tag.
- Three tests compare the resolver with literal TypeIDs and with `AnnotationBasedTagResolver`.
- The KDoc names what stays different from Axon, and UP-0004 describes the collection behaviour.

## Task Commits

1. **Task 1: Give every element of a tagged collection a tag of its own** - `264d4404` (fix)
2. **Task 2: Say in UP-0004 what the resolver does with a collection** - `16fd173b` (docs)

## RED evidence (Task 1, step 2)

Command: `mise x -- ./gradlew :command-service:test --tests '*KotlinTagResolverTest' --console=plain`, with the tests
added and the resolver unchanged. Result: exit 1, `13 tests completed, 3 failed`, exactly the three new tests.

- `every element of a tagged collection gets a tag of its own, ...` (line 97):
  `expected:<[Tag[key=course, value=course_01hw000000e008000000000001], Tag[key=course, value=course_01hw000000e008000000000003]]> but was:<[Tag[key=course, value=[course_01hw000000e008000000000001, course_01hw000000e008000000000003]]]>`
- `a null element of a tagged collection yields no tag, ...` (line 107):
  `expected:<[Tag[key=course, value=course_01hw000000e008000000000001]]> but was:<[Tag[key=course, value=[course_01hw000000e008000000000001, null]]]>`
- `an empty tagged collection yields no tag, ...` (line 117):
  `Set should be empty but has 1 elements, first being: Tag[key=course, value=[]]`

`gsd-tools check tdd-red-evidence` returned `RED_EVIDENCE_OK` (`target_test_failed`, JUnit XML, 13 tests, 10 passed,
3 failed). Semantic assessment: the target test ran and failed on the planned assertion for the planned reason.

The plan gives the tests no commit of their own, because every commit has to pass the checks, so the history has no
`test(...)` commit before the `fix(...)` commit.

## Passages that are now incomplete (Task 2, step 4; none edited)

- `docs/adr/0007-kotlin-ids-tags-and-serialization.md`, line 62 (the `KotlinTagResolver` bullet) and line 104 (the
  `KotlinTagResolverTest` bullet of Confirmation): both speak of a single value only.
- `.planning/codebase/ARCHITECTURE.md`, line 60 (row of `KotlinTagResolver`), and the same generated row in
  `.claude/CLAUDE.md`, line 266.
- `.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md`, step 3 (line 30): the
  resolver of the spike writes one tag for the whole collection and does not check for null value classes.
- `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt`, line 156, the test
  `no event carries two tags with the same key`: true for every event of today; the first event with a tagged collection
  has to change it.

## Verification

Task 1, run on the staged content of `264d4404` and run again on the commit itself (tracer feedback gate):

- `mise x -- ./gradlew :command-service:check :koverVerify :checkCoverageTiers --console=plain`: `BUILD SUCCESSFUL`
  (196 unit, 13 component and 31 integration tests, no failure, none skipped).
- `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL`.

Task 2, run on the staged content of `16fd173b`:

- `sed -n '/^## Workaround/,/^## Removal/p' docs/upstream/0004-*.md | grep -c 'collection'`: `1`, exit 0.
- `bash -c 'f=docs/upstream/0004-tag-resolver-value-classes.md; s="/^## Removal criteria/,\$p"; diff <(git show 801ceb5b:$f | sed -n "$s") <(sed -n "$s" $f)'`:
  no diff, exit 0.
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles link-anchors`: exit 0, 6 passed. Vale
  printed 4 warnings in `docs/adr/0050-...md` and `docs/agent-skills-survey.md`, which this plan does not touch.
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: `BUILD SUCCESSFUL`.

Not run here, left to the orchestrator as the plan says: `scripts/qodana.sh` and the full `mise x -- scripts/lint.sh`.

## Decisions Made

None beyond the plan. One KDoc sentence about maps is worded "Unlike Axon's resolver, this one does not expand a map",
so that it cannot be read as "expands it in another way".

## Deviations from Plan

**1. Commit trailer.** The plan and the task name `Co-Authored-By: Claude Opus 5.6`. Both commits carry
`Co-Authored-By: Claude Sonnet 5.6 <noreply@anthropic.com>`, the model that wrote them, as the attribution reminder of
the session asks.

No other deviation; no auto-fix was needed.

## Issues Encountered

None.

## Known Stubs

None.

## User Setup Required

None.

## After the merge

The orchestrator changed four things on the branch of the batch:

- Qodana reported the property of `TaggedCourses` as never used. `8be831ff` lets the test check the payload first, as
  the tests on null values do, and Qodana then found nothing.
- The tests now use sets as well as a list, so a resolver that expands lists alone fails them.
- The KDoc says what Axon's resolver "usually" sees inside a value class: a nullable value class can reach it boxed.
- "How to verify removal" of UP-0004 names the tests of a tagged collection.

Two more passages cite old line numbers of `KotlinTagResolver.kt`: `.planning/codebase/CONCERNS.md`, lines 27 and 152.

## Next Phase Readiness

- Ready to merge. Qodana has not seen these commits; in particular, whether its unused-symbol inspection accepts
  `TaggedCourses.courses`, which only the two resolvers read, is not checked.

## Self-Check: PASSED

The three modified files are in the two commits, and `264d4404` and `16fd173b` are ancestors of HEAD.
