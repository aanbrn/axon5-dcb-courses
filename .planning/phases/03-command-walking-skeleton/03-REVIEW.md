---
phase: 03-command-walking-skeleton
reviewed: 2026-11-29T00:00:00Z
depth: standard
files_reviewed: 177
files_reviewed_list:
  - .claude/settings.json
  - .editorconfig-checker.json
  - .github/workflows/ci.yml
  - .gitignore
  - NOTICE
  - backend/command-service/build.gradle.kts
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - backend/command-service/src/componentTest/resources/logback-test.xml
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/AxonServerSerializationIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ConditionalAppendIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionCaptureIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/RegisterStudentIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureKeys.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceProvider.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/RejectionCodeInterceptor.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyMetadataProvider.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryProperties.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicy.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/EventNames.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentSlice.kt
  - backend/command-service/src/main/resources/application.yml
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounterTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherEdgesTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceProviderTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprintTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyMetadataProviderTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicyTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EventNamesTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentTest.kt
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/AppendBarrier.kt
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/ArrivalBarrier.kt
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt
  - backend/contracts/commands/build.gradle.kts
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CommandOverloaded.kt
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CreateCourse.kt
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/RegisterStudent.kt
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt
  - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt
  - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/EventCatalogue.kt
  - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/StudentEvents.kt
  - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Capacity.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyRejection.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/MessageNamespace.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/MetadataKeys.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StateChangingCommand.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Tags.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/KernelContractTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdVectorsTest.kt
  - backend/serialization-jackson/build.gradle.kts
  - backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt
  - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/CommandOverloadedJsonTest.kt
  - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/GoldenEventJsonTest.kt
  - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
  - backend/serialization-jackson/src/test/resources/golden/events/CourseCreated-v1.json
  - backend/serialization-jackson/src/test/resources/golden/events/DecisionRecorded-v1.json
  - backend/serialization-jackson/src/test/resources/golden/events/StudentRegistered-v1.json
  - backend/serialization-jackson/src/test/resources/golden/events/StudentSubscribed-v1.json
  - backend/serialization-jackson/src/test/resources/golden/events/StudentUnsubscribed-v1.json
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersionsFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CoverageTiersFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/DiagramsFunctionalTest.kt
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
  - build-logic/src/main/kotlin/courses.coverage.gradle.kts
  - build-logic/src/main/kotlin/courses.root.gradle.kts
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersions.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt
  - build.gradle.kts
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0017-diagrams-rendered-to-svg.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/adr/0020-decision-records-as-diagnostic-events.md
  - docs/adr/0021-idempotency-keys-inside-the-decision.md
  - docs/adr/0022-valid-by-construction-command-values.md
  - docs/adr/0023-event-catalogue-and-versioning.md
  - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
  - docs/catalogues/business-rules.md
  - docs/catalogues/rejection-codes.md
  - docs/event-model/create-course-dark.svg
  - docs/event-model/create-course-light.svg
  - docs/event-model/create-course.md
  - docs/event-model/create-course.mmd
  - docs/event-model/overview-dark.svg
  - docs/event-model/overview-light.svg
  - docs/event-model/overview.md
  - docs/event-model/overview.mmd
  - docs/event-model/register-student-dark.svg
  - docs/event-model/register-student-light.svg
  - docs/event-model/register-student.md
  - docs/event-model/register-student.mmd
  - docs/event-model/subscribe-student-dark.svg
  - docs/event-model/subscribe-student-light.svg
  - docs/event-model/subscribe-student.md
  - docs/event-model/subscribe-student.mmd
  - docs/event-model/unsubscribe-student-dark.svg
  - docs/event-model/unsubscribe-student-light.svg
  - docs/event-model/unsubscribe-student.md
  - docs/event-model/unsubscribe-student.mmd
  - docs/templates/event-model-slice.md
  - docs/upstream/0003-remote-conflict-classification.md
  - docs/upstream/0005-target-entity-id-value-classes.md
  - docs/upstream/0014-entity-creator-without-events.md
  - governance/dependency-licences.json
  - governance/governed-paths.txt
  - gradle/libs.versions.toml
  - tooling/architecture/build.gradle.kts
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CommandContractArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/DiagnosticsIsolationArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventsPackageArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/MarkdownTable.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
  - tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/MarkdownTableTest.kt
  - tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/catalogue/RequirementsTest.kt
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt
findings:
  critical: 0
  warning: 3
  info: 5
  total: 8
  necessity: 1
status: issues_found
---

# Phase 3: Code Review Report

**Reviewed:** 2026-11-29
**Depth:** standard
**Files Reviewed:** 177
**Status:** issues_found

## Summary

I read every production file of the command service, the contracts, the serialization module, the build-logic additions
and the catalogue tooling in full, together with the test fixtures. I sampled the test suites, the ADRs, the
Event Modeling pages and the CI workflow for consistency with the code, and did not read every test line by line. The
architecture is coherent, and I found no blocker. I traced the decision models (the subscription counts, the narrow
unsubscribe boundary, the idempotency-key criterion) and the conflict-retry path (`FullJitterRetryPolicy`, the
`AsyncRetryScheduler` history semantics, the `OverloadTranslatingRetryScheduler`) against the Axon 5.4.2 sources and
found them correct. Three warnings remain: an invariant gap in the name rules, a shutdown path that can leave callers
hanging, and lenient scalar coercion in the JSON module. The five info items are stale documentation, a necessity
finding and small robustness notes.

`<structural_findings>` was not provided, and no external reviewer evidence was supplied. The necessity reference
(`necessity-review.md`) was not read, so the one necessity finding rests only on the evidence cited in it.

## Warnings

### WR-01: Invisible format characters pass the name rules and defeat course-name uniqueness

**File:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt:27-28,50`
(and `StudentName.kt:22`)
**Issue:** The "valid by construction" name rule rejects only Unicode category `Cc` (control) characters and
leading/trailing whitespace. Category `Cf` (format) characters pass: U+200B zero-width space, U+200C/U+200D, U+2060,
U+FEFF and the bidi controls U+202A-U+202E and U+2066-U+2069. Neither Kotlin's `trim()` nor the `(?U)\s+` run in
`normalizeCourseName` treats them as whitespace, and NFKC leaves them in place. Two consequences follow:
- `CourseName("Math")` and `CourseName("Ma\u200Bth")` have different `normalized` values, so the
  `course-name-taken` rule (the unique-name invariant that this project exists to demonstrate) is bypassed by anyone who
  can type an invisible character.
- A name that consists only of `\u200B` has 1 code point, no control character and no edge whitespace. It is accepted
  and is visually blank. A right-to-left override (U+202E) in a name or student name can also make a stored name
  display spoofed text in a UI.

`CourseNameTest` and `StudentNameTest` cover only control characters and U+2028, so nothing pins this gap.
**Fix:** Reject `Character.FORMAT` the way `CONTROL` is rejected, in `CourseName`, `StudentName` and `normalizeCourseName`
(strip format characters before comparing), so that the uniqueness key and the validity rule agree:
```kotlin
private fun isForbidden(codePoint: Int): Boolean =
    Character.getType(codePoint).let { it == Character.CONTROL.toInt() || it == Character.FORMAT.toInt() }

require(value.codePoints().noneMatch(::isForbidden)) { "A course name must not contain control or format characters" }
```
Add property tests with `\u200B`, `\uFEFF` and `\u202E`.

### WR-02: Shutting down the retry executor with `shutdownNow()` strands in-flight conflict retries

**File:** `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:178-181`
**Issue:** `ConflictRetryExecutor.close()` calls `executor.shutdownNow()` and ignores the returned list of dropped tasks.
Axon's `AsyncRetryScheduler.scheduleRetry` returns `DelayedMessageStream.create(retryTask.finalResult)`, and
`finalResult` is completed only by `RetryTask.run()` (Axon 5.4.2 sources, `AsyncRetryScheduler.java`). A retry that is
scheduled but not yet run when `shutdownNow()` fires is therefore never run and its future never completes, so the
caller of that command waits forever instead of getting a failure. The comment on the registration says the executor is
"the last thing to stop, so that a command handled during shutdown can still retry", which is the opposite of what
`shutdownNow()` does to pending retries. Retry delays go up to 250 ms and a 40-way race keeps many queued, so the
window is real whenever the service stops under contention.
**Fix:** Let queued delayed retries run (the default policy of `ScheduledThreadPoolExecutor` runs delayed tasks after
`shutdown()`) and bound the wait:
```kotlin
override fun close() {
    executor.shutdown()
    if (!executor.awaitTermination(SHUTDOWN_WAIT_SECONDS, TimeUnit.SECONDS)) executor.shutdownNow()
}
```
Alternatively, keep `shutdownNow()` but fail the dropped retries explicitly.

### WR-03: String-typed value deserializers accept any JSON scalar and misreport structured tokens

**File:** `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt:75-84`
**Issue:** `FromStringDeserializer` reads `p.valueAsString.orEmpty()` without checking the current token.
`getValueAsString()` returns the textual form of any scalar token, so `{"name": 12345}` or `{"name": true}` deserializes
to `StudentName("12345")` or `StudentName("true")`, and `{"code": 7}` is read as a `RejectionCode` attempt. For an
object or array token it returns `null`, so the target type's constructor reports a misleading "must hold 1 to 100
characters" for an empty string and the parser is left on `START_OBJECT`. The module's own KDoc and `CapacityDeserializer`
say a capacity is read "only from an integer JSON number, never from text", and that malformed input must fail
deserialization (D-14), so the string-typed values are inconsistent with the strictness the module claims. The
module is the shared wire contract for the BFF and Axon, so lenient coercion leaks into stored commands and into the
idempotency fingerprint (the same payload sent with `"name": 5` and `"name": "5"` fingerprints differently, because the
canonical form is built from the tree, not from the typed value).
**Fix:** Mirror `CapacityDeserializer`:
```kotlin
override fun deserialize(p: JsonParser, ctxt: DeserializationContext): T {
    if (p.currentToken() != JsonToken.VALUE_STRING) {
        return ctxt.handleUnexpectedToken(target, p) as T
    }
    val text = p.string
    ...
}
```
Add cases to `JsonRoundTripTest` for a number, a boolean, an object and an array for each string-typed value.

## Info

### IN-01: `DecisionRecorder` KDoc still describes Phase 2

**File:** `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorder.kt:7-9`
**Issue:** The KDoc says "Phase 2 ships only this interface; storing the records is the work of the phase that adds the
first decisions." Phase 3 added `DecisionRecordPublisher`, which stores the records as `DecisionRecorded` events, and
`CommandServiceConfiguration` registers it. The comment now misleads a reader about whether a production recorder
exists.
**Fix:** Replace the sentence with a pointer to `DecisionRecordPublisher` as the production recorder (ADR-0020).

### IN-02: The component suite is described as PostgreSQL-backed, and receives container images, but starts no container

**File:** `build-logic/src/main/kotlin/courses.test-suites.gradle.kts:11,88` (also `:71-80`)
**Category:** necessity
**Issue:** The convention comment and the task description say `componentTest` runs with "a PostgreSQL container". The only
component suite, `CommandServiceComponentTest`, states "proven without Axon Server or PostgreSQL" (line 72), and the
sources under `componentTest` contain no reference to PostgreSQL or Testcontainers (checked with `grep -rniE
"postgres|testcontainers"` on the source set: only that sentence matches). `useContainerImages()` still passes the
Axon Server, PostgreSQL and Ryuk images as system properties and sets the Ryuk environment on this suite, which can only
invalidate its cache for images it never uses, and `command-service/build.gradle.kts` documents the opposite
("without Axon Server or PostgreSQL"). This is generality without instantiation, and the task description printed by
`./gradlew tasks` is wrong today.
**Fix:** Correct the description and the header comment to match the real suite. Either drop `useContainerImages()` from
`componentTest` until a suite needs a container, or state that it is reserved for the query service's PostgreSQL suite.

### IN-03: Comment reflow left a one-word orphan line in two comments

**File:** `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:122-125`,
`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt:79-82`
**Issue:** Both comments contain a line with a single word ("after", "This") followed by a continuation line, from a
mechanical rewrap. They read as broken sentences. In `governance/governed-paths.txt:258` the rewrap went the other way
and left one 220-character comment line, past the 120 limit that every other line of the file keeps.
**Fix:** Rewrap the three comments by hand.

### IN-04: A record offered while `close()` runs can be stranded without being counted

**File:** `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt:93-99,115-119,123-127`
**Issue:** `record()` reads `accepting` and then calls `queue.offer`, which is not atomic with the worker's exit. If
`close()` sets `accepting = false` after the read, the worker polls an empty queue and returns, and the offer then
succeeds into a queue nobody drains. The record is neither published, dropped (`droppedCount` does not rise) nor counted
as failed, so the three counters no longer add up. The journal is best-effort by design (D-01), so the loss is
acceptable, but the silent miscount defeats the counters' purpose.
**Fix:** After `worker.join`, drain the leftover queue and add its size to `dropped`, for example
`dropped.addAndGet(queue.drainTo(ArrayList()).toLong())` in `close()`.

### IN-05: The normalised course name can be far longer than the 100-character limit, and is used as a tag value

**File:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt:27-28`
(used by `CourseCreated.normalizedName`, tag `course-name`)
**Issue:** `MAX_LENGTH` bounds the raw name to 100 code points, but NFKC expands some characters: U+FDFA becomes 18 code
points, so a valid 100-character name normalises to 1800 or more characters, which becomes an event tag value and a
criteria string. I did not verify whether Axon Server limits tag size, so this is not a confirmed defect. If it does,
`CreateCourse` would fail as a technical error at append time for a name the contract called valid, instead of as a
rejection or a validation error.
**Fix:** Either validate `normalized.codePointCount` against a bound in `CourseName.init`, or confirm that Axon Server
accepts the size and pin it with a test.

---

_Reviewed: 2026-11-29_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
