---
id: "UP-0021"
product: "axon"
product-version: "5.4.2"
status: "fixed-upstream"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/pull/5322", "https://github.com/AxonIQ/AxonFramework/pull/5330"]
reported: "2026-11-21"
updated: "2026-12-17"
---

# UP-0021: Stacked message streams lose the callback for an entry that arrives during a nested read, so a command can wait for good

## Symptom

On 2026-12-05 the unit test `ConflictRetryTest`, case "a command that conflicts twice and then succeeds returns the
success after three dispatches", timed out in CI on pull request #72, a documentation-only change (run 47506924253). The
future that Axon's `RetryingCommandBus` returned for the command never completed, so `get` threw a `TimeoutException`
after 30 seconds, although every retry delay was 1 ms. The test had passed in earlier runs, in CI and locally.

The command had been dispatched three times and the third dispatch had succeeded, but the result never reached the
caller. A dump of the stream chain at the hang showed it buffered as the pending entry of the stream of the second
retry, every stream above it reporting "not ready", and no callback pending anywhere. The exposure is not limited to the
test: Axon's own `RetryingCommandBus` with an `AsyncRetryScheduler` and the project's policy hangs the same way, without
any stream of the project's own on top, so a production command whose retry completes at the wrong moment leaves its
caller waiting for good. The upstream pull request names the chain that sources an entity
(`onNext().filter().onComplete()`) as exposed too.

That chain failed the same day, after the retry workaround below was on `main`. `SubscribeRaceIntegrationTest`, case
"one student races for four courses and exactly three are subscribed without an error", timed out in CI on pull request
#72 (run 47521071944): one of four concurrent `SubscribeStudent` commands never completed, and the test's wait for it
threw a `TimeoutException` after 60 seconds. Axon's unit-of-work janitor logged "UnitOfWork of CommandBus is taking a
long time to process" every second from the tenth on, for a unit of work bound to the retry thread `conflict-retry-1`,
which sat idle in `ScheduledThreadPoolExecutor.take`. The command's unit of work, below the retry decorator, was stuck
in Axon's own event-store read: the read of the idempotency check
([ADR-0021](../adr/0021-idempotency-keys-inside-the-decision.md)) or the sourcing of the state that the decision reads.
Every command runs both reads, in a first attempt as well as in a retry, so any command could wait until Axon's
unit-of-work timeout fails it after 60 seconds.

Observed with Axon Framework 5.4.2 on JDK 25. Axon Framework 5.4.1 is not affected.

## Minimal reproduction

The program below needs only `axon-messaging`, `axon-common` and `axon-conversion` 5.4.2 with `slf4j-api`, `jspecify`
and `reactor-core` on the classpath. Its single-entry stream lets a producer thread publish and signal while the
consumer's first read is fetching, right after that fetch found nothing:

```java
public class Repro {

    static final class ProducerStream implements MessageStream<Message> {
        private volatile Entry<Message> entry;
        private volatile boolean consumed;
        private volatile Runnable callback = () -> {};
        volatile Runnable afterEmptyRead;

        void publish(Entry<Message> published) { entry = published; callback.run(); }

        @Override public Optional<Entry<Message>> next() {
            Entry<Message> current = entry;
            if (current != null) { entry = null; consumed = true; return Optional.of(current); }
            Runnable hook = afterEmptyRead;
            if (hook != null) { afterEmptyRead = null; hook.run(); }
            return Optional.empty();
        }

        @Override public Optional<Entry<Message>> peek() { return Optional.ofNullable(entry); }
        @Override public void setCallback(Runnable callback) {
            this.callback = callback;
            if (entry != null) { callback.run(); }
        }
        @Override public Optional<Throwable> error() { return Optional.empty(); }
        @Override public boolean isCompleted() { return consumed; }
        @Override public boolean hasNextAvailable() { return entry != null; }
        @Override public void close() {}
    }

    public static void main(String[] args) throws Exception {
        Message message = new GenericMessage(new MessageType("repro"), "payload");
        ProducerStream producer = new ProducerStream();
        // Two AbstractMessageStream levels between the producer and the consumer.
        MessageStream.Single<Message> stream = producer.onErrorContinue(MessageStream::failed).first();
        producer.afterEmptyRead = () -> {
            Thread thread = new Thread(() -> producer.publish(new SimpleEntry<>(message)), "producer");
            thread.start();
            // Until the producer has signaled, or waits for this read to end (5.4.1 holds the lock while fetching).
            while (thread.getState() != Thread.State.TERMINATED && thread.getState() != Thread.State.BLOCKED) {
                Thread.onSpinWait();
            }
        };
        CompletableFuture<MessageStream.Entry<Message>> result = stream.asCompletableFuture();
        try {
            System.out.println("COMPLETED with " + result.get(2, TimeUnit.SECONDS).message().payload());
        } catch (TimeoutException e) {
            System.out.println("HANG: " + stream + ", entry available = " + stream.hasNextAvailable());
        }
    }
}
```

With 5.4.2 it prints `HANG: TruncateFirst[NOT_READY]{OnErrorContinue[NOT_READY]{ProducerStream}}, entry available =
true` on every run, and with 5.4.1 it prints `COMPLETED with payload`.

In the retry the window is narrow. A probe that replays `RetryingCommandBus.performRetry` with the script of the test,
on a fresh single-thread executor per iteration, and spins the dispatching thread for a random 0 to 3 ms between
`first()` and `asCompletableFuture()` hung 3 times in 4,538 iterations with the retry chain of this repository before
the workaround. With Axon's plain `AsyncRetryScheduler`, which lacks the extra `onErrorContinue` of that chain, it hung
once in 20,000 iterations in one run and not at all in another. Without the spin, the scenario of the test hung once in
160,000 runs.

The event-store read hangs the same way. The second program needs the same classpath. Its source buffers what a producer
thread delivers and calls its consumer back after every message and after the end, as the Axon Server connector's
`SourcingEventMessageStream` does, and it is read through the chain that Axon builds for a sourcing read, two `onNext`
stages, then `filter` and `onComplete`, consumed by `reduce`. The producer delivers an event, the consistency marker and
the end while the consumer's first read is fetching:

```java
public class SourcingRepro {

    static final Object END = new Object();

    // Buffers what the producer delivers and calls back after every message and after the end, like the connector.
    static final class BufferedSource implements MessageStream<Message> {
        final ConcurrentLinkedQueue<Object> buffer = new ConcurrentLinkedQueue<>();
        private volatile Runnable callback = () -> {};
        volatile Runnable afterEmptyRead;

        void deliver(Object item) { buffer.add(item); callback.run(); }

        @SuppressWarnings("unchecked")
        @Override public Optional<Entry<Message>> next() {
            Object head = buffer.peek();
            if (head != null && head != END) { buffer.poll(); return Optional.of((Entry<Message>) head); }
            Runnable hook = afterEmptyRead;
            if (head == null && hook != null) { afterEmptyRead = null; hook.run(); }
            return Optional.empty();
        }

        @SuppressWarnings("unchecked")
        @Override public Optional<Entry<Message>> peek() {
            Object head = buffer.peek();
            return head == null || head == END ? Optional.empty() : Optional.of((Entry<Message>) head);
        }

        @Override public void setCallback(Runnable callback) {
            this.callback = callback;
            if (!buffer.isEmpty()) { callback.run(); }
        }

        @Override public Optional<Throwable> error() { return Optional.empty(); }
        @Override public boolean isCompleted() { return buffer.peek() == END; }
        @Override public boolean hasNextAvailable() { return peek().isPresent(); }
        @Override public void close() {}
    }

    public static void main(String[] args) throws Exception {
        BufferedSource source = new BufferedSource();
        // The shape of Axon's event-store read: two onNext, then filter and onComplete, consumed by reduce.
        MessageStream<Message> chain = source.onNext(e -> {}).onNext(e -> {}).filter(e -> true).onComplete(() -> {});
        source.afterEmptyRead = () -> {
            Thread thread = new Thread(() -> {
                source.deliver(new SimpleEntry<>(new GenericMessage(new MessageType("event"), "e")));
                source.deliver(new SimpleEntry<>(new GenericMessage(new MessageType("marker"), "m")));
                source.deliver(END);
            }, "producer");
            thread.start();
            // Until the producer has delivered everything, or waits for this read to end (5.4.1 holds the lock).
            while (thread.getState() != Thread.State.TERMINATED && thread.getState() != Thread.State.BLOCKED) {
                Thread.onSpinWait();
            }
        };
        CompletableFuture<Integer> count = chain.reduce(0, (n, e) -> n + 1);
        try {
            System.out.println("COMPLETED with " + count.get(2, TimeUnit.SECONDS) + " entries");
        } catch (TimeoutException e) {
            System.out.println("HANG: " + chain + ", buffered = " + source.buffer.size());
        }
        System.exit(0);
    }
}
```

With 5.4.2 it prints `HANG: CompletionCallback[NOT_READY]{Filtering[NOT_READY]{...OnNextMessageStream@...}}, buffered =
3` on every run, and with 5.4.1 it prints `COMPLETED with 2 entries`.

In the service a probe ran the race of the test in a loop, one student and four `SubscribeStudent` commands per
iteration, with the production configuration against a real Axon Server. It wrapped every stream that the event storage
engine returns in a stream that passes everything through, except that the reading thread spins for a random 0 to 3 ms
in the first calls of `isCompleted()` that find the read unfinished, which happens inside the nested read. On a hang it
dumped the state of every stream chain. With 5.4.2 it hung 3 times in the first 4 iterations: idempotency reads started
on `conflict-retry` threads (retries) and on a `CommandProcessor` thread (a first attempt), and sourcing reads started
on `grpc-default-executor` threads. Each stuck chain had the whole response buffered in the source, the marker and the
end, both stacked streams reported "not ready", no callback was pending and the reducer's future was incomplete. Axon's
janitor reported the idle bound threads as in CI. With 5.4.1 the same probe completed 300 of 300 iterations, and 6,000
of 6,000 on the commit that pins 5.4.1; with only the version of that commit set back to 5.4.2, it hung in each of its
first 3 iterations. Without the spin, 2,000 iterations on 5.4.2 did not hang, so on an idle machine the window is far
narrower than one race in 2,000.

## Root cause

Axon Framework 5.4.2 runs `AbstractMessageStream.fetchNext` without holding the stream's lock: pull request #5231 ("Run
`AbstractMessageStream.fetchNext` without holding the stream lock") on `main`, backported to 5.4.2 as #5236. In 5.4.1 a
`signalProgress()` from another thread waited for the lock until the fetch had ended and then found the consumer
waiting. In 5.4.2 such a signal sets `recheckAfterFetch`, so the stream calls the consumer back after the fetch, but a
signal raised on the stream's own fetching thread is ignored, on the assumption that the fetch already reflects it
([lines 556 to 569][signal-progress]).

Two stacked streams break that assumption. Thread T reads an outer stream P, whose fetch reads an inner stream S. Thread
X signals S while T is fetching S, so S records `recheckAfterFetch`. S's fetch returns "not ready", and S then calls
back its consumer on T, still inside `S.next()`. That consumer is P's `signalProgress()`, which P receives on its own
fetching thread and drops. P then returns "not ready" from a fetch that read S before the entry arrived, and nothing
signals again.

`RetryingCommandBus.performRetry` reads `scheduleRetry(...).first().asCompletableFuture()` ([lines 95 to
101][perform-retry]). The `AsyncRetryScheduler` returns a `DelayedMessageStream` over the result of a retry task ([line
75][schedule-retry]), and each task completes that result on the executor thread with
`dispatcher.get().onNext(...).onErrorContinue(...)`, whose continuation schedules the next task ([lines 118 to
146][retry-task]). When the second retry completes on the executor while the dispatching thread is still in its first
read of that chain, the dispatching thread drops the callback, and the reducer behind `first().asCompletableFuture()` is
never called back. A loaded runner that preempts the dispatching thread for a millisecond or two, with the 1 ms delays
of the test, opens the window. The full jitter of production draws each delay from `[0, ceiling]` milliseconds, so short
delays occur there as well.

The event-store read is the same pattern in Axon's own code. `DefaultEventStoreTransaction.source` reads the stream of
the event storage engine through `onNext`, `filter` and `onComplete` ([lines 120 to 128][transaction-source]), the
project's `DecisionCaptureEngine` adds an `onNext` below them, and the caller reduces the result: the
`IdempotencyInterceptor` for the idempotency check, Axon's entity lifecycle for the state of a decision. The `onNext`
stages pass the callback through, so `FilteringMessageStream` and `CompletionCallbackMessageStream` are the two stacked
`AbstractMessageStream`s. The connector's gRPC thread buffers Axon Server's response and calls back after every message
and after the end. When the whole response lands while the consumer thread is inside the fetch of `Filtering`, nested in
the fetch of `CompletionCallback`, `Filtering` calls `CompletionCallback` back on the consumer thread,
`CompletionCallback` drops the signal, and the reducer is never called back. The conflict diagnosis of
`DecisionCaptureEngine`, which reads with `filter().first()`, has the same exposure in a later phase of the unit of
work.

Upstream fixed it in pull request #5322, "Call back consumers of stacked message streams for entries that arrive during
a nested read" (opened 2026-11-21, merged into `main` on 2026-11-23, milestone "Release 5.5.0"), and its backport #5330
(merged into `axon-5.4.x` on 2026-11-23, milestone "Release 5.4.3"). `AbstractMessageStream` now also counts a signal
raised on its own fetching thread when that fetch reports "not ready", so the consumer is called back once the fetch
returns. On 2026-12-05 the latest `axon-messaging` on Maven Central is 5.4.2 and the 5.4.3 milestone is open (2 open, 22
closed, no due date). The fix was checked by reading its diff; it was not run here.

Released on 2026-12-08: the GitHub release "Axon Framework v5.4.3" (tag `axon-5.4.3`, marked Latest) was published at
13:55:54Z. Its notes list the backport #5330, while #5322 went to `main` for 5.5.0. The milestone "Release 5.4.3" closed
at 13:53:28Z with every item closed (25 of 25). The tag contains the merge commit `1ae0e4dc9d` of #5330 (the compare
from that commit to the tag reports it behind by 0) and every change of 5.4.2 (the compare from `axon-5.4.2` reports
the tag ahead by 61 commits and behind by 0). Maven Central lists 5.4.3 as the release of `axon-framework-bom`
(`<lastUpdated>20261208134824</lastUpdated>`), `axon-messaging` (`20261208134830`) and `axoniq-framework-bom`
(`20261208151330`).

Run on 2026-12-17 (quick task 261217-e8o): the fix works on the release, and it does so in the event-store read as well
as in the retry. Both reproductions above ran as a standalone Gradle build over `axon-messaging` from Maven Central,
five times each. On 5.4.3 every run printed `COMPLETED with payload` or `COMPLETED with 2 entries`. On 5.4.2, the
control, every run printed a `HANG` line. The probe of the event-store read, rebuilt for this check (see Workaround),
completed 6,000 of 6,000 iterations on 5.4.3 and hung in its first iteration on 5.4.2.

[signal-progress]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/AbstractMessageStream.java#L556-L569
[perform-retry]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/retry/RetryingCommandBus.java#L95-L101
[schedule-retry]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L75
[retry-task]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L118-L146
[transaction-source]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/DefaultEventStoreTransaction.java#L120-L128

## Workaround

One workaround stands: a retry decorator of the project's own. A second one, Axon held at 5.4.1, was set on 2026-12-05
and lifted on 2026-12-17.

**The retry decorator.** The retry of conflicting commands no longer goes through message streams.
`ConflictRetryingCommandBus`, the project's own decorator, takes the place of Axon's `RetryingCommandBus` with an
`AsyncRetryScheduler` and the `OverloadTranslatingRetryScheduler` that wrapped it. It composes `CompletableFuture`s
only: after a failed attempt it asks the same retry policy (`MaxAttemptsPolicy` over `FilteringRetryPolicy` over
`FullJitterRetryPolicy`, built by `conflictRetryPolicy`) with the same history of earlier failures that the
`AsyncRetryScheduler` passes, schedules the next attempt on the same executor and relays that attempt's future into the
one the caller holds. The decoration order, the executor and its shutdown, and the typed overload are unchanged
([ADR-0024](../adr/0024-bounded-conflict-retry-and-typed-overload.md), amendment of 2026-12-05).

With the spin probe of the retry above adapted to the decorator, on the same tree and machine where the old chain still
hung 3 times in 1,945 iterations, the decorator completed 50,000 of 50,000 commands with a 0 to 3 ms spin between
`dispatch` and `get`, 30,000 of 30,000 when the bus completed its futures on a separate thread, and 30,000 of 30,000
with a 0 to 0.3 ms spin.

**Axon held at 5.4.1 (set on 2026-12-05, lifted on 2026-12-17).** The decorator covers the command retry only, and the event-store
read hung after it was in place. The `axon` key of `gradle/libs.versions.toml`, which sets the Axon Framework BOM and
the Axoniq Framework BOM, therefore stayed at 5.4.1, which predates the defect, until 5.4.3, and a Renovate package rule
kept 5.4.2 from being proposed again ([ADR-0027](../adr/0027-axon-held-at-5-4-1-until-5-4-3.md), deprecated on
2026-12-17). On 5.4.1 one line of `EventNamesTest` changed, because `QualifiedName.namespace()` is nullable there; the
new line holds on both versions. With the pin, the probe of the event-store read described under Minimal reproduction
completed 6,000 of 6,000 iterations.

Quick task 261217-e8o lifted the pin. It moved the key to 5.4.3 and deleted the catalog comment and the Renovate rule
with their markers. The probe of the event-store read, rebuilt from the description above on the production wiring and
a real Axon Server (the same race of one student and four concurrent `SubscribeStudent` commands, a 0 to 3 ms spin in
`isCompleted()` of every stream the storage engine returns, an 8 s timeout), completed 6,000 of 6,000 iterations on
5.4.3 in 582 s without a hang, and its log named `axon-messaging-5.4.3.jar`. With the key forced to 5.4.2 for the
control, it hung in the first iteration, in each of two runs. The first version of the probe
wrapped no stream, because it overrode only the one-argument `source` of the storage engine and Axon's entity sourcing
calls the two-argument one: on 5.4.2 it completed 300 of 300 iterations. A control that does not hang means a broken
probe, so the probe was fixed and the control repeated, never the threshold.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`: the class
  `ConflictRetryingCommandBus`, carrying `UPSTREAM: UP-0021`.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`: the
  registration of the decorator, carrying `UPSTREAM: UP-0021`.

## Removal criteria

Axon Framework 5.4.3, or any later release that contains pull request #5330 or #5322, is the version of the `axon` key
in `gradle/libs.versions.toml`. The pin then goes, and the retry decorator goes once the release also meets the removal
criteria of [UP-0026](0026-retry-dispatcher-throw-never-completes.md) (step 3). The upgrade is wanted for its own sake,
because it brings back the fixes of 5.4.2 that the pin gives up, which the read side of Phase 4 may need.

State on 2026-12-09: the criterion can now be met, because 5.4.3 is on Maven Central (see Root cause). The Renovate
package rule of ADR-0027 (`allowedVersions` that excludes only 5.4.2) lets 5.4.3 through: the string `5.4.3` does not
match the pattern inside the negation. The group "axon" puts both BOM updates into one pull request. The Dependency
Dashboard issue of this repository listed the update "update axon to v5.4.3" on branch `renovate/axon` under "Pending
Status Checks" on 2026-12-09. The top-level seven-day `minimumReleaseAge` holds the branch back
(`internalChecksFilter` is `strict`, and no rule for the Maven packages overrides it). Renovate's maven data source
takes the release timestamp from the Last-Modified header, which Maven Central reports as 13:35:47 GMT (Axon Framework
BOM) and 15:10:27 GMT (Axoniq Framework BOM) on 2026-12-08. The seven days therefore end on 2026-12-15 at about those
times, and Renovate proposes the update on its first run after that. No automerge rule matches these packages, so the
pull request is merged by hand and rebased only when it conflicts. Its body carries the note of the rule that points to
these steps and to ADR-0027. The bump is not made now, and the cooldown is not waived: ticking the checkbox of the
Dependency Dashboard would force the branch inside the cooldown, which only the author can approve.

State on 2026-12-17: quick task 261217-e8o moved the key to 5.4.3 and replaced Renovate pull request #186, which would
only have moved the key. Steps 1 and 2 of How to verify removal ran, and so did the probe of the event-store read of
step 6 (results under Root cause and Workaround). The bump also brings back the 5.4.2 fixes that ADR-0027 lists as
needed by the read side of Phase 4. Steps 3 to 5 and the status change of step 6 wait for a release that meets the
Removal criteria of [UP-0026](0026-retry-dispatcher-throw-never-completes.md). 5.4.3 does not contain #5380, its fix,
which is merged into `main` only, in the milestone "Release 5.5.0" (due 2027-01-14, with 61 open items of 192 on
2026-12-17). The check of 2026-12-17 found `AsyncRetryScheduler.java` unchanged at the tag `axon-5.4.3`, its last commit
still `fe22bc9995`. The decorator therefore stays with the markers of both records, and this record stays
`fixed-upstream` until that release.

## How to verify removal

1. Run both reproductions above against `axon-messaging` of the new release. The first must print
   `COMPLETED with payload`, the second `COMPLETED with 2 entries`.
2. Move the `axon` key to the new release, delete the comment with the marker above it and the Renovate package rule
   with its marker, and set ADR-0027 to `deprecated` with an update note.
3. Restore the Axon retry chain as it was before the workaround (commit `eff94c5`): `conflictRetryScheduler`, an
   `AsyncRetryScheduler` over `conflictRetryPolicy` wrapped in `OverloadTranslatingRetryScheduler`, registered as
   `RetryingCommandBus(bus, conflictRetryScheduler(executor, retry))` at `CONFLICT_RETRY_DECORATION_ORDER`. Move the
   cause-chain marker of UP-0003 back to the overload translation, delete `ConflictRetryingCommandBus` and the two
   markers of the decorator, and amend ADR-0024 back. The decorator also carries the marker of
   [UP-0026](0026-retry-dispatcher-throw-never-completes.md), and the restored chain hangs on a retried dispatch that
   throws until a release fixes that record. Delete the decorator only when the new release also meets the Removal
   criteria of UP-0026. Until then the decorator stays with the markers of both records, and this record stays
   `fixed-upstream`.
4. Run `mise x -- ./gradlew :command-service:check --console=plain`. One case of `ConflictRetryTest`, "a conflict that
   the bus throws instead of returning is retried like a returned one", pins a guarantee of the decorator that the 5.4.2
   chain does not give. Run against that chain on 2026-12-05, a conflict thrown by the first dispatch escaped
   `RetryingCommandBus.dispatch`, and a retry whose dispatch threw never completed the command, because the
   `AsyncRetryScheduler` task ended without completing its result. Keep the case only if the new release gives the same
   guarantee, and record the decision in ADR-0024. The other new cases behaved the same on that chain, the two rejected
   retries included.
5. Rebuild the spin probe of the retry described under Minimal reproduction against the restored chain, with the extra
   `onErrorContinue` of the overload translation, and run it for at least 20,000 iterations. It must not hang. Step 1
   proves the fix in `AbstractMessageStream`; this step proves it for the retry chain.
6. Rebuild the probe of the event-store read described under Minimal reproduction and run it on the new release for at
   least 6,000 iterations. It must not hang. Then set the status of this record to `workaround-removed`.

## Prior reports

No search for an existing report was recorded at the time. The record reports through two existing pull requests
instead of opening a new report: [AxonIQ/AxonFramework#5322](https://github.com/AxonIQ/AxonFramework/pull/5322)
(opened on 2026-11-21 and merged into `main` on 2026-11-23) and its backport
[AxonIQ/AxonFramework#5330](https://github.com/AxonIQ/AxonFramework/pull/5330) (merged into `axon-5.4.x` on
2026-11-23). Upstream had fixed the defect before it showed here, so nothing was published (author decision of
2026-12-05). Where and with which queries the two pull requests were found, and on which day, are not recorded.

## Upstream issue draft

None. Upstream had found and fixed the defect before it showed here, so there is nothing to report, and nothing is
published (author decision of 2026-12-05).
