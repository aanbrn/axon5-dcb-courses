---
status: resolved
trigger: "Find a minimal reproduction of UP-0015 outside this project (work plan unit H2, budget about 1M tokens; a reproduction not found within it is recorded as the result). Goal: a scratch reproduction outside the repository (its own directory under the scratchpad, catalog-pinned Axon Server image, plain Axon Server connector or raw gRPC dcb.proto client) that shows the miss in a bounded number of runs, with the knobs that make it appear (for example many tags or a large event on the winning append, a fresh context, raw gRPC source request instead of the framework, several readers), or, if none appears within the budget, the negative result with what was tried."
created: 2026-12-22
updated: 2026-12-22
goal: find_root_cause_only
---

## Symptoms

- expected: When Axon Server rejects a losing DCB append, a read beyond the consistency marker made right after the
  rejection returns the winning append's event.
- actual: In DecisionCaptureIntegrationTest, 18 of 88 first reads after a rejection returned no event (17 in the first
  conflict round on a fresh store); each miss started 0.0-2.3 ms after the rejection reached the client and ended
  0.3-6.0 ms before the winning append was acknowledged; the same read 10 ms later found the event.
- errors: IllegalStateException "Required value was null" at the checkNotNull of conflictingEvent, when a conflict
  record names no conflicting event (ADR-0006).
- timeline: Observed 2026-11-28 on Axon Server 2026.1.8 (2026.1.8-nonroot, DCB default context, Testcontainers on
  colima), Axon Framework 5.4.2 and the Axoniq Framework 5.4.2 connector; the project works around it with delayed
  re-reads (conflictReadDelays in DecisionCaptureEngine).
- reproduction: Only inside the project: set the default of conflictReadDelays to an empty list and run
  `mise x -- ./gradlew :command-service:integrationTest --tests '*DecisionCaptureIntegrationTest*' --rerun
  --no-build-cache --console=plain` five times (3-4 of 5 fail). A standalone attempt (plain EventSourcingConfigurer,
  Axon Server engine, 2 or 12 writers at a barrier, read in the commit-failure callback, seven fresh containers, more
  than 2,000 losers) showed no miss: no read ended before the winning acknowledgement. Full record:
  docs/upstream/0015-conflict-read-before-visibility.md.

## Constraints

- Work only in the lane worktree /Users/afanasyev/Development/axon5-dcb-courses/.claude/worktrees/lane-up0015 (branch
  gsd/phase-4-up0015-reproduction) and the session scratchpad
  /private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad;
  never in the main checkout or another worktree, which belong to other lanes.
- Other lanes run Gradle and Docker concurrently: never `./gradlew --stop`; give containers unique names and remove only
  your own.
- Use the Axon Server image pinned in gradle/libs.versions.toml (catalog entry image-axonserver).
- No upstream publication. A found reproduction becomes an issue draft in a later quick task under ADR-0030.
- Budget about 1M tokens; when it runs out without a reproduction, record the negative result and everything tried.

## Current Focus

- bug_class: Heisenbug (timing window between two server-side events; SBFL skipped, no per-test coverage of server)
- known_pattern_candidate: none (no knowledge-base.md in the lane; no MemPalace)
- hypothesis (confirmed): Axon Server rejects a conflicting append as soon as the winner's ReserveHandler stage has
  reserved its sequences, but Source only sees the winner after its CommitHandler stage; a read beyond the marker that
  the server answers in between returns no event.
- next_action: none; the hand-over is done, UP-0015 records the reproduction and its issue draft (quick task 261222-qan)
  under ADR-0030.

reasoning_checkpoint:
  hypothesis: "A read beyond the marker right after a DCB rejection misses the winning events because Axon Server
    sends the rejection after the winner's ReserveHandler stage, while the winner becomes readable (HEAD advances) only
    after its CommitHandler stage; the gap is the winner's slowest storage stage."
  confirming_evidence:
    - "Server TRACE log: winner reserved, loser failed within 0-2 ms, loser's Source received, winner's CommitHandler
      runs 14 ms (first append) to 116 ms (5,000 events) after the reservation; Sources in between returned nothing,
      Sources after it returned the events."
    - "GetHead sent from the loser's rejection callback returns the old HEAD, equal to the marker (14 of 14 rounds)."
    - "Window length follows the storage work: first append of a fresh store and thousands of events miss reliably;
      a single event on a warm store commits within about 1 ms and almost never misses over a 2.5 ms round trip."
  falsification_test: "A Source received by the server between the winner's 'Reserved' line and its CommitHandler line
    that returns the winning events, or a GetHead after a rejection that already covers the winner. Neither occurred."
  fix_rationale: "Not applied (find_root_cause_only). Upstream options: send the rejection only after the conflicting
    transaction is committed, or carry the conflicting sequence in the rejection, or document the lag; client side,
    the project's re-read workaround stays."
  blind_spots: "Server source is closed: the claim that CommitHandler advances the readable HEAD rests on stage names,
    timing and GetHead, not on code. Not tested on native Linux Docker (lower round trip would let single-event windows
    show up more often), on 2026.1.8, or through Axon Framework 5.4.3; why the first standalone attempt saw no miss is
    not verified."
  candidate_causes:
    - "code (server): rejection at reservation, visibility at commit (confirmed)"
    - "data: size of the winning transaction and the first append of a fresh store set the window length (confirmed
      as trigger)"
    - "config: Testcontainers Raft timeouts versus STANDALONE_DCB (eliminated, both reproduce)"
    - "environment: colima round trip of about 2.5 ms hides windows shorter than that (contributes to frequency only)"
  and_gate: "yes: a miss needs the server ordering (root cause) AND a window longer than the client's rejection-to-read
    round trip (fresh store, large transaction, or a stall) AND a read sent right after the rejection."

## Evidence

- timestamp: 2026-12-22 initial
  checked: gradle/libs.versions.toml of the lane
  found: image-axonserver is now 2026.1.9-nonroot@sha256:efe34067...; axon = 5.4.3. The observation of 2026-11-28 was
    on 2026.1.8 and 5.4.2. Local image cache holds no Axon Server image (pull needed).
  implication: the reproduction runs on 2026.1.9; a negative result has to name the version change as a confound.

- timestamp: 2026-12-22 initial
  checked: CreateCourseSlice, IdempotencyInterceptor, DecisionCaptureEngine.diagnose
  found: the project's append condition is an either of three criteria (idempotency=<own key>; course=<own id> and
    type CourseCreated; course-name=<name> and type CourseCreated); the winning event carries three tags. The diagnose
    read sources the full append criteria from the append marker, inside exceptionallyCompose on commit(), so it runs
    synchronously on the gRPC thread that completes the rejected commit.
  implication: the in-project read starts with no hop; the earlier standalone read ran in a UoW commit-failure callback.

- timestamp: 2026-12-22 initial
  checked: AppendBarrier and ArrivalBarrier (test fixtures)
  found: ArrivalBarrier.arrive() completes `released` on the 12th caller's thread, so all twelve held
    `thenCompose { delegate.appendEvents(...) }` continuations, and the unit-of-work commit phases that follow, run on
    that one thread back to back.
  implication: in the project the twelve appends reach the server as a tight burst from one thread; the earlier
    standalone attempt released threads from a barrier, each appending on its own thread.

- timestamp: 2026-12-22 initial
  checked: AxonServerEventStorageEngine 5.4.3 and DcbEventChannelImpl (connector-java 2026.1.2) sources
  found: appendEvents() opens the Append client stream and sends the condition and every event at once; commit() only
    half-closes the stream (onCompleted). source() opens a Source server stream from from_sequence = marker position.
    dcb.proto: "The stream is capped by the HEAD of the event store." A rejection is the call closed with CANCELLED and
    a description containing ConsistencyConditionException; it carries no position.
  implication: a raw-connector harness reproduces exactly what the engine sends; the read result is bounded by HEAD at
    the time the server serves it.

- timestamp: 2026-12-22 run a1
  checked: harness up0015-h2/harness/Repro.java (raw dcb.proto gRPC stubs, no Axon client logic), fresh container
    up0015-h2-a1 started like AxonServerContainer (start-server.sh tc), image 2026.1.9-nonroot pinned digest; 10 rounds,
    12 contenders, project-shaped criteria (idempotency, course+type, course-name+type), appends released as a burst
    from one thread, each loser reads beyond its marker in the gRPC onError callback
  found: REPRODUCED. Round 1 (first append ever on the store, head=0): 11 of 11 losers missed (ev=0, marker 0);
    rejections at 111-114 ms, reads 111-126 ms, winning ack at 133 ms (rejections about 20 ms early, every read ended
    7-10 ms before the ack); every re-read 10 ms later returned the event. Rounds 2-10: 0 misses of 99; rejections up to
    23 ms before the ack (round 7), but every read ended after the ack (round 7, c0: rejected 11.1, read 11.1-40.8, ack
    34.2). Every read took about 8-12 ms, even on an idle store.
  implication: the miss needs no Axon Framework and no project code. It clusters on the first append of a fresh store,
    as in the project (17 of 18). After the first append, a read that arrives during a pending winning write seems to be
    held until the write is visible, so the window closes.

- timestamp: 2026-12-22 probe
  checked: 200 sequential GetHead and Source calls against the idle a1 container
  found: GetHead p50 2.59 ms, p90 3.72; Source p50 2.97 ms, p90 4.62. The colima port forward costs about 2.5 ms a
    round trip; the 8-12 ms reads inside a round come from concurrent load.
  implication: a loser's read reaches the server at the earliest about one round trip after the server rejected it, so
    only a server-side window longer than about 2.5 ms can show up as a miss on this setup.

- timestamp: 2026-12-22 runs b1, b2 (fresh container each, 5 rounds, 12 contenders, 2 pollers)
  found: b1 (cold): round 1 11/11 misses again; reads started 165-168 ms were answered together at about 192 ms with
    no event, the first full poll started at 192.86 ms, the ack came at 198.65 ms; two poller reads that started after
    the first rejection were empty. b2 (one unconditional warm-up append first): 0 misses in all 5 rounds, rejections up
    to 6 ms before the ack, every read ended after it.
  implication: the very first append of a store opens a long window (the first write takes 100-200 ms instead of
    about 15 ms); one prior append removes it for single-event transactions.

- timestamp: 2026-12-22 matrix-1 and matrix-2 (fresh container per line, round 1 is the first append)
  found: round-1 misses per container: two contenders (one loser) 1/1, 1/1; one tag criterion only 1/1; release from
    12 threads at a CyclicBarrier 10/11; separate read channel 10/11; condition and event in one message with
    immediate half-close 11/11; compose mode (STANDALONE_DCB=true, default Raft timeouts) 0/11 then 11/11 and 1/1;
    read from a cached thread pool instead of the gRPC callback 0/11 then 11/11 and 8/11. In total 12 of 14 fresh
    containers showed a miss in round 1. In k5v-pool-b the reads were answered in two groups: the ones started
    112.5-115.1 ms came back empty at about 128 ms, the ones started 115.2-117.2 ms came back with the event at 141 ms
    (ack 130.4 ms).
  implication: none of these knobs is required; the zero-miss containers are run-to-run variation. The server answers
    held reads in groups with the HEAD of that moment, so whether a read misses depends on which group it falls into.

- timestamp: 2026-12-22 matrix-3 (fresh container per line, one warm-up append, 8 rounds, 1 poller)
  found: w1 (1 MB single-event payload, 12 contenders): 0/88; every rejection came after the ack, because a loser is
    rejected only after its own 1 MB request has arrived. w3 (200 extra tags per event): 0/88, rejections up to 6.7 ms
    early, reads ended after the ack. w2 (4 contenders, 2,000 events per transaction): misses in 7 of 8 rounds, 15/24
    losers, 20 empty poller reads that started after the first rejection; the event became readable 1-4 ms before the
    ack (round 1: last empty poll 323.66-327.19, first full poll started 327.23, ack 331.00, first rejection 292.73).
  implication: the window is not specific to a fresh store. It is as long as the winning transaction takes to become
    readable after it passed its condition check, so a large winning transaction reproduces the miss on a warm store,
    round after round.

- timestamp: 2026-12-22 container c1 (warm, one long-lived container), scenario winnerEvents
  checked: two contenders with the same marker and criteria; contender 0 appends N events and half-closes, the
    harness waits loserDelayUs, then contender 1 appends one event; with headAtRejection=true the loser also calls
    GetHead in its onError callback
  found: N=100: 0/10 (rejections at most 3.5 ms early); N=500: 2/10; N=2000, delay 2 ms: 7/10; N=2000, delay 4 ms: 7/10;
    N=2000, delay 8 ms: 7/10. In every round where the 2,000-event transaction won (14 of 14 over the two delayed runs)
    the loser's read was empty and GetHead, answered after the rejection, still returned the old HEAD equal to the
    marker (for example marker 18810, rejection at 151.87 ms, GetHead 18810 at 157.74 ms, ack 165.29 ms, re-read 10 ms
    later returned all 2,000 events). In the other rounds the single-event transaction overtook the large one and won,
    the large one was rejected after the small one's ack, and the read found the event.
  implication: direct evidence of the mechanism: Axon Server sends the rejection while the winning transaction is not
    yet below HEAD, and Source is capped by HEAD, so the read beyond the marker returns only the old marker. The
    reproduction is deterministic once the large transaction passes its check first.

- timestamp: 2026-12-22 containers d1, d2 (server logging raised by configuration only)
  checked: Spring Boot log levels set through environment variables (TRACE for
    io.axoniq.axonserver.enterprise.event and io.axoniq.axonserver.eventstore.disruptor); the package names were taken
    from the class list of /axonserver/axonserver.jar (names only, nothing decompiled). Logs kept in
    up0015-h2/logs/d2-server-first-append.log and d2-server-all.log.
  found: the server runs each append through a Disruptor pipeline whose stages it logs per transaction: ReserveHandler
    (condition check; logs "Reserved: RegularSequence[value=N]"), then in parallel EventStorageEngineHandler,
    LabelStoreHandler, LastSequenceIndexHandler and SequencePerLabelIndexHandler, then CommitHandler. A conflicting
    append fails right after its own ReserveHandler run, logged on thread default-raftState-0. First append of a fresh
    store (2 contenders), server times 10:33:34: A received .889, B received .943, A reserved .979, B failed .981, A's
    EventStorageEngineHandler .980-.993, loser's Source received .987, A's CommitHandler .993-.995, re-read .009 next
    second found the event. Warm store, A with 5,000 events: A reserved 17.722, B failed 17.722, A's
    EventStorageEngineHandler 17.722-17.795, loser's Source 17.751 and re-read 17.803 both empty, A's CommitHandler
    17.833-17.838 (server-side window about 116 ms); next round window 18.121-18.167. Warm store, single-event
    transaction: reserve, storage and commit all within about 1 ms (57.875).
  implication: root cause confirmed from the server's own log: the condition check (ReserveHandler) sees a reserved
    but uncommitted transaction and the rejection is sent at once, while Source only sees transactions after their
    CommitHandler ran. The window is the time from the winner's reservation to its commit, set by its slowest storage
    stage: about 14 ms for the first append of a fresh store, tens of milliseconds for thousands of events, about 1 ms
    for one event on a warm store (below the 2.5 ms client round trip here, hence the rare later-round miss in the
    project).

- timestamp: 2026-12-22 minimal reproduction up0015-h2/minimal/MinimalRepro.java
  checked: about 130 lines on the official Java connector (axonserver-connector-java 2026.1.2: AxonServerConnectionFactory,
    DcbEventChannel.startTransaction/append/commit, source). Per round: source a fresh tag criterion for a marker;
    transaction A with N events (default 5,000) and, after a delay (default 15 ms), transaction B with one event, same
    marker and criterion; in B's rejection callback source beyond the marker; source again 10 ms later.
  found: warm c1 (tc): N=2,000 delay 5 ms 5/10; N=5,000 delay 5 ms 9/9; N=5,000 delay 15 ms 8/8. Fresh e2 (compose,
    STANDALONE_DCB=true): delay 5 ms B always won (0/0, cold server and client); delay 15 ms 7/8 and again 7/8; delay
    30 ms 3/8 (B arrives when the window is partly over). Every miss returned 0 events with the old marker, and the read
    10 ms later returned all N events.
  implication: a standalone reproduction without Axon Framework or project code, on both container setups, with the
    knobs that open the window (size of the winning transaction, or the first append of a fresh store) and the one that
    places the read in it (B after A's reservation, before its commit).

- timestamp: 2026-12-22 correction and cleanup
  found: the pinned image was in the local cache after all (`docker pull` reported "Image is up to date"); the first
    listing filtered it out. All up0015-h2-* containers were removed at the end; the copied server jar (used only to list
    class names) was deleted from the scratchpad. The single-use Gradle build of the scratch classpath (--no-daemon,
    17:18) left no daemon; the two running Gradle daemons (started 06:40 and 17:24) belong to other lanes.

## Eliminated

- hypothesis: the miss needs Axon Framework or project code (decorators, unit of work, retry, many slices)
  evidence: the raw dcb.proto harness and the 143-line connector program reproduce it with no framework at all
  timestamp: 2026-12-22

- hypothesis: the miss needs many contenders, the project's three criteria or several tags per event
  evidence: two contenders (one loser) with one tag criterion miss on the first append (k1, k1-b, k2)
  timestamp: 2026-12-22

- hypothesis: the Testcontainers start-up (short Raft timeouts, cluster/init) is required
  evidence: compose mode (AXONIQ_AXONSERVER_STANDALONE_DCB=true, default timeouts) misses on the first append (k4v,
    k4v-compose-b) and with large transactions (e2, 7/8 and 8/10)
  timestamp: 2026-12-22

- hypothesis: the read must run on the gRPC callback thread or share the write channel
  evidence: reads from a cached thread pool (k5v 11/11, k5v-pool-b 8/11) and over a separate channel (k6 10/11) miss
  timestamp: 2026-12-22

- hypothesis: a large payload or many tags on the winning event open the window
  evidence: 1 MB payload: every loser was rejected after the ack, because the server checks a loser only after its own
    request arrives (w1, 0/88); 200 extra tags: rejections up to 6.7 ms early, no miss (w3, 0/88)
  timestamp: 2026-12-22

- hypothesis: after the first append of a store, Axon Server holds a read that arrives during a pending write until
  the write is visible, so the window exists only on a fresh store
  evidence: with 2,000-5,000-event winning transactions on a warm store the server answers the loser's Source between
  the winner's reservation and its commit (server log 17.751 between 17.722 and 17.838), and the read is empty
  timestamp: 2026-12-22

## Resolution

root_cause: Axon Server rejects a conflicting DCB append as soon as the winning transaction has passed its condition
  check and reserved its sequences (ReserveHandler stage of the DISRUPTOR append pipeline), and sends the rejection at
  once. The winning events become readable to Source, which is capped by HEAD, only after the transaction's storage
  stages (EventStorageEngineHandler, LabelStoreHandler, the label indexes) have finished and its CommitHandler stage
  has run. A read beyond the marker that the server answers in between returns no event and the old marker; GetHead
  sent from the rejection callback still returns the old HEAD. The window lasts from the winner's reservation to its
  commit: about 14 ms server-side for the first append of a fresh store (cold first write to the segment), tens to
  over 100 ms for transactions of thousands of events, about 1 ms for a single event on a warm store. Contributing
  conditions (AND-gate): a window longer than the client's rejection-to-read round trip (about 2.5 ms on colima), and
  a read sent right after the rejection. This explains the project's pattern: 17 of 18 misses on the first append of a
  fresh store, 1 on a later single-event round (a rare stall).

reproduction:
  minimal: up0015-h2/minimal/MinimalRepro.java in the session scratchpad (text below). Official Java connector only
    (io.axoniq:axonserver-connector-java:2026.1.2). Defaults: 10 rounds, transaction A with 5,000 events, B with one
    event 15 ms later, same marker and criterion. Results: 9/10 and 8/8 on a warm Testcontainers-style container,
    8/10, 7/8 and 7/8 on a compose-style container (STANDALONE_DCB=true); every miss returned 0 events and the old
    marker, and the read 10 ms later returned all 5,000 events.
  harness: up0015-h2/harness/Repro.java (raw dcb.proto stubs, nanosecond timing, pollers, GetHead at rejection,
    knobs contenders, release, readOn, readChannel, uniqueCriteria, extraTags, payload, events, winnerEvents,
    loserDelayUs, warmup, pollers, probe). Scripts: start-server.sh (tc or compose start, pinned image, unique name,
    EXTRA_ENV for diagnostic log levels), fresh-run.sh (one fresh container per run, removed afterwards), matrix.sh with
    matrix-1..3.txt. Logs of every run: up0015-h2/logs/.
  classpath: up0015-h2/harness/build.gradle.kts resolves it once (`mise x -- ./gradlew -p <harness dir> printClasspath
    --no-daemon` from the lane worktree) into raw.classpath (connector only) and framework.classpath (adds Axon
    Framework 5.4.3, unused so far). Run: `mise x -- java -cp "$(cat raw.classpath)" MinimalRepro.java host:port`.
  server: docker.axoniq.io/axoniq/axonserver:2026.1.9-nonroot@sha256:efe34067df5d9c0b205cf58fe43f2645b7142e0d9498a7247bc76bbaca3b355b
    (catalog entry image-axonserver), colima on macOS, Temurin 25.

knobs:
  opens the window: the first append of a fresh store (12 of 14 fresh containers missed in round 1 with single-event
    transactions, 2 or 12 contenders); a winning transaction of thousands of events (2,000: 21 of 21 rounds in which it won,
    over three harness runs on c1; 5,000: 9/9, 8/8 and 9/10 with the connector); a winning transaction of 100-500 events opens a window only now
    and then (0/10, 2/10).
  places the read in it: B's append must reach the server after A's reservation and before A's commit; with 5,000
    events a delay of 15 ms works on cold and warm servers, 5 ms lets B win on a cold server, 30 ms lands after part
    of the window (3/8). The read must follow the rejection at once; the 10 ms re-read covered single-event and
    2,000-event windows but not 5,000-event ones (reread 0 events in 3 of 3).
  no effect: number of contenders, criteria shape, tags per event, release style (one thread or barrier threads),
    callback thread or pool, shared or separate channel, condition in its own message or with the event,
    Testcontainers or compose start-up.

why the first standalone attempt saw no miss: not verified. Its round-1 rejections came 7.7-14.5 ms before the
  acknowledgement, a shorter lead than here (15-38 ms), and its reads went through an Axon Framework unit-of-work
  failure callback; either a later read or a faster first write would explain it. It also ran on 2026.1.8.

open_questions:
  - Whether the same happens through Axon Framework 5.4.3's AxonServerEventStorageEngine outside the project (expected,
    since the engine maps commit and source one to one onto these calls; framework.classpath is ready for it).
  - Frequency of single-event misses on a warm store with a native Linux Docker round trip (well below 1 ms).

fix: none (goal find_root_cause_only)
verification: not applicable
files_changed: []
recorded: docs/upstream/0015-conflict-read-before-visibility.md, quick task 261222-qan
left_running: nothing (containers removed, no daemon started)

minimal_program: up0015-h2/minimal/MinimalRepro.java, kept here because the scratchpad can be cleared.

```java
import com.google.protobuf.ByteString;
import io.axoniq.axonserver.connector.AxonServerConnectionFactory;
import io.axoniq.axonserver.connector.ResultStream;
import io.axoniq.axonserver.connector.event.DcbEventChannel;
import io.axoniq.axonserver.connector.impl.ServerAddress;
import io.axoniq.axonserver.grpc.event.dcb.AppendEventsResponse;
import io.axoniq.axonserver.grpc.event.dcb.ConsistencyCondition;
import io.axoniq.axonserver.grpc.event.dcb.Criterion;
import io.axoniq.axonserver.grpc.event.dcb.Event;
import io.axoniq.axonserver.grpc.event.dcb.SourceEventsRequest;
import io.axoniq.axonserver.grpc.event.dcb.SourceEventsResponse;
import io.axoniq.axonserver.grpc.event.dcb.Tag;
import io.axoniq.axonserver.grpc.event.dcb.TaggedEvent;
import io.axoniq.axonserver.grpc.event.dcb.TagsAndNamesCriterion;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Axon Server DCB: a Source right after an append was rejected can miss the events that caused the rejection.
 *
 * Each round: read the criterion to get a consistency marker; append transaction A (many events) and, 15
 * milliseconds later, transaction B (one event), both with that marker and criterion. When A wins, B is rejected. In
 * B's rejection callback, read beyond the marker with the same criterion: the events of A are expected, because they
 * are what B conflicted with. Ten milliseconds later, read again.
 *
 * Usage: java -cp <axonserver-connector-java and its dependencies> MinimalRepro.java [host:port] [eventsInA] [rounds] [delayOfBMillis]
 */
public class MinimalRepro {

    public static void main(String[] args) throws Exception {
        String[] address = (args.length > 0 ? args[0] : "localhost:8124").split(":");
        int eventsInA = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        int rounds = args.length > 2 ? Integer.parseInt(args[2]) : 10;
        int delayOfBMillis = args.length > 3 ? Integer.parseInt(args[3]) : 15;

        AxonServerConnectionFactory factory =
                AxonServerConnectionFactory.forClient("up0015-repro")
                                           .routingServers(new ServerAddress(address[0], Integer.parseInt(address[1])))
                                           .build();
        DcbEventChannel store = factory.connect("default").dcbEventChannel();
        int rejectedWhileAPending = 0;
        int missed = 0;
        for (int round = 1; round <= rounds; round++) {
            Tag tag = Tag.newBuilder().setKey(utf8("course-name")).setValue(utf8(UUID.randomUUID().toString())).build();
            Criterion criterion = Criterion.newBuilder()
                                           .setTagsAndNames(TagsAndNamesCriterion.newBuilder()
                                                                                 .addName("CourseCreated")
                                                                                 .addTag(tag))
                                           .build();
            long marker = read(store.source(request(0, criterion)))[1];
            ConsistencyCondition condition =
                    ConsistencyCondition.newBuilder().setConsistencyMarker(marker).addCriterion(criterion).build();

            DcbEventChannel.AppendEventsTransaction a = store.startTransaction(condition);
            for (int i = 0; i < eventsInA; i++) {
                a.append(event(tag));
            }
            CompletableFuture<AppendEventsResponse> aCommitted = a.commit();
            Thread.sleep(delayOfBMillis);
            CompletableFuture<AppendEventsResponse> bCommitted = store.startTransaction(condition)
                                                                      .append(event(tag))
                                                                      .commit();
            // The read is sent from B's rejection callback, as soon as the rejection arrives.
            CompletableFuture<ResultStream<SourceEventsResponse>> readAfterRejection =
                    bCommitted.handle((ok, failure) -> isRejection(failure) ? store.source(request(marker, criterion))
                            : null);

            Throwable aFailure = aCommitted.handle((ok, failure) -> failure).get(30, TimeUnit.SECONDS);
            Throwable bFailure = bCommitted.handle((ok, failure) -> failure).get(30, TimeUnit.SECONDS);
            ResultStream<SourceEventsResponse> firstRead = readAfterRejection.get(30, TimeUnit.SECONDS);
            if (aFailure != null || firstRead == null) {
                System.out.printf("round %d: A %s, B %s; nothing to check%n", round, outcome(aFailure),
                                  outcome(bFailure));
                continue;
            }
            rejectedWhileAPending++;
            long[] first = read(firstRead);
            Thread.sleep(10);
            long[] second = read(store.source(request(marker, criterion)));
            if (first[0] == 0) {
                missed++;
            }
            System.out.printf("round %d: B rejected; read beyond marker %d right after the rejection: %d events "
                                      + "(marker %d); 10 ms later: %d events (marker %d)%n",
                              round, marker, first[0], first[1], second[0], second[1]);
        }
        System.out.printf("%d of %d rejected appends could not read the events that caused the rejection%n", missed,
                          rejectedWhileAPending);
        factory.shutdown();
    }

    /** Axon Server rejects an append whose condition is not met by closing the call with ConsistencyConditionException. */
    private static boolean isRejection(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (String.valueOf(cause.getMessage()).contains("ConsistencyConditionException")) {
                return true;
            }
        }
        return false;
    }

    private static String outcome(Throwable failure) {
        return failure == null ? "appended" : isRejection(failure) ? "rejected" : "failed (" + failure + ")";
    }

    private static SourceEventsRequest request(long from, Criterion criterion) {
        return SourceEventsRequest.newBuilder().setFromSequence(from).addCriterion(criterion).build();
    }

    private static TaggedEvent event(Tag tag) {
        Event event = Event.newBuilder()
                           .setIdentifier(UUID.randomUUID().toString())
                           .setTimestamp(System.currentTimeMillis())
                           .setName("CourseCreated")
                           .setVersion("1")
                           .setPayload(utf8("{\"name\":\"Event Modeling\"}"))
                           .build();
        return TaggedEvent.newBuilder().setEvent(event).addTag(tag).build();
    }

    /** Reads a source stream to its end and returns the number of events and the consistency marker. */
    private static long[] read(ResultStream<SourceEventsResponse> stream) throws InterruptedException {
        long events = 0;
        while (true) {
            SourceEventsResponse response = stream.nextIfAvailable(30, TimeUnit.SECONDS);
            if (response == null) {
                throw new IllegalStateException("The source stream ended without a consistency marker",
                                                stream.getError().orElse(null));
            }
            if (response.hasEvent()) {
                events++;
            } else if (response.getResultCase() == SourceEventsResponse.ResultCase.CONSISTENCY_MARKER) {
                stream.close();
                return new long[]{events, response.getConsistencyMarker()};
            }
        }
    }

    private static ByteString utf8(String text) {
        return ByteString.copyFromUtf8(text);
    }
}
```
