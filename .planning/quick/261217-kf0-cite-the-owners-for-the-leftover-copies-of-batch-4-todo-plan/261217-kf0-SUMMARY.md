---
phase: quick-261217-kf0
plan: 01
subsystem: docs
tags: [adr-0029, adr-0013, adr-0022, adr-0036, adr-0044, upstream-records, event-model]

requires:
  - phase: quick-261216-nec
    provides: the batch that found the single leftover copies
provides:
  - The lint-before-push sentence of verify-touched-modules as a citation of ADR-0036
  - The triage paragraph of writing-for-readers as a use of the meaning rule of ADR-0044
  - Both event-model Command sections citing ADR-0022 for valid command input
  - ADR-0013 as the one owner of the record lifecycle and the markers, cited by the record template
affects: [.claude/skills, docs/event-model, docs/adr/0013, docs/templates/upstream-record.md]

actuals:
  tokens: 3800
  tasks: 3
  commits: 5
plan_head_before: 827f9df10e1ebaa86411f36bc9fa58e0f0c709a9
plan_head_after: d3e5cccd97a2c3e139da1d9fa2560144e805a4ab

tech-stack:
  added: []
  patterns: [a copy of a rule becomes a plain-text citation of its owner ADR, a record template cites the ADR that decides its status and markers]

key-files:
  created: []
  modified:
    - .claude/skills/verify-touched-modules/SKILL.md
    - .claude/skills/writing-for-readers/SKILL.md
    - docs/event-model/create-course.md
    - docs/event-model/register-student.md
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/templates/upstream-record.md
    - .planning/todos/completed/2026-12-16-cite-owners-for-the-leftover-copies-of-batch-4.md

key-decisions:
  - "ADR-0013 owns the record lifecycle and the markers; the record template cites it"
  - "The advisory clause of the ADR-0013 Records bullet stays as the reason of the product-key rule and names ADR-0031"

requirements-completed: [DOC-03, DOC-05, UPS-01, UPS-02, AIDEV-02]

duration: about 1h including the stop at the usage limit
completed: 2026-12-18
status: complete
---

# Phase quick-261217-kf0 Plan 01: Cite the owners for the leftover copies of batch 4 Summary

**Four leftover copies of rules owned by ADR-0036, ADR-0044, ADR-0022 and ADR-0013 are now citations of their owners, ADR-0013 holds the record lifecycle and the markers in one place, and the todo is closed.**

## Performance

- **Duration:** about 1h of work, split by a stop at the usage limit
- **Tasks:** 3
- **Files modified:** 7 and this SUMMARY

## Accomplishments

- The verify-touched-modules skill tells an agent to run `mise x -- scripts/lint.sh` before a push (ADR-0036) and keeps
  the reason that the hook screens only the staged files.
- The triage paragraph of writing-for-readers is one sentence that uses the meaning rule of ADR-0044. Its four bullets
  are unchanged.
- Both event-model pages cite ADR-0022 for valid command input and state no bound. The drifted claim that the name is
  trimmed is gone.
- ADR-0013 states the meaning of `open`, `fixed-upstream` and `workaround-removed` and the rule that a Prior reports
  section is never empty. The record template cites its Lifecycle and Markers rules in one paragraph.
- The todo is in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: cite ADR-0036, ADR-0044 and ADR-0022** - `299ec0c2` (verify-touched-modules), `47271156`
   (writing-for-readers), `91bf61e2` (both event-model pages), all docs
2. **Task 2: ADR-0013 as the one owner** - `cf1ce9e6` (docs, ADR-0013 and the template together)
3. **Task 3: close the todo** - `d3e5cccd` (docs, the move with the Outcome note)

This SUMMARY is left uncommitted for the orchestrator.

## Copies replaced

| File and line (base `714f74af`)                                      | Base text                                                                                                                       | New text                                                                                                        | Owner    |
| -------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------- | -------- |
| `.claude/skills/verify-touched-modules/SKILL.md:78-79`               | "run `mise x -- scripts/lint.sh`: the checks of the CI Lint job over every tracked file (the hook screens only the staged files)" | "run `mise x -- scripts/lint.sh` (ADR-0036), because the hook screens only the staged files"                    | ADR-0036 |
| `.claude/skills/writing-for-readers/SKILL.md:111-113`                | "Triage is one rule for every kind of text ... judges every finding ... by one question: does the change make the meaning fuller or clearer ..., with no length norm in either direction" | "The author's agent judges every finding of the fact pass and of the reader pass by the meaning rule of ADR-0044:" | ADR-0044 |
| `docs/event-model/create-course.md:10-14`                            | capacity "between 1 and 1000"; "The name is trimmed and length-limited, and the capacity is range-checked, before the command exists" | "The name and the capacity are valid before the command exists (ADR-0022), so the decision never sees an invalid value." | ADR-0022 |
| `docs/event-model/register-student.md:12-13`                         | "The name is trimmed and limited to 100 characters before the command exists, so the decision never sees a blank name."        | "The name is valid before the command exists (ADR-0022), so the decision never sees an invalid name."          | ADR-0022 |
| `docs/templates/upstream-record.md:25-40`                            | the Status lifecycle paragraph with five status bullets and the Workaround and markers paragraph                               | "Status and markers: set `status` and `workaround`, and place the `UPSTREAM: UP-NNNN` markers, by the Lifecycle and Markers rules of ADR-0013." | ADR-0013 |

ADR-0022 refuses an untrimmed name instead of repairing it, so both event-model pages had a drifted claim, not only a
copy. The register-student page was found at planning time; the todo did not list it. The instruction to list every
marker location is gone from the template comment, because the Workaround section of the template already asks for one
bullet per marker location.

## Owner of the record lifecycle and markers

**Decision.** ADR-0013 owns them. It is the decision (UPS-01, UPS-02, D-33, D-45, the amendment of 2026-12-06), and its
Confirmation names `checkUpstreamRecords`. A decision record cannot hand its own decision to the form that applies it,
and the template is that form, so the template cites ADR-0013.

**What moved.** The comparison of the template comment with the Lifecycle and Markers bullets found three rules that
only the template stated, and no rule that contradicts ADR-0013:

- the meaning of `open` (found and recorded, not yet reported upstream),
- the meaning of `fixed-upstream` (a released version contains the fix; the workaround is still in the code) and of
  `workaround-removed` (the workaround is gone from the code and the Removal criteria are met),
- a Prior reports section that a record has is never empty, whatever its status (`UpstreamRecordCheck` enforces it).

They are in the Lifecycle bullet of ADR-0013 now. The meaning of `wont-fix` and the marker rules were already there.
ADR-0013 also gets `date: "2026-12-17"` and a last More Information bullet, the update note of 2026-12-17, as the ADR
template requires for a change.

**The advisory clause** at ADR-0013:44 ("which is what the advisory matches") has two readings: (1) a reason citation
for the product-key rule, which ADR-0029 rule 4 allows, or (2) a copy of the decision of ADR-0031. Chosen: reading 1,
because the clause says why `product` must be one of the listed keys. Without an ID it read as a bare mention of another
ADR's subject, so it now reads "which is what the dependency-update advisory (ADR-0031) matches", and only that line of
the Records bullet changed.

## Remaining copies of the cited rules

Searches on the final tree, each on its own: `git grep -n -I -E 'fixed-upstream|workaround-removed|Prior reports|UPSTREAM: UP-NNNN'`,
`git grep -n -I -i -E 'untrim|code points|between 1 and|capacity of'`, `git grep -n -I -E 'scripts/lint\.sh|ADR-0036'`,
`git grep -n -I -i -E 'fuller or clearer|length norm|ADR-0044'`, plus a search for the bounds `1 to 1000|1 to 100`. Every
hit outside the planning history and `docs/upstream/` was read in its context. No file below was edited.

### ADR-0013 (lifecycle and markers)

- **Replaced by this item:** `docs/templates/upstream-record.md` (base lines 25-40).
- **Copies left in ordinary artifacts:** the marker convention in `.planning/codebase/CONVENTIONS.md:343`,
  `.planning/codebase/ARCHITECTURE.md:88`, `.planning/codebase/STRUCTURE.md:220` and the generated copies in
  `.claude/CLAUDE.md:221,299`. They state the `UPSTREAM: UP-NNNN` marker form, and ARCHITECTURE.md:88 already cites
  ADR-0013. Owner: `.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md` (sibling 261217-key);
  the `.claude/CLAUDE.md` text is regenerated from those sources.
- **Records that keep their text (ADR-0029 rule 4):** `.planning/REQUIREMENTS.md:198-199` (UPS-01, UPS-02);
  `docs/adr/0030-upstream-publication-after-reviews-and-approval.md:80,90,280` and `docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md:44,61`
  (they use the statuses and cite ADR-0013 or state their own decision).
- **Code comments and tests that document or pin their own block:**
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt:26-36,501-507` (KDoc
  of the check, which names ADR-0013), its functional test, `scripts/doctor.sh:237,1006-1029` and
  `scripts/upstream/changed-dependencies.sh:19,36` with their tests.
- **Citations and mentions without rule text:** `.planning/codebase/CONCERNS.md:11`, `.planning/codebase/STRUCTURE.md:257`,
  `.claude/skills/orchestrate-gsd/SKILL.md:29`, `docs/tooling.md:558` (the doctor reminder for a `fixed-upstream` record;
  sibling 261217-kf1 owns the page, `.planning/todos/pending/2026-12-16-give-the-tooling-page-rules-without-an-owner-an-owner.md`),
  `.planning/STATE.md:301,338`.

### ADR-0022 (the bounds of command input)

- **Replaced by this item:** `docs/event-model/create-course.md:10-14` and `docs/event-model/register-student.md:12-13`.
- **Copies left in ordinary artifacts:** none. The search for `1 to 1000|1 to 100` outside `backend/` and the planning
  history finds ADR-0022 only.
- **Records:** `docs/adr/0022-valid-by-construction-command-values.md:38-56,91-98` and `docs/adr/0039-one-normalisation-for-course-names.md:70,91-97,134` (own decisions).
- **Code comments and tests that document or pin their own block:** `CourseName.kt`, `StudentName.kt`,
  `IgnorableCodePoints.kt`, `CourseNameTest.kt`, `StudentNameTest.kt:25-26`, `IgnorableCodePointsTest.kt`,
  `JsonRoundTripTest.kt:222`.
- **Mentions without rule text:** `.planning/codebase/TESTING.md:521`; the many "capacity of N" lines in
  `docs/event-model/subscribe-student.md` and `create-course.md` are example data, not the bound.

### ADR-0036 (one lint script)

- **Replaced by this item:** `.claude/skills/verify-touched-modules/SKILL.md:78`.
- **Copies left in ordinary artifacts:**
  - `docs/tooling.md:18` and `:312-339,462-468,487` state what the script runs and how the job splits it. Owner: the
    pending todo of sibling 261217-kf1 above.
  - `.github/CONTRIBUTING.md:108` says "it runs every check of the CI lint job over the whole repository". Found by this
    item. Owner: none pending, see the finding in the notes.
- **Citations already in place:** `.claude/CLAUDE.md:546`, `.github/workflows/ci.yml:479-481`,
  `docs/adr/0001-workflow-permissions-and-required-checks.md:44,66`, `docs/adr/0019-prose-linting-and-spell-checking.md:112-113`,
  `docs/adr/0028-generated-claude-md-sections.md`, `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:142,168`.
- **Code comments that document their own block:** `scripts/lint.sh:3-12,38`, `scripts/test-lint.sh:339`,
  `governance/governed-paths.txt:283`, `scripts/governance/deny-claude-md-managed-edit.sh`, `mise.toml:35`.
- **Mentions without rule text:** `config/vale/README.md:68`, `.planning/knowledge-reconciliation.md:13`,
  `.planning/STATE.md`, `.claude/settings.json:91`.

### ADR-0044 (the meaning rule)

- **Replaced by this item:** `.claude/skills/writing-for-readers/SKILL.md:111-113`.
- **Re-judged, kept:** `.claude/skills/writing-for-readers/SKILL.md:56-58` (pattern point 5, the writer's own rule),
  `:85` (check question 5, a question for the draft) and `:123` (the no-length-norm bullet, see finding 2 below).
- **Copies left in ordinary artifacts:** `docs/templates/adr.md:45-46` (the clarity-by-the-author rule, dated and without
  the ID), `.planning/PROJECT.md:117` and `.planning/ROADMAP.md:387`. Owner: `.planning/todos/pending/2026-12-16-make-project-md-key-decisions-and-the-adr-template-cite-owners.md`
  (sibling 261217-kf2).
- **Citations:** `.claude/skills/upstream-contribution/SKILL.md:18,43`, `docs/tooling.md:710,735-736` (page of
  261217-kf1), `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:36`.
- **Records that keep their text:** `docs/adr/0030-upstream-publication-after-reviews-and-approval.md:64,179-181,308-311`.

### Planning history (not read, not edited)

Files that match any of the searches above:

| Directory                      | Files |
| ------------------------------ | ----- |
| `.planning/quick/`             | 217   |
| `.planning/quick-batches/`     | 5     |
| `.planning/phases/`            | 13    |
| `.planning/todos/`             | 16    |
| `.planning/debug/`             | 3     |
| `.planning/notes/`             | 1     |
| `.planning/seeds/`             | 1     |
| `.planning/research/`          | 0     |
| `.planning/spikes/`            | 0     |
| `.planning/RETROSPECTIVE.md`   | 0     |

The counts include this item's own PLAN and its completed todo, and the PLANs of sibling items.

## ADR-0029 review

The review gives findings only. It does not say whether a text is clear; the author alone decides that (ADR-0044). It
applies the three questions to the passages this item changed and to the passages the plan marked for re-judging; it is
not an audit of the rest of each file.

**`.claude/skills/verify-touched-modules/SKILL.md`.** Purpose: the verification every code-changing agent runs before it
commits.

1. One purpose, one reason to change: yes.
2. Every rule written only here: yes. The changed bullet cites ADR-0036 for the script and states only the reason the
   skill owns, the hook screens the staged files.
3. Links point to owners: yes. The citation is a plain-text ID and there is no link back.

**`.claude/skills/writing-for-readers/SKILL.md`.** Purpose: how to write a text a person reads and how the reader pass
of the reviews is run.

1. One purpose, one reason to change: yes.
2. Every rule written only here: no, one finding. The no-length-norm bullet of Not this skill (line 123) repeats the
   clause of ADR-0044 beside the 5-7 rule that the skill owns. Check question 5 and pattern point 5 are the writer's own
   rule, not the triage rule, and the four triage bullets are the skill's working detail with the UP-0032 example, so they
   stay.
3. Links point to owners: yes. ADR-0044 is cited by plain-text ID.

**`docs/event-model/create-course.md`.** Purpose: the Event Modeling page of the command `CreateCourse`.

1. One purpose, one reason to change: yes.
2. Every rule written only here: yes. The Command section states no bound and no check of a name or a capacity.
3. Links point to owners: yes. The plain-text citation sits next to the existing ADR-0022 link in Related tests and
   decisions, and no ADR links back to the page.

**`docs/event-model/register-student.md`.** Purpose: the Event Modeling page of the command `RegisterStudent`.

1. One purpose, one reason to change: yes.
2. Every rule written only here: yes, as for the create-course page.
3. Links point to owners: yes, as for the create-course page.

**`docs/adr/0013-upstream-records-and-workaround-markers.md`.** Purpose: the decision that upstream defects are records
with two-way markers checked by `check`; one reason to change, the record and marker rules, since publication and the
advisory moved out.

1. One purpose, one reason to change: yes.
2. Every rule written only here: yes for the lifecycle and the markers, which the template no longer states. The
   advisory is named by ID and owned by ADR-0031.
3. Links point to owners: yes. It has no Markdown link. The Records bullet names the template path, and the template now
   cites the ADR by plain-text ID, so the two name each other, but no Markdown link joins them and `link-cycles` reports
   no cycle. Observation only; the path says where a record starts from, which the check needs.

**`docs/templates/upstream-record.md`.** Purpose: the form of an upstream record.

1. One purpose, one reason to change: yes.
2. Every rule written only here: no, one finding. The Product key paragraph lists the accepted product keys that the
   Records bullet of ADR-0013 lists. 261216-neh judged it the form's shape (a form shows the values each field may
   take), and the plan kept it. The Front matter paragraph states the syntax the parser accepts, which no ADR owns.
3. Links point to owners: yes. ADR-0013, ADR-0030 and ADR-0031 are cited by plain-text ID and none links back.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The first paragraph of the create-course Command section was 121 columns**
- **Found during:** Task 1, guard "no line over 120 columns"
- **Issue:** The target text as written wrapped its first line at 121 columns.
- **Fix:** Rewrapped the paragraph at 120 before committing.
- **Files modified:** `docs/event-model/create-course.md`
- **Committed in:** `91bf61e2` (part of the task commit)

### Co-author trailer

The plan and the orchestrator named the trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. This run is
Sonnet 5.5 and the session's attribution rule names that model, so every commit of this item carries
`Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, to keep the attribution true. No gate checks the trailer.

---

**Total deviations:** 1 auto-fixed (1 bug in a target text), 1 trailer difference.
**Impact on plan:** None on scope.

## Issues Encountered

- The first full `scripts/lint.sh` run was killed when the session stopped at the usage limit. It was run again from the
  start on the same HEAD in the next session, see Verification.

## Notes for the orchestrator

- **STATE.md.** This item does not touch it. Close the todo line 166, `Cite owners for the leftover copies found in
  ADR-0029 batch 4` (it points at the pending path), and add the quick-task row for 261217-kf0.
- **Added at planning time:** the register-student page, which restates the same ADR-0022 bounds as the create-course
  page.
- **Findings with proposals** (no text was edited for them):
  1. `docs/templates/upstream-record.md`, Product key paragraph: cite the Records rule of ADR-0013 for the accepted keys
     instead of listing them, and keep the sentence on a product with no pinned key. Owner: none pending; a new todo.
  2. `.claude/skills/writing-for-readers/SKILL.md:123`: write "No length norms (ADR-0044)" and keep the sentence on the
     5-7 count, which the skill owns. Owner: none pending; a new todo.
  3. `.github/CONTRIBUTING.md:108`: replace "it runs every check of the CI lint job over the whole repository" with a
     citation of ADR-0036 and keep the link to the Lint section. The file may be a governed path; check
     `governance/governed-paths.txt` before editing. Owner: none pending; a new todo.
- **Sibling overlap to expect.** `.claude/CLAUDE.md:221,299` is generated from `.planning/codebase/*.md`, so sibling
  261217-key regenerates it. `docs/tooling.md:18` belongs to sibling 261217-kf1, and `docs/templates/adr.md:45-46` to
  261217-kf2. None of those files is edited here.
- **Resume.** The run stopped at the usage limit after the five commits; nothing was redone.

## Verification

All Gradle commands ran with `mise x --` and `--console=plain`. The commits are `299ec0c2`, `47271156`, `91bf61e2`,
`cf1ce9e6` and `d3e5cccd`; the last one is the final commit.

- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL in 35s`, on the content of `47271156` plus the uncommitted event-model edits that became `91bf61e2`.
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 of 5 steps passed, on that same
  content, and again on the content of `cf1ce9e6` before its commit.
- `mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL in 4s` on the content of `cf1ce9e6`, and `BUILD SUCCESSFUL in 674ms` on `d3e5cccd` (the tasks were
  up to date, since the last commit changed only `.planning/`).
- Every guard line of Tasks 1 and 2 printed its expected value on the committed content: the ADR-0036 and ADR-0044
  citations are present once, the removed phrases are gone, each region-excluding diff against `714f74af` printed 0,
  the Records bullet of ADR-0013 differs in 4 diff lines (one line), and no checked line is over 120 columns except the
  two lines of the skills that were already over.
- The pre-commit hook (format, gitleaks, reuse, typos, vale, editorconfig) passed on every commit.
- Task 3 guards (todo moved with its original text, Outcome note names 261217-kf0 and the five owners, the six SUMMARY
  headings, the five named places, scope gate over the item's commits): every one printed 0 on `d3e5cccd`.
- `mise x -- scripts/lint.sh`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0, on
  `d3e5cccd` with a clean tracked tree.
- No Kotlin or Gradle file changed, so Qodana did not run.
