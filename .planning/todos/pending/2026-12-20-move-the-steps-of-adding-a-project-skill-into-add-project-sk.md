---
created: 2026-12-20T12:00:00.000Z
title: Move the steps of adding a project skill into add-project-skill
area: tooling
severity: minor
files:
  - .claude/skills/reconcile-knowledge/SKILL.md:3
  - .claude/skills/reconcile-knowledge/SKILL.md:12-14
  - .claude/skills/reconcile-knowledge/SKILL.md:128
  - .claude/skills/reconcile-knowledge/SKILL.md:130
---

## Problem

`reconcile-knowledge` has two purposes, as its own description says: "Knowledge reconciliation before a phase ships, and
the steps of adding a project skill" (`SKILL.md:3`, also `:12-14`); the second lives in "## Adding a project skill"
(`:128-130`). An agent that adds a skill outside a reconciliation does not meet the procedure by name. This breaks
questions 1 and 4 of ADR-0029. ADR-0029 audit T-05.

## Solution

The author decided on 2026-12-20: the steps move to a new skill `add-project-skill` (a procedure, which ADR-0048 puts in
a skill). The new skill is itself added through these steps (`.gitignore`, ADR-0043 admitted list, `agent_skills`,
regenerated CLAUDE.md). Route c of the reconciliation cites the new skill; the description of `reconcile-knowledge`
drops the second purpose.

Depends on "Make .gitignore the one list of tracked project skills". Verification: `mise x -- scripts/lint.sh`,
`scripts/test-doctor.sh`, regenerated CLAUDE.md lists both skills with one purpose each. Size M.

Note of 2026-12-21 (quick task 261221-htl, ADR-0029 review): the paragraph of ADR-0043, section The rule, that starts
"The amendment: AIDEV-02 cites this ADR" only names the texts that cite the ADR (ADR-0029, question 3). Drop it when
this task rewrites the admission terms of ADR-0043.
