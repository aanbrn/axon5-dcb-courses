---
created: 2026-12-14T09:20:10.534Z
title: Teach writing-for-readers to lay out every text as a tree of detail, 5-7 items per level
area: tooling
severity: minor
files:
  - .claude/skills/writing-for-readers/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/templates/upstream-issue.md
  - docs/upstream/0035-detekt-plugin-default-language-version.md
completed: 2026-12-14
status: completed
---

## Problem

The writing-for-readers skill says to enter through what the reader knows and to bring new ideas one at a time, but it
does not say how to lay out the detail of a text. The author's rule (2026-12-14) is general, for every text a person
reads and every section of it: go from general to specific as a tree of detail. A person can focus on only about 5-7
details at once, so a text gives the 5-7 points of the top level first, then goes one level down, again about 5-7 at a
time, and so on down the tree.

The case that showed the gap: the Solution, Behavior change and Verification sections of the UP-0035 detekt pull
request draft (quick task 261214-ad2) were long flat lists of implementation details, and every review round, fact and
reader, had passed them. Rewritten top level first (the idea of the solution, then the guard conditions, then the
mechanism; a one-sentence summary, then the cases grouped by where a version is set; an overview of the three ways of
checking, then grouped lists), they became much clearer by the author's reading.

## Solution

Add the detail-tree rule to the pattern of the skill as a general rule for every kind of text: sketch the tree before
drafting; open the text and every section with its top level of about 5-7 points; descend one level at a time with
about 5-7 points per step; split a longer list into labelled groups. Cite the UP-0035 sections as the reason. Add a
matching question to "Check before showing a draft" and to the reader-pass brief (for example "Where did a section or a
list give you more than you could hold at once before telling you its top level?"). Check whether the pull request body
shape in upstream-contribution, docs/templates/upstream-issue.md and docs/templates/doc-page.md need the same. The
count is a measure of attention, not a length norm: it limits the items per level, never the length of the text.

## Outcome (2026-12-14)

Quick task 261214-nzs taught the writing-for-readers skill the detail tree and checked the shapes the todo named.

- The skill `writing-for-readers` holds the detail tree as point 6 of its pattern, a sketch step in Before drafting, the
  UP-0035 pull request sections as the reason in Why, question 7 of the check, question 5 of the reader-pass brief and a
  triage bullet that accepts a regrouping. No length norms says that the count is per level, never a length, and the
  sentence that no check lets a model decide clarity is unchanged.
- `upstream-contribution` points its pull request body bullet to the detail tree (reason UP-0035).
- `docs/templates/doc-page.md` stays unchanged: the author decided that the skill and the documentation page template
  are independent, so the detail-tree rule lives only in the skill. The skill names no template: it holds only how to
  write, and the templates belong to their own processes, which link to them.
- `docs/templates/upstream-issue.md` stays unchanged. Its sections are already the fixed top level of a user report, the
  template and `upstream-contribution` hold each one to a few sentences, a numbered list of steps or one output, and
  point 6 of `writing-for-readers`, which `upstream-contribution` loads first for every upstream text, covers a section
  that grows.
- The skill descriptions are unchanged, so `.claude/CLAUDE.md` needed no regeneration.
