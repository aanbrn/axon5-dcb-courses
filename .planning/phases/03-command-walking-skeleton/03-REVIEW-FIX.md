---
phase: 03-command-walking-skeleton
fixed_at: 2026-11-30T17:20:00Z
review_path: .planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 3
fixed: 3
skipped: 0
status: all_fixed
---

# Phase 3: Code Review Fix Report

**Fixed at:** 2026-11-30
**Source review:** .planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**

- Findings in scope: 3 (the three warnings; scope `critical_warning`, so the six Info findings, including the
  necessity finding IN-23, remain in REVIEW.md)
- Fixed: 3
- Skipped: 0

## Fixed Issues

### WR-15: `inParallel` re-sets the interrupt flag before `awaitTermination`, so an interrupted call skips the wait and reports a false suppressed exception

**Files modified:**
`backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt`,
`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt` (new)
**Commit:** 9f6afb5
**Applied fix:** The `InterruptedException` paths now only record `interrupted = true`. The flag is restored after
`awaitTermination` has run, so the wait is no longer cut short and no false "ignored the shutdown" suppressed exception
is added. A new test, `InParallelTest`, interrupts the calling thread while four tasks block, and asserts that the call
throws the `InterruptedException`, carries no suppressed exception, returns only after all four workers ended, and
leaves the interrupt flag set. Against the old fixture the test failed in two of three reruns (it is timing dependent
there); against the fixed fixture it passes.

### WR-16: The skill tells agents that every non-zero Qodana exit means findings, but `scripts/qodana.sh` also exits 1 and 2 for launcher errors

**Files modified:** `.claude/skills/verify-touched-modules/SKILL.md`
**Commit:** d3950f7
**Applied fix:** Section 3 now says exit 0 is clean, exit 255 means findings (read `$QODANA_WORK_DIR/results`, fix at
the cause, commit, rerun), and any other exit is a launcher or Docker failure to be reported as `blocked`. The codes
were confirmed against the header of `scripts/qodana.sh`.

### WR-17: The skill contradicts itself on what a `build-logic` change requires

**Files modified:** `.claude/skills/verify-touched-modules/SKILL.md`
**Commit:** d39395c
**Applied fix:** Section 1 now says the regression-gate build applies "in addition to" the per-module checks, notes that
it excludes the TestKit suite and needs Docker. Section 2 requires `:build-logic:check` first and the regression-gate
build second for anything under `build-logic/`.

## Verification

All commands ran in the isolated worktree `.claude/worktrees/rf-03-79446-1796058388` (which has since been removed
after a fast-forward of `gsd/phase-03-command-walking-skeleton`). The Gradle results are not reproducible from the
worktree after teardown, but the commits are on the phase branch.

- `mise x -- ./gradlew :contracts-kernel:check :command-service:check :tooling:architecture:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`:
  BUILD SUCCESSFUL, run on the content of commit 9f6afb5 (the only commit that changes Kotlin).
- `mise x -- editorconfig-checker`: exit 0, on 9f6afb5 and again on d39395c.
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL on d39395c (the two skill commits changed
  Markdown only). `typos` on the skill: exit 0. Vale does not cover the skill file (0 files in scope).
- `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-rf03 scripts/qodana.sh`: exit 0, analysed committed HEAD
  d39395c (the launcher printed no problem count, exit 0 means zero problems).

## Notes

- `scripts/test-doctor.sh` was not rerun: no shell script, allow-list or policy file changed.
- The commit tool did not add the `Co-Authored-By` trailer, so each commit was amended once (before any push) to add it.

---

_Fixed: 2026-11-30_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
