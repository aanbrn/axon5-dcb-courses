---
phase: quick-261217-kf4
plan: 01
subsystem: tooling
tags: [gsd-capability, reconcile-knowledge, adr-0029, adr-0032, governance]
requires: []
provides:
  - "The reconcile-knowledge skill is the only place that states its steps and log rules"
affects: [reconcile-knowledge, scripts/doctor.sh, docs/tooling.md]
actuals:
  tokens: 900
  tasks: 2
  commits: 1
plan_head_before: 827f9df10e1ebaa86411f36bc9fa58e0f0c709a9
plan_head_after: 74e31b48e813983385560c3f30222f5dff670ff4
tech-stack:
  added: []
  patterns: ["one owner per rule (ADR-0029 rule 2)"]
key-files:
  created: []
  modified:
    - governance/gsd-capabilities/reconcile-knowledge/capability.json
    - scripts/doctor.sh
    - .planning/knowledge-reconciliation.md
    - .planning/todos/completed/2026-12-16-remove-the-reconcile-knowledge-copies-outside-the-skill.md
key-decisions:
  - "Planning decisions of the plan applied unchanged; none reopened"
requirements-completed: []
coverage:
  - id: D1
    description: "The ship:pre fragment and the description of the capability name the skill and retell none of its steps"
    verification:
      - kind: automated
        ref: "Task 1 verify command: exact fragment, exact description, other manifest keys unchanged (jq)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The log lead points to the section Log format of the skill; the run section is unchanged"
    verification:
      - kind: automated
        ref: "Task 1 verify command: lead lines 1-5 and the sections from line 6 compared with the base"
        status: pass
    human_judgment: true
    rationale: "Clarity of the new text is confirmed by the author alone"
  - id: D3
    description: "The doctor comment cites ADR-0032 in a one-line change"
    verification:
      - kind: automated
        ref: "Task 1 verify command: region-scoped citation check and numstat 1/1 for scripts/doctor.sh; scripts/test-doctor.sh in lint shell-tests"
        status: pass
    human_judgment: false
  - id: D4
    description: "The todo is closed in completed/ with an Outcome note in the same commit"
    verification:
      - kind: automated
        ref: "Task 1 verify command: pending file absent, completed file keeps the body and ends with the Outcome note"
        status: pass
    human_judgment: false
duration: 2 sessions (interrupted by a usage limit)
completed: 2026-12-18
status: complete
---

# Phase quick-261217-kf4 Plan 01: Remove the reconcile-knowledge copies outside the skill Summary

**The capability fragment and description, the reconciliation log lead and the doctor comment now name or cite their owner (the skill, its Log format section, ADR-0032) instead of copying it, in one commit that also closes the todo.**

## Performance

- **Tasks:** 2 (Task 1 edits and commit, Task 2 review answers and final gates)
- **Files modified:** 5 paths in one commit (three edits, one rename)
- **Commit:** `74e31b48`

## Changed passages

| Passage | Old content (in a few words) | New text | Owner it cites, or why it went |
|---|---|---|---|
| `capability.json` fragment, first paragraph | After "follow it for the phase being shipped." a sentence "It runs `/gsd-extract-learnings` ... before a file changes." | Sentence removed; the paragraph ends at "follow it for the phase being shipped." The advisory second paragraph stays | The skill (steps 3, 4 and 7 were retold) |
| `capability.json` description | "...runs the project skill that extracts the phase learnings and routes the changed Claude Code memories, with the author's approval." | "Before a phase ships, the orchestrator runs the knowledge reconciliation of the project skill reconcile-knowledge." | The skill's own description |
| `.planning/knowledge-reconciliation.md` lead | Four lines restating the baseline and the naming rule | "This log records each run of the `reconcile-knowledge` project skill, in the form of the section "Log format" of `.claude/skills/reconcile-knowledge/SKILL.md`." | Section "Log format" of the skill (a record's citation, ADR-0029 rule 4) |
| `scripts/doctor.sh` comment above `check_gsd_capabilities` | Cited ADR-0004 for the capability | Cites ADR-0032 (one line, no reflow) | ADR-0032 owns the capability |

## Review answers (ADR-0029 review question)

- Capability manifest: purpose in one sentence, yes (delivers the call of the reconciliation skill at ship:pre); no rule copied, yes; links, yes (names the skill it delivers, a use).
- Log lead: purpose, yes; no copy, yes (the form of the sections stays in the skill); links, yes (citation of the skill that writes the record).
- Doctor comment: purpose, yes; no copy, yes (the remaining sentences are facts about the check block); links, yes (ADR-0032 as a reason citation, `docs/tooling.md` for the install and update commands).
- Writing check (`writing-for-readers`, "Check before showing a draft") over the fragment's first paragraph, the description, the log lead and the Outcome note, read as a GSD contributor who has not seen ADR-0032: each states what it points to and why in plain terms, with no term left unexplained. This is a model reading only; the author alone confirms clarity.

## Inventory grep

`git grep -n -F` for `gsd-extract-learnings`, `baseline of the next run`, `never one that stays`, `routed out of memory`, `approve every route` over tracked files outside `.claude/skills/reconcile-knowledge` and the planning history: no hit (was 3 at the base).

## Decisions Made

None beyond the plan's planning decisions.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

The first run of the Task 2 gate was cut off by a usage limit and a rejected wait command; it was run again from the start on the same commit, with the same result. No code or file changed in between.

## Notes for the orchestrator

- The pull request touches two governed paths (`governance/gsd-capabilities/reconcile-knowledge/capability.json`, `scripts/doctor.sh`) and needs the `governance-approved` label; read the governed diff before the merge.
- After the merge, in the main checkout: run `node .claude/gsd-core/bin/gsd-tools.cjs capability update reconcile-knowledge --scope project --yes` (Claude Code asks the author). Then `scripts/doctor.sh` must report `gsd-capabilities` ok, and `node .claude/gsd-core/bin/gsd-tools.cjs loop render-hooks ship:pre --raw` must list the `reconcile-knowledge` contribution with the new fragment. I ran no install or update command.
- The merged batch must keep the section "Knowledge reconciliation" of `docs/tooling.md`, which the doctor comment and the skill cite (sibling 261217-kf1 edits that page and the header of `scripts/doctor.sh`).
- Process note: two lint processes of the sibling item run from other worktrees; I started none that is still running.

## Verification

All commands ran on commit `74e31b48` (clean tree, before this SUMMARY existed).

- `bash -n scripts/doctor.sh`: exit 0.
- `npx --yes prettier@3.10.2 --check .planning/knowledge-reconciliation.md .planning/todos/completed/2026-12-16-remove-the-reconcile-knowledge-copies-outside-the-skill.md governance/gsd-capabilities/reconcile-knowledge/capability.json`: all files use Prettier code style.
- Task 1 automated gate (jq checks of fragment, description and other keys; doctor comment region; one-line numstat; log lead and sections; todo closure and body; five paths in the commit), then `mise x -- scripts/lint.sh shellcheck editorconfig typos latin-script link-cycles eol claude-md`: 7 steps, 7 passed (link-cycles: no cycle; claude-md: 7 sections equal).
- Task 2 pre-gates (inventory grep empty; changed files since the base are exactly the five paths; fragment keeps the advisory instruction): passed.
- `mise x -- scripts/lint.sh` (full, with the shell-tests step and `scripts/test-doctor.sh`): lint summary 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial.
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL.
- No Kotlin changed, so no module check and no Qodana; no `docs/adr/` change, so no `checkAdrs`.

## Self-Check: PASSED

- Commit `74e31b48` is an ancestor of HEAD; `git rev-list --count 827f9df1..HEAD` is 1.
- The four changed files exist (the pending todo is gone).
