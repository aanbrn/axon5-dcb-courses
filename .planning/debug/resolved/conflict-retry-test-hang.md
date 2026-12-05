---
status: resolved
trigger: |
  DATA_START
  ConflictRetryTest "a command that conflicts twice and then succeeds returns the success after three dispatches" timed out in CI (TimeoutException at ConflictRetryTest.kt:117 after 30 s, retry delays 1 ms) on PR #72, run 47506924253 job 145633222483, a docs-only change. The command future never completed: suspected lost completion in the conflict retry path (ConflictRetry / conflictRetryScheduler over Axon RetryingCommandBus, single-thread ScheduledExecutorService). Reproduce locally by running the test repeatedly, find the root cause (our code or Axon), fix it; if Axon is at fault, follow ADR-0013 (upstream record, UPSTREAM marker).
  DATA_END
created: 2026-12-05
updated: 2026-12-05
---

# Debug: ConflictRetryTest hang

## Symptoms

- **Expected:** `ConflictRetryTest` "a command that conflicts twice and then succeeds returns the success after three
  dispatches" completes after 3 dispatches with payload `done`.
- **Actual:** the command future never completes; `get(30 s)` throws `TimeoutException` at `ConflictRetryTest.kt:117`
  (retry delays are 1 ms).
- **Errors:** `java.util.concurrent.TimeoutException`; 181 tests, 1 failed; CI run 47506924253, job 145633222483
  (PR #72, docs-only change).
- **Timeline:** first seen 2026-12-05 in CI; the test passed in earlier runs and in local builds today, so it is
  intermittent.
- **Reproduction:** unknown yet; run the test repeatedly (for example a loop of
  `mise x -- ./gradlew :command-service:test --tests '*ConflictRetryTest' --rerun`).

## Current Focus

- status: resolved on 2026-12-05. The author confirmed the fix (human-verify answered "confirmed fixed", evidence in
  Resolution.human_verification); the session is archived under .planning/debug/resolved/ with its knowledge-base
  entry. The text below is the state at the human-verify checkpoint, kept for the record
- (at checkpoint) status: awaiting_human_verify. Fix committed as 480ae9a on gsd/phase-4-conflict-retry-hang (not
  pushed, no PR); every gate of verify-touched-modules passed, Qodana 0 problems on HEAD 480ae9a. Author decision of
  2026-12-05: remedy A (own CompletableFuture-based conflict retry decorator that
  builds no MessageStream, replacing RetryingCommandBus + AsyncRetryScheduler + OverloadTranslatingRetryScheduler;
  same decoration order, RetryPolicy stack, executor ownership and shutdown, typed overload; UP-0021 record with
  status fixed-upstream and workaround: true linking #5322 and #5330; UPSTREAM: UP-0021 markers; ADR-0024 amendment
  dated 2026-12-05; adjusted tests; nothing published upstream). The specialist review was skipped by the
  orchestrator (no such skill available)
- fix plan: ConflictRetry.kt gets conflictRetryPolicy(properties, random) (the unchanged MaxAttempts(Filtering(
  FullJitter)) stack) and class ConflictRetryingCommandBus(delegate, policy, executor): dispatch = runFailing(delegate)
  .exceptionallyCompose(afterFailure); afterFailure asks the policy with the history of earlier failures (same
  history semantics as AsyncRetryScheduler), schedules the next attempt on the executor and bridges its future into a
  fresh CompletableFuture, or fails with CommandOverloadedException(attempts) for a conflict the policy gave up on, or
  with the failure untranslated; a rejected schedule fails the caller. The enhancer registers it at
  CONFLICT_RETRY_DECORATION_ORDER. Verification: revert-and-reconfirm with the spin state probe (pre-fix "ours" mode
  hangs; adapted probe drives the decorator, 0 hangs in tens of thousands of iterations, Axon chain as control), then
  verify-touched-modules (:command-service:check, architecture suites, koverVerify/checkCoverageTiers, spotlessCheck,
  checkAdrs/checkUpstreamRecords, editorconfig-checker, scripts/qodana.sh on the committed HEAD)
- bug_class: Concurrency (lost wake-up between the dispatching thread and the retry executor thread), observed as a
  Heisenbug
- hypothesis (confirmed): Axon 5.4.2 AbstractMessageStream loses a wake-up. When thread X signals an inner stream S
  while thread T is fetching S, S records recheckAfterFetch; T's fetch returns NotReady, S flushes the owed callback on
  T inside S.next(), and that callback is the outer stream P's signalProgress. P is being fetched by T as well, so P
  drops it as "a signal from the fetching thread itself" and returns NotReady from a fetch that read S before the
  signal. Nothing signals again, so the Reducer behind first().asCompletableFuture() is never called back. In the
  test: S = the OnErrorContinueMessageStream of RetryTask 1 (current = DelayedMessageStream of RetryTask 2), P = our
  OverloadTranslatingRetryScheduler's onErrorContinue (or TruncateFirst in Axon's plain chain), T = the test thread
  still in its first read of the chain (TruncateFirst + Reducer setCallback inside RetryingCommandBus.performRetry),
  X = the executor thread completing RetryTask 2 with the success
- next_action: none; session closed. Follow-ups live outside this session: the todo
  .planning/todos/pending/2026-12-05-investigate-the-second-axon-5-4-2-retry-defect-for-a-up-reco.md (second Axon
  5.4.2 defect, planned for 2026-12-06) and the UP-0021 removal steps on the Axon 5.4.3 upgrade
- options that were offered (A chosen):
  A = interim CompletableFuture-based conflict retry decorator that builds no MessageStream, replacing
  RetryingCommandBus + AsyncRetryScheduler + OverloadTranslatingRetryScheduler (UP-0021 record with workaround: true,
  UPSTREAM markers, ADR-0024 amendment, adjusted enhancer tests; removed when Axon 5.4.3 lands);
  B = keep RetryingCommandBus, replace only AsyncRetryScheduler with a CompletableFuture-based scheduler returning
  MessageStream.fromFuture (fragile: any stream wrapper on top reintroduces the hang);
  C = no code change, UP-0021 with workaround: false, wait for Axon 5.4.3.
  After the choice, a continuation applies it, verifies it with the spin state probe (0 hangs where 5.4.2 + current
  code hangs about 1 in 500) and the verify-touched-modules skill, and commits on gsd/phase-4-conflict-retry-hang

reasoning_checkpoint:
  hypothesis: "Axon 5.4.2 AbstractMessageStream.signalProgress() drops a signal raised on the outer stream's own
    fetching thread; when an inner stream flushes its recheck-after-fetch callback on that thread after a NotReady
    fetch, the outer stream returns NotReady and nobody calls the consumer back, so the success of the third dispatch
    stays buffered in RetryTask 2's stream and the future of RetryingCommandBus.dispatch never completes"
  confirming_evidence:
    - "deterministic Repro.java: 5.4.2 hangs with 'entry available = true, future done = false', 5.4.1 completes"
    - "spin state probe of the real retry chain: hangs in both our scheduler and Axon's plain AsyncRetryScheduler; the
      dumped state shows the result as RetryTask 2's peekedEntry, every stream above it NOT_READY, nothing pending"
    - "upstream AxonIQ/AxonFramework#5322 (main, 5.5.0) and backport #5330 (axon-5.4.x, milestone Release 5.4.3),
      both merged 2026-11-23, describe and fix exactly this: signaledByFetchingThread makes a NotReady fetch owe a
      callback"
  falsification_test: "a hang of the spin probe or Repro.java on a build that contains #5330, or a hang of the probe
    with a retry path that builds no MessageStream, would refute that this defect is the whole cause"
  fix_rationale: "the defect is in Axon; the root-cause fix is Axon 5.4.3. Until then, a project-side fix must take
    the retry path off the nested-MessageStream consumption (a CompletableFuture-based retry); a longer timeout or a
    test-only executor would hide a production hang"
  blind_spots: "the fix of #5330 was read but not executed here (running the downloaded 5.4.3-SNAPSHOT was refused by
    the permission classifier); entity sourcing and other nested streams in the services are exposed to the same 5.4.2
    defect according to the upstream PR text, which no project-side retry change covers"
  candidate_causes:
    - "code (Axon library): AbstractMessageStream 5.4.2 same-thread signal drop -- confirmed"
    - "code (ours): the extra onErrorContinue of OverloadTranslatingRetryScheduler -- eliminated as necessary (plain
      Axon chain hangs too); it only adds one more level where the drop can happen"
    - "environment: a loaded CI runner preempting the dispatching thread long enough (about 1-2 ms) for the retries to
      land inside its first read -- the trigger, not a cause"
    - "config: 1 ms retry delays in the test -- make the overlap likelier; production full jitter draws from [0, ceiling]
      ms, so short delays happen there as well"
  and_gate: "yes -- the hang needs the 5.4.2 defect AND a retry completion that lands inside the dispatching thread's
    first read of the chain; root cause is the defect, the timing is the trigger"

## Evidence

- timestamp: 2026-12-05
  checked: knowledge base (.planning/debug/knowledge-base.md)
  found: no entry about a hanging retry or a lost MessageStream completion
  implication: no known pattern to test first

- timestamp: 2026-12-05
  checked: CI log of run 47506924253 (gh run view --log-failed)
  found: only "TimeoutException at ConflictRetryTest.kt:117"; no thread dump, no log lines of the retry
  implication: the CI log cannot tell where the completion was lost; a local reproduction is needed

- timestamp: 2026-12-05
  checked: Axon 5.4.2 sources (axon-messaging-5.4.2-sources.jar) of RetryingCommandBus, AsyncRetryScheduler,
    DelayedMessageStream, OnErrorContinueMessageStream, TruncateFirstMessageStream, AbstractMessageStream,
    MessageStreamUtils.Reducer
  found: RetryingCommandBus.performRetry = scheduleRetry(...).first().asCompletableFuture(); AsyncRetryScheduler returns
    DelayedMessageStream.create(task.finalResult), and each RetryTask.run completes finalResult on the executor thread
    with dispatcher.get().onNext(..).onErrorContinue(..) whose continuation schedules the next RetryTask; our
    OverloadTranslatingRetryScheduler adds one more onErrorContinue on top. The wake-up path is
    DelayedMessageStream.setCallback -> whenComplete -> inner.setCallback -> signalProgress chain up to Reducer.process
  implication: the completion travels through two threads and several hand-written wake-up protocols; a race between
    the test thread building the chain and the executor thread running the 1 ms retry is plausible

- timestamp: 2026-12-05
  checked: scratch probe ConflictRetryHangProbeTest (scenario of the failing test through RetryingCommandBus, fresh
    single-thread executor per iteration, get(5 s))
  found: 1 hang in 20,000 iterations (iteration 7680, dispatches=3, so the third dispatch succeeded and its completion
    was lost); 0 hangs in further runs of 40,000 (state probe), 60,000 and 40,000 under 24 CPU burner threads
  implication: reproduced locally with the exact symptom; the window is very narrow, so brute force is a poor tool and
    a deterministic reproduction is needed

- timestamp: 2026-12-05
  checked: diff of AbstractMessageStream between axon-messaging 5.4.1 and 5.4.2 sources
  found: 5.4.2 moved fetchNext() out of the stream's lock (new fields fetchingThread, recheckAfterFetch,
    onCompletedPending). In 5.4.1 signalProgress() from another thread blocked on the lock until the fetch ended and
    then saw awaitingData; in 5.4.2 it sets recheckAfterFetch, and signalProgress() from the fetching thread itself is
    dropped ("its result reflects it already"). The project has used 5.4.2 since 2026-11-22 (commit 2717e34)
  implication: the lost wake-up, if real, is a 5.4.2 regression in Axon, not in our code

- timestamp: 2026-12-05
  checked: deterministic, project-independent reproduction
    /private/tmp/claude-501/s/393441276428/scratchpad/repro/Repro.java (plain Java, classpath axon-messaging,
    axon-common, axon-conversion, slf4j-api, jspecify, reactor-core): a hand-written single-entry MessageStream whose
    next(), after finding nothing, lets a producer thread publish and signal; consumed as
    producer.onErrorContinue(MessageStream::failed).first().asCompletableFuture()
  found: 5.4.2 -> "HANG: ... stream = TruncateFirst[NOT_READY]{OnErrorContinue[NOT_READY]{ProducerStream}}, entry
    available = true, future done = false"; 5.4.1 -> "COMPLETED with payload" (the producer's signal blocks on the
    lock until the fetch ends and is then delivered)
  implication: confirmed: 5.4.2 AbstractMessageStream drops a wake-up when an inner stream flushes its
    recheck-after-fetch callback on the thread that is fetching the outer stream; 5.4.1 does not

- timestamp: 2026-12-05
  checked: scratch ConflictRetryStateProbeTest, which replays RetryingCommandBus.performRetry
    (scheduleRetry(..).first().asCompletableFuture()) with the test's script and spins 0-3 ms before
    asCompletableFuture() so the second retry lands inside the consumer's first read; reflective dump of the chain
  found: mode "ours" (conflictRetryScheduler): 3 hangs within the first ~1,500 of 20,000 iterations; mode "axon"
    (plain AsyncRetryScheduler with the same policy, no OverloadTranslatingRetryScheduler): 1 hang. Dumped state of a
    hang: TruncateFirst awaitingData=true (callback = Reducer) -> our OnErrorContinue awaitingData=true ->
    DelayedMessageStream (done) -> RetryTask 1 OnErrorContinue awaitingData=true, switched to -> DelayedMessageStream
    (done) -> RetryTask 2 OnErrorContinue with peekedEntry = the "done" result, callback = RetryTask 1's signalProgress;
    no stream has callbackPending, recheckAfterFetch or a fetchingThread
  implication: the real retry chain hangs by exactly this mechanism: the success sits buffered three levels down and
    nobody is owed a callback. Our OverloadTranslatingRetryScheduler is not needed for the hang: Axon's own
    RetryingCommandBus + AsyncRetryScheduler hang the same way, so production command retries are exposed, not only
    the test

- timestamp: 2026-12-05
  checked: AxonIQ/AxonFramework issues and pull requests mentioning AbstractMessageStream (gh api search), PR #5322 and
    #5330, Maven Central metadata, the upstream milestones
  found: #5322 "Call back consumers of stacked message streams for entries that arrive during a nested read" (main,
    milestone Release 5.5.0) and its backport #5330 (axon-5.4.x, milestone Release 5.4.3), both merged 2026-11-23.
    The diff adds signaledByFetchingThread: a signal from the fetching thread now makes a NotReady fetch owe a callback.
    The PR text names the same symptom ("a reduce over a sourcing stream never completed") and the entity sourcing
    chain onNext().filter().onComplete() as exposed. Maven Central's latest axon-messaging is 5.4.2; milestone 5.4.3 is
    open (2 open, 22 closed, no due date); 5.4.3-SNAPSHOT 20261204.131655-16 exists on the Central snapshots repository
  implication: the defect is known and fixed upstream but unreleased; an issue need not be filed. The project-side
    remedy is Axon 5.4.3, plus an interim workaround if the author wants the flake and the production exposure of the
    retry gone before then. Running Repro.java against the downloaded 5.4.3-SNAPSHOT was refused by the permission
    classifier, so the fix was verified by reading its diff only

- timestamp: 2026-12-05
  checked: whether a project-side workaround that keeps Axon's MessageStream in the retry path is safe, by tracing
    AbstractMessageStream on candidate chains
  found: the hang needs two AbstractMessageStream levels where the inner one returns NotReady from a fetch during which
    another thread signals it. OnErrorContinue -> DelayedMessageStream -> SingleValueMessageStream (what our
    onErrorContinue would add over a MessageStream.fromFuture) has that shape and is exposed; TruncateFirst ->
    DelayedMessageStream.Single -> SingleValueMessageStream alone is not, because a SingleValueMessageStream made by
    fromFuture has a completed source and never returns NotReady
  implication: a workaround that keeps returning a MessageStream to RetryingCommandBus is safe only while no stream
    wrapper is added on top, which is fragile; a CompletableFuture-based retry decorator that builds no MessageStream
    removes the exposure outright

- timestamp: 2026-12-05
  checked: revert-and-reconfirm, "bug present" half - the spin state probe (scratchpad
    probes/ConflictRetryStateProbeTest.kt, copied into the test source set for the run only) in mode "ours"
    (conflictRetryScheduler over Axon 5.4.2), PROBE_SPIN_MAX_MICROS=3000, 20,000 iterations requested, on the
    unchanged tree (HEAD eff94c5)
  found: 3 hangs (iterations 2414, 3844, 4538), each with the success buffered and the future never completed; the
    probe stops after 3 hangs (output probes/prefix-ours.txt)
  implication: the defect still reproduces on the pre-fix code in this environment, so a 0-hang result on the fixed
    code is meaningful

- timestamp: 2026-12-05
  checked: fix applied (ConflictRetryingCommandBus + conflictRetryPolicy in ConflictRetry.kt, enhancer registers it at
    CONFLICT_RETRY_DECORATION_ORDER); ConflictRetryTest (14 tests, 6 new) and ConflictRetryExecutorTest (2) run with
    --rerun
  found: 16 tests, 0 failures
  implication: the existing behaviour contract (attempt counts, overload, untranslated failures, enhancer description
    with maxAttempts) holds on the new decorator, and the new boundary tests pass

- timestamp: 2026-12-05
  checked: revert-and-reconfirm, "fixed" half - adapted probe (scratchpad probes/ConflictRetryDecoratorProbeTest.kt,
    copied into the test source set for the runs only; same script: conflict, conflict, success; base = cap = 1 ms,
    seeded policy, fresh single-thread executor per iteration, get(5 s)) on the fixed tree
  found: control mode "axon-wrapped" (Axon 5.4.2 AsyncRetryScheduler + onErrorContinue + first().asCompletableFuture(),
    the pre-fix production chain shape) hangs 3 times in 1,945 iterations (stops after 3); control mode "axon" (no
    wrapper) 0 in 20,000 (its window is narrower, 1 in 20,000 in the earlier session); mode "decorator"
    (ConflictRetryingCommandBus, spin 0-3 ms between dispatch() and get()) 0 hangs in 50,000 (94.9 s); mode
    "decorator-async" (the bus completes its futures on a separate handler thread after a 0-200 us spin) 0 in 30,000;
    mode "decorator" with spin 0-300 us 0 in 30,000. Outputs: probes/postfix-*.txt
  implication: in the same JVM and tree where the old chain still loses completions, the decorator completed 110,000
    of 110,000 commands; the fix removes the exposure rather than shrinking the window

- timestamp: 2026-12-05
  checked: the six new ConflictRetryTest scenarios against the pre-fix chain (RetryingCommandBus over
    AsyncRetryScheduler(conflictRetryPolicy) with the overload onErrorContinue rebuilt inline; scratch
    probes/OldChainBehaviourProbeTest.kt, output probes/old-chain-behaviour.txt, get(3 s))
  found: same outcome as the decorator for: success at once (1 dispatch), maxRetries conflicts then success (5),
    conflict then non-conflict (ISE untranslated, 2), executor stopped before dispatch (RejectedExecutionException, 1),
    executor stopping during retry 1 (RejectedExecutionException, 2). Different: a conflict thrown (not returned) by the
    first dispatch escapes RetryingCommandBus.dispatch(); a conflict thrown by a retry's dispatch HANGS (the
    AsyncRetryScheduler RetryTask.run throws before finalResult.complete, the scheduled future swallows it)
  implication: the decorator keeps the old chain's observable contract, the ADR-0024 claim about rejected retries held
    before and still holds; the "thrown conflict" case is a decorator-only guarantee and a second, separate latent
    5.4.2 defect of AsyncRetryScheduler (a throwing dispatcher strands the caller), not covered by #5322/#5330 as far as
    read; recorded in UP-0021's removal steps, left to the author whether it deserves its own record

- timestamp: 2026-12-05
  checked: verify-touched-modules on the fix: `mise x -- ./gradlew :command-service:check checkAdrs
    checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify
    :checkCoverageTiers spotlessCheck --console=plain`, `mise x -- editorconfig-checker`, the pre-commit hook, then
    scripts/qodana.sh on the committed HEAD
  found: BUILD SUCCESSFUL (test 187, componentTest 13, integrationTest 30 against Axon Server, all detekt tasks,
    architecture suites, coverage rules, ADR and upstream record checks); editorconfig-checker exit 0; hook green.
    Qodana on 5634013: exit 255 with 2 CRITICAL Annotator findings at ConflictRetry.kt:185 (inaccessible
    UnknownNullability on the inferred lambda parameter types of whenComplete, the case ADR-0018 records for
    DecisionCaptureEngine); both parameter types declared (result: T?, failure: Throwable?), the module check and gates
    rerun green, the change folded into the unpushed commit (480ae9a); Qodana on 480ae9a: exit 0, 0 problems
  implication: every gate passes on the committed content; ready for the author's verification

- timestamp: 2026-12-05
  checked: the author's human-verify answer
  found: "confirmed fixed". Pull request #73 (https://github.com/aanbrn/axon5-dcb-courses/pull/73, commits 480ae9a and
    050d2cd) passed every CI check, and its Build job, which runs ConflictRetryTest, passed four times in a row (the
    original run plus three reruns of run 47516975147). Open point 1 (second Axon 5.4.2 defect) is captured as a todo
    in commit 821818b; open point 2 (stale skill reference) is fixed in 050d2cd
  implication: the fix holds in CI, the environment where the hang was first seen; the session can be archived

## Eliminated

- hypothesis: our OverloadTranslatingRetryScheduler (its onErrorContinue) causes the lost completion
  evidence: the spin state probe hangs with Axon's plain AsyncRetryScheduler and the same policy, without our wrapper
  timestamp: 2026-12-05

- hypothesis: the retry executor rejects or drops the retry (shutdown, as noted for ADR-0024's close())
  evidence: every hang shows dispatches=3 (the third, successful dispatch ran) and the executor is alive during get();
    the success is found buffered as RetryTask 2's peekedEntry
  timestamp: 2026-12-05

- hypothesis: CompletableFuture composition in RetryingCommandBus (exceptionallyCompose / thenApply) loses the result
  evidence: the probe that calls scheduleRetry(..).first().asCompletableFuture() directly, without RetryingCommandBus,
    hangs as well, and the dump shows the Reducer never called back
  timestamp: 2026-12-05

## Specialist Review

- specialist_hint: general (mapped skill: engineering:debug)
- result: not run. The session manager has no Skill tool in this run, so the mapped skill could not be invoked; the
  review is left to the orchestrator before the fix is applied
- upstream facts re-checked by the session manager on 2026-12-05: AxonIQ/AxonFramework#5322 (main, milestone Release
  5.5.0) merged 2026-11-23T14:32:38Z; backport #5330 (axon-5.4.x, milestone Release 5.4.3) merged
  2026-11-23T16:51:44Z; Maven Central axon-messaging latest/release = 5.4.2

## Resolution

root_cause: Axon Framework 5.4.2 regression in AbstractMessageStream (moved fetchNext() out of the lock in
  AxonIQ/AxonFramework#5231/#5236): signalProgress() ignores a signal raised on the stream's own fetching thread. When
  the executor thread completes a retry while the dispatching thread is in its first read of the stream chain that
  RetryingCommandBus builds (AsyncRetryScheduler RetryTask streams under onErrorContinue and first()), the inner
  stream flushes its recheck callback on the dispatching thread and the outer stream drops it, so the Reducer of
  first().asCompletableFuture() is never called back and the command's future never completes although the result is
  buffered. Trigger (AND-gate): the retry completion has to land inside that first read, which a loaded runner and
  1 ms delays make possible. Fixed upstream by #5322 / backport #5330 (signaledByFetchingThread), due in 5.4.3,
  unreleased on 2026-12-05
fix: remedy A (author decision of 2026-12-05), commit 480ae9a. ConflictRetryingCommandBus (ConflictRetry.kt) replaces
  Axon's RetryingCommandBus + AsyncRetryScheduler + OverloadTranslatingRetryScheduler at CONFLICT_RETRY_DECORATION_ORDER.
  It composes CompletableFutures only and builds no MessageStream: runFailing(delegate.dispatch)
  .exceptionallyCompose(afterFailure); afterFailure asks the unchanged policy (conflictRetryPolicy = MaxAttempts(
  Filtering(FullJitter, isConflict), maxRetries)) with the cause-class history of earlier failures exactly as
  AsyncRetryScheduler passes it, schedules the next attempt on the same ConflictRetryExecutor and relays its future
  into the caller's, or fails with CommandOverloadedException(attempts made) for a conflict the policy stops on (WARNING
  log with the store exception, no cause), any other failure untranslated; a rejected schedule fails the caller with
  the RejectedExecutionException. New guarantee: a failure the delegate throws counts like a returned one. UP-0021
  record (fixed-upstream, workaround: true, #5322 + #5330, reported 2026-11-21 = opening date of #5322), UPSTREAM:
  UP-0021 on the class and on the enhancer registration, UP-0003 cause-chain marker moved to finalFailure, UP-0003
  Workaround section updated, ADR-0024 amended 2026-12-05 (date, options, outcome bullets, amendment paragraphs,
  consequences, confirmation, pros/cons of options B and C, More Information). Nothing published upstream
oracle_type: specified (ADR-0024 / SUBS-07 contract: a command that conflicts n <= maxRetries times returns the
  success after n + 1 dispatches; exhaustion is a typed overload with attempts = maxRetries + 1; other failures
  untranslated; rejected retries fail the caller); the hang itself is checked by the derived oracle "every dispatched
  command's future completes within 5 s" in the spin probe
verification:
  target_test: { result: pass, note: "ConflictRetryTest 'conflicts twice and then succeeds' + 13 others pass; the hang
    is a Heisenbug, so the driving evidence is the spin probe below, not one test run" }
  mutation_check: { result: skipped, reason_if_skipped: "no mutation tool for Kotlin is configured (no Stryker/PIT);
    two manual mutants at the fix site were run instead and both were killed: attempts failures.size + 1 -> size
    (3 overload tests failed), runFailing removed (the thrown-conflict test failed)", mutant_killed: true }
  no_op_deletion: { result: pass, deletion_justified_by_rca: true, note: "the removed RetryingCommandBus /
    AsyncRetryScheduler / OverloadTranslatingRetryScheduler wiring is replaced by equivalent behaviour; the RCA names the
    nested-MessageStream consumption as the exposure" }
  adjacent_tests: { result: pass, suites_run: [":command-service:check (test 187, componentTest 13, integrationTest 30
    against Axon Server, detekt main/test/testFixtures/componentTest/integrationTest, stale suppressions, licences,
    checkTestFixtures, kover)", ":architecture-rules:architectureTest", ":code-rules:architectureTest", ":koverVerify",
    ":checkCoverageTiers", "spotlessCheck", "checkAdrs", "checkUpstreamRecords", "editorconfig-checker",
    "pre-commit hook: format, gitleaks, reuse, typos, vale"] }
  revert_and_reconfirm: { result: pass, bug_returned_on_revert: true, fixed_on_reapply: true, note: "pre-fix tree
    (eff94c5), mode ours: 3 hangs in 4,538 iterations; fixed tree, control axon-wrapped (old chain shape): 3 hangs in
    1,945; fixed tree, decorator: 0 hangs in 50,000 + 30,000 (async bus) + 30,000 (short spin)" }
  qodana: { result: pass, note: "first run on 5634013: 2 CRITICAL Annotator findings (inaccessible
    org.jetbrains.annotations.UnknownNullability on the inferred whenComplete lambda parameter types, the known case of
    ADR-0018); fixed by declaring both parameter types, folded into the unpushed commit; rerun on HEAD 480ae9a: exit 0,
    0 problems" }
  guardrail_verdict: accepted
files_changed:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/ConflictRetryExecutorTest.kt
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - docs/upstream/0021-stacked-message-stream-lost-callback.md
  - docs/upstream/0003-remote-conflict-classification.md
  - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md (commit 050d2cd, open
    point 2)
commits: [480ae9a (fix), 050d2cd (skill reference), 821818b (todo for open point 1)]
human_verification:
  result: confirmed fixed (author, 2026-12-05)
  evidence: pull request #73 (https://github.com/aanbrn/axon5-dcb-courses/pull/73, commits 480ae9a and 050d2cd) passed
    every CI check; the Build job, which runs ConflictRetryTest, passed four times in a row (the original run plus three
    reruns of run 47516975147)
open_points:
  - point: 1, second Axon 5.4.2 defect, separate from UP-0021 and not covered by #5322/#5330 as far as read - a
      dispatcher that throws instead of returning a failed stream leaves the result of AsyncRetryScheduler's RetryTask
      incomplete, so the caller of RetryingCommandBus waits for good
    state: captured as the todo
      .planning/todos/pending/2026-12-05-investigate-the-second-axon-5-4-2-retry-defect-for-a-up-reco.md (commit
      821818b), planned for 2026-12-06 (search upstream first, reproduce minimally, own UP record per ADR-0013, report
      decision with the author). The project is not exposed while ConflictRetryingCommandBus stands (it handles a thrown
      failure like a returned one, pinned by ConflictRetryTest); UP-0021 removal step 3 names the case
  - point: 2, stale skill reference - the retry recipe of the spike-findings skill still pointed at RetryingCommandBus +
      AsyncRetryScheduler
    state: fixed in 050d2cd (decision-capture-and-retries.md points at the UP-0021 decorator while on Axon 5.4.2)
prevention:
  five_whys:
    - branch: code (Axon library)
      chain: "the command future never completed -> the Reducer behind first().asCompletableFuture() was never called
        back -> AbstractMessageStream 5.4.2 drops a signal raised on the outer stream's own fetching thread (fetchNext()
        moved out of the lock in #5231/#5236) -> the project has built on 5.4.2 since its start (2717e34, 2026-11-22)
        and the retry chain came later (phase 3, PR #36) on top of a version that already had the regression -> the
        upstream fix (#5322, backport #5330, merged 2026-11-23) is unreleased, so no version bump could remove it"
      actionable: UP-0021 records the defect with removal criteria (Axon 5.4.3 or any release with #5330/#5322) and a
        removal procedure that re-runs the reproduction and a spin probe before the Axon chain returns; the upgrade is
        wanted for its own sake because entity sourcing stays exposed
    - branch: code (ours, design)
      chain: "the retry path was exposed -> it consumed Axon's nested MessageStream chain across two threads
        (RetryingCommandBus + AsyncRetryScheduler RetryTask streams + our own onErrorContinue on top, one more level
        where the drop could happen) -> the design reused the framework's stream-based retry without a stress check of
        its wake-up protocol, which looked like a framework guarantee"
      actionable: ConflictRetryingCommandBus composes CompletableFutures only and builds no MessageStream, so the retry
        path no longer depends on that protocol (structural fix, not a narrower window)
    - branch: environment
      chain: "the hang shows only when the retry completion lands inside the dispatching thread's first read of the
        chain -> a loaded CI runner preempting the dispatching thread for about 1-2 ms makes that overlap possible"
      actionable: none beyond the fix; this is the trigger (AND-gate), not a cause
    - branch: config (test)
      chain: "1 ms retry delays make the overlap likelier -> production full jitter draws from [0, ceiling] ms, so short
        delays occur there too"
      actionable: keep the short delays (they expose the race instead of hiding it); a longer timeout or a test-only
        executor would have hidden a production hang
  why_not_caught: no gate existed for this class. Each unit test runs its scenario once, and a thread interleaving that
    loses a completion inside a library about 1 in 500 to 1 in 20,000 runs passes nearly every build; no stress or
    interleaving test covered the retry path. The intermittent failure on a documentation-only pull request (#72) was
    the first signal. The same gap hid the second defect (a throwing dispatcher), found only by the probe of the old
    chain
  recurrence_guard:
    - ConflictRetryTest
      (backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt) pins the
      contract of the future-based decorator, with boundary neighbours "a command that succeeds at once is dispatched
      once and returns its result" (0 conflicts), "a command that conflicts twice and then succeeds returns the success
      after three dispatches", "a command that conflicts maxRetries times and then succeeds returns the success of its
      last allowed dispatch" (N = maxRetries) and "a command that conflicts on every attempt is dispatched maxRetries
      plus one times and ends in an overload" (N + 1), plus "a conflict that the bus throws instead of returning is
      retried like a returned one", "a retry that the stopped executor rejects fails the command instead of leaving it
      waiting" and "a retry that conflicts again while the executor stops fails with the rejection of the next retry";
      passed in every CI check of PR #73 and four Build runs in a row
    - UP-0021 record (docs/upstream/0021-stacked-message-stream-lost-callback.md) and its two UPSTREAM: UP-0021 markers
      (ConflictRetry.kt on ConflictRetryingCommandBus, CommandServiceConfigurationEnhancer.kt on its registration);
      checkUpstreamRecords keeps record and markers paired, and the upstream advisory shows the record on every Axon
      bump; its removal steps demand the reproduction and a spin probe of at least 20,000 iterations before the Axon
      chain is restored
    - the todo of open point 1, so the throwing-dispatcher exposure cannot come back unnoticed when the workaround is
      removed
    - the knowledge-base entry of this session (pattern: a future from an Axon 5.4.2 MessageStream that never completes
      while the result sits buffered is UP-0021 until proven otherwise; delay the consumer's first read by a random
      0-3 ms spin so the producer lands inside it, and diff AbstractMessageStream across versions)
