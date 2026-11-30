---
phase: 03-command-walking-skeleton
fixed_at: 2026-11-30T22:10:00+07:00
review_path: /Users/afanasyev/Development/axon5-dcb-courses/.planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 3
fixed: 3
skipped: 0
status: all_fixed
---

# Phase 03: Code Review Fix Report

**Fixed at:** 2026-11-30T22:10:00+07:00
**Source review:** /Users/afanasyev/Development/axon5-dcb-courses/.planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**
- Findings in scope: 3
- Fixed: 3
- Skipped: 0

Scope was `critical_warning`. WR-10 carries `**Category:** necessity`, so it is out of scope for this scope and was
left untouched; it remains in REVIEW.md (a necessity fix removes code and is a decision for the human). Info findings
IN-16 to IN-19 are out of scope too.

Verification ran in the isolated worktree (`.claude/worktrees/rf-03-...`), not in the main checkout. Tier 2 was
`./gradlew :tooling:architecture:architectureTest --tests '*IdentifierArchitectureTest*'` (passed, with the new probe
case) and `./gradlew :contracts-kernel:test --tests '*Version7UuidGeneratorTest*'` (passed, which compiles and runs the
`inParallel` fixture).

## Fixed Issues

### WR-08: `withoutArguments` does not empty nested parenthesised groups, so a second `IdentifierFactory` with a call in a default parameter is missed

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`
**Commit:** 3200489
**Applied fix:** Replaced the repeated-regex loop with a depth-tracking pass that keeps the outermost parentheses and
drops everything nested in them. Removed `INNERMOST_PARENTHESES`, added the probe
`class Clocked(val clock: Clock = Clock.systemUTC()) : IdentifierFactory()` and raised `PROBED_SUBCLASSES` to 7. The
KDoc of `withoutArguments` and of `IDENTIFIER_FACTORY_SUPERTYPE` now describes the depth-based behaviour. A formatter
hook reflowed one KDoc paragraph during the commit; the commit contains the reflowed text.
Status: fixed (logic change, the architecture test passes with the new probe; a human may want to confirm the rule).

### WR-09: `inParallel` returns without error when a worker survives the shutdown of a failed call, contradicting its KDoc

**Files modified:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt`
**Commit:** 724fb0c
**Applied fix:** `awaitTermination` is wrapped to catch `InterruptedException`, restore the interrupt flag and count as
not terminated. On a failed call a surviving worker is attached as a suppressed `IllegalStateException`. The
success-path `check(terminated)` is kept as it was, because it is the subject of the out-of-scope necessity finding
WR-10 and removing it is a decision for the human. The KDoc now says what holds on each path.
Status: fixed: requires human verification (logic change in the shutdown handling).

### WR-11: `inParallel` waits for the results without a bound, so a deadlock turns a regression into a hanging build

**Files modified:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt`
**Commit:** e272027
**Applied fix:** `it.get()` became `it.get(TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS)` with a new constant of 60 seconds;
the `TimeoutException` reaches the generic `Throwable` branch, so the pool is still shut down. The KDoc documents the
bound.
Status: fixed: requires human verification (the 60-second bound is a choice of the fixer; the review named no value).

---

_Fixed: 2026-11-30T22:10:00+07:00_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
