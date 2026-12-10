---
created: 2026-12-10T10:09:40.000Z
title: Add a lint step that flags non-English text in tracked files
area: tooling
severity: minor
files:
  - scripts/lint.sh
  - scripts/test-lint.sh
---

## Problem

The repository rule that every artifact is in English (`.claude/CLAUDE.md`, Constraints) has no mechanical check. On
2026-12-10 the only hits of a scan for non-Latin letters were test data and a binary file.

## Solution

- Add a step to `scripts/lint.sh` that flags letters outside the Latin script in tracked text files, with an allowlist
  for test data and binary files.
- Decide whether planning artifacts are in scope.
- Cover the step in `scripts/test-lint.sh`.
- Remember that `scripts/lint.sh` is a governed path: the change needs the `governance-approved` label.
