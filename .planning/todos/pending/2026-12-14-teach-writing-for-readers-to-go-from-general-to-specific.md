---
created: 2026-12-14T09:20:10.534Z
title: Teach writing-for-readers to go from general to specific
area: tooling
severity: minor
files:
  - .claude/skills/writing-for-readers/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/templates/upstream-issue.md
  - docs/upstream/0035-detekt-plugin-default-language-version.md
---

## Problem

The writing-for-readers skill says to enter through what the reader knows and to bring new ideas one at a time, but it
has no rule for the order inside a section that explains a solution, a behaviour change or a verification. On
2026-12-14 the author found the Solution, Behavior change and Verification sections of the UP-0035 detekt pull request
draft (quick task 261214-ad2) to be walls of implementation details: long lists of conditions, cases and checks with
no concept or summary in front of them. All review rounds, fact and reader, had passed them. Rewriting each section
concept first (the idea of the solution, then the guard conditions, then the mechanism; a one-sentence summary, then
the cases grouped by where a version is set; an overview of the three ways of checking, then the grouped lists) made
them much clearer by the author's reading.

## Solution

Add the rule "general before specific" to the pattern of the skill: a section that explains a solution, a behaviour
change or a verification opens with the concept or a one-paragraph summary, then goes into details step by step; a
list of cases or checks gets a lead sentence and, when long, groups with short labels. Cite the UP-0035 sections as the
reason. Check whether the "Check before showing a draft" questions and the reader-pass brief need a matching question
(for example "Does every section say its idea before its details?"), and whether the pull request body shape in
upstream-contribution and docs/templates/upstream-issue.md should say the same. No length norms.
