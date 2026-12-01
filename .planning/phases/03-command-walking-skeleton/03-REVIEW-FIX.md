---
phase: 03-command-walking-skeleton
fixed_at: 2026-12-01T11:10:00Z
review_path: .planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 1
fixed: 1
skipped: 0
status: all_fixed
---

# Phase 3: Code Review Fix Report

**Fixed at:** 2026-12-01
**Source review:** .planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**

- Findings in scope: 1
- Fixed: 1
- Skipped: 0

The four Info findings (IN-38 to IN-41) are out of scope for `critical_warning` and remain in REVIEW.md.

## Fixed Issues

### WR-24: Base comparison false-FAILs `rest-of-context-unchanged` when the base is already in the new shape

**Files modified:** `scripts/adr/shape-check.sh`, `scripts/adr/test-shape-check.sh`
**Commit:** d104b27
**Applied fix:** `context_rest_then` in `shape-check.sh` now skips the `### In this project` line when it reads the
base, as `context_rest_now` does, so a base in the new shape no longer differs by that heading. The interface is
unchanged. A comment in the script and the header comments of both files state that the base may be in either shape.
`test-shape-check.sh` gains a case with a new-shape base: a commit of the `rewritten` ADR is the base, a reworded
subsection with a bumped date passes with nine PASS lines, and a changed bullet under `### In this project` fails only
`rest-of-context-unchanged`. Status: fixed (a logic fix of a gate script; the new self-test cases cover both
directions, so no separate human check is needed beyond the usual review).

## Verification

Gates ran in the isolated worktree `.claude/worktrees/rf-03-92015-1796098084` (branch `gsd/reviewfix-03-92015`), on the
content of commit d104b27, and the worktree was fast-forwarded into `gsd/phase-03-command-walking-skeleton` afterwards.

- Old script against the new self-test: `bash scripts/adr/test-shape-check.sh` with the pre-fix `shape-check.sh`:
  `70 passed, 2 failed`. The two failures are the new-shape-base cases "subsection reworded: passes" (and its nine
  PASS lines check), so the new case fails against the old script.
- `bash scripts/adr/test-shape-check.sh`: `72 passed, 0 failed`. Same under `/bin/bash` (3.2).
- `bash scripts/adr/test-reader-test.sh`: `61 passed, 0 failed`. The LLM reader test was not run.
- `mise x -- shellcheck scripts/adr/*.sh`: clean.
- `mise x -- shfmt -d scripts/adr/*.sh`: clean.
- `mise x -- editorconfig-checker scripts/adr/*.sh`: clean.
- `scripts/adr/shape-check.sh <ADR> 2fa353d` for ADR-0020, 0021, 0022, 0023, 0024 and 0026: `shape: PASS` for all six.
- `scripts/adr/shape-check.sh docs/adr/0020-decision-records-as-diagnostic-events.md eadc38f^`: `shape: PASS` (was
  `FAIL rest-of-context-unchanged`).
- `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain`: `BUILD SUCCESSFUL`.
- Pre-commit hook (lefthook: format, gitleaks, reuse, typos, shellcheck): passed on the commit.
- No Kotlin or Gradle file changed, so no module check, coverage rule or Qodana run applies. `docs/adr/` and `tooling/`
  are untouched, so the architecture suite was not run.

---

_Fixed: 2026-12-01_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
