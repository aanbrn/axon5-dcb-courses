---
created: 2026-12-10T10:09:10.000Z
title: Survey agent skills with an architecture track and A/B trials
area: tooling
severity: minor
files:
  - docs/tooling.md
  - .planning/config.json
  - .claude/skills/
completed: 2026-12-21
status: completed
---

## Problem

The skills survey of Phase 2 (`docs/tooling.md`, "Survey") has no standing selection criteria beyond the review of each
candidate, and no track for architecture work. GSD agents did not propose the module decomposition that the project
needed, and the author supplied it. The installed skill set is also never re-selected as the phases change.

## Solution

- Selection criteria, to be written into `docs/tooling.md` "Review criteria":
  - Search catalogues, official vendor repositories, GitHub and marketplaces thoroughly.
  - State for each candidate what it adds beyond the model's own knowledge, and default to reject.
  - Prefer one strong skill over overlapping ones, and propose replacing an installed skill when a better one exists.
  - Build a re-selection of the skill set into the planning of every phase.
- A dedicated architecture track: event modelling, CQRS and event sourcing without aggregates, boundaries and module
  dependencies, ADR and trade-off writing, C4, fitness functions, and API and contract design. Filter out
  aggregate-centric DDD advice that contradicts DCB. Map the result to `gsd-planner`, `gsd-phase-researcher`,
  `gsd-plan-checker` and `gsd-code-reviewer`.
- Emphasis of the architecture track (author, 2026-12-12): skills that raise the agent's design thinking itself, in
  addition to framework knowledge, which stays useful and keeps its own place in the survey: structural decomposition, low coupling and high cohesion, and finding the simple solution
  even for a hard problem (essential versus accidental complexity, deep modules with simple interfaces, design it
  twice). Judge a candidate by whether it changes what the agent proposes, as the A/B trial below measures.
- Revisiting earlier decisions (author, 2026-12-12): search also for skills that make the agent re-examine an approach
  that worked before when the situation changes (naming the situation and the assumptions an earlier rule was made
  for, noticing when a fix keeps needing patches, recording the reason of every rule so that a later reader can tell
  when it no longer applies), and include it in the A/B trials.
- Reasonable critical thinking (author, 2026-12-12, if a skill can raise it at all): questioning one's own conclusions
  and the claims of sources, reviewers and agents in proportion to what is at stake, separating evidence from
  assumption, and looking for the simplest explanation that fits, without sliding into reflexive doubt or endless
  hedging. Check first whether any skill measurably changes this, and say so plainly if none does.
- Reuse the writing-skill research of quick task 261212-e7v (its RESEARCH.md, section "For the skills survey").
- An A/B trial for the failure above: give an agent the state before the module redesign (git history and phase
  artifacts) and check whether it proposes that decomposition. Add a plan review of a past phase and a review of the
  existing modules.
- Run the A/B trials only after the author has seen the shortlist.
- Order: after the learnings extraction, before Phase 4 planning.

## Outcome

Done in two quick tasks on the branch `gsd/phase-4-skills-survey`. Quick task 261220-rqq (2026-12-20) added Review
criteria 7 to 16 to `docs/tooling.md`, wrote the survey page `docs/agent-skills-survey.md` with its architecture track,
and ran trials T1, T3, T4 and T6. The author rejected all four candidates (decision 8), so nothing was adopted. Quick
task 261221-9zi (2026-12-21) created the select-agent-skills skill, which owns the re-selection at every phase and the
trial instrument, and orchestrate-gsd cites it. The two quick tasks are recorded in
`.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/` and
`.planning/quick/261221-9zi-settle-who-re-selects-the-agent-skill-se/`.
