---
created: 2026-12-05T09:48:07.313Z
title: Report GSD generate-claude-md defects upstream
area: tooling
severity: minor
files:
  - .claude/CLAUDE.md
  - .claude/gsd-core/bin/lib/profile-output.cjs
  - .planning/codebase/ARCHITECTURE.md
  - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
  - docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md
  - docs/upstream/0024-gsd-skill-description-folded-scalar.md
  - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
---

## Problem

On 2026-12-05 the codebase map (`/gsd-map-codebase`, opus at high effort) was committed, and a regeneration of
`.claude/CLAUDE.md` was previewed in a scratch copy. Four defects of `gsd-tools generate-claude-md` showed up, so the
managed Conventions, Architecture and Technology Stack sections were left as they are (author decision, option A):

1. `claude_md_assembly` link mode writes `@.planning/codebase/<DOC>.md`, a path relative to the repository root, but
   Claude Code resolves `@` imports relative to the importing file. In `.claude/CLAUDE.md` the import points at
   `.claude/.planning/...` and loads nothing.
2. Embed mode (the default) keeps only headings, bullets and tables of a codebase document, so a fenced diagram becomes
   an empty block and subsection structure is lost (seen on ARCHITECTURE.md "System Overview" and "Layers").
3. The Project Skills table copies YAML folded-scalar descriptions (`description: >`) with a leading `> `.
4. `--auto` reports a section as "manually edited" and skips it when the section equals the generated output (Stack) or
   still holds the placeholder after a codebase map appears (Conventions, Architecture).

Also note: once `.planning/codebase/STACK.md` exists, the Stack section's source switches from `research/STACK.md` to
`codebase/STACK.md` on a full regeneration, which makes the first sentence of "Decision Precedence" in
`.claude/CLAUDE.md` (the stack section comes from early research) stale.

## Solution

Follow the upstream post checklist: confirm each defect against the current GSD release (after the 1.24.0 update),
draft a self-contained issue (question form where intent is unclear), have a fresh agent review the draft before the
author sees it, add the ADR-0013 footer, and open a fix PR only after maintainers answer. Record it as an upstream
record if a workaround stays in the repository.

After link mode is fixed: switch Conventions, Architecture and Stack in `.claude/CLAUDE.md` to link mode through
`claude_md_assembly`, regenerate, and update the Decision Precedence sentence in the same change.

## Upstream records

- [UP-0022](../../../docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md) (reported as
  [open-gsd/gsd-core#7037](https://github.com/open-gsd/gsd-core/issues/7037)): link mode writes `@` imports relative to
  the project root.
- [UP-0023](../../../docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md) (reported as
  [open-gsd/gsd-core#7038](https://github.com/open-gsd/gsd-core/issues/7038)): embed mode drops prose, continuation
  lines and the contents of fenced blocks.
- [UP-0024](../../../docs/upstream/0024-gsd-skill-description-folded-scalar.md) (reported as
  [open-gsd/gsd-core#7039](https://github.com/open-gsd/gsd-core/issues/7039)): the Project Skills table keeps the block
  scalar indicator of a description.
- [UP-0025](../../../docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md) (reported as
  [open-gsd/gsd-core#7040](https://github.com/open-gsd/gsd-core/issues/7040)): `--auto` reports unedited sections as
  manually edited and skips them.

This todo stays pending until link mode is fixed upstream and the fix is adopted in `.claude/CLAUDE.md`, as the
Solution section describes.
