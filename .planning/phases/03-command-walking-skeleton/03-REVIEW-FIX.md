---
phase: 03-command-walking-skeleton
fixed_at: 2026-11-30T19:00:00Z
review_path: .planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 7
fixed: 7
skipped: 0
status: all_fixed
---

# Phase 3: Code Review Fix Report

**Fixed at:** 2026-11-30T19:00:00Z
**Source review:** .planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**
- Findings in scope: 7
- Fixed: 7
- Skipped: 0

**Verification environment:** the fixes were edited, verified and committed in an isolated git worktree
(`.claude/worktrees/rf-03-...`, removed afterwards) through `mise x -- ./gradlew --offline`. The branch was then
fast-forwarded, so the commits below are on `gsd/phase-03-command-walking-skeleton`. Gates run per fix:
`:tooling:architecture:architectureTest` (the full suite ran once at the end, all green), `:contracts-kernel:test`
(`Version7UuidGeneratorTest`, 8 tests), `spotlessCheck`, `vale` and `typos` on the ADR. Every gate is reproducible from
the main checkout.

## Fixed Issues

### WR-01: `RANDOM_UUID_CALL` can be bypassed through the `Uuid.Companion` spelling

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`
**Commit:** 5b970d5
**Applied fix:** The regex accepts an optional `Companion` segment between `Uuid.` and `random` / `generateV4`, which
also catches the import `kotlin.uuid.Uuid.Companion.random`. The reviewer's extra import alternative was dropped as
redundant, because the first alternative already matches the import text. The probe source gained
`Uuid.Companion.random()` and `import kotlin.uuid.Uuid.Companion.generateV4`, and `PROBED_UUID_FACTORIES` went from 6 to 8.

### WR-02: `IDENTIFIER_FACTORY_SUPERTYPE` matches any constructor call after a comma, and its KDoc claims otherwise

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`
**Commit:** 6f9f747
**Applied fix:** The regex is anchored to a `class` or `object` header: `(?<!::)\b(?:class|object)\b[^{=]*?[:,]\s*[\w.]*IdentifierFactory\s*\(`.
The `(?<!::)` lookbehind keeps `Foo::class, UuidGeneratorIdentifierFactory()` in call arguments from matching. The KDoc
was corrected and states that a `typealias` is not followed. The probe gained `listOf(first, UuidGeneratorIdentifierFactory())`
and `register(Named::class, UuidGeneratorIdentifierFactory())`, neither of which is counted (`PROBED_SUBCLASSES` stays 4).
Status: fixed, requires human verification (regex logic; the probe test and the real scope pass, but the pattern is
name-based, not resolved-type-based, as before).

### WR-03: ADR states that `unguessable()` is lock-free; JUG's generator takes a lock

**Files modified:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** 5df682e
**Applied fix:** The design bullet now says `unguessable()` "adds no lock of its own beyond the one inside JUG", and the
Consequences bullet says both operations take a lock (`timeOrdered()` its own, both the one inside JUG), each held for
microseconds. The claim about JUG internals comes from the review and was not re-derived from the JUG source.

### IN-01: "74 random bits" is 73 for `timeOrdered()`

**Files modified:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt`, `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** 704c98a
**Applied fix:** The KDoc and the ADR design bullet say that `timeOrdered()` has 73 usable random bits because JUG
clears one for the counter carry. The structural "74 random bits" of the version 7 layout and the `unguessable()` figure
in the ADR stay. The Kotlin KDoc was re-wrapped by `spotlessApply`.

### IN-02: The generator exemption is by file name only

**Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`
**Commit:** 73be75a
**Applied fix:** `DEFAULT_GENERATOR_FILE` became `DEFAULT_GENERATOR_PATH` (the kernel's relative path). The JUG rule
exempts a file only when `ArchitectureScopes.relativePath(it.path)` equals it, and the scope test asserts that exact
path is in the production scope. The test KDoc says the exemption is by path.

### IN-03: "whatever the wall clock does" overpromises; a forward clock jump persists

**Files modified:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt`, `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** 16dfefb
**Applied fix:** `MonotonicVersion7Source` locks on a private `lock = Any()` instead of `this`. The KDoc gained a
sentence that a forward-jumping reading stays until the clock catches up, and the ADR Consequences gained a "Bad,
because" bullet on the timestamp running ahead of the wall clock, with order holding within one process only.
`Version7UuidGeneratorTest` (8 tests) passes with the new lock object.

### IN-04: ADR describes the pre-lock design in two places

**Files modified:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`
**Commit:** ebba55b
**Applied fix:** The design bullet names `MonotonicVersion7Source` as the wrapper around
`Generators.timeBasedEpochGenerator()` and points to the lock bullet. The Consequences line says
`IdentifierArchitectureTest` "guards the single subclass".

---

_Fixed: 2026-11-30T19:00:00Z_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
