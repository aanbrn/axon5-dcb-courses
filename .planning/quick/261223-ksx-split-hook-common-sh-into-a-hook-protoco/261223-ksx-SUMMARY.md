---
phase: quick-261223-ksx
plan: 01
subsystem: infra
tags: [bash, claude-code-hooks, governance, adr-0015, adr-0029]

requires: []
provides:
  - "hook-protocol.sh: the protocol of a PreToolUse hook, shared by the three hooks"
  - "hook-paths.sh: path reading with one link-following helper and one MAX_LINK_HOPS"
  - "governed-hook.sh: the governed-path part of the two governance hooks"
  - "test-hook-protocol.sh: protocol cases, copy cases and the load matrix"
affects: [hooks, lexer todo, worktree discovery todo, ask-rules rename todo, grammar todo]

actuals:
  tokens: 18562
  tasks: 3
  commits: 3
plan_head_before: 0fef8b80f909a6ea37a917f347e6c9832bca24e5
plan_head_after: 6a4928d7bc9d486cdfac81c084ee45506ad949ba

tech-stack:
  added: []
  patterns:
    - "A hook loads its libraries in one guard that also checks with declare -F that the functions it uses exist"
    - "A pre-load fail-closed copy is kept byte-equal to its canonical definition by a test"

key-files:
  created:
    - scripts/governance/hook-protocol.sh
    - scripts/governance/hook-paths.sh
    - scripts/governance/test-hook-protocol.sh
    - scripts/governance/governed-hook.sh
  modified:
    - scripts/governance/deny-claude-md-managed-edit.sh
    - scripts/governance/ask-governed-edit.sh
    - scripts/governance/ask-governed-merge.sh
    - scripts/governance/test-ask-governed-edit.sh
    - scripts/governance/test-deny-claude-md-managed-edit.sh
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
    - .planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md

key-decisions:
  - "The load guards check input_string (merge and CLAUDE.md hooks) and fold_case (both governance hooks), as the plan checker advised"
  - "The ADR-0015 line-width gate checks the added lines only, because the file already held longer lines at the base"

patterns-established:
  - "Shared hook files have one purpose each; each hook sets HOOK_REASON_PREFIX and HOOK_CONFIRMATION"

requirements-completed: [AIDEV-08, CICD-08, DOC-03]

coverage:
  - id: D1
    description: "The three hooks source one protocol; the governed-path part and the path reading live in their own files"
    requirement: AIDEV-08
    verification:
      - kind: unit
        ref: "/bin/bash scripts/governance/test-ask-governed-edit.sh (63), test-ask-governed-merge.sh (169), test-deny-claude-md-managed-edit.sh (67)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Each hook asks when a library it loads is missing or empty, and every pre-load copy equals the protocol's text"
    requirement: AIDEV-08
    verification:
      - kind: unit
        ref: "/bin/bash scripts/governance/test-hook-protocol.sh (43)"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0015 records the shared hook files and the todo is completed with an Outcome"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkClaudeAskRules checkAdrs spotlessCheck; mise x -- scripts/lint.sh"
        status: pass
    human_judgment: true
    rationale: "The wording of the ADR update is checked by no test"

duration: 18min
completed: 2026-12-23
status: complete
---

# Quick task 261223-ksx: Split hook-common.sh Summary

**All three Claude Code hooks now share `hook-protocol.sh`, with the governed-path part in `governed-hook.sh`, the path
reading in `hook-paths.sh`, and a test that keeps each pre-load fail-closed copy byte-equal to the protocol.**

## Performance

- **Duration:** 18 min
- **Started:** 2026-12-23T08:48:39Z
- **Completed:** 2026-12-23T09:07:04Z
- **Tasks:** 3
- **Files changed:** 12 (hook-common.sh removed by `git mv` into governed-hook.sh)

## Task Commits

1. **Task 1: the CLAUDE.md hook on the shared protocol and link helper (tracer)** - `4cf8d1a4` (refactor)
2. **Task 2: the governance hooks on the shared files** - `980910e1` (refactor)
3. **Task 3: ADR-0015 and the todo** - `6a4928d7` (docs)

The tracer gate re-ran the Task 1 verify block on the committed content, and it passed before Task 2 started.

## Decisions Made

- The two advisory items of the plan checker are applied: the `declare -F` lists include `input_string` (merge and
  CLAUDE.md hooks) and `fold_case` (edit and merge hooks), and the Task 1 `MAX_LINK_HOPS` gate assigns its expected
  value on its own line with `|| gate_failed`.
- The merge hook keeps the pre-load text of its two early failures once, in `EARLY_FAILURE`.
- As D-04 states, the CLAUDE.md hook now asks, instead of giving no decision, for a file below a directory that cannot be
  entered. No case covers it.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The ADR line-width gate of Task 3 could not pass as written**
- **Found during:** Task 3
- **Issue:** the gate requires that no line of ADR-0015 is over 120 columns, and its note says the base has none. The
  file at `b4303b58` already has lines of 121 to 123 columns. No check enforces a Markdown line width
  (`.editorconfig-checker.json` switches `MaxLineLength` off and Prettier keeps prose as written).
- **Fix:** the gate ran on the added lines of `git diff -U0 b4303b58` only, which is what its mutation note describes.
  The existing lines were left as they are.
- **Files modified:** none (only the scratch copy of the verify block)
- **Committed in:** not applicable

---

**Total deviations:** 1 (a flawed gate). **Impact on plan:** none on the delivered files.

The commits end with `Co-Authored-By: Claude Sonnet 5.6`, the trailer of the executing session and its model, not the
`Claude Opus 5.5` line that the dispatch prompt named.

## Verification

Each plan verify block ran as one subshell and printed `verify: every gate passed`.

- Task 1 block, on the content of `4cf8d1a4`: `test-hook-protocol.sh` 18 passed, deny test 67 passed with its 66 base
  names unchanged, lint steps shellcheck, editorconfig, reuse, typos and latin-script, `spotlessCheck` BUILD SUCCESSFUL.
- Task 2 block, on the content of `980910e1`: edit 63, merge 169, deny 67, protocol 43 (24 load rows); the scratch run
  with a planted trailing space failed on that one case; the scratch run with the merge hook's `declare -F` disabled
  failed the empty `governed-hook.sh` row; the same lint steps and `spotlessCheck`.
- Task 3 block, on `6a4928d7`: `mise x -- scripts/lint.sh` 18 steps passed, 0 skipped, 0 partial;
  `mise x -- ./gradlew checkClaudeAskRules checkAdrs spotlessCheck --console=plain` BUILD SUCCESSFUL.
- Qodana and `:build-logic:check` did not run: no Kotlin, Gradle or build-logic file changed.

## Issues Encountered

None.

## Known Stubs

None.

## User Setup Required

None.

## Next Phase Readiness

- The pull request changes governed paths, so it needs the `governance-approved` label.
- The commits are on the executor's worktree branch; the orchestrator brings them to `gsd/phase-4-hook-protocol`, the
  branch that the todo's Outcome names.

## Self-Check: PASSED

The four new or renamed script files and the completed todo exist, `hook-common.sh` is gone, and `4cf8d1a4`, `980910e1`
and `6a4928d7` are ancestors of HEAD.
