---
phase: 03-command-walking-skeleton
fixed_at: 2026-11-30T16:30:00Z
review_path: .planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 2
fixed: 2
skipped: 0
status: all_fixed
---

# Phase 3: Code Review Fix Report

**Fixed at:** 2026-11-30T16:30:00Z
**Source review:** .planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**
- Findings in scope: 2
- Fixed: 2
- Skipped: 0

Scope was `critical_warning`, so the five Info findings (IN-01 to IN-05, including the necessity finding IN-05) were not
touched and remain in REVIEW.md.

## Fixed Issues

### WR-01: `timeOrdered()` violates its strict-ordering contract when the clock steps backwards

**Status:** fixed: requires human verification (logic fix)
**Files modified:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt`,
`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt`,
`docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commits:** 16cf8a6 (code and tests), 30dfa8d (ADR-0025 wording)
**Applied fix:** The review's sketch was adapted into a small internal class, `MonotonicVersion7Source`, that takes the
wall clock as a constructor argument. Under its own lock it keeps `lastMillis = max(clock, lastMillis)` and feeds that to
JUG's public `construct`. `Version7UuidGenerator.timeOrdered()` delegates to an instance over `System::currentTimeMillis`.
The class makes the clock injectable without touching the public `UuidGenerator` API (the JUG types stay in the file that
the architecture rule allows). Two tests were added: one with a regressing clock (`T, T, T-1, T-500, T+1`) that asserts
strictly increasing UUIDs and the clamped timestamps, and one with eight threads and a jittering clock that assigns a
ticket to each draw under the lock and asserts that UUIDs sorted by ticket (global order) are strictly increasing. The
ADR text now records the monotonic timestamp.

### WR-02: `IdentifierArchitectureTest` rules can be bypassed in ways that bring back version 4 UUIDs

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`,
`docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** 6cf65b0
**Applied fix:** `RANDOM_UUID_CALL` now matches `randomUUID` as a name (so `UUID::randomUUID` and imports are caught),
`nameUUIDFromBytes`, and `Uuid.random` / `Uuid.generateV4`. The `JUG_IMPORT` rule became `JUG_REFERENCE`, which matches
the `com.fasterxml.uuid` package in an import or fully qualified. Probe tests cover each new form (a method reference,
both Kotlin factories, the name-based factory, a fully qualified JUG call) and the near misses (`randomUuids`,
`Uuid.parse`, Jackson). KDoc and test names were updated, and the ADR-0025 verification line was reworded to match.

## Verification

Gates ran in an isolated git worktree, not in the main checkout, with `--offline`:
- `:contracts-kernel:test` passed (all kernel test classes, 0 failures; `Version7UuidGeneratorTest` ran 8 tests).
- `:tooling:architecture:architectureTest --tests '*IdentifierArchitectureTest*'` passed (7 tests).
- `spotlessKotlinCheck` and `detekt` for the changed source sets passed.
- The lefthook pre-commit hook (format, gitleaks, reuse, typos, vale) passed on each commit; the first WR-02 commit
  attempt failed Vale on "JDK's" in the ADR, so the sentence was reworded and recommitted.
- The root `spotlessCheck` could not run in the worktree (`shfmt` not on PATH, Node 24 active but `.nvmrc` requires 26);
  the Kotlin formatting check was run on its own instead.

The three commits were fast-forwarded onto `gsd/phase-03-command-walking-skeleton` and the worktree, temporary branch
and recovery sentinel were removed.

---

_Fixed: 2026-11-30T16:30:00Z_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
