---
phase: quick-261225-usm
verified: 2026-12-25T16:27:14Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".planning/quick/261225-usm-move-attemptcounter-to-its-own-file-type/261225-usm-PLAN.md"
  - ".planning/quick/261225-usm-move-attemptcounter-to-its-own-file-type/261225-usm-SUMMARY.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherEdgesTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt"
  - "docs/adr/0020-decision-records-as-diagnostic-events.md"
  - "docs/catalogues/rejection-codes.md"
covered_digest: "v4:sha256:a92c59dbe352a9c7991d05fc1c5648b41b7955880e7fb92ce2ad5744c0f0ffb2"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261225-usm: AttemptCounter and the failed outcome, Verification Report

**Task goal:** `AttemptCounter` in its own file; `Outcome.Failed` carries the failure type and the message as separate
fields, with the published values unchanged; the rejection code of a record specified in `DecisionRecordCoreTest` only,
with the coverage of the capture package unchanged or higher.

**Verified:** 2026-12-25T16:27:14Z
**Verified HEAD:** `d46deb11`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| --- | --- | --- | --- |
| 1 | `AttemptCounter` is in `capture/AttemptCounter.kt` with its KDoc and body; the engine file holds only the engine, its draft and their private helpers | VERIFIED | `diff` of lines 360-407 of the engine at `b016fc60` with lines 4-51 of the new file: exit 0. The engine file declares `DecisionCaptureEngine`, `DecisionDraft`, `causeChain`, `describe`, `payloadText`. The enhancer compiles with its unchanged import |
| 2 | A failed attempt that is no conflict is `Outcome.Failed` with the simple class name and the message, read by a test of the engine | VERIFIED | `DecisionCaptureEngine.kt:321`; the engine test passes, and fails alone when the type becomes `javaClass.name` or the message becomes `toString()` |
| 3 | The publisher copies `failureType` and parses no text; no message of a failure reaches the event or a log line | VERIFIED | `DecisionRecordPublisher.kt:212`; its one log line on a failed publish names the batch size and the exception type. Planting type plus message in the event field fails two publisher tests. The published value equals the old one, because a JVM class name from Kotlin or Java source holds no `:` |
| 4 | `DecisionRecorded`, its version and its golden file are unchanged | VERIFIED | `git diff origin/main...HEAD -- backend/contracts backend/serialization-jackson` is empty |
| 5 | How a returned rejection code reaches the record is specified, among the unit tests, in `DecisionRecordCoreTest` only | VERIFIED | The rejection, reused key and retry cases are there (`:120-161`). No other unit test asserts a code that a command returned and that reached a record. `DecisionRecordPublisherTest.kt:178` maps a hand-set code to the event |
| 6 | `DecisionReferenceTest` specifies only the reference from an event to its record and reads no rejection code | VERIFIED | No `rejectionCode` in the file; three tests, all on the reference |
| 7 | No tested behaviour is lost, and the capture package misses no more lines and branches than before | VERIFIED | Mutations A, B, C below fail in `DecisionRecordCoreTest`. Kover, measured by me: missed lines 7 to 6, missed branches 14 to 12 (merge base `53cc5efd`, then `d46deb11`) |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### The removed null assertion

`DecisionReferenceTest` lost `rejectionCode shouldBe null` for a committed command. It is still specified by
`DecisionRecordCoreTest.kt:113-118`, `a committed registration records no rejection code`, the same scenario.
`DecisionRecordPublisherTest.kt:87` asserts it for the published record, and `DecisionRecordIntegrationTest.kt:125` for
the stored one.

Proof, in a scratch clone at `3c9b3cab` (same main sources and `DecisionRecordCoreTest` as `d46deb11`), with the whole
`:command-service:test` task:

| Mutation | Fails at the branch | Fails at the merge base `53cc5efd` |
| --- | --- | --- |
| The engine gives a committed record a code | core: committed records none; publisher test (2 of 189) | the same two, and the removed `DecisionReferenceTest` case (3 of 187) |
| The interceptor puts a code on every result that is no rejection | core: committed records none, retry case; publisher test (3 of 189) | 4 of 187 |
| A: `RejectionCodeInterceptor` not registered | core: rejected registration, reused key, retry (3) | not run |
| B: registered after the idempotency interceptor | core: reused key (1) | not run |
| C: no code on a retried attempt | core: retry (1) | not run |

### Required Artifacts and Key Links

`verify.artifacts`: 4 of 4 passed. `verify.key-links`: 3 of 3 verified. `Outcome.Failed` has no other production
constructor or reader than `DecisionCaptureEngine.kt:321` and `DecisionRecordPublisher.kt:208,212`. Level 4 (data flow)
does not apply: nothing renders data.

### Commands run

At `d46deb11`, in the lane:

| Command | Result |
| --- | --- |
| `mise x -- ./gradlew :command-service:test --rerun :command-service:componentTest --rerun :command-service:integrationTest --rerun :architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun checkAdrs --rerun :command-service:check koverXmlReport :checkCoverageTiers` | BUILD SUCCESSFUL; unit 189, component 13, integration 31, architecture-rules 87, code-rules 46; 0 failed, 0 skipped |
| `mise x -- scripts/lint.sh` | `18 steps, 18 passed, 0 failed, 0 skipped, 0 partial` |

The first run at `3c9b3cab` of the required command passed with the test tasks taken from the build cache; a forced run
at that commit passed too.

**Qodana:** not run by me. The orchestrator reports that its first run, on `3c9b3cab`, found one problem, "Use
destructuring declaration" in `DecisionCaptureEngineTest.kt`. Commit `d46deb11` fixes it (two lines for two lines, the
assertions unchanged). The orchestrator repeats Qodana on the new HEAD; its result is not part of this verdict.

### Requirements Coverage

`DEMO-01` (the record of a decision) and `TEST-08` are the plan's requirements. This refactoring changes no behaviour of
either; the suites above pass.

### The todo of commit `e859688a`

Not part of the task. Its statements are true against HEAD:

- A probe at `3c9b3cab`: a composed stage records `failureType=CompletionException` with
  `message=java.lang.IllegalStateException: store: unreachable`; a failed future or a thrown exception records
  `IllegalStateException`.
- `DecisionRecorded.kt:36` promises the simple class name; `ConflictRetry.kt:139,188` use `FutureUtils.unwrap`.
- The old code recorded the same type, so the defect is older than this task. The command result is not affected.

The re-cited lines of the pending conflict todo (`DecisionCaptureEngine.kt:203,319,360`,
`DecisionCaptureEngineTest.kt:212`) are right at `d46deb11`.

### Anti-Patterns Found

No debt marker in a changed file. No new suppression (the two `@Suppress` in the engine and the publisher predate the
task).

| File | Line | Finding | Severity |
| --- | --- | --- | --- |
| `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt` | 7-9 | ADR-0029 review question 3 answers "no": the KDoc links back to its two users, `DecisionCaptureEngine` and `DecisionReferenceProvider`. The same sharing is also told at `CommandServiceConfigurationEnhancer.kt:57-60` and `DecisionReferenceProvider.kt:14-18` (question 2). The text is older than the task and moved unchanged, as the plan records. A fix would state the contract (`next` ends an attempt, `peek` reads the running one) without naming the callers | Warning |

The other review questions found nothing new in the changed artifacts. The repeated DCB conflict test in the engine has
its own pending todo.

### Notes

- The SUMMARY predates `d46deb11`: it lists three commits and "Qodana - not run". The fingerprint covers the SUMMARY, so
  an edit of it makes this report stale.
- `course-name-taken` on a record of `CreateCourse` is no longer asserted by a unit test;
  `DecisionRecordIntegrationTest.kt:170` still asserts it. The interceptor is the same for every command.
- The "Follow-up places" of the SUMMARY are right, line numbers included. I found no other current place that the change
  makes stale. `docs/agent-skills-survey.md` and the debug and audit records mention the old state as dated records.

### Human Verification Required

None.

### Gaps Summary

None.

---

_Verified: 2026-12-25T16:27:14Z_
_Verifier: Claude (gsd-verifier)_
