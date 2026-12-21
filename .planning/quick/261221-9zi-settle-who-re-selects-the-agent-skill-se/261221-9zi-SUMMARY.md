---
phase: quick-261221-9zi
plan: 01
subsystem: tooling
tags: [agent-skills, claude-code, adr-0043, adr-0048, trial-instrument]

requires:
  - phase: quick-261220-rqq
    provides: the survey page, the Review criteria 7 to 16 and the trial instrument that this task moves into a skill
provides:
  - the select-agent-skills project skill that owns the per-phase re-selection of the agent skill set
  - its admission in .gitignore, the claude-tracking allow-list, ADR-0043 and AIDEV-02
  - one citing line in orchestrate-gsd and a plain-words pointer on the survey page
  - the survey todo of 2026-12-10 closed
affects: [phase starts, orchestrate-gsd, agent skills survey]

actuals:
  tokens: 11100
  tasks: 3
  commits: 3

plan_head_before: 2a5f8a6efb85781b38ce5f5ec690603872f954a9
plan_head_after: 33d8f1d3c6b7217afb17853b141be6c0ffcac751
commits: 3

tech-stack:
  added: []
  patterns:
    - a procedure leaves a page for people and keeps one plain-words line (ADR-0048)
    - a project skill cites the owner of every rule and restates none

key-files:
  created:
    - .claude/skills/select-agent-skills/SKILL.md
    - .planning/todos/completed/2026-12-10-survey-agent-skills-with-an-architecture-track-and-a-b-trial.md
  modified:
    - .gitignore
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - .claude/CLAUDE.md
    - docs/agent-skills-survey.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/REQUIREMENTS.md
    - .planning/STATE.md

key-decisions:
  - "The per-run --max-budget-usd cap is the only budget control of a trial; there is no total ceiling and no stop rule"
  - "The orchestrating session runs the skill as a GSD quick task; no agent_skills mapping, so the GSD configuration is unchanged"
  - "Nothing is adopted: agent_skills, the plugin settings and ADR-0014 are unchanged (decision 8)"

requirements-completed: [AIDEV-01, AIDEV-02, AIDEV-03]

duration: 40min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-9zi Plan 01: Settle who re-selects the agent skill set Summary

**A tracked select-agent-skills project skill now owns the per-phase re-selection of the agent skill set, trial instrument included, admitted in every list of project skills and cited by one line in orchestrate-gsd.**

## Performance

- **Duration:** about 40 min
- **Completed:** 2026-12-21
- **Tasks:** 3
- **Files modified:** 12 (2 created, 10 modified, 1 moved)

## Accomplishments

- `.claude/skills/select-agent-skills/SKILL.md` holds the whole re-selection in eight parts: when it runs, scope,
  survey, the author's answer before a trial, how a trial runs (command form with `--safe-mode`,
  `--no-session-persistence`, `Read,Grep,Glob` and a per-run `--max-budget-usd`), verdicts and the record. It cites
  `docs/tooling.md` "Review criteria", ADR-0014, ADR-0043, ADR-0004 and ADR-0044 and restates none of them.
- The skill is admitted through the steps of "Adding a project skill": the `.gitignore` exception, the claude-tracking
  allow-list of `scripts/doctor.sh` (comment, expression, message) with its test case, ADR-0043 (options line, count
  ten, bullet, dated note, decision dates), the AIDEV-02 line and the regenerated Project Skills table.
- The survey page keeps its records of 2026-12-20 and names the skill in plain words where the instrument stood.
  orchestrate-gsd gained one citing line in "Next-step suggestions".
- The survey todo is in `.planning/todos/completed/` with an Outcome that points to quick tasks 261220-rqq and
  261221-9zi, and the Pending Todos of STATE.md lost its bullet, matching the `init.todos` rendering.

## Task Commits

1. **Task 1 (tracer): the skill, its tracking and the generated table** - `34d9a99a` (feat)
2. **Task 2: survey page, orchestrate-gsd, ADR-0043 and AIDEV-02** - `84af7637` (docs)
3. **Task 3: close the survey todo and refresh Pending Todos** - `33d8f1d3` (docs)

The tracer feedback gate ran in the interactive end-of-phase mode with an automated-only verify: the verify was
re-run after the commit and passed, so the expansion continued.

## Decisions Made

- Followed the plan: decisions 7 and 8 and the budget decision were carried out as locked.
- The Pending Todos body was not replaced wholesale. The rendering of `init.todos` equalled the current body less the
  bullet of the closed todo (a trailing newline aside), so that one bullet was removed with the Edit tool.

## Deviations from Plan

None - plan executed exactly as written.

## Verification

- `mise x -- scripts/lint.sh`: 14 steps, 14 passed (claude-md, link-cycles reporting no cycle, shell-tests included).
- `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory --console=plain`: passed.
- `bash scripts/doctor.sh --ci`: exit 0, `ok  claude-tracking`.
- `git diff 2a5f8a6e -- .planning/config.json governance/ .claude/settings.json docs/adr/0014-... docs/tooling.md`:
  empty. No Kotlin changed, so Qodana was not run.
- Vale reports three warnings (Google.FirstPerson) on lines 537 and 538 of `docs/agent-skills-survey.md`. They sit in a
  quoted model answer of the 2026-12-20 record and are older than this task. They are warnings, not errors.

## ADR-0029 review questions

Answers about each artifact as a whole (purpose in one sentence, every rule written only here, links point to owners,
name states the purpose):

| Artifact | 1 purpose | 2 rules written once | 3 links to owners | 4 name |
| -------- | --------- | -------------------- | ----------------- | ------ |
| select-agent-skills skill | yes: the per-phase re-selection of the agent skill set | yes: the criteria are cited from `docs/tooling.md`, admission from ADR-0014 and ADR-0043 | yes: to `docs/tooling.md`, the survey page and `reconcile-knowledge`; none back | yes |
| docs/agent-skills-survey.md | yes: the record of the survey of 2026-12-20 | yes: the instrument left, one plain-words line stays | yes: no link to the skill, the cycle is closed by plain words | yes |
| orchestrate-gsd | yes, unchanged | yes: the new line restates no step | yes: user to owner by one code span | yes |
| ADR-0043 | yes | yes: its bullet restates no step of the skill | yes: records link out as citations | yes |
| AIDEV-02 line | yes | yes | yes | yes |
| `.gitignore` and `scripts/doctor.sh` lists | yes | yes: the two lists name the same path, as ADR-0043 Controls says | yes | yes |
| survey todo, STATE.md | yes | yes | yes | yes |

Owners of the rules this plan touched: criteria and re-selection timing `docs/tooling.md` "Review criteria"; procedure
the new skill; verdicts and trial results `docs/agent-skills-survey.md`; next-step order orchestrate-gsd; admission
ADR-0043 and its steps in reconcile-knowledge; tracked-file lists `.gitignore` and `scripts/doctor.sh`; plain-words line
ADR-0048; link forms ADR-0029; generated table `generate-claude-md` (ADR-0028).

## Detector outcomes of the plan

- API coverage checkpoint: not fired (`detected: false`).
- Assumption-delta checkpoint: skipped (`phase_unresolved` for a quick task); no identity model changes, so no-change.
- Schema push gate: not fired.
- Security enforcement: fired, ASVS level 1. All register threats are mitigated by the command form, the allow-list
  anchoring and the per-run cap in the skill, as the plan listed.

## Closing statements

- Nothing was adopted. `agent_skills`, the plugin settings and ADR-0014 are unchanged. No verdict on the clarity of the
  skill or the page is given: the author alone confirms it at the pull request (ADR-0044).
- `scripts/doctor.sh` is a governed path, so the pull request needs the author's governance-approved label.

## Known Stubs

None.

## Self-Check: PASSED

- FOUND: `.claude/skills/select-agent-skills/SKILL.md`, the moved todo, this SUMMARY.
- FOUND commits: `34d9a99a`, `84af7637`, `33d8f1d3` (all ancestors of HEAD).
