---
created: 2026-12-20T12:00:00.000Z
title: Make the pre-commit verification skill the one owner of its rules
area: tooling
severity: minor
files:
  - .claude/CLAUDE.md:525-526
  - .claude/skills/verify-before-commit/SKILL.md:73
  - .claude/skills/verify-before-commit/SKILL.md:86
  - .claude/skills/verify-before-commit/SKILL.md:156-157
  - .planning/codebase/TESTING.md:56-57
  - .planning/codebase/CONVENTIONS.md:10-12
completed: 2026-12-21
status: completed
---

## Problem

Three rules of the `verify-before-commit` skill are written again elsewhere, against question 2 of ADR-0029 (one owner
per rule), and one place only points to the skill, against question 3 (a link that only mentions another artifact).
ADR-0029 audit T-02.

- Lint and Qodana before a push: `.claude/CLAUDE.md:525-526` "Run `mise x -- scripts/lint.sh` after committing
  (ADR-0036), and `scripts/qodana.sh` when Kotlin changed"; the owner is `SKILL.md:73` and `:86`.
- The evidence rule: `.planning/codebase/TESTING.md:56-57` "A targeted `--tests` run, a compile task or `spotlessCheck`
  alone is never enough evidence for a commit"; the owner is `SKILL.md:156-157`.
- A routing line: `.planning/codebase/CONVENTIONS.md:10-12` "Before committing, run the checks that
  `.claude/skills/verify-before-commit/SKILL.md` names".

## Solution

The author decided on 2026-12-20: the procedure lives only in the verification skill, and `.claude/CLAUDE.md` keeps a
one-line trigger that cites it, as the frequency rule of ADR-0032 allows. Reduce the Working Rule "Lint before every
push" to that line (when to run, no commands). In the map documents, drop the restated evidence rule and the routing
line, citing the skill only where a map line needs its rule (the way of the `codebase-map-citations` skill, renamed
`write-codebase-map` by its todo), then run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`.

Depends on "Rename the verify-touched-modules skill to verify-before-commit" (the name the citations use). Verification:
`mise x -- scripts/lint.sh` (claude-md and link-cycles steps); `git grep -n 'never enough evidence'` finds only the
skill. Size S.

## Outcome

Done in quick task 261221-k4z (2026-12-21) on the branch `gsd/phase-4-rule-owners`. The Working Rule "Lint before every
push" is one line that cites `verify-before-commit`. Section 3 of the skill holds the lint and Qodana steps before a push,
and section 6 holds the evidence rule. The map documents restate neither and carry no routing line. The plan and the
summary are in `.planning/quick/261221-k4z-give-the-verification-waiting-and-suppre/`.
