---
id: "UP-0014"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/pull/5124", "https://github.com/AxonIQ/AxonFramework/pull/5422"]
reported: "2026-10-07"
updated: "2027-01-02"
---

# UP-0014: A plain `@EntityCreator` without a payload yields no entity when no event exists, contrary to its Javadoc

## Symptom

A `@CommandHandler` outside the entity takes a non-null `@InjectEntity` of an `@EventSourced` decision model whose
creator is a plain no-argument `@EntityCreator`. The first command for an identifier that has no events fails with
`EntityNotFoundException: No entity found for identifier [...]`, although the `EntityCreator` Javadoc promises that such a
creator always initialises the entity.

Observed in plan 03-01 with Axon Framework 5.4.2, Axoniq Framework 5.4.2 and Axon Server 2026.1.8, on the first
registration of a student.

Impact: every DCB decision model in this repository must be sourced, and must exist, even before its first event,
because the append condition comes from that sourcing. A model that is not created before its first event cannot take
part in the decision at all.

## Minimal reproduction

1. Declare an `@EventSourced` entity with a plain no-argument `@EntityCreator` constructor, an `@EventCriteriaBuilder`
   and one `@EventSourcingHandler`.
2. Declare a `@CommandHandler` outside the entity that takes the entity as a non-null `@InjectEntity` parameter.
3. Send a command for an identifier that has no events yet.
4. The handler is never invoked. The command fails with `EntityNotFoundException`.
5. Replace `@EntityCreator` with `@ForcedEntityCreator`: the handler now runs on the default instance. In this
   repository `RegisterStudentIntegrationTest` shows that the append of a first registration still carries a non-null
   consistency marker.

## Root cause

`AnnotationBasedEventSourcedEntityFactory` returns `null` instead of an entity when the selected creator takes no event
or only the identifier, is not forced, and no first event exists ([line 392][factory]).

The `EntityCreator` Javadoc ([lines 51-53][creator]) says the opposite: "Secondly, a constructor or factory method can
define no payload. It can still define the identifier as an argument. This will always initialize the entity, even if no
events are found in the stream. This is useful for entities that are created without an origin event, such as those with
a dynamic boundary."

The `ForcedEntityCreator` Javadoc (since 5.3.1) describes the real rule: a forced creator makes a no-argument creator
"always create the entity" ([line 36][forced]). Among the creators that take no event, the one with the most parameters
is selected, so a plain identifier-based creator takes precedence over a forced no-argument one
([lines 92-94][forced-precedence]). The same Javadoc calls forced creation "an aggregate-centric solution"
([lines 96-97][forced-precedence]), although a DCB decision model is exactly the dynamic-boundary case that the
`EntityCreator` Javadoc names.

The [reference guide page on the entity creator][guide] says only that Axon invokes the no-argument constructor "to
create the initial instance, then replays all events to rebuild state". It does not cover the case with no events and
does not mention `@ForcedEntityCreator`.

Pull request AxonIQ/AxonFramework#5124 dates the change to 5.3.0: since then such creators return `null` without a
first event. It would have restored always-create for every handler, and its author closed it unmerged on 2026-12-17,
because that changes too much for applications that come from Axon Framework 4. AxonIQ/AxonFramework#5422, opened on
2026-12-24, lets a handler ask for such an entity instead: with `@InjectEntity(defaultState = DefaultState.ENABLED)`, or
with the same default for the whole application, it receives what the plain creator builds. On 2027-01-01 #5422 is open
in the milestone "Release 5.6.0", and it does not modify `EntityCreator.java`.

[factory]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/reflection/AnnotationBasedEventSourcedEntityFactory.java#L392
[creator]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/reflection/EntityCreator.java#L51-L53
[forced]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/reflection/ForcedEntityCreator.java#L36
[forced-precedence]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/reflection/ForcedEntityCreator.java#L92-L97
[guide]: https://docs.axoniq.io/axon-framework-reference/5.4/commands/entities/entity-creator/

## Workaround

The only creator of each decision model is a `@ForcedEntityCreator` constructor without a payload (an `@InjectEntityId`
parameter is allowed), and the line above `@EventSourced` carries an `UPSTREAM: UP-0014` comment. No second creator may
exist, because a plain identifier-based creator would take precedence over the forced one.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt`:
  the decision model of the registration slice.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt`:
  the decision model of the create-course slice, whose forced creator takes the composite `NewCourseKey` through
  `@InjectEntityId`.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt`:
  the decision model of the subscribe slice, whose forced creator takes the composite `SubscriptionKey` (course and
  student) through `@InjectEntityId`.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt`:
  the decision model of the unsubscribe slice, whose forced creator takes its own composite `EnrolmentKey` through
  `@InjectEntityId`.

## Removal criteria

An Axon Framework release that contains #5422, so that a handler can receive the entity of a plain no-argument or
identifier-based `@EntityCreator` when no event exists. Its release notes or the `defaultState` attribute of
`@InjectEntity` show it.

If upstream closes #5422 without such a way, the record becomes `wont-fix` and the markers stay.

## How to verify removal

In every marked file replace `@ForcedEntityCreator` with `@EntityCreator`, set `defaultState` to `DefaultState.ENABLED`
on the `@InjectEntity` parameter of the handler, and delete the marker. Then run
`mise x -- ./gradlew :command-service:test :command-service:integrationTest --console=plain`: first registrations,
creations and subscriptions still succeed, and the consistency-marker assertion of `RegisterStudentIntegrationTest`
still holds.

## Prior reports

No search for an existing report was recorded at the time. The record first reported through the existing pull request
[AxonIQ/AxonFramework#5124](https://github.com/AxonIQ/AxonFramework/pull/5124), opened on 2026-10-07 by someone else,
instead of opening a new report. A comment in support of it was drafted and never published. Where and with which
queries #5124 was found, and on which day, are not recorded.

On 2027-01-01 the queries `ForcedEntityCreator`, `EntityCreator javadoc`, `EntityCreator "always initialize"` and
`EntityCreator no events` over the issues and pull requests of `AxonIQ/AxonFramework` found #5422, which the record
reports through since then, and no report of the `EntityCreator` Javadoc.

Right before the comment on #5422 was published on 2027-01-01, the queries `EntityCreator javadoc`, `"always
initialize"` and `EntityCreator "no events"` ran again and found no report of it either. Nobody mentions it in the
conversation on #5422. #4205, "Incorrect documentation for EntityCreator", is about a static handler in the guide, and
#5191 corrected the Javadoc of `ForcedEntityCreator` only.

## Upstream issue draft

None. The Javadoc is reported with a comment on #5422, because that pull request changes when such a creator runs.

### Comment on AxonIQ/AxonFramework#5422 (2027-01-01)

Published as [comment 8278832748](https://github.com/AxonIQ/AxonFramework/pull/5422#issuecomment-8278832748) after the
author's approval. The posted text was read back and matches the approved one:

```markdown
@MateuszNaKodach I'm looking forward to this option. Our DCB decision models often have no events yet when a command arrives, so today each of them has a `@ForcedEntityCreator`.

One sentence in the Javadoc of `EntityCreator` doesn't match what Axon does. It says about a creator without a payload:

> This will always initialize the entity, even if no events are found in the stream.

We ran into this with our first decision model. It had an `@EntityCreator` constructor without arguments, and the first command failed with `EntityNotFoundException`. With this PR the command would still fail unless the default state is enabled.

Maybe the sentence could be corrected here, or separately if you prefer, for example like this:

> If no event is found, the entity will be `null` until the first event is published. `InjectEntity#defaultState()` and `@ForcedEntityCreator` can change that.

What do you think?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

A fact pass of a fresh Claude agent on Opus and of Codex and a cold reader pass of both read each of the three versions:

| Pass                        | Finding                                                                                           | Disposition                                                                                                                   |
| --------------------------- | ------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| Opus fact, Codex fact       | The replacement said that a `@ForcedEntityCreator` always creates the entity, which is not so     | Fixed: it "can change that"                                                                                                   |
| Opus fact                   | The replacement did not fit the sentence that follows it in the Javadoc                           | Fixed: the wording of the paragraph above it in the Javadoc                                                                   |
| Opus fact, Codex fact       | Not every model lacks events before its first command, and the annotation is not the only way     | Fixed: "often have no events yet" and "has"                                                                                   |
| Opus fact                   | "While reading the PR I noticed" contradicts this record                                          | Fixed: removed                                                                                                                |
| Codex reader, Claude reader | "With this PR that stays so" left open what "that" is                                             | Fixed: "the command would still fail"                                                                                         |
| Codex fact                  | "`null` until the first event" is too strong, for example for state set through a `ManagedEntity` | Declined: the sentence says what the creator does, in the words that the Javadoc already uses for a creator with a payload    |
| Codex fact                  | A creator without a payload that takes another parameter can run without an event                 | Left out: read from the code and not run, and the sentence in the Javadoc has the same limit                                  |
| Codex fact                  | Name the non-null `@InjectEntity` parameter                                                       | Declined: the description of #5422 explains the same failure                                                                  |
| All readers                 | "What do you think?" and the footer can go                                                        | Declined: the question leaves the decision with the author of #5422, and the footer is required (ADR-0030, bullet Disclosure) |

Not in the comment: the example "Mutable entity" in the same Javadoc, which the next answer reports.

### Answers on AxonIQ/AxonFramework#5422 (2027-01-01)

MateuszNaKodach [answered](https://github.com/AxonIQ/AxonFramework/pull/5422#issuecomment-8279590111) at 11:08:38Z: "For
sure, we will correct that!" The same comment asks whether the pull request is fine as it is. Before the answer, the head
`b182bd06d7` was tried with four Kotlin decision models like those of this repository, on the in-memory event store. All 10
probe tests pass:

- The command handlers run although there are no events yet, with the default state enabled on the parameter or for the
  application.
- Of two concurrent commands for the same new student one succeeds, and the store rejects the append of the other.
- A non-null parameter of another handler still fails for a missing entity when only the one parameter enables the default
  state.

The example "Mutable entity" of the `EntityCreator` Javadoc ran on `main` and on the pull request. On both the first create
command fails with `EntityMissingForInstanceCommandHandlerException`, and works with `@ForcedEntityCreator`. Axon Server
and Spring Boot were not tried.

Published at 11:28:53Z as [comment 8279983256](https://github.com/AxonIQ/AxonFramework/pull/5422#issuecomment-8279983256)
after the author's approval:

```markdown
@MateuszNaKodach Yes, I like it in the current state.

I tried it in Kotlin with decision models like ours, on the in-memory event store. The command handlers ran as expected, although there were no events yet. When two commands tried to create the same entity at the same time, only one succeeded, as it should. I also like that I can turn it on for a single parameter, so other handlers still fail when the entity is missing.

I noticed two small things:

- The "Mutable entity" example in the Javadoc of `EntityCreator` also expects the entity to exist without events. I ran it, and the first create command fails with `EntityMissingForInstanceCommandHandlerException`. With `@ForcedEntityCreator` on the constructor it works. Maybe you can correct it together with the sentence?
- The new code says `@since 5.5.0`, while this PR is in the 5.6.0 milestone. Should it be 5.6.0?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Published one second later as
[an answer to the question on the names](https://github.com/AxonIQ/AxonFramework/pull/5422#discussion_r5116297842) of the
values of `DefaultState`:

```markdown
I would keep the names. I like `INHERIT`, because it says that the value comes from the application's default.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

A fact pass of Codex and a cold reader pass of both models read two earlier versions. Fixed: the exception of the example,
the name of the example, and two sentences that promised more than the trial shows, on the first commands and on the other
handlers. Declined: to drop the question on `@since 5.5.0`. The pull request is in the milestone 5.6.0, so the question
stays a question.
