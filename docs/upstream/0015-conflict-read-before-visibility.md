---
id: "UP-0015"
product: "image-axonserver"
product-version: "2026.1.8"
status: "open"
workaround: true
upstream: []
reported: null
updated: "2026-11-28"
---

# UP-0015: Axon Server rejects a DCB append before the competing events are readable, so a single read beyond the marker can miss the conflicting event

## Symptom

When two decisions append against the same consistency marker and Axon Server rejects one of them, a client that
reads beyond that marker right after the rejection can get no event back, although the event of the winning append is
what caused the rejection. A few milliseconds later the same read returns that event. Axon's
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
dependency-update advisory, so a bump of the Axon Server image lists this record.

## Minimal reproduction

There is no reproduction outside this repository yet, and the issue draft below waits for one.

In this repository, change the default of `conflictReadDelays` in `DecisionCaptureEngine` to an empty list, which
makes one read as before the workaround, and run the test five times:

```sh
mise x -- ./gradlew :command-service:integrationTest --tests '*DecisionCaptureIntegrationTest*' \
  --rerun --no-build-cache --console=plain
```

Before the workaround three or four of five runs failed at the `checkNotNull` of `conflictingEvent`. The first round of
twelve concurrent creations runs against a fresh store, where the misses cluster. The unit test
`DecisionCaptureEngineTest` shows the client side deterministically: an engine double hides the events from the first
read, as Axon Server does in the race.

A first attempt at a reproduction without the project did not show a miss. It used a plain `EventSourcingConfigurer`
with the Axon Server engine and no decorators. In each round two or twelve writers sourced one tag criterion, waited at
a barrier and appended one event each with the marker of their read, and every loser read beyond the marker in its
commit-failure callback. Seven fresh containers produced more than 2,000 losers and no miss. In one run with timing, 211
of 330 rejections reached the client before the winning append was acknowledged (all eleven in the first round, 7.7 to
14.5 ms early), so the server answered the losers first there too. But none of those reads ended before the
acknowledgement. A reproduction therefore needs a slower winning write or a faster read than that setup gives.

## Root cause

Axon Server is not open source, so the cause is inferred from timing and from the markers the server returns. Axon
Server rejects the losing append, closing the call with `ConsistencyConditionException`, as soon as its condition check
sees the competing transaction. The events of that transaction become readable to a source request only at about the
time that transaction is acknowledged. A source request that the server answers in between finds no event beyond the
marker.

The client cannot learn the conflicting event any other way. `AxonServerEventStorageEngine` builds the
`AppendEventsTransactionRejectedException` from the failure message and the tags of the condition only
([lines 389-407][engine]), so `conflictingEvent()` is empty on this path. `ConflictDiagnosingEventStorageEngine` sources
beyond the marker once, without a retry ([lines 101-118][diagnosing]). A web search on 2026-11-28 found no statement in
the Axon Server documentation on whether a read after a rejection is guaranteed to see the conflicting event.

This record is independent of UP-0002. That defect stops the Axon class from diagnosing on Axon Server at all, and this
one makes any single diagnostic read miss now and then.

[engine]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/event/AxonServerEventStorageEngine.java#L389-L407
[diagnosing]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConflictDiagnosingEventStorageEngine.java#L101-L118

## Workaround

`DecisionCaptureEngine` reads beyond the marker again while the store shows no event, after each of the waits in
`conflictReadDelays`: 10 ms, doubling up to 640 ms, about 1.3 s in all. The waits hold no thread. The original failure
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

If Axoniq states that the ordering is by design, the record becomes `wont-fix` and the marker stays.

## How to verify removal

On the new image, change the default of `conflictReadDelays` to an empty list, which makes one read as before the
workaround, bump `image-axonserver` in `gradle/libs.versions.toml` and run the command of the reproduction ten times.
Every run must pass; before the workaround three or four of five failed. Then delete the re-read, the parameter, the
three late-visibility tests of `DecisionCaptureEngineTest` and the marker.

## Upstream issue draft

Target: the Axoniq forum, category Axon Server, because Axon Server has no public issue tracker, or Axoniq support. A
forum post follows the posting rule of ADR-0013 ("Publication (UPS-03)").

Status: not published and withheld. The author's condition (2026-11-28) is a minimal reproduction outside this
repository, because the server-side cause is inferred from timing, and the first attempt did not reproduce the miss
(see Minimal reproduction). The steps below describe the setup in which the misses were observed. Once a reproduction
exists, it replaces the placeholder, the steps are checked against it, and the text then waits for the author's
approval (UPS-03).

### Axon Server 2026.1.8: a read right after a DCB append rejection can miss the event that caused it

#### Environment and versions

- Product and version: Axon Server 2026.1.8, image `docker.axoniq.io/axoniq/axonserver:2026.1.8-nonroot`, DCB `default`
  context, development mode
- Related products and versions: Axon Framework 5.4.2, Axon Server connector of Axoniq Framework 5.4.2
- JDK, operating system and build tool: Temurin 25, macOS with colima, Gradle 9.9.2

#### Steps to reproduce

1. Let twelve units of work source the same tag criteria on a fresh DCB context, so that each gets the same consistency
   marker, and then append one event each with those tags and that marker.
2. In the commit-failure callback of each rejected append, source the criteria of its append condition from its
   consistency marker, as `ConflictDiagnosingEventStorageEngine` does.
3. Check whether each read returns the event of the append that won.

#### Expected behavior

The read returns the event that caused the rejection, or the documentation says that it may not and how a client can
find that event.

#### Actual behavior

In 18 of 88 such reads the result was empty: the stream held only the terminal entry, with a consistency marker equal
to the position the read started from. Each of these reads started within 2.3 ms after the rejection reached the
client and ended before the winning append was acknowledged. The same read 10 ms later returned the event every time,
and every read that ended after the acknowledgement returned it.

#### Minimal reproduction

_Placeholder: a reproduction without any project code, to be added before publication._

#### Analysis

No source is available. The timing suggests that the condition check of an append sees a concurrent transaction before
that transaction's events are readable, and that the rejection is sent at once. The rejection carries no event or
position
([source](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/event/AxonServerEventStorageEngine.java#L389-L407)),
so a read is the only way to find the conflicting event, and `ConflictDiagnosingEventStorageEngine` reads once
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConflictDiagnosingEventStorageEngine.java#L101-L118)).
The consistency marker of the empty result does not cover the winning event, so consistency holds; only visibility
lags.

#### Proposed fix

Make the events that caused a rejection readable before the rejection is sent, or include the conflicting position in
the rejection, or document that a read after a rejection may lag and for how long. For the time being we re-read with a
growing delay.

_This report was prepared with an AI coding agent; I reviewed and approved the findings and the text before posting._
