---
created: 2026-12-14T15:40:54.706Z
title: Make the reconcile-knowledge skill follow ADR-0029
area: tooling
severity: minor
files:
  - .claude/skills/reconcile-knowledge/SKILL.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The audit of quick task 261214-ssv found that `.claude/skills/reconcile-knowledge/SKILL.md` shares its procedure with
other artifacts, which breaks rule 2 of ADR-0029 (one owner, no copy):

- Lines 10-11 say the procedure "is described in `docs/tooling.md`, section Knowledge reconciliation". That section
  (`docs/tooling.md` lines 778-791, "The procedure in brief") restates the procedure of the skill: the self-check, the
  routes, the approval table, the log section and the memory edits after the merge. Two artifacts own one procedure.
- Lines 70-71 state the frequency rule (only a short rule that nearly every session needs goes to `.claude/CLAUDE.md`).
  ADR-0004 lines 483-486 and `docs/tooling.md` lines 785-786 state it too: three copies.
- Line 21 restates the rule that no edit goes inside the `<!-- GSD:... -->` blocks of `.claude/CLAUDE.md`, which
  ADR-0028 and the Generated sections bullet of `.claude/CLAUDE.md` own.
- Line 19 restates `features.global_learnings` staying off (ADR-0004, lines 525-528).

Rule 1 holds: the nine steps are one procedure. The skill links to `docs/tooling.md`, while `docs/tooling.md` names the
skill in plain text since quick task 261214-ssv, so there is no cycle.

## Solution

After ADR-0029 merges, in its own change: make the skill the only owner of the procedure and the frequency rule, shrink
`docs/tooling.md` to the delivery of the capability (the install and its check) with a pointer to the skill, and shorten
the ADR-0004 decision to the reasons. Replace lines 19 and 21 with pointers to their owners. Review the change with the
review question of ADR-0029.

## Full-read audit findings (2026-12-14)

The full read of ADR-0004 and ADR-0014 found the knowledge-routing and frequency rule (a short every-session rule goes
to `.claude/CLAUDE.md`, a long rare procedure to a skill, memory keeps personal facts) written as a rule in SKILL.md:15
and 70-75, in ADR-0004:484-486, in ADR-0014:174-177, in `.claude/CLAUDE.md` and in `docs/tooling.md`. Choose one owner
and cite it everywhere else (see the ADR-0004 and ADR-0014 todos).

## Outcome

2026-12-16, quick task 261216-neg: the skill is the one owner of the reconciliation procedure, its routing and the
frequency rule (route b), which ADR-0032 and ADR-0043 cite. It cites ADR-0032 for the decision instead of ADR-0004, and
no longer points to `docs/tooling.md` as a description of its procedure. The rules it restated from other owners became
pointers: the GSD configuration and graduation to ADR-0032 (the section Graduation went, so Log format and Report are
now steps 10 and 11), the edits of `.claude/CLAUDE.md` to ADR-0028, the governed paths to ADR-0003 and ADR-0015, the
checks before the push to the section Working Rules of `.claude/CLAUDE.md`, and the timing of the memory edits and the
reason for the self-check to ADR-0032. The sentence on the language and style of repository text went without a
pointer, because its owners, the Language constraint of `.planning/PROJECT.md` and the `writing-for-readers` skill,
reach every session; the skill keeps its own part, that repository text carries no personal fact about the author. The
other copies this todo names have their own changes: the decision left ADR-0004 for ADR-0032 without the routing (quick
task 261216-anp), ADR-0043 cites the routing in place of ADR-0014 (quick task 261216-k8y), and `docs/tooling.md` and the
hand-written part of `.claude/CLAUDE.md` are items 261216-nee and 261216-nei of this batch. The SUMMARY lists the
remaining citations and copies.
