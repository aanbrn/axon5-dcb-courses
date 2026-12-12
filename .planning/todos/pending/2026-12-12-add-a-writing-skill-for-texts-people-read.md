---
created: 2026-12-12T09:00:00.000Z
title: Add a writing skill for texts people read and a reader role in the reviews
area: tooling
severity: major
files:
  - .planning/notes/explain-from-simple-to-complex.md
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/tooling.md
---

## Problem

The agent's texts for people (upstream issues, forum posts, pull request bodies, maintainer replies, README and ADR
sections for readers) come out as a wall of correct technical terms and analysis instead of a story from simple to
complex, and the fresh-agent and Codex reviews make it worse by asking for more evidence. The note
`.planning/notes/explain-from-simple-to-complex.md` holds the examples, the pattern of a good text and the decision.

## Solution

- Add a project skill for every text a person reads, loaded before drafting one: the five points of the pattern in the
  note, the reader and what they already know, the reader's first question answered at once, and a check before the
  draft is shown (cut every sentence that a person who merely hit the problem, or a reader who only wants the idea,
  would not need; keep every addition that makes the meaning fuller or clearer). No length norms.
- Give the review briefs a reader role: the fresh agent and Codex also read as the target reader and answer what is
  clear after the first paragraph, where the thread is lost and what can go. Every finding is judged by whether it
  makes the meaning fuller or clearer for the reader; one that only adds proof of what the reader already accepts, or
  retells our work, is declined.
- Point to the skill from the upstream-contribution skill and from `docs/tooling.md`, section Reviews.
- Verify on the examples of the note: applied to the first versions of AxonIQ/AxonFramework#5379 and
  open-gsd/gsd-core#7162 (texts in UP-0026 and UP-0031), the skill yields a clearly different opening, one that leads
  with what the user meets and how much it matters.
