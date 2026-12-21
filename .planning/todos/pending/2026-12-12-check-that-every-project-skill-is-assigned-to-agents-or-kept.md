---
created: 2026-12-12T06:20:27.708Z
title: Check that every project skill is assigned to agents or kept for the main session
area: tooling
severity: major
files:
  - .planning/config.json
  - .claude/skills/
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - docs/tooling.md
---

## Problem

A project skill under `.claude/skills/` reaches a GSD agent only through `agent_skills` in `.planning/config.json`; the
main session picks skills by their description, but a subagent sees only what that list names. When a skill is added,
nothing asks which agents need it. On 2026-12-12 the `writing-for-readers` skill (quick task 261212-e7v) reached no
agent until the author asked; it was then attached to `gsd-executor` and `gsd-doc-writer`. The author noted that the
same miss had happened before.

## Solution

- A check in the build or in `scripts/doctor.sh` that fails when a tracked project skill
  (`.claude/skills/*/SKILL.md`) is named in no `agent_skills` list and is not on an explicit main-session-only list
  that gives a reason per skill (candidates: `orchestrate-gsd`, `reconcile-knowledge`, `upstream-contribution`).
- A step in the skill-adding procedure (ADR-0014, ADR-0043, `docs/tooling.md`) that names the agent assignment.
- One review of the current assignments, for example whether `gsd-code-fixer` or `gsd-planner` need
  `writing-for-readers` or `upstream-contribution`.
- The procedure step names both files: an assignment changes `agent_skills` in `.planning/config.json` and the same
  key in `governance/gsd-config-policy.json` (ADR-0004, "Changing the configuration deliberately"). Batch 261212-hgf
  changed only the configuration on 2026-12-12, and `checkGsdConfigPolicy` failed until the policy was updated.

Note of 2026-12-21 (quick task 261221-htl): ADR-0043 no longer says which agents load each admitted skill. The reason
why no GSD agent loads `complete-hand-made-pull-request` is decision D-04 of quick task 261219-gtp
(`.planning/quick/261219-gtp-add-a-project-skill-for-completing-a-hand-made-pull-request/261219-gtp-PLAN.md`); the
main-session-only list of this todo carries that reason.

Note of 2026-12-21 (quick task 261221-q5e): the steps of adding a project skill now live in the `add-project-skill`
skill, so the step of this todo's Solution that names the agent assignment goes there, with both files of ADR-0004.
`add-project-skill` is kept for the main session: adding a skill starts with the author's admission decision, which is
taken with the author in the main session, and it is a rare procedure, so a mapped skill would cost context in every
spawn of its agent. The main-session-only list of this todo carries that reason.
