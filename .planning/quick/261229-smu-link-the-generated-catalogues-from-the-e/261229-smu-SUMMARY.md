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
  tokens: 18269
  tasks: 3
  commits: 12
commits: 12
plan_head_before: 5c758120f508ab96401692165b41458942ca7003
plan_head_after: b72a2462681027ebdb9acd90441b5533abf1ebfe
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
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt
key-decisions:
  - "The planted alt text case is a raw string with trimIndent(), because detekt StringShouldBeRawString rejects the escaped literal of the plan"
  - "The page test builds a set of known types, filters unknown names once and flattens its problem lists, which resolves three Qodana findings without a change of behaviour or order"
  - "The page test builds its requirement ID pattern from Requirements.ID_FORMAT; its rejection code pattern stays stricter than RejectionCode, because a one-word code span is ordinary text"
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
    description: "The page test reports a missing catalogue link, an unknown code or requirement ID, a repeated row, an unknown type or command or event frame, a frame that an alt text lacks and a frame name that only an alt text has, and accepts the key of a tag"
    requirement: TEST-15
    verification:
      - kind: unit
        ref: "EventModelPageArchitectureTest#a missing catalogue link, a name without a row and a repeated row are reported"
        status: pass
      - kind: unit
        ref: "EventModelPageArchitectureTest#the types that a page names are its code spans in Pascal case and the commands and events of its diagram"
        status: pass
      - kind: unit
        ref: "EventModelPageArchitectureTest#a frame that the alt text of the diagram does not name is reported by its name"
        status: pass
      - kind: unit
        ref: "EventModelPageArchitectureTest#a name in the alt text that no frame of the diagram has is reported"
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
and an alt text whose frame names differ from those of its diagram.**

## Performance

- **Duration:** 52 min, including the waits for Qodana runs of other agents and the full lint on a loaded machine
- **Started:** 2026-12-29T14:27:51Z
- **Completed:** 2026-12-29T15:20:12Z
- **Tasks:** 3
- **Files modified:** 14, one of them added by the gap closing below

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

## Verification gaps closed

The verifier found two false sentences and a frame check that was narrower than the goal of the task. A second executor
closed them on top of `3162476a`.

| Commit     | What                                                                                                        |
| ---------- | ----------------------------------------------------------------------------------------------------------- |
| `516a28ed` | The order of the two creation rules cites IDEM-02; the overview no longer claims that every mismatch fails; |
|            | the unsubscribe page names "a rejection with a stable code", as the other three pages do                    |
| `cf1922bc` | `cmd` frames must be backend types; an alt text names no frame that its diagram lacks                       |
| `fc83554b` | The page test builds its requirement ID pattern from `Requirements.ID_FORMAT`; a comment says why the       |
|            | rejection code pattern is stricter than `RejectionCode`                                                     |
| `b72a2462` | The row of unit G10 says what the page test checks                                                          |

**Red:** the planted cases ran before the rules, with a stub for the new function: 22 tests, 2 failed, each on its
assertion (`SellSeat` missing from the types; `SeatExpelled` not reported). `gsd-tools check tdd-red-evidence` returned
`RED_EVIDENCE_OK` for both.

**Green:** 23 tests, none failed. No page of today breaks the new rules.

**On the real pages:** with `tf 09 cmd ArchiveCourse` planted in `create-course.mmd` and `StudentExpelled` in the alt
text of `register-student.md`, 4 of 23 tests failed: the type rule named `create-course=[ArchiveCourse]`, the new alt
text rule `register-student=[StudentExpelled]`, and the alt text completeness and overview rules named `ArchiveCourse`
as well. Both files were restored.

| Command                                                                                                                                                                                                              | Result                                    | Commit     |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------- | ---------- |
| `mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest :contracts-kernel:check :contracts-commands:check checkDiagrams :koverVerify :checkCoverageTiers spotlessCheck --no-watch-fs --console=plain` | `BUILD SUCCESSFUL`                        | `b72a2462` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`                                                                                                                                                         | 17 passed, 0 failed                       | `b72a2462` |
| `scripts/qodana.sh`, default work directory                                                                                                                                                                          | exit 0, 0 problems, HEAD `b72a2462`       | `b72a2462` |

**Deviations of this round:**

- [Rule 3 - Blocking] `Requirements.ID_FORMAT` lost its `^` and `$`, so that the page test can search for the form
  inside prose. Its only use is `matches`, which takes the whole string either way. This adds `Requirements.kt` to the
  changed files.
- The new rule on the alt texts and its planted case are tests of their own, not a second half of the completeness rule.
- The template is unchanged, because no sentence of it became untrue.
- The shell tests did not run, as instructed: no script changed. The orchestrator runs them before the push.

`commits:` counts the whole range `plan_head_before..plan_head_after`: the four commits of the first run, the four
above, the commit of the first SUMMARY, the two merges of the lane and one commit of `main`.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- G11: the relative path that its todo cites in the page test is now at line 514, not at line 470 as the plan foresaw.
- G12: the page test now imports `Requirements` from the catalogue package, so in `:backend-rules` its suite needs a
  dependency on `:catalogues`. The plan of the first run said that the test imports nothing from that package.
- The pull request still has to be pushed by the orchestrator. The full lint, shell tests included, ran last on
  `9cb58032`.

## Self-Check: PASSED

- The 13 files of the first run are in the diff from `5c758120` to `9cb58032`.
- Commits `923e4479`, `e91f1b07`, `eb38a237` and `9cb58032` are ancestors of `HEAD`.
- Commits `516a28ed`, `cf1922bc`, `fc83554b` and `b72a2462` are ancestors of `HEAD`, and their six files are in the diff
  from `3162476a` to `b72a2462`.
