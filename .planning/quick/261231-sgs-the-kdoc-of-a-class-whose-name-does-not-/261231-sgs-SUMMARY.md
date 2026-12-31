---
phase: quick-261231-sgs
plan: 01
subsystem: documentation
tags: [kdoc, conventions, adr-0030, upstream]

requires: []
provides:
  - A KDoc rule that asks a class why it exists when its name does not tell
  - A sentence in ADR-0030 that allows a habit of this repository upstream where nothing contradicts it
affects: [every new class, work in upstream projects]

actuals:
  tokens: 2761
  tasks: 2
  commits: 2
commits: 2
plan_head_before: 7c0baa102fab83d68e22d0e700fc97dfa8a8314f
plan_head_after: 0fe8cb161726b62b4be80e52d41273658af043d0

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .planning/codebase/CONVENTIONS.md
    - .claude/CLAUDE.md
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md

key-decisions:
  - "The KDoc rule is written in CONVENTIONS.md; .claude/CLAUDE.md gets its first line from the generator"
  - "The sentence on our habits upstream stands in ADR-0030, in the paragraph that puts the rules of the target first"

patterns-established:
  - "The KDoc of a class whose name does not tell why it exists says what would go wrong or be missing without it"

requirements-completed: [TEST-10, DOC-03]

coverage:
  - id: D1
    description: "The KDoc conventions ask a class why it exists, and every session reads the first line of the rule"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "git grep -lF of the rule's first line lists only .claude/CLAUDE.md and CONVENTIONS.md"
        status: pass
      - kind: other
        ref: "mise x -- scripts/lint.sh claude-md claude-md-citations"
        status: pass
    human_judgment: true
    rationale: "The author has not seen the exact words of the rule, and only the author confirms that a text is clear"
  - id: D2
    description: "The KDoc of RecorderGuard says what happens without it, and an application without a recorder still does not start"
    requirement: "DOC-03"
    verification:
      - kind: unit
        ref: "backend/command-service DecisionCaptureTest#an application without a decision recorder does not start, so capture is never silently off"
        status: pass
    human_judgment: true
    rationale: "The test proves the behaviour; the wording of the KDoc is for the author to read"
  - id: D3
    description: "The JSON tests of a course name and a capacity use CreateCourse, and CourseDraft is gone"
    requirement: "TEST-10"
    verification:
      - kind: unit
        ref: "backend/serialization-jackson JsonRoundTripTest (33 tests, 0 failures)"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0030 allows a habit of this repository upstream when it contradicts neither the rules nor the style of the target"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "git apply --reverse --check of the two patches of the plan"
        status: pass
      - kind: other
        ref: "./gradlew spotlessCheck checkAdrs; scripts/lint.sh typos vale editorconfig latin-script link-cycles link-anchors"
        status: pass
    human_judgment: true
    rationale: "The author has not seen the exact sentence and note"

duration: 15min
completed: 2026-12-31
status: complete
---

# Quick task 261231-sgs: The KDoc of a class says why it exists Summary

**The KDoc conventions now ask a class why it exists when its name does not tell, `RecorderGuard` and one JSON test
follow the rule, and ADR-0030 allows our habits upstream where nothing there speaks against them.**

## Performance

- **Duration:** 15 min
- **Started:** 2026-12-31T14:06:54Z
- **Completed:** 2026-12-31T14:22:00Z
- **Tasks:** 2
- **Files modified:** 5

## Accomplishments

- New KDoc rule in `.planning/codebase/CONVENTIONS.md`. The generator added exactly one line to `.claude/CLAUDE.md`.
- The reason of `RecorderGuard` moved from a comment into its KDoc, and the KDoc of `enhance()` names the guard.
- The private class `CourseDraft` is gone, and its three tests use `CreateCourse`.
- ADR-0030 has the new sentence, the note of 2026-12-31 and the new date.

## Task Commits

1. **Task 1: Write the KDoc rule and bring the two classes in line with it** - `35b6c02d` (docs)
2. **Task 2: Allow our own habits in an upstream project where they contradict nothing** - `0fe8cb16` (docs)

## Check of the upstream skills (Task 2, step 2)

No text of `upstream-contribution`, `contribute-to-axoniq`, `contribute-to-detekt` or `contribute-to-gsd-core` forbids
what the new sentence allows. They say that the rules of the target win on the terms of ADR-0030, and two of them
(`contribute-to-detekt`, `contribute-to-gsd-core`) say that these rules win over the rules of this repository. Both are
about a conflict, and the new sentence applies only where there is none. The paragraph of ADR-0030 reads as one: our
working rules do not bind there, a habit may still be used, and only the approval gate stands above the target.

## Question 5 of ADR-0029

The change adds no new class, no new field that holds state and no new helper. It removes one class (`CourseDraft`).
The new texts stand where their neighbours stand: the rule in the list "KDoc" of the conventions, between the rules for
a test class and for a decision model; the reason in the KDoc of its class; the sentence and the note in ADR-0030, in
the paragraph on upstream rules and at the end of More Information.

## Decisions Made

None - followed plan as specified.

## Deviations from Plan

None - the texts of the plan were applied as they stand, with `git apply` on its two diff blocks. Gradle ran with
`--no-watch-fs`, and Task 1 got the checks of `verify-before-commit` before its commit too.

After the verification the orchestrator corrected the KDoc of `RecorderGuard`. The plan had taken its reason from an old
comment, which said that an application without a recorder fails only at its first command. The verifier showed that the
command service does not start in either case, because its command handlers and its event-sourced entities build the
storage engine at start. The guard matters only for an application that builds no storage engine at start. So the
reverse check of the plan's first patch no longer applies.

## Verification

Checks before the commit of Task 1 ran on the working tree with the content of `35b6c02d`. All Gradle calls also had
`--console=plain --no-watch-fs`.

| Command | Result | Commit |
| ------- | ------ | ------ |
| `mise x -- ./gradlew :serialization-jackson:check :command-service:check` | BUILD SUCCESSFUL | `35b6c02d` |
| `mise x -- ./gradlew spotlessCheck architectureTest :koverVerify :checkCoverageTiers` | BUILD SUCCESSFUL | `35b6c02d` |
| `git grep` gate of Task 1 | exit 0 | `35b6c02d` |
| `mise x -- scripts/lint.sh claude-md claude-md-citations` | 2 steps passed | `35b6c02d` |
| `git apply --reverse --check` of the two patches | exit 0 | content of `0fe8cb16` |
| `mise x -- ./gradlew spotlessCheck checkAdrs architectureTest` | BUILD SUCCESSFUL | content of `0fe8cb16` |
| `mise x -- scripts/lint.sh typos vale editorconfig latin-script link-cycles link-anchors` | 6 steps passed; 5 Vale warnings, none on a changed line | content of `0fe8cb16` |
| `mise x -- ./gradlew architectureTest :koverVerify :checkCoverageTiers spotlessCheck checkAdrs :serialization-jackson:check :command-service:check` | BUILD SUCCESSFUL | `0fe8cb16` |
| `mise x -- scripts/qodana.sh` | exit 0, 0 problems, analysed HEAD `0fe8cb16` | `0fe8cb16` |
| `git diff --name-only` against the merge base, without `.planning/quick` and `.planning/STATE.md` | the five files of `files_modified` | `0fe8cb16` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps passed | `0fe8cb16` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step passed | `0fe8cb16` |

The lint runs once more on the commit of this file; the executor reports that result to the orchestrator.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Before the merge, the author is shown the new bullet, the KDoc of `RecorderGuard`, and the sentence and note of
  ADR-0030.
- `.planning/STATE.md` is left to the orchestrator.

## Self-Check: PASSED

- The five files and this SUMMARY exist in the worktree.
- `35b6c02d` and `0fe8cb16` are ancestors of HEAD.
