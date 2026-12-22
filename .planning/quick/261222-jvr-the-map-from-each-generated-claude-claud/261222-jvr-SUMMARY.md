---
phase: quick-261222-jvr
plan: 01
subsystem: ci
tags: [bash, awk, jq, claude-md, governance, adr-0028, adr-0029]
requires: []
provides:
  - scripts/lib/claude-md-sections.sh, the one owner of the CLAUDE.md section table, place texts, marker grammar and splitter
  - the governed entry scripts/lib/** with its ask rule and boundary case
affects: [lint launcher split (D2), shared gsd.sh (D4), hook-common split (D5)]
key-files:
  created:
    - scripts/lib/claude-md-sections.sh
    - .planning/todos/completed/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md
  modified:
    - scripts/lint.sh
    - scripts/governance/deny-claude-md-managed-edit.sh
    - scripts/governance/test-deny-claude-md-managed-edit.sh
    - scripts/test-lint.sh
    - scripts/governance/test-check-pr.sh
    - governance/governed-paths.txt
    - .claude/settings.json
    - docs/adr/0028-generated-claude-md-sections.md
key-decisions:
  - "D-01: the shared file lives in scripts/lib/ and the new entry scripts/lib/** governs it"
  - "D-02: a sourced library of functions only; every caller captures each result; lint.sh loads it from its own directory, never from LINT_ROOT"
  - "D-03: one table, the place text derived from the source; only the skills source text changed"
  - "D-04: each piece of the marker grammar is written once; patterns, name extraction and splitter are built from them"
  - "D-05: the hook splits with the shared awk splitter, keeps no jq parser, asks on a NUL byte and removes its temporary directory"
  - "D-06: a library that cannot be loaded or used makes the hook ask, never deny or stay silent"
  - "D-07: the hook loads the library only for a file named CLAUDE.md"
  - "D-08: mutations ran on scratch copies; no existing test case or line changed"
requirements-completed: [AIDEV-03, AIDEV-06, AIDEV-08, CICD-08, DOC-03]
actuals:
  tokens: 8700
  tasks: 3
  commits: 3
commits: 3
plan_head_before: 3dfcf5fee71ad92fd6077b14f519ed16c4683e10
plan_head_after: 786d5a3f398d5c63d2aacd386b2d02cd596a3532
duration: 23min
completed: 2026-12-22
status: complete
---

# Quick task 261222-jvr Plan 01: One sourced file for the CLAUDE.md section map and marker grammar

`scripts/lib/claude-md-sections.sh` now holds the section table, the derived place texts, the GSD marker grammar and the
awk splitter; the three lint steps and the CLAUDE.md hook read it, and the hook's jq parser is gone.

## Task Commits

1. **Task 1: one section table** - `93ad17ca` (refactor)
2. **Task 2: one marker grammar and splitter** - `a45f45c3` (refactor)
3. **Task 3: govern scripts/lib, ADR-0028, todo** - `786d5a3f` (chore)

## TDD evidence (Task 2)

Before the implementation, the new cases failed on their own assertions: the empty-program hook case (the hook denied
instead of asking), the Write case with a NUL byte (deny) and the current-file NUL case (silent), and both
`splitter program that is empty` expectations of `scripts/test-lint.sh` (exit 0, 3 sections). The leftover-directory
case passed before the hook created any directory. The plan asks for one commit per task, so there is no separate
`test(...)` RED commit.

## Gate results (HEAD value from the plan, final value)

| Gate | HEAD | Final |
|------|------|-------|
| Table copies in lint.sh and the hook | 10 | 0 |
| Marker grammar copies in lint.sh and the hook | 10 | 0 |
| Splitter and jq parser definitions | 3 | 0 |
| End suffix literal in the shared file | absent | 1 |
| Shared file: SPDX first line, git mode | absent | present, 100644 |
| Hook test | 57 passed | 64 passed, 0 failed |
| Removed lines of existing hook cases | 0 | 0 |
| scripts/test-lint.sh | passing | 532 passed, 0 failed; +17 / -0 lines |
| test-check-pr.sh | 176 passed | 177 passed, 0 failed |
| Governed entry, boundary case, ADR update | 0 | 1 each |
| Sentences about the old two-copy check in ADR-0028 | 2 | 0 |
| Todo | pending | completed, with Outcome |
| Full `scripts/lint.sh` | - | 17 passed, 0 failed, 0 skipped |

## Verification

All on the committed content; each block is the plan's `<automated>` text, extracted verbatim and run with `bash`.

- Task 1 block, on `93ad17ca`: exit 0 (hook test 59 passed, `test-lint.sh`, lint steps `claude-md`,
  `claude-md-citations`, `link-cycles`, `shellcheck`, `spotlessCheck` BUILD SUCCESSFUL).
  Output: `control: both tests pass on the unmutated copy`, `MUT-M fails the named case of both tests`.
- Task 2 block, on `a45f45c3`: exit 0 (same lint steps and `spotlessCheck`).
  Output: `control: both tests pass on the unmutated copy`, `MUT-G fails the named case of both tests`,
  `MUT-M fails the named case of both tests`.
- Task 3 block, on `786d5a3f`: exit 0 (`test-check-pr.sh`; `checkClaudeAskRules checkAdrs
  :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck` BUILD SUCCESSFUL; full
  `mise x -- scripts/lint.sh` 17 of 17).
- Qodana: not run, no Kotlin or Gradle file changed.

Extra guard mutations on a scratch copy, each failing exactly its own case (63 passed, 1 failed):

- dropping the current-text NUL check: `a Write that drops the text after a NUL byte of a current section asks`
- dropping the computed-text NUL check: `a Write that changes a section only after a NUL byte asks`
- dropping the empty-program check: `a copy whose shared library has an empty splitter program asks ...`

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 2 - Missing test] The planned current-file NUL case did not guard the current-text check**
- **Found during:** Task 2
- **Issue:** the case edits hand text, so the computed text holds the NUL byte too and dropping the current-text check
  leaves it asking. A Write that drops the text after the NUL byte would have been silent without that check.
- **Fix:** added the case `a Write that drops the text after a NUL byte of a current section asks`.
- **Verification:** the mutation above.
- **Committed in:** `a45f45c3`

### Choices inside the plan's latitude

- The library has two helpers that D-02 does not list: `claude_md_table` and `claude_md_marker_piece`.
- The splitter's awk program exits 65 on malformed markers, which the shell function maps to status 1; every other
  awk failure is status 2.
- In the hook the NUL check runs before the split of the current text, and a `cmp` failure of status 2 or more asks.

### Process notes

- The auto mode classifier held four Task 1 hook edits for review and said to issue them once more; they were re-issued
  unchanged and ran.
- A built-in safety check denied one command of mine: it held `rm -rf "$M"` (cleanup of a `mktemp` directory) and the
  text `rm -rf "$WORK"` inside a `sed` expression. I did not rewrite it to pass: the cleanup and the fourth guard
  mutation (dropping the removal from the EXIT trap) were left out. That mutation is therefore **not proven**; the case
  `no case leaves a temporary directory of the hook behind` passes. One scratch copy remains at
  `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/jvr-guard.Hcz7Yo`.
- The verify blocks of Tasks 1 and 2, run before and around that denial, contain the plan's own
  `trap 'rm -rf "$M"' EXIT` for their `mktemp` directory.
- The tracer feedback gate of Task 1 rests on the verify run made after its commit; it was not run a second time.

**Total deviations:** 1 auto-fixed (missing test).
**Impact:** none on scope; one optional guard mutation is unproven.

## Known Stubs

None.

## Next steps for the orchestrator

- The pull request needs the `governance-approved` label (`scripts/lint.sh`, the hook, the governed list and settings).

## Self-Check: PASSED

`scripts/lib/claude-md-sections.sh` and the completed todo exist; `93ad17ca`, `a45f45c3` and `786d5a3f` are ancestors
of HEAD.

## Orchestrator changes after execution

- The verifier found that under macOS bash 3.2 with `set -e`, `scripts/lint.sh` ended inside `source` when the shared
  library was missing, so `lint: cannot load scripts/lib/claude-md-sections.sh` never printed (bash 5 printed it). The
  commit after the merge tests the file before it sources it and adds the `test-lint.sh` case "lint: a missing shared
  library". Against the previous `lint.sh` that case fails (533 passed, 1 failed); with the fix 534 pass. The hook runs
  without `set -e` and already asked with the library named.
- The verifier proved the guard mutation that the executor left unproven: removing the cleanup of the hook's EXIT trap
  fails exactly the leftover-directory case (63 passed, 1 failed).
