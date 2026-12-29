---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (decision D-26 of phase 03)"]
---

# ADR-0026: One narrow decision model per slice

## Context and Problem Statement

### Coming from aggregates

A popular course opens for subscriptions, and a rush of students subscribes at the same moment. In the middle of the
rush Bob, who joined the course earlier, leaves it.

With aggregates, creating the course, subscribing a student and unsubscribing one all go to the one course aggregate.
Every one of those commands loads the whole history of the course and then writes against the version it loaded, so any
two commands on the course that run at the same time collide. Bob's leave collides with the subscriptions of the rush
and is retried, or ends in a "too busy" answer, although none of those subscriptions changes whether Bob may leave. The
limit of three courses per student lives in a different aggregate, the student, so a subscription cannot check it in the
same step and needs a saga, which settles the matter only eventually.

Here every command gets its own small piece of code: it reads the past events that its own rule needs, decides, and
writes its new event only if none of the events it read has been added to since. Bob's leave reads only the subscription
events of that one course and that one student, so the rush never blocks it. A subscription reads that course and that
student and nothing else, a combination that no single aggregate covers, so the seat limit and the limit of three
courses are both checked in one step. No such piece of code is shared between commands: a shared one would have to read
everything all of its commands need, and it would then collide as often as the aggregate did.

### In this project

Phase 3 brings the first four command slices: `CreateCourse`, `RegisterStudent`, `SubscribeStudent` and
`UnsubscribeStudent`. Every command needs a model that sources exactly the events its rules read, decides, and appends
on the condition that no matching event was stored since: source, decide, append. Two questions follow. How many
decision models are there, one per command or one shared by the commands about the same entity? And in which style are
they written, the Axon Framework 5 annotation model or a functional core of the project's own? Three constraints apply:

- A slice holds the business rule and nothing else, because decision capture, conflict retry and idempotency are applied
  around it (D-10, see [ADR-0020](0020-decision-records-as-diagnostic-events.md),
  [ADR-0021](0021-idempotency-keys-inside-the-decision.md) and
  [ADR-0024](0024-bounded-conflict-retry-and-typed-overload.md)).
- The rules are checked in the fixed order of D-16, so the same repeated command always yields the same rejection code.
- The project shows Axon Framework 5 to developers who move from Axon 4 aggregates to DCB, so the code has to read like
  the reference guide of the framework.

## Decision Drivers

- Each consistency boundary is as narrow as its rule allows, because the criteria is both the read filter and the
  conflict definition of the append.
- The boundary lives in one place per decision, the `@EventCriteriaBuilder` method of its model, and the main tests
  exercise it: they run on `AxonTestFixture` with the configuration of the service and read the sourced criteria from
  the decision record.
- Axon Framework 5 is shown as it is, with no framework of the project's own on top.
- Slices change independently of each other (TEST-06).
- Slices stay free of cross-cutting code (D-10).

## Considered Options

- One narrow decision model per slice, in idiomatic Axon Framework 5 (chosen).
- One decision model shared by several commands, for example one course model that both subscription commands inject.
- A functional decide/evolve core with its own adapter to Axon Framework 5.
- A hybrid of the idiomatic model and a functional core.

## Decision Outcome

Chosen option: "One narrow decision model per slice, in idiomatic Axon Framework 5", because it is the only option that
gives each decision the narrowest boundary its rule allows, keeps that boundary in one annotated method that the main
tests exercise, and shows the framework without a layer of the project's own between the reader and Axon.

- **The slice.** One package per slice under `command.slice`, and one file `<Command>Slice.kt` in it that holds the
  decision model, its key type, an `EntityIdResolver` where the key is composite, and the handler. The root `slice`
  package holds shared helpers such as `eventName` and belongs to no slice. Slices never import each other.
- **The decision model.** A class annotated `@EventSourced(idType = ...)`, with a companion `@EventCriteriaBuilder` method
  `criteria` that is the whole boundary, and `@EventSourcingHandler` methods that fold only what the rule needs. Exactly
  one such class lives in each slice.
- **Creation slices.** A command that sources nothing appends with `AppendCondition.none()`, which the store checks
  against nothing, so two concurrent creations of the same ID both succeed. A slice that creates an entity and needs the
  guarantee that it does not exist yet therefore sources the creation event tagged with the ID it creates, as
  `createcourse` and `registerstudent` do in the table below: a creation of an ID that exists is rejected, and of two
  concurrent creations of one ID the later append conflicts.
- **The creator** (amendment of 2026-11-26). The only creator of a model is a `@ForcedEntityCreator` constructor without
  a payload, and an `@InjectEntityId` parameter is allowed: the create-course and the subscribe models take their key,
  the registration and the unsubscribe models take nothing, because the unsubscribe model never reads its key. No second
  creator exists, because a plain identifier-based creator would take precedence over the forced one. The line above
  `@EventSourced` carries an `UPSTREAM: UP-0014` marker (see
  [ADR-0013](0013-upstream-records-and-workaround-markers.md)), because in Axon Framework 5.4.2 a plain `@EntityCreator`
  without a payload yields no entity when no event exists, although its Javadoc says otherwise
  ([UP-0014](../upstream/0014-entity-creator-without-events.md)). Forced creation keeps the sourcing, so the append of a
  first event still carries a condition with a consistency marker.
- **The handler.** A `@Component` whose `@CommandHandler` takes the model through `@InjectEntity` (with `idResolver` for a
  composite key), checks the rules in the order of D-16, appends through `EventAppender` and returns the typed result of
  the command.
- **The boundaries of phase 3.** The four models and their criteria:

  | Slice                | Decision model                | Key                                           | Criteria                                                                                                                                                                                               |
  | -------------------- | ----------------------------- | --------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
  | `createcourse`       | `CourseCreationDecision`      | `NewCourseKey`: course ID and normalised name | Either `CourseCreated` tagged `course=<id>` or `CourseCreated` tagged `course-name=<normalised name>`.                                                                                                 |
  | `registerstudent`    | `StudentRegistrationDecision` | the student ID, as a `UUID` (UP-0005)         | `StudentRegistered` tagged `student=<id>`.                                                                                                                                                             |
  | `subscribestudent`   | `SubscriptionDecision`        | `SubscriptionKey`: course and student         | Either `course=<id>` restricted to `CourseCreated`, `StudentSubscribed` and `StudentUnsubscribed`, or `student=<id>` restricted to `StudentRegistered`, `StudentSubscribed` and `StudentUnsubscribed`. |
  | `unsubscribestudent` | `EnrolmentDecision`           | `EnrolmentKey`: course and student            | One criterion that requires both `course=<id>` and `student=<id>`, restricted to `StudentSubscribed` and `StudentUnsubscribed`.                                                                        |

  Every decision additionally carries the idempotency criterion that the command service adds outside the slice (see
  [ADR-0021](0021-idempotency-keys-inside-the-decision.md)).

- **No shared model.** A model that several handlers inject is rejected, because it recreates the aggregate. The
  unsubscribe model shows the gain: it is the narrowest of the phase, with both tags in one criterion, and a model
  shared by the course commands could not offer that boundary (see
  [`UnsubscribeStudentSlice.kt`](../../backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt)).

### Consequences

- Good, because narrow boundaries do not conflict, which `NarrowBoundariesIntegrationTest` proves on Axon Server with
  `ten students subscribe to ten different courses at once and nothing conflicts` and
  `an unsubscription, a subscription of another pair and a course creation conflict with nothing`.
- Good, because a test of its own asserts the boundary of each slice, for example
  `the decision sources the course and the student axes, restricted to the facts it folds` and
  `the decision sources one criterion that holds both tags, restricted to the two subscription events`.
- Good, because the slice code reads like the Axon Framework reference and needs no adapter.
- Good, because a slice is added, changed or removed without touching another one.
- Bad, because the same events are folded more than once: `SubscriptionDecision` and `EnrolmentDecision` both fold
  `StudentSubscribed` and `StudentUnsubscribed`, although they answer different questions.
- Bad, because the rules depend on the annotation model of Axon and on its defects, as the UP-0014 workaround on every
  model shows.
- Bad, because a rule that needs the facts of two slices gets a new model with its own criteria instead of reusing one.

### Confirmation

- [`SliceArchitectureTest`](../../backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt)
  (Konsist, in `backend/architecture-rules`) enforces the structure with the rules
  `a slice imports nothing from another slice`, `a slice holds exactly one decision model` and
  `a command handler injects only the decision model of its own slice`.
  Its rule `a slice imports nothing from the cross-cutting packages` keeps capture, retry and idempotency code out of
  the slices.
- The test class of each slice asserts the boundary of its model from the criteria that the decision record holds.
- `NarrowBoundariesIntegrationTest` runs on a real Axon Server and proves that disjoint decisions never conflict.
- `EventModelPageArchitectureTest` requires one page under `docs/event-model/` for every handled command (D-35), so a new
  slice cannot appear without its page and its link to this decision.

## Pros and Cons of the Options

### One narrow decision model per slice, in idiomatic Axon Framework 5 (chosen)

- Good, because of the points of the outcome above.
- Bad, because of the repeated folds and the dependence on the annotation model, as the Consequences list.

### One decision model shared by several commands

- Good, because the facts of one entity live in one place and are folded once.
- Bad, because the criteria becomes the union of what every command reads, which produces conflicts that no rule needs.
- Bad, because every command is coupled to one class, so a change for one rule touches all of them.
- Bad, because it recreates the aggregate (D-26), and the rules of `SliceArchitectureTest` could not hold.

### A functional decide/evolve core with its own adapter

- Good, because pure functions need no framework to test.
- Bad, because it hides Axon Framework 5, which the project exists to show.
- Bad, because it is a mini-framework of the project's own: the Phase 2 `CapacityHarness` sourced and reduced the facts
  by hand before the first slice replaced it.
- Bad, because the boundary falls out of the main test, as tests of pure functions never resolve the criteria.

### A hybrid of the idiomatic model and a functional core

- Good, because it keeps the Axon annotations for sourcing and appending and puts the rules in pure functions that the
  annotated model calls.
- Bad, because D-26 rejects it together with the functional core and records no reason of its own. The reasons that
  follow are the project's own: every slice would show two styles side by side, and it would carry the costs of the
  functional core without its independence from the framework.

## More Information

- D-26 of phase 3. The author chose the style after comparing given-when-then tests in both styles, and amended the
  decision on 2026-11-26 with the forced creator ([UP-0014](../upstream/0014-entity-creator-without-events.md)).
- Related decisions: [ADR-0007](0007-kotlin-ids-tags-and-serialization.md) for the tags of the identifiers,
  [ADR-0013](0013-upstream-records-and-workaround-markers.md) for the workaround markers,
  [ADR-0020](0020-decision-records-as-diagnostic-events.md) for the decision records that the boundary tests read,
  [ADR-0021](0021-idempotency-keys-inside-the-decision.md) for the idempotency criterion of every decision and
  [ADR-0024](0024-bounded-conflict-retry-and-typed-overload.md) for the conflict retry.
- The DCB argument, including the caveat of a criteria that is too broad, is in the
  [concepts of the DCB skill](../../.claude/skills/dynamic-consistency-boundaries/references/concepts.md). The full
  comparison per scenario follows with DOC-07 and DOC-08 in Phase 13.
- Revisit this decision when a rule must span the facts that two slices fold, when shared fold code grows enough to
  justify a helper in the root `slice` package (which belongs to no slice), or when the removal criteria of UP-0014 are
  met: the creators then change, the decision does not.
- The update of 2026-12-01 (plan 03-32, UAT gap G-03-116) changed no decision. It rewrote the subsection Coming from
  aggregates as a scenario for a reader who knows aggregates and not DCB, moved it to the start of the Context and put
  the rest of the Context, unchanged, under In this project. Diagrams, code and the comparison across scenarios follow
  with DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-16 (quick task 261216-k8v) changed no decision. It added the bullet Creation slices: the rule,
  found by spike 001, was stated in ADR-0006 until then and now has one owner, the record of the slice model (ADR-0029).
- The update of 2026-12-29 (quick task 261229-asq) changed no decision. The slices of `SubscribeStudent` and
  `UnsubscribeStudent` moved to packages that carry the full name of their command, `subscribestudent` and
  `unsubscribestudent`, as the other two slices do, and the table and the link above follow.
- The update of 2026-12-29 (quick task 261229-o5h) changed no decision. The key of the subscribe slice is now
  `SubscriptionKey`, named like the other two composite keys, and the table follows.
