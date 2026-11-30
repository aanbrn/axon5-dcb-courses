---
phase: 03-command-walking-skeleton
verified: 2026-11-30T11:20:00Z
status: human_needed
score: 15/15 must-haves verified
covered_files: [".planning/phases/03-command-walking-skeleton/03-01-PLAN.md",".planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-02-PLAN.md",".planning/phases/03-command-walking-skeleton/03-02-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-03-PLAN.md",".planning/phases/03-command-walking-skeleton/03-03-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-04-PLAN.md",".planning/phases/03-command-walking-skeleton/03-04-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-05-PLAN.md",".planning/phases/03-command-walking-skeleton/03-05-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-06-PLAN.md",".planning/phases/03-command-walking-skeleton/03-06-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-07-PLAN.md",".planning/phases/03-command-walking-skeleton/03-07-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-08-PLAN.md",".planning/phases/03-command-walking-skeleton/03-08-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-09-PLAN.md",".planning/phases/03-command-walking-skeleton/03-09-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-10-PLAN.md",".planning/phases/03-command-walking-skeleton/03-10-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-11-PLAN.md",".planning/phases/03-command-walking-skeleton/03-11-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-12-PLAN.md",".planning/phases/03-command-walking-skeleton/03-12-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-13-PLAN.md",".planning/phases/03-command-walking-skeleton/03-13-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-14-PLAN.md",".planning/phases/03-command-walking-skeleton/03-14-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-15-PLAN.md",".planning/phases/03-command-walking-skeleton/03-15-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-16-PLAN.md",".planning/phases/03-command-walking-skeleton/03-16-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-17-PLAN.md",".planning/phases/03-command-walking-skeleton/03-17-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-18-PLAN.md",".planning/phases/03-command-walking-skeleton/03-18-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-19-PLAN.md",".planning/phases/03-command-walking-skeleton/03-19-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-20-PLAN.md",".planning/phases/03-command-walking-skeleton/03-20-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-21-PLAN.md",".planning/phases/03-command-walking-skeleton/03-21-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-22-PLAN.md",".planning/phases/03-command-walking-skeleton/03-22-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-23-PLAN.md",".planning/phases/03-command-walking-skeleton/03-23-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-24-PLAN.md",".planning/phases/03-command-walking-skeleton/03-24-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-25-PLAN.md",".planning/phases/03-command-walking-skeleton/03-25-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-26-PLAN.md",".planning/phases/03-command-walking-skeleton/03-26-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-27-PLAN.md",".planning/phases/03-command-walking-skeleton/03-27-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-28-PLAN.md",".planning/phases/03-command-walking-skeleton/03-28-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-29-PLAN.md",".planning/phases/03-command-walking-skeleton/03-29-SUMMARY.md","backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt","backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt","backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt","docs/adr/0025-uuidv7-identifiers-from-one-generator.md","tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"]
covered_digest: "v4:sha256:934ccb9db9384392b7142b1c3dd3b312af9f361754c4e4c3a8f5e3612deeb363"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 14/15
  gaps_closed:
    - "Behavior-unverified truth 10 of the previous report (`timeOrdered()` increases strictly, WR-01 of the earlier review): fixed by `MonotonicVersion7Source` (commit 16cf8a6), now proven by a regressing-clock test and an eight-thread global-order test"
  gaps_remaining: []
  regressions: []
advisory:
  - finding: "WR-01 of the current 03-REVIEW.md (open): `RANDOM_UUID_CALL` in `IdentifierArchitectureTest` does not match `Uuid.Companion.random()` or the bare import `kotlin.uuid.Uuid.Companion.random`. A grep over every backend, tooling, build-logic and platform production source finds no use today (the only `randomUUID` hit is in a build-logic functional test source set)."
    category: other
    reason: "The guard is weaker than ADR-0025 reads. Widen the regex and add a probe case. No violation exists, so it blocks nothing."
    evidence_status: "grep over production sources: no violation"
  - finding: "WR-02 of the current 03-REVIEW.md (open): `IDENTIFIER_FACTORY_SUPERTYPE` counts any constructor call after a comma as a subclass (false-positive shape), and its KDoc claims otherwise."
    category: other
    reason: "Failure mode is a spurious red build, not a missed violation. Anchor the match to a class or object header."
    evidence_status: "03-REVIEW.md"
  - finding: "WR-03 of the current 03-REVIEW.md (open): ADR-0025 line 129 says `unguessable()` 'stays lock-free', but JUG 5.2.0 takes a lock inside `TimeBasedEpochRandomGenerator.construct`."
    category: other
    reason: "A factual wording error in an accepted ADR. Reword to 'adds no lock of its own'."
    evidence_status: "03-REVIEW.md"
  - finding: "IN-01 to IN-04 of the current 03-REVIEW.md (open): '74 random bits' is 73 for `timeOrdered()`, the generator exemption is by file name only, 'whatever the wall clock does' hides that a forward clock jump persists, and ADR-0025 describes the pre-lock design in two places."
    category: other
    reason: "Info level, documentation accuracy and guard strictness; none touches a must-have."
    evidence_status: "03-REVIEW.md"
  - finding: "The NFKC name-length edge carried from the earlier report (normalised course name unbounded as a tag value; U+FDFA expands to 18 code points) is still untested on Axon Server."
    category: other
    reason: "Not confirmed as a defect. It touches SC1 ('never as technical errors'). Resolve with a test on Axon Server or a bound on the normalised length, under a tracked id."
    evidence_status: "none provided"
human_verification:
  - test: "UAT test 20 re-check: read the five `### Coming from aggregates` subsections (ADR-0020 to ADR-0024) as a reader who knows aggregates"
    expected: "Each explains what the aggregate habit is, why it fails here, and what DCB does. Verifier reading of the headings and placement: all five exist (ADR-0020:28, ADR-0021:22, ADR-0022:21, ADR-0023:19, ADR-0024:33) and the template (`docs/templates/adr.md:29-48`) carries the guidance; prose quality was verified in the previous report and the files are unchanged except ADR-0025."
    why_human: "The plan 03-26 `<human-check>` is an editorial judgment that Vale, typos, Prettier and `checkAdrs` cannot make."
  - test: "Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names"
    expected: "Verifier verdict (non-authoritative, LLM judgment): PASS. `DecisionRecorded` holds types, tags, criteria, markers and codes only. Tension for the author: for `CreateCourse` the criteria strings and the appended-event tags carry `course-name=<normalised course name>`, a transformed user-entered name; the prohibition allows tags and criteria. (The author ruled PASS in UAT test 2.)"
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened"
    expected: "Verifier verdict (non-authoritative): PASS. `SubscribeRaceIntegrationTest` asserts zero exceptions, exactly 10 subscriptions of 40 contenders and 30 `course-full` outcomes, uses the default retry bound and never purges the store. I re-ran the whole integration suite on this run (10 classes, 29 tests, 0 failures)."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains"
    expected: "Verifier verdict (non-authoritative): PASS. `EventModelPageArchitectureTest` is green (118 architecture tests) and fails when a page names a test that does not exist. It proves test names exist, not that every prose sentence matches the test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue"
    expected: "Verifier verdict (non-authoritative): PASS on a spot check; `CatalogueArchitectureTest` (drift) is green. Not every tag was read against its test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing"
    expected: "Verifier verdict (non-authoritative): PASS. `koverVerify` and `checkCoverageTiers` are green on this run; no gap-closure or review-fix commit touched the Kover configuration. Whether tests assert behaviour and do not only execute lines is a judgment."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
---

# Phase 3: Command Walking Skeleton Verification Report

**Phase Goal:** The command service enforces the core multi-entity invariants (unique course name, course capacity, per-student course limit) through DCB decisions, proven under real concurrency. Decision records and idempotency are built in from the very first event.
**Verified:** 2026-11-30
**Status:** human_needed
**Re-verification:** Yes. A report from earlier today existed (`human_needed`, 14/15, no `gaps:` section). Since then the code-review fix round changed `Version7UuidGenerator.kt`, its test, `IdentifierArchitectureTest.kt`, ADR-0025 and the business-rules catalogue (commits 16cf8a6, 6cf65b0, 30dfa8d, e060fed). I re-verified the whole phase against HEAD, not only the delta.

The phase goal is achieved. On this run I executed the full Axon Server integration suite (`:command-service:integrationTest --rerun`, 10 classes, 29 tests, 0 failures, 0 errors, 0 skipped) against a Docker Axon Server, and re-ran kernel, command-service unit, component and architecture suites (restored from the Gradle cache for identical HEAD inputs after a `clean`, so they are results for the current sources). The behaviour-unverified item of the previous report (strict ordering of `timeOrdered()` across a backwards clock step) is now closed with behavioural tests. No blockers and no failed truths. The status stays `human_needed` only because the judgment-tier prohibitions and the UAT-20 editorial check are human decisions by rule.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | SC1: commands register students, create courses (client-generated TypeIDs), subscribe and unsubscribe; duplicate normalised names, full courses, duplicate subscriptions, the 3-course limit and unknown students or courses are rejected as typed results with stable codes, never technical errors | ✓ VERIFIED | `SubscribeStudentSlice.kt`: handler checks in D-16 order (`STUDENT_NOT_FOUND`, `COURSE_NOT_FOUND`, `ALREADY_SUBSCRIBED`, `STUDENT_COURSE_LIMIT_REACHED` at `MAX_COURSES_PER_STUDENT = 3`, `COURSE_FULL`) and returns `SubscribeResult.Rejected(code)`. `CreateCourseSlice.kt`: `COURSE_ALREADY_EXISTS` and `COURSE_NAME_TAKEN` on the normalised name. Unit suite 181 tests green; `CommandServiceIntegrationTest` (4) and `RegisterStudentIntegrationTest` (3) green on Axon Server. |
| 2 | SC2: a real-Axon-Server race for the last seats ends with exactly `capacity` subscriptions, zero infrastructure errors; conflicts retried within a bounded policy | ✓ VERIFIED | `SubscribeRaceIntegrationTest`: 40 contenders, 10 seats, `AppendBarrier` forces a first-round conflict, asserts no exception, exactly 10 `Subscribed`, 30 `course-full`, 10 stored `StudentSubscribed`, `recorder.conflicts().isNotEmpty()`. Green on my rerun. `ConflictRetry.kt`: `MaxAttemptsPolicy` over a full-jitter policy filtered to `AppendEventsTransactionRejectedException`, exhaustion translated to `CommandOverloadedException`; `OverloadIntegrationTest` green. |
| 3 | SC3: a re-sent keyed command returns the original outcome and appends nothing; a rejected command is decided afresh | ✓ VERIFIED | `IdempotencyInterceptor.kt` sources `havingTags(idempotency=<key>)` inside the command's unit of work, proceeds on first use, returns the recorded outcome on a matching fingerprint and `IDEMPOTENCY_KEY_REUSED` on a mismatch. `IdempotencyIntegrationTest` (5) green on Axon Server. |
| 4 | SC4: every appended event carries its tags and its decision record; tag reflection test; narrow-boundary tests | ✓ VERIFIED | `DecisionRecordIntegrationTest` (5), `DecisionCaptureIntegrationTest` (2), `NarrowBoundariesIntegrationTest` (2), `ConditionalAppendIntegrationTest` (2), `AxonServerSerializationIntegrationTest` (4) green; `EventTagsTest` and `DecisionCaptureTest` in the 181 unit tests green. |
| 5 | SC5: prose tests with rule tags, architecture tests, Kover high threshold, Event Modeling per slice | ✓ VERIFIED | Architecture suite 118 tests, 0 failed (includes catalogue drift, prose-name and event-model-page rules). `checkAdrs checkDiagrams checkCoverageTiers koverVerify` all BUILD SUCCESSFUL on this run; `spotlessCheck` up to date. `docs/event-model/` holds `.mmd`, light and dark SVG and a page for register-student, create-course, subscribe-student, unsubscribe-student plus the overview. |
| 6 | G-03-20 (03-26): ADR-0020 to ADR-0024 each carry `### Coming from aggregates` with the per-ADR contrast, no decision changed | ✓ VERIFIED | The heading exists in all five ADRs (lines 28, 22, 21, 19, 33). Unchanged since the previous report's full read. Editorial quality is a human item. |
| 7 | G-03-20 recurrence guard (03-26): template guidance and DOC-03 ROADMAP clause | ✓ VERIFIED | `docs/templates/adr.md:29-30,46` carry guidance and heading; ROADMAP DOC-03 row (line 384) carries the clause. |
| 8 | G-03-114 one source (03-27): entity IDs on `timeOrdered()`, idempotency keys on `unguessable()`, no other production UUID source | ✓ VERIFIED | Grep for `randomUUID`, `Uuid.random`, `Uuid.Companion.random`, `generateV4`, `nameUUIDFromBytes`, `com.fasterxml.uuid` over `backend`, `build-logic`, `tooling`, `platform` production sources: only the JUG import in `Version7UuidGenerator.kt` (one `UUID.randomUUID()` in a build-logic `functionalTest` test source, outside production scope). |
| 9 | 03-27: `Version7UuidGenerator` returns RFC 9562 v7 UUIDs with the IETF variant; `unguessable()` draws fresh bits per call | ✓ VERIFIED | `Version7UuidGenerator.kt` over `Generators.timeBasedEpochGenerator()` and `timeBasedEpochRandomGenerator()`; `Version7UuidGeneratorTest` (8 tests, 0 failures) asserts version, variant, timestamp window, counter steps for `timeOrdered` and none for `unguessable`, 100 000 distinct draws over 8 threads. |
| 10 | 03-27: `timeOrdered()` increases strictly within the process (previously behaviour-unverified, WR-01) | ✓ VERIFIED | `MonotonicVersion7Source.next()` keeps `lastMillis = max(clock, lastMillis)` under `synchronized` and feeds it to JUG's `construct`. Behavioural tests, green on this run: `time-ordered UUIDs keep increasing when the wall clock steps backwards` (clock `T,T,T-1,T-500,T+1`, asserts strictly increasing UUIDs and clamped timestamps) and `time-ordered UUIDs of eight threads increase in the order of the draws although the clock jumps about` (ticket under the lock, global order). Non-test-presence evidence, so no longer PRESENT_BEHAVIOR_UNVERIFIED. |
| 11 | 03-27: `UuidGenerator.instance` selected once through `ServiceLoader`; kernel registers none | ✓ VERIFIED | `UuidGeneratorTest` (kernel suite 99 tests, 0 failed). The real registration path of `instance` is untested (IN-05 of an earlier review, info). |
| 12 | G-03-114 Axon half (03-28): every `IdentifierFactory` identifier in the command service is a UUIDv7 from the kernel generator; exactly one factory | ✓ VERIFIED | `UuidGeneratorIdentifierFactoryTest`, `CommandServiceComponentTest` (13, Spring context) and `CommandServiceIntegrationTest` (Axon Server) green; one `META-INF/services/org.axonframework.common.IdentifierFactory` registration. |
| 13 | 03-28: an architecture rule fails the build on JDK random UUID calls, JUG imports outside the generator file, and a second `IdentifierFactory` subclass | ✓ VERIFIED | `IdentifierArchitectureTest` (7 tests, 0 failures). The fix round widened it to method references, `nameUUIDFromBytes`, `Uuid.random`/`generateV4` and fully qualified JUG use. Residual bypass `Uuid.Companion.random()` is advisory WR-01. |
| 14 | IDEM-04 and the catalogue (03-27, 03-28) | ✓ VERIFIED | `REQUIREMENTS.md:84` carries the one-source and Axon clauses; catalogue regenerated at e060fed; the drift test in the architecture suite is green. |
| 15 | G-03-114 record (03-29): ADR-0025 and pointers | ✓ VERIFIED | ADR-0025 exists and now records the monotonic timestamp (lines 123-129, Confirmation 187-204); ADR-0007, ADR-0020 and ADR-0021 point to it; `checkAdrs` green. One wording error remains (line 129 `lock-free`, advisory WR-03). |

**Score:** 15/15 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `backend/command-service/.../slice/subscribe/SubscribeStudentSlice.kt` | Two-axis DCB decision, 3-course limit and capacity | ✓ VERIFIED | 219 lines, `@EventCriteriaBuilder` either-of two tag criteria, handler wired through `@InjectEntity`, covered by unit and Axon Server tests |
| `backend/command-service/.../slice/createcourse/CreateCourseSlice.kt` | Course id and normalised-name boundary | ✓ VERIFIED | `course=<id>` or `course-name=<normalised>` criteria, two rejection codes |
| `backend/command-service/.../slice/registerstudent`, `.../unsubscribe` | Slices | ✓ VERIFIED | Present, registered, tested |
| `backend/command-service/.../idempotency/IdempotencyInterceptor.kt` | Key inside the decision | ✓ VERIFIED | Sources key tag in the unit of work; fingerprint comparison |
| `backend/command-service/.../retry/ConflictRetry.kt` | Bounded conflict retry, typed overload | ✓ VERIFIED | Wired through `CONFLICT_RETRY_DECORATION_ORDER` in the configuration enhancer |
| `backend/command-service/.../capture/*` | Decision record capture and journal | ✓ VERIFIED | Engine, publisher, recorder, reference provider; integration tests read `DecisionRecorded` back from the store |
| `backend/contracts/kernel/.../Version7UuidGenerator.kt`, `UuidGenerator.kt`, `TypedId.kt`, `IdempotencyKey.kt` | One identifier source | ✓ VERIFIED | Wired; ordering contract now tested |
| `tooling/architecture/.../IdentifierArchitectureTest.kt` | Build guard | ✓ VERIFIED | 7 tests; known weak spots are advisory |
| `docs/adr/0020`..`0025`, `docs/templates/adr.md`, `docs/event-model/*` | Records and slice descriptions | ✓ VERIFIED | `checkAdrs`, `checkDiagrams` green |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| `TypedIdCompanion.random()` | `UuidGenerator.instance.timeOrdered()` | direct call | WIRED | `TypedId.kt` |
| `IdempotencyKey.random()` | `UuidGenerator.instance.unguessable()` | direct call | WIRED | `IdempotencyKey.kt` |
| `Version7UuidGenerator.timeOrdered()` | `MonotonicVersion7Source.next()` | delegation | WIRED | `Version7UuidGenerator.kt` |
| Axon `IdentifierFactory` | `UuidGeneratorIdentifierFactory` | `META-INF/services` | WIRED | Unit, component and Axon Server tests |
| Command bus | conflict retry and idempotency interceptor | configuration enhancer and decoration order | WIRED | Exercised by the green integration suite |
| `SubscribeStudentHandler` | `SubscriptionDecision` | `@InjectEntity(idResolver = SubscriptionIdResolver)` | WIRED | Race test exercises the real path |
| ADR-0007, ADR-0020, ADR-0021 | ADR-0025 | dated More Information note | WIRED | grep |

### Data-Flow Trace (Level 4)

No rendered UI. The decision data flows from the Axon Server DCB store through criteria-based sourcing into the decision model and back as a conditional append, as the race test and `ConditionalAppendIntegrationTest` show on a real store (counts of 10 of 40 are read back from the store, not from the command results alone). Identifiers flow from `UuidGenerator` to command id, `decision` tag and stored events, read back from Axon Server by `CommandServiceIntegrationTest`. FLOWING.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Full Axon Server integration suite | `./gradlew :command-service:integrationTest --rerun` on Docker (colima) | 10 classes, 29 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESSFUL in 41 s | ✓ PASS |
| Kernel, command-service unit, component, architecture suites | `cleanTest` plus `test`, `componentTest`, `architectureTest` | kernel 99, unit 181, component 13, architecture 118 (and 43 tooling), 0 failed, 0 skipped | ✓ PASS |
| Ordering fix | `Version7UuidGeneratorTest` | 8 tests, 0 failures, including regressing-clock and eight-thread global-order tests | ✓ PASS |
| Gates | `./gradlew koverVerify checkAdrs checkDiagrams checkCoverageTiers` | BUILD SUCCESSFUL | ✓ PASS |
| No version 4 generation in production sources | grep, see truth 8 | only the JUG import in the generator | ✓ PASS |

### Probe Execution

Step 7c: SKIPPED. No `probe-*.sh` is declared by any phase plan and none exists under `scripts/*/tests/`.

### Requirements Coverage

All 20 phase requirement IDs appear in the `requirements:` field of at least one PLAN and are mapped to Phase 3 in REQUIREMENTS.md. The gap-closure plans also declare DOC-03 and IDEM-04 (mapped to Phase 2, Complete; the scope note at the end of REQUIREMENTS.md records the Phase 3 extension of IDEM-04). No orphaned requirement.

| Requirement | Source Plan(s) | Status | Evidence |
| ----------- | -------------- | ------ | -------- |
| COURSE-01, COURSE-02 | 03-08, 03-11 | ✓ SATISFIED | `CreateCourseSlice.kt`, `CreateCourseTest`, `CommandServiceIntegrationTest` |
| COURSE-07, STUD-02 | 03-12 | ✓ SATISFIED | `COURSE_NOT_FOUND`, `STUDENT_NOT_FOUND` codes in the subscribe handler, `SubscribeStudentTest` |
| STUD-01 | 03-01, 03-02, 03-10 | ✓ SATISFIED | `RegisterStudentTest`, `RegisterStudentIntegrationTest` |
| SUBS-01, SUBS-02, SUBS-03, SUBS-06 | 03-12 | ✓ SATISFIED | Subscribe and unsubscribe slices and tests |
| SUBS-05, SUBS-07 | 03-05, 03-17 | ✓ SATISFIED | `SubscribeRaceIntegrationTest`, `OverloadIntegrationTest`, `ConflictRetry.kt` |
| IDEM-01, IDEM-02 | 03-02, 03-13, 03-18 | ✓ SATISFIED | `IdempotencyInterceptor.kt`, `IdempotencyIntegrationTest`, client-generated TypeIDs (the HTTP header belongs to the BFF phase) |
| DEMO-01 | 03-04, 03-07, 03-16 | ✓ SATISFIED | `DecisionRecorded` capture and journal tests |
| TEST-01, TEST-02, TEST-06, TEST-08, TEST-15 | 03-01 to 03-25 | ✓ SATISFIED | Given-when-then and narrow-boundary tests, `EventTagsTest`, 118 Konsist tests, `koverVerify`, rule tags and catalogue drift test |
| DOC-05 | 03-06, 03-09, 03-19, 03-23 | ✓ SATISFIED | Four slice pages and the overview with rendered SVGs |
| DOC-03, IDEM-04 (gap closure) | 03-26 to 03-29 | ✓ SATISFIED | Truths 6, 7, 8 to 15 |

**Bookkeeping drift (WARNING, not a gap):** `.planning/REQUIREMENTS.md` still shows 14 of the 20 phase IDs unchecked and `Pending` (COURSE-01, COURSE-02, STUD-01, SUBS-05, SUBS-07, IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05), and the ROADMAP header `[ ] Phase 3` is open. The code satisfies all 20; the phase-completion step should tick them.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `IdentifierArchitectureTest.kt` | 178-188 | `Uuid.Companion.random()` bypass; comma-prefixed call false positive (WR-01, WR-02 of 03-REVIEW.md) | ⚠️ Warning | Guard weaker or noisier than documented; no violation exists |
| `docs/adr/0025-...md` | 129 | 'stays lock-free' contradicts JUG's internal lock (WR-03) | ⚠️ Warning | Wording error in an accepted ADR |
| `Version7UuidGenerator.kt`, ADR-0025 | various | IN-01 to IN-04 | ℹ️ Info | Documentation accuracy |
| `TBD`/`FIXME`/`XXX` grep over `backend/contracts/kernel/src/main`, `backend/command-service/src/main`, ADR-0025 | - | none found | ℹ️ Info | No unreferenced debt markers |

### Human Verification Required

#### 1. UAT test 20 re-check: do the five aggregate bridges read well?

**Test:** Read the `### Coming from aggregates` subsection of ADR-0020 to ADR-0024.
**Expected:** Each tells a reader who knows aggregates what the aggregate habit is, why it fails here, and what DCB does.
**Why human:** The plan 03-26 human check is an editorial judgment.

#### 2. Judgment-tier prohibitions (03-07, 03-17/03-18, 03-19, 03-24, 03-21)

**Test:** Review the six non-authoritative verifier verdicts in the frontmatter (all PASS).
**Expected:** Accept or overrule. These are `unverified-prohibition` flags, not silent passes.
**Why human:** Judgment-tier prohibitions need explicit human resolution (ADR-550 D4).

#### 3. Optional: triage the open review findings

**Test:** Decide on WR-01 to WR-03 and IN-01 to IN-04 of `03-REVIEW.md` (all `open` in `03-REVIEW-DISPOSITION.md`): fix, defer or accept.
**Expected:** Each gets a disposition. None blocks the phase goal.
**Why human:** Author triage; they are advisory here.

### Gaps Summary

No gaps and no blockers. All five roadmap success criteria and all ten gap-closure must-haves hold on HEAD, confirmed by my own run of the Axon Server integration suite and the unit, component, kernel and architecture suites. The one behaviour-unverified truth of the earlier report (strict ordering across a backwards clock step) is fixed and covered by two behavioural tests. Open items are advisory only: three review warnings about the identifier guard and an ADR sentence, four info findings, and the untested NFKC expanding-name edge. Qodana was not re-run by the verifier.

---

_Verified: 2026-11-30_
_Verifier: Claude (gsd-verifier)_
