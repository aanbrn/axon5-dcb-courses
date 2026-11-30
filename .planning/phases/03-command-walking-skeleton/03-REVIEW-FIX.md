---
phase: 03-command-walking-skeleton
fixed_at: 2026-11-30T21:30:00Z
review_path: .planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 5
fixed: 5
skipped: 0
status: all_fixed
---

# Phase 3: Code Review Fix Report

**Fixed at:** 2026-11-30T21:30:00Z
**Source review:** .planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**
- Findings in scope: 5 (WR-04, WR-05, IN-10, IN-11, IN-12)
- Fixed: 5
- Skipped: 0

**Verification environment:** the fixes were edited, verified and committed in an isolated git worktree
(`.claude/worktrees/rf-03-...`, removed afterwards) through `mise x -- ./gradlew --offline`. The branch was then
fast-forwarded, so the commits below are on `gsd/phase-03-command-walking-skeleton`. Gates run: `spotlessApply` and
`spotlessCheck`; `:tooling:architecture:architectureTest` (WR-04, IN-11, IN-12; the full suite was green after IN-11 and
the `IdentifierArchitectureTest` class after IN-12); `:contracts-kernel:test` and
`:command-service:test --tests '*UuidGeneratorIdentifierFactoryTest*'` (IN-11); `typos` and `vale` on the changed
Markdown files (WR-05, IN-10, IN-12). The integration and component suites were not run; no production code changed.
Every gate is reproducible from the main checkout.

## Fixed Issues

### WR-04: `IDENTIFIER_FACTORY_SUPERTYPE` misses a second `IdentifierFactory` whose header contains `=`

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`
**Commit:** 0f2761a
**Applied fix:** The regex stays name-based, but it now runs over the masked code with every parenthesised group
emptied, innermost first (`withoutArguments`). A default value or an annotation argument in a class header can no
longer stop the header scan on `=` or `{`, and the arguments of an ordinary call are not seen either. This was chosen
over the Konsist declaration model because the rule must also see anonymous `object : IdentifierFactory()` expressions
and the existing probe design is regex-based. Two probes were added that were missed before (`class Seeded(val seed: Long = 1L) : IdentifierFactory()`
and `class Annotated(@Named(name = "x") val value: Int) : IdentifierFactory()`), plus a negative probe
(`class Defaulted(val factory: IdentifierFactory = UuidGeneratorIdentifierFactory())`), and `PROBED_SUBCLASSES` went from
4 to 6. The test over the real production scope still finds exactly the project factory.
Status: fixed, requires human verification (regex logic; the probes and the real scope pass, but the rule remains
name-based, not resolved-type-based).

### WR-05: Upstream records state that the comments are "not posted" while the same records say they are published

**Files modified:** `docs/upstream/0003-remote-conflict-classification.md`, `docs/upstream/0018-command-execution-exception-nullable-cause.md`
**Commit:** 647b592
**Applied fix:** The three present-tense sentences were rewritten in the past tense and point at the heading of the
draft, which names the posted comment. The UP-0018 status paragraph is dated "before the comment below was posted", and
"is its only comment" became "was its only comment". The point-in-time history stays.

### IN-10: `register-student.md` omits the `idempotency-key-reused` row that every other slice page lists

**Files modified:** `docs/event-model/register-student.md`
**Commit:** 36d2aea
**Applied fix:** Added the `idempotency-key-reused` row with "IDEM-01; every command shares this code" (the table was
re-aligned by Prettier). The related tests now name `RegisterStudentIntegrationTest` (tagged `STUD-01`) and
`IdempotencyIntegrationTest` (tagged `IDEM-01`, `IDEM-02` and `STUD-01`, checked against the test source).

### IN-11: The UUIDv7 checks and the thread helper are repeated across tests

**Files modified:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt` (new), `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt`, `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt`, `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedIdTest.kt`, `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt`, `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt`
**Commit:** 2bb68bd
**Applied fix:** `inParallel(threads, task)` moved to the kernel's `testFixtures` (a new file, as the review asked) and is
used by `Version7UuidGeneratorTest`, `UuidGeneratorIdentifierFactoryTest` and `TypeIdPropertyTest`, which no longer
builds its own pool. The untagged `TypedIdTest."a random ID is a version 7 UUID"` and the redundant
`IdempotencyKey.random() shouldNotBe IdempotencyKey.random()` line were deleted, with the imports that became unused.
Kernel tests (all green) and `UuidGeneratorIdentifierFactoryTest` (5 tests) pass.

### IN-12: The identifier rules block version 4 and 3 factories only, so the "one source" claim has unguarded routes

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`, `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** fe2aaeb
**Applied fix:** Both of the review's alternatives were combined where cheap. `RANDOM_UUID_CALL` now also matches
`Uuid.generateV7` (no allowance was needed, because production uses nothing from `kotlin.uuid`) and an import of
`kotlin.uuid.Uuid` under another name. The two probe sources gained one case each (`PROBED_UUID_FACTORIES` 8 to 10),
the rule tests were renamed from "version 4 or version 3 UUID factory" to "UUID factory other than the default
generator", and the KDoc and the Confirmation bullet of ADR-0025 say that a UUID built from raw bits and a Java source
file are not covered and are left to review.
Status: fixed, requires human verification (the rule's scope and wording were widened; the reviewer should confirm the
intended boundary of what is "left to review").

## Earlier pass (retained for the record)

The first iteration of this phase fixed WR-01, WR-02, WR-03 and IN-01 to IN-04 of the earlier review passes, in the
commits 5b970d5, 6f9f747, 5df682e, 704c98a, 73be75a, 16dfefb and ebba55b. Their details are in the git history and in
`03-REVIEW-DISPOSITION.md`.

## Notes for the orchestrator

- The `gsd-tools query commit` verb creates the commit without a body, so each commit message was amended in the
  worktree to carry the `Co-Authored-By` trailer. The five commits are not pushed.
- `03-REVIEW-DISPOSITION.md` still lists WR-04, WR-05 and IN-10 to IN-12 as `open`; the orchestrator should update it.

---

_Fixed: 2026-11-30T21:30:00Z_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
