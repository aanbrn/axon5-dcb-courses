---
created: 2026-12-20T12:00:00.000Z
title: Make maxLineWidth the one owner of the line width
area: ci
severity: minor
files:
  - build-logic/src/main/kotlin/courses.formatting.gradle.kts:108
  - .editorconfig:16
  - .editorconfig:22-23
  - .editorconfig:25
  - .prettierrc.yaml:1-4
  - .taplo.toml:1
  - .taplo.toml:4
completed: 2026-12-29
status: completed
---

## Problem

The line width is owned by `maxLineWidth` (`build-logic/src/main/kotlin/courses.formatting.gradle.kts:108`), but it is
written again in `.editorconfig:16` and `:25`, `.prettierrc.yaml:4` and `.taplo.toml:4`, and `.taplo.toml:1` and
`.editorconfig:22-23` point at each other to keep them equal. Since quick task 261220-b9r, `.prettierrc.yaml:1-3` says
truthfully that nothing verifies the width. This breaks questions 2 and 3 of ADR-0029. ADR-0029 audit T-55.

## Solution

Let Spotless pass `maxLineWidth` to Prettier and taplo, so their configs drop the width; `.editorconfig` keeps the one
copy that IDEs read, guarded by a check against `maxLineWidth` (or stated as an unguarded IDE hint); drop the mutual
pointers.

Verification: `./gradlew spotlessCheck` with a planted over-long line in Markdown and TOML still failing; the guard
fails on a planted mismatch; `mise x -- scripts/lint.sh` (editorconfig-checker, taplo). Size S.

## Outcome

Closed in quick task 261229-kne on 2026-12-29.

- Spotless passes `maxLineWidth` to Prettier and taplo as an option. `.prettierrc.yaml` and `.taplo.toml` hold no width.
- `.editorconfig` holds one copy for IDEs, under `[*]`. The `editorConfig` format of Spotless fails on a missing, a
  wrong or a second entry and restores the one.
- The comments in `config/detekt/detekt.yml` and `docs/tooling.md` no longer repeat the number.
- The config files no longer ask the reader to keep them equal. editorconfig-checker still compares the indentation and
  the line endings with the formatted tree.
- `LineWidthFunctionalTest` covers JSON, YAML, Markdown, TOML and five planted drifts of `.editorconfig`.
