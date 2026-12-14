---
created: 2026-12-14T06:05:28.354Z
title: Run fresh-agent reviews on Opus by default
area: tooling
severity: minor
files:
  - docs/tooling.md:663-703
---

## Problem

docs/tooling.md, section "Reviews", does not say which Claude model the fresh-agent review passes use. Those are the fact
passes, run as Agent calls, and the reader passes, run through `claude -p`. The reader-pass command names `--model sonnet`
(around line 701). In the UP-0035 review stage (quick 261214-ad2, 2026-12-14), the fresh-agent passes were tried on
Fable. Each fact pass cost about 130–180k tokens, there were three rounds, and the author found that this hit the usage
limits too hard.

On findings, the two reviewers complemented each other. Fable found the design-level problems: the CLI version window,
version options in `freeCompilerArgs`, and a CLI selected through `toolVersion`. Codex found the task-level override cases
that Fable missed. Opus plus Codex therefore remain the independent pair, at a lower cost.

## Solution

- In docs/tooling.md "Reviews", state that fresh-agent fact passes and reader passes run on Opus by default, and on
  Fable only when the author asks for it.
- Align the `claude -p` reader-pass command (now `--model sonnet`) with that rule, or say why the reader pass keeps a
  different model.
- Check whether the review-brief guidance in `.claude/skills/upstream-contribution/SKILL.md`,
  `.claude/skills/writing-for-readers/SKILL.md` or any planning template names a model, and align it.
- The rule already exists as an auto-memory (`fresh-agent-reviews-on-opus`). Route that memory at the next knowledge
  reconciliation.
