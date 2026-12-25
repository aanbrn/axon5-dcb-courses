---
status: "accepted"
date: "2026-12-25"
decision-makers: ["repository author (decisions D-01 to D-06 of phase 03)"]
---

# ADR-0020: Decision records are diagnostic events in the DCB context

## Context and Problem Statement

### Coming from aggregates

A course has thirty seats, and the thirty-first student who tries to subscribe is turned away. Later someone asks why: a
developer who reads a bug report, a support person who answers an upset student, or the demo screen that lists every
attempt. The question behind it is what the system knew at the moment it said no.

With aggregates, that answer comes almost for free. The command loaded one aggregate, the course, as one stream of
events up to a known version number. Replaying that stream up to that version shows exactly the thirty subscriptions
the command saw, and nothing else could have influenced it. The version number is the memory of the decision and the
stream is the evidence.

This project decides differently. A subscription reads events about a course and about a student at once: the seats
taken in the course and the courses the student already holds. Nothing ties a decision to one stream, which is what
makes that possible, and it is also the price: no single stream and version number describe what the decision saw, and
as soon as newer events arrive, the picture it worked from is gone unless somebody wrote it down at the time. A
rejection makes it worse. The thirty-first student's "no" stores no business event, and neither does a command that
lost a race against another one, so without a written note nothing would even show that the attempt happened.

So the project pays that price with a written record. For every command attempt it stores one small event of its own,
which is no business fact but a note about the attempt. The note says which events the decision asked for, the number of
the newest event it had seen (the event store numbers every event in the order it was stored), and how the attempt
ended: stored, turned away with nothing stored, lost to another command or failed for a technical reason. No business
decision ever looks at these notes, so writing one never makes a business command collide, wait or decide differently.

### In this project

The event explorer and the concurrency demo (DEMO-01) need a record of every command attempt, and success criterion 4 of
phase 3 asks that every appended event can be traced to its decision record. A record must answer a question such as
"the 31st student was rejected because the decision saw these 30 subscriptions up to position 1042", also for a
rejection or a conflict, which append no domain event at all.

[ADR-0006](0006-decision-record-capture.md) settled how a record is captured, by one decorator on the event storage
engine, and left the question of where a record is stored to this phase. The constraints that apply:

- A record is diagnostics, not a business fact. Losing one when the process stops between the domain append and the
  publication of the record is acceptable (D-01), but a business decision must never depend on a record.
- The licensed Axon Server of the project allows one context. Axon Server 2026.1.8 reports `maxContexts: 1` and
  `maxReplicationGroups: 1`, and a second context fails (see More Information), so the records cannot live in a context
  of their own without making the Platform token mandatory, which
  [ADR-0005](0005-axon-server-licence-and-platform-token.md) rules out.
- The shape of the first record that is stored is read by the Phase 4 projection and the Phase 11 explorer, so the event
  type, its namespace and its tag key are one-way choices.

## Decision Drivers

- A record exists for every attempt, including the rejections and the conflicts of a retried command.
- A record never enters the consistency boundary of a business rule.
- No new infrastructure, and no mandatory Platform token.
- A command never waits for its record and never fails because of it.
- A rejection stays explainable later from the record core and the append-only journal, so a record stays small.
- The shape is permissive and free of payloads and of text a user typed.

## Considered Options

- A technical event `DecisionRecorded` in the DCB context `default`, in its own message namespace, with only its own tag
  `decision=<commandId>`, published after the outcome is known and outside the unit of work (chosen).
- A separate Axon Server context `decisions`.
- A `RecordDecision` command through the command gateway to the query service, which stores the record in its database
  (the fallback D-03, not needed).
- A database in the command service.
- Metadata and logs only.
- OpenTelemetry traces in a trace store.
- A stream broker for diagnostics.

## Decision Outcome

Chosen option: "a technical event `DecisionRecorded` in the context `default`", because it is the only option that needs
no new infrastructure and no token, keeps the records in the journal that the explorer already reads, and still keeps
them out of every business decision. D-03 stays unused: research showed that D-02 holds on Axon Framework 5.4.2 and on
Axon Server 2026.1.8.

How the pieces fit:

- **The event.** `courses-diagnostics.DecisionRecorded#1` lives in the namespace `courses-diagnostics`, apart from
  `courses`, so a projection and the explorer can filter the technical events by type. It carries the record core only:
  command type and id, attempt, sourcing criteria as text, the knowledge marker, the append criteria and marker, the
  outcome (`committed`, `nothing-appended`, `conflict` or `failed`), the rejection code or the marker after the commit
  or the failure type, and the type and tags of every event the attempt tried to append, without payloads. The sourced
  events and the conflicting event are not stored, because both can be reconstructed from the criteria and the positions
  in the journal. The outcome is a plain string and a failure is reduced to its simple class name, so no message of an
  exception, which may echo a payload, reaches a record.
- **One tag.** The only tag is `decision=<commandId>`. Domain criteria are `havingTags(...)` and need all of their tags
  to match, so no criterion on `course`, `student`, `course-name` or `idempotency` can select a record. Two attempts of
  one command share the tag value and differ in the attempt number.
- **Publication outside the unit of work.** `DecisionRecordPublisher` is the `DecisionRecorder` of the service. Its
  `record()` maps the record, offers it to a bounded queue (10 000 records) and returns at once; one daemon thread
  drains up to 100 records per call of `EventStore.publish(null, batch)`. With no processing context the append carries
  no condition, so a record never conflicts with anything, and the capture decorator returns an append without a context
  untouched, so a record is never captured itself and nothing recurses. A full queue and a failed publish are counted
  and logged by exception type, never thrown. On shutdown the recorder is closed in `Phase.OUTBOUND_EVENT_CONNECTORS`,
  after command handling has stopped and before the Axon Server connection closes, and drains for at most 5 seconds.
- **A reference on every event.** `DecisionReferenceProvider` stamps `commandId` and `attempt` into the metadata of
  every event that a command appends (D-04), so an event names the record of the attempt that committed it without
  carrying the record. Axon asks the provider once, when the handling of the command starts, which is before the
  capture advances `AttemptCounter` at the end of the attempt, so the `attempt` on an event and the record of that
  attempt agree. The provider only reads the counter of the capture and keeps no count or default of its own, because a
  second counter would drift from the first. The record of a rejection carries its code through
  `RejectionCodeInterceptor`, which is registered outside the idempotency interceptor so that `idempotency-key-reused`
  reaches the record too.
- **The knowledge marker.** `DecisionRecord.knowledgeMarker` folds the lowest consistency marker the decision saw with
  the rule of Axon's own append position, so it is also present for a decision that appended nothing and equals the
  append marker for one that did. Observed on Axon Server 2026.1.8, the marker equals the token (sequence + 1) of the
  newest stored event at the time the decision sourced. An event was known to the decision exactly when its token is at
  most the marker, so a reader reconstructs a decision by sourcing its criteria from the start and keeping the entries
  with `token <= knowledgeMarker`. The comparison uses the token of a sourced entry, never its sequence.

The type restriction in the criteria of the decision models (`andBeingOneOfTypes`) is the narrow-boundary rule of
[ADR-0026](0026-one-narrow-decision-model-per-slice.md) and is not needed for the isolation of the records.

### Consequences

- Good, because no infrastructure is added and the token stays optional.
- Good, because a record is an ordinary event in the journal: it is ordered by Axon Server, a plain streaming processor
  can project it in Phase 4, and the explorer of Phase 11 filters one namespace.
- Good, because a command thread never blocks on a record and a broken publisher cannot change the outcome of a
  decision.
- Good, because the isolation is structural and not a convention: a Konsist rule fails the build on a second tag.
- Bad, because the records are best effort. A crash between the domain append and the publication, a full queue or a
  failed publish loses a record, and the loss is visible only in the counters of the publisher.
- Bad, because the journal grows by one event for every attempt, including every conflicting attempt. In the 40-way race
  of plan 03-17 about 200 conflicts add to the 10 subscriptions.
- Bad, because every projection and every reader of the whole journal must know the diagnostics namespace and filter it.
- Bad, because the criteria and tags of a record are text. The create-course decision carries the normalised course name
  in its criteria, which is catalogue data and not personal data. A later phase that puts personal data into a tag value
  must redact it before it reaches a record.

### Confirmation

- `DiagnosticsIsolationArchitectureTest` fails when an `@EventTag` of the diagnostics package names another key than
  `Tags.DECISION`, when a diagnostics event carries other than one tag, or when any event outside the package names the
  decision key. `MessageArchitectureTest` accepts the diagnostics namespace only in the diagnostics package.
- `DecisionRecordPublisherTest` checks, over an in-memory store, that a committed registration publishes one record with
  its outcome, attempt and appended event, that a published record is invisible to a domain criterion, that a full queue
  drops and counts without blocking, that a failed publish is counted, and that no record carries event content.
  `DecisionRecordCoreTest` pins the knowledge marker and the rejection code, the codes of a reused key and of a retried
  attempt included, and `DecisionReferenceTest` pins the metadata reference.
- `DecisionRecordIntegrationTest` runs on a real Axon Server in the `integrationTest` suite. It reads the records of a
  committed, a rejected and a conflicting attempt from the journal under the `decision` tag, shows that no course or
  student criterion returns a record, and pins the reconstruction convention `token <= knowledgeMarker`.

## Pros and Cons of the Options

### A technical event in the context `default` (chosen)

- Good, because it needs nothing new, and the records are in the system of record that already holds the events they
  explain.
- Good, because the one-tag rule keeps them out of every business boundary.
- Bad, because the journal carries technical events and the loss window is real.

### A separate Axon Server context `decisions`

- Good, because the records would not touch the domain journal at all.
- Bad, because the licence allows one context. The probe below shows `403 [AXONIQ-1700]` on a second context, with the
  token and without it. Making the token mandatory would overturn ADR-0005, the compose file, CI and the Testcontainers
  setup, and every container that holds a token takes a node slot in the Platform workspace.

### A `RecordDecision` command to the query service

- Good, because the journal stays free of records.
- Bad, because the read side would handle a command, and the records would be lost while the query service is down. It
  stays the documented fallback and is not built.

### A database in the command service

- Bad, because it blurs the role of a service that has no database today and adds a store to operate.

### Metadata and logs only

- Bad, because the rejections and the conflicts append no event, so they would be visible only in logs.

### OpenTelemetry traces in a trace store

- Bad, because it pulls the observability phase forward, and a trace store is not a system of record that a rejection
  can be explained from later.

### A stream broker

- Bad, because it is new infrastructure for diagnostics.

## More Information

- Decisions D-01 to D-06 of phase 3, and the discussion that led to them: the author asked for a longer problem
  statement before any option and found the first option set unsatisfying, then proposed a separate context.
- The probe of 2026-11-26 ran against the pinned `axonserver:2026.1.8-nonroot` image with a Platform token of the
  Individual plan: `/v1/public/me` reports `maxContexts: 1` and `maxReplicationGroups: 1`, and `POST /v1/context`
  answers `403 [AXONIQ-1700] Maximum number of contexts reached`. Without a token the limit is also 1 (spike 004).
- The reconstruction convention was pinned by plan 03-18 and is the basis of the boundary reconstruction in Phase 11.
- Phase 4 projects `courses-diagnostics.DecisionRecorded#1` with a plain streaming processor filtered on the namespace;
  Phase 11 builds the explorer on the same events.
- Revisit this decision when the licence allows a second context at no cost to the contributor, when records become
  evidence that a loss window cannot be allowed for, or when Axon publishes the extension point that
  [ADR-0006](0006-decision-record-capture.md) asks for and the capture changes.
- The update of 2026-11-30 (plan 03-26, UAT gap G-03-20) changed no decision. It added the subsection Coming from
  aggregates to the Context for readers who move from aggregates to DCB. The full comparison per scenario follows with
  DOC-07 and DOC-08 in Phase 13.
- The update of 2026-11-30 (plan 03-29, UAT gap G-03-114) changed no decision. `commandId`, the identifier of the command
  message that names a record in its decision tag and every event in its metadata, is a UUIDv7 that the project
  `IdentifierFactory` draws from the kernel's `UuidGenerator` in the JVM that sends the command
  ([ADR-0025](0025-uuidv7-identifiers-from-one-generator.md)).
- The update of 2026-12-01 (plan 03-32, UAT gap G-03-116) changed no decision. It rewrote the subsection Coming from
  aggregates as a scenario for a reader who knows aggregates and not DCB, moved it to the start of the Context and put
  the rest of the Context, unchanged, under In this project. Diagrams, code and the comparison across scenarios follow
  with DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-01 (code review of plan 03-32, finding IN-37) changed no decision. The subsection now says
  "turned away with nothing stored" for the outcome that the record names `nothing-appended`, because an attempt can end
  without an appended event for a reason other than a rejection.
- The update of 2026-12-15 (quick task 261215-i6k) changed no decision. The bullet "A reference on every event" now
  states when Axon asks the provider for the correlation data, once at the start of the handling and before the capture
  advances the attempt counter, and that the provider reads the counter of the capture instead of keeping a count of its
  own.
- The update of 2026-12-16 (quick task 261216-k8x) changed no decision. The bullet Type restriction is now one sentence
  that names the type restriction as the narrow-boundary rule of ADR-0026, which owns it, so that this record states
  only its own decision (ADR-0029).
- The update of 2026-12-25 (quick task 261225-usm) changed no decision. The Confirmation follows the cases of the
  rejection code, which moved from `DecisionReferenceTest` to `DecisionRecordCoreTest`.
