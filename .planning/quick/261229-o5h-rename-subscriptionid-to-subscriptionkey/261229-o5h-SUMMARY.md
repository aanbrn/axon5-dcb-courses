---
phase: quick-261229-o5h
plan: 01
subsystem: backend
tags: [dcb, decision-model, entity-id-resolver, konsist, naming]

requires: []
provides:
  - SubscriptionKey and SubscriptionKeyResolver as the composite key of the subscribe slice
  - The cases of each key resolver in the test class of its slice, with the shared helper ResolvePayload.kt
affects: [command-service slices, business rules catalogue, codebase map]

actuals:
  tokens: 31164
  tasks: 3
  commits: 7
commits: 7
plan_head_before: 2653b933d84f136274f300a0e22434bd02071b68
plan_head_after: e65f6e354dbc0af677994821a14bcf453af6878f

tech-stack:
  added: []
  patterns:
    - "Every composite decision key ends in Key, and its resolver cases stand with the other tests of its slice"

key-files:
  created:
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/ResolvePayload.kt
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentTest.kt
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt
    - docs/catalogues/business-rules.md
    - docs/adr/0026-one-narrow-decision-model-per-slice.md
    - docs/upstream/0014-entity-creator-without-events.md
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/STRUCTURE.md
    - .claude/CLAUDE.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "The helper that runs a key resolver is in the root slice package of the unit tests, not in test fixtures, because only the unit suite uses it (ADR-0010, ADR-0026)"
  - "Each resolver case carries the requirement of its command; the key of a course creation also carries COURSE-02"

requirements-completed: [COURSE-01, COURSE-02, SUBS-01, SUBS-06, TEST-15]

coverage:
  - id: D1
    description: "The subscribe slice decides through SubscriptionKey, built by SubscriptionKeyResolver, on the Spring context, the plain Axon wiring and a real Axon Server"
    requirement: SUBS-01
    verification:
      - kind: integration
        ref: ":command-service:check (componentTest 13, integrationTest 31)"
        status: pass
    human_judgment: false
  - id: D2
    description: "CreateCourseTest, SubscribeStudentTest and UnsubscribeStudentTest each hold the two cases of their resolver, and EntityIdResolversTest is gone"
    requirement: TEST-15
    verification:
      - kind: unit
        ref: ":command-service:test (199 tests, no failure)"
        status: pass
      - kind: other
        ref: "grep of the six case names in the JUnit result files of the three slice test classes"
        status: pass
    human_judgment: false
  - id: D3
    description: "RuleTagArchitectureTest counts the resolver cases as slice tests: it failed on the six untagged cases and passes with the tags"
    verification:
      - kind: other
        ref: ":architecture-rules:architectureTest --tests '*RuleTagArchitectureTest' (failed untagged), :architecture-rules:check (passed tagged)"
        status: pass
    human_judgment: false
  - id: D4
    description: "The business rules catalogue gains exactly seven entries"
    verification:
      - kind: other
        ref: "count of the new entries and comparison of the page without them with the page of main"
        status: pass
    human_judgment: false
  - id: D5
    description: "No stored or sent name changes"
    verification:
      - kind: other
        ref: "git diff --exit-code against the merge base over contracts, serialization and rejection codes"
        status: pass
    human_judgment: false
  - id: D6
    description: "ADR-0026, UP-0014, the codebase map and the generated CLAUDE.md name the new key; both todos are completed and unit G9 is marked as done"
    verification:
      - kind: other
        ref: "git grep for the old names, checks of the two todo files, awk check of unit G9"
        status: pass
    human_judgment: false

duration: 89min
completed: 2026-12-29
status: complete
---

# Quick Task 261229-o5h: SubscriptionKey and the resolver tests in their slices Summary

**The composite key of the subscribe slice is now `SubscriptionKey`, and the two cases of each key resolver stand in the
test class of their slice.**

## Performance

- **Duration:** 89 min of wall time, with the review and the merge of main between the two executor runs
- **Started:** 2026-12-29T10:42:01Z
- **Completed:** 2026-12-29T12:11Z
- **Tasks:** 3
- **Files:** 16 changed, created or deleted by the task commits, and two todos moved to `completed`

## Accomplishments

- `SubscriptionKey` and `SubscriptionKeyResolver` replace the old names in code, tests and living documents. All three
  composite keys end in `Key`.
- Six resolver cases moved into the three slice test classes under their old names, and `EntityIdResolversTest` is gone.
- The business rules catalogue gained seven entries: two under COURSE-01, one under COURSE-02, two under SUBS-01 and two
  under SUBS-06.

## Task Commits

1. **Task 1: Rename the key and its resolver** - `fdeb2d28` (refactor)
2. **Task 2: Move the two cases of each resolver** - `66a2dc4c` (test)
3. **Task 3: Update the map and CLAUDE.md, close the todos** - `e65f6e35` (docs)

`commits: 7` is the measured `git rev-list --count 2653b933..e65f6e35`. Besides the three task commits it counts the
merge of the executor worktree (`eb68ae7a`), the merge of main (`31f39166`) and the two commits that main brought
(`f7ea7ea2`, `5b96f29a`).

## Failed run of the tag rule

This comes from the earlier executor run, before the commit `66a2dc4c`, with the six cases in place and no `@Tag`.
`every decision test carries at least one requirement tag()` failed (5 tests completed, 1 failed) and named exactly:

- `CreateCourseTest: the key of a course creation is its ID and its normalised name carries no @Tag`
- `CreateCourseTest: the course creation resolver refuses another payload and names it carries no @Tag`
- `SubscribeStudentTest: the key of a subscription is its course and its student carries no @Tag`
- `SubscribeStudentTest: the subscription resolver refuses another payload and names it carries no @Tag`
- `UnsubscribeStudentTest: the key of an unsubscription is its course and its student carries no @Tag`
- `UnsubscribeStudentTest: the unsubscription resolver refuses another payload and names it carries no @Tag`

## Verification

### Tasks 1 and 2, earlier executor run, on `66a2dc4c`

These results are reported by that run and were not observed by the run that wrote this file.

- `:command-service:check` (unit 199, component 13, integration 31 in a forced rerun), both architecture suites,
  `koverVerify`, `checkCoverageTiers`, `checkAdrs`, `checkUpstreamRecords` and `spotlessCheck`: passed.
- The guard over contracts, serialization and rejection codes: clean.

### Task 3, on `e65f6e35`

| Command | Result |
|---------|--------|
| `mise x -- ./gradlew :command-service:check :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers checkAdrs checkUpstreamRecords spotlessCheck --console=plain` | `BUILD SUCCESSFUL`; unit 199, component 13, integration 31, no failure or skip |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-o5h" scripts/qodana.sh` | exit 0, 0 problems, analysed HEAD `e65f6e35`; work directory deleted |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 17 of 17 steps passed |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0, 1 of 1 step passed |
| `git grep` for `SubscriptionId` and `EntityIdResolversTest` outside the listed records | no match |
| Status, Outcome and location of both todos | passed |
| `awk` check of the done mark of unit G9 | passed |

The checks of Tasks 1 and 2 ran again on `e65f6e35`: the grep for the old names of Task 1, the six cases in the test
results, the count of seven catalogue entries, the catalogue page without them against the merge base `5b96f29a`, and
the guard over contracts, serialization and rejection codes. All passed.

## CLAUDE.md

`generate-claude-md` changed three lines, the three that planning expected, each only in the name of the key:

- the convention "Use a plain `data class` for a composite decision key" (line 143)
- the bullet "Composite decision keys" (line 285)
- the examples of a decision model (line 336)

## Correction after the verification

The commit `a7c69f22` followed the first pass of the verifier. The constructor and `criteria` of `SubscriptionDecision`
call the key `key`, as the two other slices with a composite key do. The plan had kept the parameter name `id`, which
the rename of the type made wrong. The KDoc of the three test classes sets the two resolver cases apart from the others
and no longer points at them by position.

The Gradle command above, Qodana and the shell tests ran again on `a7c69f22`. The pull request names their results.

## Decisions Made

None beyond the plan and the correction above.

## Deviations from Plan

No auto-fixed issue. The differences from the text of the plan:

- The full lint ran as two halves at the same time instead of one `mise x -- scripts/lint.sh`, as the dispatch of this
  run asked. Together they cover every step.
- The executor commits this file, as the dispatch asked, and the plan left that to the orchestrator.
- The commit `e65f6e35` and the commit of this file name Claude Sonnet 5.6 as co-author, the model that ran, and not the
  Claude Opus 5.6 that the dispatch named.

The file lists of `fdeb2d28` and `66a2dc4c` match Tasks 1 and 2, and no deviation of those tasks was reported to this
run.

## Issues Encountered

None.

## Next Phase Readiness

- The orchestrator still records the quick task in `.planning/STATE.md` and drops the two closed todos from its list.
- Unit G10 of the work plan can start, because the names of the key and of the slice tests are final.

---
*Quick task: 261229-o5h*
*Completed: 2026-12-29*

## Self-Check: PASSED

`ResolvePayload.kt` exists, `EntityIdResolversTest.kt` is gone, and `fdeb2d28`, `66a2dc4c` and `e65f6e35` are ancestors
of `HEAD`.
