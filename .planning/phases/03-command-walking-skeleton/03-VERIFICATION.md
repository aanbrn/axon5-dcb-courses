---
phase: 03-command-walking-skeleton
verified: 2026-11-29T05:00:00Z
status: human_needed
score: 5/5 must-haves verified
covered_files: [".planning/phases/03-command-walking-skeleton/03-01-PLAN.md",".planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-02-PLAN.md",".planning/phases/03-command-walking-skeleton/03-02-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-03-PLAN.md",".planning/phases/03-command-walking-skeleton/03-03-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-04-PLAN.md",".planning/phases/03-command-walking-skeleton/03-04-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-05-PLAN.md",".planning/phases/03-command-walking-skeleton/03-05-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-06-PLAN.md",".planning/phases/03-command-walking-skeleton/03-06-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-07-PLAN.md",".planning/phases/03-command-walking-skeleton/03-07-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-08-PLAN.md",".planning/phases/03-command-walking-skeleton/03-08-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-09-PLAN.md",".planning/phases/03-command-walking-skeleton/03-09-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-10-PLAN.md",".planning/phases/03-command-walking-skeleton/03-10-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-11-PLAN.md",".planning/phases/03-command-walking-skeleton/03-11-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-12-PLAN.md",".planning/phases/03-command-walking-skeleton/03-12-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-13-PLAN.md",".planning/phases/03-command-walking-skeleton/03-13-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-14-PLAN.md",".planning/phases/03-command-walking-skeleton/03-14-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-15-PLAN.md",".planning/phases/03-command-walking-skeleton/03-15-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-16-PLAN.md",".planning/phases/03-command-walking-skeleton/03-16-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-17-PLAN.md",".planning/phases/03-command-walking-skeleton/03-17-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-18-PLAN.md",".planning/phases/03-command-walking-skeleton/03-18-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-19-PLAN.md",".planning/phases/03-command-walking-skeleton/03-19-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-20-PLAN.md",".planning/phases/03-command-walking-skeleton/03-20-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-21-PLAN.md",".planning/phases/03-command-walking-skeleton/03-21-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-22-PLAN.md",".planning/phases/03-command-walking-skeleton/03-22-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-23-PLAN.md",".planning/phases/03-command-walking-skeleton/03-23-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-24-PLAN.md",".planning/phases/03-command-walking-skeleton/03-24-SUMMARY.md",".planning/phases/03-command-walking-skeleton/03-25-PLAN.md",".planning/phases/03-command-walking-skeleton/03-25-SUMMARY.md","backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt","backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt"]
covered_digest: "v4:sha256:d7a40dfb0eca660fe444589da179ffb262757a179e5c8993cd6e8205ef69d099"
behavior_unverified: 0
overrides_applied: 0
advisory:
  - finding: "IN-05 (03-REVIEW.md, open in 03-REVIEW-DISPOSITION.md): a valid 100-code-point course name can NFKC-normalise to well over 100 characters (U+FDFA expands to 18), and the normalised name is used as the `course-name` tag value and in the criteria. Whether Axon Server limits tag size is unverified; if it does, such a CreateCourse would fail as a technical error instead of a typed result."
    category: other
    reason: "Not confirmed as a defect and not covered by any test; no phase success criterion names it, but it touches SC1 ('never as technical errors'). Resolve by pinning a test that creates a course with a maximal expanding name, or by bounding the normalised length."
    evidence_status: "none provided"
human_verification:
  - test: "Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names"
    expected: "Accept that `DecisionRecorded` holds types, tags, criteria, markers and codes only. Verifier verdict (non-authoritative, LLM judgment): the event has no payload field, the publisher logs batch size and failure type only, and student names never appear (the student tag is a TypeID). One tension for the author to rule on: for `CreateCourse` the criteria strings and the appended-event tags contain `course-name=<normalised course name>`, a transformed user-entered course name. The prohibition's second clause allows tags and criteria, so the verifier reads it as permitted."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended. Whether a normalised course name inside a tag counts as a 'user-entered name' is a policy call."
  - test: "Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened"
    expected: "Verifier verdict (non-authoritative): PASS. SubscribeRaceIntegrationTest, IdempotencyIntegrationTest, NarrowBoundariesIntegrationTest and DecisionCaptureIntegrationTest dispatch from a fixed thread pool through an ArrivalBarrier that holds the first append of every command, assert that no result is an exception, assert exact counts, assert a recorded conflict, use the default retry bound (25), and never purge the store. The 90 s `get` timeout is a hang guard, not a timing assertion. The retry bound of one appears only in OverloadIntegrationTest, whose subject is the bound."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains"
    expected: "Verifier verdict (non-authoritative): PASS. Four slice pages plus the overview exist; the Konsist `EventModelPageArchitectureTest` (part of the 111 passing architecture tests) fails when a page names a test that does not exist; the rejection-code catalogue lists every code with a referencing test."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended. The Konsist rule proves test names exist, not that every prose Given/When/Then sentence matches the test body."
  - test: "Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue"
    expected: "Verifier verdict (non-authoritative): PASS on a spot check. Tags sit on slice tests and on the race, idempotency and typed-result integration tests; component, serialization, conditional-append and record-journal tests carry none. Not every tag was read against its test body."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended."
  - test: "Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing"
    expected: "Verifier verdict (non-authoritative): PASS. `CoverageTiers` holds 95/90 (high tier) and 80/70 (whole backend); the exclusion list holds the Spring Boot entry point, the Spring and Axon wiring classes and test-fixture packages, each with a reason; no exclusion annotation exists. Measured on the verifier's own run: whole backend 97.0 % lines and 90.1 % branches, high tier 98.1 % lines and 91.0 % branches."
    why_human: "Judgment-tier prohibition, unverified-prohibition: human review recommended. Whether the tests assert behaviour and do not merely execute lines is a judgment."
---

# Phase 3: Command Walking Skeleton Verification Report

**Phase Goal:** The command service enforces the core multi-entity invariants (unique course name, course capacity, per-student course limit) through DCB decisions, proven under real concurrency. Decision records and idempotency are built in from the very first event.
**Verified:** 2026-11-29
**Status:** human_needed
**Re-verification:** No, initial verification

The goal is achieved in the code. Every roadmap success criterion is backed by implementation I read and by tests I ran or whose fresh results I read. The status is `human_needed` only because five judgment-tier prohibitions from the plan frontmatter must be flagged for human review (ADR-550 D4), and one open review finding (IN-05) is an unverified edge. There are no gaps and no blockers.

## Goal Achievement

### Observable Truths (ROADMAP success criteria)

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | Commands register students, create courses with client-generated TypeIDs, subscribe and unsubscribe students; duplicate normalised names, full courses, duplicate subscriptions, the 3-course limit and unknown students or courses are rejected as typed results with stable codes, never technical errors | ✓ VERIFIED | `CreateCourseSlice.kt` (course-already-exists, then course-name-taken, from a two-axis `either` criteria); `SubscribeStudentSlice.kt` (fixed D-16 order: student-not-found, course-not-found, already-subscribed, student-course-limit-reached with `MAX_COURSES_PER_STUDENT = 3`, course-full); handlers return sealed results, never throw. `SubscribeStudentTest` has 22 prose cases covering every rule and every precedence pair. `docs/catalogues/rejection-codes.md` lists 10 business codes, each referenced by a test. `CommandServiceIntegrationTest` answers all four commands with typed results on Axon Server (result file: 3 tests, 0 failures). Test result reads: unit 176, component 12, architecture 111, serialization 38, 0 failed and 0 skipped. |
| 2 | In a concurrent integration test against real Axon Server many students race for the last seats; the run ends with exactly `capacity` subscriptions and zero infrastructure errors; append conflicts are retried transparently within a bounded policy | ✓ VERIFIED | `SubscribeRaceIntegrationTest`: 40 threads, capacity 10, `ArrivalBarrier` holds every first append, asserts zero exceptions, exactly 10 `Subscribed`, 30 `course-full`, exactly 10 stored `StudentSubscribed`, at least one conflict recorded. I re-ran it on my own run (`:command-service:integrationTest --rerun`, fresh XML at 11:49): 1 test, 0 failures, 0 errors. The earlier run showed 202 conflicts and a maximum of 7 attempts, so the retry works under real contention. `ConflictRetry.kt`: `FilteringRetryPolicy(FullJitterRetryPolicy)` inside `MaxAttemptsPolicy`, filtered on `AppendEventsTransactionRejectedException` in the cause chain, registered at order `Int.MIN_VALUE + 10` on the handling side; exhaustion becomes a typed `CommandOverloadedException`. `OverloadIntegrationTest` (bound = 1) proves the bound ends in typed overloads only. |
| 3 | Re-sending a state-changing command with the same idempotency key returns the original outcome and appends no new events; a rejected command changed nothing and is decided afresh | ✓ VERIFIED | `IdempotencyInterceptor.kt` sources `idempotency=<key>` inside the command's own unit of work (so the key joins the append condition), restores the success of the sealed result type on a matching fingerprint, returns `idempotency-key-reused` on a different fingerprint, and proceeds on no events (a rejection leaves none). `KotlinTagResolver` adds the `idempotency` tag to every event of a keyed command. `IdempotencyIntegrationTest` (5 tests, all green on my re-run): ten concurrent registrations with one key append one event and all return `Registered`; subscribe, unsubscribe, then the same subscribe key returns `Subscribed` and appends nothing; key reuse with another payload is rejected. `IdempotencyTest` covers the rejected-then-succeeds path at unit level. |
| 4 | Every appended event carries the expected tags and its decision record (criteria, consistency marker, outcome, retries); given-when-then tests assert tags and boundaries, including narrow-boundary no-conflict cases; a reflection test checks the tags of every event class | ✓ VERIFIED | `DecisionRecorded` (diagnostics namespace, single `decision` tag) carries sourcing criteria, knowledge marker, append criteria and marker, outcome (committed, nothing-appended, conflict, failed), attempt, rejection code and the type and tags of appended events. `DecisionRecordPublisher` publishes outside the unit of work through `EventStore.publish(null, …)`. Every appended event carries the metadata `commandId` and `attempt` plus the key and fingerprint (`IdempotencyMetadataProvider`). `DecisionRecordIntegrationTest` (committed, rejected with code and knowledge marker, conflict then retry attempt, no domain criterion returns a record, replay reproduces what the decision saw) and `CommandServiceIntegrationTest` (tags and four metadata entries) are green. `EventTagsTest` is the reflection test over the whole event catalogue and checks the exact tag table. `NarrowBoundariesIntegrationTest` covers the narrow-boundary no-conflict cases on Axon Server; `SubscribeStudentTest` has "subscriptions of other students to other courses are outside the boundary". |
| 5 | Tests read as a business specification (prose names, business-rule tags), architecture tests enforce module and slice boundaries, the aggregated Kover report meets the high threshold for decision logic, and every slice has an Event Modeling description | ✓ VERIFIED | Prose backtick names throughout, `@Tag("<REQ-ID>")` on slice and integration tests (13 domain IDs tagged), `docs/catalogues/business-rules.md` and `rejection-codes.md` generated and drift-checked. Konsist suite of 16 classes (111 tests, all green) covers `SliceArchitectureTest`, `CommandContractArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `TestNamingArchitectureTest`, `RuleTagArchitectureTest`, `EventModelPageArchitectureTest`, `GoldenFileArchitectureTest` and more. Kover: `checkCoverageTiers` and `koverVerify` exit clean on my run; whole backend 97.0 % lines and 90.1 % branches against 80/70; high tier 98.1 % lines and 91.0 % branches against 95/90. `docs/event-model/` holds register-student, create-course, subscribe-student, unsubscribe-student and overview pages, each with rendered light and dark SVG and a `.mmd` source; `checkDiagrams` is green. |

**Score:** 5/5 truths verified (0 present and behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `slice/createcourse/CreateCourseSlice.kt` | Name and ID uniqueness decision | ✓ VERIFIED | Forced creator model, two-tag `either` criteria, handler returns typed results; wired by `@EventSourced` and `@Component`. |
| `slice/subscribe/SubscribeStudentSlice.kt` | Capacity and per-student limit decision | ✓ VERIFIED | Two-axis boundary (course and student), counts both subscription and unsubscription events. |
| `slice/registerstudent`, `slice/unsubscribe` | Remaining two slices | ✓ VERIFIED | Present, with unit and integration tests. |
| `idempotency/IdempotencyInterceptor.kt` | Key check inside the DCB boundary | ✓ VERIFIED | Sources through the command's transaction; fingerprint compare; used by the integration tests that pass. |
| `retry/ConflictRetry.kt` | Bounded retry with typed overload | ✓ VERIFIED | Wired through the command bus decorator order constant; exercised by the race and overload tests. |
| `capture/*` | Decision capture and journal | ✓ VERIFIED | Capture engine, publisher, rejection-code interceptor, reference provider; DecisionRecord integration tests green. |
| `KotlinTagResolver.kt` | Boxed-value-class tags plus idempotency tag | ✓ VERIFIED | `EventTagsTest` and `AxonServerSerializationIntegrationTest` ("the TypeID tag finds the events of a course and the raw UUID finds none"). |
| `docs/event-model/*`, `docs/catalogues/*` | DOC-05, TEST-15 pages | ✓ VERIFIED | Exist, non-stub, drift-checked by the build. |
| `courses.coverage.gradle.kts`, `CoverageTiers.kt` | TEST-08 gate | ✓ VERIFIED | Runs in `check`; thresholds 95/90 and 80/70. |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| Handler injection | Slice decision model | `@InjectEntity(idResolver = …)` | WIRED | Component and integration tests start the real context and dispatch through the gateway. |
| Command bus | Conflict retry | decorator at `CONFLICT_RETRY_DECORATION_ORDER` | WIRED | Race test conflicts (202) end in the exact count, so the retry is in the path. |
| Command handling | Idempotency check | handler interceptor | WIRED | `IdempotencyIntegrationTest` resend cases return the restored outcome with no append. |
| Storage engine | Decision capture | `DecisionCaptureEngine` decorator | WIRED | `DecisionRecordIntegrationTest` reads the records from the journal. |
| Capture | Journal | `DecisionRecordPublisher` as `DecisionRecorder` | WIRED | `CommandServiceIntegrationTest`: a record is in the journal for each of five commands. |

### Data-Flow Trace (Level 4)

No rendered UI in this phase (03-UI-REVIEW.md: not applicable). Backend data flow was traced instead: events written by handlers reach Axon Server and are read back by the next decision's criteria. Real data flows (counts and flags are folded from sourced events and never hard-coded).

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| 40-way race ends in exactly 10 subscriptions, no exception | `./gradlew :command-service:integrationTest --tests '*SubscribeRaceIntegrationTest' --tests '*IdempotencyIntegrationTest' --rerun` against Docker Axon Server | 1 + 5 tests, 0 failures, 0 errors (fresh XML) | ✓ PASS |
| Coverage tiers and Kover verify | `./gradlew checkCoverageTiers koverVerify coverageSummary` | exit clean; 97.0 / 90.1 and 98.1 / 91.0 | ✓ PASS |
| Unit, component, architecture and serialization suites | read result XMLs (written at HEAD by the orchestrator's regression gate) | 176, 12, 111, 38 tests; 0 failed; 0 skipped | ✓ PASS |
| Diagrams not drifted | `./gradlew checkDiagrams` | success | ✓ PASS |
| Rest of the integration suite | read result XMLs written at 11:45, one minute after HEAD | 10 classes, 28 tests, 0 failures | ✓ PASS (read, not re-run) |

### Probe Execution

Step 7c: SKIPPED. No `probe-*.sh` is declared by any phase plan, and none exists under `scripts/*/tests/`.

### Requirements Coverage

All 20 phase requirement IDs appear in at least one PLAN `requirements:` field, and all 20 are in REQUIREMENTS.md mapped to Phase 3. No orphaned requirement (SUBS-04 is Phase 8 and correctly absent).

| Requirement | Source Plan(s) | Description | Status | Evidence |
| ----------- | -------------- | ----------- | ------ | -------- |
| COURSE-01 | 03-03, 03-08, 03-10 | Admin can create a course with name and capacity | ✓ SATISFIED | `CreateCourseSlice`, `CreateCourseTest`, race on one name |
| COURSE-02 | 03-03, 03-08, 03-11 | Duplicate normalised name rejected | ✓ SATISFIED | `course-name-taken`; concurrent creations end with one `CourseCreated` |
| COURSE-07 | 03-12 | Unknown course rejected with a reason | ✓ SATISFIED | `course-not-found`, in the catalogue |
| STUD-01 | 03-01, 03-02, 03-10, 03-18 | Admin can register a student | ✓ SATISFIED | `RegisterStudentSlice`, unit and integration tests |
| STUD-02 | 03-12 | Unknown student rejected | ✓ SATISFIED | `student-not-found` |
| SUBS-01 | 03-12 | Subscribe with a free seat | ✓ SATISFIED | `SubscribeStudentTest` |
| SUBS-02 | 03-12 | Duplicate subscription rejected | ✓ SATISFIED | `already-subscribed` |
| SUBS-03 | 03-12 | 3-course limit | ✓ SATISFIED | `MAX_COURSES_PER_STUDENT = 3`, tests at 2, 3 and 3-with-one-given-up |
| SUBS-05 | 03-12, 03-17 | Capacity never exceeded under contention | ✓ SATISFIED | Race test green on my run |
| SUBS-06 | 03-12 | Unsubscribe | ✓ SATISFIED | `UnsubscribeStudentSlice`, `not-subscribed` |
| SUBS-07 | 03-05, 03-10, 03-17, 03-20 | Retried conflicts, typed rejections | ✓ SATISFIED | `ConflictRetry`, overload and race tests |
| IDEM-01 | 03-02, 03-13, 03-18, 03-20 | Idempotency key enforced inside the DCB decision | ✓ SATISFIED | Interceptor and key tag. The HTTP `Idempotency-Key` header belongs to the BFF phase; this phase's requirement text is met at the command level through metadata. |
| IDEM-02 | 03-01, 03-08, 03-13, 03-18 | Client-generated IDs | ✓ SATISFIED | `CourseId`/`StudentId` TypeIDs on commands; same-ID concurrent creations append one event |
| DEMO-01 | 03-04, 03-07, 03-10, 03-16, 03-18, 03-20 | Decision record captured at append time | ✓ SATISFIED | `DecisionRecorded` journal tests |
| TEST-01 | 03-01, 03-02, 03-08, 03-11, 03-12, 03-17, 03-24 | Given-when-then tests with tags and narrow-boundary cases | ✓ SATISFIED | Slice tests and `NarrowBoundariesIntegrationTest` |
| TEST-02 | 03-14 | Reflection test for event tags | ✓ SATISFIED | `EventTagsTest` |
| TEST-06 | 03-15, 03-25 | Architecture tests | ✓ SATISFIED | 111 Konsist tests green |
| TEST-08 | 03-21 | Aggregated Kover with layered thresholds | ✓ SATISFIED | Gate in `check`, numbers above |
| TEST-15 | 03-22, 03-24 | Prose names and rule tags | ✓ SATISFIED | `TestNamingArchitectureTest`, `RuleTagArchitectureTest`, catalogues |
| DOC-05 | 03-06, 03-09, 03-19, 03-23 | Event Modeling for every slice | ✓ SATISFIED | Four slice pages and the overview |

**Bookkeeping drift (WARNING, not a gap):** `.planning/REQUIREMENTS.md` still shows 14 of the 20 IDs unchecked and `Pending` in the traceability table (COURSE-01, COURSE-02, STUD-01, SUBS-05, SUBS-07, IDEM-01, IDEM-02, DEMO-01, TEST-01, TEST-02, TEST-06, TEST-08, TEST-15, DOC-05), while COURSE-07, STUD-02, SUBS-01, SUBS-02, SUBS-03 and SUBS-06 are marked `Complete`. The code satisfies all 20. The phase-completion step should mark the 14 complete.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| (none) | - | `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` grep over `backend`, `tooling`, `build-logic/src` and `docs` returned nothing | ℹ️ Info | No unreferenced debt markers. |
| `CourseName.kt` | 27-28 | IN-05, open: normalised name unbounded as a tag value | ⚠️ Warning | See advisory; unconfirmed. |
| `DecisionRecorder` KDoc and other IN-01..IN-04 | - | Open info findings from 03-REVIEW-DISPOSITION.md | ℹ️ Info | Documentation and edge-accounting only; recorded by the author. |

The three warnings WR-01..WR-03 were fixed (`03-REVIEW-FIX.md`, commits in `git log`), and the open findings are info level only.

### Human Verification Required

#### 1. Prohibition 03-07: no payloads or user-entered names in a decision record

**Test:** Read `DecisionRecorded.kt`, `DecisionRecordPublisher.kt` and the record of a `CreateCourse` in the journal.
**Expected:** Rule on whether `course-name=<normalised name>` inside the criteria strings and the appended-event tags is allowed. The verifier reads the prohibition's second clause (tags and criteria are allowed) as permitting it. Student names never appear.
**Why human:** Judgment-tier prohibition; unverified-prohibition, human review recommended.

#### 2. Prohibitions 03-17 and 03-18: concurrency and idempotency proofs not weakened

**Test:** Read the barrier-driven integration tests listed above.
**Expected:** Verifier verdict PASS (barrier-held first appends, asserted zero exceptions and exact counts, default retry bound, no purge).
**Why human:** Judgment-tier prohibition; unverified-prohibition, human review recommended.

#### 3. Prohibition 03-19: slice pages claim nothing unproven

**Test:** Skim the four `docs/event-model/*.md` pages against their tests.
**Expected:** Verifier verdict PASS; Konsist proves test names exist, not that prose matches the test body.
**Why human:** Judgment-tier prohibition; unverified-prohibition, human review recommended.

#### 4. Prohibition 03-24: no test carries a requirement tag it does not prove

**Test:** Skim `docs/catalogues/business-rules.md` against the tagged tests.
**Expected:** Verifier verdict PASS on a spot check; not every tag was read against its test body.
**Why human:** Judgment-tier prohibition; unverified-prohibition, human review recommended.

#### 5. Prohibition 03-21: coverage not bought by weakening the gate

**Test:** Review `CoverageTiers.kt` exclusions and thresholds.
**Expected:** Verifier verdict PASS: 95/90 and 80/70, five exclusion patterns each with a reason, no exclusion annotation.
**Why human:** Judgment-tier prohibition; unverified-prohibition, human review recommended.

#### 6. Open review finding IN-05 (advisory)

**Test:** Decide whether to pin a test that creates a course with a maximal NFKC-expanding name (for example 100 copies of U+FDFA) on Axon Server, or to bound the normalised length.
**Expected:** Either a typed result or a validation error, never a technical append failure.
**Why human:** Unconfirmed edge outside the success criteria; the author already marked it open.

### Gaps Summary

No gaps. All five roadmap success criteria are verified against code and tests, including a fresh real-Axon-Server run of the 40-way race and the idempotency suite on this verifier's own run. All 20 requirement IDs are claimed by plans and satisfied. The only open items are the flagged judgment-tier prohibitions, the open IN-05 edge and the stale REQUIREMENTS.md checkboxes. Qodana (orchestrator evidence: 0 problems) was not re-run by the verifier.

---

_Verified: 2026-11-29_
_Verifier: Claude (gsd-verifier)_
