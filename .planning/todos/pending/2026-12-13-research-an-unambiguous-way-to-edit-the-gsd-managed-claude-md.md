---
created: 2026-12-13T04:43:42.465Z
title: Research an unambiguous way to edit the GSD-managed CLAUDE.md
area: docs
severity: minor
files:
  - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
  - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
  - docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md
---

## Problem

`generate-claude-md --auto` of open-gsd/gsd-core has to guess whether a managed section of CLAUDE.md was edited by
hand. It re-derives how the write would normalize the generated text and compares (UP-0025, issue #7040, pull request
#7103). Every fix round of #7103 found another case where that guess and the real write disagree: CRLF line endings,
blank lines the write inserts, the 2 MiB bound on the prior document, and the 400-line scope within which the write
re-spaces only what changed (a hand edit next to a large regenerated section was lost, fixed on 2026-12-13).

People and tools also edit CLAUDE.md directly: an editor, Claude Code's `/memory` and `#` shortcut, other agents. So any
design must still detect an edit made outside GSD.

## Solution

Research, then a recommendation and an upstream issue draft per ADR-0013 (published only with the author's approval).
Start after #7103 is resolved. Ideas raised on 2026-12-13:

1. A fingerprint (hash of the persisted bytes) in each start marker: any edit is detected exactly, and a file without
   one falls back to today's comparison.
2. An explicit marker a person adds to keep a section.
3. A GSD workflow that takes a requested edit and routes it to the section's source document
   (`.planning/codebase/*.md`) or to text outside the markers, so it survives regeneration; it complements (1), which
   still catches edits made outside GSD.

Research questions: what exists upstream (issues, ADRs, discussions on CLAUDE.md ownership); prior art in generators
that mix generated and hand-written regions; migration of existing files; interaction with link mode and with #7037 and
#7038.
