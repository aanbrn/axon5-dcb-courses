---
created: 2026-12-20T12:00:00.000Z
title: Split hook-common.sh into a hook protocol and the governed-path part
area: ci
severity: minor
files:
  - scripts/governance/hook-common.sh:3
  - scripts/governance/hook-common.sh:22-29
  - scripts/governance/hook-common.sh:53-54
  - scripts/governance/hook-common.sh:76-80
  - scripts/governance/hook-common.sh:86
  - scripts/governance/hook-common.sh:109
  - scripts/governance/deny-claude-md-managed-edit.sh:23-25
  - scripts/governance/deny-claude-md-managed-edit.sh:40
  - scripts/governance/deny-claude-md-managed-edit.sh:93-118
  - scripts/governance/ask-governed-merge.sh:41-45
  - scripts/governance/ask-governed-edit.sh:44-47
  - scripts/governance/ask-governed-edit.sh:59
  - scripts/governance/ask-governed-edit.sh:66-77
---

## Problem

`scripts/governance/hook-common.sh` is named "common", but it is the protocol of two hooks with the governed-path
wording built in (`:3`, `:22-24`, `:53-54`, `:86`, `:109`), so the third hook copies it:
`deny-claude-md-managed-edit.sh:23-25`, `:93`, `:98-102` equal `hook-common.sh:28-29`, `:76-80`, plus `STATIC_ASK`. The
pre-load fail-closed answer is copied in both governed hooks (`ask-governed-merge.sh:41-45`,
`ask-governed-edit.sh:44-47`). The link-following loop is written twice, `resolve_links` in
`deny-claude-md-managed-edit.sh:104-118` and `physical_path` in `ask-governed-edit.sh:66-77`, each with
`MAX_LINK_HOPS=40` (`:40`, `:59`). This breaks questions 1, 2 and 4 of ADR-0029. ADR-0029 audit T-40.

## Solution

Split into a generic `scripts/governance/hook-protocol.sh` (answers, fail-closed trap, input reading, reason prefix as a
parameter) and the governed-path part (in `governed-paths.sh` or a `governed-hook.sh`). The deny hook sources the
protocol. The pre-load copies stay, because they run before anything can be sourced, with a shell test that keeps them
equal to the shared text. One link-following helper serves both hooks.

Depends on "Write the CLAUDE.md section map and marker grammar in one sourced file" (same deny hook). Verification: the
hooks' shell tests (`env -i`), `./gradlew checkClaudeAskRules` (or its renamed task), `mise x -- scripts/lint.sh`.
Governed paths: the pull request needs the label. Size M.
