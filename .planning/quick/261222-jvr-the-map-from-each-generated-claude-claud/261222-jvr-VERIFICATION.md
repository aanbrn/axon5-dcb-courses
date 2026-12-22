---
phase: quick-261222-jvr
verified: 2026-12-22T09:04:58Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".claude/settings.json"
  - ".planning/quick/261222-jvr-the-map-from-each-generated-claude-claud/261222-jvr-PLAN.md"
  - ".planning/quick/261222-jvr-the-map-from-each-generated-claude-claud/261222-jvr-SUMMARY.md"
  - "docs/adr/0028-generated-claude-md-sections.md"
  - "governance/governed-paths.txt"
  - "scripts/governance/deny-claude-md-managed-edit.sh"
  - "scripts/governance/test-check-pr.sh"
  - "scripts/governance/test-deny-claude-md-managed-edit.sh"
  - "scripts/lib/claude-md-sections.sh"
  - "scripts/lint.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:1f0b466adddebbabeb09d224691f524af071984bbf7d9828a6632e4ce98ad9b7"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261222-jvr: Verification Report

**Task goal:** the map from each generated `.claude/CLAUDE.md` section to its source and the grammar of the GSD markers
are written once, in one sourced shell file, and every reader takes them from there.
**Verified:** 2026-12-22T09:04:58Z
**Status:** passed
**Re-verification:** refresh after `3715b93d`, which fixes the warning of the first pass; that pass had no gaps
**Tree:** `3715b93d` on `gsd/phase-4-claude-md-sections`, base `3dfcf5fe`

## Goal Achievement

### Observable Truths

Evidence without a commit named was gathered on `54f693a9`. `3715b93d` changes only `scripts/lint.sh` (the load of the
library) and `scripts/test-lint.sh` (one added case).

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | lint.sh and the hook take the section list, sources, places and marker grammar from the shared file and keep no copy (D-02 to D-04) | VERIFIED | A search of the non-test shell files in `scripts/` finds the table rows and marker pieces only in `scripts/lib/claude-md-sections.sh`; the only other hits are prose in the hook's header comment. Gates: table copies 0, grammar copies 0, parsers 0 |
| 2 | The place is derived from the source in one table; MUT-M fails both tests (D-03) | VERIFIED | `claude_md_where` and `claude_md_source` read `claude_md_table`; verify blocks 1 and 2 printed `MUT-M fails the named case of both tests` after a passing control |
| 3 | A change of the end marker changes how the three lint steps and the hook split (D-04) | VERIFIED | Block 2 printed `MUT-G fails the named case of both tests`; on a scratch copy with the mutated marker, `claude-md`, `claude-md-citations` and `link-cycles` each exited 1 on the current CLAUDE.md |
| 4 | The hook loads the file only for `CLAUDE.md` and asks when it is missing, empty or fails; never allows or stays silent (D-06, D-07) | VERIFIED | Hook test 64 passed on `3715b93d`. Extra probes all asked: missing, empty, syntax error, `return 1`, `exit 0`, unreadable, failed `claude_md_where`. Truncating the library at every line (155 variants) gave 154 ask and 1 deny, none silent |
| 5 | The hook uses the awk splitter, keeps no jq parser, asks on NUL and leaves no temporary directory (D-05) | VERIFIED | No `def parse` left. NUL in the current text or the computed text asks. Removing the cleanup line from the EXIT trap on a scratch copy gave 63 passed, 1 failed, the failure being the leftover-directory case |
| 6 | An empty or failed splitter program never passes as a file without sections (D-02) | VERIFIED | Hook and `test-lint.sh` cases pass; probes with an empty, failed and broken awk program all asked |
| 7 | Same answers and messages as before on the current CLAUDE.md and every existing case | VERIFIED | Old hook (`3dfcf5fe`) and new hook gave identical exit status and output on 487 calls against a copy of the current CLAUDE.md (44 silent, 436 deny, 7 ask). Old and new `claude-md`, `claude-md-citations`, `link-cycles` output identical apart from timings, repeated on `3715b93d`. `test-lint.sh` 534 passed, +29 / -0 lines |
| 8 | A change of the shared file needs the label and Claude Code asks before an edit (D-01) | VERIFIED | `scripts/lib/**` in `governance/governed-paths.txt`, `Edit(/scripts/lib/**)` in `.claude/settings.json`, boundary case in `test-check-pr.sh` (177 passed), `checkClaudeAskRules` in a successful build |
| 9 | The todo is completed with an Outcome | VERIFIED | Present under `todos/completed/` with `## Outcome`, absent from `pending/` |

**Score:** 9/9 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts` passed 10 of 10 and `verify.key-links` 4 of 4. `lint.sh` sources the library from `$SCRIPT_DIR/lib/`
(not `LINT_ROOT`); the hook sources it after the `CLAUDE.md` name check. ADR-0028 is updated and no sentence about the
two-copy comparison remains. The library is git mode 100644 with the SPDX first line.

### The Fix of the First Pass

The first pass warned that under macOS bash 3.2 a missing library ended `lint.sh` inside `source`, before its message.
On `3715b93d`, a copy of `lint.sh` run by `/bin/bash` 3.2.57:

| Library | Exit | Output |
|---------|------|--------|
| absent | 1 | `lint: cannot load scripts/lib/claude-md-sections.sh` |
| unreadable | 1 | the same line |
| a directory | 1 | the same line |
| syntax error | 2 | bash's own error, which names the file and the line |

The warning is closed. A library with a syntax error still ends the script inside `source`, but loudly and with the file
named, so it is no open finding.

### Behavioral Checks

| Check | Commit | Result |
|-------|--------|--------|
| `scripts/test-lint.sh` | `3715b93d` | 534 passed, 0 failed, both "missing shared library" cases included |
| Hook test | `3715b93d` | 64 passed, 0 failed |
| `lint.sh shellcheck claude-md claude-md-citations link-cycles` | `3715b93d` | 4 passed |
| `spotlessCheck` | `3715b93d` | BUILD SUCCESSFUL |
| `scripts/governance/test-check-pr.sh` | `54f693a9` | 177 passed, 0 failed |
| Verify block 1 as written | `54f693a9` | exit 1 only on its last line (path allowlist), because later commits change more paths; that line exits 0 at `93ad17ca`; every earlier line passed |
| Verify block 2 as written | `54f693a9` | same; the allowlist line exits 0 at `a45f45c3` |
| Verify block 3, with the full `scripts/lint.sh` clause removed (instruction of the orchestrator) | `54f693a9` | exit 0 |

The full `scripts/lint.sh` was not run by the verifier. The 17 of 17 result is the executor's report, from before
`3715b93d`; the orchestrator reports `shellcheck`, `shell-tests` and `claude-md` passing after it.

### Requirements Coverage

AIDEV-03, AIDEV-06, AIDEV-08, CICD-08 and DOC-03 are already marked complete in `.planning/REQUIREMENTS.md`; this task
keeps them satisfied (truths 1, 7, 8 and the ADR update).

### Anti-Patterns Found

None. No TBD, FIXME, XXX, TODO or new shellcheck `disable` in the changed files.

### Notes

- Two behaviour changes outside the current file and existing cases, both planned or harmless: a NUL byte now makes the
  hook ask (D-05), and the lint message for a skills section that fell back names a reworded source (D-03).
- The scratch directory that the SUMMARY names (`jvr-guard.Hcz7Yo`) no longer exists.
- The pull request still needs the `governance-approved` label.

### Human Verification Required

None.

---

_Verified: 2026-12-22T09:04:58Z_
_Verifier: Claude (gsd-verifier)_
