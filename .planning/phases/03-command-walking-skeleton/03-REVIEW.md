---
phase: 03-command-walking-skeleton
reviewed: 2026-11-30T00:00:00Z
depth: standard
files_reviewed: 4
files_reviewed_list:
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
findings:
  critical: 0
  warning: 3
  info: 4
  total: 7
  necessity: 0
status: issues_found
---

# Phase 03: Code Review Report

**Reviewed:** 2026-11-30
**Depth:** standard
**Files Reviewed:** 4
**Status:** issues_found

## Summary

The monotonic source is correct against JUG 5.2.0 (`TimeBasedEpochGenerator.construct` takes an internal lock, counts
when the timestamp equals its last one and redraws otherwise). Because `MonotonicVersion7Source` never hands JUG a
timestamp below its last, the "restart with older bits" path is closed, and the overflow guard in JUG cannot be reached
in practice. The kernel tests are sound: no test returns a value, the clock-stepping tests are deterministic, the
ticket-under-lock test orders draws correctly, and JUnit parallel execution is not configured, so the neighbour tests do
not interleave.

No blockers. The findings are: two holes in the architecture rules (a bypass of the version 4 rule and a false-positive
shape of the `IdentifierFactory` rule), a factually wrong "lock-free" claim in the ADR, and several documentation
accuracy points. Necessity was not assessed beyond what the review surfaced; no necessity findings.

## Warnings

### WR-01: `RANDOM_UUID_CALL` can be bypassed through the `Uuid.Companion` spelling

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:178-179`
**Issue:** The regex `\bUuid\s*\.\s*(?:random|generateV4)\b` requires `random` or `generateV4` to follow `Uuid.` directly.
`Uuid.Companion.random()` is valid Kotlin and yields a version 4 UUID, but does not match. The import form
`import kotlin.uuid.Uuid.Companion.random` followed by a bare `random()` does not match either (the other imported
spelling, `import java.util.UUID.randomUUID`, is caught because the rule matches the bare name `randomUUID`). The KDoc
of the test says these rules "fail the build" on the Kotlin factories, and WR-02 of the earlier fix round was meant to
close the bypasses, so this is a remaining gap in a guard whose whole value is completeness. The probe test
(`PROBED_UUID_FACTORIES = 6`) has no case for it.
**Fix:**
```kotlin
val RANDOM_UUID_CALL =
    Regex(
        "\\brandomUUID\\b|\\bnameUUIDFromBytes\\b" +
            "|\\bUuid\\s*\\.\\s*(?:Companion\\s*\\.\\s*)?(?:random|generateV4)\\b" +
            "|\\bimport\\s+kotlin\\.uuid\\.Uuid\\.Companion\\.(?:random|generateV4)\\b",
    )
```
Add `Uuid.Companion.random()` and the Companion import to the probe source and raise `PROBED_UUID_FACTORIES`.

### WR-02: `IDENTIFIER_FACTORY_SUPERTYPE` matches any constructor call after a comma, and its KDoc claims otherwise

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:184-188`
**Issue:** The KDoc says a colon or comma "is the only place such a call can stand for a subclass". The converse is not
true: the comma also precedes ordinary call arguments, so `listOf(first, UuidGeneratorIdentifierFactory())` or
`register(name, UuidGeneratorIdentifierFactory())` in any production file (a Spring configuration, a test-support
helper in `main`) is counted as a subclass and fails the "exactly one class extends IdentifierFactory" test with a
message about subclasses. The probe test only covers `=`-position uses, so it hides this. The regex also does not check
that the name resolves to Axon's type (any `FooIdentifierFactory` from another library matches), and a `typealias`
bypasses it. The rule's failure mode today is a false positive, which pushes a future maintainer to loosen it.
**Fix:** Anchor the match to a class or object header instead of a bare separator, for example
`(?:\\bclass\\s+\\w+[^{=]*?|\\bobject\\s*\\w*\\s*)[:,]\\s*[\\w.]*IdentifierFactory\\s*\\(` with `DOT_MATCHES_ALL` off, or
use Konsist's `KoClassDeclaration.parents()` / `objects()` over the `KoFileDeclaration` so that supertypes are read from
the declaration. Add a probe line `val list = listOf(a, UuidGeneratorIdentifierFactory())` that must not be counted, and
correct the KDoc.

### WR-03: ADR states that `unguessable()` is lock-free; JUG's generator takes a lock

**File:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:129`
**Issue:** "`unguessable()` promises no order and stays lock-free." In JUG 5.2.0, `TimeBasedEpochRandomGenerator.construct`
wraps `_random.nextBytes(_lastEntropy)` in a `ReentrantLock`, over a single shared `_lastEntropy` array. So
`unguessable()` serializes every draw of the process too, behind a `SecureRandom`. The statement is a stated fact of an
accepted ADR, and the Consequences line "Bad, because `timeOrdered()` takes a lock" implies the other operation does
not. The kernel KDoc phrase "needs no such lock of its own" is accurate, the ADR phrase is not.
**Fix:** Reword to "`unguessable()` promises no order, so it adds no lock of its own beyond the one inside JUG", and in
Consequences say that both operations serialize the draws of one process for microseconds.

## Info

### IN-01: "74 random bits" is 73 for `timeOrdered()`

**File:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt:10-13`
(also ADR line 118)
**Issue:** JUG 5.2.0 executes `_lastEntropy[0] &= 0x01` after drawing the entropy, to leave headroom for the counter
carry. The first draw of a millisecond therefore carries 73 random bits, not 74. `unguessable()` does carry 74. The KDoc
and the ADR describe "draws the 74 bits once per millisecond". The security argument is unaffected (only `unguessable()`
serves keys), but the number is wrong for the operation it is attached to.
**Fix:** Say "the 73 usable random bits (JUG clears one for the counter carry)" for `timeOrdered()`, or drop the number
for that operation.

### IN-02: The generator exemption is by file name only

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:59`
**Issue:** `.filter { it.nameWithExtension != DEFAULT_GENERATOR_FILE }` exempts every production file called
`Version7UuidGenerator.kt` in any module and package. A copy in another module would be allowed to import JUG, which
defeats "stays the only one".
**Fix:** Compare `ArchitectureScopes.relativePath(it.path)` with the kernel path, or also assert in the scope test that
exactly one production file has that name.

### IN-03: "whatever the wall clock does" overpromises; a forward clock jump persists

**File:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt:20-25,
47-50`
**Issue:** `lastMillis = maxOf(currentMillis(), lastMillis)` keeps the order after a backward step, by design, but it
also means a single erroneous forward reading (a bad NTP step, a VM resume with a wrong clock) pins every later UUID of
the process to the future timestamp until real time catches up or the process restarts, and the order across the
restart is not kept at all. The KDoc and the ADR present the contract as holding "whatever the wall clock does" and list
no downside. The trade-off is reasonable, but it is a decision that belongs in the ADR's Consequences. Also,
`synchronized(this)` locks on an object that other code can lock on; a private lock object makes the guarantee
local.
**Fix:** Add a Consequences bullet ("the timestamp of a UUID can run ahead of the wall clock after a backward step or a
forward jump; order holds within a process only") and use `private val lock = Any()`.

### IN-04: ADR describes the pre-lock design in two places

**File:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:116-121,171-173`
**Issue:** The design bullet says `timeOrdered()` "uses `Generators.timeBasedEpochGenerator()`", while the code uses
`MonotonicVersion7Source` (named nowhere in the ADR) around it; the lock bullet two lines later corrects this, but the
first bullet reads as the implementation. Separately, the Consequences say `IdentifierArchitectureTest` "guards the
single registration", but the test guards the single subclass; the service-file registration is pinned by
`UuidGeneratorIdentifierFactoryTest` (as the Confirmation section says correctly).
**Fix:** Name `MonotonicVersion7Source` in the design bullet and say "guards the single subclass" in Consequences.

---

_Reviewed: 2026-11-30_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
