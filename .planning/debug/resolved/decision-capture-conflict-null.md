---
status: resolved
trigger: "Flaky integration test on the phase-3 branch: DecisionCaptureIntegrationTest > \"concurrent creations of one name conflict, are retried and end with exactly one course\" fails with IllegalStateException: Required value was null at checkNotNull(conflict.outcome...conflictingEvent) (line 93 at HEAD 96ec9cd). On clean HEAD it failed 4 of 5 targeted runs (Axon Server 2026.1.8-nonroot via Testcontainers on colima); the full :command-service:integrationTest suite was green once. Other concurrent tests (SubscribeRaceIntegrationTest, OverloadIntegrationTest) were green 5/5. Unverified hypothesis: DecisionCaptureEngine.diagnose swallows errors in `.handle { ... }` and conflictingEvent stays null when the read beyond the consistency marker finds nothing, i.e. the winning event is not always readable at that moment. The post-merge gates of waves 7 and 8 missed it because :command-service:integrationTest came FROM-CACHE. Evidence (run logs, JUnit XML, run.sh/extract.py helpers) is kept outside the repo in ~/.cache/axon5-dcb-courses/up0003-dispatch-retry/baseline-head-check and baseline/. Find the root cause and fix it (production code or test, whichever is wrong) without suppressions, and prove the fix with repeated runs."
created: 2026-11-28T00:00:00Z
updated: 2026-11-28T14:10:00Z
---

## Current Focus

bug_class: Mandelbug (timing-dependent, reproducible ~4/5 under the test's barrier-forced race; deterministic code, non-deterministic interleaving with Axon Server)
hypothesis: CONFIRMED H1 - Axon Server rejects the losing append before the winner's event is readable; diagnose reads beyond the marker exactly once, so a read that precedes visibility records null
test: done - unit regression test RED->GREEN, 3/3 manual mutants killed, 10/10 integration runs green, revert 3/5 red
expecting: n/a - resolved. The author confirmed the fix on 2026-11-28 (default delays 10/20/40/80/160/320/640 ms unchanged) and chose option A: new record UP-0015 with a marker at firstEventOf and an unpublished issue draft that needs a minimal reproduction
next_action: none - session archived; follow-up for the author: a project-independent reproduction for the UP-0015 draft (the plain-engine attempt did not reproduce)

reasoning_checkpoint:
  hypothesis: "DecisionCaptureEngine.diagnose records conflictingEvent=null because it sources beyond the marker once, immediately after Axon Server's rejection, and Axon Server sends the rejection before the competing transaction's events are readable by Source"
  confirming_evidence:
    - "probe run: 4/11 diagnoses MISS with error=null, each finished before the winner's COMMIT_OK reached the JVM; HITs finished after it"
    - "the same SourcingCondition re-read ~10 ms later (after the winner's ack) returned the winner's CourseCreated at sequence 0 for every MISS"
    - "Axon's own ConflictDiagnosingEventStorageEngine uses the identical single read, so the code has no visibility allowance anywhere"
  falsification_test: "if a bounded re-read with backoff still yields null conflicts across repeated runs, or the unit double with one hidden read passes on the current code, the hypothesis is wrong"
  fix_rationale: "re-reading beyond the marker with a short growing delay until the event appears (bounded, non-blocking, original failure always re-raised) removes the dependency on read-after-reject visibility, which is the root cause; it does not relax the test's spec (every conflict names its event)"
  blind_spots: "visibility lag on slow CI runners is unmeasured (local lag <= ~20 ms); a winner whose write fails after Axon Server's check would never become visible, and then the record honestly stays null after the budget; Axon Server internals (why reject precedes visibility) are inferred from timing, not from server source"
  candidate_causes:
    - "code: single immediate read in diagnose with no allowance for visibility lag (confirmed)"
    - "environment: Axon Server 2026.1.8 sends ConsistencyConditionException before the winner's events are readable (confirmed by timing)"
    - "code: swallowed source error (eliminated, error=null)"
    - "data/config: wrong start position of the read (eliminated, same condition finds the event later)"
  and_gate: "yes - the failure needs both the server's early rejection (environment) and the single immediate read (code); the fix addresses the code side, since the server behaviour is outside the project's control"

## Symptoms

expected: The test "concurrent creations of one name conflict, are retried and end with exactly one course" passes on every run: exactly one course is created, and every conflict's decision record carries the conflicting (winning) event.
actual: On clean HEAD 96ec9cd the test fails in 4 of 5 targeted runs: conflict.outcome...conflictingEvent is null when the test reads it. SubscribeRaceIntegrationTest and OverloadIntegrationTest stay green 5/5; the full integrationTest suite was green once.
errors: IllegalStateException: Required value was null at checkNotNull(conflict.outcome...conflictingEvent), DecisionCaptureIntegrationTest line 93 at HEAD 96ec9cd.
reproduction: Docker (colima) running; `mise x -- ./gradlew :command-service:integrationTest --tests '*DecisionCaptureIntegrationTest*' --rerun --no-build-cache --console=plain`, repeated about 5 times (fails ~4 of 5). Helpers and prior evidence: ~/.cache/axon5-dcb-courses/up0003-dispatch-retry (run.sh, extract.py, baseline-head-check/).
started: Found on 2026-11-28 by quick task 261128-9ax's baseline gate. The test came with wave 7 (plan 03-17/03-18); the post-merge gates of waves 7 and 8 were green only because :command-service:integrationTest came FROM-CACHE, so it is unknown whether it ever passed reliably.

## Eliminated

- hypothesis: H2 - the diagnosis source fails (gRPC/transport or context error) and `.handle` swallows the error
  evidence: every MISS in the probe run logged error=null; the stream completed normally with only the terminal marker entry
  timestamp: 2026-11-28T10:40:00Z

- hypothesis: H3 - the read beyond the marker starts at the wrong position (exclusive/inclusive or wrong marker), so the winner's event is outside the range
  evidence: the probe's re-read used the very same SourcingCondition (fromSequence = marker 0) a few ms later and returned the winner at sequence 0 (token globalIndex=1); the condition is right, only the timing differs
  timestamp: 2026-11-28T10:40:00Z

- hypothesis: H4 - the unit of work records the outcome (onError) before diagnose has set the conflicting event (client-side ordering)
  evidence: DefaultEventStoreTransaction runs tx.commit() in the commit phase and the commit future only fails after diagnose's composed future completes; the probe shows the MISS reads themselves returned no event, so the draft was set to null by diagnose, not read early
  timestamp: 2026-11-28T10:40:00Z

## Evidence

- timestamp: 2026-11-28T10:00:00Z
  checked: knowledge base (.planning/debug/knowledge-base.md)
  found: no knowledge-base.md exists; no prior resolved session on decision capture or conflict diagnosis
  implication: no known-pattern candidate

- timestamp: 2026-11-28T10:05:00Z
  checked: prior run evidence ~/.cache/axon5-dcb-courses/up0003-dispatch-retry/{baseline,baseline-head-check}/evidence.tsv and JUnit XML
  found: clean HEAD 4/5 FAILED, instrumented "baseline" arm 2/5 FAILED; always exactly 11 conflicts, 0 Failed records, every conflict at attempt 1 (attemptHistogram 1=1 2=11); failure is only at line 93 (checkNotNull of conflictingEvent); stack trace has no further cause
  implication: the conflicts themselves and the retries behave correctly; only the diagnosis of the conflicting event is intermittently empty. The forEach stops at the first null, so how many of the 11 are null is unknown

- timestamp: 2026-11-28T10:15:00Z
  checked: DecisionCaptureEngine.diagnose and AxonServerEventStorageEngine (axon-server-connector 5.4.2 sources)
  found: Axon Server rejects in AxonServerAppendTransaction.commit() with AppendEventsTransactionRejectedException that carries no conflicting event (conflictingEvent() empty), so DecisionDraft.outcomeOf falls back to draft.conflictingEvent. diagnose sources SourcingCondition.conditionFor(marker.position(), criteria) -> SourceEventsRequest.fromSequence = marker, filters TerminalEventMessage, takes first(), and `.handle { entry, _ -> set(entry?...) }` stores null on both "no entry" and "source error" without distinguishing them. The draft's onError runs only after the commit future (which composes diagnose) fails, so ordering inside the JVM is not the cause
  implication: null means either the source failed or the source stream had no non-terminal entry; the two must be told apart by observation

- timestamp: 2026-11-28T10:40:00Z
  checked: temporary probe in diagnose (log to /tmp/dcprobe.log: hit/miss, source error, marker, time since the winner's commit ack; on a miss a full re-source after 0/5/20/100/500 ms) + one targeted run of DecisionCaptureIntegrationTest (failed at line 93 as usual)
  found: round 1 (empty store, marker position=0): 4 of 11 diagnoses MISS, all with error=null, all completed (~15 ms after the rejection) BEFORE the winner's COMMIT_OK arrived in the JVM (first MISS 6.6 ms before the winner's ack). The 7 HITs took ~31 ms and the winner's ack arrived while they ran. The immediate re-source of every MISS (0 ms delay, ~10 ms later, after the winner's ack) found the winner: [E(courses.CourseCreated#1 tok=IndexTrackingToken{globalIndex=1}), M=GlobalIndexConsistencyMarker{position=1}]. Round 2 (marker position=1): 11/11 HIT, the winner's ack arriving before or during each diagnosis
  implication: H1 confirmed. Axon Server 2026.1.8 rejects a conflicting append (ConsistencyConditionException) as soon as its condition check sees the competing transaction, which is before that transaction's events are readable by a Source request; they become readable about when the winner is acknowledged. A single immediate read beyond the marker races with that visibility, and the `.handle` stores null. Not a source error, not a marker/position bug, not a client-side ordering bug

- timestamp: 2026-11-28T11:00:00Z
  checked: new unit test DecisionCaptureEngineTest "a conflict names the event that caused it when the store shows that event only on a later read" (LateVisibilityEngine double over InMemoryEventStorageEngine hides events from the first source; in-memory rejection carries no conflicting event, so diagnose is used, as on Axon Server) run against the unchanged engine
  found: RED - IllegalStateException "Required value was null" at the checkNotNull of conflictingEvent (line 106); the rejection was re-raised and the record is a Conflict, only the event is missing; the two existing tests stay green
  implication: the Axon Server symptom reproduces deterministically without a container; the test is the regression guard for the fix (oracle: specified - ADR-0006/D-13 require a conflict record to name its conflicting event)

- timestamp: 2026-11-28T11:45:00Z
  checked: 10 consecutive targeted integration runs with the fix (DecisionCaptureIntegrationTest + SubscribeRaceIntegrationTest + OverloadIntegrationTest, --rerun --no-build-cache, Axon Server via Testcontainers on colima); script and results in ~/.cache/axon5-dcb-courses/decision-capture-fix/{loop.sh,fixed/,fixed-summary.txt}
  found: 10/10 runs exit 0, 0 failed of 4 tests in every run; the "No event beyond ... was readable" warning never appeared, so every conflict named its event within the read budget
  implication: with a baseline failure rate of 4/5 per run on HEAD, ten passes in a row under the old behaviour would have probability about 0.2^10 (1e-7); the fix holds on the real store, and the neighbouring race tests stay green

- timestamp: 2026-11-28T12:05:00Z
  checked: spotlessCheck, :tooling:architecture:architectureTest (Konsist), :command-service:check (detekt on all source sets, test, componentTest, the FULL integrationTest suite, koverVerify), all executed, none from cache
  found: first attempt failed only on ktfmt formatting of the two touched files (a KDoc line wrap and a trailing comma); after spotlessApply the whole set passed (BUILD SUCCESSFUL, 1m 18s)
  implication: adjacent tests and every static gate are green with the fix

- timestamp: 2026-11-28T12:20:00Z
  checked: revert-and-reconfirm - DecisionCaptureEngine.kt reset to HEAD 96ec9cd (test changes kept; the integrationTest suite does not compile the unit test source set), 5 targeted runs (loop.sh reverted 5), then the fixed file copied back (cmp-verified)
  found: with the fix reverted 3/5 runs FAILED with "IllegalStateException: Required value was null." at DecisionCaptureIntegrationTest.kt:93 (the original symptom); runs 1 and 5 passed by timing luck. With the fix applied: 10/10 targeted runs green plus the full integrationTest suite green
  implication: this change is what removes the failure; the bug returns on revert and is gone on reapply

- timestamp: 2026-11-28T13:10:00Z
  checked: project-independent minimal reproduction for the UP-0015 draft (scratch integration test, not committed; copy in ~/.cache/axon5-dcb-courses/decision-capture-fix/up0015/) - plain EventSourcingConfigurer + AxonServerEventStorageEngine on the Testcontainers Axon Server 2026.1.8, no project decorators, null context; per round N writers append one tagged event with the same criteria behind a CyclicBarrier, the loser reads beyond the marker at once in its commit-failure callback (the read of ConflictDiagnosingEventStorageEngine) and again 200 ms later; every JVM run is a fresh container
  found: no miss in any variant - 2 writers x 100 rounds (100 losers), 12 x 50 with ORIGIN marker (550), 12 x 30 as real decisions (source, marker from the terminal entry, then append) (330), the same with a second per-event tag (330), the same with a random 0-30 ms gap between appendEvents and commit (330), the same with timing (330). Timing run: 211 of 330 rejections reached the client BEFORE the winner's commit ack (round 1 on the fresh store: all 11, 7.7-14.5 ms early), yet 0 of the immediate reads completed before that ack and 0 missed
  implication: the server does answer losers before acknowledging the winner, but in the plain setup a read issued after the rejection never finished before the winner's ack and always saw the event. The in-situ condition that lets a read finish before the ack and miss is not reproduced, so the server-side mechanism stays an inference and the UP-0015 draft cannot carry a minimal reproduction yet. Next: re-probe in situ to log what the missing first read returned (the terminal consistency marker), to tell a server-side miss (marker 0) from a client-side drop

- timestamp: 2026-11-28T13:40:00Z
  checked: temporary in-situ probe in the FIXED DecisionCaptureEngine (commit outcome time in CapturingTransaction.commit; per read of firstEventOf: number, hit, start/end time, every entry with its consistency marker), 4 runs of DecisionCaptureIntegrationTest; log kept in ~/.cache/axon5-dcb-courses/decision-capture-fix/up0015/in-situ-probe-4-runs.log. A first variant that appended each line to a file synchronously produced 0 misses in 66 first reads (observer effect: the reads started 11-14 ms after the rejection and all waited until after the winner's ack); the final variant buffers lines in memory and writes them at JVM exit
  found: 18 of 88 first reads missed (17 in the first conflict round on the fresh store, reading from index 0; 1 in the second round, reading from index 1). Every miss started 0.0-2.3 ms after its rejection reached the client and finished 0.3-6.0 ms BEFORE the winner's COMMIT OK; every miss stream held only the terminal entry, whose consistency marker EQUALS the read's start position (server-side: Axon Server reported nothing beyond the marker; the marker does not cover the winner, so DCB consistency is intact). All 70 first reads that finished after the winner's ack hit; all 18 second reads (10 ms later) hit. All 4 runs green with the fix. The engine file was restored from the saved copy (cmp identical) and the scratch test deleted
  implication: H1 confirmed with direct server output: a Source request answered between the losers' rejection and the winner's acknowledgement shows no event beyond the marker. Visibility ordering, not a consistency hole and not a client-side drop. The fix (bounded re-read) covers every observed miss with its first re-read. A minimal project-independent reproduction still needs a slower winning write or a faster read than the plain setup gives

## Resolution

root_cause: "Axon Server 2026.1.8 rejects a conflicting append before the competing transaction's events are readable by Source (environment); DecisionCaptureEngine.diagnose reads beyond the consistency marker exactly once, immediately after the rejection, and stores null when that read precedes visibility (code). Both are needed (AND-gate)."
fix: "DecisionCaptureEngine.diagnose now reads the conflicting event through firstEventOf, which re-sources beyond the marker after each of conflictReadDelays while the store shows no event (new constructor parameter, default 10/20/40/80/160/320/640 ms, about 1.3 s; waits via CompletableFuture.delayedExecutor, no blocked thread). The original failure is still always re-raised. When no event is readable by the last read, or a read fails, the record keeps conflictingEvent=null and a WARNING is logged instead of the silent swallow. KDoc of the class and of diagnose explains the Axon Server visibility behaviour."
oracle_type: specified (ADR-0006 / D-13: a conflict record names the conflicting event; DecisionCaptureIntegrationTest line 91-96)
upstream_record: "docs/upstream/0015-conflict-read-before-visibility.md (UP-0015, product image-axonserver 2026.1.8, status open, workaround true); marker `UPSTREAM: UP-0015` above DecisionCaptureEngine.firstEventOf; issue draft withheld until a project-independent minimal reproduction exists (author's condition), the first attempt did not reproduce"
verification:
  human_verification: "confirmed by the author on 2026-11-28 (accept the fix as is)"
  post_confirmation_gates: "after adding the marker and the record: spotlessCheck, checkUpstreamRecords (index lists UP-0015), checkAdrs, tooling:architecture:architectureTest, command-service:check (detekt on all source sets, test, componentTest, full integrationTest, koverVerify) all executed and green; Vale, typos and editorconfig-checker clean on the touched files"
  target_test: { result: pass, note: "DecisionCaptureEngineTest 'a conflict names the event that caused it when the store shows that event only on a later read' RED on the old engine (line 106 null), GREEN with the fix" }
  boundary_tests: "N/N+1 around the read budget with two 1 ms delays: hiddenReads=2 (event readable on the last allowed read) -> named; hiddenReads=3 -> Conflict(null) and the rejection re-raised"
  mutation_check: { result: pass, reason_if_skipped: "no Stryker/PIT in this Kotlin build; manual mutants seeded at the fix site instead", mutant_killed: "3/3 - no re-read (delay=null) killed by 2 tests; endless re-read (drop(1)->delays) killed by the N+1 test; skipped delay (drop(2)) killed by the N test" }
  no_op_deletion: { result: pass, deletion_justified_by_rca: n/a, note: "net additive: the single read becomes a bounded re-read; no assertion weakened, the integration test is unchanged" }
  adjacent_tests: { result: pass, suites_run: [spotlessCheck, "tooling:architecture:architectureTest", "command-service:detekt*", "command-service:test", "command-service:componentTest", "command-service:integrationTest (full)", "command-service:koverVerify"] }
  revert_and_reconfirm: { result: pass, bug_returned_on_revert: true, fixed_on_reapply: true, note: "reverted 3/5 failed at line 93; fixed 10/10 green + full integrationTest suite green" }
  guardrail_verdict: accepted
files_changed:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
  - docs/upstream/0015-conflict-read-before-visibility.md
