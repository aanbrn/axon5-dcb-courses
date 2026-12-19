---
phase: quick-261219-kdq
plan: 01
subsystem: docs
tags: [adr-0048, skill, contributing, untrusted-data, pull-request]
requires: []
provides:
  - the data rule of ADR-0048 for every pull request from outside the repository, planning files included
  - the skill complete-hand-made-pull-request widened to every such pull request, with a pinned merge for one prepared through Claude Code
affects: [Project Skills table, orchestrating session handling of pull requests from outside]
actuals:
  tokens: 4200
  tasks: 3
  commits: 2
plan_head_before: 458555b9a7a9c97aa2d5e37d7147449e90edf674
plan_head_after: 51241270
key-files:
  created: []
  modified:
    - docs/adr/0048-documentation-for-people-and-skills-for-agents.md
    - .claude/skills/complete-hand-made-pull-request/SKILL.md
    - .claude/CLAUDE.md
key-decisions:
  - "The data rule of ADR-0048 covers every pull request from a fork or by an author who is not the maintainer, made by hand or through Claude Code, planning files under .planning/ included"
  - "A pull request prepared through Claude Code merges only at the commit the maintainer read, through gh pr merge --squash --match-head-commit, with no auto-merge"
requirements-completed: [AIDEV-02, GH-03]
duration: 25 min
completed: 2026-12-19
status: complete
---

# Phase quick-261219-kdq Plan 01: Widen the untrusted-data rule of ADR-0048 Summary

**ADR-0048 and the skill now read every pull request from outside the repository as untrusted data, planning files included, and the skill merges one prepared through Claude Code only at the commit the maintainer read**

## Performance

- **Duration:** about 25 min
- **Tasks:** 3
- **Files modified:** 3, plus this SUMMARY

## Accomplishments

- ADR-0048, Contributions, splits the old bullet: the completion of a pull request made by hand stays word for word, and
  a new bullet states the data rule for every pull request from outside, names the planning files under `.planning/`
  and defines "outside" as a fork or an author who is not the maintainer. The front matter has a second
  decision-makers entry, and More Information has the update note of quick task 261219-kdq.
- The skill keeps its name. Its description (one plain line with "outside"), title, introduction, When it applies and
  Rules cover every pull request from outside; a later push goes back to step 1. Step 2 routes by kind: made by hand to
  step 3, prepared through Claude Code to the new step 6, declined to step 5. Step 6 waits for the required checks and
  the maintainer's approval, then runs `gh pr merge <N> --squash --match-head-commit <hash>`, sends a moved head back
  to step 1 and uses no auto-merge flag.
- The Project Skills row of `.claude/CLAUDE.md` shows the widened description from one run of the pinned generator.

## Task Commits

1. **Task 1: widen the data rule and the scope, regenerate the row** - `567e16a6` (docs)
2. **Task 2: the pinned merge** - `51241270` (docs)
3. **Task 3: review, SUMMARY and gates** - no commit of its own (the orchestrator commits this SUMMARY)

## Files Created/Modified

- `docs/adr/0048-documentation-for-people-and-skills-for-agents.md` - widened data rule, decision-makers entry, update note
- `.claude/skills/complete-hand-made-pull-request/SKILL.md` - widened scope and rules, routing in step 2, new step 6
- `.claude/CLAUDE.md` - the regenerated Project Skills row

## Decisions for the author

- **D-01 (boundary).** A pull request is from outside when it comes from a fork or its author is not the maintainer,
  made by hand or through Claude Code. Renovate and release-please stay out. Done as planned.
- **D-02 (ADR-0048).** The Contributions bullet split in two, the decision-makers entry and the update note added, and
  `date` set to 2026-12-19, which is the execution day and the day it already had. Done as planned.
- **D-03 (the skill keeps its name).** Description, title, introduction, When it applies and Rules widened; no
  re-admission in `.gitignore`, `scripts/doctor.sh`, ADR-0043 or AIDEV-02. The description is one plain line with no
  colon followed by a space, no space followed by a hash and no pipe. Done as planned.
- **D-04 (the path after the read; a choice the author may reverse).** A pull request made by hand is completed as
  before. One prepared through Claude Code merges as steps 6 to 8 of "Propose a change" say, only at the pinned hash
  through `gh pr merge <N> --squash --match-head-commit <hash>`; a moved head, a branch update included, goes back to
  step 1. The alternative is to complete every pull request from outside; that would close the pull requests that the
  contributing guide promises to squash-merge and would change steps 3 to 8 of the guide.
- **D-05 (the guide unchanged; the author may overrule).** `.github/CONTRIBUTING.md` states no data rule, and both of
  its statements about what happens to a pull request stay true.
- **D-06 (ADR-0043 and AIDEV-02 unchanged; the author may overrule).** ADR-0043 records the admission of 2026-12-19,
  and AIDEV-02 names only the skill's name.

## ADR-0029 review

Purpose of the ADR-0048 change: decide how the maintainer's agent treats every pull request from outside. Purpose of the
skill: carry that out for the orchestrating session.

- **Q1 (one purpose, one reason to change).** ADR-0048: yes, the decision keeps one subject, Contributions. The skill:
  yes, one procedure for pull requests from outside; its only reason to change is that decision or the guide's steps.
- **Q2 (every rule written only here).** The skill cites ADR-0048 (Contributions) for the data rule and restates none of
  its reasons; the merge command and the label rule are cited to the guide and to `orchestrate-gsd`. The search
  `git grep -n -i -e 'made by hand' -e 'hand-made' -e 'as data' -- ':!.planning'` gave these hits, each judged:
  - ADR-0048 (checks, completion bullet, Bad consequence, the new bullet and the update note): all true after this
    item.
  - `.github/CONTRIBUTING.md`, paragraph after the numbered list: it says the maintainer asks Claude Code to complete a
    pull request prepared without Claude Code, which follows a project skill for pull requests made by hand. Still true.
  - ADR-0043, the bullet of the skill: it says how the session completes a pull request made by hand and that the
    proposal is handed over as marked data. Still true, but it describes one half of the widened skill (see the
    finding below).
  - `update-dependencies`, "Vendored skills": the maintainer's own update, from inside the repository. Still true. Its
    own data rule covers the text of a Renovate pull request and stays out of this item.
  - ADR-0031 ("hand-made version bump"): true, unrelated.
  - `.gitignore`, `scripts/doctor.sh`, `scripts/test-doctor.sh`, the Project Skills row and the skill front matter: the
    skill's name only.
  - ADR-0043 line 30, `docs/upstream/0001-*` and `governance/governed-paths.txt`: unrelated uses of the words.
- **Q3 (links point to owners, none back).** The skill links one way to ADR-0048 (plain text), `orchestrate-gsd`,
  `verify-touched-modules` and `.github/CONTRIBUTING.md`; the guide names the skill in plain words only. link-cycles
  reports no cycle.
- Step references of the skill: step 1 pins the hash, step 3 completes, step 5 closes, step 6 merges, and its
  references to steps 3, 6, 7 and 8 of "Propose a change" match the guide (3 the Claude Code route with planning files,
  6 the required checks, 7 the label, 8 the up-to-date branch and the squash merge).
- No "no" in text this item wrote. I give no verdict on clarity: the author confirms it (ADR-0044).

## Deviations from Plan

**1. [Rule 3 - Blocking] The Claude trailer.** The plan names `Co-Authored-By: Claude Opus 5.5`; the dispatch and the
session attribution require `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`. The first commit was made with
the Opus trailer and amended (before any other commit, unpushed) to the Sonnet one; both commits carry the Sonnet
trailer.

**2. [Adaptation] The commits of Task 1 and Task 2 touch the same skill file, so the first line of step 1 was
rewrapped.** The new title of step 1 made the line 122 columns; I moved one word to the next line. Content unchanged.

**Total deviations:** 2 (one trailer, one wrap). **Impact:** none on the delivered content.

## Issues Encountered

None.

## Notes for the orchestrator

- `.planning/STATE.md`, quick-task table: add a row for 261219-kdq, "Widen the untrusted-data rule of ADR-0048 to every
  pull request from outside", with the commits `567e16a6` and `51241270`. I wrote nothing to STATE.md, ROADMAP.md or
  BATCH.json.
- No planned file is a governed path (checked against `governance/governed-paths.txt`: it lists `.claude/settings.json`
  and `.github/**`, not `.claude/skills/`, `docs/adr/` or `.claude/CLAUDE.md`), so the pull request needs no
  `governance-approved` label and the merge back asks no governed-path question.
- The author reads the ADR change and the skill for clarity (ADR-0044) and reviews the changed skill (ADR-0043,
  Confirmation).
- **Finding outside this item, owner ADR-0043.** The bullet of `complete-hand-made-pull-request` under "The admitted
  skills" says the skill completes a pull request made by hand. It stays true but now describes half of the skill, which
  also reads every pull request from outside as data and merges one prepared through Claude Code. Proposal: one added
  clause in that bullet; this plan decided it stays (D-06), so the author decides.
- **Finding outside this item, owner `.github/CONTRIBUTING.md`.** The guide says nothing about the fact that a pull
  request prepared through Claude Code from a fork is also read as data before any of its code runs. Steps 6 to 8 stay
  true. Proposal: one sentence in step 8 or the paragraph after the list; the guide is a governed path, so the change
  needs the author's approval and the label.
- **Finding outside this item, owner `update-dependencies`.** Its own data rule lists a pull request body, comment,
  release note, changelog and diff but not a planning file; a Renovate pull request carries none, so no change is
  needed. Noted only for completeness.

## Verification

Commits: `567e16a6` (Task 1), `51241270` (Task 2). No Kotlin or Gradle source changed, so the Qodana gate did not run.

- Task 1 verify lines (description one plain line, no colon-space, hash or pipe, "outside" present, old phrases gone,
  `fork` and `.planning/` in the skill sections, `never merged itself` kept, ADR-0048 Contributions has "outside the
  repository" and `.planning/`, completion sentence kept, old data sentence gone, update note and decision-makers entry
  present, date 2026-12-19, Project Skills row has "outside") - all as expected on `567e16a6`.
- `mise x -- ./gradlew spotlessCheck checkAdrs --console=plain` - BUILD SUCCESSFUL, on `567e16a6`.
- `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script claude-md link-cycles` - 7 passed (claude-md: 7
  sections equal what generate-claude-md writes; link-cycles: 126 dependencies from 227 links, no cycle), on `567e16a6`.
- Task 2 verify lines (six numbered steps, one `--match-head-commit` in step 6, no `--auto`, `.planning/` and `step 6` in
  step 2, two `Co-authored-by` mentions) - all as expected on `51241270`.
- `mise x -- ./gradlew spotlessCheck --console=plain` - BUILD SUCCESSFUL, on `51241270`.
- `mise x -- scripts/lint.sh editorconfig reuse typos latin-script claude-md link-cycles` - 6 passed, on `51241270`.
- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest
  --console=plain` - BUILD SUCCESSFUL, on `51241270`.
- `mise x -- scripts/lint.sh` - `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0, on `51241270` with this SUMMARY present as an untracked file.
