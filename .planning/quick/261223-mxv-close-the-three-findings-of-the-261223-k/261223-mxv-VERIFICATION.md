---
phase: quick-261223-mxv
verified: 2026-12-23T11:24:33Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".planning/quick/261223-mxv-close-the-three-findings-of-the-261223-k/261223-mxv-PLAN.md"
  - ".planning/quick/261223-mxv-close-the-three-findings-of-the-261223-k/261223-mxv-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md"
  - "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
  - "scripts/governance/deny-claude-md-managed-edit.sh"
  - "scripts/governance/test-ask-governed-edit.sh"
  - "scripts/governance/test-ask-governed-merge.sh"
covered_digest: "v4:sha256:0e3d0b186b799f7dffbf216592943e0ba38c30ca2a37cd366be8b2279e2cff09"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 261223-mxv Verification Report

**Task goal:** close the three findings of the 261223-ksx verification.
**Verified:** 2026-12-23T11:24:33Z, head `eedde93f`, plan base `e53477b2`, comparison base `b4303b58`
**Status:** passed
**Re-verification:** No (initial verification)

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Removing `install_fail_closed` from either governance hook fails that hook's test on the new case alone | VERIFIED | Task 1 block: planted deletion in scratch git trees, one FAIL each. Own second plant (line commented out): edit 63 passed, 1 failed; merge 169 passed, 1 failed; the failing case is "a copy that exits early asks and names the status" |
| 2 | Under `env -i` the four hook tests pass 64, 170, 67 and 43, the earlier edit and merge names unchanged | VERIFIED | Task 1 block: every gate passed, name checksums included |
| 3 | The 754-pair comparison invariants hold against `b4303b58` | VERIFIED | Task 3 comparison re-run: 754 pairs, 92 changed, all of the CLAUDE.md hook, all on the R and L shapes; invariants 1 to 5 passed; no answer allows. Changes: 45 none to ask, 29 none to deny, 15 deny to ask, 3 deny to none |
| 4 | The todo Outcome names every changed answer of the CLAUDE.md hook by cause and no longer claims a single stricter answer | VERIFIED | Outcome holds target texts D and E word for word. An own probe with further path shapes and 13 non-path inputs found no third cause. One wording limit of the second cause is under Notes |
| 5 | The hook header and the unresolvable-path reason match `physical_path`; no decision changes | VERIFIED | Diff `e53477b2..HEAD` changes only the header comment and the reason text; Task 2 block passed, the ask below a mode 000 directory included |
| 6 | The "Shared code" bullet of ADR-0015 names `governed-paths.sh` | VERIFIED | The bullet reads "`governed-paths.sh` lies under the same governed `scripts/governance/**`"; the file is governed by that glob and sourced by `check-pr.sh`; `checkAdrs` passed |
| 7 | Lint, `checkAdrs`, `spotlessCheck` and the two architecture suites pass; the commits touch only the five planned files | VERIFIED | Task 3 block: full `mise x -- scripts/lint.sh` ending `0 failed, 0 skipped, 0 partial`, Gradle successful, file list equal to the plan's, `STATE.md` in no commit |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 5 of 5 passed. `verify.key-links`: 4 of 4 verified. The two new test cases run in the tests
(truths 1 and 2), and `physical_path TARGET` with the new reason runs in the hook (truth 5).

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Four hook tests, planted removals, lint subset, `spotlessCheck` | Task 1 verify block with `/bin/bash` | `verify: every gate passed` | PASS |
| Header and reason of the CLAUDE.md hook | Task 2 verify block with `/bin/bash` | `verify: every gate passed` | PASS |
| Answer comparison, texts, full lint, Gradle checks | Task 3 verify block with `/bin/bash` | `verify: every gate passed` | PASS |

The blocks were extracted from the plan and run with their temporary directories moved into the session scratchpad.
The Task 3 copy also saved the answer pairs for the counts above. No gate was changed.

### Probe Execution

None declared. Step skipped.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AIDEV-08 | SATISFIED | Each governance hook's fail-closed trap is pinned by a case (truth 1) |
| CICD-08 | SATISFIED | The changed scripts pass the full lint (truth 7) |
| DOC-03 | SATISFIED | ADR-0015 names the file (truth 6); the todo records the changed answers (truth 4) |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `PLACEHOLDER` marker in the five changed files.

## Accepted Open Point

T-261223-mxv-03: no test pins the deny for an Edit addressed as `nope/../CLAUDE.md` that changes a managed section.
HEAD denies it, and `test-deny-claude-md-managed-edit.sh` holds no case with `nope`. The plan accepts it as outside the
three findings. It is not a gap.

## Notes for the Author (not gaps)

1. **"Below one" is narrower than the second cause.** The Outcome says the hook asks for every call on a file below a
   directory that cannot be entered. `locked/../CLAUDE.md` (through the directory and out again) and `locked/` or
   `locked/.` (the directory itself) also changed, from no decision or deny to ask. The cause is the one the Outcome
   names, and the answer is always ask. "A path whose existing part enters such a directory" would describe it.
2. **The converse spelling does not ask.** `nope/../locked/CLAUDE.md` is below `locked` only after `..` is applied, and
   HEAD judges it by its new content alone, as `b4303b58` did. The answer is unchanged.
3. **Older than this branch's change.** `nope/../alias.md`, where `alias.md` links to `CLAUDE.md`, gets no decision for
   a section change at `b4303b58` and at HEAD, because a link that appears only after `..` is applied is not followed.
   Whether Claude Code writes through such a path was not checked. The header's "symbolic links followed" is slightly
   wider than the code. Outside the three findings.

---

_Verified: 2026-12-23T11:24:33Z_
_Verifier: Claude (gsd-verifier)_
