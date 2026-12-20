---
created: 2026-12-20T12:00:00.000Z
title: Limit the triage sentence of writing-for-readers to the reader pass
area: tooling
severity: minor
files:
  - .claude/skills/writing-for-readers/SKILL.md:111
  - .claude/skills/writing-for-readers/SKILL.md:126
  - .claude/skills/independent-reviews/SKILL.md:16-17
  - .claude/skills/independent-reviews/SKILL.md:51
  - .claude/skills/independent-reviews/SKILL.md:83-84
---

## Problem

`writing-for-readers` says it "holds how to write only, not facts" (`SKILL.md:126`), yet `:111` rules on the triage of
fact-pass findings: "The author's agent judges every finding of the fact pass and of the reader pass". The triage of
fact-pass findings is owned by `independent-reviews` (`SKILL.md:16-17`, `:51`, `:83-84`) and ADR-0044. This breaks
questions 1 and 2 of ADR-0029. ADR-0029 audit T-11.

## Solution

Limit `:111` to the reader pass; the fact pass stays with `independent-reviews`.

Verification: `mise x -- scripts/lint.sh` (Vale, typos, link-cycles). Size S.
