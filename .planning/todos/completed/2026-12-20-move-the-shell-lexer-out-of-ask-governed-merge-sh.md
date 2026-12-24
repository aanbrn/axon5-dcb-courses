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

## Outcome

Done in quick task 261224-uyu (2026-12-24) on the branch `gsd/phase-4-d6-governed-hooks`.

- `scripts/governance/shell-lexer.sh` holds the lexer: `lex_command`, its ten helpers, `is_shell_name` and the four lexer
  patterns. It holds no merge wording and calls nothing of the merge hook, which loads it in its load guard and checks
  `lex_command` and `is_shell_name` with `declare -F`.
- Eight helpers are byte-equal to `bf529329` and three functions changed. `lex_redirect` asks `is_shell_name`.
  `lex_heredoc_bodies` records the expanded bodies with a command substitution in `HEREDOC_SUBSTITUTION_BODIES` instead
  of calling back into the hook, so the dependency points one way. `lex_command` says by its exit status whether the
  lexing is complete, because alone in its file the flag was a global that nothing there read.
- In the merge hook, `holds_merge_word` is the only pattern of the two words, `mentions_merge` the only deletion filter,
  which the early probe uses too, and `join_capped` builds both capped lists. `analyze_command` names its copies of the
  lexer's outputs `all_*`, because shellcheck read the old names as misspellings of the library's variables.
- `test-shell-lexer.sh` is new and passes 39. `test-ask-governed-merge.sh` passes 170 with one changed line, the library
  list of its undecided copy. `test-hook-protocol.sh` passes 45, with two new load rows, for a missing and an empty
  `shell-lexer.sh`.
- The line numbers of the Problem are older than the split of `hook-common.sh`. ADR-0015 records the change. The plan and
  the summary are in `.planning/quick/261224-uyu-move-the-shell-lexer-out-of-ask-governed/`.
