---
created: 2026-12-14T15:40:54.706Z
title: Make the dependency-conflict-resolver skill follow ADR-0029
area: tooling
severity: minor
files:
  - .claude/skills/dependency-conflict-resolver/SKILL.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - .planning/PROJECT.md
---

## Problem

The audit of quick task 261214-ssv found that the project note of
`.claude/skills/dependency-conflict-resolver/SKILL.md` (lines 5-15, the only project-owned text; the rest is the vendored
upstream body and stays byte for byte) restates rules that other artifacts own, which breaks rule 2 of ADR-0029:

- Lines 8-12 restate the version authority: the catalog `gradle/libs.versions.toml` through `:platform`, no version in a
  module build script, a library family or a single library moving ahead of Spring Boot's BOM. The owners are the Key
  Decisions of `.planning/PROJECT.md` (line 141), the Configuration notes of `.claude/CLAUDE.md` (line 96) and
  `.planning/codebase/CONVENTIONS.md` (line 179).
- Line 13 repeats "Run Gradle through mise, with `--console=plain`", which `verify-touched-modules` and
  `.claude/CLAUDE.md` own.
- Lines 12-13 state a roadmap fact (locking and `verification-metadata.xml` arrive in Phase 6) that `ROADMAP.md` owns.

Rule 1 holds: the note says where the skill yields to the project. `docs/tooling.md` "Vendored skills" (lines 848-852)
defines the note as exactly that.

## Solution

After ADR-0029 merges, in its own change: cut the note to the pointers a reader needs (the project owners that win over
the skill, named once) and drop the restated rules and the roadmap fact. Keep the marker comments and the
byte-for-byte proof of the pin file working. The same change covers the note of `spring-context-di-reasoning` if the
author wants one wording for both. Review the change with the review question of ADR-0029.

## Outcome

2026-12-17, quick task 261217-kez: the project note now says only where the skill yields (the ADRs, the spike-findings
skill and the Key Decisions of `.planning/PROJECT.md`, which own version ownership) and where it does not apply (the
Output Contract). The restated catalog rules, the roadmap fact about dependency locking and the mise command are gone,
and running Gradle and confirming a fix cite the `verify-touched-modules` skill. The upstream body still hashes to the
pinned blob of the pin file. ADR-0029 review: one purpose, yes; no rule written only here, yes (the note states none);
links one way, yes, and `link-cycles` finds no cycle. Finding for the siblings that edit `docs/tooling.md`: lines
920-921 still describe what the note keeps. The SUMMARY lists every citation.
