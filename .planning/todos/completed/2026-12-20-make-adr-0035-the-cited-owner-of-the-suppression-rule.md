---
created: 2026-12-20T12:00:00.000Z
title: Make ADR-0035 the cited owner of the suppression rule
area: planning
severity: minor
files:
  - .planning/codebase/CONVENTIONS.md:136-138
  - .planning/codebase/ARCHITECTURE.md:263
  - .github/CONTRIBUTING.md:104-106
completed: 2026-12-21
status: completed
---

## Problem

The suppression rule is owned by ADR-0035 (D-27); section 5 of the pre-commit verification skill is its agent procedure
and cites it. It is restated in `.planning/codebase/CONVENTIONS.md:136-138`, which reaches the generated
`.claude/CLAUDE.md`, and `.planning/codebase/ARCHITECTURE.md:263` "**No suppressions or baselines:** see
`.claude/skills/verify-before-commit/SKILL.md`" is a routing line. This breaks questions 2 and 3 of ADR-0029. The
contradiction in `.github/CONTRIBUTING.md` was fixed by quick task 261220-b9r; its remaining restatement is handled by
"Make .github/CONTRIBUTING.md cite owners instead of restating them". ADR-0029 audit T-36.

## Solution

In the map documents, cite ADR-0035 without restating the rule and drop the routing line; regenerate CLAUDE.md with
`node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`.

Verification: `mise x -- scripts/lint.sh` (claude-md and link-cycles steps). Size S.

## Outcome

Done in quick task 261221-k4z (2026-12-21) on the branch `gsd/phase-4-rule-owners`. `CONVENTIONS.md` cites ADR-0035 in one
line instead of restating the rule, and `ARCHITECTURE.md` drops the routing line. Section 5 of `verify-before-commit`
and the Qodana image step of `update-dependencies` cite ADR-0035, and `.claude/CLAUDE.md` is regenerated. The plan is in
`.planning/quick/261221-k4z-give-the-verification-waiting-and-suppre/`.
