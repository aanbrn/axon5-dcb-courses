---
phase: 03-command-walking-skeleton
plan: 27
subsystem: kernel
tags: [uuid, uuidv7, jug, serviceloader, idempotency, typeid, gap-closure]

requires:
  - phase: 02-contracts-kernel
    provides: TypedIdCompanion, IdempotencyKey, kernel free of Axon (D-04)
provides:
  - "UuidGenerator: the kernel extension point and the one source of UUIDs project code generates"
  - "Version7UuidGenerator: the UUIDv7 default, the only production user of JUG in the kernel"
  - "TypedIdCompanion.random() and IdempotencyKey.random() draw from UuidGenerator.instance"
  - "IDEM-04 states the one-source rule; the business-rules catalogue is regenerated"
affects: [03-28 (project IdentifierFactory delegates to UuidGenerator), 03-29 (ADR-0025)]

plan_head_before: 776d5bcb1d6cae0205516b8f8d41bac2264c5d39
plan_head_after: f3a6e46bce72256049a168a630876b99dca9d8d4

actuals:
  tokens: 11000
  tasks: 2
  commits: 2

tech-stack:
  added: []
  patterns:
    - "ServiceLoader-selected extension point in the kernel, resolved once per process, no setter"
    - "Counter-step test: read the 74 random bits of a UUIDv7 as one number to prove (un)guessability"

key-files:
  created:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt
  modified:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
    - .planning/REQUIREMENTS.md
    - docs/catalogues/business-rules.md

key-decisions:
  - "timeOrdered() reads the clock and counts under one lock of its own, because JUG's generate() reads the clock before taking its lock and two threads can swap millisecond order"
  - "UuidGenerator.instance is a lazy property, not an eager one, so a misconfiguration (two registrations) throws the same IllegalStateException with its message on every access instead of an ExceptionInInitializerError followed by NoClassDefFoundError"
  - "Test-side bit helpers (timestamp, 74 random bits, counter step, same-millisecond neighbours) live in one shared file, UuidV7Bits.kt, used by both specification classes"

patterns-established:
  - "One source of generated UUIDs: project code calls UuidGenerator.instance, never a JDK or JUG factory directly"

requirements-completed: [IDEM-04]

coverage:
  - id: D1
    description: "Entity IDs and idempotency keys come from the kernel's one UuidGenerator: time-ordered UUIDv7 for IDs, unguessable UUIDv7 for keys"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt (6 tests)"
        status: pass
      - kind: unit
        ref: "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt#a random key is a version 7 UUID with the IETF variant and no two random keys are equal"
        status: pass
      - kind: unit
        ref: "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt#a generated course id is a UUIDv7"
        status: pass
    human_judgment: false
  - id: D2
    description: "The generator is selected once per process through ServiceLoader: default, one variant replaces it, two are refused with a message naming them"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt (4 tests)"
        status: pass
    human_judgment: false
  - id: D3
    description: "IDEM-04 states the one-source rule and the regenerated catalogue equals the committed page"
    requirement: IDEM-04
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew :tooling:architecture:architectureTest (CatalogueArchitectureTest) and mise x -- ./gradlew build"
        status: pass
    human_judgment: false
  - id: D4
    description: "KDoc of the extension point explains the design, the contracts and the two deliberate differences from Axon's IdentifierFactory"
    verification: []
    human_judgment: true
    rationale: "Whether the prose reads as a reference-quality explanation is an editorial judgment no test asserts"

duration: 35min
completed: 2026-11-30
status: complete
---

# Phase 3 Plan 27: UuidGenerator extension point Summary

**One kernel `UuidGenerator` (ServiceLoader-selected, UUIDv7 default with a time-ordered and an unguessable operation) now feeds entity IDs and idempotency keys, closing the project-code half of UAT gap G-03-114.**

## Performance

- **Duration:** about 35 min, of which the full build took 13m 38s on a busy machine
- **Tasks:** 2
- **Files modified:** 10 (5 created, 5 modified)

## Accomplishments

- `UuidGenerator` interface with `timeOrdered()` and `unguessable()`, `instance` resolved once through `ServiceLoader` over the interface's own class loader; no registration gives the default, one replaces it, more than one fails and names them.
- `Version7UuidGenerator` (internal) over JUG 5.2.0: `timeBasedEpochGenerator()` for IDs, `timeBasedEpochRandomGenerator()` for keys; JUG types stay private to this file and it is the only production source in the kernel that touches JUG.
- `TypedIdCompanion.random()` and `IdempotencyKey.random()` delegate to the generator; idempotency keys are no longer version 4 and no key is derivable from another (AR-03-03, T-03-44).
- Specification tests (`Version7UuidGeneratorTest`, `UuidGeneratorTest`, updated `IdempotencyKeyTest`) tagged `@Tag("IDEM-04")`; IDEM-04 text and Scope notes extended; catalogue regenerated.

## Task Commits

1. **Task 1: UuidGenerator, its UUIDv7 default, both callers** - `a017f7d` (feat)
2. **Task 2: ServiceLoader selection, IDEM-04 and catalogue** - `f3a6e46` (feat)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

_TDD note: for both tasks the RED run was observed (compilation failed on the missing `Version7UuidGenerator`, then on the missing `select`), but the failing tests were not committed separately because a test source set that does not compile cannot be committed green-gated; each task is one commit with tests and implementation._

## Files Created/Modified

- `UuidGenerator.kt` - extension point, `ServiceLoader` selection, design KDoc
- `Version7UuidGenerator.kt` - UUIDv7 default over JUG
- `TypedId.kt` - `random()` uses `UuidGenerator.instance.timeOrdered()`; private JUG companion removed
- `IdempotencyKey.kt` - `random()` uses `unguessable()`; KDoc rewritten
- `Version7UuidGeneratorTest.kt`, `UuidGeneratorTest.kt`, `IdempotencyKeyTest.kt`, `UuidV7Bits.kt` - specification tests and shared test helpers
- `.planning/REQUIREMENTS.md`, `docs/catalogues/business-rules.md` - IDEM-04 clause, Scope note, regenerated catalogue

## Decisions Made

- `timeOrdered()` is serialized with its own lock (see deviation 1).
- `instance` is a `lazy` property so a failed selection reports the same clear message on every access (see deviation 2).
- Shared test helpers in one file rather than duplicated in two test classes.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] JUG's time-ordered generator is not strictly increasing under contention**
- **Found during:** Task 1 (GREEN run of `Version7UuidGeneratorTest`, eight-thread test failed)
- **Issue:** The plan assumed `Generators.timeBasedEpochGenerator()` increases strictly within the JVM. JUG's `generate()` reads the clock before taking its internal lock, so a thread that read millisecond T can construct after another thread has moved the state to T+1 and then receive fresh random bits for T, which can sort below its own previous UUID. A standalone reproduction (8 threads, 5,000 draws each) showed 26 per-thread order violations.
- **Fix:** `Version7UuidGenerator.timeOrdered()` runs `generate()` inside `synchronized(timeOrderedGenerator)`, so clock read and count happen under one lock; KDoc explains why. `unguessable()` promises no order and stays lock-free.
- **Files modified:** `Version7UuidGenerator.kt`
- **Verification:** `Version7UuidGeneratorTest` green, repeated three more times with `--rerun`, then in the full build.
- **Committed in:** `a017f7d`

**2. [Rule 2 - Missing critical] `instance` initialised lazily**
- **Found during:** Task 2
- **Issue:** The plan says the property is initialised when the companion is first used. With an eager initializer a registration error surfaces as `ExceptionInInitializerError` once and as an opaque `NoClassDefFoundError` afterwards, hiding the message that names the two variants.
- **Fix:** `val instance: UuidGenerator by lazy { select(ServiceLoader.load(...)) }`. Selection still happens once, at first use, and never changes.
- **Files modified:** `UuidGenerator.kt`
- **Committed in:** `f3a6e46`

**3. [Rule 3 - Blocking] Added a shared test helper file not listed in the plan**
- **Found during:** Task 1
- **Issue:** Both specification classes need the same timestamp, random-bits and counter-step reads; duplicating them would break the "one concept, one place" style of the reference.
- **Fix:** `UuidV7Bits.kt` in the kernel `test` source set (internal, test-only).
- **Committed in:** `a017f7d`

---

**Total deviations:** 3 auto-fixed (1 bug, 1 missing critical, 1 blocking)
**Impact on plan:** Deviation 1 was necessary for the contract the plan states (`timeOrdered()` sorts after everything before it); plan 03-28 inherits a correct ordering guarantee for Axon message identifiers. No scope creep.

## Issues Encountered

- The shared machine ran several Gradle builds at once, so the full build took 13m 38s. It passed.
- The post-merge gate's `scripts/qodana.sh` was not run here (the plan assigns it to the post-merge gate, ADR-0018).

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-28 can register the project `IdentifierFactory` delegating to `UuidGenerator.instance.timeOrdered()`, add the architecture rule that no other production source generates a UUID, and prove it on Axon Server.
- Plan 03-29 writes ADR-0025 (number fixed by IDEM-04 and the KDoc) and should mention the lock around `timeOrdered()` and the lazy selection.

## Self-Check: PASSED

- Created files exist: the five key files above, all found on disk.
- Commits `a017f7d` and `f3a6e46` are ancestors of HEAD.
- Plan acceptance criteria re-run: one JUG/`randomUUID` source in kernel main (`Version7UuidGenerator.kt`), `timeOrdered`/`unguessable` call sites 1 each, `internal object Version7UuidGenerator : UuidGenerator` 1, Axon imports 0, `UUID_VERSION_4` 0, `ServiceLoader.load(UuidGenerator::class.java` 1, IDEM-04 line mentions `UuidGenerator`, catalogue links all 3 test classes, catalogue regeneration leaves no diff, `./gradlew build` exits 0.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-30*
