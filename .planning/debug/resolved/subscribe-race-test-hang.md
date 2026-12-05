---
status: resolved
trigger: |
  DATA_START
  SubscribeRaceIntegrationTest "one student races for four courses and exactly three are subscribed without an error" failed in CI on PR #72 (run 47521071944, job 145677331757, after main gained the UP-0021 ConflictRetryingCommandBus in b34300d): one of four concurrent SubscribeStudent commands returned java.util.concurrent.TimeoutException (assertion at SubscribeRaceIntegrationTest.kt:145). Axon's janitor logged "UnitOfWork of CommandBus is taking a long time to process" every second from 10 s, for a unit of work started on thread conflict-retry-1, while that thread sat idle in ScheduledThreadPoolExecutor.take — a retried command's handling never completed. Suspects: the Axon 5.4.2 AbstractMessageStream lost-callback defect in the entity sourcing chain (residual exposure named in UP-0021), or the new decorator dispatching retries from the executor thread. Saved CI report: /private/tmp/claude-501/s/393441276428/scratchpad/race-hang-report. Find the root cause and fix it; if it is the sourcing chain, also evaluate downgrading Axon to 5.4.1 until 5.4.3.
  DATA_END
created: 2026-12-05
updated: 2026-12-05
---

# Debug: SubscribeRaceIntegrationTest hang

## Symptoms

- **Expected:** `SubscribeRaceIntegrationTest` "one student races for four courses and exactly three are subscribed
  without an error" completes all four concurrent `SubscribeStudent` commands (3 `Subscribed`, 1 limit reached).
- **Actual:** one command never completes; the test gets `java.util.concurrent.TimeoutException`
  (`SubscribeRaceIntegrationTest.kt:145`).
- **Errors:** Axon's janitor logs "UnitOfWork of CommandBus is taking a long time to process" every second from 10 s for
  a unit of work started on thread `conflict-retry-1`, which sits idle in `ScheduledThreadPoolExecutor.take`. CI run
  47521071944, job 145677331757. HTML report saved at
  `/private/tmp/claude-501/s/393441276428/scratchpad/race-hang-report`.
- **Timeline:** first seen 2026-12-05 on PR #72 right after main gained the UP-0021 decorator (b34300d); the test passed
  on the runs of PR #73 and on the previous run of PR #72. Intermittent.
- **Reproduction:** unknown yet; loop `mise x -- ./gradlew :command-service:integrationTest --tests
  '*SubscribeRaceIntegrationTest' --rerun --console=plain` (needs the Axon Server Testcontainer).

## Related

- `.planning/debug/resolved/conflict-retry-test-hang.md` (UP-0021): the Axon 5.4.2 `AbstractMessageStream` lost
  callback; the upstream pull request names the entity sourcing chain (`onNext().filter().onComplete()`) as exposed too.

## Current Focus

- known_pattern_candidate: "conflict-retry-test-hang — Axon 5.4.2 stacked message streams drop the callback for a
  result that arrives during a nested read (UP-0021); residual exposure named there: entity sourcing"
- bug_class: Concurrency (lost wake-up between the consumer thread and the gRPC response thread), observed as a
  Heisenbug
- state: root cause confirmed; the remedy is an author decision, returned as CHECKPOINT (type decision) on 2026-12-05.
  Nothing is committed; the repository tree is unchanged apart from this file (the probe was copied into the
  integrationTest source set only for its runs and removed again; the temporary EventNamesTest line was reverted)
- hypothesis (confirmed by deterministic repro + in-situ spin probe + 5.4.1 control): Axon 5.4.2 AbstractMessageStream
  drops the wake-up in the sourcing chain SourcingEventMessageStream -> onNext -> onNext -> filter -> onComplete ->
  reduce when the gRPC thread delivers the whole Axon Server response while the consumer thread is inside Filtering's
  fetch nested in CompletionCallback's fetch; in CI the stuck read was the idempotency read (or the entity sourcing) of
  a retried SubscribeStudent. Same defect as UP-0021 (fixed upstream in #5322/#5330, Axon 5.4.3, unreleased)
- options offered to the author (recommendation: A with A1):
  A = pin Axon (key `axon`, both BOMs) to 5.4.1 until 5.4.3: removes the regression in every chain (sourcing,
      idempotency read, conflict diagnosis, retry); verified 0 probe hangs and all module checks green on 5.4.1 with one
      test line (EventNamesTest namespace() nullability); needs a Renovate rule that skips 5.4.2 (renovate.json5 is a
      governed path), the UP-0021 record extended (second symptom, the pin as workaround, removal unchanged), an
      ADR-0024 amendment or a short ADR for the pin. A1 = keep ConflictRetryingCommandBus (no churn, keeps the
      thrown-failure guarantee, removal stays with UP-0021 at 5.4.3); A2 = also restore Axon's RetryingCommandBus now
  B = stay on 5.4.2 and wait for 5.4.3: extend UP-0021 with the sourcing symptom and its reproduction, no code change;
      CI keeps an intermittent 60 s timeout and production commands can fail after Axon's 60 s unit-of-work timeout
  C = project-side workaround on 5.4.2 (not recommended): C1 a patched copy of AbstractMessageStream shadowing the jar
      class; C2 an engine decorator whose source stream blocks the consumer thread until the response is complete
  D = 5.4.3-SNAPSHOT (not reproducible, not recommended)
- after the decision, a continuation applies it, verifies with the spin probe (scratchpad probes/SourcingHangProbeTest.kt,
  params in scratchpad/probe-params.properties) and the verify-touched-modules skill, and commits on
  gsd/phase-4-race-test-hang (no push, no PR)
- author decision (2026-12-05, via the orchestrator): A1 (pin 5.4.1, keep ConflictRetryingCommandBus) recorded in its own
  short ADR; ADR-0024 gets a cross-reference only; UP-0021 extended (second symptom, standalone reproduction, the pin as
  workaround, removal at 5.4.3 unchanged); Renovate packageRule skips 5.4.2 (5.4.3+ allowed); nothing published upstream
- applied so far: catalog axon = 5.4.1 with UPSTREAM: UP-0021 marker; EventNamesTest line 18 now compares with
  QualifiedName(MessageNamespace.COURSES, "StudentSubscribed") (version-independent, no namespace() call); renovate.json5
  rule (allowedVersions !/^5\.4\.2$/ for org.axonframework:* and io.axoniq.framework:*, with marker and prBodyNotes)
- new fact for the author (not a re-ask): Phase 4 (Read Side & Live Queries, next) adds pooled streaming processors, a
  token store and subscription queries; 5.4.1 lacks the 5.4.2 fixes #5233 (coordinator lost wake-up), #5272 (token
  claims of idle segments), #5270 (processing context for TokenStore) and #5229 (query-update counts, trace context);
  recorded in ADR-0027 as a revisit trigger for Phase 4 planning and raised at the human-verify checkpoint
- done: fix committed as 5dd588b on gsd/phase-4-race-test-hang (not pushed, no PR); probe removed from the source set
  again; every guardrail signal recorded under Resolution.verification; Qodana exit 0 on 5dd588b
- not edited on purpose (agent files under .claude/, outside an agent's authority): .claude/CLAUDE.md (stack table names
  Axon 5.4.2), .claude/skills/dynamic-consistency-boundaries/README.md:25 ("pins Axon Framework 5.4.2"); flagged for
  the author
- author confirmation (2026-12-05, human-verify checkpoint, via the orchestrator): "confirmed fixed"; commit 5dd588b
  accepted as is, including the governed renovate.json5 rule (the author reviewed the diff and approves it; the silence
  of the governed-path hook is noted separately by the author); the Phase 4 revisit trigger in ADR-0027 accepted as
  written; .claude/CLAUDE.md and .claude/skills/dynamic-consistency-boundaries/README.md stay unchanged on purpose
- next_action: none - session resolved and archived to .planning/debug/resolved/ with a knowledge-base entry; the pin is
  lifted by the removal steps of UP-0021 and the revisit steps of ADR-0027 when Axon 5.4.3 (or a release with #5330 /
  #5322) is on Maven Central, or earlier when Phase 4 planning revisits ADR-0027

reasoning_checkpoint:
  hypothesis: "Axon 5.4.2 AbstractMessageStream (fetchNext outside the lock, #5236) ignores a signal raised on the
    stream's own fetching thread; in the sourcing chain the gRPC thread signals FilteringMessageStream while the consumer
    thread fetches it inside CompletionCallbackMessageStream's fetch, Filtering flushes its owed callback on the consumer
    thread into CompletionCallback, which drops it, so the Reducer of the idempotency read (or of the entity sourcing) of
    the retried SubscribeStudent is never called back and the INVOCATION phase of its unit of work never completes"
  confirming_evidence:
    - "janitor: the only bound thread is conflict-retry-1, i.e. the phase that started on the retry thread (INVOCATION)
      is outstanding while the thread is idle"
    - "SourcingRepro.java: the exact chain shape hangs 3/3 on 5.4.2 and completes 3/3 on 5.4.1"
    - "in-situ spin probe on the real wiring and Axon Server: 3 hangs in 4 iterations on 5.4.2, each with the source
      holding marker + terminal, Filtering and CompletionCallback awaitingData=true, nothing pending, Reducer future
      incomplete; stuck reads on conflict-retry threads (retries), CommandProcessor (first attempts) and gRPC threads
      (entity sourcing); 0 hangs in 300 iterations on 5.4.1 with the same spin"
    - "#5330 diff (signaledByFetchingThread) restores exactly the dropped callback"
  falsification_test: "a hang of the spin probe on 5.4.1 or on a build with #5330, or a stuck state in which a stream
    has callbackPending/recheckAfterFetch set or the source has no buffered response, would refute it"
  fix_rationale: "the defect is in Axon's AbstractMessageStream and in Axon's own sourcing chain
    (DefaultEventStoreTransaction filter/onComplete), so only a version without the regression removes it: 5.4.1 now or
    5.4.3 later; no project-side retry or interceptor change reaches those streams, and a longer timeout would hide a
    production failure"
  blind_spots: "the CI hang itself left no stream dump, so whether its stuck read was the idempotency read or the entity
    sourcing is inferred (both are the same defect and the same remedy); 5.4.1 was exercised by the module suites and
    300 probe iterations, not by a long soak; the 5.4.3-SNAPSHOT was not executed (the earlier session's attempt was
    refused), #5330 was read"
  candidate_causes:
    - "code (Axon library): AbstractMessageStream 5.4.2 same-thread signal drop in the sourcing chain -- confirmed"
    - "code (ours): ConflictRetryingCommandBus future plumbing -- eliminated (the unit of work below it is the one stuck)"
    - "code (ours, test fixture): AppendBarrier holding a retry -- eliminated (stuck phase precedes the append)"
    - "environment: loaded CI runner preempting the consumer thread inside the nested fetch while the response arrives
      -- the trigger, not a cause"
  and_gate: "yes -- the hang needs the 5.4.2 defect AND the whole Axon Server response landing while the consumer is
    inside Filtering's fetch nested in CompletionCallback's fetch; root cause is the defect, the timing is the trigger"

## Evidence

- timestamp: 2026-12-05
  checked: knowledge base (.planning/debug/knowledge-base.md)
  found: match on [future never completes, hang, flaky, MessageStream, Axon Framework 5.4.2] -> conflict-retry-test-hang:
    root cause was the AbstractMessageStream 5.4.2 same-thread signal drop (UP-0021), fix was the future-based
    ConflictRetryingCommandBus; its recurrence guard names entity sourcing as the residual exposure until Axon 5.4.3
  implication: test the sourcing-chain variant of UP-0021 first, but as one hypothesis among others

- timestamp: 2026-12-05
  checked: saved CI report (race-hang-report, test "one student races for four courses ...")
  found: stdout holds only 50 janitor warnings (10 s .. 59 s) for one unit of work started on conflict-retry-1, whose
    thread is idle in ScheduledThreadPoolExecutor.take; no other log line, no WARNING from the retry decorator, no
    overload; the test failed after 1m0.15s with one TimeoutException among four results
  implication: a retried attempt's unit of work is parked on an asynchronous step (no thread is blocked in it); the
    report cannot say which step

- timestamp: 2026-12-05
  checked: Axon 5.4.2 TimeoutUnitOfWorkFactory / AxonTimeLimitedTask / UnitOfWork (axon-src/messaging)
  found: the janitor prints the threads bound by TimeoutInterceptor.interceptPhase, which binds the thread that starts a
    phase and unbinds it when that phase's future completes; phases run on DirectExecutor, so each phase after the first
    asynchronous one starts on the thread that completed its predecessor. Only conflict-retry-1 was bound
  implication: the outstanding phase is the first phase of the retried unit of work that did not finish synchronously on
    conflict-retry-1, which is the INVOCATION phase (handler.handle(..).first().asCompletableFuture() in
    SimpleCommandBus.handle) unless the idempotency read and the entity sourcing both completed synchronously; the
    append, its commit and the conflict diagnosis run in later phases on gRPC threads, so they are unlikely

- timestamp: 2026-12-05
  checked: ConflictRetryingCommandBus (ConflictRetry.kt) against the janitor evidence
  found: the decorator only calls delegate.dispatch(command, context) on the executor thread and relays the returned
    future; SimpleCommandBus.handle ignores the processing context and creates the unit of work itself; the janitor
    reports that very unit of work as still running
  implication: the lost completion is inside the unit of work below the decorator, not in the decorator's future
    plumbing; the retries also ran on the executor thread before b34300d (AsyncRetryScheduler.RetryTask), so the thread
    choice is not new either

- timestamp: 2026-12-05
  checked: the stream chains a retried SubscribeStudent's INVOCATION phase consumes (IdempotencyInterceptor,
    RejectionCodeInterceptor, DecisionCaptureEngine.source, Axon DefaultEventStoreTransaction.source,
    SimpleEntityLifecycleHandler.source, connector SourcingEventMessageStream / AbstractBufferedStream)
  found: (i) idempotency read and (ii) entity sourcing are SourcingEventMessageStream (plain, callback via
    ResultStream.onAvailable, run by the gRPC thread on every onNext and on onCompleted) -> DecisionCaptureEngine onNext
    -> transaction onNext -> filter -> onComplete -> reduce: four AbstractMessageStream levels; (i) is first read on the
    thread that runs the interceptor (conflict-retry-1 for a retry), (ii) on the thread that completed (i). (iii) the
    handler result is TruncateFirst (first()) -> RejectionCodeInterceptor onNext -> DelayedMessageStream of
    IdempotencyInterceptor -> handler stream, first read on conflict-retry-1
  implication: every chain has the UP-0021 shape (an inner AbstractMessageStream signalled by another thread while the
    consumer thread fetches it, so its owed callback is flushed on the consumer thread into an outer stream that drops
    it); for (i) and (ii) the hang needs the gRPC thread to deliver the last response message and the completion while
    the consumer is inside its first fetch of the capture onNext stream

- timestamp: 2026-12-05
  checked: correction from the 5.4.2 sources - which stream classes extend AbstractMessageStream
  found: OnNextMessageStream and MappedMessageStream are DelegatingMessageStreams (pass-through, setCallback forwarded);
    FilteringMessageStream, CompletionCallbackMessageStream, TruncateFirstMessageStream, OnErrorContinueMessageStream,
    SingleValueMessageStream are AbstractMessageStreams. The sourcing chain is therefore SourcingEventMessageStream
    (plain) -> 2x OnNext (pass-through) -> Filtering (A) -> CompletionCallback (A) -> Reducer; the dangerous window is
    Filtering's fetch inside CompletionCallback's fetch, which the Reducer's setCallback starts right after the source
    request is sent. Chain (iii) has a single AbstractMessageStream (TruncateFirst) above the DelayedMessageStream, so a
    cross-thread completion of the idempotency future is delivered through recheckAfterFetch on the same stream
  implication: (iii) is not exposed; (i) idempotency read and (ii) entity sourcing are (and the conflict diagnosis read
    filter().first() in DecisionCaptureEngine.firstEventOf, in a later phase)

- timestamp: 2026-12-05
  checked: project-independent deterministic reproduction of the sourcing chain shape
    (/private/tmp/claude-501/s/393441276428/scratchpad/repro/SourcingRepro.java: a buffered source that runs its
    callback after every message and after completion, like the connector's AbstractBufferedStream, consumed as
    source.onNext().onNext().filter().onComplete().reduce(); the producer thread delivers event, marker and completion
    while the Reducer's first read is fetching), run 3 times on each classpath (repro/cp542.txt, repro/cp541.txt)
  found: 5.4.2 -> 3/3 "HANG: reduce never called back; chain = CompletionCallback[NOT_READY]{Filtering[NOT_READY]{
    OnNextMessageStream}}, source buffered = 3, future done = false"; 5.4.1 -> 3/3 "COMPLETED with 2 entries"
  implication: the exact chain that Axon's entity sourcing and the project's idempotency read build loses the wake-up on
    5.4.2 and not on 5.4.1

- timestamp: 2026-12-05
  checked: in-situ spin probe on the real wiring and a real Axon Server (scratch
    probes/SourcingHangProbeTest.kt, copied into the integrationTest source set for the run only; production enhancer,
    AppendBarrier, the one-student race of four SubscribeStudent per iteration; a plain pass-through stream at engine
    decoration order -1 spins 0-3 ms in isCompleted() after a false answer on the thread that sourced, i.e. inside
    Filtering's fetch; on a 8 s timeout it dumps the callback chain of every source stream reflectively). Parameters in
    scratchpad/probe-params.properties (the configuration cache pins the test task's environment)
  found: 3 hangs in 4 iterations (output sourcing-probe-spin-all.txt). Iteration 2: two SubscribeStudent retries stuck
    in the idempotency read started on conflict-retry-3 and conflict-retry-2, each with the source holding marker and
    terminal (buffer=2, hasNextAvailable=true), Filtering and CompletionCallback awaitingData=true with no
    callbackPending, no recheckAfterFetch, no fetchingThread, and the Reducer's future "Not completed, 1 dependents".
    Iteration 3: the same in an idempotency read on conflict-retry-1 and in an entity sourcing read started on
    grpc-default-executor-2. Iteration 4: a CreateCourse first attempt (CommandProcessor-4, idempotency read) and two
    entity sourcing reads on grpc-default-executor threads. Axon's janitor logged "UnitOfWork of CommandBus is taking a
    long time" for an idle bound thread, as in CI
  implication: the CI symptom reproduces on the real system once the consumer's first read is delayed, and the stuck
    state is exactly the 5.4.2 lost wake-up in the sourcing chain; it is not specific to retries (first attempts and
    entity sourcing on gRPC threads hang the same way); retries are simply where the CI timing hit it

- timestamp: 2026-12-05
  checked: the same spin probe and parameters on Axon 5.4.1, resolved through a scratch Gradle init script
    (scratchpad/init/axon541.init.gradle.kts: eachDependency 5.4.2 -> 5.4.1 for org.axonframework*,
    io.axoniq.framework; no repository edit; the repository has no lockfiles or verification metadata); the probe logs
    the jar of MessageStream (axon-messaging-5.4.1.jar)
  found: 0 hangs in 300 of 300 iterations (26 s; output sourcing-probe-541-spin-all.txt), against 3 hangs in the first 4
    iterations on 5.4.2
  implication: the pass-through spin wrapper does not cause hangs by itself; the hang needs the 5.4.2 AbstractMessageStream
    (revert-style confirmation of the root cause at the system level)

- timestamp: 2026-12-05
  checked: Axon 5.4.2 and Axoniq 5.4.2 release notes (gh api releases), the version history of the catalog, the code that
    5.4.2 changes would touch
  found: the project has been on 5.4.2 since its start (2717e34, 2026-11-22). Axon 5.4.2: #5236 (fetchNext outside the
    lock, the regression; motivated by blocking JDBC fetches pinning virtual-thread carriers on Java 21), #5279 (entity
    loads outside a ConcurrentHashMap lock, also virtual threads on JDK 21-23), #5260 (polymorphic entity hierarchies),
    #5233/#5272/#5270 (pooled streaming processor and token store), #5229 (subscription query updates), JPA engine fixes.
    Axoniq 5.4.2: workflow, PostgreSQL store and multitenancy fixes, #759 BYTES_VALUE metadata conversion, #757 marker
    after snapshot for the aggregate-based engine. The backend has only the command service: JDK 25 (JEP 491, monitors
    no longer pin virtual threads), no virtual threads configured, no JDBC event store, no event processors or token
    store, no polymorphic entities, string metadata only, no snapshots
  implication: no 5.4.2 fix that the project relies on was found; the evaluation of 5.4.1 hinges on the build and tests

- timestamp: 2026-12-05
  checked: build and tests on Axon 5.4.1 through the scratch init script: `:command-service:check
    :serialization-jackson:check :contracts-commands:check :contracts-events:check :contracts-queries:check
    :test-support:check`; dependencyInsight confirmed axon-messaging 5.4.1 and axon-server-connector 5.4.1 on the
    runtime classpaths
  found: first run: main compiles, compileTestKotlin fails once - EventNamesTest.kt:18 passes QualifiedName.namespace()
    to the QualifiedName constructor; in 5.4.1 namespace() is String? (5.4.2 #5244 "Fine tune null and empty-String
    support for the namespace" made it non-null). With that line temporarily changed to requireNotNull(name.namespace())
    (reverted right after the run): BUILD SUCCESSFUL - test 187, componentTest 13, integrationTest 30 against Axon Server,
    0 failures, detekt, kover and the other module checks green
  implication: a downgrade to 5.4.1 is technically viable with one test-only source change; the decision (and its
    Renovate rule, records, ADR) belongs to the author

- timestamp: 2026-12-05
  checked: upstream state on 2026-12-05 (gh api milestones, Maven Central metadata, #5330 diff)
  found: Maven Central latest axon-messaging = 5.4.2 (lastUpdated 2026-11-16); milestone "Release 5.4.3" open, 2 open /
    22 closed, no due date; "Release 5.5.0" (contains #5322) due 2027-01-14. #5330 adds signaledByFetchingThread: a
    same-thread signal during a fetch that ends NotReady makes the stream owe a callback, which is exactly the signal
    CompletionCallbackMessageStream drops in the sourcing chain
  implication: 5.4.3 (or 5.5.0) fixes this exposure too; the release date is unknown

- timestamp: 2026-12-05
  checked: the in-situ probe on 5.4.2 without the spin (2,000 iterations of the one-student race, 8 s timeout; output
    sourcing-probe-542-nospin.txt), then the tree (git status)
  found: 0 hangs in 2,000 iterations (80 s); tree clean apart from this file (probe removed from the source set)
  implication: without a delayed consumer the window is far narrower than 1 in 2,000 races on an idle machine, which
    matches a first CI failure after many green runs; brute force cannot verify a remedy, the spin probe can

- timestamp: 2026-12-05
  checked: Axon 5.4.2 release notes (gh api releases/tags/axon-5.4.2) against the roadmap (.planning/ROADMAP.md,
    STATE.md: current phase 4 "Read Side & Live Queries", not started)
  found: 5.4.2 also carries #5233 (pooled streaming processor coordinator: configurable wait for a full work package and
    a lost wake-up fixed), #5272 (token claims of idle and busy segments extended in time), #5270 (processing context
    required for TokenStore operations) and #5229 (query-update counts kept, emitUpdate trace context carried); Phase 4
    adds exactly those components (projections, token store, subscription queries)
  implication: no current code relies on them (earlier evidence holds), but the next phase will; recorded in ADR-0027 as
    a consequence and an early revisit trigger, and raised for the author at the human-verify checkpoint

- timestamp: 2026-12-05
  checked: the condensed standalone reproduction written for UP-0021
    (scratchpad repro2/src/SourcingRepro.java, same classpaths repro/cp542.txt and repro/cp541.txt), 3 runs each
  found: 5.4.2 -> 3/3 "HANG: CompletionCallback[NOT_READY]{Filtering[NOT_READY]{...OnNextMessageStream@...}},
    buffered = 3"; 5.4.1 -> 3/3 "COMPLETED with 2 entries"
  implication: the program printed in the record behaves as the record states

- timestamp: 2026-12-05
  checked: the spin probe (6,000 iterations, 0-3 ms spin on every sourcing thread, 8 s timeout) on the repository's own
    build with the catalog at 5.4.1 and no init script (probe copied into the integrationTest source set for the run
    only; output scratchpad sourcing-probe-541-committed.txt, log probe-541-committed.log)
  found: the probe logged axon-messaging-5.4.1.jar; 0 hangs in 6,000 of 6,000 iterations (408 s), BUILD SUCCESSFUL
  implication: the pin removes the lost wake-up at the system level over a long run

- timestamp: 2026-12-05
  checked: revert-and-reconfirm - the catalog line set back to 5.4.2 (everything else of the fix in place, the
    EventNamesTest line compiles on both versions), the same probe with 300 iterations (output
    sourcing-probe-542-revert.txt), then the line restored to 5.4.1
  found: axon-messaging-5.4.2.jar; hangs in iterations 1, 2 and 3 (two subscribe races, one RegisterStudent), probe stopped
    at its limit of 3 hangs after 24 s
  implication: the version key alone brings the bug back and takes it away again; the pin is what fixes it

## Eliminated

- hypothesis: ConflictRetryingCommandBus loses the completion of a retry (future plumbing or executor dispatch)
  evidence: the janitor reports the retried attempt's unit of work (created inside delegate.dispatch by
    SimpleCommandBus) as still running, so the completion never reached the decorator; the in-situ probe shows the same
    stuck state in first attempts on CommandProcessor threads and in entity sourcing on gRPC threads, which the
    decorator never touches
  timestamp: 2026-12-05

- hypothesis: the handler result chain (TruncateFirst -> RejectionCodeInterceptor onNext -> IdempotencyInterceptor
    DelayedMessageStream) drops the result
  evidence: OnNext is a pass-through DelegatingMessageStream in 5.4.2, so only one AbstractMessageStream is involved
    and a cross-thread completion reaches the Reducer through recheckAfterFetch; no probe hang showed this chain stuck
  timestamp: 2026-12-05

- hypothesis: AppendBarrier holds a retried append (a retry counted as a first arrival)
  evidence: the barrier passes command ids that arrived before, the retry re-dispatches the same message, and the stuck
    phase is INVOCATION (bound thread conflict-retry-1), which ends before any append; the probe's stuck reads are
    sourcing reads, not appends
  timestamp: 2026-12-05

## Resolution

root_cause: Axon Framework 5.4.2 regression in AbstractMessageStream (fetchNext outside the lock, #5231/#5236, the
  defect of UP-0021), hit in Axon's sourcing chain rather than in the retry: SourcingEventMessageStream -> onNext
  (DecisionCaptureEngine) -> onNext (DefaultEventStoreTransaction) -> filter -> onComplete -> reduce. When the gRPC
  thread delivers the whole Axon Server source response while the consumer thread is inside FilteringMessageStream's
  fetch nested in CompletionCallbackMessageStream's fetch, Filtering flushes its owed callback on the consumer thread
  and CompletionCallback drops it as a signal from its own fetching thread, so the Reducer is never called back. In CI
  this was a read (idempotency check or entity sourcing) of a retried SubscribeStudent, whose INVOCATION phase started
  on conflict-retry-1 and never completed. Trigger (AND-gate): the response has to land inside that nested fetch. Not
  caused by ConflictRetryingCommandBus. Fixed upstream by #5322 / #5330 (Axon 5.4.3, unreleased on 2026-12-05); Axon
  5.4.1 does not have the regression
fix: author decision A1 (2026-12-05) - the `axon` catalog key (both BOMs) held at 5.4.1 until Axon 5.4.3, with an
  `UPSTREAM: UP-0021` marker; a Renovate package rule (allowedVersions !/^5\.4\.2$/ for org.axonframework:* and
  io.axoniq.framework:*, marker, PR note) so 5.4.2 is not proposed again and 5.4.3+ is; ConflictRetryingCommandBus
  unchanged; EventNamesTest compares with QualifiedName(MessageNamespace.COURSES, "StudentSubscribed") instead of
  rebuilding the name from the nullable 5.4.1 namespace(); new ADR-0027 records the pin; ADR-0024 refers to it; UP-0021
  extended (second symptom, standalone reproduction of the read chain, root cause in DefaultEventStoreTransaction.source,
  the pin as second workaround with its two markers, removal steps); ADR-0004 and ADR-0014 caveats no longer name 5.4.2
verification:
  commit: 5dd588b on gsd/phase-4-race-test-hang (not pushed)
  target_test: { result: pass, detail: "in-situ spin probe (one-student race, 0-3 ms spin on every sourcing thread, 8 s
    timeout) 0 hangs in 6,000 of 6,000 iterations on the repository's own 5.4.1 build (axon-messaging-5.4.1.jar, no init
    script); SubscribeRaceIntegrationTest passed in :command-service:integrationTest --rerun" }
  mutation_check: { result: skipped, reason_if_skipped: "no Stryker for Kotlin/JVM in this repository, and the fix is a
    dependency version, not a code line; revert-and-reconfirm on that version line takes its place" }
  no_op_deletion: { result: pass, deletion_justified_by_rca: n/a, detail: "adds a version pin, a Renovate rule and
    records; the EventNamesTest assertion is stronger (expected literal name instead of a name rebuilt from itself)" }
  adjacent_tests: { result: pass, suites_run: ["build (every module check, all suites, detekt, kover, licences,
    governance checks, :build-logic TestKit lanes)", ":command-service:integrationTest --rerun",
    ":architecture-rules:architectureTest --rerun", ":code-rules:architectureTest --rerun", ":koverVerify",
    ":checkCoverageTiers", "spotlessCheck", "checkAdrs", "checkUpstreamRecords"] }
  revert_and_reconfirm: { result: pass, bug_returned_on_revert: true, fixed_on_reapply: true, detail: "only the catalog
    line set back to 5.4.2: hangs in iterations 1, 2 and 3 of the probe (24 s); restored to 5.4.1: 0 in 6,000" }
  other: "dependencyInsight: axon-messaging 5.4.1 and axon-server-connector 5.4.1 on :command-service runtimeClasspath;
    CI lint steps green (editorconfig-checker, typos, vale 67 files, reuse lint, renovate-config-validator --strict
    renovate.json5 with a local RE2 fallback warning, line-ending renormalisation); advisory
    scripts/upstream/changed-dependencies.sh b34300d HEAD lists UP-0021 among 10 records for the changed key `axon`;
    standalone SourcingRepro 3/3 HANG on 5.4.2, 3/3 COMPLETED on 5.4.1; scripts/qodana.sh on the committed HEAD
    5dd588b: exit 0, 0 problems, no baseline"
  guardrail_verdict: accepted
files_changed:
  - gradle/libs.versions.toml
  - renovate.json5
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EventNamesTest.kt
  - docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md
  - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/upstream/0021-stacked-message-stream-lost-callback.md

## Prevention

- five_whys (branching, from reasoning_checkpoint.candidate_causes):
  - code (Axon library): a SubscribeStudent never completed -> its INVOCATION phase waited on an event-store read whose
    Reducer was never called back -> the 5.4.2 AbstractMessageStream drops a same-thread signal in Filtering nested in
    CompletionCallback inside Axon's own DefaultEventStoreTransaction.source chain -> the project had built on 5.4.2
    since its start (2717e34) -> the earlier session (conflict-retry-test-hang) took only the retry chain off the defect
    and recorded entity sourcing as residual exposure without probing that chain, so the wider reach of the defect stayed
    unmeasured (actionable: when a library defect is found in one chain, probe every chain of the same shape before
    settling on a chain-local workaround)
  - environment (trigger): the response has to land while the consumer thread is inside the nested fetch -> on an idle
    machine that window is narrower than 1 in 2,000 races (0 hangs in 2,000 no-spin iterations) -> only a loaded CI
    runner preempted the consumer there (actionable: a spin probe, not a brute-force loop, decides whether a version is
    affected)
  - config (dependency selection): nothing in the build could say "skip this version" -> Renovate would have proposed
    5.4.2 again after any downgrade (actionable: a package rule that excludes exactly the defective version)
- why_not_caught: no gate existed for this class: SubscribeRaceIntegrationTest runs each race once and the window is
  narrower than 1 in 2,000 races on an idle machine, so CI passed until a loaded runner hit it; the previous session
  named entity sourcing as residual exposure but scoped its fix and its spin probe to the retry chain
- recurrence_guard: the `axon = "5.4.1"` pin in gradle/libs.versions.toml with its `UPSTREAM: UP-0021` marker; the
  renovate.json5 package rule (allowedVersions `!/^5\.4\.2$/` for org.axonframework:* and io.axoniq.framework:*, PR note
  pointing at the removal and revisit steps); ADR-0027 with its revisit triggers (5.4.3 on Maven Central, or Phase 4
  planning of event processors, a token store or subscription queries); UP-0021 "How to verify removal" step 6 (the
  event-store read probe, at least 6,000 iterations without a hang, before the pin goes); checkUpstreamRecords pairs the
  markers with the record and the upstream advisory shows UP-0021 on every Axon bump; the knowledge-base entry
