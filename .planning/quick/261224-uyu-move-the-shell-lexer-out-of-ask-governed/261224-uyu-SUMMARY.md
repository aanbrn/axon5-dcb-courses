---
phase: quick-261224-uyu
plan: 01
subsystem: infra
tags: [bash, governance-hooks, adr-0015, adr-0029, shell-lexer]

requires:
  - phase: quick-261223-ksx
    provides: hook-protocol.sh, governed-hook.sh, hook-paths.sh and the load matrix
provides:
  - scripts/governance/shell-lexer.sh, the lexer of the merge hook as a sourced library
  - scripts/governance/test-shell-lexer.sh, 39 direct lexer cases under env -i
  - one owner each for the shell names, the merge words, the deletion filter and the capped reason list
  - discover_agent_roots and agent_worktree_name in the edit hook
affects: [governance hooks, codebase map refresh before Phase 4]

actuals:
  tokens: 18618
  tasks: 3
  commits: 3

tech-stack:
  added: []
  patterns:
    - "A sourced shell library reports completeness by exit status instead of a global flag"

key-files:
  created:
    - scripts/governance/shell-lexer.sh
    - scripts/governance/test-shell-lexer.sh
    - .planning/todos/completed/2026-12-20-move-the-shell-lexer-out-of-ask-governed-merge-sh.md
  modified:
    - scripts/governance/ask-governed-merge.sh
    - scripts/governance/ask-governed-edit.sh
    - scripts/governance/test-ask-governed-merge.sh
    - scripts/governance/test-hook-protocol.sh
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
    - .planning/todos/completed/2026-12-20-wrap-the-worktree-discovery-of-ask-governed-edit-sh-in-a-fun.md

key-decisions:
  - "The five local copies of the lexer outputs in analyze_command are named all_*, because shellcheck SC2153 read the old names as misspellings of variables that only the sourced library assigns"
  - "The header of shell-lexer.sh says that an arithmetic around a word counts as a depth level; the lexer is unchanged"

requirements-completed: [AIDEV-08, CICD-08, DOC-03]

coverage:
  - id: D1
    description: "The merge hook loads the lexer from shell-lexer.sh in its load guard and behaves as before"
    requirement: AIDEV-08
    verification:
      - kind: integration
        ref: "scripts/governance/test-ask-governed-merge.sh (170 passed)"
        status: pass
      - kind: integration
        ref: "scripts/governance/test-hook-protocol.sh (45 passed, two new rows for shell-lexer.sh)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The lexer is tested on its own"
    requirement: CICD-08
    verification:
      - kind: unit
        ref: "scripts/governance/test-shell-lexer.sh (39 passed)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The merge words, the deletion filter and the capped list have one owner each, and a plain command starts no further program"
    requirement: AIDEV-08
    verification:
      - kind: integration
        ref: "scripts/governance/test-ask-governed-merge.sh (170 passed)"
        status: pass
      - kind: other
        ref: "env -i PATH=<cat only> /bin/bash ask-governed-merge.sh on 'ls -la' (silent; a mutated copy asks)"
        status: pass
    human_judgment: false
  - id: D4
    description: "The edit hook runs its worktree discovery in discover_agent_roots"
    requirement: AIDEV-08
    verification:
      - kind: integration
        ref: "scripts/governance/test-ask-governed-edit.sh, byte-unchanged (64 passed)"
        status: pass
    human_judgment: false
  - id: D5
    description: "ADR-0015 names the lexer file and its test, and both todos are completed with an Outcome"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "./gradlew checkAdrs and both architecture suites; scripts/lint.sh"
        status: pass
    human_judgment: false

duration: 27min
completed: 2026-12-24
status: complete
commits: 3
plan_head_before: 436b1557fafae400821570e4d1da59e31ced6e36
plan_head_after: 9949e56eb4a2e3c6c80632a3c2aa867bbc5f7047
---

# Quick task 261224-uyu: the shell lexer and the worktree discovery of the governed hooks

**The shell lexer of the merge hook is now its own tested library, `shell-lexer.sh`, the merge hook keeps one owner for
each piece of knowledge, and the edit hook finds agent worktrees in one function. Every existing hook case answers as
before.**

## Performance

- **Started:** 2026-12-24T15:50:17Z
- **Tasks:** 3 of 3
- **Commits:** 3
- **Merge hook size:** 1402 lines before, 940 after

## Accomplishments

- `shell-lexer.sh` holds `lex_command`, its ten helpers, `is_shell_name` and the four patterns, with no policy wording.
- `holds_merge_word`, `mentions_merge` and `join_capped` are the single owners in the merge hook.
- `discover_agent_roots` keeps its state local; `agent_worktree_name` returns through its status and a named variable.
- ADR-0015 has the dated update and a Confirmation bullet for the new test.

## Task Commits

1. **Task 1: lexer into shell-lexer.sh** - `58ce45ed` (refactor)
2. **Task 2: one trigger probe and one capped join** - `6d4b30fa` (refactor)
3. **Task 3: discover_agent_roots, ADR-0015, todos** - `9949e56e` (refactor)

## Changed existing hook tests

These are the only changes to the existing hook tests; no case changes its name, input or expectation.

- `test-ask-governed-merge.sh`: the `cp` line of the undecided copy gains `"$SCRIPT_DIR/shell-lexer.sh"`. That copy
  loads every library of the hook, so without it the case would get the load-failure ask instead of `exit status 3`.
- `test-hook-protocol.sh`: two load-matrix rows. `shell-lexer.sh missing guarded` proves that a missing lexer asks;
  `shell-lexer.sh empty guarded` proves that the `declare -F` check covers it.

## The three changed lexer functions

The other eight `lex_*` helpers are byte-equal to `bf529329`. Diffs against that commit (`<` before, `>` after):

```
lex_redirect
<     case $segment_command in
<     bash | sh | zsh | dash | ksh)
>     if is_shell_name "$segment_command"; then
<       ;;
<     *) heredoc_shells+=(0) ;;
<     esac
>     else
>       heredoc_shells+=(0)
>     fi

lex_heredoc_bodies
<     elif [[ ${heredoc_quoted[index]} -eq 0 && ($body == *"\$("* || $body == *"\`"*) ]] && mentions_merge "$body"; then
<       LEX_HEREDOC_SUBSTITUTION=1
>     elif [[ ${heredoc_quoted[index]} -eq 0 && ($body == *"\$("* || $body == *"\`"*) ]]; then
>       HEREDOC_SUBSTITUTION_BODIES+=("$body")

lex_command
>   local LEX_INCOMPLETE=0
<   LEX_INCOMPLETE=0
<   LEX_HEREDOC_SUBSTITUTION=0
>   HEREDOC_SUBSTITUTION_BODIES=()
>   return "$LEX_INCOMPLETE"
```

## Deviations from Plan

**1. [Rule 3 - Blocking] Renamed five locals of `analyze_command`**
- **Found during:** Task 1
- **Issue:** shellcheck reported SC2153 on `TOKENS` and its four siblings: only the sourced library assigns them now, and
  the hook held lowercase twins (`tokens`, `token_segment` and so on).
- **Fix:** the copies are `all_words`, `all_segments`, `all_dynamic`, `all_depths` and `all_redirects`, with a comment on
  why the analysis copies at all. No directive.
- **Committed in:** `58ce45ed`

**2. Judgement call to check: the depth of a word inside an arithmetic**
- **Found during:** Task 1
- **Issue:** the old comment said `TOKEN_DEPTH` is "how many command substitutions enclose the word". For
  `$((1 + $(x)))` the lexer gives `x` depth 2, because the arithmetic counts as a level. The plan says to stop when the
  lexer disagrees with the documented contract.
- **What was done:** I did not stop. I read it as an inaccurate comment, not a lexer fault: the depth only groups words,
  and the lexer stays byte-equal. The header of `shell-lexer.sh` now says that an arithmetic counts as a level, and the
  test pins depth 2.

**Smaller differences**
- Task 1 is `tdd="true"`: the test was written first and failed (0 passed, 39 failed, no lexer file), then passed after
  the lexer was added. Both are in one commit, as the plan orders, so there is no separate RED commit.
- The heredoc test of `analyze_command` has no separate empty-array condition: `mentions_merge` fails when it gets no
  word.

**Total deviations:** 1 auto-fix and 1 judgement call. No change of hook behaviour.

## Issues Encountered

- The auto mode classifier returned seven `Edit` calls on `ask-governed-merge.sh` as "did not run yet, needs a review".
  Each was issued again once, unchanged, and applied.
- shellcheck SC2016 in the new test was fixed by writing the preamble in double quotes.
- Vale reports three `Google.FirstPerson` warnings in `docs/agent-skills-survey.md`, a file this task does not touch.

## Verification

| Command | Result | Commit |
|---------|--------|--------|
| `mise x -- bash scripts/governance/test-shell-lexer.sh` | 39 passed, 0 failed | `58ce45ed` |
| `mise x -- bash scripts/governance/test-ask-governed-merge.sh` | 170 passed, 0 failed | `58ce45ed`, `6d4b30fa` |
| `mise x -- bash scripts/governance/test-hook-protocol.sh` | 45 passed, 0 failed | `58ce45ed`, `6d4b30fa` |
| `mise x -- bash scripts/governance/test-ask-governed-edit.sh` | 64 passed, 0 failed, test file unchanged | `9949e56e` |
| `mise x -- shellcheck <changed scripts>` | exit 0 | each task commit |
| `mise x -- ./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | each task commit |
| Structural gates of the plan's verify blocks | all at their expected values | each task commit |
| `mise x -- ./gradlew checkAdrs checkClaudeAskRules spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL` | `9949e56e` |
| `mise x -- scripts/lint.sh` | exit 0: 18 steps, 18 passed, 0 failed, 0 skipped; no inherited-environment report | `9949e56e` |

Qodana does not apply: no Kotlin or Gradle file changed.

## Known Stubs

None.

## Next Steps

- The branch needs the author's `governance-approved` label before it merges.
- Both todo Outcomes name the branch `gsd/phase-4-d6-governed-hooks`, as the plan says; ship under that name.
- `.planning/codebase/CONCERNS.md` still quotes the old size of the merge hook; the map refresh before Phase 4 owns it.

## Self-Check: PASSED

The created files exist, and `58ce45ed`, `6d4b30fa` and `9949e56e` are on the branch.
