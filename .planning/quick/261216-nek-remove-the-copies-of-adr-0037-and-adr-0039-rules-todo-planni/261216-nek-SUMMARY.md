---
phase: quick-261216-nek
plan: 01
subsystem: docs
tags: [adr-0029, adr-0037, adr-0039, key-decisions, event-model]

requires:
  - phase: quick-261216-dob
    provides: ADR-0037, the owner of the settings of the main ruleset
  - phase: quick-261216-dod
    provides: ADR-0039, the owner of the course-name normalisation
  - phase: quick-261216-gi1
    provides: the finding of the two copies that this item removes
provides:
  - The Key Decisions row of 2026-12-02 that names the main-ruleset decision and cites ADR-0037
  - The create-course page that cites ADR-0039 for the normalisation steps
affects: [.planning/PROJECT.md, docs/event-model/create-course.md]

actuals:
  tokens: 2600
  tasks: 2
  commits: 5
plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
plan_head_after: 5931f3fd43245f0a9c235052357b3f52e6064fc2

tech-stack:
  added: []
  patterns: [a Key Decisions row names the decision and cites the owner ADR by plain-text ID, a page cites the owner for steps it does not list]

key-files:
  created: []
  modified:
    - .planning/PROJECT.md
    - docs/event-model/create-course.md
    - .planning/todos/completed/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md

key-decisions:
  - "Row 125 (Git workflow) loses the approval count with the row of 2026-12-02 as the one place that names the approval decision"
  - "The Examples of the create-course page stay: the full-width Then line is an example that mirrors a test name, not the list of steps"

requirements-completed: []

duration: 30min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-nek Plan 01: Remove the copies of ADR-0037 and ADR-0039 rules Summary

**The Key Decisions row of 2026-12-02 now names the `main` ruleset decision and cites ADR-0037 instead of copying its
settings, and the create-course page cites ADR-0039 for the normalisation steps instead of listing them (the list had
lost the first step).**

## Performance

- **Duration:** about 30 min
- **Tasks:** 2
- **Files modified:** 3 (`.planning/PROJECT.md`, `docs/event-model/create-course.md`, the todo moved and extended) and
  this SUMMARY

## Accomplishments

- The row of 2026-12-02 in `.planning/PROJECT.md` has the three cells of the Key Decisions form (decision, reason,
  outcome): the title of ADR-0037 with its ID, one reason, and the unchanged `✓ 2026-12-02 (author decision)`.
- The Git workflow row of `.planning/PROJECT.md` no longer states the approval count that ADR-0037 owns.
- The Command section of the create-course page keeps the plain example of names that count as one and cites ADR-0039
  for the steps.
- The todo is closed in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: reduce the copies** - `59941e28` (PROJECT.md) and `d25907ce` (create-course page), both docs
2. **Task 2: close the todo** - `58333d00` (docs), then `749eaf2d` and `5931f3fd` (docs), which wrap the Outcome note at
   120 columns after the first commit left one line at 121 and one at 126

This SUMMARY is left uncommitted for the orchestrator. The orchestrator also commits PLAN.md and STATE.md.

## Copies removed

| File and line (base `650839f6`)                                | Base text                                                                                                                                                  | New text                                                                                                                                                  | Owner    |
| -------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- | -------- |
| `.planning/PROJECT.md:150`, Decision cell                      | `applies to administrators: no bypass actor (...) and dismiss_stale_reviews_on_push on; required_approving_review_count 0, no code-owner review ...`      | `The main ruleset binds administrators and requires no approval (ADR-0037)`, the title of ADR-0037 with its ID                                            | ADR-0037 |
| `.planning/PROJECT.md:150`, Rationale cell                     | Scorecard alert #1, the unbound-administrator and stale-review reasoning, the ADR-0003 option 3 citation, the score of 4 with the tier 2 and tier 5 detail, and the `apply-github-settings.sh --apply --only ruleset` command | Scorecard's Branch-Protection check warned that the rules did not bind administrators, and with one maintainer a required approval would block every merge | ADR-0037 |
| `.planning/PROJECT.md:125`, Decision cell                      | `(PR required, checks, linear history, 0 approvals)`                                                                                                       | `(PR required, checks, linear history)`                                                                                                                   | ADR-0037 |
| `docs/event-model/create-course.md:17-19`, Command section     | `A name is compared by its normalised form: Unicode NFKC form, lower-cased and normalised to NFKC again, white space collapsed and trimmed (ADR-0039).` then the example sentence | `A name is compared by its normalised form (ADR-0039), so "Event Modeling", "event MODELING" and the same words written with full-width letters are one name.` | ADR-0039 |

The page's list had omitted the first step of ADR-0039 (the drop of invisible and unassigned code points), so the copy
had already drifted. The Outcome cell of the row of 2026-12-02 is unchanged, so the date of the author's decision is
still recorded.

## Places that copy or cite ADR-0037 and ADR-0039 rules

Result of `git grep -n -i -E 'bypass|dismiss_stale|approving_review|code.owner review|last.push|ADR-0037|0037-main-ruleset'`
and of `git grep -n -E 'NFKC|Locale\.ROOT|ADR-0039|0039-one-normalisation'` on the final tree (`5931f3fd`), read hit by hit.
The many `bypass` hits that mean something else (a Docker `exec` bypassing a launcher, a decorator bypassed by Axon's
`publish()`, Claude Code settings schema entries, the build cache in `docs/performance.md`) are no ruleset text and not
listed. This item edited none of the files below except the two it was planned for.

**Copies removed by this item:** `.planning/PROJECT.md:125` and `:150`, `docs/event-model/create-course.md:17-19`.

**Copies left in ordinary artifacts:**

- `docs/tooling.md:1278-1288`, the Branch protection bullet, restates the ruleset settings (no bypass actor, stale
  approvals dismissed, no approving review, no code-owner review, no last-push approval) and the Scorecard tier reasoning
  and the apply command. Pending todo: `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`
  (line 73 names it with owner ADR-0037), owned by sibling item 261216-nee.
- `.claude/skills/orchestrate-gsd/SKILL.md:177`, "never bypass the `main` ruleset". It is a merge rule for the
  orchestrator and states no ruleset setting, so it is no copy. It stays consistent with ADR-0037, which leaves no bypass
  actor to use. Pending todo: none needed.
- `.planning/STATE.md:117` (the Phase 1 decision about the bypass actor `RepositoryRole 5`) is history, a record of what
  plan 01-13 decided. Not edited.

**Records that keep their text (ADR-0029, Rule 4):**

- `.planning/REQUIREMENTS.md:193` (GH-06, an approved requirement whose history ADR-0037's More Information names: the
  requirement "listed a bypass for administrators until this decision").
- `docs/adr/0001-workflow-permissions-and-required-checks.md:59,64,68` and
  `docs/adr/0003-governance-gate-trust-boundary.md:29,55-56,99-100,104` cite ADR-0037 as the owner of the settings.
  ADR-0003:53-56 states the consequence for a code-owner rule and cites ADR-0037.
- `.planning/todos/pending/2026-12-16-reconcile-the-unattributed-changes-approval-of-the-live-ruleset.md:8,18,25` cites
  ADR-0037 as the owner of the approval decision.

**The declaration and the proof of the ruleset (not copies):** `.github/rulesets/main.json` (the file ADR-0037 names as
the declaration) and `scripts/test-apply-github-settings.sh:344-399` (the cases that prove drift on a bypass actor and on
stale review dismissal), with `scripts/apply-github-settings.sh`.

**Code comments that document their own block (ADR-0029: a code comment owns a fact about its block):**
`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt:7-23` (the KDoc of the
uniqueness function states the steps and why each is placed there, and cites ADR-0039) and
`.../kernel/IgnorableCodePoints.kt:41-48`. The tests `CourseNameTest.kt:25,261,330-331`, `IgnorableCodePointsTest.kt:28-29`
and `CreateCourseTest.kt:79` name the NFKC step in their own names or comments. `docs/adr/0022-valid-by-construction-command-values.md:46`
and `:130` cite ADR-0039 for the code points that the validity rule shares with the key.

**Mentions without rule text:** `.planning/PROJECT.md:20` and `.planning/ROADMAP.md:174` (a canonical normalised form
and duplicate normalised names, no step), `docs/event-model/overview.md:31`, the generated
`docs/catalogues/business-rules.md:14` and `rejection-codes.md:14` ("normalised name"), `docs/event-model/create-course.md:57-58`
(the full-width example, below), `.planning/research/FEATURES.md:77` and `PITFALLS.md:238` (research notes from before the
decision), the pending todo `.planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md`
and `.planning/STATE.md:171,177,446-447`.

**Gone since planning time:** the planning-time list named ADR-0006:80, ADR-0020:133, ADR-0022:129 and ADR-0026:97 as
mentions of ADR-0039; the search on the final tree finds ADR-0039 in ADR-0022 (lines 46 and 130) only, so those lines
carry no ADR-0039 text on this base.

**Planning history (not read, not edited), files citing ADR-0037 or ADR-0039 by ID or file name:**

| Directory                       | Files |
| ------------------------------- | ----- |
| `.planning/quick/`              | 23    |
| `.planning/quick-batches/`      | 3     |
| `.planning/todos/completed/`    | 5     |
| `.planning/phases/`             | 0     |
| `.planning/debug/`              | 0     |

The counts include this item's own PLAN and its completed todo, and the PLANs of sibling items.

## ADR-0029 review

The review gives findings only. It does not say whether a text is clear; the author alone decides that.

**`.planning/PROJECT.md`.** Purpose: it holds what the project is, its requirements and the Key Decisions that constrain
later work.

1. One purpose, one reason to change: yes. The file changes with the project's scope and decisions. Its table of Key
   Decisions is one list of decisions with their outcomes, and the footer ties its date to phase transitions.
2. Every rule it states written only here, copied from no owner: no. A Key Decisions row may carry the decision and its
   reason, but these rows state rules that another artifact owns in full:
   - line 117 (Scenario-led sections, and the removal of the fresh-agent reader test): the rule that no check lets a model
     decide whether a text is clear is owned by ADR-0030 (line 50, "model readers and judges decide whether a text is
     clear");
   - line 144 (the `renovate[bot]` version-only exemption and its mise sidecar-lock rule): owned by
     `docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md:17`;
   - line 146 (the Qodana gate: profile, pin, `failThreshold`, EditorConfig exclusion) and line 151 (the switched-off
     `LatestMinorVersion` inspection): owned by `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:73`;
   - line 148 (the functional-test skip by `scripts/ci/functional-test-inputs.sh`): owned by
     `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:100`;
   - line 149 (Renovate `rebaseWhen: "conflicted"` and why): `docs/tooling.md:1224-1232` holds the same text and no ADR
     owns it, so the tooling page is its owner.

   Rows that record a choice no other artifact owns are not copies (for example 140, the Python and uv pin, and 142, the
   Node.js 26 choice); a row that restates a rule is a finding only where the owner's passage was read and named above, and
   the review did not search the owner of every other row. The row of 2026-12-02 and row 125 pass after this item.
3. Every link points to the owner of something it uses, none back: yes. The file has no Markdown link, so there is no
   link to point back; its citations are plain-text IDs of the owners (ADR-0037, ADR-0020, ADR-0021, ADR-0026,
   ADR-0018, ADR-0002 and ADR-0003 among them).

**`docs/event-model/create-course.md`.** Purpose: it describes the command `CreateCourse` as an Event Modeling page: its
rules, examples, boundary and rejection codes.

1. One purpose, one reason to change: yes. It changes with the behaviour of the command and its tests.
2. Every rule it states written only here, copied from no owner: no, one finding. Lines 12-14 say the name is trimmed
   and length-limited and the capacity is range-checked before the command exists, and line 11 states the range of the
   capacity (1 to 1000). ADR-0022 owns those bounds (`docs/adr/0022-valid-by-construction-command-values.md:38-41`).
   The page does not list the bounds of a name, only that it is limited, so the copy is small. After this item the
   normalisation is no longer restated. The Consistency boundary paragraph cites ADR-0021 for the idempotency criterion
   and restates no rule of it beyond what the page's own decision uses.
3. Every link points to the owner of something it uses, none back: yes. The Related tests and decisions list links two
   tests and the ADRs 0020, 0021, 0022, 0023, 0026 and 0039, each the owner of something the page uses. The page is not
   cited back by any of them.

**The Then line of the full-width example** ("because NFKC makes the two names one", line 57 and the test name at line
58) stays. It names the one normal-form step that the example exercises and mirrors the test name that
`EventModelPageArchitectureTest` pins; it is an example of behaviour, not the ordered list of steps, so it is no copy of
ADR-0039.

**The Rationale cell of row 150** gives a trigger and a constraint, with no setting name and no rule text. It passes
question 2, so no `fix(261216-nek)` commit followed.

## Notes for the orchestrator

- **STATE.md.** This item did not touch it. Close the todo line 177, `Remove the copies of ADR-0037 and ADR-0039 rules`,
  and add the quick task to the table:
  `| 261216-nek | Remove the copies of ADR-0037 and ADR-0039 rules | 2026-12-16 | 5931f3fd | [261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni](./quick/261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni/) |`
  (the hash is the last commit of the item on the executor's branch and changes when the batch is merged).
- **Row 125 was in scope by a planning decision.** The Git workflow row stated the approval count, one setting that
  ADR-0037 decides, and 261216-gi1 had not listed it. Only that count and its comma changed.
- **Proposed todo, one for the artifact (ADR-0029, Found violations).** Title: "Remove the copies of other owners'
  rules from the Key Decisions of `.planning/PROJECT.md`". Area docs, severity minor, files `.planning/PROJECT.md:117,144,146,148,149,151`.
  Problem: six Key Decisions rows restate rules that ADR-0030 (reader test, 117), ADR-0041 (Renovate exemption, 144),
  ADR-0018 (Qodana gate and switched-off inspection, 146 and 151), ADR-0033 (functional-test skip, 148) and the tooling
  page (Renovate rebase rule, 149) own. Solution: reduce each row to the decision, a one-line reason and a citation of
  the owner in the form of the row of 2026-12-02 after this item, keeping every Outcome cell. Row 117 may wait for
  ADR-0044 (quick task 261216-ned) so that it cites the owner of the reader rules once.
- **Finding for the create-course page.** Lines 11-14 restate the bounds that ADR-0022 owns. Proposal: one sentence
  that cites ADR-0022 for the bounds in place of the numbers and the list of checks, in a labelled change, because the
  page also states the numbers `1` and `1000`. It is small enough for the tooling-page-style batch of event-model pages.
- **Pending todo that owns the tooling-page copy.** `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` already
  names the Branch protection bullet (line 73), so no new todo is needed for it.
- **checkAdrs.** The report `build/reports/governance/adrs.txt` ends empty in this worktree, which holds ADR-0001 to
  ADR-0043 (see the verification list).
- **Edit hooks.** No governed path was edited and no hook asked: `.planning/PROJECT.md`, the page and the todo are
  not governed.
- **Plan wording.** The plan's verify block names the row of 2026-12-02 as line 150 and the page lines as 16-18. On the
  final tree the page paragraph is lines 16-18 (two lines for the unchanged first sentence and the new sentence), and the
  todo's `files` field still reads `create-course.md:16-18` as written at the time.

## Deviations from Plan

**1. [Rule 1 - Bug] Two lines of the Outcome note were longer than 120 columns**
- **Found during:** Task 2 (the todo move), after the commit.
- **Issue:** the Outcome paragraph had one line of 121 and, after the first rewrap, one of 126 columns. `.planning/` is
  outside Spotless, so only my own check of the line width caught it.
- **Fix:** rewrapped the two lines in two new commits (`749eaf2d`, `5931f3fd`); no commit was amended.
- **Files modified:** `.planning/todos/completed/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md`.
- **Verification:** `awk 'length>120'` over the file prints nothing; Problem and Solution are still byte for byte the
  base text (`cmp` printed 0).

**Total deviations:** 1 auto-fixed (1 bug). **Impact on plan:** none on content; the Task 2 commit count rose from one to
three.

## Issues Encountered

A first full `scripts/lint.sh` run was started before the width fix and stopped, because the fix would change a tracked
file under it. Its processes were found by their working directory and stopped (they were mine); the run was repeated on
the final commit, see Verification.

## User Setup Required

None - no external service configuration required.

## Known Stubs

None.

## Threat Flags

None.

## Verification

All commands ran from the worktree root. `650839f6` is the base the plan's guards compare against.

- Task 1 PROJECT.md guards, on `59941e28` (unchanged by the later commits): the row of 2026-12-02 matches the planned
  Decision cell (1), keeps the Outcome cell (1), has no `tier` or `ADR-0003` (0); row 125 reads
  `(PR required, checks, linear history)` (1); no `dismiss_stale_reviews_on_push`, `required_approving_review_count`,
  `apply-github-settings` or `0 approvals` remains (0); the Key Decisions table has 43 rows (43); the line guard against
  `650839f6` with lines 125 and 150 removed printed 0.
- Task 1 page guards, on `d25907ce`: no `NFKC`, `lower-cased` or `collapsed` in the Command section (0); the two target
  lines are present as whole lines (1 and 1); the guard that removes the edited paragraph and diffs the page against
  `650839f6` printed 0.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL` on `d25907ce` (30 s, 19 tasks executed) and `BUILD SUCCESSFUL` on `5931f3fd`, the final commit (1 s,
  tasks up to date or from the build cache, because no input of them changed since).
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: `lint summary: 5 steps, 5 passed, 0 failed,
  0 skipped, 0 partial` on `d25907ce`; `link-cycles` reported no cycle.
- Task 2 checks on `5931f3fd`: the todo is in `completed/` and not in `pending/` (0); its first lines equal the base file
  byte for byte (`cmp` 0); the Outcome note names 261216-nek, ADR-0037 and ADR-0039 (0 missing); this SUMMARY has the five
  headings and names `docs/tooling.md`, `.planning/REQUIREMENTS.md`, `CourseName.kt`, `orchestrate-gsd` and
  `.planning/STATE.md` (0 missing); the scope gate over `git log --grep=261216-nek 650839f6..HEAD` lists only
  `.planning/PROJECT.md`, `docs/event-model/create-course.md` and the todo (0 outside the planned files).
- `mise x -- scripts/lint.sh`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0, on `5931f3fd`
  (the SUMMARY was untracked at the time).
- `mise x -- ./gradlew checkAdrs --console=plain`: `BUILD SUCCESSFUL` on `5931f3fd`; `build/reports/governance/adrs.txt`
  is empty (0 bytes).
- No Kotlin or Gradle file changed, so Qodana did not run.
