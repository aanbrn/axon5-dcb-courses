---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author"]
---

# ADR-0006: Decision records are captured by one decorator on the event storage engine

## Context and Problem Statement

The event explorer and the concurrency demo (DEMO-01) need a decision record for every command attempt: the command, the
criteria the decision sourced, the events it saw, the append condition and consistency marker that were sent, the events
it appended with their tags, the outcome (committed with the new position, nothing appended, conflict with the
conflicting event, or failure) and the attempt number across retries. It must answer a question such as "the 31st
student was rejected because the decision saw these 30 subscriptions up to position 1042".

Slices must contain no capture code, and the record must be complete: completeness matters more than avoiding an
`@Internal` Axon API (decision D-13). Axon Framework 5.4.2 has no public extension point for this, so the question is
which seam to decorate. Spike 001 built and ran two candidates against the in-memory engine and a real Axon Server.

## Decision Drivers

- No capture code in any slice.
- The exact append condition that was sent and the verdict of the store, not a reconstruction.
- The tags of the appended events, the consistency marker after the commit and the conflicting event on a rejection.
- Retries visible as consecutive attempts of one command.
- A break caused by an Axon update must fail loudly in the pull request that brings the update.

## Considered Options

- Variant A: decorate the `@Internal` `EventStorageEngine` (chosen).
- Variant B: decorate the public `EventStore` and `EventStoreTransaction`.
- Fallback, not built: stamp each slice explicitly through a shared helper, with a Konsist rule that requires the call.

## Decision Outcome

Chosen option: "variant A, a decorator on the `EventStorageEngine`", because it is the only seam where everything the
record needs meets, and it needs no workaround to read it. `DecisionCaptureEngine` in the command service records one
`DecisionRecord` per attempt and reports it to a `DecisionRecorder` component, which the application must register. The
record holds text and numbers only, so Phase 3 can persist and render it without depending on Axon.

How the pieces fit:

- **Capture.** One `ConfigurationEnhancer` registers the decorator through `ComponentRegistry.registerDecorator`. In
  Spring Boot a `ConfigurationEnhancer` bean is discovered, so nothing changes for Phase 3. A recorder that fails is
  logged and swallowed, because capture must never change the outcome of a decision.
- **The conflicting event.** The engine diagnoses a conflict itself: it sources the first event beyond the marker and
  attaches it to the record. Axon's own `ConflictDiagnosingEventStorageEngine` is not used, because on the Axon Server
  path the engine's `commit()` relays the rejection wrapped in a `CompletionException` and the Axon class checks
  `instanceof` without unwrapping (UP-0002). Axon Server can also reject the losing append before the winner's events
  are readable, so a single read right after the rejection can find nothing, and the Axon class, which reads once,
  would miss the event the same way (UP-0015). The engine therefore reads beyond the marker again while the store shows
  no event, after waits of 10 ms that double up to 640 ms, about 1.3 s in all, and the waits hold no thread
  (`firstEventOf`). The original failure is always re-raised. When no event is readable by the last read, or a read
  fails, the record names no conflicting event and a warning is logged.
- **Retries.** Each retry of a conflict, which [ADR-0024](0024-bounded-conflict-retry-and-typed-overload.md) places and
  bounds, is a new attempt of the same command: the decorator writes a record of its own for it and numbers the
  attempts of one command by the command identifier.

### Consequences

- Good, because slices never see capture, and the record has the exact condition, the tags, the position after the
  commit and the conflicting event.
- Good, because every retry is a full record with its own marker and outcome, tied together by the command identifier.
- Bad, because `EventStorageEngine` and its nested `AppendTransaction` are `@Internal` ("may undergo breaking changes"),
  so any Axon release can break the decorator without a deprecation period.
- Bad, because decisions that source nothing leave a gap that the decorator cannot close: it records them, but no
  invariant protects them (see Creation slices in [ADR-0026](0026-one-narrow-decision-model-per-slice.md)).
- Bad, because a conflict whose event Axon Server does not show yet delays the failure, and with it the retry, by the
  repeated reads: one wait of 10 ms covered every miss observed, and the waits add up to about 1.3 s at most.

### Confirmation

- `DecisionCaptureIntegrationTest` in the `integrationTest` suite, which the `integration-test` CI job runs, is the
  safeguard. On a real Axon Server it sends twelve `CreateCourse` commands with one name and twelve different course
  IDs from twelve threads, and holds the first append of each command back until all twelve have decided, so the first
  round conflicts for certain. It asserts exactly one `Created` and 11 `Rejected(course-name-taken)`, one committed
  record and no failed one, at least one conflict, a conflicting event `courses.CourseCreated#1` with the winner's
  course ID in its payload on every conflict, retry attempts preceded by a conflict of the previous attempt of the same
  command, and one stored `CourseCreated` under the normalised name. Before the repeated read, the assertion on the
  conflicting event failed in three or four of five runs (UP-0015). A second case checks what a committed attempt
  records: the sourcing criteria with the course-name tag, no sourced event, the append criteria, the consistency
  marker, the appended event with its two tags and the marker after the commit. The Renovate pull request that moves
  Axon fails here when the decorator breaks.
- The in-memory `DecisionCaptureTest` checks the record contents, and the plan that built it paired each test with a
  mutation that proves it fails when the decorator is broken.
- `DecisionCaptureEngineTest` pins the repeated read with an engine double that hides the conflicting event from the
  first reads: the record names the event when a later read shows it and when only the last read does, and when the
  event is still hidden after the last read, the record names none and the rejection is re-raised.
- Upstream record [UP-0001](../upstream/0001-decision-capture-extension-point.md) asks Axoniq for a public extension
  point, and carries the markers at the workaround sites.

## Pros and Cons of the Options

### Variant A: the `EventStorageEngine` decorator

- Good, because it sees the exact `AppendCondition` sent, the exact verdict of the store, the appended events with tags,
  the marker after the commit and, with its own diagnosis, the conflicting event.
- Good, because it covers append-only commands and conditional appends alike.
- Bad, because the interface is `@Internal`.

### Variant B: the public `EventStore` decorator

- Good, because it uses public API only.
- Bad, because it needed four workarounds: `publish()` bypasses the decorator and must be overridden, the resolved
  condition is visible only through an identity `overrideAppendCondition` and before later user overrides, the marker
  after the commit is readable only through `appendPosition()` in `whenComplete` (`runOnAfterCommit` runs too early and
  reads `ORIGIN`), and the conflicting event needs an engine-level read.
- Bad, because even with them the appended events carry no tags and the conflicting event is missing.

### Per-slice stamping with a Konsist rule

- Good, because it depends on no Axon internals.
- Bad, because every slice would carry capture code, which D-13 rules out, and a forgotten call would silently lose a
  record. It stays documented as the fallback if the `@Internal` seam disappears.

## More Information

- Spike: `.planning/spikes/001-decision-record-capture/README.md`, verdict VALIDATED with variant A.
- Decisions: D-13 (central decorator, accept `@Internal` with two safeguards, per-slice stamping as the fallback), D-43
  (the wiring lives in `backend/command-service`).
- Upstream records: [UP-0001](../upstream/0001-decision-capture-extension-point.md) (public extension point),
  [UP-0002](../upstream/0002-conflict-diagnosis-completion-exception.md) (the diagnosing engine does not unwrap
  `CompletionException`) and [UP-0015](../upstream/0015-conflict-read-before-visibility.md) (Axon Server can reject an
  append before the conflicting event is readable, so the engine reads beyond the marker again).
- Revisit this decision when Axon publishes a supported extension point (switch the decorator to it and close UP-0001),
  or when an Axon update changes `EventStorageEngine` so that the capture test cannot be repaired cheaply (then evaluate
  per-slice stamping).
- The update of 2026-11-28 (quick task 261128-e19) changed no decision. It added the repeated read of the conflicting
  event and the delay it can add, which commit `7941ef2` introduced after `DecisionCaptureIntegrationTest` had failed
  in four of five runs (UP-0015), and brought Confirmation in line with the test, which has raced twelve creations of one
  course name since plan 03-11.
- The update of 2026-12-16 (quick task 261216-k8v) changed no decision. The bullet on retries had restated the placement
  of the retry, which ADR-0024 owns, and had drifted from it: it still named the retrying bus of Axon with its back-off,
  which ADR-0024 replaced on 2026-12-05. The bullet now keeps only what capture needs and cites ADR-0024. The
  consequence on the order constant, the entry of the remote-conflict record and the dispatch-side statement of the
  update of 2026-11-28 left with the copy. The rule that a creation slice sources its own criteria moved to ADR-0026,
  the record of the slice model, and the consequence on decisions that source nothing cites it, so that each rule has
  one owner (ADR-0029).
