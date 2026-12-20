---
created: 2026-12-20T12:00:00.000Z
title: Write the CLAUDE.md section map and marker grammar in one sourced file
area: ci
severity: minor
files:
  - scripts/lint.sh:362-374
  - scripts/lint.sh:378-381
  - scripts/lint.sh:409
  - scripts/lint.sh:423
  - scripts/lint.sh:843
  - scripts/lint.sh:846
  - scripts/governance/deny-claude-md-managed-edit.sh:43-55
  - scripts/governance/deny-claude-md-managed-edit.sh:132-134
---

## Problem

The map from a generated `.claude/CLAUDE.md` section to its source is written three times: `claude_md_where` in
`scripts/lint.sh:362-374`, `claude_md_source` in `:378-381`, and an identical `claude_md_where` in
`scripts/governance/deny-claude-md-managed-edit.sh:43-55`. The grammar of the GSD markers is written three times too: in
awk at `scripts/lint.sh:409` and `:423` (`claude_md_awk_program`), in the link-cycles extractor at `:843` and `:846`,
and in jq at `deny-claude-md-managed-edit.sh:132-134` (`parse`). Only comments keep them equal. This breaks question 2
of ADR-0029. ADR-0029 audit T-38.

## Solution

Create one sourced file (for example `scripts/lib/claude-md-sections.sh`) with one map, `where` derived from `source`,
and one marker grammar that the lint step, the link-cycles extractor and the hook source. The jq copy of the hook may
stay only if the hook cannot source shell, and then only with a shared fixture test that runs both parsers over the same
cases.

Verification: `scripts/test-lint.sh`, the hook's shell test, `mise x -- scripts/lint.sh` (claude-md, link-cycles,
shell-tests, shellcheck). The hook is a governed path, so the pull request needs the label. Size M.
