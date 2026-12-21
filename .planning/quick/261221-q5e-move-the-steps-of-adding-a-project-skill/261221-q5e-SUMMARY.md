---
phase: quick-261221-q5e
plan: 01
subsystem: tooling
tags: [project-skills, adr-0043, adr-0029, claude-md, gitignore]

requires:
  - phase: quick-261221-ccr
    provides: .gitignore as the one list of the tracked project skills, checked by the claude-tracking step
  - phase: quick-261221-nx7
    provides: the claude-md-citations rule, so the new skill cites no rule of .claude/CLAUDE.md
provides:
  - the add-project-skill skill, the one owner of the steps of adding a project skill
  - reconcile-knowledge with one purpose
  - ADR-0043 stating the admission terms once
affects: [C6 assignment check, reconcile-knowledge, select-agent-skills]

actuals:
  tokens: 8870
  tasks: 3
  commits: 3
plan_head_before: 160cc608ad1afaccac668181ce257e57060e20d7
plan_head_after: 2f2f24ca6925d631c296443456854e869c70633e
commits: 3

tech-stack:
  added: []
  patterns:
    - "a project skill is added through the steps of add-project-skill, itself included"

key-files:
  created:
    - .claude/skills/add-project-skill/SKILL.md
    - .planning/todos/completed/2026-12-20-move-the-steps-of-adding-a-project-skill-into-add-project-sk.md
  modified:
    - .gitignore
    - .claude/CLAUDE.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .claude/skills/reconcile-knowledge/SKILL.md
    - .claude/skills/select-agent-skills/SKILL.md
    - docs/tooling.md
    - docs/agent-skills-survey.md
    - .planning/todos/pending/2026-12-12-check-that-every-project-skill-is-assigned-to-agents-or-kept.md

key-decisions:
  - "add-project-skill is kept for the main session and is in no agent_skills list; the reason is recorded in the C6 todo"
  - "The six steps moved as they were, reworded in three places only; no assignment step yet (C6 adds it)"
  - "The skill names no other skill in a code span, so link-cycles sees no new ring"

requirements-completed: [AIDEV-02, AIDEV-03]

duration: 40min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-q5e Plan 01: Move the steps of adding a project skill Summary

**The steps of adding a project skill now live in their own skill, add-project-skill, which was added through those steps, and reconcile-knowledge is left with the reconciliation alone.**

## Performance

- **Duration:** about 40 min
- **Started:** 2026-12-21T11:35:00Z (approximate; the start time was not captured)
- **Completed:** 2026-12-21T12:15:28Z
- **Tasks:** 3
- **Files modified:** 11 (10 of the plan plus the new skill directory)

## Accomplishments

- `add-project-skill` holds the six steps with a one-line description that says when to use it. It quotes no name of a
  rule of `.claude/CLAUDE.md` and links to no other skill.
- The skill was added through its own steps: a three-line `.gitignore` exception that tracks only its `SKILL.md`, an
  ADR-0043 entry and dated note, and a regenerated `.claude/CLAUDE.md` with exactly one new row.
- `reconcile-knowledge` dropped the second purpose from its description, its opening and its last section. Route c and
  step 8 point to the new skill, and its regenerated row names the reconciliation alone.
- ADR-0043 states the admission terms once; the paragraph of The rule that only named the citing requirements is gone.
- `select-agent-skills`, `docs/tooling.md` and the survey row point to the new skill instead of restating the steps.
- The todo is closed with an Outcome.

## Task Commits

1. **Task 1: add-project-skill, its .gitignore exception, ADR-0043 admission and regenerated CLAUDE.md** - `01051e0c` (docs)
2. **Task 2: reconcile-knowledge one purpose and the citers pointing to add-project-skill** - `33a82674` (docs)
3. **Task 3: close the todo and record the main-session reason in the assignment todo** - `2f2f24ca` (docs)

**Plan metadata:** committed by the orchestrator.

## Files Created/Modified

- `.claude/skills/add-project-skill/SKILL.md` - the six steps of adding a project skill
- `.gitignore` - the three-line exception of the new skill
- `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md` - admission, entry, dated note, one paragraph dropped
- `.claude/CLAUDE.md` - regenerated twice (one row added, then one row changed)
- `.claude/skills/reconcile-knowledge/SKILL.md` - one purpose, route c and step 8 point to the new skill
- `.claude/skills/select-agent-skills/SKILL.md` - two pointers to the new skill
- `docs/tooling.md` - one plain-words start line that names the skill
- `docs/agent-skills-survey.md` - the survey row records the creation by this task
- `.planning/todos/completed/2026-12-20-move-the-steps-of-adding-a-project-skill-into-add-project-sk.md` - closed todo with Outcome
- `.planning/todos/pending/2026-12-12-check-that-every-project-skill-is-assigned-to-agents-or-kept.md` - dated note with the main-session reason
- `.planning/todos/pending/2026-12-20-move-the-steps-of-adding-a-project-skill-into-add-project-sk.md` - deleted (moved)

## Decisions Made

- Kept for the main session, not in `agent_skills`: the procedure starts with the author's admission decision taken in
  the main session and is rare, so a mapped skill would cost context in every spawn of its agent (ADR-0004).
  `.planning/config.json`, `governance/` and `.claude/settings.json` are unchanged, so no governed path changed and the
  pull request needs no `governance-approved` label.
- The six steps moved with three rewordings (step 1 no longer names step 7 of another skill, step 4 attributes the one
  list of the tracked skills to ADR-0043, the intro drops route c). No assignment step yet; C6 adds it.

## Deviations from Plan

None - plan executed exactly as written.

One execution note, not a deviation: the edit tool refused a partial edit of the front matter of
`.claude/skills/reconcile-knowledge/SKILL.md`, so the description was replaced with the whole front matter copied
exactly. The result is the planned text.

## Plan checker advisories

1. The Task 1 verify greps the wording `adds a project skill`; the description keeps it ("whenever a task adds a
   project skill"), so the grep stayed unchanged and passed.
2. The mention of `.claude/CLAUDE.md` in the new skill (the file it regenerates) passes `link-cycles` (148 dependencies,
   no cycle) and `claude-md-citations` (no citation, 22 names, 24 files).

## Owner of each rule the change touches

| Rule | Owner |
|---|---|
| Where a project skill lives and on what terms the author admits one | ADR-0043, The rule |
| The steps of adding a project skill | the `add-project-skill` skill |
| The reconciliation and its routing, route c included | the `reconcile-knowledge` skill (ADR-0032) |
| Which GSD agent loads which skill | `agent_skills` in `.planning/config.json`, ADR-0004 and its policy |
| The re-selection of the agent skill set | the `select-agent-skills` skill |
| The tracked `.claude/` files | `.gitignore` exceptions (ADR-0014, ADR-0043), checked by `claude-tracking` |
| The generated sections of `.claude/CLAUDE.md` | their sources, written by `generate-claude-md` (ADR-0028) |
| Link direction and the citation rule for skills | ADR-0029 |
| Placement of a procedure for agents and of a start line for people | ADR-0048 |

## ADR-0029 review (four questions, whole artifacts)

Answers are yes for Q1 (one purpose, one reason to change), Q2 (every rule only here), Q3 (links point to owners, none
back) and Q4 (the name states the purpose) unless stated.

| Artifact | Q1 | Q2 | Q3 | Q4 | Note |
|---|---|---|---|---|---|
| `add-project-skill` | yes | yes | yes | yes | Cites ADR-0043, ADR-0029, UP-0023 and UP-0024 as owners and names no skill in a link form |
| `reconcile-knowledge` | yes | yes | yes | yes | The second purpose is gone; it points to `add-project-skill` (user to owner) |
| `select-agent-skills` | yes | yes | yes | yes | Points to `add-project-skill` instead of the reconciliation steps |
| ADR-0043 | yes | yes | yes | yes | Admission terms stated once in The rule |
| `.gitignore` tracked-skills list | yes | yes | yes | n/a | The one list, checked by `claude-tracking` |
| Generated rows of `.claude/CLAUDE.md` | yes | yes | yes | yes | One purpose per row; written by the generator |
| `docs/tooling.md` | no | yes | yes | yes | Q1 is a pre-existing "no" (tool reference and how-tos in one file); covered by the pending todo "Trim docs/tooling.md to tool reference and person how-tos" |
| `docs/agent-skills-survey.md` | yes | yes | yes | yes | A record page; the T7 section keeps its history by ADR-0029 rule 4 |
| Both todos | yes | yes | yes | yes | The assignment todo gained a dated note and nothing else |

No "no" is introduced by this change.

## Detector outcomes of the plan

- API coverage gate: negative (`{"detected":false,"signals":[]}`), no coverage matrix.
- Assumption delta: skipped (`phase_unresolved`, a quick task has no ROADMAP section); read by hand, nothing singular
  became plural.
- Schema push gate: no schema-relevant file in scope.
- Threat model: no high threat; T-261221-q5e-01 to -05 mitigated by the marker greps, the three-line exception, one
  plain regeneration per task, the unchanged configuration and the lint steps.

## Verification

- `mise x -- scripts/lint.sh claude-tracking claude-md claude-md-citations link-cycles typos latin-script editorconfig`
  (Task 1): 7 of 7 steps passed. Commit `01051e0c`.
- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  (Task 1): BUILD SUCCESSFUL.
- Task 1 grep block (name line, description wording, step markers, one row, paragraph gone, three or more mentions in
  ADR-0043, `261221-q5e`, `.gitignore` exception): passed.
- `git ls-files .claude/skills/add-project-skill` printed exactly `.claude/skills/add-project-skill/SKILL.md`;
  `git check-ignore -q .claude/skills/add-project-skill/SKILL.md` exited 1;
  `git check-ignore -q .claude/skills/add-project-skill/notes.md` exited 0;
  `git show --numstat --format= HEAD -- .claude/CLAUDE.md` printed `1 0` (after commit `01051e0c`).
- `mise x -- scripts/lint.sh claude-tracking claude-md claude-md-citations link-cycles typos vale latin-script editorconfig`
  (Task 2): 8 of 8 steps passed.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` (Task 2): BUILD SUCCESSFUL.
- Task 2 grep block (moved phrase gone from `reconcile-knowledge`, two code spans each in it and in
  `select-agent-skills`, old start line and stale survey cell gone, one-purpose row present): passed.
  `git show --numstat --format= HEAD -- .claude/CLAUDE.md` printed `1 1` (after commit `33a82674`).
- `git grep -n -i -E "adding a project skill|adds a project skill|add a project skill"` outside `.planning/` and
  `docs/adr/`: every hit is the new skill, its generated row, the plain start line of `docs/tooling.md` or the T7
  record of the survey page.
- `mise x -- scripts/lint.sh` (full, Task 3): 16 steps, 16 passed, 0 failed.
- `bash scripts/test-doctor.sh`: 435 passed, 0 failed.
- `mise x -- ./gradlew spotlessCheck checkGsdConfigPolicy checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  (Task 3): BUILD SUCCESSFUL.
- `git diff --stat origin/main -- .planning/config.json governance/ .claude/settings.json`: empty.
  `git status --porcelain`: empty.
  `git diff --name-status origin/main...HEAD`: lists exactly the files of `files_modified` and `files_deleted`, plus
  the plan of this quick task (the summary is added by the orchestrator). Commit `2f2f24ca`.
- No Kotlin or Gradle file changed, so no module check and no Qodana run was due (verify-before-commit).

## Issues Encountered

None.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- FOUND: `.claude/skills/add-project-skill/SKILL.md`
- FOUND: `.planning/todos/completed/2026-12-20-move-the-steps-of-adding-a-project-skill-into-add-project-sk.md`
- FOUND commits: `01051e0c`, `33a82674`, `2f2f24ca` (ancestors of HEAD)
