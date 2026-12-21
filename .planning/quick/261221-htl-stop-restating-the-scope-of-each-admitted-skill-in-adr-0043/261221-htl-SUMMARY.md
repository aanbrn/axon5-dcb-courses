---
phase: quick-261221-htl
plan: 01
subsystem: docs
tags: [adr, adr-0043, project-skills, adr-0029]

requires: []
provides:
  - "ADR-0043 section The admitted skills in the reduced form: skill, author's decision, reason for a skill of its own"
  - "An opening paragraph that names the description of each SKILL.md as the owner of its scope"
  - "The todo on the admitted-skill scopes closed with an Outcome"
affects: [units C5, C7, C8 of the work plan (admissions, renames, splits of project skills)]

actuals:
  tokens: 3500
  tasks: 2
  commits: 2

plan_head_before: f3886c02dcd2f7d87f45ba271ab88696efb99b17
plan_head_after: 738b93802a60992855498669a92af7c3b74c433d

tech-stack:
  added: []
  patterns: ["An admitted-skill entry holds the decision and the reason, never the scope"]

key-files:
  created: []
  modified:
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/todos/completed/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md

key-decisions:
  - "Each entry of The admitted skills keeps the skill, the author's decision and why the knowledge became a skill of its own; the description of the skill's SKILL.md owns its scope"

patterns-established:
  - "A later admission adds one entry in the form the opening paragraph of The admitted skills states"

requirements-completed: [AIDEV-02, AIDEV-03]

duration: 12min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-htl Plan 01: Stop restating the scope of each admitted skill in ADR-0043 Summary

**ADR-0043 entries now hold the skill, the author's admission decision and the reason for a skill of its own, and an opening paragraph sends the reader to each skill's `description` for its scope.**

## Performance

- **Duration:** 12 min (the shell-tests step of the full lint took 342 s of it)
- **Started:** 2026-12-21T06:23:00Z
- **Completed:** 2026-12-21T06:36:00Z
- **Tasks:** 2
- **Files modified:** 2 (the ADR, and the todo moved from pending to completed)

## Accomplishments

- The section The admitted skills of ADR-0043 opens with one paragraph that defines an entry and names the
  `description` in the skill's `SKILL.md` as the owner of what the skill covers.
- All eight entries lost their one-file opening phrase, their scope sentence and the sentences on which agents load the
  skill, and the closing sentence of `select-agent-skills`. They kept every reason and citation (UP-0026, UP-0031,
  ADR-0032, ADR-0044, four times ADR-0048, 261219-gtj three times, 261219-gtl, decision 7, the regression gate story,
  the missed Renovate rebase procedure). The reasons are in the past tense, and the entries of the three skills of
  2026-12-10 and of `writing-for-readers` gained the sentence "The author admitted ... on <date>".
- A dated note of quick task 261221-htl sits between the note of 261221-f3l and the Decisions line.
- The todo moved to `.planning/todos/completed/` through the GSD todo verb, with an Outcome section.

## Task Commits

1. **Task 1: rewrite The admitted skills, add the dated note** - `29ec2f3c` (docs)
2. **Task 2: close the todo on the admitted-skill scopes** - `738b9380` (docs)

**Plan metadata:** left to the orchestrator (SUMMARY is not committed by this executor).

## Files Created/Modified

- `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md` - the reduced entries, the opening paragraph and the dated note
- `.planning/todos/completed/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md` - the closed todo with its Outcome (renamed from `pending/`)

## Decisions Made

None beyond the plan. The target text was applied as written, with no wording change.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None. The full `scripts/lint.sh` ran in the foreground tool call, which moved it to the background after 180 s. The
result was read from its output file after it ended.

## Verification

All commands ran in the worktree, from the root.

- Task 1 gates (the inline `awk`, `grep` and `cksum` block of the plan, all 15 tests): all passed. Measured values: 8
  dated bold headings (>= 8), one-file phrases 0, agent-loading sentences 0, the eight scope sentences 0, opening
  paragraph names `description` and `SKILL.md`, entries without a decision sentence 0, section lines over 120 columns 0,
  no lost citation, ADR-0048 >= 4, 261219-gtj >= 3, the note between 261221-f3l and Decisions, More Information
  without the new note `3768883166 3122`, the file outside the section and More Information `2743963632 5781`, front
  matter date `2026-12-21`. Ran on the content of commit `29ec2f3c`.
- `mise x -- scripts/lint.sh vale typos latin-script editorconfig link-cycles`: `lint: all selected steps passed`
  (5 of 5). Vale printed 3 warnings in `docs/agent-skills-survey.md` lines 537-538 (Google.FirstPerson), 0 errors. They
  are not in a file of this change, and they did not fail the step. Ran on `29ec2f3c`.
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL` on `29ec2f3c`, and again on `738b9380`.
- `mise x -- scripts/lint.sh` (full): `lint summary: 15 steps, 15 passed, 0 failed, 0 skipped, 0 partial`, on
  `738b9380`. Qodana did not run, because no Kotlin or Gradle file changed.
- Task 2 gates: the completed todo exists, the pending copy is gone, the Outcome names 261221-htl, `.planning/STATE.md`
  still lists the todo (1 match), `git status --porcelain` is empty, and `git diff --name-status f3886c02..HEAD` shows
  only the ADR (M) and the todo move (R055). It has no `.planning/STATE.md` and no other path.

## Citers of ADR-0043 (Task 2 step 1)

`git grep -n 'ADR-0043\|0043-project-skills'` outside `.planning/quick`, `.planning/quick-batches` and the ADR itself
found 66 hits. 30 of them are in live artifacts: 5 in `.claude/skills/`, 3 in `.gitignore`, 4 in `scripts/lint.sh`,
3 in ADR-0004, 3 in ADR-0014, 1 in ADR-0048, 4 in `docs/agent-skills-survey.md`, 2 in `docs/tooling.md`, 1 each in
`.planning/PROJECT.md` and `.planning/REQUIREMENTS.md`, and 3 in the codebase map. The remaining 36 are planning
history (`.planning/STATE.md`, notes and todos), which sit in the record class of ADR-0029.

All 30 live citers still read true, and none relied on the scope text of an entry. I read the lines of planning decision
6 and the other lines of `docs/adr/` and `.planning/REQUIREMENTS.md` in context. One observation, not caused by this
change: `.planning/REQUIREMENTS.md` AIDEV-02 says the admitted skills are "tracked as single `SKILL.md` files", which
is not true of `verify-before-commit` (tracked as a whole directory). That sentence belongs to the requirement, not to
the ADR, and the planning decision says the requirement text does not change. No todo covers it.

## ADR-0029 review (Task 2 step 2)

About ADR-0043 as a whole:

1. Purpose in one sentence, one reason to change: yes. Where the project skills live until the plugin exists and on
   what terms; the reason to change is the landing of the plugin or a new admission.
2. Every rule written only here, copied from no owner: yes for this change. The scope of each skill now lives only in
   its `description`. Two candidates remain, both seen at planning and not caused by this change:
   - ADR-0004 lines 207-211 tell the same `verify-before-commit` failure story as the first entry here. The pending
     todo `2026-12-20-split-adr-0004-into-agent-wiring-gates-and-review-tooling.md` covers ADR-0004.
   - The chosen option of Considered Options and the Decisions line of More Information list the admission dates
     again, so an admission edits three places of this ADR. For unit C5 to weigh, through the pending todo
     `2026-12-20-move-the-steps-of-adding-a-project-skill-into-add-project-sk.md`.
3. Every link points to the owner, none back to a user: no, one finding that this change does not cause. The paragraph
   "The amendment: AIDEV-02 cites this ADR for the interim exception, and AIDEV-03 covers the project skills as a
   group" in The rule mentions the artifact that cites this ADR. Evidence: lines 51-52 of the ADR, which are byte
   identical to HEAD before this change. I found no pending todo that covers it, and I filed none, as the plan orders.
4. The name states the purpose: yes (the title of the ADR).

About the completed todo: purpose in one sentence yes, rules copied from no owner yes (it cites ADR-0029 and the
audit finding), links point to owners yes, name states its purpose yes.

## Handoff to unit C6

Decision D-04 of quick task 261219-gtp records why no GSD agent loads `complete-hand-made-pull-request` through
`agent_skills` (the orchestrating session runs it and hands the planner and the executors the proposal as marked data).
That reason left ADR-0043 with the removed sentence. It is kept in
`.planning/quick/261219-gtp-add-a-project-skill-for-completing-a-hand-made-pull-request/261219-gtp-PLAN.md`. The
orchestrator hands this citation to the pending todo
`2026-12-12-check-that-every-project-skill-is-assigned-to-agents-or-kept.md` (unit C6), which builds the list of skills
that stay with the main session, with their reasons.

## Threat Flags

None.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

Units C5, C7 and C8 can add or rename entries in the form that the opening paragraph of The admitted skills states.
`.planning/STATE.md` still lists the closed todo under Pending Todos, because the coordinator of quick batch 261221-htk
owns that edit.

## Self-Check: PASSED

- FOUND: `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md`
- FOUND: `.planning/todos/completed/2026-12-20-stop-restating-the-scope-of-each-admitted-skill-in-adr-0043.md`
- FOUND commit `29ec2f3c` and commit `738b9380` (both ancestors of HEAD)

---
*Phase: quick-261221-htl*
*Completed: 2026-12-21*
