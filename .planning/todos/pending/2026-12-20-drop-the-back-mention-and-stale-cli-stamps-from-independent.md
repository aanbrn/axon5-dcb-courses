---
created: 2026-12-20T12:00:00.000Z
title: Drop the back-mention and stale CLI stamps from independent-reviews
area: tooling
severity: minor
files:
  - .claude/skills/independent-reviews/SKILL.md:12-13
  - .claude/skills/independent-reviews/SKILL.md:55
  - .claude/skills/independent-reviews/SKILL.md:108
  - .claude/skills/upstream-contribution/SKILL.md:21
---

## Problem

`independent-reviews` mentions its own user: `SKILL.md:12-13` "the steps of a pull request in the skill for upstream
contributions say where they come", while `upstream-contribution` uses it six times
(`upstream-contribution/SKILL.md:21`, `:58`, `:113`, `:118`, `:195`). That is a plain-text two-way link, against
question 3 of ADR-0029. The skill also cites three different codex-cli releases as verification stamps, `:55` "codex-cli
0.175.0 (2026-12-10)" and `:108` "codex-cli 0.177.1 on 2026-12-12", while the installed CLI is newer (`codex --version`
printed `codex-cli 0.179.0` on 2026-12-19), so the stamps state facts of old releases as if current (question 2: the CLI
pin has its own owner). ADR-0029 audit T-07.

## Solution

Drop `:12-13`. Re-run the Codex commands of the skill against the installed CLI and keep one dated stamp, or drop the
stamps. Do it together with "Make .planning/config.json the one owner of the Codex model settings", which changes the
same command blocks.

Verification: run each Codex command of the skill once and record the result; `mise x -- scripts/lint.sh` (link-cycles,
Vale, typos). Size S.
