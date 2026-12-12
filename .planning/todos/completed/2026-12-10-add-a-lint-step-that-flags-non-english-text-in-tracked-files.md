---
created: 2026-12-10T10:09:40.000Z
title: Add a lint step that flags non-English text in tracked files
area: tooling
severity: minor
files:
  - scripts/lint.sh
  - scripts/test-lint.sh
completed: 2026-12-12
status: completed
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

## Outcome (2026-12-12)

Done by quick task 261212-hgh.

- scripts/lint.sh has a twelfth step, `latin-script`, between `vale` and `eol`. It fails on every letter whose Unicode
  Script is not Latin, Common or Inherited, in the content and the path of every tracked file, with one
  `path:line:column: U+XXXX` line per occurrence. Common letters such as the micro sign U+00B5 pass, and so do
  punctuation and symbols.
- Binary files (a NUL byte, ripgrep's own test) are skipped without an allowlist entry; a text file that is not valid
  UTF-8 fails the step, because its letters cannot be read.
- Planning artifacts are in scope, together with the agent files under `.claude/`, unlike for typos and Vale: they carry
  text from chat sessions (decisions, quotes, todo titles), the likeliest place for another language to slip in, and
  they cost one allowlist entry.
- The allowlist `governance/latin-script-allowlist.txt` (governed through `governance/**`) lists code points per file,
  each with a reason, and the step fails on stale, malformed, unflagged and duplicate entries. Four entries on
  2026-12-12: the Greek sigma examples of ADR-0022, of the resolved debug record course-name-not-idempotent and of the
  CourseNameTest KDoc, and the Cyrillic and Han test data of MarkdownTableTest. No text needed translating.
- ripgrep, pinned in mise.toml (`aqua:BurntSushi/ripgrep` 16.0.0) and locked in mise.lock, decides the step with the
  Unicode tables built into its binary, so a local run and the Lint job give the same verdict; the pinned jq turns
  ripgrep's JSON into the report. Both joined the script's tool list and the `install_args` of the Lint job. The
  base-system interpreter of an earlier design was rejected by the author on 2026-12-12, because its Unicode tables
  differ between macOS and the runner. scripts/test-lint.sh covers the step on fixture repositories with the real rg and
  jq. docs/tooling.md, section Lint, documents it.
- scripts/lint.sh, mise.toml, mise.lock and .github/workflows/ci.yml are governed paths: the pull request needs the
  `governance-approved` label.
