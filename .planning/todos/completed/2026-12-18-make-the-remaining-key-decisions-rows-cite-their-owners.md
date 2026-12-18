---
created: 2026-12-18T15:00:00.000Z
title: Make the remaining Key Decisions rows cite their owners
area: planning
severity: minor
files:
  - .planning/PROJECT.md
---

## Problem

Five rows of the Key Decisions table in `.planning/PROJECT.md` still restate a rule that another document owns
(ADR-0029): row 121 (single source of versions per ecosystem, owned by the version catalog rules), row 141 (`:platform`
alignment ahead of a BOM, `platform/build.gradle.kts` and `renovate.json5`), row 143 (line width 120,
`.editorconfig` and `.prettierrc.yaml`), row 145 (test class suffixes, ADR-0010 and its Konsist rule) and row 147
(Gradle wrapper adoption, ADR-0046 and ADR-0018). Found by quick task 261217-kf2, which made the other rows cite their
owners. Rows 125, 128, 135 and 136 were not read down to their owners.

## Solution

Rewrite each of the five rows as the decision plus a citation of its owner, as 261217-kf2 did for the other rows, and
read rows 125, 128, 135 and 136 to their owners too. Row numbers move with edits, so find the rows by content. If a
generated section of `.claude/CLAUDE.md` reads PROJECT.md, regenerate it with `generate-claude-md`. Run the full lint.

## Outcome

2026-12-18, quick task 261218-ts8: the five named rows of the Key Decisions in `.planning/PROJECT.md` now cite INFRA-09
(single source of versions), INFRA-11 with ADR-0045 (`:platform` alignment), the `maxLineWidth` declaration in
`courses.root.gradle.kts` (line width), ADR-0010 (test class suffix) and ADR-0046 (Gradle wrapper 9.9.3). Of the four
rows the todo asked to read, three now cite their owners: GH-06 with GH-07 (Git workflow), TOOL-01 to TOOL-03 (CLI
tools) and TEST-10 (ktfmt). The formatting row stays as it is, because the Constraints section of the same file states
its choice. Reading all 41 rows found nine more that restate an owner. They now cite ADR-0007 (TypeID), UI-07 (UI
phasing), UI-08 with UI-09 (Storybook), GH-05 (release-please), ADR-0013 (upstream-first), ADR-0014 (skills), INFRA-08
(frontend subprojects), CICD-02 with ADR-0008 (buildpacks) and TEST-14 (JUnit 6). Every Outcome cell was kept as it was.
The review question of ADR-0029 found four more things, and the item edited none of them. The hand-written Decision
Precedence section of `.claude/CLAUDE.md` restates the buildpack, version-source and release-please decisions. The
Cross-Cutting Conventions rows of INFRA-09 and of TEST-11, TEST-12 and TEST-14 in `.planning/ROADMAP.md` restate the
version sources and the test suffix list. The line width bullet of `.planning/codebase/CONVENTIONS.md` and the Jackson
bullet of `.planning/codebase/STACK.md` restate rows without citing them. The Outcome cells of six rows state a status
that is no longer current. All four went to the SUMMARY of quick task 261218-ts8 as proposals for the orchestrator.
