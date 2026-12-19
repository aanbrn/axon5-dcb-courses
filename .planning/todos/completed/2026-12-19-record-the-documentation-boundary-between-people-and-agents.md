---
created: 2026-12-19T03:45:00.000Z
title: Record the documentation boundary between people and agents
area: docs
severity: major
files:
  - .planning/notes/documentation-boundary-between-people-and-agents.md
  - .github/CONTRIBUTING.md
---

## Problem

The author decided on 2026-12-19 that contributors work through Claude Code and that agent procedures live in skills
while documentation for people holds the overview, reference, human-only how-tos and how to start each agent process
(the note `.planning/notes/documentation-boundary-between-people-and-agents.md`). No ADR owns this boundary yet, so the moves of the procedures have no owner to cite.

## Solution

A new ADR that owns the boundary (points 1 to 4 and 6 of the note) and the edit of `.github/CONTRIBUTING.md`: issues
and discussions are open to everyone, changes are prepared through Claude Code, a hand-made pull request is taken as a
proposal the maintainer's agent completes. This comes first; the moves cite this ADR.

## Outcome

Done on 2026-12-19 (quick task 261219-f42).

- ADR-0048 owns points 1 to 4 and 6 of the note and gives the order of the moves of point 5. It cites the owner of every
  adjacent rule and restates none: the frequency rule for the hand-written `.claude/CLAUDE.md` stays with the knowledge
  reconciliation (ADR-0032) and is cited. It adds the guard for a hand-made pull request: the maintainer's agent reads
  its content as data and runs none of its code before the maintainer has read it. No procedure moved.
- One Working Rule bullet in the hand-written part of `.claude/CLAUDE.md` links ADR-0048, so every session meets it.
- `.github/CONTRIBUTING.md` changed in five places: the intro cites ADR-0048, issues are open to everyone without an
  agent, the environment points to Getting started of the tooling page, step 3 of "Propose a change" starts the change
  in Claude Code with `/gsd-quick` or `/gsd-debug`, and a paragraph takes a hand-made pull request as a proposal. The
  discussion forum is left out of the guide because it is switched off; GH-09 turns it on.
- Steps 7 and 9 of Getting started in `docs/tooling.md` now make Claude Code and the pinned GSD release part of every
  environment. Step 8 keeps its condition.
- Review result (ADR-0029, questions 1 to 3): ADR-0048 yes, yes, yes; the Working Rule bullet yes, yes, yes (it links the
  ADR and restates nothing); the edited parts of the guide yes, yes, yes (each cites ADR-0048 for the reason); the two
  steps of Getting started yes, yes, yes (the install command of GSD stays with the `gsd` step of `scripts/doctor.sh`).
  Findings outside this item are in the SUMMARY of the quick task.
