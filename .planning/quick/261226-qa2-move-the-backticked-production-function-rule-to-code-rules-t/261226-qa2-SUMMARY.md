---
phase: quick-261226-qa2
plan: 01
subsystem: testing
tags: [konsist, architecture-rules, code-rules, naming]

requires:
  - phase: quick-261226-q9z
    provides: the earlier edit of another bullet of CONVENTIONS.md
  - phase: quick-261226-qa1
    provides: the earlier edit of ARCHITECTURE.md and of the generated section of .claude/CLAUDE.md
provides:
  - "ProductionFunctionNamingArchitectureTest in :code-rules, which owns the naming rule of production functions"
  - "RuleTagArchitectureTest reduced to the rules about tests that carry a rule tag"
affects: [split of :architecture-rules, catalogue package ownership, ArchitectureScopes ownership]

actuals:
  tokens: 6800
  tasks: 2
  commits: 2
commits: 2
plan_head_before: 66a2266636bcc42f8ba759b00f69bc66929b111d
plan_head_after: 3e3f02d57083c00c305381e9a3a0da959138cdac

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ProductionFunctionNamingArchitectureTest.kt
    - .planning/todos/completed/2026-12-20-move-the-backticked-production-function-rule-to-code-rules.md
  modified:
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/TESTING.md
    - .planning/codebase/ARCHITECTURE.md
    - .claude/CLAUDE.md

key-decisions:
  - "The naming rule of production functions has a class of its own in :code-rules and does not join TestNamingArchitectureTest, which is about test sources"

requirements-completed: [TEST-15]

coverage:
  - id: D1
    description: "A function with a backticked name in a main source set of a backend, tooling or build-logic module fails :code-rules:architectureTest, which names all three files, and leaves :architecture-rules:architectureTest green"
    requirement: TEST-15
    verification:
      - kind: other
        ref: "planted PlantedProseName.kt files, first automated command of Task 1"
        status: pass
    human_judgment: false
  - id: D2
    description: "The planted case of the rule moved with it (2 tests in the new class), and RuleTagArchitectureTest holds its 5 remaining tests"
    requirement: TEST-15
    verification:
      - kind: unit
        ref: "mise x -- ./gradlew :code-rules:check :architecture-rules:check"
        status: pass
    human_judgment: false
  - id: D3
    description: "The KDoc of RuleTagArchitectureTest opens with why the name of a test belongs to its tag"
    verification: []
    human_judgment: true
    rationale: "No check reads the wording of a KDoc"
  - id: D4
    description: "RuleCatalogue holds no reader for a rule of another module, and docs/catalogues is unchanged by regeneration"
    verification:
      - kind: other
        ref: "grep -c backtickedFunctionNames RuleCatalogue.kt equals 0"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew :architecture-rules:generateCatalogues && git diff --exit-code -- docs/catalogues"
        status: pass
    human_judgment: false
  - id: D5
    description: "The codebase map and .claude/CLAUDE.md name the new place, the todo is closed and the pending todos cite the right lines"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh claude-md claude-md-citations typos vale link-cycles link-anchors, and the gates of Task 2"
        status: pass
    human_judgment: false

duration: 5min
completed: 2026-12-26
status: complete
---

# Quick task 261226-qa2: Move the backticked-production-function rule to :code-rules Summary

**The rule that production code declares no function with a backticked name now stands in
`ProductionFunctionNamingArchitectureTest` of `:code-rules`, with its reader and planted case, and what it accepts and
rejects did not change.**

## Performance

- **Duration:** about 5 min
- **Started:** 2026-12-26T13:04:32Z
- **Completed:** 2026-12-26T13:09:00Z
- **Tasks:** 2
- **Files modified:** 13 (3 Kotlin, 3 map documents, `.claude/CLAUDE.md`, 6 todos)

## Accomplishments

- The rule, its private reader, its pattern (character for character) and its planted case stand in a class named after
  the rule. `RuleCatalogue` lost the reader and the pattern with no forwarder.
- `RuleTagArchitectureTest` holds only the rules about tagged tests, and its KDoc opens with why a test name belongs to
  its tag.
- The map names the new class, `.claude/CLAUDE.md` is regenerated, five pending todos are corrected and the todo of
  this item is closed.

## Task Commits

1. **Task 1: Move the rule, its reader and its planted case** - `fd3aa308` (refactor)
2. **Task 2: Name the new place, regenerate CLAUDE.md, close the todo** - `3e3f02d5` (docs)

## Decisions Made

None beyond the plan.

## Deviations from Plan

The tasks were executed as written. One difference from the batch brief: the brief asks for the commit trailer
`Co-Authored-By: Claude Opus 5.6`. Both commits carry `Co-Authored-By: Claude Sonnet 5.6`, the model that wrote them,
which is also what the attribution instruction of this session says.

Notes:

- The line of CONVENTIONS.md that the todo on the subscribe and unsubscribe results cites, 76, had not moved.
- The regeneration dropped the blank line before "Anti-Patterns" in `.claude/CLAUDE.md`, as the plan expected, so the
  Build Rules citations are `:484-485` and `:486-494`.
- The probe-test bullet of TESTING.md grew by one line. No pending todo cites a line of that document.

## Issues Encountered

None.

## Verification

Task 1, on the content of `fd3aa308` (run on the staged files, and again after the commit as the tracer gate):

| Command | Result |
|---|---|
| `bash -c '…'` with the three planted files (first automated command of Task 1) | exit 0; `:code-rules` named all three files, `:architecture-rules` passed, no planted file left |
| `mise x -- ./gradlew :code-rules:check :architecture-rules:check :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | `BUILD SUCCESSFUL`; new class 2 tests, `RuleTagArchitectureTest` 5, no failures |
| `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain && git diff --exit-code -- docs/catalogues` | `BUILD SUCCESSFUL`, no diff |
| `test "$(grep -c 'backtickedFunctionNames' …/RuleCatalogue.kt)" -eq 0` | exit 0 |

Task 2, on the content of `3e3f02d5`:

| Command | Result |
|---|---|
| `mise x -- scripts/lint.sh claude-md claude-md-citations typos vale link-cycles link-anchors` | 6 passed, 0 failed |
| `p="$(grep -oE '…/ProductionFunctionNamingArchitectureTest\.kt' .planning/codebase/CONVENTIONS.md)" && test -f "$p"` | exit 0 |
| `test "$(grep -c '^- Use camelCase in production code.*…' .claude/CLAUDE.md)" -eq 1` | exit 0 |
| `test "$(grep -c 'RuleTagArchitectureTest' .planning/codebase/CONVENTIONS.md)" -eq 0` | exit 0 |
| `sed -n` on the cited lines of `RuleCatalogue.kt` and `RuleTagArchitectureTest.kt` | exit 0 |
| `bash -c 'cited() …'` on the three citations of the pending todos | exit 0 |
| todo in `completed/` with `status: completed` and `## Outcome` | exit 0 |
| `mise x -- ./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL` |

`scripts/qodana.sh` was not run: the orchestrator runs it once for the batch.

## Left to the orchestrator

- `.planning/STATE.md`: record the quick task.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`: unit G4.
- `scripts/qodana.sh` on the merged branch, and `mise x -- scripts/lint.sh` before the push.

Places that name the old class and stay as they are, as the plan decided: ADR-0009, `orchestrate-gsd` (list of hot
files) and the bullet on requirement tags in `.planning/codebase/TESTING.md`.

## Self-Check: PASSED

- FOUND: `ProductionFunctionNamingArchitectureTest.kt` and the completed todo.
- FOUND: `fd3aa308` and `3e3f02d5`, both ancestors of HEAD.
