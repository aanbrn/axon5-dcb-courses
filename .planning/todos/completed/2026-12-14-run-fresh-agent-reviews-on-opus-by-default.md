---
created: 2026-12-14T06:05:28.354Z
title: Run fresh-agent reviews on Opus by default
area: tooling
severity: minor
files:
  - docs/tooling.md:663-703
completed: 2026-12-14
status: completed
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

## Outcome (2026-12-14)

docs/tooling.md "Reviews" now says that the fresh-agent fact passes and reader passes run on Opus by default and on
Fable only when the author asks, and the reader-pass command uses `--model opus`.

- The probe: the documented `claude -p` flags with `--model opus` answered from an empty directory on Claude Code
  2.1.346 on 2026-12-14, and the run sentence of the section records it.
- The check: the skills `upstream-contribution`, `writing-for-readers` and `orchestrate-gsd`, the templates under
  `docs/templates/` and the ADRs name no Claude model; the skills send the reader to "Reviews", so nothing was aligned
  there.
- The GSD templates in `.claude/gsd-core/templates`: none holds a review brief or names the model of a review pass. The
  only model names are the `Model mix` cost field of `retrospective.md`, and the directory is the installed GSD
  release, which the repository does not edit.
- Left unchanged on purpose: the review brief of quick task 261214-ad2, which ran the passes on Fable, and the earlier
  plans that named the Sonnet alias for the removed reader-test harness, because they record past runs.
- The auto-memory `fresh-agent-reviews-on-opus` now duplicates a repository rule; the next knowledge reconciliation
  routes it, as the todo says.
- Done by quick task 261214-nzr.
