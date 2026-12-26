---
phase: quick-261226-q9z
plan: 01
subsystem: command-service
tags: [axon, decorator-order, test-fixtures, adr-0029]

requires: []
provides:
  - "One owner of the capture decoration order, `CommandServiceConfigurationEnhancer.CAPTURE_DECORATION_ORDER`, visible inside the module"
  - "`APPEND_BARRIER_ORDER` derived from it in the `AppendBarrier` test fixture"
affects: [command-service test fixtures, decision capture wiring]

actuals:
  tokens: 1391
  tasks: 1
  commits: 1

plan_head_before: 4d4aae54735e85b40d402af0f74d6a9779465fe4
plan_head_after: e130827061299fefb163282bc6b803782e522da0
commits: 1

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-20-share-the-capture-decoration-order-with-appendbarrier-as-a-c.md
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/AppendBarrier.kt
    - .planning/codebase/CONVENTIONS.md

key-decisions:
  - "The companion object of the enhancer is internal and nothing moves, so line citations of the file stay right (planning decision, followed)"

patterns-established: []

requirements-completed: []

coverage:
  - id: D1
    description: "The barrier order is computed from the one constant of the capture order"
    verification:
      - kind: other
        ref: "grep -cE '^const val APPEND_BARRIER_ORDER.*CAPTURE_DECORATION_ORDER \\+ 1$' AppendBarrier.kt returns 1"
        status: pass
    human_judgment: false
  - id: D2
    description: "Behaviour is unchanged: the capture decorates at 0 and the barrier at 1"
    verification:
      - kind: other
        ref: "javap -constants on the compiled classes: CAPTURE_DECORATION_ORDER = 0, APPEND_BARRIER_ORDER = 1"
        status: pass
    human_judgment: false
  - id: D3
    description: "All suites of the command service pass with the derived order, the races on a real Axon Server included"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew :command-service:check"
        status: pass
    human_judgment: false
  - id: D4
    description: "The codebase map no longer names the constant as private, the generated sections still equal their sources, and the todo is closed"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh claude-md claude-md-citations, and the grep gates of the plan"
        status: pass
    human_judgment: false

duration: 6min
completed: 2026-12-26
status: complete
---

# Quick task 261226-q9z: Derive the append barrier order from the capture order

**The test fixture `AppendBarrier` now takes its decoration order from the capture order of the command service plus one, instead of a number written by hand.**

## Performance

- **Duration:** about 6 min
- **Started:** 2026-12-26T12:30:09Z
- **Completed:** 2026-12-26T12:35:24Z
- **Tasks:** 1
- **Files modified:** 4

## Accomplishments

- The companion object of `CommandServiceConfigurationEnhancer` is `internal`; no other production code changed.
- `APPEND_BARRIER_ORDER` is derived from `CAPTURE_DECORATION_ORDER`, and its KDoc no longer states the capture's number.
- The codebase map and the todo are up to date.

## Task Commits

1. **Task 1: Derive the append barrier order from the one constant of the capture order** - `e1308270` (refactor)

The SUMMARY is not committed; the orchestrator owns it.

## Decisions Made

None beyond the planning decisions.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Line wrap of the rewritten KDoc**
- **Found during:** Task 1, first run of the Gradle command
- **Issue:** `spotlessKotlinCheck` failed on the wrap of the new KDoc of `APPEND_BARRIER_ORDER`
- **Fix:** wrapped as ktfmt writes it, staged, ran the whole Gradle command again
- **Files modified:** `AppendBarrier.kt`
- **Committed in:** `e1308270`

### Other

- The commit message ends with `Co-Authored-By: Claude Sonnet 5.6`, not the `Claude Opus 5.6` of the common executor brief, because the harness attribution names the model that wrote the commit.

**Total deviations:** 1 auto-fixed, 1 attribution line.
**Impact on plan:** none on scope.

## Issues Encountered

None.

## Follow-up places for the orchestrator

- `.planning/STATE.md`: left untouched, as the plan says.
- `scripts/qodana.sh` once on the merged branch (not run here).
- `mise x -- scripts/lint.sh` before the push (only the steps `claude-md` and `claude-md-citations` ran here).
- `ConflictRetryExecutor` still lives in the enhancer file; the pending todo `2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md` covers it.

## Verification

All commands ran on the staged content that became `e1308270`.

| Command | Result |
|---------|--------|
| `mise x -- ./gradlew :command-service:check :command-service:checkTestFixtures :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | first run: `BUILD FAILED`, `spotlessKotlinCheck`; second run: `BUILD SUCCESSFUL in 3m 11s`, `103 actionable tasks: 33 executed, 9 from cache, 61 up-to-date`, with `test`, `componentTest`, `integrationTest` and both `architectureTest` tasks executed |
| `test "$(grep -cE '^const val APPEND_BARRIER_ORDER.*CAPTURE_DECORATION_ORDER \+ 1$' .../AppendBarrier.kt)" -eq 1` | exit 0 |
| `test "$(grep -c 'order 0' .../AppendBarrier.kt)" -eq 0` | exit 0 |
| `test "$(grep -c 'CAPTURE_DECORATION_ORDER' .planning/codebase/CONVENTIONS.md)" -eq 0` | exit 0 |
| `mise x -- scripts/lint.sh claude-md claude-md-citations` | `lint summary: 2 steps, 2 passed, 0 failed, 0 skipped, 0 partial` |
| `t=<todo>.md; test ! -e ".planning/todos/pending/$t" && grep -q '^status: completed$' ... && grep -q '^## Outcome$' ...` | exit 0 |
| pre-commit hook of `e1308270` (format, gitleaks, reuse, typos, vale, editorconfig) | all passed |
| `scripts/qodana.sh` | not run: the orchestrator runs it once for the batch |

## Self-Check: PASSED

- `.planning/todos/completed/2026-12-20-share-the-capture-decoration-order-with-appendbarrier-as-a-c.md`: found
- `AppendBarrier.kt` and `CommandServiceConfigurationEnhancer.kt`: changed in `e1308270`
- Commit `e1308270`: ancestor of HEAD
