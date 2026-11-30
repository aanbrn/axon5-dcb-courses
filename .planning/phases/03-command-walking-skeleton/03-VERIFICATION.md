---
phase: 03-command-walking-skeleton
verified: 2026-11-30T16:00:00Z
status: human_needed
score: 15/16 must-haves verified
covered_files: [".planning/phases/03-command-walking-skeleton/03-01-PLAN.md",".planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-02-PLAN.md",".planning/phases/03-command-walking-skeleton/03-02-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-03-PLAN.md",".planning/phases/03-command-walking-skeleton/03-03-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-04-PLAN.md",".planning/phases/03-command-walking-skeleton/03-04-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-05-PLAN.md",".planning/phases/03-command-walking-skeleton/03-05-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-06-PLAN.md",".planning/phases/03-command-walking-skeleton/03-06-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-07-PLAN.md",".planning/phases/03-command-walking-skeleton/03-07-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-08-PLAN.md",".planning/phases/03-command-walking-skeleton/03-08-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-09-PLAN.md",".planning/phases/03-command-walking-skeleton/03-09-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-10-PLAN.md",".planning/phases/03-command-walking-skeleton/03-10-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-11-PLAN.md",".planning/phases/03-command-walking-skeleton/03-11-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-12-PLAN.md",".planning/phases/03-command-walking-skeleton/03-12-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-13-PLAN.md",".planning/phases/03-command-walking-skeleton/03-13-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-14-PLAN.md",".planning/phases/03-command-walking-skeleton/03-14-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-15-PLAN.md",".planning/phases/03-command-walking-skeleton/03-15-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-16-PLAN.md",".planning/phases/03-command-walking-skeleton/03-16-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-17-PLAN.md",".planning/phases/03-command-walking-skeleton/03-17-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-18-PLAN.md",".planning/phases/03-command-walking-skeleton/03-18-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-19-PLAN.md",".planning/phases/03-command-walking-skeleton/03-19-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-20-PLAN.md",".planning/phases/03-command-walking-skeleton/03-20-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-21-PLAN.md",".planning/phases/03-command-walking-skeleton/03-21-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-22-PLAN.md",".planning/phases/03-command-walking-skeleton/03-22-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-23-PLAN.md",".planning/phases/03-command-walking-skeleton/03-23-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-24-PLAN.md",".planning/phases/03-command-walking-skeleton/03-24-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-25-PLAN.md",".planning/phases/03-command-walking-skeleton/03-25-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-26-PLAN.md",".planning/phases/03-command-walking-skeleton/03-26-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-27-PLAN.md",".planning/phases/03-command-walking-skeleton/03-27-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-28-PLAN.md",".planning/phases/03-command-walking-skeleton/03-28-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-29-PLAN.md",".planning/phases/03-command-walking-skeleton/03-29-SUMMARY.md","backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt","backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt","backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt","docs/adr/0025-uuidv7-identifiers-from-one-generator.md","tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"]
covered_digest: "v4:sha256:f8c6f9a1bb6d2172e68819035b199e24b422fe01d97ecefa14092d64b786fe58"
behavior_unverified: 1
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 15/15
  gaps_closed:
    - "Advisory WR-01, WR-02 and WR-03 of the earlier review (identifier-rule bypass through `Uuid.Companion`, comma-prefixed constructor false positive, ADR-0025 'lock-free' wording): fixed in the review-fix rounds (2a6afc8, fe2aaeb, 0f2761a, 3200489; ADR line 130 now reads 'adds no lock of its own beyond the one inside JUG')"
  gaps_remaining: []
  regressions: []
advisory:
  - finding: "WR-12, WR-13 and IN-20 of the fifth review round (deferred): the regular-expression identifier rule in `IdentifierArchitectureTest` still has bypasses (an anonymous `IdentifierFactory` object inside an argument list, an import of `Uuid.Companion` without a member). A grep over every backend, tooling, build-logic and platform source finds no violation."
    category: other
    reason: "Limit of the regex approach; the author stopped the review loop on 2026-11-30 and a pending todo replaces the regexes with type-resolved checks. No violation exists, so it blocks nothing."
    evidence_status: "grep over production sources: only the JUG import in `Version7UuidGenerator.kt`; todo 2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks"
  - finding: "WR-10, WR-14, IN-21 (deferred) and IN-16 to IN-19 (deferred) and IN-05 (open) of 03-REVIEW-DISPOSITION.md: test-helper refinements of `inParallel`, ADR and upstream-record wording, and the untested `ServiceLoader` substitution path of `UuidGenerator`."
    category: other
    reason: "Test-fixture or documentation accuracy; production code is unaffected and none touches a must-have."
    evidence_status: "03-REVIEW-DISPOSITION.md"
  - finding: "The NFKC name-length edge (the normalised course name is unbounded as a tag value; U+FDFA expands to 18 code points, so a 100-code-point name can normalise to 1800) is still untested on Axon Server."
    category: other
    reason: "Not confirmed as a defect. It touches SC1 ('never as technical errors'). Resolve with a test on Axon Server or a bound on the normalised length, under a tracked id."
    evidence_status: "none provided"
behavior_unverified_items:
  - truth: "Goal clause: the per-student course limit, like the unique name and the capacity, is proven under real concurrency"
    test: "On Axon Server, one registered student subscribes to four existing courses from four threads at once (append barrier as in `SubscribeRaceIntegrationTest`), each course with free seats"
    expected: "Exactly three `Subscribed` and one `STUDENT_COURSE_LIMIT_REACHED` rejection, three stored `StudentSubscribed` events for the student, zero exceptions, and a recorded conflict on the student axis"
    why_human: "The limit is decided on the student axis of `SubscriptionDecision`. The 40-student race uses 40 different students, so only the course axis is contended there, and no integration test subscribes one student to several courses concurrently. The student axis is proven by criteria-containment unit tests and by the generic overlapping-criteria append test, not by a race. Presence and wiring cannot show that the append condition of the student axis conflicts as intended."
human_verification:
  - test: "Decide how to close the per-student-limit race gap (see `behavior_unverified_items`): add the four-course race test, or accept the unit and overlap evidence"
    expected: "Either a green real-Axon-Server race test for one student over four courses, or an explicit acceptance recorded in the verification"
    why_human: "The roadmap SC2 names only the last seats, so this is a judgment on how far the goal sentence 'proven under real concurrency' reaches. The cost of the test is small (the fixture and barrier exist)."
  - test: "UAT test 21: run the phase branch through GitHub Actions and read the `Integration tests and coverage` job"
    expected: "The job summary shows the coverage table, the `coverage-report` artifact exists, the build job excludes the root `koverVerify`, and the 30 minute job timeout holds"
    why_human: "Blocked in UAT: the phase branch has not been pushed (there is no `origin/gsd/phase-03-command-walking-skeleton`), so the workflow `.github/workflows/ci.yml` lines 113-169 cannot be exercised locally. The previous report did not list this item."
  - test: "UAT test 20 re-check: read the five `### Coming from aggregates` subsections (ADR-0020 to ADR-0024) as a reader who knows aggregates"
    expected: "Each explains what the aggregate habit is, why it fails here, and what DCB does. All five headings exist (ADR-0020:28, ADR-0021:22, ADR-0022:21, ADR-0023:19, ADR-0024:33) and `docs/templates/adr.md` carries the guidance."
    why_human: "The plan 03-26 `<human-check>` is an editorial judgment that Vale, typos, Prettier and `checkAdrs` cannot make."
  - test: "Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names"
    expected: "Verifier verdict (non-authoritative, LLM judgment): PASS. `DecisionRecorded` holds types, tags, criteria, markers and codes only (fields: commandId, commandType, attempt, sourcingCriteria, markers, outcome, codes, appendedEvents as type and tag pairs). Tension for the author: for `CreateCourse` the criteria strings and appended-event tags carry `course-name=<normalised course name>`, a transformed user-entered name; the prohibition allows tags and criteria. The author ruled PASS in UAT test 2."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened"
    expected: "Verifier verdict (non-authoritative): PASS. `SubscribeRaceIntegrationTest` runs 40 threads, asserts zero exceptions, exactly 10 `Subscribed`, 30 `course-full`, 10 stored events, uses the default retry bound, asserts nothing on timing and never purges the store. `DecisionCaptureIntegrationTest` and `IdempotencyIntegrationTest` race creations and registrations the same way. I re-ran all 10 integration classes (29 tests, 0 failures) in this run."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains"
    expected: "Verifier verdict (non-authoritative): PASS. `EventModelPageArchitectureTest` is green (118 architecture tests) and fails when a page names a test that does not exist. It proves test names exist, not that every prose sentence matches the test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue"
    expected: "Verifier verdict (non-authoritative): PASS on a spot check; the catalogue drift test is green. Not every tag was read against its test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing"
    expected: "Verifier verdict (non-authoritative): PASS. `build/reports/kover/tier-check.txt` shows the whole backend at 97.2 % line and 90.3 % branch against bounds of 80 and 70, and the high tier at 98.1 % line and 91.0 % branch against bounds of 95 and 90; the bounds equal the D-32 values. Whether the tests assert behaviour and do not only execute lines is a judgment."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
---

# Phase 3: Command Walking Skeleton Verification Report

**Phase Goal:** The command service enforces the core multi-entity invariants (unique course name, course capacity, per-student course limit) through DCB decisions, proven under real concurrency. Decision records and idempotency are built in from the very first event.
**Verified:** 2026-11-30
**Status:** human_needed
**Re-verification:** Yes. A report from earlier today existed (`human_needed`, 15/15, no `gaps:` section). Since then the review-fix rounds changed only test code, the identifier architecture test, ADR-0025 and event-model prose (no production source under `backend/*/src/main`). I re-verified the whole phase against HEAD (`ef2810a`), not only the delta, and I applied the verification rules afresh. That surfaced one truth the earlier report did not check (the real-concurrency proof of the per-student limit) and one human item it omitted (UAT test 21).

The phase goal is substantially achieved. Two of the three named invariants (unique course name, course capacity) are proven on a real Axon Server under concurrency, and idempotency and decision records are built into every command path. The third (per-student limit) is decided by a correctly built two-axis boundary, but no test races one student across several courses on Axon Server, so that clause of the goal is present and wired but not behaviourally proven. No truth failed and there are no blockers. The status is `human_needed` for that reason, for UAT test 21 and for the judgment-tier prohibitions.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | SC1: commands register students, create courses (client-generated TypeIDs), subscribe and unsubscribe; duplicate normalised names, full courses, duplicate subscriptions, the 3-course limit and unknown students or courses are rejected as typed results with stable codes, never technical errors | ✓ VERIFIED | `SubscribeStudentSlice.kt:207-218`: handler checks in the D-16 order (`STUDENT_NOT_FOUND`, `COURSE_NOT_FOUND`, `ALREADY_SUBSCRIBED`, `STUDENT_COURSE_LIMIT_REACHED` at `MAX_COURSES_PER_STUDENT = 3`, `COURSE_FULL`) and returns `SubscribeResult.Rejected(code)`. `CreateCourseSlice.kt:134-147`: `COURSE_ALREADY_EXISTS`, `COURSE_NAME_TAKEN` on the normalised name. My run: unit suite 181 tests, component 13, 0 failures; `CommandServiceIntegrationTest` (4) and `RegisterStudentIntegrationTest` (3) green on Axon Server. |
| 2 | SC2: a real-Axon-Server race for the last seats ends with exactly `capacity` subscriptions and zero infrastructure errors; conflicts retried within a bounded policy | ✓ VERIFIED | `SubscribeRaceIntegrationTest`: 40 contenders on 40 threads, 10 seats, `AppendBarrier` forces a first-round conflict; asserts no exception, exactly 10 `Subscribed`, 30 `course-full`, 10 stored `StudentSubscribed`, no `Failed` record, `recorder.conflicts().isNotEmpty()`. Green on my `--rerun-tasks` run. `ConflictRetry.kt`: `MaxAttemptsPolicy` over `FilteringRetryPolicy` (conflict only) over full jitter; exhaustion becomes `CommandOverloadedException`; `OverloadIntegrationTest` green. Retry registered at `CONFLICT_RETRY_DECORATION_ORDER` in `CommandServiceConfigurationEnhancer.kt:145`. |
| 3 | SC3: a re-sent keyed command returns the original outcome and appends nothing; a rejected command is decided afresh | ✓ VERIFIED | `IdempotencyInterceptor.kt:83-120`: sources `havingTags(idempotency=<key>)` through the transaction of the command (so the key joins the append criteria), proceeds on first use, restores the success on a matching fingerprint, answers `IDEMPOTENCY_KEY_REUSED` on a mismatch. Registered in the enhancer at line 104-108. `IdempotencyIntegrationTest` (5, including a 10-way same-key race and a resend after an unsubscription) green on Axon Server. |
| 4 | SC4: every appended event carries its tags and its decision record (criteria, marker, outcome, retries); tag reflection test; narrow-boundary no-conflict tests | ✓ VERIFIED | `DecisionRecorded` holds `sourcingCriteria`, `knowledgeMarker`, `appendCriteria`, `appendMarker`, `outcome`, `rejectionCode`, `attempt`, `appendedEvents` with tags. `DecisionRecordIntegrationTest` (5), `DecisionCaptureIntegrationTest` (2), `NarrowBoundariesIntegrationTest` (2), `ConditionalAppendIntegrationTest` (2), `AxonServerSerializationIntegrationTest` (4) green; `EventTagsTest` (9 cases over the whole event catalogue) green. |
| 5 | SC5: prose tests with rule tags, architecture tests, Kover high threshold, Event Modeling per slice | ✓ VERIFIED | Architecture suite 118 tests, 0 failed (`--no-build-cache`, fresh). `koverVerify`, `checkCoverageTiers`, `checkAdrs`, `checkDiagrams` BUILD SUCCESSFUL. `tier-check.txt`: high tier 98.1 % line / 91.0 % branch (bounds 95 / 90), whole backend 97.2 % / 90.3 % (bounds 80 / 70). `docs/event-model/` holds `.mmd`, light and dark SVG and a page for register-student, create-course, subscribe-student, unsubscribe-student, plus the overview. |
| 6 | Goal clause, unique name under real concurrency | ✓ VERIFIED | `DecisionCaptureIntegrationTest` `concurrent creations of one name conflict, are retried and end with exactly one course`: 12 threads, one name, 12 different course IDs. `CourseCreationDecision` boundary is `course=<id>` or `course-name=<normalised>`. Green. |
| 7 | Goal clause, capacity under real concurrency | ✓ VERIFIED | Truth 2. |
| 8 | Goal clause, per-student limit proven under real concurrency | ⚠️ PRESENT_BEHAVIOR_UNVERIFIED | `SubscriptionDecision.criteria` has the student axis (`student=<id>` restricted to `StudentRegistered`, `StudentSubscribed`, `StudentUnsubscribed`) and the handler rejects at `coursesHeld >= 3`. Unit tests cover the limit cases and the criteria containment; `ConditionalAppendIntegrationTest` proves the generic overlapping-criteria rejection. But `grep "SubscribeStudent(" integrationTest/` shows every concurrent subscribe uses a distinct student (the race uses 40 students, `NarrowBoundariesIntegrationTest` uses disjoint pairs), and there is no `limit` in any integration test. No test contends the student axis. Plan 03-12 threat T-03-13 records 'concurrency proof in plan 03-17'; 03-17 proves capacity only. See `behavior_unverified_items`. |
| 9 | G-03-20 (03-26): ADR-0020 to ADR-0024 each carry `### Coming from aggregates` with the per-ADR contrast, no decision changed | ✓ VERIFIED | The heading exists in all five ADRs (lines 28, 22, 21, 19, 33). Editorial quality is a human item. |
| 10 | G-03-20 recurrence guard (03-26): template guidance and DOC-03 ROADMAP clause | ✓ VERIFIED | `docs/templates/adr.md` carries guidance and heading; the ROADMAP DOC-03 row carries the clause. |
| 11 | G-03-114 one source (03-27): entity IDs on `timeOrdered()`, idempotency keys on `unguessable()`, no other production UUID source | ✓ VERIFIED | My grep for `randomUUID`, `Uuid.random`, `Uuid.Companion.random`, `generateV4`, `nameUUIDFromBytes`, `com.fasterxml.uuid`, `generateV7` over `backend`, `build-logic`, `tooling`, `platform`: the JUG import appears only in `Version7UuidGenerator.kt` (main) and `ClockedUuidV7Generator.kt` (test fixture); the other `randomUUID` hits are in test sources (`DecisionRecordPublisherTest`, a build-logic `functionalTest`). |
| 12 | 03-27: `Version7UuidGenerator` returns RFC 9562 v7 UUIDs with the IETF variant; `unguessable()` draws fresh bits per call; `timeOrdered()` increases strictly even when the clock steps back | ✓ VERIFIED | `Version7UuidGeneratorTest` in the kernel suite (98 tests, 0 failed, fresh with `--no-build-cache`) covers version, variant, timestamp window, a regressing clock (`T,T,T-1,T-500,T+1`) and eight-thread global order. These are behavioural tests, so the ordering invariant has behavioural evidence. |
| 13 | 03-27: `UuidGenerator.instance` selected once through `ServiceLoader`; kernel registers none | ✓ VERIFIED | `UuidGeneratorTest` green. The real substitution path through `ServiceLoader` has one implementation and is untested (IN-05, info, still open). |
| 14 | G-03-114 Axon half (03-28): every `IdentifierFactory` identifier in the command service is a UUIDv7 from the kernel generator; exactly one factory; an architecture rule guards it | ✓ VERIFIED | `UuidGeneratorIdentifierFactoryTest`, `CommandServiceComponentTest` (13, Spring context), `CommandServiceIntegrationTest` (`every identifier that Axon generated for the flow is a UUIDv7`) green; `IdentifierArchitectureTest` (7) green in the 118. Known regex limits are the deferred advisories. |
| 15 | IDEM-04 and the catalogue (03-27, 03-28) | ✓ VERIFIED | `REQUIREMENTS.md:84` carries the one-source and Axon clauses; catalogue drift test green. |
| 16 | G-03-114 record (03-29): ADR-0025 and pointers | ✓ VERIFIED | ADR-0025 exists; its line 130 now reads 'adds no lock of its own beyond the one inside JUG' (WR-03 fixed); ADR-0007, ADR-0020 and ADR-0021 point to it; `checkAdrs` green. |

**Score:** 15/16 truths verified (1 present, behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `backend/command-service/.../slice/subscribe/SubscribeStudentSlice.kt` | Two-axis DCB decision, 3-course limit and capacity | ✓ VERIFIED | 219 lines, `@EventCriteriaBuilder` either-of two tag criteria, `@InjectEntity(idResolver = ...)`, exact integer counts, unit tests cover the full capacity grid 1..10 |
| `backend/command-service/.../slice/createcourse/CreateCourseSlice.kt` | Course id and normalised-name boundary | ✓ VERIFIED | `course=<id>` or `course-name=<normalised>` criteria, two rejection codes |
| `.../slice/registerstudent`, `.../slice/unsubscribe` | Slices | ✓ VERIFIED | Present, registered, tested |
| `.../idempotency/IdempotencyInterceptor.kt` | Key inside the decision | ✓ VERIFIED | Sources the key tag in the unit of work; fingerprint comparison; wired in the enhancer |
| `.../retry/ConflictRetry.kt` | Bounded conflict retry, typed overload | ✓ VERIFIED | Wired through `CONFLICT_RETRY_DECORATION_ORDER` |
| `.../capture/*` | Decision record capture and journal | ✓ VERIFIED | `DecisionCaptureEngine` decorates the `EventStorageEngine`; integration tests read `DecisionRecorded` back from the store |
| `backend/contracts/kernel/.../Version7UuidGenerator.kt`, `UuidGenerator.kt`, `TypedId.kt`, `IdempotencyKey.kt` | One identifier source | ✓ VERIFIED | Wired; ordering contract tested |
| `tooling/architecture/.../IdentifierArchitectureTest.kt` | Build guard | ✓ VERIFIED | 7 tests; deferred regex limits are advisory |
| `docs/adr/0020`..`0026`, `docs/templates/adr.md`, `docs/event-model/*` | Records and slice descriptions | ✓ VERIFIED | `checkAdrs`, `checkDiagrams` green |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| `TypedIdCompanion.random()` | `UuidGenerator.instance.timeOrdered()` | direct call | WIRED | `TypedId.kt` |
| `IdempotencyKey.random()` | `UuidGenerator.instance.unguessable()` | direct call | WIRED | `IdempotencyKey.kt` |
| Axon `IdentifierFactory` | `UuidGeneratorIdentifierFactory` | `META-INF/services` | WIRED | Unit, component and Axon Server tests |
| Command bus | conflict retry | `registerDecorator(CommandBus, CONFLICT_RETRY_DECORATION_ORDER)` | WIRED | Enhancer line 145; race test exercises it |
| Command handling | idempotency interceptor and rejection-code interceptor | `HandlerInterceptorRegistry` | WIRED | Enhancer lines 104-108 |
| Event storage | decision capture | `registerDecorator(EventStorageEngine, CAPTURE_DECORATION_ORDER)` | WIRED | Enhancer line 116 |
| `SubscribeStudentHandler` | `SubscriptionDecision` | `@InjectEntity(idResolver = SubscriptionIdResolver)` | WIRED | Race test exercises the real path |
| ADR-0007, ADR-0020, ADR-0021 | ADR-0025 | dated More Information note | WIRED | grep |

### Data-Flow Trace (Level 4)

No rendered UI. Decision data flows from the Axon Server DCB store through criteria-based sourcing into the decision model and back as a conditional append. The race test reads the 10 of 40 outcome back from the store, not only from command results. Identifiers flow from `UuidGenerator` to command id, `decision` tag and stored events, read back by `CommandServiceIntegrationTest`. FLOWING.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Command-service unit, component and Axon Server integration suites | `./gradlew :command-service:test :command-service:componentTest :command-service:integrationTest --rerun-tasks` (Docker/colima) | unit 181, component 13, integration 29 (10 classes), 0 failures, 0 errors, 0 skipped; BUILD SUCCESSFUL in 1m 13s | ✓ PASS |
| Kernel and architecture suites, fresh | `:contracts-kernel:cleanTest :tooling:architecture:cleanArchitectureTest ... --no-build-cache` | kernel 98 tests, architecture 118 tests, 0 failed, 0 skipped | ✓ PASS |
| Gates | `koverVerify checkAdrs checkDiagrams checkCoverageTiers` | BUILD SUCCESSFUL; tier table: high 98.1 / 91.0 against 95 / 90, backend 97.2 / 90.3 against 80 / 70 | ✓ PASS |
| Backstop truth (03-12): exact seat and course counts | `a course of any capacity from one to ten accepts a student exactly while seats remain` (loops capacity 1..10 and taken 0..capacity) inside the 181 green unit tests | passes | ✓ PASS |
| No version 4 generation in production sources | grep, see truth 11 | only the JUG import in the generator | ✓ PASS |

### Probe Execution

Step 7c: SKIPPED. No `probe-*.sh` is declared by any phase plan and none exists under `scripts/*/tests/`.

### Requirements Coverage

All 20 phase requirement IDs appear in the `requirements:` field of at least one PLAN (checked per plan, 03-01 to 03-25) and are mapped to Phase 3 in REQUIREMENTS.md. The gap-closure plans 03-26 to 03-29 also declare DOC-03 and IDEM-04 (mapped to Phase 2, Complete; the scope note at the end of REQUIREMENTS.md records the Phase 3 extension of IDEM-04). No orphaned requirement.

| Requirement | Source Plan(s) | Status | Evidence |
| ----------- | -------------- | ------ | -------- |
| COURSE-01, COURSE-02 | 03-03, 03-08, 03-10, 03-11 | ✓ SATISFIED | `CreateCourseSlice.kt`, `CreateCourseTest`, `CommandServiceIntegrationTest`, concurrent same-name test |
| COURSE-07, STUD-02 | 03-12 | ✓ SATISFIED | `COURSE_NOT_FOUND`, `STUDENT_NOT_FOUND` in the subscribe handler, `SubscribeStudentTest` |
| STUD-01 | 03-01, 03-02, 03-10, 03-18 | ✓ SATISFIED | `RegisterStudentTest`, `RegisterStudentIntegrationTest` |
| SUBS-01, SUBS-02, SUBS-03, SUBS-06 | 03-12 | ✓ SATISFIED | Subscribe and unsubscribe slices and unit tests; SUBS-03 at unit level, see truth 8 for the concurrency caveat |
| SUBS-05, SUBS-07 | 03-05, 03-10, 03-12, 03-17, 03-20 | ✓ SATISFIED | `SubscribeRaceIntegrationTest`, `OverloadIntegrationTest`, `ConflictRetry.kt` |
| IDEM-01, IDEM-02 | 03-02, 03-13, 03-18, 03-20 | ✓ SATISFIED | `IdempotencyInterceptor.kt`, `IdempotencyIntegrationTest`, client-generated TypeIDs (the HTTP header belongs to the BFF phase) |
| DEMO-01 | 03-04, 03-07, 03-10, 03-16, 03-18, 03-20 | ✓ SATISFIED | `DecisionRecorded` capture and journal tests |
| TEST-01, TEST-02, TEST-06, TEST-08, TEST-15 | 03-01 to 03-25 | ✓ SATISFIED | Given-when-then and narrow-boundary tests, `EventTagsTest`, 118 Konsist tests, `koverVerify` with tier check, rule tags and catalogue drift test |
| DOC-05 | 03-06, 03-09, 03-19, 03-23 | ✓ SATISFIED | Four slice pages and the overview with rendered SVGs |
| DOC-03, IDEM-04 (gap closure) | 03-26 to 03-29 | ✓ SATISFIED | Truths 9, 10, 11 to 16 |

**Bookkeeping drift (WARNING, not a gap):** `.planning/REQUIREMENTS.md` still shows 14 of the 20 phase IDs unchecked and `Pending` (COURSE-01, COURSE-02, STUD-01, SUBS-05, SUBS-07, IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05) and the ROADMAP header `[ ] Phase 3` is open. The code satisfies all 20; the phase-completion step should tick them, with SUBS-03 and the per-student-limit concurrency question settled first.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `TBD`/`FIXME`/`XXX` grep over `backend/command-service/src`, `backend/contracts`, `tooling/architecture/src`, ADR-0020 to ADR-0026, `docs/event-model`, `docs/templates` | - | none found | ℹ️ Info | No unreferenced debt markers |
| `TODO`/`HACK`/`PLACEHOLDER`/'not yet implemented' over `backend/*/src/main` | - | none found | ℹ️ Info | No stubs |
| `IdentifierArchitectureTest.kt` | - | WR-12, WR-13, IN-20 regex limits (deferred, todo recorded) | ⚠️ Warning | Guard has known bypasses; no violation exists |
| `InParallel.kt` (test fixture) | - | WR-10, WR-14, IN-21 (deferred) | ℹ️ Info | Test helper only, production unaffected |

### Human Verification Required

#### 1. Per-student-limit race (new)

**Test:** Race one registered student over four courses with free seats on Axon Server (barrier-driven, like `SubscribeRaceIntegrationTest`), or accept the existing unit and overlap evidence.
**Expected:** Exactly three `Subscribed`, one `STUDENT_COURSE_LIMIT_REACHED`, three stored events for the student, zero exceptions, a conflict recorded on the student axis.
**Why human:** No integration test contends the student axis; the goal sentence says all three invariants are proven under real concurrency, while SC2 names only the seats. This is a scope judgment, and the test is cheap.

#### 2. UAT test 21: CI coverage job (new in this report)

**Test:** Push the phase branch and read the `Integration tests and coverage` job of the first run.
**Expected:** Coverage table in the job summary, `coverage-report` artifact, root `koverVerify` excluded from the build job, 30 minute timeout holds.
**Why human:** Needs a real GitHub Actions run; blocked in UAT because the branch is not on `origin`.

#### 3. UAT test 20 re-check: do the five aggregate bridges read well?

**Test:** Read the `### Coming from aggregates` subsection of ADR-0020 to ADR-0024.
**Expected:** Each tells a reader who knows aggregates what the aggregate habit is, why it fails here, and what DCB does.
**Why human:** The plan 03-26 human check is an editorial judgment.

#### 4. Judgment-tier prohibitions (03-07, 03-17/03-18, 03-19, 03-24, 03-21)

**Test:** Review the six non-authoritative verifier verdicts in the frontmatter (all PASS).
**Expected:** Accept or overrule. These are `unverified-prohibition` flags, not silent passes.
**Why human:** Judgment-tier prohibitions need explicit human resolution (ADR-550 D4).

#### 5. Optional: triage the advisory review findings

**Test:** Confirm the deferred dispositions in `03-REVIEW-DISPOSITION.md` (WR-10, WR-12, WR-13, WR-14, IN-16 to IN-21 deferred, IN-05 open) and decide on the NFKC name-length edge.
**Expected:** Each keeps a tracked id. None blocks the phase goal.
**Why human:** Author triage; advisory here.

### Gaps Summary

No failed truth and no blocker. All five roadmap success criteria and all gap-closure must-haves hold on HEAD, confirmed by my own fresh runs: unit 181, component 13, integration 29 on a real Axon Server, kernel 98, architecture 118, plus `koverVerify`, `checkCoverageTiers`, `checkAdrs` and `checkDiagrams`. Production code under `backend/*/src/main` is unchanged since the earlier report.

What keeps the status at `human_needed`: (1) the goal sentence's claim that the per-student limit is proven under real concurrency has no race test behind it (truth 8, the only behaviour-unverified truth); (2) UAT test 21 is blocked until a CI run exists; (3) the editorial check of the ADR bridges; (4) six judgment-tier prohibitions. Qodana was not re-run by the verifier.

---

_Verified: 2026-11-30_
_Verifier: Claude (gsd-verifier)_
