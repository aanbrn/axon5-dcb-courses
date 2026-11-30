---
phase: 03-command-walking-skeleton
reviewed: 2026-11-30T00:00:00Z
depth: standard
files_reviewed: 11
files_reviewed_list:
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedIdTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - docs/event-model/register-student.md
  - docs/upstream/0003-remote-conflict-classification.md
  - docs/upstream/0018-command-execution-exception-nullable-cause.md
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
findings:
  critical: 0
  warning: 2
  info: 3
  total: 5
  necessity: 0
status: issues_found
---

# Phase 3: Code Review Report

**Reviewed:** 2026-11-30T00:00:00Z
**Depth:** standard
**Files Reviewed:** 11
**Status:** issues_found

## Summary

Reviewed the eleven files of the last fix round: the shared `inParallel` fixture and the five tests that now use it, the
widened identifier architecture rule, the ADR-0025 confirmation bullet, the register-student event-model page and the
two upstream records. Finding ids continue after WR-05 and IN-12 of the earlier passes.

The test refactor is sound on the success path: `inParallel` preserves the latch semantics of the three copies it
replaces, the removed tests are covered by surviving ones (`TypeIdPropertyTest` keeps the UUIDv7 check of a generated
course id, `IdempotencyKeyTest` keeps the pairwise-distinct check), and the doc claims I could check against the code
hold (the `idempotency-key-reused` code, the test files and their tags, the `UPSTREAM` marker sites, the UP-0018
constructor counts). Two defects remain. The widened architecture rule still lets one Kotlin UUIDv7 factory through,
although its KDoc and the ADR say it covers them. The shared fixture overstates its failure contract. No security issue
and no critical defect.

The ADR-0025 and the event-model Markdown were compared against `.editorconfig-checker.json` (`MaxLineLength` is
disabled), so the over-120-column lines in those files and the 131-column probe test name in
`IdentifierArchitectureTest.kt` (ktfmt cannot break a backtick name) are not findings.

## Warnings

### WR-06: Identifier architecture rule misses `Uuid.generateV7NonMonotonicAt` and a `Uuid.Companion` alias

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:221-226`
**Issue:** This round widened `RANDOM_UUID_CALL` to `Uuid.generateV7` and to an aliased `kotlin.uuid.Uuid` import, and
the KDoc (lines 20-25, 214-220) and ADR-0025 (Confirmation, `IdentifierArchitectureTest` bullet) now state that every
Kotlin UUID factory other than the default generator fails the build. That is not what the regex does:

- The alternation ends in `(?:random|generateV4|generateV7)\b`. `\b` needs a non-word character after `generateV7`, so
  `Uuid.generateV7NonMonotonicAt(instant)` does not match (the next character is `N`). That function exists in the
  project's Kotlin line: `javap` on `kotlin-stdlib-2.4.0.jar` lists `Uuid$Companion.generateV7NonMonotonicAt(Instant)`
  next to `random`, `generateV4` and `generateV7`. A production file calling it produces a time-ordered UUID outside
  `UuidGenerator`, with no monotonic guarantee and no relation to the generator's lock. The rule passes it silently,
  and the probe test (`PROBED_UUID_FACTORIES = 10`) never exercises the name, so nothing notices.
- The alias branch only matches `kotlin.uuid.Uuid as X`. `import kotlin.uuid.Uuid.Companion as U` followed by
  `U.random()`, and `typealias U = kotlin.uuid.Uuid`, hide every call from the other branches the same way the plain
  alias did.

The KDoc admits that the rule names factories and leaves raw-bit UUIDs to review, but it does not admit these gaps, and
it presents the Kotlin list as closed.

**Fix:** Match the `generateV7` family by prefix and cover the companion alias, and add both to the probe.

```kotlin
val RANDOM_UUID_CALL =
    Regex(
        "\\brandomUUID\\b|\\bnameUUIDFromBytes\\b" +
            "|\\bUuid\\s*\\.\\s*(?:Companion\\s*\\.\\s*)?(?:random|generateV4|generateV7\\w*)\\b" +
            "|\\bkotlin\\s*\\.\\s*uuid\\s*\\.\\s*Uuid(?:\\s*\\.\\s*Companion)?\\s+as\\b" +
            "|\\btypealias\\b[^=\\n]*=\\s*(?:kotlin\\s*\\.\\s*uuid\\s*\\.\\s*)?Uuid\\b",
    )
```

Probe additions: `fun v7At() = Uuid.generateV7NonMonotonicAt(now)`, `import kotlin.uuid.Uuid.Companion as U`, and
`typealias Id = Uuid`; raise `PROBED_UUID_FACTORIES` to match. Alternatively, state the remaining holes in the KDoc and
the ADR bullet as the existing "left to review" sentence does for raw bits.

### WR-07: `inParallel` overstates its failure contract, and a failed run leaves workers drawing

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:12-14, 33-37`
**Issue:** The KDoc promises "An exception of a task is rethrown by this call. The pool is shut down before the call
returns." Neither holds as written:

- `results.map { it.get() }` throws `java.util.concurrent.ExecutionException` with the task's exception as its cause,
  not the exception itself. A caller that follows the KDoc (`shouldThrow<IllegalStateException> { inParallel(..) { .. } }`)
  gets a failing test for the wrong reason.
- `pool.shutdownNow()` only interrupts and returns. Every task in this change is a CPU-bound draw loop that never
  checks the interrupt flag, so when one task fails the other seven keep drawing up to 5,000 to 12,500 UUIDs from the
  shared `Version7UuidGenerator.instance` after the call has returned and the test has already failed. The next test of
  the same JVM then runs against a generator that other threads are still using, which can break assertions that depend
  on a quiet generator (`sameMillisecondNeighbours` and `isCounterStepOf` assume that two consecutive draws of the
  calling thread are adjacent) and bury the first failure under a second, unrelated one.

The fixture was extracted from three private copies in this round, so every future concurrent test inherits this
behaviour and this KDoc.

**Fix:** Wait for the pool and correct the KDoc.

```kotlin
    } finally {
        pool.shutdownNow()
        check(pool.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)) { "A task ignored the shutdown" }
    }
```

and in the KDoc: "A task that throws makes this call throw an `ExecutionException` whose cause is the task's exception.
The pool has terminated before the call returns." Unwrap the cause (`catch (e: ExecutionException) { throw e.cause ?: e }`)
if the documented behaviour of rethrowing the exception itself is the one wanted.

## Info

### IN-13: `register-student.md` lists `idempotency-key-reused` but never mentions the idempotency criterion of the boundary

**File:** `docs/event-model/register-student.md:49-64`
**Issue:** This round added the `idempotency-key-reused` row (and the two integration tests) to the page. The sibling
page `create-course.md` (lines 107-113) explains that "every command also carries one more criterion, the idempotency
key of the command, which the command service adds to every decision (ADR-0021)". The register-student page keeps the
older wording: example 4 says the decision sources `StudentRegistered` events of the student "and nothing else", and the
boundary section says the boundary is "the single student". Read together with the new rejection row, a reader sees a
rejection that depends on a key and a boundary that has none. The unit test behind example 4 runs without the idempotency
interceptor, so the statement is true of the slice decision and false of the dispatched command.
**Fix:** Add the sentence of `create-course.md` to the Consistency boundary section, and qualify example 4 as the
boundary of the decision model, for example "the decision model sources ... and nothing else; the command service adds
the idempotency criterion on top (ADR-0021)".

### IN-14: ADR-0025 does not record that an idempotency key now has 74 random bits and carries its creation time

**File:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:164-167`
**Issue:** Consequences say a key "reveals no other key" and that the accepted risk of AR-03-03 "rests on UUIDv7 keys
instead of version 4 keys". The change from version 4 to version 7 lowers the unpredictable part of a global-scope key
from 122 to 74 bits and discloses its creation time to the millisecond to every holder of the key (it is in the
`idempotency=<key>` tag of every event). Neither is a practical weakness, and 74 bits is far beyond guessing, but the
ADR lists seven "Bad, because" points and none of them is this one, while AR-03-03 is exactly the place where a reader
checks the security cost. This rests on judgment, not on a defect.
**Fix:** Add one Consequence: "Bad, because a UUIDv7 key has 74 unpredictable bits instead of 122 and shows the time at
which it was created. This stays far from guessable, and the key is not a credential (AR-03-03)."

### IN-15: UP-0003 does not name the marker in `CommandServiceConfigurationEnhancer.kt` where it lists the marker sites

**File:** `docs/upstream/0003-remote-conflict-classification.md:198, 229-239, 286-287`
**Issue:** Line 198 says "The marker sites are listed under Workaround". The list names markers for `ConflictRetry.kt`
(two) and `CommandOverloadedException.kt`, but its entry for `CommandServiceConfigurationEnhancer.kt` (lines 238-239)
says only "the registration of the retrying command bus". The code has a fourth `UPSTREAM: UP-0003` marker there
(`CommandServiceConfigurationEnhancer.kt:143`), and "How to verify removal" (lines 286-287) relies on it ("its two
markers (on `CONFLICT_RETRY_DECORATION_ORDER` in `ConflictRetry.kt` and in `CommandServiceConfigurationEnhancer.kt`)").
A maintainer who removes the workaround from the list alone leaves that marker behind, and the ADR-0013 marker check
then has no list entry to point at.
**Fix:** In the Workaround list, mark the enhancer entry the same way as the others: "the registration of the retrying
command bus, with the `UPSTREAM: UP-0003` marker for the retry placement".

---

_Reviewed: 2026-11-30T00:00:00Z_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
