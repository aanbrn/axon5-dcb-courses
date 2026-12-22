---
created: 2026-12-20T12:00:00.000Z
title: Split shipping, CI triage and outside changes out of orchestrate-gsd
area: tooling
severity: minor
files:
  - .claude/skills/orchestrate-gsd/SKILL.md:70
  - .claude/skills/orchestrate-gsd/SKILL.md:104
  - .claude/skills/orchestrate-gsd/SKILL.md:111
  - .claude/skills/orchestrate-gsd/SKILL.md:149
  - .claude/skills/orchestrate-gsd/SKILL.md:226
  - .claude/skills/orchestrate-gsd/SKILL.md:239
  - .claude/skills/orchestrate-gsd/SKILL.md:252-253
  - .claude/skills/orchestrate-gsd/SKILL.md:274
  - .claude/skills/handle-outside-pull-request/SKILL.md:48
  - .claude/skills/handle-outside-pull-request/SKILL.md:62
  - .claude/skills/handle-outside-pull-request/SKILL.md:68
  - .claude/skills/handle-outside-pull-request/SKILL.md:72-73
  - .claude/skills/update-dependencies/SKILL.md:17-19
  - .claude/CLAUDE.md:513
completed: 2026-12-22
status: completed
---

## Problem

`orchestrate-gsd` states only GSD in its name, but besides the GSD refinements it owns general repository procedures:
"## Changes to GitHub or a third-party service" (`SKILL.md:111`), "## CI failures" (`:149`), "## Shipping a quick-task
or docs branch" (`:226`, with the approval and label rules at `:239` and `:252-253`) and "## Leaving a worktree"
(`:274`). Other skills depend on exactly these sections (`handle-outside-pull-request/SKILL.md:48`, `:62`, `:68`,
`:72-73`), which shows separate purposes. `update-dependencies/SKILL.md:17-19` restates the merge-approval and label
rules. `SKILL.md:104` repeats the wording of the "No half measures" exception that `.claude/CLAUDE.md:513` holds. This
breaks questions 1, 2, 3 and 4 of ADR-0029. ADR-0029 audit T-04.

## Solution

The author decided on 2026-12-20: split out three skills, one for shipping a pull request (quick-task and docs branches,
label and auto-merge rules, leaving a worktree after the merge), one for CI failure triage, and one for changes to
GitHub and outside services; `orchestrate-gsd` keeps only the GSD refinements. Each new skill goes through the steps of
adding a project skill. The dependants (`handle-outside-pull-request` and `update-dependencies`) cite the new owners;
`update-dependencies` keeps only the citation of the approval and label rules; the "External waits" section cites the
CLAUDE.md rule without its words. The worktree hook hint copied into `docs/tooling.md:14-16` is handled by "Trim
docs/tooling.md to tool reference and person how-tos".

Depends on "Make .gitignore the one list of tracked project skills" and "Move the steps of adding a project skill into
add-project-skill". Verification: `mise x -- scripts/lint.sh` (claude-md and link-cycles steps),
`scripts/test-doctor.sh`, `agent_skills` in `.planning/config.json` updated for the agents that used the moved sections,
regenerated CLAUDE.md. Size L.

Note of 2026-12-21 (quick task 261221-hto, ADR-0029 review): section "Cross-AI plan review" of `orchestrate-gsd` states
the 20-minute lane run and the 30-minute Bash cap that ADR-0004 decides. When this task reworks the skill, keep the
timeout instruction and cite ADR-0004 for both figures instead of restating them.

Note of 2026-12-21 (quick task 261221-nx7): a skill never cites `.claude/CLAUDE.md` or one of its rules (ADR-0029,
amendment of 2026-12-21, checked by the `claude-md-citations` step of `scripts/lint.sh`). The External waits section
already states its own step without the citation of the exception, so the clause of the Solution that has it cite the
rule no longer applies, and the split-out skills cite no rule of the file either.

## Outcome

Done in quick task 261222-d53 (2026-12-22) on the branch `gsd/phase-4-split-orchestrate-gsd`. Three skills now own what
`orchestrate-gsd` held next to its refinements of GSD workflows: `ship-pull-request` owns shipping a pull request, from
the push of a quick-task or docs branch through the approval, label and auto-merge rules and the wait for the checks to
the main CI run and the cleanup of the worktree after the merge; `triage-ci-failures` owns the triage of a failed CI
run; `change-outside-services` owns the approval procedure for a change to GitHub or a third-party service.
`orchestrate-gsd` keeps the GSD refinements, "Shipping a phase" and the quick-task start step, and its cross-AI review
cites ADR-0004 for the lane run time and the Bash cap. `handle-outside-pull-request` and `update-dependencies` cite the
new owners, and the Worktree procedures bullet of `.claude/CLAUDE.md` names the shipping skill for leaving a worktree.
`triage-ci-failures` is mapped to `gsd-debugger`, and the other two skills are listed in
`governance/unmapped-skills.txt` with their reasons. The plan and the summary are in
`.planning/quick/261222-d53-orchestrate-gsd-holds-only-the-places-wh/`.
