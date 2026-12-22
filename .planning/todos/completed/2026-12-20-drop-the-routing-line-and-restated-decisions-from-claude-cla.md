---
created: 2026-12-20T12:00:00.000Z
title: Drop the routing line and restated decisions from .claude/CLAUDE.md
area: tooling
severity: minor
files:
  - .claude/CLAUDE.md:476-481
  - .claude/CLAUDE.md:487-488
  - .claude/CLAUDE.md:511-512
  - .claude/CLAUDE.md:538
  - .claude/skills/orchestrate-gsd/SKILL.md:14
  - .planning/PROJECT.md:131
  - .planning/codebase/ARCHITECTURE.md:261
completed: 2026-12-22
status: completed
---

## Problem

The hand-written part of `.claude/CLAUDE.md` (outside the GSD markers) breaks questions 2 and 3 of ADR-0029:

- `:511-512` "**Worktree procedures.** ... are steps of the Orchestrate GSD skill" is a routing line to a skill, which
  the file's own rule at `:538` "A skill gets no routing line" forbids; `orchestrate-gsd` uses CLAUDE.md rules
  (`SKILL.md:14`, `:218`, `:228`, `:276`), so the pair is a plain-text two-way link.
- Decision Precedence (`:476-481`) restates Key Decisions that `.planning/PROJECT.md` and the ADRs own (for example
  `:478` "Container images come from Cloud Native Buildpacks (CICD-02, ADR-0008)", owner `.planning/PROJECT.md:131`).
- The Build Rules fixture bullet (`:487-488`) and the generated line from `.planning/codebase/ARCHITECTURE.md:261`
  "**Test fixtures hold only test helpers (ADR-0010).**" state the same rule twice.

ADR-0029 audit T-12.

## Solution

Delete the Worktree procedures bullet. Reduce Decision Precedence to the precedence rule and the decision IDs. Keep the
fixture rule in Build Rules (its declared home) and reduce the ARCHITECTURE.md line to a citation, then run `node
.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`. The Working Rule texts on linting and waiting are handled by
"Make the pre-commit verification skill the one owner of its rules" and "Make .claude/CLAUDE.md the one owner of the
waiting rule".

Depends on "Split shipping, CI triage and outside changes out of orchestrate-gsd" (the skill then cites CLAUDE.md one
way). Verification: `mise x -- scripts/lint.sh` (claude-md and link-cycles steps). Size S.

Note of 2026-12-21 (quick task 261221-nx7): `orchestrate-gsd` no longer cites a rule of `.claude/CLAUDE.md`, and ADR-0029
(amendment of 2026-12-21) forbids a skill to cite one, so the parenthesis of the Depends line no longer holds. The same
amendment lets a rule of `.claude/CLAUDE.md` point to the skill that holds its procedure; the Worktree procedures
bullet is judged against it when this todo is done.

Note of 2026-12-22 (quick task 261222-d53): the `ship-pull-request` skill now holds leaving a worktree after a merge,
so the Worktree procedures bullet names that skill for the step in a sentence of its own; it is judged against the
amendment when this todo is done.

## Outcome

Done in quick task 261222-gpi (2026-12-22) on the branch `gsd/phase-4-claude-md-and-map-owners`. The Worktree
procedures bullet is gone: it stated no rule of its own and only routed to two skills, judged against the ADR-0029
amendment of 2026-12-21. The description of `orchestrate-gsd` now names merging an executor's worktree branch back,
and the description of `ship-pull-request` already named leaving a worktree. Decision Precedence keeps the precedence
rule and names CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18 by ID. The test fixtures rule is stated
once, in Build Rules, and `ARCHITECTURE.md`, `CONVENTIONS.md` and `TESTING.md` of the codebase map cite it. The plan
and the summary are in `.planning/quick/261222-gpi-the-hand-written-part-of-claude-claude-m/`.
