---
created: 2026-12-30T00:29:53.000Z
title: Decide on Vale's IgnoredPaths key and digest-pinned packages
area: ci
severity: minor
files:
  - .vale.ini
  - config/vale/README.md
  - docs/adr/0019-prose-linting-and-spell-checking.md
  - .claude/skills/update-dependencies/SKILL.md
completed: 2027-01-01
status: completed
---

## Problem

ADR-0019 asked for a review when two features of Vale 3.29.0 had passed the cooldown. That was on 2026-12-03, and
`mise.toml` pins 3.33.1, so both can be used:

- `IgnoredPaths` lists paths that Vale never lints, even when the command names them. Today the section header of
  `.vale.ini` lists the documents to lint, so each new root-level document has to be added there. GH-03 will also bring
  a code of conduct, a verbatim text of a third party. ADR-0019 wants such texts outside the scope, but a file under
  `.github/` is inside it.
- An entry of `Packages` can carry the SHA-256 of its archive, and `vale sync` refuses an archive that differs. Today
  the Google style is copied in by hand, and the update-dependencies skill holds the steps that compare its checksum and
  its blob ids.

## Solution

End state: ADR-0019 holds a decision with its reason on each of the two, and `.vale.ini`, `config/vale/README.md` and
the skill follow it. A lint run still downloads nothing. Proof: `mise x -- scripts/lint.sh` passes, and when
`IgnoredPaths` is taken, a probe with a misspelled word fails in a document in scope and passes under an ignored path
that the command names. Size S.

## Outcome

Closed in quick task 270101-i7b on 2027-01-01. Neither feature is used. ADR-0019 holds both decisions, their reasons and
the result of the trial with Vale 3.33.1. `.vale.ini` and `config/vale/README.md` already follow them and are unchanged.
The update-dependencies skill now names ADR-0019 for the Google style.
