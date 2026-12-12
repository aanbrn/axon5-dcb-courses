---
created: 2026-12-12T09:00:00.000Z
title: Add a writing skill for texts people read and a reader role in the reviews
area: tooling
severity: major
files:
  - .planning/notes/explain-from-simple-to-complex.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .claude/skills/writing-for-readers/SKILL.md
  - docs/tooling.md
completed: 2026-12-12
status: completed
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

## Outcome (2026-12-12)

Done by quick task 261212-e7v.

- The project skill `writing-for-readers` holds the five points of the pattern, the check before a draft is shown and
  the reader pass of the fresh-agent and Codex reviews. It is tracked under ADR-0014 and AIDEV-02.
- One triage rule for every text, upstream issue drafts included, by the ADR-0013 amendment of 2026-12-12: a finding
  counts when it makes the meaning fuller or clearer for the reader, with no length norm. The skill
  `upstream-contribution` and `docs/tooling.md` section "Reviews" apply it, and Reviews holds the commands of both
  reviewers, each proven by a run.
- Verification: on the first posted text of UP-0026 a cold reader judged the first paragraph not enough (it opens with a
  list of versions) and judged the skill rewrite enough, as it did for the rewrite of the same prompt without the skill.
  On the committed UP-0031 draft the cold reader judged the first paragraph enough before and after the skill and not
  enough for the rewrite without the skill, but its own words for the draft say that the importance is not stated in
  the first paragraph, and the skill rewrite adds that the result is only a warning that the run survives. The quick
  task summary holds the openings and the reader answers.
- Whether the reader pass becomes a publication step of ADR-0013 is decided with the todo
  `2026-12-01-generalize-the-reader-gate-beyond-adrs.md`.
