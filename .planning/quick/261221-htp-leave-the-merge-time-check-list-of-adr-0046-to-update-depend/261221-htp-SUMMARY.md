---
phase: quick-261221-htp
plan: 01
subsystem: docs
tags: [adr, renovate, mise, update-dependencies, adr-0029]

requires: []
provides:
  - ADR-0046 states the decision on the mise lock file maintenance pull request and names the update-dependencies skill for the merge check
affects: [docs/adr/0046, update-dependencies skill]

actuals:
  tokens: 1500
  tasks: 2
  commits: 2
plan_head_before: f3886c02dcd2f7d87f45ba271ab88696efb99b17
plan_head_after: e5511779d309db44ee9e0a036dcb8166921bb65a

tech-stack:
  added: []
  patterns: ["a decision record names the owner of a procedure instead of listing it (ADR-0048, ADR-0029 question 2)"]

key-files:
  created:
    - .planning/todos/completed/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md
  modified:
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md

key-decisions:
  - "The skill stays unchanged: its section Lock file maintenance of mise already holds both checks"

requirements-completed: [CICD-04]

duration: 12min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-htp Plan 01: Leave the merge-time check list of ADR-0046 to update-dependencies Summary

**ADR-0046 keeps the decision that the mise lock file pull request is never automerged and waits for a check of `mise.lock`, and sends the reader to the update-dependencies skill for what the check confirms.**

## Performance

- **Duration:** about 12 min of work, plus the 343 s shell-test step of the full lint
- **Completed:** 2026-12-21T06:44:52Z
- **Tasks:** 2
- **Files modified:** 2 (the ADR and the todo, which moved from pending to completed)

## Accomplishments

- The bullet on Renovate's own check in the lock file maintenance part of ADR-0046 no longer lists the two checks
  (the entries of Node.js and Java, the age of every added version). It keeps that the hold moved and was not waived,
  that the pull request is never automerged, and that Claude Code merges it only after the check of `mise.lock`, and it
  names the update-dependencies skill as the holder of that check.
- The Bad consequence on mise safe mode keeps its reason (the 24-hour default of mise drops both entries) and ends with
  the decision and the check. It no longer claims that the note of the pull request asks for the checks, which the note
  has not done since quick task 261219-p71.
- The front matter date is 2026-12-21, and a dated note of 261221-htp is the last bullet of More Information.
- The skill `update-dependencies` is untouched. Both checks are still in its section Lock file maintenance of mise.
- The todo is closed through the GSD todo verb with an Outcome section.

## Task Commits

1. **Task 1: ADR-0046 edit** - `2ee8ff1a` (docs)
2. **Task 2: close the todo** - `e5511779` (docs)

No SUMMARY, STATE or ROADMAP commit: the orchestrator owns those.

## Files Created/Modified

- `docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md` - four scoped changes: date, bullet, Bad consequence, note
- `.planning/todos/completed/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md` - the closed todo with its Outcome (moved from `pending/`)

## Decisions Made

None beyond the plan. The target text applied exactly as written.

## Deviations from Plan

None - plan executed exactly as written.

One execution note, not a deviation: the task 1 `<automated>` block was run in parts. Its `width` gate used quoting
that a scratch script mangled, so that gate was re-run directly with the plan's awk program and passed. The scratch
script was kept in the session scratchpad, not in the repository.

## Verification

Task 1 gates (on the uncommitted edit, then the commit hook ran on the staged file):

- All content gates passed: no "still lists", no "younger than seven days", no "asks for both checks" in the ADR; the
  bullet has no `node`, `java` or "seven days" and holds the not-an-exception sentence, "never automerged" once, the
  skill name once and `mise.lock`; the Bad consequence holds "24-hour default and drops both", "never automerged" once
  and no "note asks"; date 2026-12-21; note after the 261219-p71 note and the last bullet; the note names "no decision
  changed", the skill and T-22; no changed line over 120 columns.
- Byte-identity guard: `cksum` over the file without the four changed places printed `3247321803 9461`, as expected.
- The skill's section holds `still lists \`node\` and \`java\`` once and "younger than seven days" once.
- `mise x -- scripts/lint.sh vale typos latin-script editorconfig link-cycles`: 5 of 5 passed (3 Vale warnings in
  `docs/agent-skills-survey.md`, which this item does not touch).
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL.
- The pre-commit hook passed on both commits (format, gitleaks, reuse, typos, vale, editorconfig).

Task 2 gates on the committed tree (HEAD `e5511779`):

- `mise x -- scripts/lint.sh`: 15 steps, 15 passed, 0 failed (shell-tests 70 passed, 474 and 73 case checks passed).
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL (up to date or from the build cache, because the first run of the same content executed them).
- `git status --porcelain`: empty.
- Commits of this item that change the ADR: `2ee8ff1a`. Commits of this item that change the skill or `STATE.md`: none.
- `STATE.md` still lists the todo (1 hit), as the coordinator owns that edit.
- Qodana did not run: no Kotlin or Gradle file changed.

## Citers (Task 2 step 1)

`git grep` for `ADR-0046` / `0046-seven-day` and for `lock file maintenance`, outside `.planning/` and the ADR itself,
gave hits in 8 live files. All still read true; none relied on the removed list or on the note asking for checks:

- `.claude/skills/update-dependencies/SKILL.md` (lines 8, 79, 187-196): cites the ADR for the cooldown and for the reason (mise safe mode, 24-hour default), which the Bad consequence still holds.
- `docs/tooling.md` (943, 978-988): Claude Code checks `mise.lock` before it merges, as the skill says.
- `renovate.json5` (10-15, 162-202, line 174 the note): "ask Claude Code ... its update-dependencies skill checks `mise.lock` first".
- `docs/adr/0045-...md` (282), `docs/adr/0043-...md` (90), `docs/upstream/0030-...md` (34, 35, 44, 95, 130, 164), `docs/upstream/0035-...md` (715), `mise.toml` (16-18): cite the cooldown or name the pull request, not the list.

Live citers: 8 files, 0 that read false.

## ADR-0029 review (Task 2 step 2)

Asked about ADR-0046 as a whole and about the completed todo:

1. One purpose, one reason to change: yes. ADR-0046: the seven-day cooldown and its exceptions. Todo: yes.
2. Every rule written only here: yes for the merge check, which now lives only in the skill. The decision about where the
   cooldown of mise lives and its value is still restated by the skill (lines 8 and 189-191) and `docs/tooling.md`
   (982-985). That is a "no" that this change does not cause. It is covered by the pending todo
   `2026-12-20-make-adr-0046-the-one-owner-of-the-seven-day-cooldown.md` (T-23).
3. Every link points to the owner, none pointing back: yes for the links. The ADR names the skill in plain words and
   does not link to it, as the todo's Solution asks. A link would close a ring, because the skill links to the ADR.
   Todo: its links point to the ADR and the skill, which are the owners.
4. The name states the purpose: yes for the ADR title and the todo title.

Second candidate, not a "no" of this change: the Renovate rebase rule has no ADR owner yet. The pending todo
`2026-12-20-make-an-adr-0046-amendment-the-owner-of-the-renovate-rebase.md` (T-25) covers it. Neither todo was started
or filed here.

## Issues Encountered

None.

## Known Stubs

None.

## Threat Flags

None. Docs-only change, no new surface.

## Self-Check: PASSED

- FOUND: `docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md`
- FOUND: `.planning/todos/completed/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md`
- Pending copy of the todo: absent
- Commits `2ee8ff1a` and `e5511779` are ancestors of HEAD
