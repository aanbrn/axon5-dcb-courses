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
