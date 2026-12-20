<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: codebase-design
- Model and effort: sonnet, high
- Cap: USD 3
- Real cost: USD 0.1820
- Turns: 7
- Duration: 48 s
- Tokens: input 6, cache creation 28969, cache read 19761, output 6409
- Stop: success, error flag False

---

# Structure review of the command service

I read the five files and nothing else. I haven't seen `DecisionRecord`, `DecisionRecorder`, `RecordedEvent`, `DecisionReferenceProvider` or `ConflictRetryProperties`, so I assume they sit in their own files.

## 1. `capture/DecisionCaptureEngine.kt`: four modules in a file named for one

The file holds `DecisionCaptureEngine`, `DecisionDraft`, `AttemptCounter` and the helpers `describe`, `payloadText` and `causeChain`.

- **`AttemptCounter`** is the worst case. It is a public class with its own state, locking and eviction policy. It is shared by the engine, `DecisionReferenceProvider` and the enhancer, yet a reader looking for it won't open a file called `DecisionCaptureEngine`. It changes when the numbering or eviction rule changes, not when the decorator does. Its own KDoc says two parties with different jobs share it.
- **`DecisionDraft`** assembles a record and has its own lifecycle (once-only `finish`, outcome classification, error logging). It changes when the record's content changes.
- **Fix:** move `AttemptCounter` to `AttemptCounter.kt` and `DecisionDraft` to `DecisionDraft.kt`. Both `describe` overloads and `payloadText` then need a shared home. Make them `internal` in `RecordedEvents.kt`, or turn them into `RecordedEvent.Companion.of(...)`.
- **Smaller fix:** `diagnose` and `firstEventOf` are a separate concern, which is reading the conflicting event with back-off. Extract them into a small `ConflictingEventReader` taking the delegate and the delays.

## 2. `CommandServiceConfigurationEnhancer.kt`: other packages' components in the root package

- **`ConflictRetryExecutor`** is a thread pool with a shutdown policy that exists only for the retry bus. It belongs in `retry/`.
- **`RecorderGuard`** exists only to fail fast when `DecisionRecorder` is missing. It belongs in `capture/`.
- **The enhancer itself** wires four unrelated features: converter and tag resolver, idempotency, capture and retry. Each has its own reason to change, and the KDoc needs eight bullets to describe it.
- **Fix:** move the two classes to their packages. Then split `enhance` into one `registerCapture(registry)`, `registerRetry(registry)` and so on per package, or one enhancer per package called from the root. The first is the smaller change.

## 3. `capture/DecisionRecordPublisher.kt`: queue, mapping and Axon wiring in one place

- **`DecisionRecord.toEvent()` and `RecordedEvent.toAppendedEvent()`** map to the `contracts` event. They change when the diagnostic event changes, while the queue and worker change when delivery policy changes. Move both to `DecisionRecordedMapping.kt`. The publisher then no longer imports four contract types.
- **`forConfiguration(Configuration)`** puts Axon wiring inside a class that is otherwise plain concurrency code. The constructor already takes lambdas, so move this factory to the enhancer or the capture wiring.
- **A hidden contract between two files:** `toEvent` derives `failureType` with `reason.substringBefore(':')`. That parses a string which `DecisionDraft.outcomeOf` builds as `"${simpleName}: ${message}"`. Change either file and the other breaks silently, and a message-less exception gives a wrong type. `Outcome.Failed` should carry `type` and `message` as separate fields, built in `outcomeOf` and read directly in the mapping.

## 4. The "is this a DCB conflict" rule exists three times

- `DecisionCaptureEngine.diagnose` uses `causeChain().none { it is AppendEventsTransactionRejectedException }`.
- `DecisionDraft.outcomeOf` uses `causeChain().filterIsInstance<…>().firstOrNull()`.
- `ConflictRetry.isConflict` uses `generateSequence(failure) { it.cause }.any { … }`.

`causeChain()` is also written out again in `causeClasses`. Capture and retry must agree on what counts as a conflict, because the capture's `retryExpected` depends on the retry's behaviour. Today the two can drift apart.

- **Fix:** put one `internal fun Throwable.causeChain()` and one `Throwable.dcbConflict(): AppendEventsTransactionRejectedException?` in a shared file in `io.github.aanbrn.courses.command`. Use them in all three places.

## 5. `idempotency/CommandOutcomes.kt`: the command list sits in the reflection file

- **`STATE_CHANGING_COMMANDS`** is a public registry that must be edited for every new command. `CommandOutcomes` is reflection over result shapes and never reads it.
- The KDoc says the list is "looked up here by the name of its message type", but no lookup exists in this file. Either the doc is stale or the lookup lives elsewhere, so the list is misplaced.
- Today, adding a command and changing the reflection rules both edit this one file.
- **Fix:** move the list and its doc to `StateChangingCommands.kt`, or into the file of the interceptor that does the lookup.

## 6. `retry/ConflictRetry.kt`: the name matches no declaration

The file holds `ConflictRetryingCommandBus`, `conflictRetryPolicy`, `CONFLICT_RETRY_DECORATION_ORDER` and three helpers. None is called `ConflictRetry`, so finding the bus by name fails.

- **Fix:** rename the file to `ConflictRetryingCommandBus.kt` and move `conflictRetryPolicy` to `ConflictRetryPolicy.kt` next to `FullJitterRetryPolicy` and `ConflictRetryProperties`. The policy has a separate reason to change (back-off tuning) and no dependency on the bus.
- **Separate point:** `CONFLICT_RETRY_DECORATION_ORDER` is only meaningful together with the registration in the enhancer. It can stay in `retry/` if you accept that the retry package owns its position, but its KDoc should point at the enhancer as the single place that uses it.

## Cross-package coupling

`AttemptCounter` in `capture` is correct only because `retry` re-dispatches the same command message, as the engine's KDoc says. Attempt numbering is therefore a retry concern housed in capture. I'd leave it until finding 1 is done, then decide whether the retry bus should supply the attempt number instead.
