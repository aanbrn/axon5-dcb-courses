---
phase: quick-261214-nzr
plan: 01
subsystem: tooling
tags: [docs, reviews, claude-model, opus, reader-pass]
requires: []
provides:
  - "docs/tooling.md Reviews states that fresh-agent fact and reader passes run on Opus by default and on Fable on request"
  - "The reader-pass command runs on --model opus and was run in that form"
affects: [reviews, upstream-contribution, writing-for-readers]
actuals:
  tokens: 1500
  tasks: 3
  commits: 3
plan_head_before: ce9d75b8443ded3082739b8300c616819fbdb3d5
plan_head_after: 75863691c596b51e51bd5c041e58308e463349e5
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - .planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md
  modified:
    - docs/tooling.md
  deleted:
    - .planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md
key-decisions:
  - "No skill, template or ADR names a Claude model, so only docs/tooling.md changed"
requirements-completed: []
duration: 15min
completed: 2026-12-14
status: complete
---

# Phase quick-261214-nzr Plan 01: Opus for fresh-agent reviews Summary

**docs/tooling.md "Reviews" now sets Opus as the default model of the fresh-agent fact and reader passes (Fable only on request), with the reader-pass command moved to `--model opus` and run once to prove it.**

## Accomplishments

- Reader-pass command changed from the Sonnet alias to `--model opus`. The documented flags ran from an empty directory
  on Claude Code 2.1.346 on 2026-12-14 and answered OK; the run sentence records it.
- New paragraph `**Which Claude model.**` after `**Why Codex.**`: the default, the Fable exception, the reason (UP-0035
  review stage, quick task 261214-ad2: three rounds, about 130,000 to 180,000 tokens per fact pass), why Opus and Codex
  stay the independent pair, and that the rule lives in this section.
- Model-name check: `.claude/skills`, `docs/templates` and `docs/adr` name no Claude model; the main checkout's
  `.claude/gsd-core/templates` holds no review brief (only the `Model mix` cost field of `retrospective.md`). Nothing to
  align.
- Todo closed under `.planning/todos/completed/` with an Outcome section; the closing commit lists the pending path as
  `D`.

## Task Commits

1. **Task 1 (tracer): reader pass on Opus** - `cd5e3913` (docs)
2. **Task 2: model rule paragraph** - `693b48d9` (docs)
3. **Task 3: close the todo** - `75863691` (docs)

## Files Created/Modified

- `docs/tooling.md` - reader-pass command on `--model opus`, run record, `**Which Claude model.**` paragraph
- `.planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md` - closed todo with outcome
- `.planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md` - removed (moved)

## Decisions Made

None - followed plan as specified. The tracer feedback gate (interactive, `end-of-phase`, automated-only verify) was
re-run on the committed content and passed, so expansion continued.

## Deviations from Plan

None - plan executed exactly as written. The plan's final verify ran the `claude -p` probe through `mktemp -d` without
`git init`, as the plan specified.

## Verification

- `mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain`: BUILD SUCCESSFUL (run on the content of
  `cd5e3913` and of `693b48d9`; the third commit changes no file these tasks read).
- `mise x -- scripts/lint.sh vale typos editorconfig latin-script`: 4 steps passed, on `693b48d9`.
- Tracer probe: `claude -p --safe-mode --tools "" --no-session-persistence --model opus "Reply with the single word OK."`
  from an empty `mktemp -d` directory printed `OK` (Claude Code 2.1.346), run twice on the content of `cd5e3913`.
- Pre-commit hook (format, gitleaks, reuse, typos, vale, editorconfig) passed on all three commits.
- `git show --name-status --no-renames --format= HEAD -- <pending path>` printed one `D` line.
- `mise x -- scripts/lint.sh` on `75863691`: 13 steps, 13 passed, 0 failed, 0 skipped.
- No Kotlin or Gradle file changed, so Qodana did not run (verify-touched-modules, section 3).

## Issues Encountered

None.

## Known Stubs

None.
