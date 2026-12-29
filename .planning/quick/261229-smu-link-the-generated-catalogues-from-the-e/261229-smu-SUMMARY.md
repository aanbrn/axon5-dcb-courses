---
phase: quick-261229-smu
plan: 01
subsystem: documentation
tags: [event-modeling, konsist, architecture-test, catalogues]
requires:
  - phase: quick-261229-o5h
    provides: the final names of the decision keys
provides:
  - Event Model pages that link the generated catalogues instead of copying their rows
  - page test rules for catalogue links, names, repeated rows, types and alt texts
  - the requirement of every business code in the catalogue of rejection codes
affects: [G11, G12, phase-08-course-rename]
estimate_ref: { tokens: 30000, tasks: 3 }
actuals:
  tokens: 15210
  tasks: 3
  commits: 4
commits: 4
plan_head_before: 5c758120f508ab96401692165b41458942ca7003
plan_head_after: 9cb58032771f46356a58bf723922be9138143694
key-files:
  created: []
  modified:
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt
    - docs/templates/event-model-slice.md
    - docs/event-model/create-course.md
    - docs/event-model/register-student.md
    - docs/event-model/subscribe-student.md
    - docs/event-model/unsubscribe-student.md
    - docs/event-model/overview.md
    - docs/catalogues/rejection-codes.md
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CreateCourse.kt
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/RegisterStudent.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyRejection.kt
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/completed/2026-12-20-link-the-generated-catalogues-from-the-event-model-pages.md
key-decisions:
  - "The planted alt text case is a raw string with trimIndent(), because detekt StringShouldBeRawString rejects the escaped literal of the plan"
  - "The page test builds a set of known types, filters unknown names once and flattens its problem lists, which resolves three Qodana findings without a change of behaviour or order"
patterns-established:
  - "A page names a code or a requirement ID where its story needs one and links the generated catalogue page for the rest"
requirements-completed: [DOC-05, TEST-15]
coverage:
  - id: D1
    description: "The four slice pages link both catalogues, repeat none of their rows and list no requirement tags of tests"
    requirement: DOC-05
    verification:
      - kind: other
        ref: "EventModelPageArchitectureTest#every page links the catalogues, names only their rows and repeats none"
        status: pass
      - kind: other
        ref: "git grep -nE 'tagged .(SUBS|STUD|COURSE|IDEM)-' -- docs/event-model"
        status: pass
    human_judgment: false
  - id: D2
    description: "The page test reports a missing catalogue link, an unknown code or requirement ID, a repeated row, an unknown type and a frame that an alt text lacks, and accepts the key of a tag"
    requirement: TEST-15
    verification:
      - kind: unit
        ref: "EventModelPageArchitectureTest#a missing catalogue link, a name without a row and a repeated row are reported"
        status: pass
      - kind: unit
        ref: "EventModelPageArchitectureTest#the types that a page names are its code spans in Pascal case and the events of its diagram"
        status: pass
      - kind: unit
        ref: "EventModelPageArchitectureTest#a frame that the alt text of the diagram does not name is reported by its name"
        status: pass
    human_judgment: false
  - id: D3
    description: "The catalogue of rejection codes names the requirement of every business code"
    requirement: DOC-05
    verification:
      - kind: other
        ref: "git diff --numstat against the merge base for docs/catalogues (4 added, 4 removed, one file)"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew :architecture-rules:check (CatalogueArchitectureTest)"
        status: pass
    human_judgment: false
  - id: D4
    description: "Every relative link of the pages resolves"
    verification:
      - kind: other
        ref: "perl relative link check of docs/event-model/*.md, Task 1 verify of the plan"
        status: pass
    human_judgment: false
  - id: D5
    description: "Each page still tells its story with the codes its examples need, and the template asks for the same form without the reasons of ADR-0017 or history"
    requirement: DOC-05
    verification:
      - kind: other
        ref: "git grep -nE 'overlays a toolbar|never checked for rendering|checks only that' -- docs/templates/event-model-slice.md"
        status: pass
    human_judgment: true
    rationale: "Whether a page reads well and the template asks for the same form is a judgment that no test makes"
  - id: D6
    description: "The todo lies in completed with its outcome, and unit G10 of the work plan is marked as done"
    verification:
      - kind: other
        ref: "Task 3 grep and awk verify commands of the plan"
        status: pass
    human_judgment: false
  - id: D7
    description: "Qodana reports zero problems and every lint step passes on the committed tree"
    verification:
      - kind: other
        ref: "scripts/qodana.sh on 9cb58032"
        status: pass
      - kind: other
        ref: "mise x -- scripts/lint.sh on 9cb58032"
        status: pass
    human_judgment: false
duration: 52min
completed: 2026-12-29
status: complete
---

# Quick task 261229-smu: Link the generated catalogues from the Event Model pages Summary

**The four Event Model pages link the generated catalogues instead of copying their rows, and
`EventModelPageArchitectureTest` now fails on a missing link, an unknown code, requirement ID or type, a repeated row
and an alt text that lacks a frame.**

## Performance

- **Duration:** 52 min, including the waits for Qodana runs of other agents and the full lint on a loaded machine
- **Started:** 2026-12-29T14:27:51Z
- **Completed:** 2026-12-29T15:20:12Z
- **Tasks:** 3
- **Files modified:** 13

## Task Commits

1. **Task 1: The four pages link the catalogues, and the page test checks it** - `923e4479` (docs)
2. **Task 2: The page test checks every type and alt text, and the template asks for the new form** - `e91f1b07` (test)
3. **Task 3: Close the todo and mark the unit** - `eb38a237` (docs)
4. **Task 3: Resolve the Qodana findings** - `9cb58032` (refactor)

Each `tdd="true"` task has one commit, as the plan asks, so the RED state is recorded here and not as a `test` commit.

## Failed runs before the change

Both runs: `mise x -- ./gradlew :architecture-rules:architectureTest --tests '*EventModelPageArchitectureTest'
--no-watch-fs --console=plain`. `gsd-tools check tdd-red-evidence` returned `RED_EVIDENCE_OK` for each target rule.

| Run                                  | Tests | Failed | Tests after the change |
| ------------------------------------ | ----- | ------ | ---------------------- |
| Task 1, old pages                    | 17    | 1      | 17, none failed        |
| Task 2, `CourseOpened` planted       | 21    | 2      | 21, none failed        |

Task 1 message:

```text
a page breaks the rule about the generated catalogues of docs/templates/event-model-slice.md; a code span in kebab case
is read as a rejection code, unless it is a tag key, and a word such as SUBS-05 as a requirement ID
Map should be empty, but was {CreateCourse=[no link to ../catalogues/rejection-codes.md, a table repeats the row
`course-already-exists` of ../catalogues/rejection-codes.md, ... no link to ../catalogues/business-rules.md], ...}
```

It named both missing links for each of the four pages and 13 repeated rows: 3 on create, 2 on register, 6 on subscribe
and 2 on unsubscribe.

Task 2 messages:

```text
a page or its diagram names a type that the backend neither declares nor imports, such as a renamed event; a code span
in Pascal case is read as a type
Map should be empty, but was {subscribe-student=[CourseRenamed]}.

the alt text of a diagram does not name a frame that the diagram shows, such as a renamed event
Map should be empty, but was {create-course=[CourseCreated]}.
```

The planted alt text was taken back before the commit.

## Verification

| Command                                                                                                                                                                                              | Result                                        | Commit                        |
| ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------- | ----------------------------- |
| `mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest :contracts-kernel:check :contracts-commands:check checkDiagrams :koverVerify :checkCoverageTiers spotlessCheck --no-watch-fs --console=plain` | `BUILD SUCCESSFUL`                            | `923e4479`, `9cb58032`        |
| `mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest checkDiagrams :koverVerify :checkCoverageTiers spotlessCheck --no-watch-fs --console=plain`                                | `BUILD SUCCESSFUL`                            | content of `e91f1b07`         |
| Catalogue diff is exactly `4 4 docs/catalogues/rejection-codes.md`                                                                                                                                   | pass                                          | `923e4479`, `9cb58032`        |
| `git grep` for tagged requirement IDs in `docs/event-model`                                                                                                                                          | no lines                                      | `923e4479`, `9cb58032`        |
| Relative link check of `docs/event-model/*.md`                                                                                                                                                       | pass                                          | `923e4479`, `9cb58032`        |
| `git grep` for the history phrases in the template; two catalogue links in the template                                                                                                              | no lines; 2                                   | content of `e91f1b07`         |
| `mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig`                                                                                                             | 6 passed                                      | `923e4479`, content of `e91f1b07` |
| `scripts/qodana.sh`                                                                                                                                                                                   | exit 255, 3 problems                          | `eb38a237`                    |
| `scripts/qodana.sh`                                                                                                                                                                                   | exit 0, 0 problems                            | `9cb58032`                    |
| `mise x -- scripts/lint.sh`                                                                                                                                                                           | 18 passed, 0 failed, 0 skipped                | `eb38a237`, `9cb58032`        |
| Todo state and unit G10 (grep and awk of Task 3)                                                                                                                                                      | pass                                          | `eb38a237`, `9cb58032`        |

"Content of" a commit means that the command ran on the working tree just before the commit, with the same files.

## Decisions Made

See `key-decisions`. Otherwise the texts of the plan were applied as they stand.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] detekt rejects the planted alt text case of Block D**

- **Found during:** Task 2
- **Issue:** `:architecture-rules:detektArchitectureTest` reported `StringShouldBeRawString` on the literal of the case.
- **Fix:** The literal became a raw string with `trimIndent()`, which says the same. Execution stopped to report the
  finding first, and the orchestrator accepted this replacement.
- **Committed in:** `e91f1b07`

**2. [Rule 3 - Blocking] Qodana reports three findings in the code of Blocks A and D**

- **Found during:** Task 3
- **Issue:** `ConvertArgumentToSet` once and `CollectionConcatenationToBuildCollection` twice.
- **Fix:** The known types are collected into a set, the unknown names are filtered with one `filterNot`, and the three
  problem lists are flattened. Gradle checks, Qodana and the full lint ran again.
- **Committed in:** `9cb58032`

### Changes that the orchestrator asked for

- `scripts/qodana.sh` ran without `QODANA_WORK_DIR`, and the step that deletes the work directory was skipped, because
  the default directory holds the shared cache.
- The commit trailer names Claude Sonnet 5.6, the model that the executing session names, and not the one of the first
  task text.
- The executor commits this file.

**Total deviations:** 2 auto-fixed (2 blocking). No check, suppression, baseline or configuration changed.

## Issues Encountered

- Another agent's Qodana ran at both Qodana starts, so each run waited for it.
- The full lint took long on the loaded machine: its shell test step alone ran 1305 s and later 650 s.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- G11: the relative path that its todo cites in the page test is now at line 479, not at line 470 as the plan foresaw.
- The pull request still has to be pushed by the orchestrator. The full lint ran on `9cb58032`, before the commit of
  this file.

## Self-Check: PASSED

- The 13 files of `key-files` are in the diff from `5c758120` to `9cb58032`.
- Commits `923e4479`, `e91f1b07`, `eb38a237` and `9cb58032` are ancestors of `HEAD`.
