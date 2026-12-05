---
id: "UP-0021"
product: "axon"
product-version: "5.4.2"
status: "fixed-upstream"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/pull/5322", "https://github.com/AxonIQ/AxonFramework/pull/5330"]
reported: "2026-11-21"
updated: "2026-12-05"
---

# UP-0021: Stacked message streams lose the callback for an entry that arrives during a nested read, so a retried command can wait for good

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
(`onNext().filter().onComplete()`) as exposed too; no change in this repository covers that chain.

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

Upstream fixed it in pull request #5322, "Call back consumers of stacked message streams for entries that arrive during
a nested read" (opened 2026-11-21, merged into `main` on 2026-11-23, milestone "Release 5.5.0"), and its backport #5330
(merged into `axon-5.4.x` on 2026-11-23, milestone "Release 5.4.3"). `AbstractMessageStream` now also counts a signal
raised on its own fetching thread when that fetch reports "not ready", so the consumer is called back once the fetch
returns. On 2026-12-05 the latest `axon-messaging` on Maven Central is 5.4.2 and the 5.4.3 milestone is open (2 open, 22
closed, no due date). The fix was checked by reading its diff; it was not run here.

[signal-progress]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/AbstractMessageStream.java#L556-L569
[perform-retry]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/retry/RetryingCommandBus.java#L95-L101
[schedule-retry]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L75
[retry-task]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L118-L146

## Workaround

The retry of conflicting commands no longer goes through message streams. `ConflictRetryingCommandBus`, the project's
own decorator, takes the place of Axon's `RetryingCommandBus` with an `AsyncRetryScheduler` and the
`OverloadTranslatingRetryScheduler` that wrapped it. It composes `CompletableFuture`s only: after a failed attempt it
asks the same retry policy (`MaxAttemptsPolicy` over `FilteringRetryPolicy` over `FullJitterRetryPolicy`, built by
`conflictRetryPolicy`) with the same history of earlier failures that the `AsyncRetryScheduler` passes, schedules the
next attempt on the same executor and relays that attempt's future into the one the caller holds. The decoration order,
the executor and its shutdown, and the typed overload are unchanged
([ADR-0024](../adr/0024-bounded-conflict-retry-and-typed-overload.md), amendment of 2026-12-05).

With the spin probe above adapted to the decorator, on the same tree and machine where the old chain still hung 3 times
in 1,945 iterations, the decorator completed 50,000 of 50,000 commands with a 0 to 3 ms spin between `dispatch` and
`get`, 30,000 of 30,000 when the bus completed its futures on a separate thread, and 30,000 of 30,000 with a 0 to 0.3 ms
spin.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`: the class
  `ConflictRetryingCommandBus`, carrying `UPSTREAM: UP-0021`.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`: the
  registration of the decorator, carrying `UPSTREAM: UP-0021`.

The workaround covers the command retry only. Other stacked streams of Axon, such as the sourcing of an entity, keep the
5.4.2 behaviour until the upgrade.

## Removal criteria

Axon Framework 5.4.3, or any later release that contains pull request #5330 or #5322, is the version of the `axon` key
in `gradle/libs.versions.toml`. The upgrade is wanted for its own sake, because it also closes the exposure of the other
stacked streams that the workaround does not cover.

## How to verify removal

1. Run the reproduction above against `axon-messaging` of the new release. It must print `COMPLETED with payload`.
2. Restore the Axon retry chain as it was before the workaround (commit `eff94c5`): `conflictRetryScheduler`, an
   `AsyncRetryScheduler` over `conflictRetryPolicy` wrapped in `OverloadTranslatingRetryScheduler`, registered as
   `RetryingCommandBus(bus, conflictRetryScheduler(executor, retry))` at `CONFLICT_RETRY_DECORATION_ORDER`. Move the
   cause-chain marker of UP-0003 back to the overload translation, delete `ConflictRetryingCommandBus` and both markers
   of this record, set its status to `workaround-removed`, and amend ADR-0024 back.
3. Run `mise x -- ./gradlew :command-service:check --console=plain`. One case of `ConflictRetryTest`, "a conflict that
   the bus throws instead of returning is retried like a returned one", pins a guarantee of the decorator that the 5.4.2
   chain does not give. Run against that chain on 2026-12-05, a conflict thrown by the first dispatch escaped
   `RetryingCommandBus.dispatch`, and a retry whose dispatch threw never completed the command, because the
   `AsyncRetryScheduler` task ended without completing its result. Keep the case only if the new release gives the same
   guarantee, and record the decision in ADR-0024. The other new cases behaved the same on that chain, the two rejected
   retries included.
4. Rebuild the spin probe described under Minimal reproduction against the restored chain, with the extra
   `onErrorContinue` of the overload translation, and run it for at least 20,000 iterations. It must not hang. Step 1
   proves the fix in `AbstractMessageStream`; this step proves it for the retry chain.

## Upstream issue draft

None. Upstream had found and fixed the defect before it showed here, so there is nothing to report, and nothing is
published (author decision of 2026-12-05).
