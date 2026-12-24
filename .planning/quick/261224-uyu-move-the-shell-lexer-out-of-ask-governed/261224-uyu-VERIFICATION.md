---
phase: quick-261224-uyu
verified: 2026-12-24T16:36:11Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".planning/quick/261224-uyu-move-the-shell-lexer-out-of-ask-governed/261224-uyu-PLAN.md"
  - ".planning/quick/261224-uyu-move-the-shell-lexer-out-of-ask-governed/261224-uyu-SUMMARY.md"
  - "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
  - "scripts/governance/ask-governed-edit.sh"
  - "scripts/governance/ask-governed-merge.sh"
  - "scripts/governance/shell-lexer.sh"
  - "scripts/governance/test-ask-governed-edit.sh"
  - "scripts/governance/test-ask-governed-merge.sh"
  - "scripts/governance/test-hook-protocol.sh"
  - "scripts/governance/test-shell-lexer.sh"
covered_digest: "v4:sha256:5d2692eb5f9c289786b31caf6cce2e6fd1ca27a07818b4e7e3d0835c8de9d4d6"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261224-uyu Verification Report

**Task goal:** Work plan unit D6. The shell lexer lives in `scripts/governance/shell-lexer.sh` with its own shell test;
`ask-governed-merge.sh` keeps only its merge policy with one `is_shell_name`, one trigger probe and one `join_capped`;
`ask-governed-edit.sh` runs its worktree discovery in `discover_agent_roots`; behaviour of both hooks is unchanged; both
todos are completed.
**Verified:** 2026-12-24T16:36:11Z, at HEAD `08d7a30f`, compared against `bf529329`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `shell-lexer.sh` holds the whole lexer, with no merge wording, no call into a hook and no user; the merge hook defines no `lex_*` function | VERIFIED | `lex_command`, ten `lex_*` helpers, `is_shell_name` and four patterns are in the file. A case-insensitive grep for `merge`, `cleanup`, `hook`, `ask`, `author`, `governed` finds nothing. The merge hook only calls `lex_command` |
| 2 | The merge hook loads the lexer in its one load guard with `declare -F`; a missing or empty file gives the fixed ask | VERIFIED | Guard at `ask-governed-merge.sh` lines 112-118. `test-hook-protocol.sh` 45 passed, with the `missing` and `empty` rows for `shell-lexer.sh` |
| 3 | One owner each for the shell names, the merge words, the deletion filter and the capped list | VERIFIED | The shell names appear only in `is_shell_name`; the two word patterns only in `holds_merge_word`; the `tr` filter only in `mentions_merge`; both reasons call `join_capped` |
| 4 | The edit hook runs its discovery in `discover_agent_roots`, called once, with local state and an explicit helper result | VERIFIED | `agent_worktree_name` returns through its status and `printf -v "$1"`; its `__` locals do not collide with those of `lexical_path` or `physical_path`; `AGENT_NAMES` and the record globals are gone |
| 5 | Behaviour of both hooks is unchanged | VERIFIED | Hook tests re-run: edit 64/0, merge 170/0, protocol 45/0, lexer 39/0. The edit test is byte-unchanged; the merge test differs in one `cp` line (numstat 1/1). Differential runs below find no difference |
| 6 | The lexer has its own test, isolated with `env -i`, run by lint | VERIFIED | Every case starts through `env -i PATH=<empty directory>` with the hook's shell options. The full lint run includes its cases and reports no inherited-environment finding. Three planted faults each make it fail |
| 7 | ADR-0015 records the files, both todos are completed with an Outcome, lint and the Gradle checks pass | VERIFIED | Dated update and Confirmation bullet present; both todos are in `completed/`, none left in `pending/`; `mise x -- scripts/lint.sh` 18 passed, 0 failed, 0 skipped; `checkAdrs checkClaudeAskRules spotlessCheck` and both architecture suites `BUILD SUCCESSFUL` (checks other than `spotlessCheck` mostly from the build cache) |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### Equivalence with `bf529329`

| Check | Scope | Result |
|-------|-------|--------|
| Text comparison of the lexer | Eight helpers and four patterns | Byte-equal. `lex_redirect`, `lex_heredoc_bodies` and `lex_command` differ only as the summary lists |
| Lexer differential, `/bin/bash` 3.2.57 | 40,000 random texts and 20,000 heredoc-heavy texts: all output arrays, completeness, heredoc-substitution flag | Identical, no stderr |
| Early-probe differential | 30,000 random raw inputs | No input that was fully checked before now leaves early; 37 are newly checked (see Info 1) |
| Hook differential over the test corpus | 169 merge calls, 64 edit calls | Output and exit status identical |
| Merge hook on a fixture repository | 1303 JSON payloads: wrapped, nested and unresolvable merges, both `and N more` truncations | 0 mismatches (227 governed, 916 problem, 160 silent) |
| Edit hook on a fixture repository | 264 calls: agent, detached, missing, foreign-branch, outside and symlinked worktrees, four project directories | 0 mismatches |

The rename of the five locals of `analyze_command` to `all_*` changes no behaviour: no reference to the old names is
left in the file, so no callee read them through dynamic scoping, and the differential runs above exercise the renamed
paths.

### Required Artifacts

`gsd-tools query verify.artifacts`: 8 of 8 passed (the library, its test, both hooks, the protocol test, ADR-0015 and
both completed todos). All are wired: the library is sourced by the merge hook, and lint runs the tracked test.

### Key Link Verification

`gsd-tools query verify.key-links`: 5 of 5 verified.

### Data-Flow Trace (Level 4)

Not applicable: no rendered data.

### Probe Execution

No probe is declared or implied; the shell tests above are the runnable checks.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AIDEV-08 | SATISFIED | Both hooks answer as before; the merge hook still fails closed when the lexer does not load |
| CICD-08 | SATISFIED | Lint and shellcheck pass over the new scripts, without a `disable` directive |
| DOC-03 | SATISFIED | ADR-0015 carries the dated update |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `PLACEHOLDER` marker in the changed scripts.

| # | Finding | Severity | Impact |
|---|---------|----------|--------|
| 1 | The early probe now also deletes literal newline bytes of the raw input, because it reuses `mentions_merge` | Info | Can only add a full check. Compact JSON has no literal newline, and pretty-printed payloads gave identical answers |
| 2 | A quoted command that already shows a merge word now starts one `sed` in the probe before the full check | Info | No change of answer; the plain-command path still starts only `cat` |
| 3 | The plan said to stop when the lexer disagrees with its documented contract; the executor instead corrected the `TOKEN_DEPTH` comment (an arithmetic counts as a level) | Info | Disclosed in the summary. The behaviour predates the task (`lex_end_word` and `lex_open_substitution` are byte-equal) and the policy uses depth only to group words |
| 4 | `.planning/codebase/CONCERNS.md` still quotes the old size of the merge hook | Info | The plan leaves it to the map refresh before Phase 4 |

### Human Verification Required

None.

### Gaps Summary

No gaps. The goal is achieved in the code, and the unchanged behaviour is confirmed independently of the summary.

---

_Verified: 2026-12-24T16:36:11Z_
_Verifier: Claude (gsd-verifier)_
