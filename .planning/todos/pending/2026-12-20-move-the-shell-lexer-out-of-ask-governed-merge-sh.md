---
created: 2026-12-20T12:00:00.000Z
title: Move the shell lexer out of ask-governed-merge.sh
area: ci
severity: minor
files:
  - scripts/governance/ask-governed-merge.sh:63
  - scripts/governance/ask-governed-merge.sh:69-71
  - scripts/governance/ask-governed-merge.sh:141-596
  - scripts/governance/ask-governed-merge.sh:597
  - scripts/governance/ask-governed-merge.sh:638-642
  - scripts/governance/ask-governed-merge.sh:747
  - scripts/governance/ask-governed-merge.sh:330
  - scripts/governance/ask-governed-merge.sh:1026
  - scripts/governance/ask-governed-merge.sh:1233
  - scripts/governance/ask-governed-merge.sh:1264
  - scripts/governance/ask-governed-merge.sh:1371-1390
---

## Problem

`scripts/governance/ask-governed-merge.sh` holds a whole shell lexer (`:141-596`) besides its merge policy (`:597`,
`:747`, `:1264`), against question 1 of ADR-0029. Inside, the trigger words are written several times (`:63`, `:71`,
`:638`, `:642`) with their filters (`:69`, `:640`), the shell names three times (`:330`, `:1026`, `:1233`) and the
capped-list join twice (`:1371-1377`, `:1384-1390`), against question 2. ADR-0029 audit T-50.

## Solution

Move the lexer into `scripts/governance/shell-lexer.sh` with its own tests; keep one `is_shell_name`, one trigger probe
(use `mentions_merge` early) and one `join_capped`.

Depends on "Split hook-common.sh into a hook protocol and the governed-path part". Verification: the hook's shell tests
and the new lexer tests (`env -i`); `mise x -- scripts/lint.sh`. Governed path: the label. Size M.
