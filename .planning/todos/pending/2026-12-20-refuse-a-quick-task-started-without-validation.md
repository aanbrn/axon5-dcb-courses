---
created: 2026-12-20T13:31:19.680Z
title: Refuse a quick task started without validation
area: tooling
severity: minor
files:
  - .claude/CLAUDE.md (Working Rules, "Starting quick tasks")
  - .claude/skills/orchestrate-gsd/SKILL.md (section "Starting a quick task or batch")
  - .claude/settings.json (hooks)
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
---

## Problem

The author decided on 2026-12-20 that every quick task and batch runs with validation (quick task 261220-ovo added the
Working Rule "Starting quick tasks" and the orchestrate-gsd section "Starting a quick task or batch"). GSD 1.25.0 has no
project setting for it, so the rule holds only as long as the agent or the author remembers the flag. GSD's own hints
(`/gsd-fast` redirect, `/gsd-add-tests` follow-up, `/gsd-do` dispatch) start `/gsd-quick` without it, and a missed flag
means stopping and restarting the run. The upstream enhancement request UP-0036 asks GSD for a project setting.

## Solution

End state:

- A `PreToolUse` hook on the Skill tool refuses `gsd-quick` and `gsd-quick-batch` when the arguments carry neither
  `--validate` nor (for `gsd-quick` only) `--full`. The `list`, `status` and `resume` subcommands of `/gsd-quick` pass.
- A `UserPromptSubmit` hook refuses a typed `/gsd-quick` or `/gsd-quick-batch` without the flag.
- Each refusal names the rule and says how to restart the run.
- Both hooks have shell tests that the `shell-tests-and-isolation` step of `scripts/lint.sh` runs, and their place in
  ADR-0015 beside the other project hooks.
- The Working Rule in `.claude/CLAUDE.md` and the orchestrate-gsd section cite the hook as the check instead of
  restating it (ADR-0029).

Revisit when GSD ships a project setting for the default validation mode (UP-0036): the hook may then be replaced by the
setting.
