---
phase: 03-command-walking-skeleton
reviewed: 2026-11-30T12:00:00Z
depth: standard
files_reviewed: 23
files_reviewed_list:
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt
  - backend/command-service/src/main/resources/META-INF/services/org.axonframework.common.IdentifierFactory
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
  - docs/adr/0007-kotlin-ids-tags-and-serialization.md
  - docs/adr/0020-decision-records-as-diagnostic-events.md
  - docs/adr/0021-idempotency-keys-inside-the-decision.md
  - docs/adr/0022-valid-by-construction-command-values.md
  - docs/adr/0023-event-catalogue-and-versioning.md
  - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - docs/catalogues/business-rules.md
  - docs/templates/adr.md
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
findings:
  critical: 0
  warning: 2
  info: 5
  total: 7
  necessity: 1
status: issues_found
---

# Phase 3: Code Review Report

**Reviewed:** 2026-11-30T12:00:00Z
**Depth:** standard
**Files Reviewed:** 23
**Status:** issues_found

## Summary

This review covers the gap-closure change G-03-114: the kernel `UuidGenerator` extension point, its UUIDv7 default, the
`IdempotencyKey` and `TypedIdCompanion` rewiring, the Axon `IdentifierFactory` adapter, their tests, the architecture
rule and the ADR updates. I checked the code against the source of Java UUID Generator (JUG) 5.2.0, the pinned version.
I did not check `docs/catalogues/business-rules.md`, which is generated.

The design holds up. `IdempotencyKey.parse` is strict and round-trips. The `ServiceLoader` selection fails closed on
two registrations. The lock around `timeOrdered()` addresses a real JUG race. The ADR claims about the retry executor
shutdown (ADR-0024) and about format characters in course names (ADR-0022) match the code. The `necessity-review.md`
reference was read.

Two defects remain. Both are provable from the repository.

- **`timeOrdered()` promises more than it delivers.** It does not keep its documented "sorts after every earlier UUID"
  contract when the wall clock moves backwards.
- **`IdentifierArchitectureTest` rules are bypassable.** The regexes miss several ways to bring back version 4 UUIDs.

The remaining findings are documentation drift, small test-reliability issues and one judgment-based necessity note.

## Warnings

### WR-01: `timeOrdered()` violates its strict-ordering contract when the clock steps backwards

**File:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt:25-29`
**Issue:** The KDoc of `Version7UuidGenerator` and `UuidGenerator.timeOrdered()` (`UuidGenerator.kt:37-45`) guarantee "a
UUID sorts after every UUID drawn before it, in every thread". The synchronized block removes the thread race, but it
does not cover a backwards step of `System.currentTimeMillis()` (NTP step, VM resume, manual correction). In JUG 5.2.0,
`TimeBasedEpochGenerator.construct(rawTimestamp)` only counts when `rawTimestamp == _lastTimestamp`. For any other
timestamp, including an older one, it overwrites `_lastTimestamp`, draws fresh random entropy and emits a UUID with the
older timestamp. That UUID sorts before UUIDs already handed out.

Entity IDs and every Axon message identifier come from this operation, and the explorer, logs and ADR-0025 rely on that
ordering. The test suite cannot catch the gap. `Version7UuidGeneratorTest` only asserts order per thread
(`perThread.forEach { it.shouldBeStrictlyIncreasing() }`, line 37) and never injects a regressing clock.

**Fix:** Keep the last issued millisecond under the existing lock and feed `max(now, last)` to JUG's public
`construct`, so the timestamp never goes backwards. This also makes the lock-based ordering independent of the clock.
Add a test that injects a regressing clock; `Generators.timeBasedEpochGenerator(random, clock)` takes a `UUIDClock`.
Also add a test that asserts global order, not only per-thread order.

```kotlin
internal object Version7UuidGenerator : UuidGenerator {
    private val timeOrderedGenerator = Generators.timeBasedEpochGenerator()
    private val unguessableGenerator = Generators.timeBasedEpochRandomGenerator()
    private var lastMillis = Long.MIN_VALUE // guarded by timeOrderedGenerator

    override fun timeOrdered(): UUID =
        synchronized(timeOrderedGenerator) {
            lastMillis = maxOf(System.currentTimeMillis(), lastMillis)
            timeOrderedGenerator.construct(lastMillis)
        }
    ...
}
```

### WR-02: `IdentifierArchitectureTest` rules can be bypassed in ways that bring back version 4 UUIDs

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:157-160`
**Issue:** The test exists to guarantee that no backend production source produces an identifier outside the one
generator. Its patterns have holes that leave that guarantee unproven.

- `RANDOM_UUID_CALL = \brandomUUID\s*\(` requires an opening parenthesis. The method reference `UUID::randomUUID`
  (for example `val newId = UUID::randomUUID`, or a `Supplier` field) has none and passes.
- Nothing matches `kotlin.uuid.Uuid.random()` or `Uuid.generateV4()`, the Kotlin standard library's version 4 factory.
  Those names are idiomatic in Kotlin 2.4. A project that prefers idiomatic Kotlin is likely to reach for them.
- `JUG_IMPORT` only matches lines that start with `import`. A fully qualified use, such as
  `com.fasterxml.uuid.Generators.randomBasedGenerator().generate()`, passes.

The KDoc and ADR-0025 ("fails the build on a call of the random UUID factory of the JDK in backend production sources")
read as complete. They are not.

**Fix:** Widen the patterns and add probe cases for each form.

```kotlin
val RANDOM_UUID_CALL = Regex("\\brandomUUID\\b|\\bUuid\\s*\\.\\s*(random|generateV4)\\b|\\bnameUUIDFromBytes\\b")
val JUG_REFERENCE = Regex("\\bcom\\s*\\.\\s*fasterxml\\s*\\.\\s*uuid\\b") // import or fully qualified use
```

If `nameUUIDFromBytes` (version 3) is legitimate later, allow-list it explicitly instead of leaving it unmatched.

## Info

### IN-01: ADR-0025 says `unguessable()` is lock-free, but JUG takes a lock on every call

**File:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:127`
**Issue:** The ADR says "`unguessable()` promises no order and stays lock-free". In JUG 5.2.0,
`TimeBasedEpochRandomGenerator.construct` holds a `ReentrantLock` (and the shared `SecureRandom`) for every draw. The
call is not lock-free. The statement is a documentation error, not a behaviour error. The Consequences entry ("`timeOrdered()`
takes a lock ... serializes only the draws of one process") also leaves out that `unguessable()` serializes its own
draws.
**Fix:** Reword to "needs no lock of its own; JUG serializes its draws internally".

### IN-02: `Both` KDoc states the opposite call order from the code

**File:** `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt:347-353`
**Issue:** The KDoc says "Hands every record to the journal publisher first and to memory second". The code calls
`memory.record(record)` first and `journal.record(record)` second. The mismatch will mislead anyone who debugs the
ordering between the collected records and the published journal events. Memory first may be deliberate, because the
engine's `finish` catches recorder exceptions only around the whole call. Either way, the comment and the code disagree.
**Fix:** Change the KDoc to "to memory first and to the journal second", or swap the calls. State the reason for the
order if it matters.

### IN-03: The UUIDv7 assertion helper and its constants are duplicated in four places

**File:** `backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt:278-283`
(also `CommandServiceIntegrationTest.kt:273-278`, `UuidGeneratorIdentifierFactoryTest.kt:42-48,88-89` and
`UuidV7Bits.kt:12-13`)
**Issue:** `UUID_VERSION_7 = 7`, `IETF_VARIANT = 2` and the three-line "is canonical UUIDv7" assertion are copied into
the component test, the integration test, the factory unit test and the kernel test helper. A change to the
definition of the rule, for example also asserting the timestamp window, needs four edits.
**Fix:** Put `String.shouldBeUuidV7()` and the constants into the command service's `testFixtures`, or into a shared
fixture that the kernel `testFixtures` already offers. Have the tests import it.

### IN-04: Small reliability gaps in `CommandServiceComponentTest`

**File:** `backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt:251-275`
**Issue:**
- `get()` builds a new `HttpClient.newHttpClient()` for every request, never closes it, and sets no request timeout.
  Each client keeps its selector thread, and a hung actuator endpoint hangs the test until the Gradle timeout instead
  of failing with a message.
- `awaitRecordOf` uses `singleOrNull`. If two `DecisionRecorded` events ever mention the same student (a retry, or
  a duplicated record), `found` stays `null` and the test ends in an Awaitility timeout with no hint that the cause
  was a duplicate.

**Fix:** Use one shared client with `HttpRequest.newBuilder(...).timeout(Duration.ofSeconds(10))`. In `awaitRecordOf`,
filter to the matching records and fail with an explicit `check(matches.size <= 1) { "Duplicate decision records ..." }`
once something has matched.

### IN-05: Generality without instantiation — `UuidGenerator` substitution through `ServiceLoader` has one implementation

**File:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt:58-79`
**Category:** necessity
**Issue:** The mechanism supports a substitutable generator: `ServiceLoader` selection, the at-most-one-variant check
and the substitution prose about a ULID-style variant. The repository has exactly one implementation, `Version7UuidGenerator`.
`UuidGeneratorIdentifierFactoryTest` asserts that no variant is registered in the service, and `UuidGeneratorTest` exercises
the selection only with private stub classes. No caller, ADR or plan needs a second variant today, and ADR-0025 itself says
it "names no hypothetical variant class". This rests on judgment, so it is Info. The selection is a test seam only in the
loosest sense, because the tests construct stubs and call `select` directly, never the registration path. ADR-0025
records that the author chose and accepted the option, so no change is required. The cost is a small amount of
untested production behaviour, the `ServiceLoader` registration path in `instance`.
**Fix:** Either keep it as the ADR decided, or drop the `ServiceLoader` indirection until a second variant exists
(a plain `UuidGenerator.instance = Version7UuidGenerator` is enough, and the interface keeps the contract). If you keep it,
add one test that registers a variant through a real `META-INF/services` file in a test classpath to cover the path
that `instance` takes.

---

_Reviewed: 2026-11-30T12:00:00Z_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
