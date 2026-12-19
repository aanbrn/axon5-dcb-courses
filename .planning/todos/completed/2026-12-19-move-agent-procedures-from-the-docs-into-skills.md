---
created: 2026-12-19T03:45:00.000Z
title: Move agent procedures from the docs into skills
area: docs
severity: major
files:
  - .planning/notes/documentation-boundary-between-people-and-agents.md
  - docs/tooling.md
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
  - .claude/CLAUDE.md
---

## Problem

Step-by-step agent procedures sit in documentation for people: in `docs/tooling.md` (Reviews, Upstream pull request
review, GSD updates, Knowledge reconciliation, the procedures in Notes), in ADR-0004 (Changing the configuration
deliberately, Recording later keys), in ADR-0030 (Search first, Pull request steps) and in the hand-written part of
`.claude/CLAUDE.md` (Agent Git Workflow). An agent finds a page only when it knows to open it.

## Solution

After the ADR of the boundary lands, one quick-batch with one item per document. Each item first sorts every section of
its document by kind of text (reference, human how-to, agent procedure, explanation, decision) and names its owner,
then moves the agent procedures into the matching project skill (existing ones such as `orchestrate-gsd` and
`upstream-contribution` first, a new skill only for a procedure no skill covers), leaves in the document a line on how
a person starts the process, and keeps ADR-0029 free of cycles (point 5 of the note).

## Outcome

Done in quick batch 261219-gtj on 2026-12-19: the procedures of the tooling page sections, ADR-0004, ADR-0030 and
the Agent Git Workflow moved into the skills `independent-reviews`, `update-dependencies`, `orchestrate-gsd` and
`upstream-contribution`, and `complete-hand-made-pull-request` was added. The passages no item covered are in the
todo "Move the remaining agent procedures into skills".
