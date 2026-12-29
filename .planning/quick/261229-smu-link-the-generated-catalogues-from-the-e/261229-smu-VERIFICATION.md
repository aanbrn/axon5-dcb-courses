---
phase: quick-261229-smu
verified: 2026-12-29T16:09:15Z
status: passed
score: 11/11 must-haves verified
covered_files:
  - ".planning/quick/261229-smu-link-the-generated-catalogues-from-the-e/261229-smu-PLAN.md"
  - ".planning/quick/261229-smu-link-the-generated-catalogues-from-the-e/261229-smu-SUMMARY.md"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt"
  - "backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt"
  - "backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CreateCourse.kt"
  - "backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/RegisterStudent.kt"
  - "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyRejection.kt"
  - "docs/catalogues/rejection-codes.md"
  - "docs/event-model/create-course.md"
  - "docs/event-model/overview.md"
  - "docs/event-model/register-student.md"
  - "docs/event-model/subscribe-student.md"
  - "docs/event-model/unsubscribe-student.md"
  - "docs/templates/event-model-slice.md"
covered_digest: "v4:sha256:3868cf265ef552153511d0df97b0b6173a6d83ef408a167dde52f5d1341622b8"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 8/11
  gaps_closed:
    - "Every changed statement of the pages, the overview, the template and the KDoc matches the code"
    - "EventModelPageArchitectureTest fails when a page names a diagram frame that does not exist"
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-smu: Link the generated catalogues from the Event Model pages, Verification Report

**Goal:** The generated catalogues own the rejection codes, the business rules and their tests. Every Event Modeling page
links them instead of copying their rows, the template says so, and `EventModelPageArchitectureTest` fails when a page
names a code, a requirement, a type or a diagram frame that does not exist, repeats a catalogue row or lacks a link.

**Verified:** 2026-12-29T16:09:15Z at `6f8ee3ef`, after the merge of `main` (#372)
**Status:** passed
**Re-verification:** Yes, after gap closure (`3162476a..8f673cd1`)

## Refresh after the merge of `main`

`6f8ee3ef` merges `3b666b54` (#372, the split of ADR-0007) into `e8909eaf`. The tables above that name a command or a
planted case record the run on `8f673cd1`; this section records what was checked on the merge.

A replay of the merge with `git merge-tree` conflicts in two files, and the commit differs from the replay only in their
resolutions:

- `docs/event-model/register-student.md`: the bullets of this task, with the new title of ADR-0007 from `main`. The
  title equals the heading of the ADR. No other page or the template cites ADR-0007.
- `.planning/STATE.md`: the rows of both quick tasks stay, and the last activity is that of this task, the later one.

The work plan merged without a conflict and holds the done lines of both F4 and G10. Of the covered files only
`register-student.md` changed since `8f673cd1`, in that one line. `git diff --stat b72a2462 HEAD -- backend` is still
empty, so the Qodana evidence of the SUMMARY covers the same backend.

| Command | Result on `6f8ee3ef` |
| ------- | -------------------- |
| `./gradlew :architecture-rules:check checkAdrs spotlessCheck --no-watch-fs` | BUILD SUCCESSFUL, `architectureTest` executed: 96 tests, 0 failed; `checkAdrs` from cache |
| `scripts/lint.sh vale typos link-anchors link-cycles` | 4 steps passed; Vale 0 errors, its 5 warnings are in files that this task does not change |
| Relative links of the pages, tagged IDs, catalogue diff against `origin/main` | links resolve, no tagged ID, `4 4 docs/catalogues/rejection-codes.md` |

## Goal Achievement

Both gaps of the first round are closed. The two sentences now match the code, `cmd` frames are checked against the
backend, and an alt text that names a frame its diagram lacks fails.

### Observable Truths

| #  | Truth | Status | Evidence |
| -- | ----- | ------ | -------- |
| 1  | The four pages link both catalogues, repeat no row, list no requirement tags of tests and still tell their story with codes | VERIFIED | `git grep` for tagged IDs finds nothing; the catalogue rule passes; since the first round the subscribe page is unchanged and the register page differs only in the title of ADR-0007, from `main` |
| 2  | The test passes on the pages and overview and fails on a missing link, an unknown code or ID, a repeated row, an unknown type and an alt text that lacks a frame | VERIFIED | 23 tests, 0 failed in a `--rerun`; the planted cases of the suite cover each rule |
| 3  | A correct page is not rejected for a tag key or a library type, and every failure says how the name was read | VERIFIED | `tagKeys` and the import names are still in place; the new alt text message states its reading rule; harmless words planted and accepted |
| 4  | The catalogue names the requirement of every business code, and the pages lose no fact | VERIFIED | Catalogue diff against the merge base is still `4 4 docs/catalogues/rejection-codes.md` |
| 5  | The template asks for the same form, cites ADR-0017 and holds no history | VERIFIED | Template unchanged since the first round; `git grep` for the history phrases finds nothing |
| 6  | Every relative link of the pages resolves | VERIFIED | perl check of the plan and the `link-anchors` step pass |
| 7  | Qodana reports zero problems and every lint step passes | VERIFIED | Lint: 17 of 17 selected steps passed here. Qodana: not run, evidence taken from the SUMMARY (exit 0, 0 problems on `b72a2462`); `git diff --stat b72a2462 HEAD -- backend` is empty |
| 8  | The todo lies in `completed` with its outcome, and unit G10 is marked as done | VERIFIED | Both commands of the plan pass |
| 9  | Every changed statement of the pages, overview, template and KDoc matches the code | VERIFIED | See below |
| 10 | `docs/catalogues` equals the output of the generator | VERIFIED | `CatalogueArchitectureTest` passes in the `--rerun` of the suite |
| 11 | The test fails on a diagram frame that does not exist | VERIFIED | Planted `cmd` frame and alt text name both fail; see below |

**Score:** 11/11 truths verified (0 present, behavior-unverified)

### The failed truths of the first round

**Truth 9.**

- `create-course.md` says the order of the two rules is fixed, ID before name, and cites IDEM-02. The handler's `when`
  has that order (`CreateCourseSlice.kt`), the two tests that prove it are tagged IDEM-02 (`CreateCourseTest.kt`), and
  the IDEM-02 row of `business-rules.md` lists both.
- `overview.md`, section Checks, says the test checks the pages, diagrams and board against each other and against the
  names in the code, and leaves the list to the KDoc. It no longer claims that every mismatch fails.
- `unsubscribe-student.md` says `Unsubscribed` or a rejection with a stable code. The catalogue gives this command
  `not-subscribed` and, for every command, `idempotency-key-reused`.
- The G10 row of the work plan names links, requirement IDs, codes and types in code spans, and commands and events of
  the diagrams. Each is a rule of the test.

**Truth 11.** Planted in a scratch clone (deleted afterwards):

| Planted | Result |
| ------- | ------ |
| `cmd ArchiveCourse` in `create-course.mmd`, `overview.mmd` and both alt texts, so that only the backend rule can object | type rule failed: `{create-course=[ArchiveCourse], overview=[ArchiveCourse]}` |
| `StudentExpelled` in the alt text of `register-student.md` | alt text rule failed: `{register-student=[StudentExpelled]}` |
| `IDs`, `ID`, `NFKC`, `UUID`, `SUBS-05`, `Archive`, `Seat` in the alt text of `subscribe-student.md` | not reported |
| `**aSUBS-055**` in `REQUIREMENTS.md` | `Malformed requirement ID 'aSUBS-055'` |
| `rmo CourseDirectory` in `unsubscribe-student.mmd`, `overview.mmd` and both alt texts | not reported (note 1) |

Exactly two of the 23 page tests failed, with the two messages above.

**`Requirements.ID_FORMAT` without anchors.** It has two uses: `ID_FORMAT.matches(id)`, which takes the whole string,
and the page test, which wraps the pattern in `\b...\b`. The planted malformed ID was rejected.

### Required Artifacts and Key Links

`verify.artifacts`: 3 of 3 passed. `verify.key-links`: 3 of 3 verified. Data-flow trace and probes do not apply: the
change holds documentation, KDoc and a test.

### Behavioral Spot-Checks

| Command | Result |
| ------- | ------ |
| `./gradlew :architecture-rules:check spotlessCheck --no-watch-fs` | BUILD SUCCESSFUL |
| `./gradlew :architecture-rules:architectureTest --rerun --no-watch-fs` | 96 tests, 0 failed |
| `scripts/lint.sh --skip shell-tests-and-isolation` | 17 steps passed, exit 0 |
| Page and catalogue tests in the planted clone | failed as in the table above |

No full build and no Qodana were run.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| DOC-05 | SATISFIED | Pages and template link the catalogues, the test checks the pages |
| TEST-15 | SATISFIED | Catalogue committed as generated |

### ADR-0029 review questions, whole changed artifacts

Advisory. None changes the score.

| Artifact | Q | Finding |
| -------- | - | ------- |
| Page test | 2 | It repeats the two catalogue file names that `RejectionCatalogue.PAGE_NAME` and `RuleCatalogue.PAGE_NAME` own. Its code pattern repeats `REJECTION_CODE_FORMAT` in a stricter form, with the reason in a comment |
| `Requirements.kt` | 2 | The KDoc of `CatalogueArchitectureTest` repeats the format as `^[A-Z]+-[0-9]{2}$` (older text, still true) |
| `overview.md` | 2 | The column "Boundary of the decision" and the paragraph on shared events repeat the slice pages and the KDoc (older text) |
| `create-course.md`, `unsubscribe-student.md` | 2 | The two catalogue sentences are the same on every page. The template requires the form |
| All of these, work plan and SUMMARY | 1, 3, 4, 5 | No finding: one purpose each, links point to owners, names and places fit |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `@Suppress` in the changed files under `backend/` and `docs/`.

### Notes that need no action

1. `rmo` and `pcr` frames are not checked against the backend. No diagram has one today, and the KDoc and the G10 row
   speak of commands and events only. The first slice that adds a read model or a processor meets this.
2. The alt text rule reads any word with two humps as a frame, so a word such as `TypeID` or `GitHub` there would fail
   with a message that says why. A made-up frame name of one hump passes. The KDoc states the two-hump limit.
3. The paragraph "Checks" of the template names the two readings of code spans and not that of alt text words. Its
   sentences stay true, and it points to the KDoc for every check.
4. The page test now imports `Requirements`, so unit G12 needs a dependency of `:backend-rules` on `:catalogues`. Only
   the SUMMARY says so, not the G12 row of the work plan.
5. The shell tests did not run on `b72a2462`. No script changed, and the SUMMARY leaves them to the orchestrator before
   the push.

### Human Verification Required

None. No plan task holds a `<human-check>`. Whether the pages read well stays the author's judgment (D5 of the SUMMARY).

---

_Verified: 2026-12-29T16:09:15Z_
_Verifier: Claude (gsd-verifier)_
