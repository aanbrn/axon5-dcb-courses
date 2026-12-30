---
created: 2026-12-20T12:00:00.000Z
title: Make ADR-0046 the one owner of the seven-day cooldown
area: ci
severity: minor
files:
  - mise.toml:19
  - mise.toml:31-32
  - mise.toml:36-37
  - mise.toml:49
  - mise.toml:58-59
  - renovate.json5:16
  - renovate.json5:159
  - .claude/skills/update-dependencies/SKILL.md:8
  - .claude/skills/update-dependencies/SKILL.md:302
  - .claude/skills/update-dependencies/SKILL.md:311
completed: 2026-12-30
status: completed
---

## Problem

The seven-day cooldown (ADR-0046, CICD-04) is restated in comments of `mise.toml` (`:31-32`, `:36-37`, `:49`, `:58-59`)
and credited to two owners in `update-dependencies` (ADR-0046 at `SKILL.md:8`, but CICD-04 and `renovate.json5` at
`:302` and `:311`). The value itself is written in two tools, `mise.toml:19` `minimum_release_age = "7d"` and
`renovate.json5:16`, `:159`, with no check that they agree. This breaks question 2 of ADR-0029. ADR-0029 audit T-23.

## Solution

Cite ADR-0046 once at `minimum_release_age` and drop the repeated sentences; the skill cites ADR-0046 everywhere. Since
the two tools need the value each, add a check that the two values agree (a lint step or a build-logic task next to the
other configuration checks), so the copy is guarded.

Verification: the new check fails on a planted mismatch in its test; `mise x -- scripts/lint.sh` (renovate step, taplo).
Size S.

## Outcome

Closed in quick task 261230-pv0 on 2026-12-30.

- `mise.toml` cites ADR-0046 at `minimum_release_age` and repeats the record nowhere. `mise.upstream.toml`, which this
  todo did not name, lost the same sentence.
- The update-dependencies skill cites ADR-0046 wherever it means the cooldown. Beside the two places above, the first
  steps of the Kotlin backend skills and of the settings schema named no owner.
- The `cooldown` step of `scripts/lint.sh` fails when the two files hold different values, and
  `scripts/lint/test-cooldown.sh` proves it with planted mismatches.
- The comments of `renovate.json5` stay. Each explains the setting or rule below it, and the first cites ADR-0046.
- `docs/tooling.md` still describes the cooldown in three places. The todo "Trim docs/tooling.md to tool reference and
  person how-tos" owns that page.
- No decision changed.
