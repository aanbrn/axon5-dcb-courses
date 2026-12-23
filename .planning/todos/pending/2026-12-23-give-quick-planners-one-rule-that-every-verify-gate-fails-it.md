---
created: 2026-12-23T07:59:08.035Z
title: Give quick planners one rule that every verify gate fails its block and names itself
area: planning
severity: minor
files:
  - .claude/skills/orchestrate-gsd/SKILL.md:197-200
  - .planning/config.json
---

## Problem

Quick planners repeatedly write `<verify>` blocks that exit 0 although a gate failed. Two shapes: the block ends with
a git listing, so the status of the listing wins; or an empty value is compared numerically in zsh, where
`test "" -eq 0` is true (confirmed on 2026-12-23; bash gives an error instead). In quick batch 261223-cbb all five
plans went back to their planners for one of these shapes before dispatch: 261223-cbc, cbe, cbf and cbg for blocks
ending in a listing, 261223-cbd for zsh empty-value gates (seen by the orchestrating session; the plan checker's output
is not kept in the tree).

GSD already gives planners some shell rules (`.claude/gsd-core/references/planner-guidance.md`, rules R3 to R6 for
`verify.plan-structure`; R5 recommends `test "$n" -eq 0`, which passes on an empty `$n` in zsh). Those are installed
files, which the repository does not edit.

## Solution

End state: the project has one owned rule, that every gate of a verify block fails the block and names the gate, an
empty capture included, and it reaches every quick planner. Candidates for the owner: the planner contributions of
`orchestrate-gsd` (`SKILL.md:197-200`) or a skill mapped to `gsd-planner` in `agent_skills`
(`.planning/config.json`). Check whether the GSD shortfall needs an upstream record (ADR-0013). Proof: the plans of the
next quick batch pass the plan checker without this finding. Size S.
