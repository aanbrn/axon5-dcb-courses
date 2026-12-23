---
phase: quick-261223-mxv
plan: 01
subsystem: infra
tags: [governance-hooks, shell-tests, claude-md-guard, adr]

requires:
  - phase: quick-261223-ksx
    provides: the split of hook-common.sh and the verification report with its three findings
provides:
  - an early-exit case in the edit and the merge hook tests that fails when a hook loses install_fail_closed
  - a CLAUDE.md hook header and unresolvable-path reason that match physical_path
  - a todo Outcome that states the two causes of every changed answer of the CLAUDE.md hook since b4303b58
  - an ADR-0015 "Shared code" bullet that names governed-paths.sh
affects: [pull request of gsd/phase-4-hook-protocol]

actuals:
  tokens: 2938
  tasks: 3
  commits: 4
plan_head_before: e53477b2c7cb4ca76cac635075f4b8aaa0bafe90
plan_head_after: eedde93f9677baf7c9b5c85eaecb51b559276fd8
commits: 4

tech-stack:
  added: []
  patterns:
    - "Each PreToolUse hook test runs a copy that exits right after install_fail_closed"

key-files:
  created: []
  modified:
    - scripts/governance/test-ask-governed-edit.sh
    - scripts/governance/test-ask-governed-merge.sh
    - scripts/governance/deny-claude-md-managed-edit.sh
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
    - .planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md

key-decisions:
  - "The record of the changed answers states causes and invariants, not a list of answers (plan D-02)"

requirements-completed: [AIDEV-08, CICD-08, DOC-03]

coverage:
  - id: D1
    description: "Removing install_fail_closed from the edit or the merge hook fails that hook's test on the new case alone"
    requirement: AIDEV-08
    verification:
      - kind: integration
        ref: "Task 1 verify block: planted removal in a scratch git tree per hook"
        status: pass
    human_judgment: false
  - id: D2
    description: "The CLAUDE.md hook header and its unresolvable-path reason name what physical_path does"
    verification:
      - kind: integration
        ref: "Task 2 verify block: ask below a mode 000 directory; scripts/governance/test-deny-claude-md-managed-edit.sh"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo Outcome records the changed answers by their two causes"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "Task 3 verify block: 754 answer pairs against b4303b58, five invariants, target texts D and E word for word"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0015 names governed-paths.sh in its Shared code bullet"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "Task 3 verify block: bullet gates; ./gradlew checkAdrs"
        status: pass
    human_judgment: false

duration: 28min
completed: 2026-12-23
status: complete
---

# Quick Task 261223-mxv: Close the three 261223-ksx verification findings Summary

**Both governance hook tests now fail when their hook loses its fail-closed trap, and the CLAUDE.md hook, the split
todo and ADR-0015 state what the code does.**

## Performance

- **Duration:** 28 min
- **Started:** 2026-12-23T10:36:13Z
- **Completed:** 2026-12-23T11:03:45Z
- **Tasks:** 3
- **Files modified:** 5

## Accomplishments

- The edit hook test passes 64 cases and the merge hook test 170. In a scratch tree without `install_fail_closed`, each
  fails on the new case alone.
- The CLAUDE.md hook header names the path that `physical_path` resolves, and its ask names a directory that cannot be
  entered. No decision changed.
- The comparison with `b4303b58` ran 754 answer pairs: 92 changed answers, all of the CLAUDE.md hook, all on the two
  kinds of path that the todo Outcome now describes.
- ADR-0015 names `governed-paths.sh`.

## Task Commits

1. **Task 1: a governance hook without its trap fails its test** - `d92b91ae` (test)
2. **Task 2: header and unresolvable-path reason of the CLAUDE.md hook** - `3622d67d` (fix)
3. **Task 3: todo Outcome and ADR-0015** - `adb0b3b1` (docs), follow-up `eedde93f` (docs)

**Plan metadata:** not committed here. The quick workflow leaves the SUMMARY to the orchestrator.

## Decisions Made

None - followed the plan's decisions D-01 to D-06.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] One Outcome line stayed at 121 columns**
- **Found during:** Task 3
- **Issue:** The plan's `:56` is the first line of the "Each hook keeps a copy" bullet, and the reflow started at its
  second line. The gate "no line of the Outcome is over 120 columns" failed once on `adb0b3b1`.
- **Fix:** Reflowed the whole bullet without changing a word.
- **Verification:** The Task 3 block passed every gate on the follow-up commit.
- **Committed in:** `eedde93f`

**Total deviations:** 1 auto-fixed. No scope change.

## Issues Encountered

- **Plan prose ran as a script once.** My first extraction of the verify blocks matched a prose mention of
  `<automated>` in D-06, so `verify1.sh` held plan text, and `/bin/bash` ran parts of it until a syntax error at its line
  120. Checked afterwards: `git status` showed no change (ignored entries were build directories only), no file in the
  worktree was newer than the run's log, `atq` was empty and no commit appeared. Files outside the worktree were not
  searched. The blocks were then extracted by the exact element and syntax-checked with `bash -n` before any run.
- **Two Edit calls were held once.** The harness's auto mode classifier asked for both Task 2 edits to be issued again
  unchanged; the second issue applied them.
- **Tracer gate:** the Task 1 verify ran after its commit and served as the gate's run; it passed, so Tasks 2 and 3
  followed.

## Verification

| Command | Result | Commit |
|---------|--------|--------|
| Task 1 verify block with `/bin/bash` | every gate passed; `lint.sh` steps 6 of 6; `spotlessCheck` BUILD SUCCESSFUL | `d92b91ae` |
| Task 2 verify block with `/bin/bash` | every gate passed; `lint.sh` steps 5 of 5; `spotlessCheck` BUILD SUCCESSFUL | `3622d67d` |
| Task 3 verify block with `/bin/bash` | every gate passed; full `mise x -- scripts/lint.sh` with 0 failed, 0 skipped, 0 partial | `eedde93f` |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` (inside the Task 3 block) | BUILD SUCCESSFUL | `eedde93f` |

Qodana did not run: no Kotlin or Gradle file changed (plan D-05).

## Open Point for the Author

An Edit addressed as `nope/../CLAUDE.md` that changes a managed section is denied at HEAD, but no test case pins that
answer (threat T-261223-mxv-03, accepted by the plan as outside the three findings).

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

The five modified files and this SUMMARY exist in the worktree, and `d92b91ae`, `3622d67d`, `adb0b3b1` and `eedde93f`
are ancestors of HEAD.
