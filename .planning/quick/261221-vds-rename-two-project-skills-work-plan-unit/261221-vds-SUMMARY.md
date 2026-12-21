---
phase: quick-261221-vds
plan: 01
subsystem: tooling
tags: [project-skills, rename, adr-0029, adr-0043, agent_skills]
requires: []
provides:
  - "write-codebase-map skill (renamed from codebase-map-citations), loaded by gsd-codebase-mapper"
  - "handle-outside-pull-request skill (renamed from complete-hand-made-pull-request), listed in governance/unmapped-skills.txt"
affects: [orchestrate-gsd split todo, map version-number todo, skill survey]
actuals:
  tokens: 9800
  tasks: 3
  commits: 3
plan_head_before: 667a153abce6a0d0559907db2c6742b41878b191
plan_head_after: e892698d00356b7373be4c0e807cd764bc17c520
tech-stack:
  added: []
  patterns: ["one commit per rename carries the move and everything that loads the skill"]
key-files:
  created: []
  modified:
    - .claude/skills/write-codebase-map/SKILL.md
    - .claude/skills/handle-outside-pull-request/SKILL.md
    - .gitignore
    - .planning/config.json
    - governance/gsd-config-policy.json
    - governance/unmapped-skills.txt
    - .claude/CLAUDE.md
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - docs/agent-skills-survey.md
key-decisions:
  - "Both renames follow planning decisions 1 to 12 of the plan; no decision was changed during execution"
requirements-completed: [AIDEV-02, AIDEV-03]
duration: 45min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-vds Plan 01: Rename two project skills Summary

**`codebase-map-citations` is now `write-codebase-map` and `complete-hand-made-pull-request` is now
`handle-outside-pull-request`, moved with `git mv`, loaded or listed under the new names, with every live citation
repointed and the old names left only in four record classes that one command checks.**

## Performance

- **Duration:** about 45 min, of which the full lint run took 6 min
- **Completed:** 2026-12-21
- **Tasks:** 3 of 3
- **Files modified:** 14 outside the quick-task directory (two skill renames, two todo moves)

## Accomplishments

- The codebase map skill lives at `.claude/skills/write-codebase-map/SKILL.md` with `name: write-codebase-map` and the
  heading `# Write the codebase map`. The `.gitignore` exception, `agent_skills` of `gsd-codebase-mapper` and its policy
  name the new directory, and the `agent-skills` verb prints the new `SKILL.md` with no WARNING line (threat
  T-261221-vds-01).
- The outside pull request skill lives at `.claude/skills/handle-outside-pull-request/SKILL.md` with the new `name`
  line, its heading unchanged. Its `.gitignore` exception and its entry in `governance/unmapped-skills.txt` name the
  new skill, the entry in its alphabetical place under its unchanged reason.
- ADR-0043 names both skills outside its dated notes and carries one dated note per rename; ADR-0004 names the mapper
  skill and carries one dated note. The two survey rows read `<new> (renamed from <old>)`, and the two live pending
  todos cite the new names.
- The Project Skills table of `.claude/CLAUDE.md` came from two plain `generate-claude-md` runs, numstat `2 2` against
  the fork point.
- Both rename todos are in `.planning/todos/completed/` with an Outcome. `.planning/STATE.md` is unchanged.

## Task Commits

1. **Task 1: rename codebase-map-citations to write-codebase-map** - `20f2af57` (docs)
2. **Task 2: rename complete-hand-made-pull-request to handle-outside-pull-request** - `42be16ad` (docs)
3. **Task 3: close the two skill rename todos** - `e892698d` (docs)

The SUMMARY, PLAN and STATE.md are not committed here, as the task constraints say.

## Files Created/Modified

- `.claude/skills/write-codebase-map/SKILL.md` (R098) and `.claude/skills/handle-outside-pull-request/SKILL.md` (R099) -
  the renamed skills; only the `name` line (and the map skill's heading) changed.
- `.gitignore`, `.planning/config.json`, `governance/gsd-config-policy.json`, `governance/unmapped-skills.txt` - the
  tracking, mapping and listing under the new names (the last three are governed paths).
- `docs/adr/0004-gsd-configuration.md`, `docs/adr/0043-...md`, `docs/agent-skills-survey.md` - live citations and notes.
- `.planning/todos/pending/...name-catalog-keys...md`, `...split-shipping-ci-triage...md` - live citations.
- `.claude/CLAUDE.md` - regenerated Project Skills table.
- `.planning/todos/completed/...rename-the-codebase-map-citations...md` and `...rename-the-complete-hand-made...md` -
  the closed todos with an Outcome (moved from `pending/`).

## Decisions Made

None - followed plan as specified.

## Deviations from Plan

None - plan executed exactly as written. Two details that are not deviations:

- The survey rows at lines 64 and 76 carried the form `<old>, renamed <new> by C7` at the fork point, not a bare old
  name; the planned `<new> (renamed from <old>)` form replaced them as step 6 of Task 1 and step 5 of Task 2 say.
- ADR-0004 line numbers in the plan were one off for the mapper row (197, not 196); the edit used the text, not the
  line number.
- The `todo complete` verb added `completed: 2026-12-21` and `status: completed` to the two todos' front matter, like
  the completed todo of quick task 261221-f3l.

## Issues Encountered

None. The architecture suites reported `FROM-CACHE`, which means Gradle found identical inputs in its build cache: the
suites do not declare the changed files as inputs, so the cache hit is a valid result and not a skipped check.

## Record classification of the remaining hits

`git grep -n -i -E 'codebase[ _-]map[ _-]citations|complete[ _-]hand[ _-]made[ _-]pull[ _-]request'` reports 264
lines. The record rule of planning decision 1 over the whole tree (`rg -l`, 51 files hold an old name, expect at least
40) reports no unclassified hit.

- **R1, history paths: 47 files.** `.planning/quick/` (plans, summaries, research and verification files of earlier
  quick tasks and this one), `.planning/quick-batches/261217-kex/BATCH.json` and `261219-gtj/BATCH.json`,
  `.planning/notes/2026-12-20-adr-0029-audit-decisions.md` and `...full-work-plan-to-phase-4.md`, and seven completed
  todos (the two rename todos closed here and five earlier ones).
- **R2, dated lines in live files: 7 lines.**
  - `docs/adr/0004-gsd-configuration.md:563` (note of 2026-12-18) and `:598` (the note of this task).
  - `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:160`, `:166`, `:168` (notes of
    2026-12-18 and 2026-12-19) and `:196`, `:200` (the two notes of this task).
  - `.planning/STATE.md:551` (the Quick Tasks Completed row of 261217-key).
- **R3, the two Pending Todos bullets of STATE.md: lines 228 and 229.** Left for the orchestrator, see below.
- **R4, the renamed-from cells of the survey page: `docs/agent-skills-survey.md:64` and `:76`.**

## Review questions of ADR-0029 per touched artifact

Each answer is about the artifact as a whole. A "no" names its covering todo, or gives its evidence for the
orchestrator when no todo covers it and this change did not cause it.

| Artifact | Q1 purpose | Q2 owned rules | Q3 links | Q4 name |
| --- | --- | --- | --- | --- |
| `write-codebase-map/SKILL.md` | yes | yes | no, see below | yes (this change fixed it) |
| `handle-outside-pull-request/SKILL.md` | yes | yes | yes | yes (this change fixed it) |
| `.gitignore` skill exceptions | yes | yes | yes | yes |
| `.planning/config.json`, `governance/gsd-config-policy.json` | yes | yes (the policy is the pinned copy by design, ADR-0004) | yes | yes |
| `governance/unmapped-skills.txt` | yes | yes | yes | yes |
| `docs/adr/0043-...md` | yes | yes | yes | yes |
| `docs/adr/0004-gsd-configuration.md` | no, covered by the todo "Split ADR-0004 into agent wiring, gates and review tooling" | yes | yes | no, same todo |
| `docs/agent-skills-survey.md` | yes | yes | yes | yes |
| `.claude/CLAUDE.md` (generated) | yes | yes | yes | yes |

Finding for the orchestrator, not fixed and not filed (planning decision 10): **`write-codebase-map/SKILL.md`, Q3.**
Line 32 says "ADR-0035 and the spike-findings skill point to rules of the conventions document". That sentence names two
artifacts that depend on map lines, so it mentions users of the map and does not link to an owner of something the
skill uses. The change did not cause it (the line is unchanged), and no pending todo covers it: "Name catalog keys and
pin files instead of versions in map documents" covers version numbers only. It is a judgment call: the sentence is an
example of how to find lines that others rely on, so the author may accept it as a mention of an example.

Also noted, covered by an existing todo: `handle-outside-pull-request/SKILL.md` cites section titles of
`orchestrate-gsd` (lines 48, 61, 68, 72-73), which the todo "Split shipping, CI triage and outside changes out of
orchestrate-gsd" moves to new owners. The links point to today's owner, so Q3 is a "yes" now.

## Owners of the rules this change touches

- Which project skills exist and under which name: ADR-0043, section The admitted skills; what a skill covers: the
  `description` of its `SKILL.md` (unchanged).
- The list of tracked skill directories: the exceptions of `.gitignore`, checked by the `claude-tracking` step.
- Which GSD agents load which skill and the mapped-or-listed rule: ADR-0004, decision "GSD agents load skills through
  `agent_skills`"; the data in `.planning/config.json` (pinned by `governance/gsd-config-policy.json`) and
  `governance/unmapped-skills.txt`; the check, the `skill-mapping` step.
- The steps of adding or renaming a project skill: the `add-project-skill` skill; of a configuration change: the
  `orchestrate-gsd` skill.
- The generated sections of `.claude/CLAUDE.md`: ADR-0028, written only by `generate-claude-md`.
- The date and update note of an ADR: `docs/templates/adr.md`.
- The record class: ADR-0029, section "What the link check reads", narrowed by planning decision 1.

## Governed paths and label

The pull request touches the governed `.planning/config.json`, `governance/gsd-config-policy.json` and
`governance/unmapped-skills.txt` (all edited with the Edit tool only, no hook declined) and needs the author's
`governance-approved` label.

## Note for the orchestrator

The two Pending Todos bullets of `.planning/STATE.md` (lines 228 and 229, class R3) link the two rename todos that now
sit in `completed/`. They go when the orchestrator refreshes the section after the merge. STATE.md was not edited here.

## Verification

Commands run from the worktree root. Results are on the committed content of the commit named.

- `node $T agent-skills gsd-codebase-mapper --cwd "$PWD"` (T of the main checkout): prints
  `@.claude/skills/write-codebase-map/SKILL.md`, no WARNING line - `20f2af57` content.
- Task 1 gates, as a script of the plan's verify block (24 checks: name, heading, old directory gone, `.gitignore`,
  config and policy, Project Skills row, ADR-0004 and ADR-0043 names, notes and dates, survey row, pending todo): all ok
  - `20f2af57`.
- Task 2 gates, as a script of the plan's verify block (17 checks, including the literal entry order and the D-04
  reason line of `governance/unmapped-skills.txt`): all ok - `42be16ad`.
- `mise x -- scripts/lint.sh claude-tracking skill-mapping claude-md claude-md-citations link-cycles`: 5 of 5 passed,
  run after each of Tasks 1 and 2 (`20f2af57` and `42be16ad` content).
- `mise x -- ./gradlew spotlessCheck checkAdrs checkGsdConfigPolicy :architecture-rules:architectureTest
  :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL after each of Tasks 1 and 2 and again at `e892698d`.
- Record rule over the whole tree (`rg --hidden -l -i ... </dev/null` with the R1 exclusions and the awk classifier of
  R2 to R4): 51 files hold an old name, unclassified lines: none - `e892698d`.
- `mise x -- scripts/lint.sh`: 17 steps, 17 passed, 0 failed - `e892698d`.
- `mise x -- bash scripts/test-doctor.sh`: 435 passed, 0 failed - `e892698d`.
- `git diff --numstat origin/main...HEAD -- .claude/CLAUDE.md`: `2 2`; `git diff -M --name-status origin/main...HEAD`:
  two R lines for the skills, two R lines for the todos, no change to STATE.md or to a record file other than the two
  completed rename todos - `e892698d`.
- Qodana did not run: no Kotlin or Gradle file changed (planning decision 5).

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- Files found: `.claude/skills/write-codebase-map/SKILL.md`, `.claude/skills/handle-outside-pull-request/SKILL.md`, both
  completed todos; the old skill directories are absent.
- Commits found: `20f2af57`, `42be16ad`, `e892698d` (all ancestors of HEAD; `git rev-list --count` from the plan head is
  3).
