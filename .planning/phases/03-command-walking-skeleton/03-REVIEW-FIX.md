---
phase: 03-command-walking-skeleton
fixed_at: 2026-11-30T22:10:00Z
review_path: .planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 5
fixed: 5
skipped: 0
status: all_fixed
---

# Phase 3: Code Review Fix Report

**Fixed at:** 2026-11-30T22:10:00Z
**Source review:** .planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**
- Findings in scope: 5 (WR-06, WR-07, IN-13, IN-14, IN-15)
- Fixed: 5
- Skipped: 0

Verification ran in the isolated review-fix worktree (`.claude/worktrees/rf-03-*`), which was removed after the
fast-forward of the phase branch. The Gradle runs below are therefore not reproducible from that path, but they are from
the same commits that are now on `gsd/phase-03-command-walking-skeleton`.

## Fixed Issues

### WR-06: Identifier architecture rule misses `Uuid.generateV7NonMonotonicAt` and a `Uuid.Companion` alias

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`, `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** 2a6afc8
**Applied fix:** `RANDOM_UUID_CALL` now matches the whole `generateV7` family (`generateV7\w*`), the alias import of
`kotlin.uuid.Uuid.Companion`, and a `typealias` of `Uuid` (plain or fully qualified). The probe source gained
`generateV7NonMonotonicAt`, `import kotlin.uuid.Uuid.Companion as U` and `typealias Alias = Uuid`, and
`PROBED_UUID_FACTORIES` went from 10 to 13. The KDoc of the class and of the regex and the ADR-0025 Confirmation bullet
state the wider coverage. Verified with `:tooling:architecture:architectureTest --tests '*IdentifierArchitectureTest*'`
(7 tests, 0 failures). Status: fixed (regex logic, checked by the probe test; a reviewer may want to confirm the
`typealias` branch does not produce false positives in production sources, which the passing production-scope rule
shows for the current tree).

### WR-07: `inParallel` overstates its failure contract, and a failed run leaves workers drawing

**Files modified:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt`
**Commit:** 659acb9
**Applied fix:** Both remedies of the review were applied. A task failure is now unwrapped (`ExecutionException.cause`
is rethrown), so the KDoc promise that the exception itself is rethrown holds. `finally` calls `shutdownNow()` and then
`awaitTermination` (30 seconds), so no worker of a finished call keeps drawing from the shared generator. A stuck pool
fails the call with `check`, but only when the call has not failed already, so the first failure is never masked.
The KDoc was corrected accordingly. Verified with `:contracts-kernel:test` (all suites green, including the five tests
that use the fixture). Status: fixed: requires human verification (concurrency and failure-path semantics are not
exercised by a test).

### IN-13: `register-student.md` lists `idempotency-key-reused` but never mentions the idempotency criterion of the boundary

**Files modified:** `docs/event-model/register-student.md`
**Commit:** 2f7b3a0
**Applied fix:** Added the `create-course.md` sentence about the idempotency criterion (ADR-0021) to the Consistency
boundary section, and qualified example 4 as the boundary of the decision model, with the command service adding the
idempotency criterion on top.

### IN-14: ADR-0025 does not record that an idempotency key now has 74 random bits and carries its creation time

**Files modified:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** d114314
**Applied fix:** Added a "Bad, because" Consequence: a UUIDv7 key has 74 unpredictable bits instead of 122 and shows its
creation time to every holder of the key; this stays far from guessable and the key is not a credential (AR-03-03).

### IN-15: UP-0003 does not name the marker in `CommandServiceConfigurationEnhancer.kt` where it lists the marker sites

**Files modified:** `docs/upstream/0003-remote-conflict-classification.md`
**Commit:** 23ffb83
**Applied fix:** The enhancer entry of the Workaround list now reads "the registration of the retrying command bus, with
the `UPSTREAM: UP-0003` marker for the retry placement".

---

_Fixed: 2026-11-30T22:10:00Z_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
