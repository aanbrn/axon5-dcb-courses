---
created: 2026-12-14T17:45:32+0700
title: Keep only the skill's own rules in writing-for-readers
area: tooling
severity: minor
files:
  - .claude/skills/writing-for-readers/SKILL.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/tooling.md
---

## Problem

`.claude/skills/writing-for-readers/SKILL.md` holds copies of rules that other documents own, and the copies drift from
their owners. The skill was created in quick task 261212-e7v as a summary for upstream texts, so process rules were
copied into it to keep them at hand.

The skill's own content is the writing discipline:

- the reader line written before drafting;
- the pattern of order, and the detail tree added in quick batch 261214-nzq;
- the check before showing a draft;
- the reader-pass brief;
- the triage criterion: does a change make the meaning fuller or clearer for the reader.

Copied rules of other owners:

- the "By kind of text" shapes of the upstream issue, the pull request body, the forum topic and the ADR section, owned
  by ADR-0013, `upstream-contribution` and the templates;
- the rule that only the author confirms that a text is clear and a model gives no verdict (ADR-0013, second amendment
  of 2026-12-12);
- the review process of the fresh agent and Codex as separate runs (`docs/tooling.md`, section "Reviews").

On 2026-12-14 the author decided that the skill links to no other document (quick batch 261214-nzq removed its
navigation links to `upstream-contribution`, `docs/tooling.md` and the templates) and that it holds no rules of other
documents.

## Solution

- For each copied rule, check that its owner states it. When the owner does not, add the rule to the owner first.
- Remove the copied rule from the skill. Keep the skill's own rules and their reason citations (UP records, topic 6865,
  quick task ids, ADR amendment dates), which justify a rule and are not navigation.
- Check the documents that point to the skill (`docs/tooling.md` "Reviews", ADR-0013, ADR-0014) still describe it
  correctly, and keep the skill's front-matter description accurate (regenerate `.claude/CLAUDE.md` if it changes).

## Full-read audit findings (2026-12-14)

The full read of ADR-0013 names the copies of its rules in this skill: the findings-only clarity rule (SKILL.md:11-12)
and the meaning criterion of the triage (SKILL.md:124-127). ADR-0013 owns both (amendments of 2026-12-12).

## Outcome

2026-12-15, quick task 261215-vhm: the skill keeps the reader line, the pattern with the detail tree, the check
before showing a draft, the reader-pass brief, the triage criterion and three writing rules no other document states
(reply in a running thread, the kind of a documentation page, texts read in order versus skimmed). The upstream issue
and ADR section shapes, the findings-only rule and the reader-pass process were removed, because ADR-0013, the templates
and `docs/tooling.md` state them. The forum topic shape and the opening of a pull request body moved to
`upstream-contribution`, which did not state them. The SUMMARY lists each removed copy with its owner.
