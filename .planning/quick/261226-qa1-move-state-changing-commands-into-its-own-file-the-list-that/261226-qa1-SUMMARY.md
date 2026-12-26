---
phase: quick-261226-qa1
plan: 01
subsystem: api
tags: [kotlin, idempotency, refactor, codebase-map]

requires:
  - phase: 03-command-walking-skeleton
    provides: the idempotency check and the list of state-changing commands
provides:
  - StateChangingCommands.kt, the file that declares the list of state-changing commands and nothing else
  - StateChangingCommandsTest, the completeness test of the list
affects: [command slices, codebase map, .claude/CLAUDE.md]

actuals:
  tokens: 4789
  tasks: 2
  commits: 2
plan_head_before: 4d4aae54735e85b40d402af0f74d6a9779465fe4
plan_head_after: 10a03472a9e67da7e777722a2008bb6b455a234b

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/StateChangingCommands.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/StateChangingCommandsTest.kt
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/STRUCTURE.md
    - .planning/codebase/CONCERNS.md
    - .claude/CLAUDE.md
    - .planning/todos/completed/2026-12-20-move-state-changing-commands-into-its-own-file.md

key-decisions:
  - "CONCERNS.md says `a *Result type` where the plan said `a result`, because CommandContractArchitectureTest reads only types whose name ends in Result"

requirements-completed: [IDEM-01]

coverage:
  - id: D1
    description: "The list of state-changing commands stands alone in StateChangingCommands.kt with its name, type, content and order unchanged, and CommandOutcomes.kt lost only the list, its KDoc and its four imports"
    requirement: IDEM-01
    verification:
      - kind: other
        ref: "diff of both production files against 9d7749f1 (first verify command of Task 1), no output"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew :command-service:integrationTest --rerun (31 tests)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The completeness test moved unchanged into StateChangingCommandsTest and fails when a command is missing from the list"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/StateChangingCommandsTest.kt#the list of state changing commands holds every command of the contracts"
        status: pass
    human_judgment: false
  - id: D3
    description: "The codebase map and .claude/CLAUDE.md name the new file and the new test"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors typos vale"
        status: pass
    human_judgment: false
  - id: D4
    description: "The concern about restoring outcomes in CONCERNS.md says what each of its two named checks enforces and what stays with the developer"
    verification: []
    human_judgment: true
    rationale: "No check compares the sentence with the rules it describes"
  - id: D5
    description: "The todo lies in .planning/todos/completed with its outcome"
    verification:
      - kind: other
        ref: "test of the sixth verify command of Task 2"
        status: pass
    human_judgment: false

duration: 8min
completed: 2026-12-26
status: complete
---

# Quick Task 261226-qa1: Move STATE_CHANGING_COMMANDS into its own file Summary

**The list that every new state-changing command joins now stands in `StateChangingCommands.kt`, guarded by
`StateChangingCommandsTest`, and `CommandOutcomes.kt` is about the outcome restoration only.**

## Performance

- **Duration:** 8 min
- **Started:** 2026-12-26T12:30:44Z
- **Completed:** 2026-12-26T12:38:38Z
- **Tasks:** 2 of 2
- **Files changed:** 9

## Accomplishments

- The list and its completeness test stand in files that carry their name. `IdempotencyInterceptor` is untouched, and
  no behaviour, public name, event, catalogue or dependency changed.
- With `UnsubscribeStudent` taken out of the list, the moved test failed (nothing of this was committed):

  ```text
  StateChangingCommandsTest > the list of state changing commands holds every command of the contracts() FAILED
      org.opentest4j.AssertionFailedError at StateChangingCommandsTest.kt:23
  Some elements were missing: [class io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent]
  ```

- The three map documents and `.claude/CLAUDE.md` (one regenerated line) name the new places, and the todo is closed.

## Task Commits

1. **Task 1: Move the list and its completeness test into files of their own** - `09ae1441` (refactor)
2. **Task 2: Name the new place in the codebase map, regenerate CLAUDE.md and close the todo** - `10a03472` (docs)

The SUMMARY is not committed, as the batch brief says.

## Verification

Task 1, on the content of `09ae1441`:

| Command | Result |
|---|---|
| `diff` of the two production files against `9d7749f1` (first verify command) | exit 0, no output |
| `diff` of the two test files against `9d7749f1` (second verify command) | exit 0, no output |
| `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | first run: `:spotlessKotlinCheck` FAILED (KDoc wrap in the new test class); after the fix: `BUILD SUCCESSFUL in 43s`; run again on the commit: `BUILD SUCCESSFUL in 6s` |
| `mise x -- ./gradlew :command-service:test --rerun :command-service:componentTest --rerun :command-service:integrationTest --rerun --console=plain` | `BUILD SUCCESSFUL in 1m 27s`; 189, 13 and 31 tests, 0 failures, 0 skipped |

The second command of that table is narrower than it looks in one respect: in the passing gate run, `componentTest` and
`integrationTest` came from the build cache. The fourth command ran all three suites of the service for real.

Task 2, on the content of `10a03472`:

| Command | Result |
|---|---|
| Files that name the new place equal 4, lines that name `CommandOutcomes.kt` equal 1 | exit 0 |
| `grep -rnF 'CommandOutcomesTest' .planning/codebase .claude/CLAUDE.md` | grep exit 1, no line left |
| `ResultShape` at line 48 and the range `48-81` in `CONCERNS.md` | exit 0 |
| `mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors typos vale` | `lint summary: 6 steps, 6 passed, 0 failed, 0 skipped, 0 partial` |
| `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain` | `BUILD SUCCESSFUL in 36s` (tasks up to date) |
| The todo is in `completed` with `status: completed` and `## Outcome` | exit 0 |

Qodana was not run: the orchestrator runs it once for the batch. The pre-commit hook passed on both commits.

## Decisions Made

- The ADR-0029 questions about the changed artifacts answer yes, as the table of the plan says.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Narrowed one claim of the new CONCERNS.md sentence**
- **Found during:** Task 2
- **Issue:** The plan's text says that `CommandContractArchitectureTest` fails when "a result" has another shape. The
  rule selects types by `it.name.endsWith("Result")`, so a result type with another name is not read. The plan's own
  truth is that the concern claims only what its checks enforce.
- **Fix:** The sentence says "a `*Result` type" instead of "a result". The rest is the plan's text.
- **Files modified:** `.planning/codebase/CONCERNS.md`
- **Committed in:** `10a03472`

**2. [Rule 3 - Blocking] Re-wrapped the KDoc of the new test class**
- **Found during:** Task 1
- **Issue:** `spotlessKotlinCheck` rejected the line wrap.
- **Fix:** Wrapped as ktfmt writes it.
- **Committed in:** `09ae1441`

**3. Co-author line of the commits**
- The batch brief names `Claude Opus 5.6`. Both commits carry `Claude Sonnet 5.6`, the model that wrote them and the
  line that the session's attribution instruction gives.

**Total deviations:** 2 auto-fixed, 1 note on attribution. No scope change.

## Issues Encountered

None. The Vale step printed three `Google.FirstPerson` warnings in `docs/agent-skills-survey.md`, a file that this task
does not touch.

## Places to Report

For the orchestrator. The executor changed none of them.

- `.planning/STATE.md`, Pending Todos: the entry of this todo goes.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`, unit G4: this item is done, and its citation
  `ARCHITECTURE.md:260` is resolved.
- Line numbers that other items of the batch may move, not this one: the citations of
  `CommandServiceConfigurationEnhancer.kt` and of `CommandServiceConfiguration.kt` in the map.

## User Setup Required

None - no external service configuration required.

---
*Quick task: 261226-qa1*
*Completed: 2026-12-26*

## Self-Check: PASSED

The two commits and the three new or moved files were found.
