---
created: 2026-12-18T15:00:00.000Z
title: Cite ADR-0013 for the product key in the upstream-record template
area: docs
severity: minor
files:
  - docs/templates/upstream-record.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
---

## Problem

The `Product key:` paragraph of `docs/templates/upstream-record.md` (lines 20-23) lists the keys that the
dependency-update advisory matches: a version alias of the catalog, a mise tool key, `mise`, `gradle`, `java`, `node` or
`action:<owner>/<repo>`. The Records bullet of ADR-0013 owns that list, so the template keeps a second copy that can
drift (ADR-0029). Found by the review of quick task 261217-kf0.

## Solution

Replace the list with a citation of the ADR-0013 Records bullet, keeping only what the author of a record needs at
that point: name the product key that ADR-0013 defines, and say in the Symptom section when the product has none. The
frontmatter placeholder on line 3 stays a short hint. Run `checkUpstreamRecords` and the full lint.

## Outcome

2026-12-18, quick task 261218-ts4: the Product key paragraph of the upstream-record template no longer lists the keys
that `product` may name. It cites the Records rule of ADR-0013 for them and keeps the instruction to say so in the
Symptom section when the product has no such key, with the dependency-update advisory named by ADR-0031 as the reason.
The front-matter placeholder on line 3 stays, and ADR-0013 is unchanged. The review question of ADR-0029 found two
findings and changed no text. The Front matter paragraph of the template says that all eight keys are required and that
`id` is UP-NNNN with the file's number, which the Records bullet of ADR-0013 states as well, and the SUMMARY proposes
that it cite that bullet. The placeholder on line 3 names the same keys in a shorter form, so it can drift the way the
list did, and the SUMMARY leaves to the author whether it should name the rule instead of the keys. Both went to the
SUMMARY as proposals for the orchestrator, and nothing else was edited.
