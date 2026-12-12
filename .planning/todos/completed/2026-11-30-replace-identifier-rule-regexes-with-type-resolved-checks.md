---
created: 2026-11-30T15:16:14.412Z
title: Replace the identifier rule's regular expressions with type-resolved checks
area: tooling
severity: minor
files:
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/KotlinCodeView.kt
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md
completed: 2026-12-12
status: completed
---

## Problem

`IdentifierArchitectureTest` guards ADR-0025 (one UUID source, one `IdentifierFactory` subclass) with regular
expressions over masked source text (`KotlinCodeView`). Plan 03-28 chose text matching on purpose, so that anonymous
objects and subclasses of `DefaultIdentifierFactory` are covered too, which Konsist's declared parents do not show. Five
phase 03 review rounds (WR-02, WR-04, WR-06, WR-08, WR-12, WR-13, IN-12, IN-20 in `03-REVIEW-DISPOSITION.md`) then
showed that every regex fix opens new bypasses: anonymous `IdentifierFactory` subclasses passed as arguments, nested
default values, `Uuid.Companion` star imports and aliases, `with(Uuid) { random() }`, typealiases. The author stopped the
loop on 2026-11-30 and deferred WR-12, WR-13 and IN-20. Production code is clean today (every round grep-checked it), so
the gap is in the guard, not in the code it guards.

The test helper `inParallel` has the same open refinements (WR-14, IN-21): it reports the first failure by task index
rather than by time, so a hung task can surface as a bare `TimeoutException` that hides the real failure, and it does not
validate `threads`.

## Solution

Check by resolved types, not by text. Konsist parses syntax but does not resolve types, so aliases, typealiases and star
imports would still need hand-written unwrapping there. The project already runs detekt with type resolution on every
compilation, so the first candidate is a custom detekt rule that inspects resolved calls (`kotlin.uuid.Uuid` factories,
`java.util.UUID.randomUUID` / `nameUUIDFromBytes`, `com.fasterxml.uuid`) and resolved supertypes (`IdentifierFactory`,
including anonymous objects), with the default generator's file as the only exemption. Weigh it against Konsist plus
explicit alias handling, and record the choice. Probe tests assert the matched texts, not only their count (IN-20).
Update ADR-0025's Confirmation and the rule KDoc. For `inParallel`, collect failures as they complete, attach the others
as suppressed exceptions, give the timeout a message and validate `threads`.

## Outcome (2026-12-12)

Done by quick task 261212-hgg.

**The choice.** The rules read compiled classes with ArchUnit (the core library, 1.5.1), not a custom detekt rule and not
Konsist with alias handling. A custom detekt rule needs a new rule module, three governed files and an Analysis API that
is still an alpha in detekt 2.0, and it cannot count subclasses across modules because detekt runs per module. Konsist
resolves no types, so `with(Uuid) { random() }`, a companion held in a variable and typealiases would need the same
hand-written unwrapping that the author stopped on 2026-11-30. The compiler has already resolved every spelling in the
class files. The weighing and the costs are in the ADR-0025 amendment of 2026-12-12.

**What the rules check.** The UUID factory rule reports every call and method reference of a method of `java.util.UUID`
or `kotlin.uuid.Uuid.Companion` that returns a UUID, except `fromString`, the decoders that start with `parse` or `from`
and `NIL`. The Java UUID Generator rule reports every dependency on `com.fasterxml.uuid` from a class that is not
compiled from `Version7UuidGenerator.kt` in the kernel package. The subclass rule requires the production subclasses of
`IdentifierFactory` to be exactly the project factory. Reflection, method handles and a UUID built from raw bits stay
with review.

**The findings.** The full text of each finding is `03-REVIEW.md` at 89c37c7b on the phase 03 branch (pull request 36).

- WR-12, "An anonymous `IdentifierFactory` subclass inside an argument list is invisible to the rule": fixed in
  db6f51d6. `IdentifierFactoryProbes.kt` holds the compiled equivalents of the review's inputs: an anonymous subclass
  passed as an argument (`anonymousAsArgument`), as the default value of a constructor property (`AnonymousAsDefault`)
  and built inside a lambda (`anonymousInLambda`). `IdentifierFactory.setInstance` is absent from Axon 5.4.1, so that
  input cannot compile and has no probe; the call-argument probe stands for it, because an anonymous class compiles to
  the same class file whichever function receives it. Proof: the probe test of the subclass rule.
- WR-13, "An import of `Uuid.Companion` without a member name bypasses the UUID factory rule": fixed in 95e77e42. Route
  2 is `importedCompanion` in `AliasProbes.kt` and route 3 is `receiverScope` in `UuidFactoryProbes.kt`. Route 1,
  `import kotlin.uuid.Uuid.Companion.*`, has no probe, because the Kotlin compiler rejects an import on demand from an
  object (`CANNOT_ALL_UNDER_IMPORT_FROM_SINGLETON`), so such a call cannot occur in production code either;
  `importedMember`, which imports the member `generateV4` by name, probes the nearest spelling that compiles. Proof: the
  probe test of the UUID factory rule.
- WR-14, "`inParallel` loses the root cause when an earlier task hangs or fails after a later one": fixed in ad3035f3.
  The call waits in completion order, reports the first failure in time, attaches the other failures as suppressed
  exceptions and fails a missed deadline with a message that names how many tasks and which did not finish. Proof: three
  tests of `InParallelTest` (a failing task while an earlier one waits, two failures, the timeout message).
- IN-20, "The probe tests assert a count of matches, not which sources matched": fixed in db6f51d6 and 95e77e42. Every
  probe test asserts the exact list of reported declarations, built from Kotlin references, with the negative probes
  referenced too; `kotlinV7At` is a positive probe and `kotlinParse` a negative one, so the swap that the review
  describes fails the test.
- IN-21, "`inParallel` validates nothing and its timeout is not a per-task deadline": fixed in ad3035f3. `threads` and
  the new `timeout` are validated with messages that name the value, and one deadline is measured from the release of the
  tasks. Proof: the validation test, and the test where the second task ends after the timeout but before twice the
  timeout.

WR-10 (the success-path guard of `inParallel`) stays deferred as a separate necessity finding.

**Notes.** The `files:` list of this todo predates quick task 261205-dbi: the test lives in
`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/` and the masking helper
`KotlinCodeView` in `tooling/code-rules`. The masking helper stays, because GoldenFileArchitectureTest,
ContainerImageArchitectureTest, SuppressReasonArchitectureTest and the catalogue generator still use it.
