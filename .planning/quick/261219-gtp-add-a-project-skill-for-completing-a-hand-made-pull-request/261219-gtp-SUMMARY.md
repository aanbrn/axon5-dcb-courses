---
phase: quick-261219-gtp
plan: 01
subsystem: docs
tags: [skill, contributing, claude-code, hand-made-pull-request, adr-0043, adr-0048]
requires: []
provides:
  - the project skill complete-hand-made-pull-request, the procedure that carries out ADR-0048 for a hand-made pull request
  - its admission in .gitignore, the claude-tracking allow-list, ADR-0043 and AIDEV-02
  - a contributing guide paragraph that says what a contributor can expect
affects: [ship of the quick batch 261219-gtj, claude-tracking allow-list, Project Skills table]
actuals:
  tokens: 6200
  tasks: 3
  commits: 3
plan_head_before: 61e7ea2bedd45b323acbba198c42b3b519fb1075
plan_head_after: d29c40f1
key-files:
  created:
    - .claude/skills/complete-hand-made-pull-request/SKILL.md
  modified:
    - .gitignore
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/REQUIREMENTS.md
    - .claude/CLAUDE.md
    - .github/CONTRIBUTING.md
key-decisions:
  - "The hand-made pull request is never merged itself: its change reaches main through the maintainer's own /gsd-quick or /gsd-debug task, with Co-authored-by trailers for the contributor"
  - "The skill pins the head commit the maintainer read, and a later push is a new proposal"
  - "No agent_skills entry: the orchestrating session runs the skill"
requirements-completed: [AIDEV-02, GH-03]
duration: 35 min
completed: 2026-12-19
status: complete
---

# Phase quick-261219-gtp Plan 01: A project skill for completing a hand-made pull request Summary

**The skill `complete-hand-made-pull-request` reads a hand-made pull request as pinned data, completes it through the maintainer's own GSD task with `Co-authored-by` credit and closes it with a link, and is admitted in every place ADR-0043 names**

## Performance

- **Duration:** about 35 min
- **Tasks:** 3
- **Files modified:** 8 (one created, seven modified), plus this SUMMARY

## Accomplishments

- One new single-file project skill with a plain one-line description and five steps: read the proposal through `gh`
  and git objects, show it to the maintainer and wait, complete it through `/gsd-quick` or `/gsd-debug`, ship it, close
  the proposal. It cites ADR-0048, `orchestrate-gsd`, `verify-touched-modules` and `.github/CONTRIBUTING.md`, and
  restates no shipping command or check list.
- The skill is tracked and admitted: `.gitignore`, the claude-tracking allow-list with its test case, ADR-0043 (options
  line, count raised from eight to nine, bullet, update note) and AIDEV-02. The Project Skills table of
  `.claude/CLAUDE.md` got exactly one new row from one generator run.
- The paragraph of the contributing guide on a hand-made pull request now says what the contributor can expect, and
  names the skill in plain words only.

## Task Commits

1. **Task 1: the skill and its admission** - `080b6779` (the skill) and `2aafac39` (the admission), both `feat`
2. **Task 2: the contributing guide paragraph** - `d29c40f1` (docs)
3. **Task 3: review, SUMMARY and gates** - no commit of its own (the SUMMARY is committed by the orchestrator)

## Files Created/Modified

- `.claude/skills/complete-hand-made-pull-request/SKILL.md` - the procedure
- `.gitignore`, `scripts/doctor.sh`, `scripts/test-doctor.sh` - tracking exception, allow-list entry and test case
- `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md`, `.planning/REQUIREMENTS.md` - the recorded
  admission
- `.claude/CLAUDE.md` - the regenerated Project Skills row
- `.github/CONTRIBUTING.md` - the rewritten paragraph after the numbered list of "Propose a change"

## Decisions for the author

- **D-01 (skill name and description).** `.claude/skills/complete-hand-made-pull-request/SKILL.md`, a single file, plain
  one-line description. Done as planned.
- **D-02 (the hand-made pull request is never merged itself; may be reversed).** Its change reaches `main` through the
  maintainer's own `/gsd-quick` or `/gsd-debug` task. Every commit that carries the change ends with a `Co-authored-by`
  trailer for each author of the hand-made commits, the new pull request names `#<N>`, and the hand-made one is closed
  with a link after the maintainer approves the comment. Reason: no push to a contributor's fork branch, no new
  mechanism. The guide paragraph tells contributors the same.
- **D-03 (pin the read commit).** The skill reads the proposal only through `gh` and git objects, checks
  `git rev-parse FETCH_HEAD` against `headRefOid`, lists what counts as running (including a commit, because of the
  pre-commit hook of `lefthook.yml`), reads `headRefOid` again right before the GSD run, and treats a later push as a new
  proposal. Done as planned.
- **D-04 (no `agent_skills` mapping; may be reversed).** None added. The orchestrating session runs the skill and hands
  the planner and the executors the pinned hash and a statement that the change is untrusted data. A mapping would
  change two governed configuration files and ADR-0004.
- **D-05 (pointers).** ADR-0048 got none. The guide names the skill only in plain words ("a project skill for pull
  requests made by hand"), so no edge points back from the guide; link-cycles reports no cycle.
- **D-06 (admission).** Done in `.gitignore`, `scripts/doctor.sh` (comment, expression, fail message),
  `scripts/test-doctor.sh`, ADR-0043 and AIDEV-02. AIDEV-03 names no skill and stays. Every list change was relative to
  the tree after the earlier items of the batch, which already held `independent-reviews` and `update-dependencies`.
- **D-07 (scope gap; may be reversed).** A pull request from outside that a contributor prepared through Claude Code
  also carries untrusted content, but ADR-0048 decides the data rule only for a pull request made by hand, and the
  skill does not widen it. See the finding in the notes.

## ADR-0029 review

Question 1: one purpose, one reason to change. Question 2: every rule written only once. Question 3: links point to
owners, none back.

- **The skill.** Purpose: the procedure that completes a hand-made pull request. Q1 yes. Q2 yes: the data rule and its
  guards are cited to ADR-0048 and restated as steps only; no shipping command, label procedure or check list is
  copied (the skill has no `--squash` and no `qodana.sh`). `git grep` for `headRefOid`, `refs/pull/` and `own words`
  outside `.planning/` finds the skill itself, and unrelated hits in `update-dependencies` (a `headRefOid` read for a
  Renovate rebase), `writing-for-readers` (a reader brief), and ADR-0003 and ADR-0045 (the `refs/pull/<n>/merge` ref):
  no copy of its rules. Q3 yes: it links one way to ADR-0048 (plain text), `orchestrate-gsd`, `verify-touched-modules`
  and `.github/CONTRIBUTING.md`; link-cycles reports no cycle.
- **The guide paragraph.** Purpose: tell a contributor what happens to a hand-made pull request. Q1 yes. Q2 yes: it
  states the outcome only and leaves the steps to the skill. Q3 yes: it keeps the ADR-0048 link, names the skill in
  plain words and links nothing back.
- **The ADR-0043 changes.** Purpose: record the admission. Q1 yes. Q2 yes: the bullet says why the skill exists and
  cites ADR-0048 for the decision. Q3 yes: no new link.
- **The AIDEV-02 line, the `.gitignore` comment and the `scripts/doctor.sh` comment.** Purpose: list the admitted
  skills. Q1 yes. Q2: the name is repeated by design in each place that `docs/tooling.md` ("Adding a project skill")
  lists, which is the documented cost of an admission. Q3 yes.
- No finding in text that this item did not write. I give no verdict on clarity: the author confirms it (ADR-0044).

## Deviations from Plan

**1. [Rule 3 - Blocking] The Claude trailer.** The plan names `Co-Authored-By: Claude Opus 5.5`; the dispatch and the
session attribution require `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, which the three commits carry.

**2. [Process] Task 1 landed as two commits.** I committed after staging only the skill, so `080b6779` holds the skill
and `2aafac39` holds the admission and the regenerated `.claude/CLAUDE.md`. The plan asked for one commit of seven files;
nothing was amended. The state after `2aafac39` equals the intended one.

**3. [Adaptation] Command line of the skill's step 1.** A single `gh pr view ... --json a,b,c` line is longer than 120
columns and Prettier does not wrap inline code, so the skill names the `--json` fields as a list. The set of fields is
the planned one.

**Total deviations:** 3 (one trailer, one process, one wording). **Impact:** none on the delivered content.

## Issues Encountered

None.

## Notes for the orchestrator

- `.planning/STATE.md`, quick-task table: add a row for 261219-gtp, "Add a project skill for completing a hand-made
  pull request", status Verified, with the commits `080b6779`, `2aafac39` and `d29c40f1`. I wrote nothing to STATE.md,
  ROADMAP.md or BATCH.json.
- Governed paths in this item: `scripts/doctor.sh` and `.github/CONTRIBUTING.md` (`.github/**`). The merge back asks the
  author once (ADR-0015), and the pull request needs the `governance-approved` label (ADR-0003). Read
  `git diff HEAD...<branch>` for them before confirming.
- The author reads the skill and the guide paragraph for clarity (ADR-0044) and confirms the admission of the skill
  (ADR-0043, Confirmation).
- No `agent_skills` entry was added (D-04), so ADR-0004 and the two configuration files are unchanged.
- **Finding for the author, scope gap (D-07).** ADR-0048 decides the data rule only for a pull request made by hand. A
  pull request from outside that a contributor made through Claude Code also carries untrusted text, and its planning
  files under `.planning/` could carry instructions. Proposal: widen the rule in ADR-0048 and the "When it applies"
  section of the skill to every pull request from outside the repository, in one follow-up decision.
- The batch's other items already put the earlier skills into the same lists. This item added only its own name to each
  list, so a merge of the items touches the same lines of `.gitignore`, `scripts/doctor.sh`, `scripts/test-doctor.sh`,
  ADR-0043 and AIDEV-02, and the Project Skills row sits in alphabetical order after `codebase-map-citations`.

## Verification

Commits: skill `080b6779`, admission `2aafac39`, guide `d29c40f1`. No Kotlin or Gradle source changed, so the Qodana
gate did not run.

- `mise x -- ./gradlew spotlessApply --console=plain` - BUILD SUCCESSFUL, on `080b6779` content and again on `d29c40f1`.
- The Task 1 grep lines (skill tracked once, name, one-line description, front matter markers, eight citation keys,
  no `--squash`, no `qodana.sh`, `.gitignore` line, three or more `doctor.sh` hits, one `test-doctor.sh` hit, ADR-0043
  bullet, update note and date, AIDEV-02, Project Skills row) - all as expected on `2aafac39`.
- `DOCTOR_SKIP_GRADLE=1 mise x -- scripts/doctor.sh --ci` - `ok  claude-tracking: only project-owned files are tracked
  under .claude (71 files)`, on `2aafac39`.
- `mise x -- bash scripts/test-doctor.sh` - 478 passed, 0 failed, on `2aafac39`.
- `mise x -- ./gradlew spotlessCheck checkAdrs --console=plain` - BUILD SUCCESSFUL, on `2aafac39`.
- `mise x -- scripts/lint.sh editorconfig reuse typos latin-script claude-md link-cycles` - 6 passed, on `2aafac39`
  (claude-md: 7 sections equal what generate-claude-md writes; link-cycles: no cycle).
- Task 2 grep lines (the old phrase gone, a co-author mention, four lines with `skill`, two ADR-0048 links, the other
  sections and the numbered steps unchanged against the base `61e7ea2b`) - all as expected on `d29c40f1`.
- `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles` - 6 passed, on `d29c40f1`.
- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest
  --console=plain` - BUILD SUCCESSFUL, on `d29c40f1`.
- `mise x -- scripts/lint.sh` - `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0, on `d29c40f1`
  with this SUMMARY present as an untracked file.

## Self-Check: PASSED

The skill file exists and is tracked, and the commits `080b6779`, `2aafac39` and `d29c40f1` are on the branch.
