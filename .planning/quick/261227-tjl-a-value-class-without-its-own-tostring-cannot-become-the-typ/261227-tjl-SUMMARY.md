---
phase: quick-261227-tjl
plan: 01
subsystem: testing
tags: [konsist, architecture-rules, dcb, event-tags, value-classes]

requires: []
provides:
  - "An architecture rule that fails the build on an `@EventTag` property whose value class has no `toString()` of its own"
affects: [event contracts, new entity ID classes]

actuals:
  tokens: 2395
  tasks: 2
  commits: 2
plan_head_before: b1a37bde1cb79339187f259633ad85a4573ce0fb
plan_head_after: 34ce2b9a4f0840ba017cfa62a5d79f71a8bff8cc

tech-stack:
  added: []
  patterns:
    - "An architecture rule and its planted cases call the same readers over a `KoScope`"

key-files:
  created:
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt
    - .planning/todos/completed/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md
  modified: []

key-decisions:
  - "The planted overload `toString(prefix)` overrides an interface method, so the parameter condition of the reader is tested; a plain overload is already excluded by the override condition"

requirements-completed: [IDEM-04]

coverage:
  - id: D1
    description: "The architecture suite fails on a value class without its own toString() in the type of a tagged property (plain, nullable, collection element at any depth) and names the file, the line and the property"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt#a value class with only the text of the compiler is reported"
        status: pass
      - kind: other
        ref: "Task 1 verify command 1: a PlantedTag.kt in the production sources of :contracts-events is reported as PlantedTag.kt:3"
        status: pass
    human_judgment: false
  - id: D2
    description: "A companion toString(), an overload with a parameter and the text of a wrapped value do not count, and a tagged property without a written type is reported"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "EventTagValueArchitectureTest.kt#a value class with only the text of the compiler is reported"
        status: pass
      - kind: other
        ref: "temporary mutations of the parameter, nesting and missing-type conditions, each failing that test"
        status: pass
    human_judgment: false
  - id: D3
    description: "The rule passes on the current contracts, accepts value classes with their own toString() and untagged properties, and fails when it finds no tagged property"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "EventTagValueArchitectureTest.kt#every value class in the type of a tagged property declares its own toString"
        status: pass
      - kind: unit
        ref: "EventTagValueArchitectureTest.kt#a value class with its own toString and an untagged property are accepted"
        status: pass
      - kind: other
        ref: "temporary mutation of the annotation name: all three tests fail, the backend one on the empty list"
        status: pass
    human_judgment: false
  - id: D4
    description: "The KDoc of the rule names IDEM-04, ADR-0007, ADR-0026 and UP-0004"
    verification:
      - kind: other
        ref: "grep of each ID in the KDoc of EventTagValueArchitectureTest.kt"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo lies in .planning/todos/completed with its outcome"
    verification:
      - kind: other
        ref: "Task 2 verify command 1"
        status: pass
    human_judgment: false

duration: 6min
completed: 2026-12-27
status: complete
---

# Quick task 261227-tjl: a value class without its own toString() cannot become the type of a tag

**`EventTagValueArchitectureTest` fails the build when an `@EventTag` property of the backend names a value class
without its own `toString()`, or has no written type.**

## Performance

- **Duration:** about 6 min
- **Started:** 2026-12-27T14:44:45Z
- **Completed:** 2026-12-27T14:49:20Z
- **Tasks:** 2 of 2
- **Files changed:** 2 (the new test class and the moved todo)

## Accomplishments

- The rule reads every source set of the backend and reports the location and text of each violating property.
- Its planted cases are permanent: one test for the reported properties and one for the accepted ones.
- The todo is closed with its outcome and one correction to its Problem section.

## Task Commits

1. **Task 1: fail the build on a tag whose value class has no text of its own** - `665c9feb` (test)
2. **Task 2: close the todo** - `34ce2b9a` (docs)

The tracer gate after Task 1 (end-of-phase mode, automated verify only): both verify commands ran again on `665c9feb`
and passed.

## Passages that the rule leaves incomplete

Line numbers checked with `grep` on this worktree. No file of this list was edited.

- `.planning/codebase/ARCHITECTURE.md:262`, bullet "Architecture rules fail the build": the list of suites of
  `:architecture-rules` lacks `EventTagValueArchitectureTest`. `.claude/CLAUDE.md:389` repeats the bullet and is
  regenerated from it.
- `.planning/codebase/CONVENTIONS.md:85-87`, the bullet on declaring entity IDs: it asks for the canonical `toString()`
  and names no check.
- `.planning/codebase/CONVENTIONS.md:194-195`, the bullet on `@EventTag` keys: it names no check of the tag text.
- `docs/adr/0007-kotlin-ids-tags-and-serialization.md:101-109`, section Confirmation: the guards of the tag text do not
  include the new rule.
- `.planning/STATE.md:213` still lists the todo as pending, with the old path (the orchestrator owns it).

Two places stay right: `docs/adr/0009-repository-layout-and-project-naming.md:113-118` lists the rules that the module
got on its split, and `docs/tooling.md:115-117` names some rules as examples.

## Finding outside this item

`KotlinTagResolver` gives a tagged collection one tag with the text of the whole list
(`Tag.of(key, value.toString())`). The `AnnotationBasedTagResolver` of Axon 5.4.3 tags each element (its
`createTagsForValue` handles `Iterable` and `Map`, checked with `javap`), and D-20 permits `List<CourseId>` in an event.
Criteria for one course would not find such an event. No event tags a collection today. The orchestrator decides with
the author whether this becomes a todo; nothing was changed for it.

## Decisions Made

- The planted `LookalikeId` implements an interface with `toString(prefix)`, so its overload carries `override` and only
  the parameter condition keeps it out.

## Deviations from Plan

None - plan executed as written. Additions beyond it: the mutation checks of the coverage block, on the new file only,
restored with `git checkout -- <file>` before Task 2.

## Verification

| Command | Result | Commit |
|---|---|---|
| `mise x -- ./gradlew spotlessApply --console=plain` | `BUILD SUCCESSFUL` | content of `665c9feb`, before it |
| Task 1 verify 1: `bash -c 'f=.../PlantedTag.kt; ...; ! mise x -- ./gradlew :architecture-rules:architectureTest --tests "*EventTagValueArchitectureTest" --console=plain ... && grep -q "PlantedTag.kt:3:" ...'` (verbatim as in the plan) | exit 0; 3 tests, 1 failure naming `PlantedTag.kt:3:20` | staged content of `665c9feb`, and again on `665c9feb` |
| `mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | staged content of `665c9feb`, and again on `665c9feb` |
| Task 2 verify 1 (the todo moved, marked completed, with Outcome) | exit 0 | staged content of `34ce2b9a` |
| `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles link-anchors` | 6 steps passed; Vale 0 errors, 4 warnings in two files this task did not touch | staged content of `34ce2b9a` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | staged content of `34ce2b9a` |

In the first full check, `:architecture-rules:architectureTest`, its detekt task and `:code-rules:architectureTest`
executed. The suites of the other modules that the coverage rules read came from the build cache, because their inputs
did not change.

## Not checked

- Qodana and the full `scripts/lint.sh`: the orchestrator runs both on the merged branch.
- Removing `toString()` from `CourseId` itself was not repeated here; planning did it on a scratch copy, and this run
  used the planted file of the verify command.

## Issues Encountered

- Both commits end with `Co-Authored-By: Claude Opus 5.6`, as the dispatch asked, while the executor's own system prompt
  names its model as Claude Sonnet 5.6. The orchestrator decides whether the trailer is right.

## User Setup Required

None.

## Self-Check: PASSED

Both created files exist, and `665c9feb` and `34ce2b9a` are ancestors of HEAD.
