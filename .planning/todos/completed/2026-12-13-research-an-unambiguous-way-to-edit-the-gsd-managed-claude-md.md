---
created: 2026-12-13T04:43:42.465Z
title: Research an unambiguous way to edit the GSD-managed CLAUDE.md
area: docs
severity: minor
files:
  - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
  - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
  - docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md
completed: 2026-12-13
status: completed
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

## Outcome (2026-12-13)

The unambiguous way to tell a hand edit of a managed section from GSD's own output is a fingerprint of the section in its
start marker, computed from the section after one explicit normalization and written with `verbatim: true`; it is
recorded as UP-0034 in `docs/upstream/0034-gsd-claude-md-section-fingerprint.md`, together with an upstream text that is
not posted. Done by quick task 261213-prv.

- The re-spacing hazard of the research (assumption A4) is real on a build of `03712c37e`, the head of #7103, which a
  scratch probe outside the tracked tree tied to its sources first (298 of 298 files equal). With hand text outside the
  markers, 20 regenerated pairs leave a second normalization unchanged, while 120 pairs make the second pass re-space
  the hand text. The second pass first changes the document at 101 pairs, the first pass at 200. That is why the write
  normalizes once, stamps and writes verbatim. An attribute added to a start marker does not change a normalized
  document, and a verbatim write returns the document unchanged.
- Through `gsd-tools generate-claude-md` of the same build: after a source document changed, `--auto` reported the
  unedited conventions section as manually edited (S1); a plain run removed a hand edit (S2); `--auto` kept it with the
  same message as S1 (S3). At that commit no shipped workflow passes `--auto`; the ruling on #7107 would make it the last
  step of `/gsd-map-codebase`.
- Verdicts. The keep marker is an optional small addition and a feature request only if the maintainers want an opt-out.
  The edit workflow stays documentation: hand text belongs outside the markers or in the source document. Neither is a
  detector of an edit made outside GSD.
- Venue: the Enhancement Proposal form of open-gsd/gsd-core, because CONTRIBUTING sends an improvement of existing
  behavior there, blank issues are off, and the Ideas category shows no maintainer reply on its latest topics. The text
  asks one question: whether the fingerprint may live in the start marker or should live outside the file.
- The record has status `open` because the ADR-0013 lifecycle has no `draft` state; `open` is "recorded, not yet
  reported".
- For the time of publication: #7103 is open and blocked, and `classifyAutoSection` exists only on its head, not on
  `next` or in v1.25.0. #7107 is open with the ruling of 2026-12-12.
- Nothing was published. The fresh-agent and Codex reviews (fact pass and reader pass), the repeated search and your
  approval are still ahead, with the orchestrator.
