---
phase: quick-261223-ksx
verified: 2026-12-23T09:35:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/261223-ksx-PLAN.md"
  - ".planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/261223-ksx-SUMMARY.md"
  - "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
  - "scripts/governance/ask-governed-edit.sh"
  - "scripts/governance/ask-governed-merge.sh"
  - "scripts/governance/deny-claude-md-managed-edit.sh"
  - "scripts/governance/governed-hook.sh"
  - "scripts/governance/hook-paths.sh"
  - "scripts/governance/hook-protocol.sh"
  - "scripts/governance/test-ask-governed-edit.sh"
  - "scripts/governance/test-deny-claude-md-managed-edit.sh"
  - "scripts/governance/test-hook-protocol.sh"
covered_digest: "v4:sha256:eb9c9475451ccd96cfc984b862d74684ddc3af46cb30a78ff6472b3ada2b1183"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261223-ksx: Split hook-common.sh Verification Report

**Task goal:** split `scripts/governance/hook-common.sh` into a generic hook protocol and the governed-path part; all
three hooks source the protocol; the pre-load copies stay and a shell test keeps them equal; one link-following helper
with one `MAX_LINK_HOPS`; hook behaviour unchanged for every existing case; citations follow; the todo is closed.
**Verified:** 2026-12-23, at `5adcf18e` against the base `b4303b58`
**Status:** passed, with three non-blocking findings (see Warnings)
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `hook-common.sh` is gone; protocol, governed-path part and path reading live in three files; the protocol holds no governed-path wording | VERIFIED | Read all three files. Function bodies compared with the base: `input_string`, `read_hook_input`, `install_fail_closed`, `no_decision`, `lexical_path`, `join_path`, `load_governed_globs`, `match_governed`, `fold_case`, `physical_path` are identical; only `ask_author` and `hook_on_exit` differ, as D-02 says |
| 2 | All three hooks source the protocol and keep no own answer functions, EXIT trap, string filter or input reader | VERIFIED | Diffs of the three hooks; the base definitions are deleted, `install_fail_closed` and `read_hook_input` are used |
| 3 | Each hook loads its libraries in one guard with `declare -F`; a missing or empty library gives the fixed ask | VERIFIED | Guards read at edit `:59-65`, merge `:86-91`, CLAUDE.md `:51-55`; 24 load rows pass. Independent probe: every line prefix of every library of every hook (13 hook and library pairs) was run against an input the intact hook answers; no prefix gave a silent or malformed answer |
| 4 | The protocol test fails on a changed or misplaced pre-load copy, and on a disabled function check | VERIFIED | Mutations below |
| 5 | One helper `physical_path` with the only `MAX_LINK_HOPS`; `resolve_links` is gone | VERIFIED | `git grep`: `MAX_LINK_HOPS=40` only in `hook-paths.sh`; no `resolve_links` outside `.planning` |
| 6 | Every existing case keeps its name and result; the CLAUDE.md hook asks below a directory that cannot be entered | VERIFIED | Sorted case names, base against HEAD: merge identical; CLAUDE.md gains only the one new case; edit loses only the three cases moved to the protocol test. No `run_case`, `copy_case` or `check` line of an existing case changed. The unenterable directory was run: base gives no decision, HEAD asks. See Warning 1 for further stricter answers |
| 7 | No hook answers allow; every failure before or after the libraries load asks | VERIFIED | `hook_answer` is called with `ask` or `deny` only. `exit 3` planted after `install_fail_closed` in the edit and merge hooks gave an ask naming status 3; the CLAUDE.md case for it passes. See Warning 2 for test coverage |
| 8 | No tracked file outside `.planning` cites the old file; ADR-0015 and the todo follow; lint and Gradle checks pass | VERIFIED | `git grep hook-common -- . ':!.planning'` finds nothing; ADR-0015 diff and todo Outcome read; lint and Gradle below |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`gsd-tools query verify.artifacts`: 9/9 passed. `verify.key-links`: 7/7 verified. All shared files are used by the
hooks. `test-hook-protocol.sh` is mode 100755 and tracked, so the `shell-tests-and-isolation` step runs it in CI.

### Behavioral Spot-Checks

The four tests ran with `/bin/bash` under `env -i` (`PATH=/usr/bin:/bin`, temporary `HOME` and `TMPDIR`, git
isolation pair).

| Check | Result |
|-------|--------|
| `test-ask-governed-edit.sh` | 63 passed, 0 failed (base 66) |
| `test-ask-governed-merge.sh` | 169 passed, 0 failed (base 169) |
| `test-deny-claude-md-managed-edit.sh` | 67 passed, 0 failed (base 66) |
| `test-hook-protocol.sh` | 43 passed, 0 failed |
| `mise x -- scripts/lint.sh` | exit 0: 18 steps passed, 0 failed, 0 skipped, 0 partial |
| `mise x -- ./gradlew checkClaudeAskRules checkAdrs spotlessCheck --console=plain` | BUILD SUCCESSFUL |

### Planted Mutations (scratch copies outside the repository)

| Mutation | Caught by |
|----------|-----------|
| Merge hook: `governed-hook.sh` sourced after the guard, its functions dropped from `declare -F` | 2 load rows fail |
| Edit hook: the same with `governed-paths.sh` | 2 load rows fail |
| `declare -F` removed from the merge, edit, CLAUDE.md hook | 4, 5, 2 load rows fail |
| Edit hook copy answers `allow` | copy case and 2 load rows fail |
| Merge hook copy without `exit 0` | copy case and 2 load rows fail |
| CLAUDE.md hook copy with one added space | copy case fails |
| Protocol EXIT trap disabled | 4 protocol cases fail |
| Protocol answers nothing without jq | 2 protocol cases fail |
| `install_fail_closed` removed from the CLAUDE.md hook | 2 cases of its test fail |
| `install_fail_closed` removed from the edit or the merge hook | **no test fails** (also so at the base) |

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AIDEV-08 | SATISFIED | The governance hooks still ask for governed edits and merges; their cases pass |
| CICD-08 | SATISFIED | Lint passes, the new test is run by the lint step |
| DOC-03 | SATISFIED | ADR-0015 records the files, with a dated update note |

### The Reported Deviation (ADR line width)

The executor's claim is correct. At `b4303b58`, ADR-0015 already had 14 lines over 120 characters (121 to 123), for
example lines 22, 91, 143, 151 and 211. No added line of the diff is over 120. `.editorconfig-checker.json` disables
`MaxLineLength`, and lint and `spotlessCheck` pass. Running the gate on added lines only is the right reading: the
gate's premise was wrong, and no rule of the repository was skipped.

### Anti-Patterns and Warnings

No `TBD`, `FIXME`, `XXX`, `TODO` or `shellcheck disable` marker in the changed scripts and the ADR (the only `XXX`
matches are `mktemp` templates). No blocker.

1. **WARNING, the record of the stricter answers is incomplete.** The plan and the todo Outcome name one changed answer
   of the CLAUDE.md hook (the unenterable directory). `physical_path` also normalises the path through `lexical_path`,
   so the hook now **denies** where the base gave no decision for a managed-section change addressed as
   `p/CLAUDE.md/`, `p/CLAUDE.md/.`, `p/CLAUDE.md/x/..`, `p/nope/../CLAUDE.md`, or through a link whose target is
   `nope/../CLAUDE.md`. Compared over 25 path shapes with Edit and Write, every difference was stricter than the base;
   none was looser. No case pins these. Fix: one sentence in the todo Outcome.
2. **WARNING, pre-existing test gap.** Removing `install_fail_closed` from `ask-governed-edit.sh` or
   `ask-governed-merge.sh` fails no test, neither at the base nor now. The code is correct today. A case per hook, like
   the CLAUDE.md hook's early-exit copy, would close it.
3. **WARNING, stale state entry.** `.planning/STATE.md:234` still links the todo under `todos/pending/`, which moved to
   `completed/`. The plan leaves `STATE.md` to the orchestrator, which has to drop the entry.

Info: in the ADR-0015 "Shared code" bullet, "the library lies under the same governed `scripts/governance/**`" now
follows a sentence about three other files, so "the library" no longer points clearly at `governed-paths.sh`. The
task's commits carry `Co-Authored-By: Claude Sonnet 5.6`, the executor's model; not a gap.

### Human Verification Required

None.

---

_Verified: 2026-12-23T09:35:00Z_
_Verifier: Claude (gsd-verifier)_
