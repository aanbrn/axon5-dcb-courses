---
id: "UP-0015"
product: "image-axonserver"
product-version: "2026.1.9"
status: "open"
workaround: true
upstream: []
reported: null
updated: "2026-12-22"
---

# UP-0015: Axon Server rejects a DCB append before the competing events are readable, so a single read beyond the marker can miss the conflicting event

## Symptom

When two decisions append against the same consistency marker and Axon Server rejects one of them, a client that
reads beyond that marker right after the rejection can get no event back, although the event of the winning append is
what caused the rejection. Shortly afterwards, after a few milliseconds and up to more than 100 ms for a large winning
transaction (see Root cause), the same read returns that event. Axon's
`ConflictDiagnosingEventStorageEngine` makes exactly this single read, so it can miss the conflicting event the same way
once UP-0002 is fixed.

Observed on 2026-11-28 with Axon Server 2026.1.8 (`2026.1.8-nonroot` image with a DCB `default` context, started by
Testcontainers on colima), Axon Framework 5.4.2 and the Axon Server connector of Axoniq Framework 5.4.2. The integration
test `DecisionCaptureIntegrationTest`, case "concurrent creations of one name conflict, are retried and end with exactly
one course", failed in 4 of 5 runs with `IllegalStateException: Required value was null`, because a conflict record
named no conflicting event. ADR-0006 requires every conflict record to name it.

A probe in the capture engine, with lines buffered in memory so that it did not change the timing, logged every read in
four runs of that test:

- 18 of 88 first reads after a rejection returned no event. 17 of them fell in the first conflict round on a fresh
  store and one in the second round.
- Every miss started 0.0 to 2.3 ms after its rejection reached the client and ended 0.3 to 6.0 ms before the
  winning append was acknowledged.
- Each missing stream held only the terminal entry, and its consistency marker equalled the position the read started
  from. Axon Server itself reported nothing beyond the marker. The marker does not cover the winning event, so an
  append with it would still be rejected: this is a visibility gap, not a consistency gap.
- All 70 first reads that ended after the winning append was acknowledged found the event, and all 18 second reads,
  10 ms after a miss, found it too.

Impact on this repository: without the workaround, a conflict record can lack its conflicting event, which ADR-0006
requires for the event explorer and the concurrency demo. The `image-axonserver` product key matches the
dependency-update advisory, so a bump of the Axon Server image lists this record (ADR-0031).

## Minimal reproduction

The program below shows the miss with the official Java connector alone, without Axon Framework or code of this
repository. One round of it:

1. reads the criterion of a new tag to get a consistency marker;
2. appends transaction A with 5,000 events and, 15 ms later, transaction B with one event, both with that marker and
   that criterion;
3. when A wins and Axon Server rejects B, reads beyond the marker with the same criterion, from B's rejection callback;
4. reads the same again 10 ms after that read is done and A is acknowledged.

A miss is a first read that returns no event and the marker it started from, although the events of A are what caused
the rejection. In the runs below the second read of every miss returned all 5,000 events. The program prints one line
per round, and its last line counts the rejected appends that missed. The [issue draft](#upstream-issue-draft) repeats
the build file and the program byte for byte, because a published text has to stand on its own: change both together.

### Run it

Start Axon Server 2026.1.9 with a DCB `default` context. The digest of the image is pinned by the catalog entry
`image-axonserver` of `gradle/libs.versions.toml`.

```sh
docker run -d --rm -p 8024:8024 -p 8124:8124 \
  -e AXONIQ_AXONSERVER_STANDALONE_DCB=true -e AXONIQ_AXONSERVER_DEVMODE_ENABLED=true \
  docker.axoniq.io/axoniq/axonserver:2026.1.9-nonroot
```

The server takes about half a minute to start, and the context is ready a few seconds after
`http://localhost:8024/v1/public/context` first lists it. A run before that fails at its first read, before it appends
anything, and is simply run again. While the gRPC port is down it reports `UNAVAILABLE` and does not exit, so stop it
with Ctrl+C. After that it can still stop with `Unknown Context default`.

In an otherwise empty directory, put this `build.gradle.kts` next to an empty `settings.gradle.kts` and run
`gradle printClasspath` (Gradle 9.9.4 here), which writes the runtime classpath of the connector to `classpath.txt`:

```kotlin
plugins { java }

repositories { mavenCentral() }

dependencies { implementation("io.axoniq:axonserver-connector-java:2026.1.2") }

tasks.register("printClasspath") {
    val runtime = configurations.runtimeClasspath
    val output = layout.projectDirectory.file("classpath.txt")
    doLast { output.asFile.writeText(runtime.get().files.joinToString(File.pathSeparator)) }
}
```

Save the program there as `MinimalRepro.java` and run it on JDK 25:

```sh
java -cp "$(cat classpath.txt)" MinimalRepro.java localhost:8124
```

### The program

It takes the server address, the number of events of A, the number of rounds and the delay of B in milliseconds. When
B wins a round instead of A, the round has nothing to check and the program says so.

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
                AxonServerConnectionFactory.forClient("minimal-repro")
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

### Results on 2026.1.9

Runs with the default arguments, as missed rejected appends of all rejected appends:

- Testcontainers-style container, warm: 9 of 10 and 8 of 8.
- Compose-style container (`AXONIQ_AXONSERVER_STANDALONE_DCB=true`), started for these runs: 8 of 10, 7 of 8 and
  7 of 8.
- The run whose lines the issue draft quotes, on a new compose-style container: 3 of 3. B won the other seven rounds.

The Testcontainers-style container was started as the `AxonServerContainer` of `axoniq-testcontainer` starts the server
(short Raft timeouts and a cluster set-up call) and had served earlier runs. The compose-style container was new and
used the default timeouts. The runs were on macOS with colima and Temurin 25.

The empty result does not let a stale append through: in one round of a probe of the same day, a third append with the
old marker, sent right after an empty read and before A was acknowledged, was rejected too.

### What opens the window

A second harness, on raw `dcb.proto` gRPC stubs with nanosecond timing, varied the knobs further. It is not kept here.

Opens the window:

- The first append of a fresh store, even with one event per transaction: 12 of 14 fresh containers showed a miss in
  their first round, with 2 or 12 contenders.
- A winning transaction of thousands of events, on a warm store too. With two contenders and 2,000 events, the harness
  missed in all 21 rounds in which the large transaction won, over three runs. With 5,000 events the program missed in
  9 of 9 (B 5 ms after A), 8 of 8 and 9 of 10 rounds on a warm store.
- A winning transaction of 100 to 500 events only now and then: 0 of 10 rounds with 100 events, 2 of 10 with 500.

Places the read in the window:

- B's append has to reach the server after A has passed its condition check and before A is committed. With 5,000
  events a delay of 15 ms works on a fresh and on a warm server. With 5 ms B won every round on a cold server, and
  with 30 ms part of the window was already over (3 of 8 missed).
- The read has to follow the rejection at once. A second read 10 ms later covered the windows of single-event and
  2,000-event transactions. With 5,000 events the program, whose second read waits for the acknowledgement of A, got all
  events back, and a harness run, whose second read did not wait for it, got none in 3 of 3 rounds.

No effect:

- the number of contenders, the shape of the criteria and the number of tags per event;
- releasing the appends from one thread or from several, and reading on the callback thread or on a pool;
- one channel or a separate one for the read, and the condition in its own message or together with the event;
- the Testcontainers-style or the compose-style start of the server.

A 1 MB payload and 200 extra tags on the winning event did not open a window either (0 misses of 88 rejections each).

### What the server logs

TRACE logging was switched on with two environment variables of the container, for package names taken from the class
list of the server jar (names only, nothing decompiled):

```sh
-e LOGGING_LEVEL_IO_AXONIQ_AXONSERVER_ENTERPRISE_EVENT=TRACE
-e LOGGING_LEVEL_IO_AXONIQ_AXONSERVER_EVENTSTORE_DISRUPTOR=TRACE
```

The first append of a fresh store, with two contenders. The lines are cut to time, thread, logger and message, without
the Disruptor sequence number.
The first two requests are the appends of A and B, the first source request after the failure is B's read, and the
last one is the repeated read, which found the event:

```text
10:33:34.889 [grpc-executor-1] LoggingEventStoreService : Request to append events for context "default".
10:33:34.943 [grpc-executor-4] LoggingEventStoreService : Request to append events for context "default".
10:33:34.979 [ppend-default-0] ReserveHandler : Reserved: RegularSequence[value=0]
10:33:34.980 [ppend-default-4] LoggingHandlerDecorator : default - invoking the EventStorageEngineHandler handler.
10:33:34.981 [ult-raftState-0] LoggingEventStoreService : Request to append events for context "default" failed.
10:33:34.987 [grpc-executor-2] LoggingEventStoreService : Request to source events for context "default".
10:33:34.993 [ppend-default-4] LoggingHandlerDecorator : default - invoked the EventStorageEngineHandler handler.
10:33:34.993 [ppend-default-5] LoggingHandlerDecorator : default - invoking the CommitHandler handler.
10:33:34.995 [ppend-default-5] LoggingHandlerDecorator : default - invoked the CommitHandler handler.
10:33:35.009 [grpc-executor-4] LoggingEventStoreService : Request to source events for context "default".
```

A warm store, with 5,000 events in A. Both source requests, B's read and the repeated one, returned nothing:

```text
10:34:17.722 [ppend-default-0] ReserveHandler : Reserved: RegularSequence[value=4]
10:34:17.722 [ppend-default-4] LoggingHandlerDecorator : default - invoking the EventStorageEngineHandler handler.
10:34:17.722 [ult-raftState-0] LoggingEventStoreService : Request to append events for context "default" failed.
10:34:17.750 [grpc-executor-3] LoggingEventStoreService : Request to retrieve the event store head for context "default".
10:34:17.751 [grpc-executor-3] LoggingEventStoreService : Request to source events for context "default".
10:34:17.795 [ppend-default-4] LoggingHandlerDecorator : default - invoked the EventStorageEngineHandler handler.
10:34:17.803 [grpc-executor-3] LoggingEventStoreService : Request to source events for context "default".
10:34:17.833 [ppend-default-5] LoggingHandlerDecorator : default - invoking the CommitHandler handler.
10:34:17.838 [ppend-default-5] LoggingHandlerDecorator : default - invoked the CommitHandler handler.
```

`GetHead`, sent from the rejection callback in the harness runs that called it, returned the old HEAD, equal to the
marker, in 14 of 14 rounds. [Root cause](#root-cause) holds the order that these logs and `GetHead` show and what sets
the length of the window.

### In this repository

Change the default of `conflictReadDelays` in `DecisionCaptureEngine` to an empty list, which makes one read as before
the workaround, and run the test five times:

```sh
mise x -- ./gradlew :command-service:integrationTest --tests '*DecisionCaptureIntegrationTest*' \
  --rerun --no-build-cache --console=plain
```

Before the workaround the test failed at the `checkNotNull` of `conflictingEvent` in 4 of 5 runs, and in 3 of 5 with
the workaround reverted. The unit test
`DecisionCaptureEngineTest` shows the client side deterministically: an engine double hides the events from the first
read, as Axon Server does in the race.

### Open questions

- Whether the same happens through the `AxonServerEventStorageEngine` of Axon Framework 5.4.3 outside this repository.
  It is expected, because the engine maps commit and source one to one onto these calls, but it was not run.
- How often a single-event window on a warm store is missed with a native Linux Docker round trip, well below the
  2.5 ms here.
- Why a first attempt outside the project saw no miss on 2026.1.8. It used `EventSourcingConfigurer` with the Axon
  Server engine and read in the commit-failure callback, and in more than 2,000 rejected appends none of the reads
  ended before the winning append was acknowledged.
- Whether the `CommitHandler` stage is what advances the readable HEAD, as [Root cause](#root-cause) infers.

## Root cause

Axon Server is not open source. The order below is what its TRACE log and `GetHead` showed on 2026.1.9
(examples under [Minimal reproduction](#minimal-reproduction)):

1. The winning append passes its condition check, and the `ReserveHandler` stage reserves its sequences.
2. The check of the losing append sees the reservation, and Axon Server rejects it at once, closing the call with
   `ConsistencyConditionException`.
3. A source request of the loser is served and returns no event, because a source stream is capped by the HEAD of the
   event store, as the comment in `dcb.proto` says.
4. HEAD covers the winner only after its storage stages (`EventStorageEngineHandler`, `LabelStoreHandler` and the label
   indexes) and then its `CommitHandler` stage have run.

So a source or `GetHead` request that is served between the rejection and the commit sees the old HEAD.

The window lasts from the reservation to the commit, and the slowest storage stage of the winner sets it: about 14 ms
for the first append of a fresh store, tens to over 100 ms for a winning transaction of thousands of events, about 1 ms
for a single event on a warm store. A miss needs a window longer than the round trip from the rejection to the read,
about 2.5 ms on the colima setup here. That fits what was observed in this repository, where the misses fell almost all
in the first round on a fresh store.

The claim that the `CommitHandler` stage advances the readable HEAD rests on the stage names, the timing and `GetHead`,
because there is no source to read.

The client cannot learn the conflicting event any other way. `AxonServerEventStorageEngine` builds the
`AppendEventsTransactionRejectedException` from the failure message and the tags of the condition only
([lines 389-407][engine]), so `conflictingEvent()` is empty on this path. `ConflictDiagnosingEventStorageEngine` sources
beyond the marker once, without a retry ([lines 101-118][diagnosing]). Neither a web search on 2026-11-28 nor a keyword
search of the 64 pages of the Axon Server reference 2026.1, its release notes up to 2026.1.9 included, on 2026-12-22
found a statement on whether a read after a rejection is guaranteed to see the conflicting event. The rejection itself
carries neither that event nor its position: it is a `CANCELLED` status with a message and an error code.

This record is independent of UP-0002. That defect stops the Axon class from diagnosing on Axon Server at all, and this
one makes any single diagnostic read miss now and then.

[engine]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/event/AxonServerEventStorageEngine.java#L389-L407
[diagnosing]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConflictDiagnosingEventStorageEngine.java#L101-L118

## Workaround

`DecisionCaptureEngine` reads beyond the marker again while the store shows no event, after each of the waits in
`conflictReadDelays`, whose default is `CONFLICT_READ_DELAYS`. The waits hold no thread. The original failure
is always re-raised, and when no event is readable by the last read, or a read fails, the record names none and a
warning is logged. In the probe every miss was covered by the first re-read.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`: the
  `firstEventOf` function.

## Removal criteria

One of these, shown by the Axon Server release notes or its reference:

- An Axon Server release in which the events that caused a rejection are readable to a source request by the time
  the rejection reaches the client, and which documents that guarantee.
- A rejection that carries the conflicting event or its position, which the connector maps onto
  `AppendEventsTransactionRejectedException.conflictingEvent()`. `DecisionDraft` already prefers that event, so no read
  would be needed.

If Axoniq states that the ordering is by design, the record becomes `wont-fix` (ADR-0013).

## How to verify removal

First run the program `MinimalRepro` of Minimal reproduction against the new image, on a fresh container and on a warm
one. A run counts only when its last line, `N of M rejected appends could not read the events that caused the
rejection`, has M above 0, and then N must be 0: every rejected round reads the events of A at once. When M is 0, B never
overlapped A, so change the delay of B (the fourth argument) and run again. The test of this repository misses almost
only on a fresh store, so alone it could pass on a server that still lags.

Then change the default of `conflictReadDelays` to an empty list, which makes one read as before the workaround, bump
`image-axonserver` in `gradle/libs.versions.toml` and run the command under [In this repository](#in-this-repository)
ten times. Every run must pass. Then delete the re-read, the parameter, the three late-visibility tests of
`DecisionCaptureEngineTest` and the marker.

## Prior reports

Two searches on 2026-12-22, GET requests only, found no report of this problem: one before the draft was written
(13:09 to 13:15 UTC) and one before the handover to the author (13:47 to 13:51 UTC). The first:

GitHub issues and pull requests of the `AxonIQ` organisation (`gh search issues` and `gh search prs` with
`--owner AxonIQ`), with the number of issues and of pull requests found:

- `ConsistencyConditionException` (3, 2), `"consistency marker"` (22, 43) and `DCB append rejected` (0, 0);
- `conflicting event` (5, 6), `AppendEventsTransactionRejectedException` (11, 13) and `GetHead` (0, 0).

The related reports are about what a client does with a rejection, not about what the server lets it read:

- [AxonIQ/axoniq-framework#299](https://github.com/AxonIQ/axoniq-framework/issues/299) (closed): the DCB connector
  reported every commit failure as a consistency rejection.
- [AxonIQ/axoniq-framework#811](https://github.com/AxonIQ/axoniq-framework/issues/811) (open): a dispatch-side retry
  cannot recognise a DCB conflict that arrives from Axon Server.
- [AxonIQ/AxonFramework#5327](https://github.com/AxonIQ/AxonFramework/issues/5327) (open): the diagnosing engine never
  diagnoses a wrapped rejection, which is UP-0002 of this repository.

GitHub discussions: of the 57 repositories of the organisation only `AxonIQ/AxonFramework` has them switched on, and the
control query `repo:AxonIQ/AxonFramework` returned none. Each of the six queries above with `org:AxonIQ` returned 0,
while the same anonymous search returned results for a repository of another organisation.

Axoniq forum (`search.json`), with the number of topics found:

- `ConsistencyConditionException` (0), `consistency marker` (5), `DCB append rejected` (2) and `conflicting event` (50,
  the most that one answer holds);
- `AppendEventsTransactionRejectedException` (3), `GetHead` (4), `DCB read after rejection` (0) and
  `consistency condition not met` (5).

The hits that touch DCB are release announcements and usage questions, and none reports this. The announcement of
[Axon Server 2026.1.8](https://discuss.axoniq.io/t/6848) names faster large appends and a leak fix in the consistency
check, nothing about reads after a rejection.

Tracker check: [AxonIQ/axonserver-issues](https://github.com/AxonIQ/axonserver-issues) is a public repository with
issues switched on. Its README says that known issues and vulnerabilities of
dependencies of Axon Server are reported there. All its 27 issues, open and closed, come from one contributor and
concern dependency vulnerabilities; none concerns this problem.

The second search, on 2026-12-22 at 13:47 UTC, repeated the queries of the first over issues, pull requests,
discussions and the forum, and the tracker check. It returned the same issues and pull requests in the same states and
the same counts of forum topics. Every discussions query returned 0 again, while the same anonymous search returned
results for a repository of another organisation. The tracker still holds 27 issues from one contributor.

## Upstream issue draft

Target: a new topic on the Axoniq forum, category Axon Server, as the author decided on 2026-12-22.
[AxonIQ/axonserver-issues](https://github.com/AxonIQ/axonserver-issues) is public, but every issue in it is a
vulnerability entry of a dependency and none is a report from a user (see Prior reports), while users report Axon
Server problems on the forum. The author enters the approved text in the browser, as ADR-0030 says for the Discourse
forum.

Status: not published. Drafted and reviewed on 2026-12-22 (the Codex fact pass, the Claude and Codex reader passes and
the Opus fact pass); it waits for the author's approval (ADR-0030).

Title: Axon Server 2026.1.9: a read right after a DCB append rejection can miss the events that caused it

<!-- prettier-ignore -->
````markdown
## Where a user hits this

A client of the Java connector or of the DCB gRPC API that sends a Source request from its consistency marker right after Axon Server rejected its append, for example to see which event it conflicted with, can get no event back. The same request a little later returns the events. The empty result carries the old marker, and an append with that marker is still rejected, so consistency holds; what lags is what the client can read.

## Environment and versions

- Product and version: Axon Server 2026.1.9, image `docker.axoniq.io/axoniq/axonserver:2026.1.9-nonroot` (digest `sha256:efe34067df5d9c0b205cf58fe43f2645b7142e0d9498a7247bc76bbaca3b355b`), DCB `default` context, development mode
- Also seen on: Axon Server 2026.1.8, through Axon Framework 5.4.2; the program below was not run there
- Related products and versions: `axonserver-connector-java` 2026.1.2
- JDK, operating system and build tool: Temurin 25, macOS with colima, Gradle 9.9.4

## Steps to reproduce

1. Start the server:

   ```sh
   docker run -d --rm -p 8024:8024 -p 8124:8124 \
     -e AXONIQ_AXONSERVER_STANDALONE_DCB=true -e AXONIQ_AXONSERVER_DEVMODE_ENABLED=true \
     docker.axoniq.io/axoniq/axonserver:2026.1.9-nonroot
   ```

2. In an empty directory, put this `build.gradle.kts` next to an empty `settings.gradle.kts` and run `gradle printClasspath`, which writes the classpath of the connector to `classpath.txt`:

   ```kotlin
   plugins { java }

   repositories { mavenCentral() }

   dependencies { implementation("io.axoniq:axonserver-connector-java:2026.1.2") }

   tasks.register("printClasspath") {
       val runtime = configurations.runtimeClasspath
       val output = layout.projectDirectory.file("classpath.txt")
       doLast { output.asFile.writeText(runtime.get().files.joinToString(File.pathSeparator)) }
   }
   ```

3. Wait about half a minute for the server to start. Save the program below there as `MinimalRepro.java` and run `java -cp "$(cat classpath.txt)" MinimalRepro.java localhost:8124`. If it reports `UNAVAILABLE` or `Unknown Context default`, the server is not ready yet: stop the program with Ctrl+C if it has not exited, wait a few seconds and run it again.

Each round makes a conflict on purpose. It reads a new tag to get a consistency marker, then appends A, 5,000 events, and 15 ms later B, one event, both with that marker and criterion. A is meant to win and B to be rejected because of it; when B wins instead, the round has nothing to check. When B is rejected, the program reads from the marker in the rejection callback, and reads once more 10 ms after that read is done and A is acknowledged.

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
                AxonServerConnectionFactory.forClient("minimal-repro")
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

## Expected behavior

The rejection names neither the conflicting event nor its position, so a client that wants to know what it conflicted with has to read, and needs that read to return the events that caused the rejection, here the 5,000 events of A. Is that read meant to see them? I found no statement in the documentation either way.

## Actual behavior

In the run below B was rejected in 3 of the 10 rounds (in the other 7, B won and A was rejected), and all 3 first reads returned no event and the old marker:

```text
round 2: B rejected; read beyond marker 1 right after the rejection: 0 events (marker 1); 10 ms later: 5000 events (marker 5001)
round 6: B rejected; read beyond marker 5004 right after the rejection: 0 events (marker 5004); 10 ms later: 5000 events (marker 10004)
round 8: B rejected; read beyond marker 10005 right after the rejection: 0 events (marker 10005); 10 ms later: 5000 events (marker 15005)
3 of 3 rejected appends could not read the events that caused the rejection
```

How often B is rejected varies from run to run. In five earlier runs of the program, on servers started as in step 1 or the way `axoniq-testcontainer` starts them, 39 of 44 rejected B appends read nothing.

The large append only makes this easy to hit. With one event per append I also got empty reads, from a second client of the gRPC API that sends 2 or 12 conflicting appends at once: on 12 of 14 freshly started servers, whose first commit is the slowest, the first round showed an empty read.

## Likely place

The server's TRACE log suggests that the rejection is sent as soon as the winning append has passed its condition check (the `ReserveHandler` stage), while its events become readable only after the `CommitHandler` stage.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
