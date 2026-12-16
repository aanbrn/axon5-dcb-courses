---
phase: quick-261216-dod
plan: 01
subsystem: docs
tags: [adr, adr-0029, course-name, normalisation, valid-by-construction]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this split applies to ADR-0022
provides:
  - ADR-0039, the course-name uniqueness key (D-13) stated once in its current form
  - ADR-0022 narrowed to valid-by-construction command values (D-14, D-15) and the refused code points
  - the latin-script allowlist entry for the Greek sigma forms moved to ADR-0039
affects: [docs/event-model/create-course.md, docs/event-model/register-student.md, the codebase map, CourseName tests]
actuals:
  tasks: 2
  commits: 2
tech-stack:
  added: []
  patterns: [one ADR per reason to change, reason citations as plain-text IDs, a link only from the user of a rule]
key-files:
  created:
    - docs/adr/0039-one-normalisation-for-course-names.md
    - .planning/todos/completed/2026-12-14-make-adr-0022-follow-adr-0029.md
  modified:
    - docs/adr/0022-valid-by-construction-command-values.md
    - governance/latin-script-allowlist.txt
key-decisions:
  - "The scenario subsection moves to ADR-0039; ADR-0022 keeps neither heading (D-A)"
  - "ADR-0022 owns the refused code points; ADR-0039 links them, ADR-0022 cites ADR-0039 by plain-text ID (D-B)"
  - "The allowlist entry moves with the Greek letters (D-C)"
requirements-completed: []
duration: about 60 min
completed: 2026-12-16
status: complete
plan_head_before: bfa064355c10ea14c129ac79791f951b25cdc6d4
plan_head_after: 057e8d284e42f454d640fc9a9dc061385f0a104e
commits: 2
---

# Phase quick-261216-dod Plan 01: Make ADR-0022 follow ADR-0029 Summary

**ADR-0022 now decides only valid-by-construction command values and the code points that the value types refuse; the course-name uniqueness key lives in the new ADR-0039, and the Greek-letter allowlist entry moved with it.**

## Performance

- **Tasks:** 2 of 2
- **Files:** 2 ADRs (one new), 1 governed allowlist, 1 todo moved, this SUMMARY
- **Commits:** `bd8e9e6f` (Task 1), `057e8d28` (Task 2, the todo)

## Accomplishments

- ADR-0039 holds the whole of D-13: the scenario subsection verbatim, the uniqueness question, the four drivers, the
  three options with their Pros and Cons, the function and its order, the drop of the refused code points, the key under
  a change of the Unicode version of the JDK, no hash, no ICU4J, the consequences, the confirmation and the revisit
  criterion. It links ADR-0022, ADR-0023 and ADR-0026 only, and passes the shape check.
- ADR-0022 holds D-14, D-15, the two bullets on invisible code points, the kept consequences, the type part of the
  confirmation and the BFF revisit criterion. Its kept drivers, options, consequences and Pros and Cons are
  byte-identical to 639cfc95 minus exactly the moved units, and its only link is the one to ADR-0007.
- The bullet Where the key lives is cut to the D-13 fact that the `course-name` tag value comes from
  `normalizeCourseName`, with citations of ADR-0023 (D-21) and ADR-0026.
- `governance/latin-script-allowlist.txt` names ADR-0039 with the same five code points, and the latin-script step
  passes.
- The todo is in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: split the course-name normalisation out of ADR-0022 into ADR-0039, move the allowlist entry** - `bd8e9e6f`
   (docs)
2. **Task 2: close the todo (SUMMARY left uncommitted for the orchestrator)** - `057e8d28` (docs)

## Decisions

- **D-A (scenario and template).** The subsection Coming from aggregates tells the race of two administrators over one
  course name and ends on what "the same name" means, so it moved verbatim to ADR-0039 with the heading In this project
  after it. ADR-0022 has neither heading: an aggregate design also validates its input by construction, so the template
  leaves the subsection out.
- **D-B (who owns the refused code points).** The set that the value types refuse (format characters, the other
  default-ignorable code points written out from Unicode 16.0, unassigned code points, lone surrogates) stays in
  ADR-0022 with its reasons, because the student name refuses the same set and has no key. ADR-0039 owns the drop of
  that set before the first NFKC, the agreement of the two, and what the key needs when the Unicode version of the JDK
  changes. ADR-0039 links ADR-0022 where it uses the set. ADR-0022 cites ADR-0039 by plain-text ID, so no link points
  back to a user.
- **D-C (the governed allowlist).** The bullet No ICU4J quotes five Greek letters (U+0391, U+03A3, U+03B1, U+03C2,
  U+03C3). The latin-script step fails on them in a file the list does not name and on an entry whose file no longer
  holds them, so the entry moved with the text: the reason line and the path name ADR-0039, the code points are the
  same, and nothing else in the file changed. The edit used the Edit tool.
- **D-D (confirmation of ADR-0039).** Its `CreateCourseTest` bullet keeps what confirms D-13 (a spelling that differs
  only in case and white space is taken, full-width letters are the same name, the created event is tagged with its
  normalised name) and drops the rule precedence and the creation outside the boundary, which other artifacts own.
- **D-E (history).** ADR-0039 is new and carries no history. ADR-0022 dropped the update entries of 2026-11-30 and
  2026-12-01 about the scenario subsection and the normalisation order, and kept the entry of the debug session
  course-name-ignorables cut to its value-type part, plus one update note on the split.

## Move map

Source lines are those of ADR-0022 at 639cfc95. "Verbatim" means byte for byte, "split" that the unit went to both ADRs.

| Source in ADR-0022 at 639cfc95 | Destination | Form |
| --- | --- | --- |
| Front matter, 1-5 | ADR-0022 (decisions D-14 and D-15, new date) and ADR-0039 (accepted, D-13, the move named) | split |
| Title, 7 | ADR-0022 "Command input is valid by construction"; ADR-0039 "One normalisation decides when two course names are the same" | split |
| Context, 11-38 (subsection Coming from aggregates) | ADR-0039 | verbatim |
| Heading In this project, 40 | ADR-0039; ADR-0022 has none | kept in ADR-0039 only (D-A) |
| Two questions, 42-43 | ADR-0022 opens with the first, ADR-0039 with the second | split into one sentence each |
| 45-47 up to "can reach an event." | ADR-0022 | verbatim |
| 47-50 from "Uniqueness of the course name (COURSE-02)" | ADR-0039 | verbatim, plus one sentence that links ADR-0022 for what a valid `CourseName` holds |
| Decision Drivers, 54-55 | ADR-0022 | verbatim |
| Decision Drivers, 56-59 | ADR-0039 | verbatim |
| Considered Options, 63-66 | ADR-0022 | verbatim |
| Considered Options, 67-71 | ADR-0039 | prefix "For the uniqueness key: " removed, next letter capitalised |
| Chosen-option sentence, 75-77 | ADR-0022 and ADR-0039, one sentence each | split |
| **Validation is not rejection (D-14).** | ADR-0022 | verbatim |
| **The bounds (D-15).** | ADR-0022 | verbatim; its "(see below)" still points at the bullet on default-ignorable code points |
| **One normalisation (D-13).** | ADR-0039 | verbatim |
| **Where the key lives.** | ADR-0039 | cut to the fact that the tag value comes from `normalizeCourseName`, with links to ADR-0023 (D-21) and ADR-0026; the field list, the reason for the event shape and the description of the criteria are dropped, because those ADRs own them |
| **The collapse comes before the trim.** | ADR-0039 | verbatim |
| **Lower casing sits between two NFKC passes.** | ADR-0039 | verbatim |
| **Invisible characters are refused and dropped.** | ADR-0022 bullet "Invisible characters are refused." and ADR-0039 bullet "Invisible characters are dropped first." | split: the refusal and one agreement sentence citing ADR-0039 stay; the reason for the drop, the link to ADR-0022 and "the validity rule and the uniqueness key agree" go to ADR-0039 |
| **Invisible means default-ignorable, and unassigned code points count too.** | ADR-0022 keeps the label and the refused set with its reasons (PRECIS, the Unicode 16.0 list, the version test); ADR-0039 gets the `Math` plus U+FE0F example, the drop before the first NFKC and the `NFKC_Casefold` remark in "Invisible characters are dropped first.", and the new bullet "The key and the Unicode version of the JDK." | split |
| **No hash.** | ADR-0039 | verbatim |
| **No ICU4J.** | ADR-0039 | verbatim, with the five Greek letters (D-C) |
| Consequences, 154-155 and 162-182 | ADR-0022 | verbatim |
| Consequences, 156-161 | ADR-0039 | verbatim |
| Confirmation, 186-203 | ADR-0022 (`CourseNameTest` as the type, `StudentNameTest`, `IgnorableCodePointsTest` as the refusal, `CapacityTest`, `JsonRoundTripTest`) and ADR-0039 (`CourseNameTest` as the function, `IgnorableCodePointsTest` as the drop) | split |
| Confirmation, 204-206 (`CreateCourseTest`) | ADR-0039 | its D-13 part only (D-D) |
| Confirmation, 207 (`EventTagsTest`) | ADR-0039 | verbatim |
| Pros and Cons, 211-225 | ADR-0022 | verbatim |
| Pros and Cons, 227-240 | ADR-0039 | verbatim |
| More Information, 244 | ADR-0022 (D-14 and D-15) and ADR-0039 (D-13, the tag limits probe of 2026-11-26) | split |
| More Information, 245 (ADR-0007) | ADR-0022 | verbatim |
| More Information, 246-247 (revisit) | ADR-0022 (BFF of Phase 5) and ADR-0039 (a real name that needs two spellings as one) | split |
| More Information, 248-258 (updates of 2026-11-30, 2026-12-01 plan 03-30, debug session course-name-not-idempotent) | dropped | their content left with D-13; git keeps the history (D-E) |
| More Information, 259-265 (debug session course-name-ignorables) | ADR-0022 | cut to the value-type part; the drop, the persisted keys and the stability claim are stated as current rules in ADR-0039 |
| New | ADR-0022 update note of 2026-12-16 and ADR-0039 supersede note | added |

## ADR-0029 review

**ADR-0022.** Purpose: command input is valid by construction, so that value types refuse an invalid value and no
decision meets one.

1. One purpose and one reason to change: yes. It changes when the BFF finds that 400 is not enough to explain a refused
   value, or when a bound or the refused set changes.
2. Every rule written only here: yes. The refused set and its reasons live here, and ADR-0039 only links them. The
   agreement sentence in the bullet Invisible characters are refused is a citation of ADR-0039, not a second statement
   of the drop. No other ADR states D-14 or D-15.
3. Every link points to an owner that the ADR uses: yes. The only link is ADR-0007, for the Jackson wiring the value
   types rely on, and ADR-0007 does not link back. ADR-0039 is cited by plain-text ID.

**ADR-0039.** Purpose: one normalisation function decides when two course names are the same name.

1. One purpose and one reason to change: yes. It changes when a real name exposes two spellings that must be one name or
   when the Unicode version of the JDK moves.
2. Every rule written only here: yes. The scenario subsection retells the create-course race in plain words because the
   template requires a subsection that reads on its own; it does not copy the criteria of ADR-0026. The event shape and
   the criteria are cited, not restated.
3. Every link points to an owner that the ADR uses: yes. ADR-0022 owns the refused code points that the drop uses,
   ADR-0023 (D-21) the event that carries the key, ADR-0026 the criteria that read it. None of the three links to
   ADR-0039.

Findings inside the two ADRs: none. Findings outside them, each needing another file, so reported and not fixed:

- `docs/event-model/create-course.md` still cites ADR-0022 for the normalisation and restates its order (lines 17-18).
  Proposal: replace the restatement with a citation of ADR-0039 and cite ADR-0039 in its Decisions list.
- The link text of both event-model pages names an old title of ADR-0022 ("...; course names have one normalisation").
  Proposal: write the new title in `docs/event-model/create-course.md` and `docs/event-model/register-student.md`.

## Citations of ADR-0022

Every tracked file outside the record class that cites ADR-0022. "Stays" means the cited rule is D-14, D-15 or the
refused code points, which ADR-0022 still owns. G marks a governed path, GEN a line inside a generated section.

| File:line | Cited rule | Now in | Repointing todo |
| --- | --- | --- | --- |
| `.claude/CLAUDE.md:305` (GEN, source `.planning/codebase/ARCHITECTURE.md:95`) | valid-by-construction values | stays in ADR-0022 | none |
| `.planning/codebase/ARCHITECTURE.md:95` | valid-by-construction values | stays in ADR-0022 | none |
| `.planning/codebase/ARCHITECTURE.md:318` | valid-by-construction values (validation) | stays in ADR-0022 | none |
| `.planning/codebase/CONVENTIONS.md:271` | construction validates, decisions check business rules only (D-14) | stays in ADR-0022 | none |
| `.planning/ROADMAP.md:187` | the scenario subsection Coming from aggregates (plan 03-30) | ADR-0039 | none; the line records a finished plan |
| `.planning/STATE.md:163` | the todo that this task closes | not a rule; the todo is in `completed/` now | none; the orchestrator updates STATE.md at batch completion |
| `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt:218` | blank-looking characters stay valid, the known limit | stays in ADR-0022 | none |
| `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt:331` | lower casing is not case folding (D-13) | ADR-0039 | none |
| `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableSamples.kt:60` | blank-looking characters stay valid, the known limit | stays in ADR-0022 | none |
| `docs/adr/0023-event-catalogue-and-versioning.md:74` | a command carries the validating types (D-14) | stays in ADR-0022 | none |
| `docs/event-model/create-course.md:130` | the normalisation of the course name (D-13); the link text names the old title | both: ADR-0039 for the normalisation, ADR-0022 for the validated name | none |
| `docs/event-model/register-student.md:87` | valid-by-construction student name (D-14); the link text names the old title | stays in ADR-0022 | none |
| `docs/adr/0039-one-normalisation-for-course-names.md:5, 48, 93, 100, 163` | the refused code points, and the moved part that ADR-0039 supersedes | stays in ADR-0022 | not applicable, the new owner |
| `governance/latin-script-allowlist.txt` (G, lines 32-33 at 639cfc95) | the Greek sigma forms of the bullet No ICU4J | ADR-0039 | moved by this task |

Decision ID D-13 of phase 3, cited without an ADR ID: `CourseName.kt` lines 11 and 20 and `CourseNameTest.kt` line 25
("D-13..D-15"). Decision IDs repeat across phases, so the other `D-13` hits in the repository belong to other decisions
and are not listed.

Record class, counted before this SUMMARY and the completed todo existed: `.planning/phases/` 18 files, 120 lines;
`.planning/quick/` 11 files, 96 lines; `.planning/debug/` 5 files, 54 lines; `.planning/todos/` 4 files, 16 lines;
`.planning/quick-batches/` 1 file, 2 lines; `docs/upstream/` none. They stay: a link out of a record is a reason
citation (ADR-0029 rule 4), and a record is not rewritten when a decision moves.

The pending todo
`.planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md` says that a bound on the
normalised name amends ADR-0022. That key now lives in ADR-0039, so the todo should name ADR-0039 and the `files:` entry
for ADR-0022 should become ADR-0039. It is outside this item's scope and unchanged.

## Deviations from Plan

**1. [Rule 1 - Bug] The plan's update note named the probe with the literal that its own gate forbids in ADR-0022**
- **Found during:** Task 1
- **Issue:** the move map says the update note names "the tag limits probe", while the gate requires that phrase to be
  absent from ADR-0022.
- **Fix:** the note says "the probe of the tag limits".
- **Files modified:** `docs/adr/0022-valid-by-construction-command-values.md`
- **Committed in:** `bd8e9e6f`

**2. [Rule 3 - Blocking] Prettier's form of the front matter**
- **Found during:** Task 1
- **Issue:** `spotlessCheck` wants the one-element `decision-makers` list on the line after the key.
- **Fix:** `spotlessApply` rewrote the front matter of ADR-0039 only.
- **Committed in:** `bd8e9e6f`

**Total deviations:** 2 auto-fixed (1 bug, 1 blocking). **Impact on plan:** none on scope.

## Issues Encountered

- The file tool turned the text `\u200B` in my first draft of ADR-0039 into a real zero-width space. The gate literal
  `u200Bth` caught it, a Perl substitution restored the escape, and a scan confirmed that neither ADR nor the allowlist
  holds an invisible character.

## Notes for the orchestrator

- **`checkAdrs`.** This worktree holds no ADR-0036 to ADR-0038, so `checkAdrs` reports exactly those three gaps and
  nothing else (`docs/adr: ADR-0036 is missing; ...`). The merged batch has 0001 to 0039 without a gap; run `checkAdrs`
  after the merge.
- **Governed edit.** `governance/latin-script-allowlist.txt` changed in two lines (the reason line and the entry path,
  ADR-0022 to ADR-0039, same code points). The merge hook asks the author once, and the batch pull request needs the
  label `governance-approved`.
- **Citations that no pending todo covers.** The three rows of the citation table that move to ADR-0039 (`CourseNameTest.kt:331`,
  `docs/event-model/create-course.md:130` and the stale link text of both event-model pages) and the two D-13 comments
  of `CourseName.kt`. The length todo above is the only pending todo that cites ADR-0022, and it needs its reference
  changed.
- **Unchanged by design.** STATE.md and ROADMAP.md, the planning history, code, tests and every other document.

## Known Stubs

None.

## Verification

Every command ran in the worktree on HEAD `057e8d28` (the content of both commits; the SUMMARY is untracked). No Kotlin
or Gradle file changed, so Qodana did not run.

- Task 1 gate of the plan (literals, verbatim diffs, allowlist diff, shape check, `checkAdrs`, `spotlessCheck` and the
  lint steps editorconfig, reuse, typos, vale, latin-script, link-cycles): exit 0 on the content of `bd8e9e6f`, and
  again on HEAD `057e8d28`.
- `bash scripts/adr/shape-check.sh docs/adr/0039-one-normalisation-for-course-names.md`: `shape: PASS`.
- `mise x -- ./gradlew checkAdrs --console=plain`: fails with exactly the three sibling gaps (ADR-0036, ADR-0037 and
  ADR-0038 are missing) and no other line, as the plan allows.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL. The two suites came partly from the build cache, so
  `mise x -- ./gradlew :architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun --console=plain`
  ran them again: BUILD SUCCESSFUL.
- `mise x -- scripts/lint.sh`: 14 steps, 14 passed, 0 failed (the shell tests took about 305 s).
- Task 2 gate of the plan (SUMMARY sections and entries, every bold label, every citing file, the todo, no letters
  outside the Latin script, scope since `bfa06435`, no uncommitted path outside this directory, shape check, `checkAdrs`
  with the sibling gaps only, `spotlessCheck`, both architecture suites, the full lint): exit 0.

## Self-Check: PASSED

- Files: `docs/adr/0039-one-normalisation-for-course-names.md`, `docs/adr/0022-valid-by-construction-command-values.md`,
  `governance/latin-script-allowlist.txt` and `.planning/todos/completed/2026-12-14-make-adr-0022-follow-adr-0029.md`
  exist; the pending todo is gone.
- Commits: `bd8e9e6f` and `057e8d28` are ancestors of HEAD; `git rev-list --count bfa06435..HEAD` is 2.
