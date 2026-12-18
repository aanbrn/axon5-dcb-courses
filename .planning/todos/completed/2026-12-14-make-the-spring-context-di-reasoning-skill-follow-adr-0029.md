---
created: 2026-12-14T15:40:54.706Z
title: Make the spring-context-di-reasoning skill follow ADR-0029
area: tooling
severity: minor
files:
  - .claude/skills/spring-context-di-reasoning/SKILL.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - .planning/codebase/CONVENTIONS.md
---

## Problem

The audit of quick task 261214-ssv found that the project note of
`.claude/skills/spring-context-di-reasoning/SKILL.md` (lines 5-17, the only project-owned text; the rest is the vendored
upstream body and stays byte for byte) restates rules that other artifacts own, which breaks rule 2 of ADR-0029:

- Lines 8-12 restate the rule that the services set `proxyBeanMethods = false` and do not add the Kotlin Spring plugin.
  `.planning/codebase/CONVENTIONS.md` lines 258-259 own it, and the spike findings reference
  `references/kotlin-ids-tags-serialization.md` line 84 states it as well: three copies.
- Lines 13-16 repeat "Run Gradle through mise", the scoped checks of `verify-touched-modules` and "add no suppression
  or baseline". `verify-touched-modules` (line 119) and `.planning/codebase/CONVENTIONS.md` (line 134) own them.

Rule 1 holds: the note says where the skill yields to the project.

## Solution

After ADR-0029 merges, in its own change: keep in the note only the pointers to the owners that win over the skill, and
drop the restated rules. Choose the owner of the `proxyBeanMethods` rule together with the todo for the spike findings
skill, so the three copies become one rule and two pointers. Review the change with the review question of ADR-0029.

## Outcome

2026-12-17, quick task 261217-kez: the three copies became one rule and two pointers. The owner is
`.planning/codebase/CONVENTIONS.md`; the project note of the skill and the What to Avoid bullet of the spike findings
reference point to it, and the note no longer states the rule, the KDoc pointer or the spike reference. The restated
verification steps became a citation of the `verify-touched-modules` skill. The upstream body still hashes to the
pinned blob. ADR-0029 review: one purpose, yes; no rule written only here, yes; links one way, yes, with no cycle. The
SUMMARY lists every citation.
