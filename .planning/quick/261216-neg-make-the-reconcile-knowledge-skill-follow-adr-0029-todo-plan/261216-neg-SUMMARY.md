---
phase: quick-261216-neg
plan: 01
subsystem: tooling
tags: [adr-0029, project-skill, reconcile-knowledge, ownership]

requires: []
provides:
  - "reconcile-knowledge skill as the one owner of the reconciliation procedure, its routing and the frequency rule"
  - "pointers to the current owners (ADR-0032, ADR-0028, ADR-0003, ADR-0015, Working Rules) for every rule the skill restated"
affects: [261216-nee, 261216-nei, orchestrate-gsd]

actuals:
  tasks: 3
  commits: 2

plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
plan_head_after: 24562a3c311b48d2ef5917e1fc1b52c979e9a155
commits: 2

tech-stack:
  added: []
  patterns: ["one owner per rule, pointers by plain-text ADR ID (ADR-0029 rules 2 and 4)"]

key-files:
  created: []
  modified:
    - .claude/skills/reconcile-knowledge/SKILL.md
    - .planning/todos/completed/2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md

key-decisions:
  - "The skill keeps route b with the frequency rule word for word; ADR-0032 and ADR-0043 cite it as the owner"
  - "The sentence on language and style of repository text goes without a pointer; its owners reach every session"

requirements-completed: []

duration: 20min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-neg Plan 01: Make the reconcile-knowledge skill follow ADR-0029 Summary

**The reconcile-knowledge skill now owns its procedure, routing and frequency rule alone, cites ADR-0032 for the decision, and points to the owner of every other rule it used to restate.**

## Performance

- **Duration:** about 20 min
- **Completed:** 2026-12-16T10:31:01Z
- **Tasks:** 3
- **Files modified:** 2 (the skill, and the todo moved to `completed/` with an Outcome note)

## Accomplishments

- The decision citation is ADR-0032 and the procedure pointer to `docs/tooling.md` is gone.
- Restated rules of other owners became pointers; the section Graduation is gone, so Log format and Report are steps 10 and 11.
- The todo is closed in `.planning/todos/completed/` with an Outcome note.
- The front matter, the headings of steps 1 to 9 (`orchestrate-gsd` cites step 9 "After the merge"), route b and the skill's own rules are unchanged.

## Task Commits

1. **Task 1: Make the skill cite the owners of every rule it does not own** - `7219a6da` (docs)
2. **Task 2: Review question and citation inventory** - no commit (no finding caused by Task 1; see below)
3. **Task 3: Close the todo with an Outcome note** - `24562a3c` (docs; rename R061 plus the note)

## Changed passages of the skill (lines of HEAD 650839f6)

| Lines | Old content | New text | Owner cited or reason |
|---|---|---|---|
| 10-11 | Decision in ADR-0004, procedure "described in `docs/tooling.md`" | "The decision is recorded in ADR-0032." | ADR-0032; the tooling pointer is a mention that ADR-0029 drops |
| 19 | `features.global_learnings` stays off (ADR-0004) | merged into "ADR-0032 decides what this step leaves to GSD: the GSD configuration and graduation." | ADR-0032, section "What runs, and when" |
| 20 | Repository text is English, plain sentences, no personal fact | "Repository text carries no personal fact about the author." | Language and style went without a pointer: the Language constraint of `.planning/PROJECT.md` (generated Project section) and the `writing-for-readers` skill reach every session. The personal-fact rule is the skill's own (route e, step 6) |
| 21 | Never edit inside the `<!-- GSD:... -->` blocks of `.claude/CLAUDE.md` | "Edit `.claude/CLAUDE.md` only as ADR-0028 allows." | ADR-0028 |
| 25-26 | Install is per clone and per worktree; a fresh checkout silently misses the call | "Check that this checkout delivers the call of this skill. ADR-0032 says why a checkout can miss it." | ADR-0032, "How a checkout installs it" |
| 35 (last sentence) | The doctor step `gsd-capabilities` reports the same | removed | Doctor control is owned by ADR-0032 Confirmation; asks nothing of the agent |
| 95-96 | A governed path asks first, the PR needs `governance-approved` | "A governed path follows ADR-0003 and ADR-0015." | ADR-0015 hooks, ADR-0003 governance gate |
| 97-99 | List of what "Adding a project skill" holds, "do not work from a copy" | "A new project skill follows the paragraph "Adding a project skill" of `docs/tooling.md` in full." | `docs/tooling.md`, used, not copied |
| 100 | Names the verification checks and the lint command | "Before the push, verify and lint as the section "Working Rules" of `.claude/CLAUDE.md` asks." | Working Rules of `.claude/CLAUDE.md` |
| 101 | "Append a log section (step 11)." | "(step 10)" | Follows the renumbering |
| 106-107 | Never before the merge: knowledge leaves memory only once `main` holds it | "Never do it before the merge (ADR-0032)." | ADR-0032 (timing of the memory edits) |
| 109-112 | Section 10 Graduation | removed; Log format and Report renumbered 10 and 11 | ADR-0032 owns graduation; the Rules bullet points to it |

## ADR-0029 review question

1. Does the skill belong in this place and change when its subject changes? Yes: it moves project knowledge out of
   Claude Code memory into its owners before a phase ships, with the author's approval, and changes when that procedure
   changes.
2. Does every rule have one owner? Yes for what the skill states. No, predating this task, for copies of the skill in
   other artifacts (listed below with the owner of each change). No sentence of the skill still restates another
   owner, and no new sentence copies one.
3. Are the links uses and the direction right? Yes. The remaining links are uses: `docs/tooling.md` (install and update
   commands in step 1.4, route a, the paragraph "Adding a project skill" in step 8.2), `.claude/CLAUDE.md` (route b, the
   Working Rules in step 8.3, the Rules pointer), the log `.planning/knowledge-reconciliation.md` (a record) and
   installed GSD files (out of scope). The link to the verification skill went with the old step 8.3. `link-cycles`
   reports no cycle.

Writing check of the added sentences (`writing-for-readers`, read as a contributor who uses GSD but has not seen
ADR-0032): no finding; each sentence names its owner and says what to do. The author alone confirms clarity.

## Citation inventory (git grep at the final commit)

- **Uses of the skill that stay valid:** `.claude/skills/orchestrate-gsd/SKILL.md:157-160` (step 9 "After the merge",
  number and heading kept), `docs/adr/0032-...md:14` and `:41-44`, `docs/adr/0043-...md:60-65` (both name the skill as
  owner of the procedure and routing), `.claude/CLAUDE.md:440` (generated from the unchanged description, `claude-md`
  lint step passes).
- **Tracking lists owned by ADR-0043:** `.gitignore:23,31-33`, `scripts/doctor.sh:935-952`, `.planning/REQUIREMENTS.md:213`.
- **Copies of the skill's procedure or frequency rule, with the owner of the change:** `docs/tooling.md:777-821` (lead,
  "The procedure in brief", frequency rule at `:812`, "What it does not do") and its old decision citation of ADR-0004
  at `docs/tooling.md:782`: sibling item 261216-nee. The lead of `## Working Rules` in `.claude/CLAUDE.md` (line 535):
  sibling item 261216-nei.
- **Flagged for the orchestrator, no pending todo covers them:**
  - `governance/gsd-capabilities/reconcile-knowledge/capability.json:27` (governed): the inline fragment summarises the
    skill's steps.
  - `.planning/knowledge-reconciliation.md:3-6`: the lead restates the baseline and the naming rule of the section Log
    format.
  - `scripts/doctor.sh:514` (governed): the comment still cites ADR-0004 for the capability (flagged earlier by quick
    task 261216-anp).
- **Records, no change:** dated findings in pending todos (`2026-12-14-make-docs-tooling-md-follow-adr-0029.md:22-23,60`,
  `2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md:16`,
  `2026-12-12-check-that-every-project-skill-is-assigned-to-agents-or-kept.md:26`) and `.planning/STATE.md`.
- `git grep -n -E 'step 1[0-2]' -- .claude docs governance` finds no artifact that cites steps 10 to 12 of the skill
  (the two `docs/upstream/0027` hits are steps of `gsd-tools`).

## Decisions Made

None beyond the planning decisions of the plan.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Path gate of Task 2 and Task 3 measured from the wrong base**
- **Found during:** Task 2
- **Issue:** The gates compute the changed paths against `650839f6`, but the dispatch commit `5a0fe3ac` sits after the
  commit `de072194`, which added the pending todo `2026-12-16-reconcile-the-unattributed-changes-approval-of-the-live-ruleset.md`.
  Measured from `650839f6` the gate sees a file outside the skill and fails although this item did not touch it.
- **Fix:** Ran the same gate with the diff base `5a0fe3ac` (the dispatch commit). Only the skill (Task 2) and the
  skill plus the moved todo (Task 3) differ from it.
- **Files modified:** none
- **Commit:** none

**Total deviations:** 1 (Rule 3, gate base only). **Impact:** none on the changed files.

## Issues Encountered

None.

## Known Stubs

None.

## Notes for the orchestrator

After the merge of the batch: `docs/tooling.md` must keep the section "Knowledge reconciliation" with the install and
update commands and the paragraph "Adding a project skill"; `.claude/CLAUDE.md` must keep the section "Working Rules";
`docs/tooling.md` must not link back to this skill by a code span of its name or path. Run `link-cycles` on the merged
tree. The pending todo `2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md` is still listed in
`.planning/STATE.md` line 160; the orchestrator updates the todo list.

## Verification

- `P=.claude/skills/reconcile-knowledge/SKILL.md ... (Task 1 gate, 12 absent and 14 present literals, headings, front matter) && npx --yes prettier@3.10.2 --check && mise x -- scripts/lint.sh link-cycles claude-md typos vale latin-script editorconfig eol` - passed; `eol` skipped on the dirty tree, run in the full lint below; on the working tree, then committed as `7219a6da`.
- Task 2 gate (own-rule literals, front matter, only the skill changed against `5a0fe3ac`) and `mise x -- scripts/lint.sh link-cycles claude-md typos vale latin-script` - passed (link-cycles: 116 dependencies from 192 links between 72 artifacts, no cycle; claude-md: 7 sections equal) on `7219a6da`.
- `npx --yes prettier@3.10.2 --check` of the skill and the completed todo - passed on `24562a3c`.
- `mise x -- scripts/lint.sh` - 14 steps, 14 passed, 0 failed, 0 skipped (including `eol`, `claude-md`, `link-cycles`, `shell-tests`), on `24562a3c`.
- `mise x -- ./gradlew spotlessCheck --console=plain` - BUILD SUCCESSFUL, on `24562a3c`.
- Not run, as the plan states: Qodana, architecture suites, `checkAdrs`, `checkGsdConfigPolicy` (no Kotlin, Gradle, `docs/adr/` or `.planning/config.json` change).
