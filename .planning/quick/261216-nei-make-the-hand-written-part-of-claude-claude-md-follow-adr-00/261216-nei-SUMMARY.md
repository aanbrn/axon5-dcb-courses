---
phase: quick-261216-nei
plan: 01
subsystem: docs
tags: [claude-md, adr-0029, adr-0010, adr-0032, citations]
requires: []
provides:
  - "The hand-written part of .claude/CLAUDE.md with each rule that another artifact owns reduced to a short sentence plus a citation of its owner"
  - "Both ADR-0029 todos on CLAUDE.md and ADR-0010 closed with an Outcome note"
affects: [codebase-map todo]
actuals:
  tokens: 9000
  tasks: 3
  commits: 3
plan_head_before: 0892e130342ff5bd51df77217f349c57fe09c42b
plan_head_after: b0515765c1fae3950a1154cffb3e9ee3324d8601
tech-stack:
  added: []
  patterns: ["a rule owned elsewhere is one short sentence plus a citation of its owner (ADR-0029, rule 2)"]
key-files:
  created:
    - .planning/todos/completed/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md
  modified:
    - .claude/CLAUDE.md
    - .planning/todos/completed/2026-12-14-make-adr-0010-follow-adr-0029.md
    - .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md
key-decisions:
  - "The frequency rule of Working Rules is cited through ADR-0032, not the reconcile-knowledge skill, because a code-span skill name closes a link cycle with .claude/CLAUDE.md"
requirements-completed: []
coverage:
  - id: D1
    description: "The Build Rules bullet on test fixtures is one sentence with checkTestFixtures and the ADR-0010 link; the Working Rules opening states its purpose and links ADR-0032"
    verification:
      - kind: other
        ref: "planned-text guard, width and link checks, lint steps claude-md and link-cycles on commit d48b64e9"
        status: pass
    human_judgment: false
  - id: D2
    description: "The governed-paths, generated-sections, lint-before-push, pull-request and Decision Precedence places cite their owners"
    verification:
      - kind: other
        ref: "planned-text guard over Tasks 1 and 2, width and link checks, lint steps on commit 9fd5437b"
        status: pass
    human_judgment: false
  - id: D3
    description: "Both todos are closed with an Outcome note and the codebase-map todo names the further copy in ARCHITECTURE.md"
    verification:
      - kind: other
        ref: "planned-text guards over the three todos, spotlessCheck and the full scripts/lint.sh on commit b0515765"
        status: pass
    human_judgment: false
  - id: D4
    description: "The text of the changed sentences reads clearly to an agent and to a contributor"
    verification: []
    human_judgment: true
    rationale: "Only the author confirms that a text is clear (no model-judged readability gates)"
duration: 40min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-nei Plan 01: Make the hand-written part of CLAUDE.md follow ADR-0029 Summary

**Seven places of the hand-written part of `.claude/CLAUDE.md` now give the short sentence a session needs plus a citation of the owner (ADR-0010, ADR-0032, ADR-0015, ADR-0028, ADR-0036, GH-06), and both todos on the subject are closed.**

## Performance

- **Duration:** 40 min
- **Tasks:** 3
- **Files modified:** 4 (and the todo moved by rename)
- **Base:** `0892e130` (wave 2 of batch 261216-nec)

## Accomplishments

- The Build Rules bullet on test fixtures went from four lines to one sentence with `checkTestFixtures` and a link to
  ADR-0010, amendment of 2026-12-05.
- The opening of Working Rules states what the section is for and links ADR-0032, which names the skill that owns the
  routing; the skill itself is not named, so `link-cycles` still reports no cycle.
- The bullet on governed paths keeps its title and all instructions to the agent; the tool list, the branch names of an
  agent worktree and the merge targets stay in ADR-0015.
- The bullet on generated sections no longer lists the seven sections or gives ADR-0028's reason for the placeholder.
- The lint bullet cites ADR-0036, Agent Git Workflow cites GH-06, and the list of Decision Precedence is introduced as
  Key Decisions and requirements.
- Both todos are in `.planning/todos/completed/` with an Outcome note; the codebase-map todo names the further copy in
  `.planning/codebase/ARCHITECTURE.md`.

## Task Commits

1. **Task 1: cite ADR-0010 and ADR-0032** - `d48b64e9` (docs)
2. **Task 2: leave hook, section and lint rules to their owners** - `9fd5437b` (docs)
3. **Task 3: close both todos, note the further copy** - `b0515765` (docs)

## Files Created/Modified

- `.claude/CLAUDE.md` - the seven edits above, outside the GSD markers only
- `.planning/todos/completed/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md` - moved, Outcome note added
- `.planning/todos/completed/2026-12-14-make-adr-0010-follow-adr-0029.md` - moved, Outcome note added
- `.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md` - section "A further copy (2026-12-16)"

## Decisions Made

- ADR-0032 is the citation for the frequency rule. The skill `reconcile-knowledge` links `.claude/CLAUDE.md`, so naming
  it in a code span closes a cycle, and naming it as plain text would hide the cycle from the check.

## Deviations from Plan

None - plan executed exactly as written. Wave 1 had regenerated the Project Skills row of upstream-contribution and
rewritten `docs/tooling.md`; neither touches a line this plan edited, every planned old text was found unchanged, and
`docs/tooling.md:374` now cites the Build Rules for the shell-test rule, whose bullet stays as it is.

## Issues Encountered

None. The `eol` lint step skipped on the dirty tree before the first commit and passed in the full lint run after the
commits.

## Citation inventory

### Rules of the hand-written part and their owners

Line numbers are those of `.claude/CLAUDE.md` after the change; each row was checked against the file and the owner.

| Lines   | Rule                                                      | Owner                                                                                    | Action                                  |
| ------- | --------------------------------------------------------- | ---------------------------------------------------------------------------------------- | --------------------------------------- |
| 463-466 | No deviation from GSD                                     | here; `orchestrate-gsd` skill line 14 cites it                                           | kept                                    |
| 478     | Decision Precedence: decisions and requirements win       | here; ADR-0028 (line 63) records the form                                                | list intro widened to requirements      |
| 480     | Buildpacks, not Jib or Dockerfiles                        | `.planning/PROJECT.md` Key Decisions, ADR-0008                                           | kept                                    |
| 481     | pnpm from `packageManager`, catalog via `:platform`       | `.planning/PROJECT.md` Key Decisions                                                     | kept                                    |
| 482     | No MapStruct, no kapt                                     | `.planning/REQUIREMENTS.md` Out of Scope                                                 | kept, intro now names requirements      |
| 483     | release-please; branch per phase, squash                  | `.planning/PROJECT.md` Key Decisions                                                     | kept                                    |
| 487     | Build Rules opening                                       | here                                                                                     | kept                                    |
| 489-490 | Test fixtures                                             | ADR-0010, amendment of 2026-12-05                                                        | reduced to one sentence                 |
| 491-494 | Shell tests start scripts with `env -i`                   | here; `docs/tooling.md:374` cites it                                                     | kept                                    |
| 498-499 | Every change goes through a pull request                  | GH-06 in `.planning/REQUIREMENTS.md`                                                     | citation added                          |
| 501-503 | Branch names                                              | here; `scripts/governance/check-pr.sh` enforces it                                       | kept                                    |
| 504-505 | No force-push                                             | here (GH-06 covers `main` only)                                                          | kept                                    |
| 506-512 | Finish the job yourself                                   | here; `orchestrate-gsd` lines 161 and 174 cite the cleanup                               | kept                                    |
| 513-514 | Plain git commands in a worktree                          | here                                                                                     | kept                                    |
| 515-516 | No `git stash`                                            | here                                                                                     | kept                                    |
| 517-520 | GSD executors run isolated                                | here; ADR-0004 line 377 cites it                                                         | kept                                    |
| 521-526 | Governed paths ask in the main checkout and at merge      | ADR-0015 (the hooks); here (the agent instructions)                                      | hook mechanics left to ADR-0015         |
| 530-531 | Working Rules opening (the frequency rule)                | `reconcile-knowledge` skill, named owner of the routing by ADR-0032                      | reduced, cites ADR-0032                 |
| 533-534 | Shipping                                                  | here; `orchestrate-gsd` lines 155 and 165 cite it                                        | kept                                    |
| 535-538 | No half measures                                          | here; `orchestrate-gsd` line 74 cites it                                                 | kept                                    |
| 539-541 | Simplest first                                            | here                                                                                     | kept                                    |
| 542-544 | Acceptance criteria                                       | here                                                                                     | kept                                    |
| 545-546 | Verify after every fix round                              | here; the checks are the `verify-touched-modules` skill's                                | kept                                    |
| 547-548 | Lint before every push                                    | ADR-0036 (a developer runs the script before a push)                                     | citation added                          |
| 549-551 | Captured output                                           | here                                                                                     | kept                                    |
| 552-557 | Generated sections                                        | ADR-0028 (title, Context, sub-decision on the profile)                                   | section list and reason left to ADR-0028 |
| 558-559 | Coupling and cohesion                                     | ADR-0029                                                                                 | kept (already a pointer)                |

### Citations of the hand-written part in other artifacts

`git grep` over the repository (without `.planning/quick`, `.planning/phases` and `.planning/quick-batches`) found
these hits; each heading or bullet title they name occurs exactly once in `.claude/CLAUDE.md` (`grep -c -F` printed 1
for `## Build Rules`, `## Working Rules`, `## Decision Precedence`, `## Agent Git Workflow`, `**Generated sections.**`,
`**Governed paths ask`, `**No deviation from GSD.**` and `**No half measures.**`):

- `.claude/skills/orchestrate-gsd/SKILL.md` lines 14 ("No deviation from GSD"), 74 ("No half measures"), 155 and 165
  ("Working Rules"), 161 and 174 ("Agent Git Workflow").
- `.claude/skills/reconcile-knowledge/SKILL.md` lines 68 (`## Working Rules`) and 95 ("Working Rules").
- `docs/adr/0004-gsd-configuration.md:377` ("Agent Git Workflow").
- `docs/adr/0028-generated-claude-md-sections.md` lines 15-16 (Decision Precedence, Build Rules, Working Rules), 48, 63,
  78 and 123 ("Generated sections.").
- `docs/tooling.md:374` ("Build Rules": the shell-test rule, whose bullet is unchanged).
- `scripts/governance/deny-claude-md-managed-edit.sh:312` ("for example in Working Rules") and its test, line 58.
- `docs/upstream/0034-gsd-claude-md-section-fingerprint.md:48-49`, `.planning/RETROSPECTIVE.md:74` and `:138`.
- Historical records (completed todos, `.planning/STATE.md`, `.planning/debug/resolved/`) name the headings and quote
  the old sentences; they are records of what was true then and are not edited.

No hit cites a sentence this plan removed. The hit at `docs/tooling.md:374` is new since the plan was written (wave 1)
and cites a rule that stayed.

### Copies left for other owners

- `.planning/codebase/CONVENTIONS.md:396-398` and `.planning/codebase/ARCHITECTURE.md:261` (test fixtures), and the
  generated Architecture section of `.claude/CLAUDE.md` whose source is ARCHITECTURE.md: the codebase-map todo
  `.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md`, which now names the ARCHITECTURE.md copy.
- `docs/tooling.md` (shell tests, Working Rules citations): sibling 261216-nee, already merged in wave 1.
- `.claude/skills/reconcile-knowledge/SKILL.md:21` and lines 68-71: sibling 261216-neg.
- `.claude/skills/verify-touched-modules/SKILL.md:78` (lint before a push, uncited). No pending todo covers it. Flag for
  the orchestrator.

## ADR-0029 review question

1. One purpose and one reason to change. Yes. The hand-written part holds the short rules that every session of an
   agent in this repository needs, each with its owner, and it changes when such a rule changes.
2. Each rule written once. Yes. Every rule is written only here or is the short form plus a citation of its owner. The
   copies that other artifacts still hold are listed above with their owners.
3. Direction of links. Yes. Every link out (ADR-0010, ADR-0028, ADR-0029, ADR-0032, `.planning/PROJECT.md`,
   `.planning/REQUIREMENTS.md`, the `verify-touched-modules` skill) points to the owner of something the part uses. None
   points back, and the `link-cycles` step reports "119 dependencies from 205 links between 78 artifacts, no cycle".

## Writing check

Applied the check of the `writing-for-readers` skill to the changed sentences of `.claude/CLAUDE.md` and the three
appended notes.

- Read as an agent at the start of a session: each reduced rule still says what to do (the fixtures sentence names the
  rule and the check; the governed-paths bullet keeps every instruction word for word) and names where the full rule
  lives. Answer: yes.
- Read as a contributor who opens a todo: each Outcome note says which quick task did what, which rules moved to which
  owner, and what stays open (the codebase map). Answer: yes.
- The Working Rules opening says what the section is for before it points to the owner of the routing. Answer: yes.

The author alone confirms that the text is clear.

## Notes for the orchestrator

- No file of this plan is governed (`governance/governed-paths.txt` lists `.claude/settings.json` and
  `.planning/config.json`).
- Sibling 261216-neg may regenerate the Project Skills table of `.claude/CLAUDE.md` in a separate hunk, so the
  `claude-md` step must pass on the merged tree.
- Flag: `.claude/skills/verify-touched-modules/SKILL.md:78` states the lint-before-push rule without citing ADR-0036,
  and no pending todo covers it.
- No Kotlin, Gradle, ADR or module file changed, so no module check, architecture suite, `checkAdrs` or Qodana run.
- SUMMARY.md, PLAN.md and STATE.md are left uncommitted for the orchestrator.

## Verification

Gates ran in the worktree on base `0892e130` (the plan's gates diff against this base). `NEI_T1`, `NEI_T2`, `NEI_TC`,
`NEI_T10` and `NEI_TM` are the planned old-to-new pairs of the plan.

- Task 1 on its edit: `nei_guard .claude/CLAUDE.md ... "$NEI_T1"`, `nei_width`, `nei_links` and
  `mise x -- scripts/lint.sh claude-md link-cycles typos latin-script eol`: guard, width, links OK; claude-md, link-cycles,
  typos, latin-script passed; `eol` skipped on the dirty tree (it passed in the full lint run). Committed as `d48b64e9`.
- Task 2 on its edit: the same guard over `"$NEI_T1"$'\n'"$NEI_T2"`, `nei_width`, `nei_links` and
  `mise x -- scripts/lint.sh claude-md link-cycles typos latin-script`: all passed. Committed as `9fd5437b`.
- Task 1 and 2 changed-citation check: `git grep -n -e 'Build Rule' -e 'Working Rule' -e 'Decision Precedence' -e 'Agent Git Workflow' -e 'Generated sections' -e 'Governed paths ask' -e 'No deviation from GSD' -e 'No half measures' -- ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches'`
  and `grep -c -F` per title: every title occurs once. `grep -n 'Test fixtures hold only test helpers' .planning/codebase/ARCHITECTURE.md`
  printed 261 and `grep -n 'Java Test Fixtures hold only test helpers' .planning/codebase/CONVENTIONS.md` printed 396.
- Task 3 on commit `b0515765`: guards `nei_guard` over `.claude/CLAUDE.md` (T1+T2), both completed todos (`NEI_TC`,
  `NEI_T10`) and the codebase-map todo (`NEI_TM`), `nei_width` over all six files, `nei_links`, both pending copies
  absent, and the scope check (`git diff --name-only 0892e130` and untracked files all inside `files_modified`): all OK.
- `mise x -- ./gradlew spotlessCheck --console=plain` on `b0515765`: `BUILD SUCCESSFUL`.
- `mise x -- scripts/lint.sh` on `b0515765` (clean tree apart from this SUMMARY, written after the run): "14 steps, 14
  passed, 0 failed, 0 skipped", including `claude-md` ("7 sections equal what generate-claude-md writes"),
  `link-cycles` ("no cycle"), `eol` and `shell-tests` (70 passed).
- Commit count since the base: `git rev-list --count 0892e130..HEAD` printed 3.

## Self-Check: PASSED

- `.claude/CLAUDE.md`, both completed todos and the codebase-map todo exist.
- Commits `d48b64e9`, `9fd5437b` and `b0515765` are ancestors of HEAD.
