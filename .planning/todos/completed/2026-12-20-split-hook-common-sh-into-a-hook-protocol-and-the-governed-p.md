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

## Outcome

Done in quick task 261223-ksx (2026-12-23) on the branch `gsd/phase-4-hook-protocol`.

- Three shared files under `scripts/governance/` each hold one purpose: `hook-protocol.sh` the protocol of a PreToolUse
  hook (answers, fixed answer, fail-closed EXIT trap, input reading, with the reason prefix and the confirmation
  sentence set by each hook), which all three hooks source; `governed-hook.sh` the governed-path part of the two
  governance hooks; and `hook-paths.sh` the reading of paths. `hook-common.sh` became `governed-hook.sh` by `git mv`.
- `physical_path` with the only `MAX_LINK_HOPS` serves both file hooks. One answer of the CLAUDE.md hook is stricter: it
  asks, instead of giving no decision, for a file of any name below a directory that cannot be entered, a call that the
  tool itself cannot carry out.
- Each hook loads its libraries in one guard that also checks with `declare -F` that the functions it uses are defined,
  so a missing or empty library makes it ask. The load matrix of `test-hook-protocol.sh` proves it in 24 rows.
- Each hook keeps a copy of the fixed answer above its first `source`, and `test-hook-protocol.sh` keeps every copy equal
  to the protocol's text. A scratch run with one byte planted in a copy failed on that case only, and a scratch run with
  the merge hook's function check disabled failed the row of an empty `governed-hook.sh`.
- The hook tests pass 63 (edit; its three protocol cases moved verbatim into `test-hook-protocol.sh`), 169 (merge) and
  67 (CLAUDE.md, one new case), and `test-hook-protocol.sh` passes 43. The CLAUDE.md hook keeps its own `fold`, because a
  case pins its dependency on `tr`.
- The line numbers of the Problem were re-checked after the units D1, D3 and D4. ADR-0015 records the change. The plan
  and the summary are in `.planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/`.
