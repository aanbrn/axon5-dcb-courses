---
status: "accepted"
date: "2026-12-26"
decision-makers: ["repository author (decisions D-07 to D-12 of phase 03)"]
---

# ADR-0021: Idempotency keys are enforced inside the DCB decision

## Context and Problem Statement

### Coming from aggregates

Alice subscribes to the course Event Modeling in a web form. The client sends one command, "subscribe Alice to Event
Modeling", together with an idempotency key: a unique number that it makes up for this one intention, so that the server
can recognise a resend. The network times out and no answer arrives. The client cannot know whether the subscription
happened, so it sends the same command with the same key again. The second request must return the original success. It
must not create a second subscription, and it must not fail with a confusing error.

With aggregates, the command touches two things at once: the course, which has seats, and the student, who has a limit
of courses. Each is its own aggregate with its own stream of events, and neither is the natural place to remember that
this key was used. So teams often keep the used keys in a deduplication table next to the event store. Then one command
makes two separate writes, the key into the table and the subscription event into the store, and no transaction covers
both. If the service crashes between them, there are two bad endings. When the key was written first, the table says
"done" but the event was never stored, so the repeat is answered with success for a subscription that does not exist.
When the event was written first, the repeat runs a second time, the aggregate says that Alice is already subscribed,
and the client gets an "already subscribed" error instead of the success it should have received.

Here the key is stored on the subscription event itself, as one more label next to the course and the student. A label
is a short name and value attached to an event, by which events can be found later. When the command runs, it reads the
earlier events of that course and that student to count the seats, and in the same read it looks for events that carry
this key. It then writes its own new event only if nothing that the read covered has changed in the meantime, and the
store checks that at the moment of writing and refuses the write otherwise. The check of the key and the write of the
event are therefore one step, which a crash or two requests at the same instant cannot pull apart. The repeat finds the
first subscription event under its key, returns the original success and appends nothing.

### In this project

A state-changing command can reach the command service more than once: the BFF retries after a timeout, a user double
clicks, an automation processes the same event again. IDEM-01 and success criterion 3 of phase 3 ask that a repeated
command is safe: it returns the original outcome and appends no new events. Two constraints shape the answer:

- A deduplication store beside the event store would be a second source of truth that can disagree with the journal, and
  the check and the append would not be one atomic step.
- The slices must stay free of cross-cutting code (D-10, D-26), the same way they are free of decision capture.

The question is where the memory of "this key has been used" lives, what a repeat returns, and what happens to a key
that is used again for something else.

## Decision Drivers

- The check for a used key lies inside the DCB boundary of the command, so two concurrent requests with the same key
  cannot both append.
- No second store, no expiry job and no time window: the journal is the only memory.
- A repeat returns the original success even after later changes, for example a subscription that was cancelled since.
- A rejected command changed nothing, so it needs no memory.
- A key reused for another command or another payload is detected and refused.
- Slices contain no idempotency code.

## Considered Options

- A deduplication table that maps a key to a stored outcome.
- Natural idempotency only: the business invariants (`already-subscribed`, `course-already-exists`) act as the
  deduplication, with no key.
- An optional key, checked only when a client sends one.
- The key as a field of every command and of every event, with an `@EventTag` on it (K1).
- Rejection events tagged with the key, so that a rejection is replayed too (R2).
- The key in command metadata, checked by one central interceptor in the same unit of work, with a key tag on every
  appended event, a command fingerprint and no replay of rejections (chosen).

## Decision Outcome

Chosen option: "the key in command metadata with a central interceptor", because it keeps the check inside the
decision's own consistency boundary, needs no second store, and leaves every slice unaware of it. K1 was the fallback if
research had found that Axon does not merge the criteria of a unit of work into the append condition. It does, so K1 is
not needed.

- **The key.** `IdempotencyKey` is a value class over a `UUID`, always written as canonical lower-case text, so one key
  never becomes two tag values. It travels in the command metadata entry `idempotencyKey` and is mandatory on every
  state-changing command (D-07). It is valid forever. The scope is global in version 1; a future user scope adds a
  second tag and does not change the value. A missing or malformed key fails the command with a technical error. What
  the BFF does when a client sends no key is decided in Phase 5 (D-12). Automation commands of Phase 10 derive a
  deterministic key from the event that triggers them.
- **The check.** `IdempotencyInterceptor` is a command handler interceptor registered by the configuration enhancer of
  the service. In the unit of work of the command it sources the events tagged `idempotency=<key>` through the event
  store transaction of that unit of work. `DefaultEventStoreTransaction.source` combines the criteria of every source
  call of a unit of work into the append condition, so the key criterion becomes part of the condition. Two concurrent
  requests with one key therefore conflict on the append, and the retry of the loser finds the events of the winner. The
  interceptor hands the transaction a context that holds the command message, because the transaction keeps the first
  context it is asked for and tags every event with it.
- **The three answers.** No event with the key: the handler runs. An event with the key and an equal fingerprint: the
  handler is not invoked, nothing is appended and the original success is returned. An event with the key and another
  fingerprint: the typed rejection `idempotency-key-reused` of the command's own result type, which the BFF maps to 422
  in Phase 5 (D-09).
- **The original success.** The events do not hold the result, because they are queued before the handler returns. The
  result of a repeat is restored from the command: `CommandOutcomes` reads the sealed result type of the command by
  reflection, takes its single success `data object` and builds a rejection from its case that takes a `RejectionCode`.
  A command that arrives over Axon Server holds the JSON bytes of its payload and no Java object, so the class is found
  from the payload type or, for bytes, from `STATE_CHANGING_COMMANDS` by message type name.
- **The tag and the metadata.** `IdempotencyTagResolver` decorates the tag resolver of the service, whichever that is
  (ADR-0007), and adds `idempotency=<key>` to every event that a keyed command appends. `IdempotencyMetadataProvider`
  stamps `idempotencyKey` and `commandFingerprint` into the metadata of those events. The tag is taken from a command
  message only, never from another message in the context, so an event handler that appends events does not inherit the
  key of the event it handles, and the diagnostics events published without a context carry no key.
- **The fingerprint.** `<command name>#sha-256:<hex>` over canonical JSON, a JSON tree whose properties are sorted at
  every level. A command object and the bytes that Axon Server delivers for it give one fingerprint, whatever the order
  of the properties or the formatting.
- **Rejections are not replayed (D-08).** The key protects against a repeated state change only. A rejected command
  appended nothing, so nothing carries its key and a resend is decided afresh; it may succeed, for example when a seat
  has been freed. Success criterion 3 of phase 3 reads, as amended in `ROADMAP.md`: "Re-sending a state-changing command
  with the same idempotency key returns the original outcome and appends no new events; a rejected command changed
  nothing and is decided afresh." Business rules such as `already-subscribed` stay business rules and are not a
  deduplication mechanism.
- **Client-generated IDs (IDEM-02).** A creation command carries the identifier of the entity it creates, so a resend
  with its key returns the original `Created`, and the same identifier with a new key is the business rejection
  `course-already-exists` or `student-already-registered`, never a second entity.

### Consequences

- Good, because the check and the append are one decision: there is no window in which two requests with one key both
  succeed, and no store besides the journal.
- Good, because slices contain no idempotency code, and a Konsist rule keeps it that way.
- Good, because a repeat is correct after later changes. The first subscription of a student resent after the student
  unsubscribed returns `Subscribed` and appends nothing.
- Bad, because every state-changing command pays one extra sourcing round trip, also on first use.
- Bad, because a repeat answers with the success object of the result type, so a success that must carry data would need
  the mechanism to store it. The four commands of this phase return data-free results.
- Bad, because a new state-changing command must be added to `STATE_CHANGING_COMMANDS`. A completeness test over the
  contracts package fails until it is.
- Bad, because the tag key and its value format are persisted with the first event and cannot change later, and because
  keys are valid forever, so the key tag grows with the journal.

### Confirmation

- `IdempotencyTest` (the `test` suite, on the in-memory fixture) covers a registration, a course creation and a
  subscription sent again, a rejected command decided afresh, a key reused with another payload or another command, a
  client-generated ID with a new key, a missing or non-canonical key, and the tag and metadata on every event.
  `CommandFingerprintTest`, `CommandOutcomesTest`, `IdempotencyTagResolverTest` and `IdempotencyKeyTest` pin the
  fingerprint, the outcome restoration for all four commands, the events that get the tag and the format of the key.
- `IdempotencyIntegrationTest` runs on a real Axon Server: ten racing duplicates of one key, of one student or of one
  client-generated course ID append exactly one event, and the nine conflicts are recorded, so the contention is proven.
  `CommandServiceComponentTest` pins the wiring order of the interceptors and the tag decorator in the Spring context.
- `SliceArchitectureTest` fails when a slice imports the idempotency package or any other cross-cutting package.

## Pros and Cons of the Options

### A deduplication table

- Good, because lookups are cheap and an entry can expire.
- Bad, because it is a second store whose write and the append to the journal are not one atomic step, and an expiry
  breaks the promise that a repeat is safe forever.

### Natural idempotency only

- Good, because it needs no key and no mechanism.
- Bad, because a repeat then returns a business rejection such as `already-subscribed` instead of the original success,
  and a client cannot tell its own repeat from a real conflict. It also fails the case of a subscription that was
  cancelled in between.

### An optional key

- Good, because clients without a key keep working.
- Bad, because a command without a key has no protection, which is the case the key exists for.

### The key as a field of every command and event (K1)

- Good, because it is explicit and needs no interceptor.
- Bad, because every slice, every command and every event would carry it, which the architecture rules out. It remains
  the fallback if Axon ever stops merging the criteria of a unit of work.

### Rejection events tagged with the key (R2)

- Good, because it gives the exact semantics of a payment API: a key replays whatever happened first.
- Bad, because of journal growth, because it roughly doubles the conflicts of the last-seat race, and because a
  rejection event becomes part of the domain contract.

### The key in command metadata with a central interceptor (chosen)

- Good, because of the points of the outcome above.
- Bad, because of the extra round trip and the restoration limits listed under Consequences.

## More Information

- Decisions D-07 to D-12 of phase 3. The discussion chose the options one by one: keys mandatory and forever, rejections
  decided afresh, a fingerprint for reuse, metadata with a central interceptor, a UUID key, global scope, and keys
  generated by the tests of this phase.
- Plan 03-13 built the mechanism and plan 03-18 proved the races on Axon Server, including the resend path over byte
  payloads.
- Phase 5 decides the BFF behaviour without an `Idempotency-Key` header and maps `idempotency-key-reused` to 422.
- Revisit this decision when a command must return data in its success (store the outcome), when a user scope for keys
  is needed (a second tag), or when the extra sourcing round trip shows up in the load tests of Phase 9.
- The update of 2026-11-30 (plan 03-26, UAT gap G-03-20) changed no decision. It added the subsection Coming from
  aggregates to the Context for readers who move from aggregates to DCB. The full comparison per scenario follows with
  DOC-07 and DOC-08 in Phase 13.
- The update of 2026-11-30 (plan 03-29, UAT gap G-03-114) changed no decision. A key that project code generates
  (`IdempotencyKey.random()` today, the frontend later) is a UUIDv7 with unguessable random bits, drawn from
  `UuidGenerator.unguessable()` ([ADR-0025](0025-uuidv7-identifiers-from-one-generator.md)). The service still accepts any
  canonical UUID, so the key format of this ADR is unchanged.
- The update of 2026-12-01 (plan 03-31, UAT gap G-03-116) changed no decision. It rewrote the subsection Coming from
  aggregates as a scenario for a reader who knows aggregates and not DCB, moved it to the start of the Context and put
  the rest of the Context, unchanged, under In this project. Diagrams, code and the comparison across scenarios follow
  with DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-26 (audit item T-89 of ADR-0029) changed no decision and no tag. `KotlinTagResolver`, the
  workaround of UP-0004, used to add the tag of the key. `IdempotencyTagResolver` in the idempotency package adds it
  now, so that each of the two classes has one reason to change.
