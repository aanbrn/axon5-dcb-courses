---
phase: 03-command-walking-skeleton
reviewed: 2026-11-30T14:00:00Z
depth: standard
files_reviewed: 22
files_reviewed_list:
  - backend/command-service/build.gradle.kts
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
  - backend/contracts/kernel/build.gradle.kts
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedIdTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - docs/adr/0026-one-narrow-decision-model-per-slice.md
  - docs/catalogues/business-rules.md
  - docs/event-model/create-course.md
  - docs/event-model/register-student.md
  - docs/event-model/subscribe-student.md
  - docs/event-model/unsubscribe-student.md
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

# Phase 03: Code Review Report

**Reviewed:** 2026-11-30T14:00:00Z
**Depth:** standard
**Files Reviewed:** 22
**Status:** issues_found

## Summary

Reviewed the Gradle builds of the command service and the kernel, the UUIDv7 generator and its tests, the component and
integration suites, the identifier architecture rules, ADR-0025 and ADR-0026, the generated business-rules catalogue, the
four event-model pages and the two upstream records. This is a later pass; finding ids continue after WR-03 and IN-09.

The production code holds up. I read the vendored JUG 5.2.0 sources (`TimeBasedEpochGenerator.construct`,
`TimeBasedEpochRandomGenerator.construct`) and checked the claims of `Version7UuidGenerator` and ADR-0025 against them.
`MonotonicVersion7Source` never hands JUG a timestamp below its last one, and JUG counts only when the timestamp equals
its last one. The 73-bit and 74-bit counts are right, and the counter step test reads the bit layout correctly
(`UuidV7Bits.kt`). No production-code defect was found in the scope. ADR-0026 and the event-model pages match the slice
classes, the key types and the integration-test constants (12, 40 and 10 contenders). I checked backend production
sources, build logic and tooling for `randomUUID`, `nameUUIDFromBytes`, `Uuid.random` and JUG imports. None are used
outside `Version7UuidGenerator.kt`.

The findings are one regression guard that a plausible subclass slips through, and stale present-tense statements in
the two upstream records. The three Info items are test duplication, a coverage gap in the identifier rules and a
documentation inconsistency.

No necessity finding was raised. IN-05 of the earlier passes (generality without instantiation) stays open and is not
repeated here. `necessity-review.md` was read.

## Warnings

### WR-04: `IDENTIFIER_FACTORY_SUPERTYPE` misses a second `IdentifierFactory` whose header contains `=`

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:208-209`
**Issue:** The regex `(?<!::)\b(?:class|object)\b[^{=]*?[:,]\s*[\w.]*IdentifierFactory\s*\(` forbids `=` between the
keyword and the supertype. A class header with a default parameter or an annotation argument therefore never matches. I
ran the same pattern over probe sources. These are all missed:

- `class A(val seed: Long = 1L) : IdentifierFactory() {}`
- `class I(@Foo(x = 1) val a: Int) : IdentifierFactory()`

The first is a legal Axon extension point: Kotlin generates a no-argument constructor for a class whose parameters all
have defaults, and that is the only thing `ServiceLoader` needs. The rule exists to stop a second subclass that "Axon
would let the classpath order decide" (the KDoc of the test and ADR-0025, Confirmation). A second factory written this
way passes `exactly one backend production class extends Axon's IdentifierFactory`, so the guard fails silently exactly
where it is meant to bite. None of the four probe sources in `a subclass of IdentifierFactory is found...` has a `=` in
the header, so the probes cannot catch it.

**Fix:** Stop reading the header by character class. Either use Konsist's declaration model, which resolves the parent
list, for named classes and objects:

```kotlin
private fun KoFileDeclaration.identifierFactorySubclasses() =
    (classes(includeNested = true) + objects(includeNested = true))
        .filter { declaration -> declaration.parents().any { it.name.endsWith("IdentifierFactory") } }
```

and keep a small regex only for anonymous `object : IdentifierFactory()` expressions. Or match the supertype list at
parenthesis depth zero, so `=` inside a parameter list is skipped, for example by blanking balanced `(...)` groups in
the masked view before the regex runs. Add a probe for a default parameter and one for an annotation argument, and
raise `PROBED_SUBCLASSES` accordingly.

### WR-05: Upstream records state that the comments are "not posted" while the same records say they are published

**File:** `docs/upstream/0003-remote-conflict-classification.md:200-201`, `docs/upstream/0003-remote-conflict-classification.md:348-349`, `docs/upstream/0018-command-execution-exception-nullable-cause.md:130-131`
**Issue:** The commit "record the published #5350 and #811 comments" updated the headings of the two comment drafts to
"Published as ...#issuecomment-7280459478" (UP-0018) and "Published as ...#issuecomment-7280460310" (UP-0003). The prose
that points at those drafts was left in the present tense and now says the opposite:

- UP-0003 line 201: "They are drafted as a comment on #811 at the end of this record and are not posted."
- UP-0003 lines 348-349: "The draft sits under the heading at the end of this record and is not posted; posting
  follows an independent review and the author's approval."
- UP-0018 lines 130-131: "The comment is drafted under the heading at the end of this record and is not posted; an
  independent review and the author's approval come before posting."

UP-0018 also still says, in the same status paragraph, that "the maintainer response above is its only comment". A
reader of either record cannot tell whether the comment has been sent. These records are the project's authoritative
trail for ADR-0013 workarounds, and the maintainers can read the real thread, so a wrong status is an accuracy defect in
a showcase document.

**Fix:** Keep the point-in-time status paragraphs as history, but date them ("On 2026-11-30, before posting: ...") and
add one sentence after each that names the outcome, for example "The comment was posted later the same day; see the
draft heading below." Alternatively rewrite the three sentences to the past tense ("was drafted ... and posted as
...").

## Info

### IN-10: `register-student.md` omits the `idempotency-key-reused` row that every other slice page lists

**File:** `docs/event-model/register-student.md:59-65`, `docs/event-model/register-student.md:67-69`
**Issue:** The other three pages list `idempotency-key-reused` in their "Rejection codes" table, with the note "every
command shares this code" (`create-course.md`, `subscribe-student.md`, `unsubscribe-student.md`). The register page
lists only `student-already-registered`, although `RegisterStudent` is a state-changing command and
`IdempotencyTest` sends a reused key for a registration. Its "Related tests" section names only `RegisterStudentTest`,
while the catalogue lists the `STUD-01` integration tests (`RegisterStudentIntegrationTest`,
`IdempotencyIntegrationTest`), and the create-course page names its integration test.
**Fix:** Add the row `idempotency-key-reused | The idempotency key was already used for another command. | IDEM-01; every command shares this code`, and list the tagged integration test classes, so the four pages read the same way.

### IN-11: The UUIDv7 checks and the thread helper are repeated across tests

**File:** `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedIdTest.kt:89-92`, `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt:107-126`, `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt:61-80`, `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt:79-93`
**Issue:**

- `TypedIdTest."a random ID is a version 7 UUID"` repeats `TypeIdPropertyTest."a generated course id is a UUIDv7"`
  (line 63-67), which carries the `IDEM-04` tag. The untagged copy proves nothing more.
- `IdempotencyKeyTest."a random key is a version 7 UUID..."` ends with `IdempotencyKey.random() shouldNotBe IdempotencyKey.random()`
  (line 74), which the `keys.toSet().size shouldBe RANDOM_KEYS` line above it already implies.
- `inParallel` is copied verbatim into `Version7UuidGeneratorTest` and `UuidGeneratorIdentifierFactoryTest`, and
  `TypeIdPropertyTest` builds a third pool by hand. They sit in two modules (the kernel and the command service), but the
  kernel already exports test fixtures to the command service, and the previous pass moved `shouldBeUuidV7` there for
  the same reason (IN-08).

**Fix:** Delete the two redundant assertions. Move `inParallel` to the kernel's `testFixtures` next to
`UuidV7Assertions.kt` and use it from all three classes.

### IN-12: The identifier rules block version 4 and 3 factories only, so the "one source" claim has unguarded routes

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:192-196`
**Issue:** `RANDOM_UUID_CALL` names `randomUUID`, `nameUUIDFromBytes`, `Uuid.random` and `Uuid.generateV4`, and the
scope is the Kotlin files of `main`. Other ways to make an identifier outside `UuidGenerator` pass: Kotlin's own
`Uuid.generateV7()`, which is a UUIDv7 but not from the one generator, an alias import (`import kotlin.uuid.Uuid as Id`
then `Id.random()`), a UUID built from raw bits (`UUID(msb, lsb)`, as `TypeId.kt` does legitimately for decoding), and a
Java source file in `src/main/java`. The rule names and ADR-0025 (Confirmation) describe version 4 and version 3
accurately, but IDEM-04 states the broader rule ("every identifier that project code generates comes from one source"),
so a reader may assume it is enforced.
**Fix:** Either add `generateV7` to `RANDOM_UUID_CALL` with an allowance for `Version7UuidGenerator.kt`, and
ban an `import ... Uuid as`, or state in the KDoc of the test and in ADR-0025 that the rule covers version 4 and
version 3 factories only and that other constructions are left to review.

---

_Reviewed: 2026-11-30T14:00:00Z_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
