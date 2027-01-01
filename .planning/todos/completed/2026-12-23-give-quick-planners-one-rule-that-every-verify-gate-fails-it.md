---
created: 2026-12-23T07:59:08.035Z
title: Give quick planners one rule that every verify gate fails its block and names itself
area: planning
severity: minor
files:
  - .claude/skills/orchestrate-gsd/SKILL.md:197-200
  - .planning/config.json
completed: 2027-01-01
status: completed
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

## Outcome

Closed in quick task 270101-i1o on 2027-01-01 without a rule. In the 102 quick plans from 2026-12-24 to 2027-01-01 none
of the 845 `<automated>` blocks passed falsely by one of the two shapes:

- **A later command hides a failed gate.** No block does this. A shell parser listed the commands that can fail without
  failing their block, inside `bash -c` and loops too, and a reading of each one found no gate among them.
- **An empty value is compared with a number.** 22 blocks compare a count from `grep -c` with `-eq 0`. zsh runs 20 of
  them, the last on 2026-12-26. The other two run in bash, where an empty value fails. Every file that the counts read
  was there.

The plan checker still meets the first shape in a draft: at least two of its reports since 2026-12-24 name it (quick
tasks 261230-9bo and 261230-pv2). Both plans were fixed before they ran. So the shape has become rare, and the checker
stops it without a rule. Most blocks with several gates still do not print which one failed, but no summary or
verification report says that somebody missed it.

Why the plans got better is not known. GSD did not change: release 1.25.0 has been installed since 2026-12-20, before
this todo. What its guidance still recommends wrongly is recorded as UP-0043.

If a gate of one of the shapes passes falsely, or the plan checker sends several plans back for one again, the rule
belongs in the entry "Acceptance criteria" of the Working Rules in `.claude/CLAUDE.md`. Every planner reads that file
before it plans, and the entry already says how a gate is written.
