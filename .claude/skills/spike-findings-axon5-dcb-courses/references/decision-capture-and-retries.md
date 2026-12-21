# Decision-Record Capture and Conflict Retries

## Requirements

- Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024.

## How to Build It

1. **Capture decorator** on `EventStorageEngine`, the seam that ADR-0006 chose (Kotlin delegation keeps it small; full
   code in `.planning/spikes/001-decision-record-capture/src/main/kotlin/spike/capture/`):
   - `source(condition, ctx)`: record `condition.criteria()` and each sourced event (skip entries that carry
     `ConsistencyMarker.RESOURCE_KEY`, they are marker-only).
   - `appendEvents(condition, ctx, events)`: record `condition.criteria()`, `condition.consistencyMarker()` and the
     `TaggedEventMessage`s (type, payload, `tags()`); wrap the returned `AppendTransaction` to record
     `afterCommit(...)`'s new `ConsistencyMarker`.
   - Conflict diagnosis on **both** paths (in-memory rejects in `appendEvents`, Axon Server in `commit()`): unwrap the
     cause chain to `AppendEventsTransactionRejectedException`, then
     `delegate.source(SourcingCondition.conditionFor(marker.position(), criteria), ctx)` → the first non-terminal
     event is the conflicting event. ADR-0006 (bullet The conflicting event) says how often the engine reads it and
     that it re-raises the original failure.
   - Per-`ProcessingContext` accumulator stored under a `ResourceKey`; command from `Message.fromContext(ctx)`;
     finish in `ctx.whenComplete` (committed / nothing appended) and `ctx.onError` (conflict / failure).
2. **Attempt numbering** follows ADR-0006 (bullet Retries).
3. **Retry**: ADR-0024 owns its placement, its policy and the decorator that runs it, and the Removal criteria of
   [UP-0026](../../../../docs/upstream/0026-retry-dispatcher-throw-never-completes.md) say when Axon's own
   chain may replace that decorator. The spike verified the placement with Axon's chain:

   ```kotlin
   registry.registerDecorator(CommandBus::class.java, Int.MIN_VALUE + 10) { _, _, d ->
       RetryingCommandBus(d, AsyncRetryScheduler(
           MaxAttemptsPolicy(
               FilteringRetryPolicy(ExponentialBackOffRetryPolicy(5)) { t ->
                   generateSequence(t) { it.cause }.any { it is AppendEventsTransactionRejectedException }
               }, 10),
           Executors.newScheduledThreadPool(4)))
   }
   ```

4. **Wiring in Spring Boot** follows ADR-0006 (bullet Capture); the same `ConfigurationEnhancer` bean registers the
   retry decorator too.
5. **Permanent test**: ADR-0006 (Confirmation) names the safeguard. The spike ran 12 concurrent subscriptions on a
   3-seat course on an Axon Server Testcontainer: exactly 3 committed, every conflict recorded with its conflicting
   event, 42 attempts, 30 conflicts and a maximum attempt of 4.

## What to Avoid

- **Variant B (public `EventStore`/`EventStoreTransaction` decorator)**: ADR-0006 (Pros and Cons of the Options)
  gives the four workarounds it needs and what it still lacks.
- **`ConflictDiagnosingEventStorageEngine`** (`@Internal`): ADR-0006 (bullet The conflicting event) says why it is
  not used.
- **Axon's default retry placement** (`RetryingCommandBus.DECORATION_ORDER = MIN+1000`, dispatch side): ADR-0024
  (Pros and Cons of the Options) gives the reason against it (UP-0003).
- **A plain retry policy**: `AppendEventsTransactionRejectedException extends AxonNonTransientException`, so conflicts
  are never retried without a `FilteringRetryPolicy`.
- **Creation commands that source nothing** append with `AppendCondition.none()` (`AnyEvent`, `INFINITY`); ADR-0026
  (bullet Creation slices) says what a creation slice sources instead.
- **Concurrency tests that dispatch from one thread**: in-memory runs synchronously → 0 conflicts. Use a pool.

## Constraints

- `@Internal` types needed: `EventStorageEngine` and its nested `AppendTransaction` only. Everything else used is
  public (`AppendCondition`, `ConsistencyMarker`, `SourcingCondition`, `TaggedEventMessage`,
  `AppendEventsTransactionRejectedException`, `ProcessingContext`, `ComponentRegistry.registerDecorator`,
  `ConfigurationEnhancer`, `RetryingCommandBus`, `RetryScheduler`/`RetryPolicy` family).
- Decorator order: lower value = applied to the delegate (inner). `DistributedCommandBus` `MIN+50`,
  `InterceptingCommandBus` `MIN+100`, default `RetryingCommandBus` `MIN+1000`.
- `APPEND_EVENTS` phase is 29000, between `PREPARE_COMMIT` (20000) and `COMMIT` (30000).
- Upstream-record candidates: public extension point for decision capture; `ConflictDiagnosingEventStorageEngine`
  missing `CompletionException` unwrap; dispatch-side retry cannot classify remote DCB conflicts.

## Origin

Synthesized from spikes: 001
Source files available in: .planning/spikes/001-decision-record-capture/
