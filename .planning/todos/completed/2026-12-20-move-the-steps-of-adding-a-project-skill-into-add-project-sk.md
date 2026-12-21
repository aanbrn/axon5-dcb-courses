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
completed: 2026-12-21
status: completed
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

## Outcome

Done in quick task 261221-q5e (2026-12-21) on the branch `gsd/phase-4-add-project-skill`.

- The new skill `add-project-skill` holds the six steps that `reconcile-knowledge` held. They moved word for word
  except three rewordings: step 1 says in plain words that a task may already carry the decision (as the approved
  table of a knowledge reconciliation does) instead of naming step 7 of another skill, step 4 attributes the one list
  of the tracked skills to ADR-0043, and the intro no longer mentions route c.
- The skill was added through its own steps: the three-line `.gitignore` exception tracks only its `SKILL.md`, ADR-0043
  lists it in the first considered option and under The admitted skills with a dated note of this task, and the
  regenerated `.claude/CLAUDE.md` gained exactly one Project Skills row.
- The skill is kept for the main session and is in no `agent_skills` list. Adding a project skill starts with the
  author's admission decision, which is taken with the author in the main session, and it is a rare procedure, so a
  mapped skill would cost context in every spawn of its agent for the few tasks that add one (ADR-0004).
  `.planning/config.json` and `governance/` are unchanged. The reason is a dated note in the todo "Check that every
  project skill is assigned to agents or kept for the main session".
- `reconcile-knowledge` has one purpose. Its description and body drop the second purpose and the last section, route c
  and step 8 name `add-project-skill`, and its regenerated row starts with "Knowledge reconciliation before a phase
  ships. Use it at ship:pre".
- `select-agent-skills` points to the new skill, `docs/tooling.md` keeps one plain start line that names it, and the
  row of `docs/agent-skills-survey.md` records its creation by this task.
- The paragraph of ADR-0043, section The rule, that only named the requirements citing the ADR is dropped (the note of
  2026-12-21 above). The admission terms are stated once.
- Verification: `mise x -- scripts/lint.sh` passed every step, `bash scripts/test-doctor.sh` passed, and
  `./gradlew spotlessCheck checkGsdConfigPolicy checkAdrs checkToolingInventory :architecture-rules:architectureTest
  :code-rules:architectureTest` passed.

The plan and the summary are in `.planning/quick/261221-q5e-move-the-steps-of-adding-a-project-skill/`.
