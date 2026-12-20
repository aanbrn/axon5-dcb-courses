<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: baseline
- Model and effort: sonnet, high
- Cap: USD 3
- Real cost: USD 0.1573
- Turns: 7
- Duration: 36 s
- Tokens: input 6, cache creation 26823, cache read 15488, output 4849
- Stop: success, error flag False

---

I found seven structural issues, listed with the most important first. I read the five files and nothing else. Types that live in other files (`DecisionRecord`, `DecisionRecorder`, `DecisionReferenceProvider`, `ConflictRetryProperties`) were not checked.

1. **`capture/DecisionCaptureEngine.kt` holds four reasons to change under one name.**
   - **Declarations:** `DecisionCaptureEngine` (Axon decorator), `DecisionDraft` (record assembly and recorder call), `AttemptCounter` (attempt-numbering component), and the private top-level helpers `describe`, `payloadText` and `causeChain`.
   - **Problem:** The file name promises the engine. `AttemptCounter` is public and shared with `DecisionReferenceProvider`, so it is not an internal detail of the engine. Its own KDoc says it is "one component shared by two parties". A change to its eviction policy, to how the record is built, or to the Axon `EventStorageEngine` contract all land in this one file.
   - **Fix:** Move `AttemptCounter` to `AttemptCounter.kt` and `DecisionDraft` to `DecisionDraft.kt`, both in the same package. `DecisionDraft` is already `internal`. Make `describe` and `payloadText` `internal` in a small `RecordedEventDescriptions.kt`, because the engine and the draft both use them.

2. **`CommandServiceConfigurationEnhancer.kt` hosts the lifecycle classes of two features.**
   - **Declarations:** `RecorderGuard` and `ConflictRetryExecutor`.
   - **Problem:** `ConflictRetryExecutor` is a thread pool with its own shutdown logic and constants, and belongs to the retry feature. `RecorderGuard` belongs to capture. Both sit in the root package next to the wiring. Retry-pool tuning and the capture start check therefore change the root wiring file.
   - **Fix:** Move `ConflictRetryExecutor` to `retry/ConflictRetryExecutor.kt` and `RecorderGuard` to `capture/RecorderGuard.kt`. Both are `internal`, so the enhancer can still use them.

3. **`CommandServiceConfigurationEnhancer` wires five unrelated concerns in one `enhance` method.**
   - **Concerns:** converter, tag resolver, idempotency, capture and retry.
   - **Problem:** A change to any one of them edits this class, so it has five reasons to change. Placement is also inconsistent. `CAPTURE_DECORATION_ORDER` is a private constant here, while the retry order `CONFLICT_RETRY_DECORATION_ORDER` lives in the retry file (see finding 5).
   - **Fix:** Split `enhance` into one internal `ComponentRegistry` extension per feature, such as `registerCapture()` and `registerRetry()`, each in its feature package. `enhance` then only calls them. Keep the single public enhancer, since the KDoc requires explicit registration.

4. **`capture/DecisionRecordPublisher.kt` also holds the mapping to the contract event.**
   - **Declarations:** `DecisionRecord.toEvent()` and `RecordedEvent.toAppendedEvent()`.
   - **Problem:** The publisher's reason to change is queueing, batching and shutdown. The mapping changes whenever the `contracts.events.diagnostics` schema changes. Those are different triggers. In addition, `forConfiguration` ties the publisher to Axon's `Configuration`, which is wiring.
   - **Fix:** Move the two mapping functions to `DecisionRecordedMapping.kt` as `internal`. Move the `forConfiguration` body into the capture registration from finding 3, so the publisher no longer imports `Configuration`.

5. **`retry/ConflictRetry.kt` has a vague name and mixes three roles.**
   - **Declarations:** `CONFLICT_RETRY_DECORATION_ORDER`, `conflictRetryPolicy`, `ConflictRetryingCommandBus`, and the helpers `relay`, `causeClasses` and `isConflict`.
   - **Problem:** The name says nothing about a command bus, while the file's main class is `ConflictRetryingCommandBus`. The decoration-order constant is a registration detail, and only the enhancer uses it. The policy factory has its own reason to change, and `isConflict` serves both the factory and the bus.
   - **Fix:** Rename the file to `ConflictRetryingCommandBus.kt`. Move `conflictRetryPolicy` and `isConflict` (made `internal`) to `ConflictRetryPolicy.kt`. Move the order constant next to its use in the retry registration from finding 3.

6. **`idempotency/CommandOutcomes.kt` contains the `STATE_CHANGING_COMMANDS` registry.**
   - **Declaration:** `STATE_CHANGING_COMMANDS`.
   - **Problem:** The reflection logic that finds a result shape changes when the sealed-result convention changes. The list changes whenever a command is added. The list is a public top-level `val` whose name does not match the file, and it is read elsewhere.
   - **Fix:** Move it to `StateChangingCommands.kt` in the same package, unchanged.

7. **The cause-chain walk and the DCB-conflict test are written four times.**
   - **Declarations:**
     - `causeChain()` in the capture file.
     - `isConflict` and `causeClasses` in `ConflictRetry.kt`, each with its own `generateSequence(...) { it.cause }`.
     - The "find `AppendEventsTransactionRejectedException`" search, once in `DecisionCaptureEngine.diagnose` and once in `DecisionDraft.outcomeOf`.
   - **Problem:** These are one concept (a DCB conflict in the cause chain) spread across two packages. It would be easy to fix one copy and leave the others.
   - **Fix:** Add one `internal` file, such as `DcbConflicts.kt` in the `command` package. It would hold `Throwable.causeChain()`, `Throwable.dcbConflict(): AppendEventsTransactionRejectedException?` and `isDcbConflict()`. All four sites would use it.
