---
id: "UP-0039"
product: "axon"
product-version: "5.4.3"
status: "fixed-upstream"
workaround: false
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5446"]
reported: "2026-12-30"
updated: "2027-01-01"
---

# UP-0039: `ConflictDiagnosingEventStorageEngine` can lose the append rejection of an aggregate-based engine

## Symptom

`ConflictDiagnosingEventStorageEngine` of Axon Framework looks up the event that caused a rejected append and attaches
it to the `AppendEventsTransactionRejectedException`. When it wraps an aggregate-based event storage engine, such as the
JPA one, it can lose that rejection instead. The command then fails with an exception that does not mention a conflict,
and code that catches the rejection, for example to send the command again, no longer recognises it.

With the JPA engine, which the test ran, two cases meet this, on 5.4.3 and on `main` at `04b3deade8`:

- The command loads no entity and appends an event of an aggregate that already has events. The exception is
  `java.lang.UnsupportedOperationException: Not yet implemented`.
- The command loads two entities, and another command appends an event to one of them in the meantime. The exception is
  `java.lang.IllegalStateException: ConsistencyMarker contains multiple positions, unable to convert to single position`
  followed by the marker.

This repository is not affected, because none of its engines is aggregate-based: the service runs on a DCB context of
Axon Server, and the tests without a server on the in-memory engine (section Root cause). Until the workaround of
UP-0002 is removed, `DecisionCaptureEngine` does the lookup here instead of the class, with the same call.

A review of the second reply to MateuszNaKodach on AxonIQ/AxonFramework#5338 (UP-0001) found the call on 2026-12-29 by
reading the class, and the test below confirmed it on 2026-12-30. No application is known to have met it.

## Minimal reproduction

The published issue (section Upstream issue draft) gives the code and the steps of the two cases, `OpenAccount` sent
twice and `Transfer`. On 2026-12-30 they ran in a test with three more scenarios, on JDK 21: Spring Boot with the
auto-configured JPA engine, HSQLDB in memory with `hsqldb.tx=mvcc`, and commands sent through the `CommandGateway`,
except for one scenario, which publishes its event through the `EventGateway`. A `ConfigurationEnhancer` bean wraps
the engine in the class with `registerDecorator(EventStorageEngine.class, 0, ...)`. A handler that loads one or two
entities sends the competing command on another thread and waits for its end before it appends.

Without the class, each of the five scenarios ends in the rejection. With it:

| Scenario                                       | 5.4.3 and `main`                | `main` with the fix below |
| ---------------------------------------------- | ------------------------------- | ------------------------- |
| `OpenAccount` twice with the same id           | `UnsupportedOperationException` | rejection                 |
| a second event of an account, no entity loaded | `UnsupportedOperationException` | rejection                 |
| the same event, through the `EventGateway`     | `UnsupportedOperationException` | rejection                 |
| `Transfer`, which loads two entities           | `IllegalStateException`         | rejection                 |
| a command that loads one entity                | rejection with the event        | rejection with the event  |

## Root cause

`diagnose` builds the condition of its lookup from `condition.consistencyMarker().position()`
([line 108 at 5.4.3][diagnose], [line 114 on `main`][diagnose-main]). Two markers have no such position and throw:

- `INFINITY`, the marker of an append without a condition ([line 80][infinity]), such as that of a command handler that
  loads no entity. An aggregate-based engine rejects such an append too, because it then numbers the events of the
  aggregate from 0 again, and that number is taken.
- The marker of an aggregate-based engine when it holds the positions of more than one aggregate
  ([line 121][aggregate]).

The Javadoc of `diagnose` promises the original rejection when the lookup fails. At `04b3deade8` only a failure of the
read is handled, though, and `position()` throws before the read starts.

That the in-memory engine and the DCB engine of the Axon Server connector are not affected was read in the code and not
run. Their markers have one position, `ORIGIN` included, and they reject nothing at `INFINITY`: the in-memory engine
skips its check ([line 205][in-memory]), and the connector sends `Long.MAX_VALUE`, which no event lies beyond
([line 52][global-index]).

AxonIQ/AxonFramework#5423, the fix of UP-0002, did not cause the defect. The test, then still without the scenario of
`OpenAccount`, gave the same results on `main` with the class as it was before #5423. The fix does make the defect reach
more users, which was read in the code and not run. The aggregate-based engine of the Axon Server connector 5.4.3
delivers the rejection wrapped in a `CompletionException` ([lines 157 to 159][connector]). The class of 5.4.3 does not
recognise it and passes it on intact. Since #5423 the class finds it in the cause chain and loses it in the two cases.
So the users of that engine would have met the defect from Axon Framework 5.5.0 on, the milestone of #5423, if #5450 had
not fixed it for the same release (section Removal criteria).

[diagnose]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.3/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConflictDiagnosingEventStorageEngine.java#L108
[diagnose-main]: https://github.com/AxonIQ/AxonFramework/blob/04b3deade845da077c82f90db3c02c6f1216dd80/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConflictDiagnosingEventStorageEngine.java#L114
[infinity]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.3/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConsistencyMarkers.java#L80
[aggregate]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.3/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AggregateBasedConsistencyMarker.java#L121
[in-memory]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.3/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/inmemory/InMemoryEventStorageEngine.java#L205
[global-index]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.3/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/GlobalIndexConsistencyMarker.java#L52
[connector]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.3/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/event/AggregateBasedAxonServerEventStorageEngine.java#L157-L159

### Proven fix

The fix creates the condition inside the future whose failure is already handled. The three existing tests of the class
pass with it on `main` at `04b3deade8`.

The diff proves the cause. The fix that Axon Framework took is another one (section Removal criteria).

```diff
--- a/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConflictDiagnosingEventStorageEngine.java
+++ b/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/ConflictDiagnosingEventStorageEngine.java
@@ -110,13 +110,14 @@
         }
         AppendEventsTransactionRejectedException rejection = found.get();

-        SourcingCondition sourcingCondition =
-                SourcingCondition.conditionFor(condition.consistencyMarker().position(), condition.criteria());
-
-        return delegate.source(sourcingCondition, context)
-                       .filter(entry -> !(entry.message() instanceof TerminalEventMessage))
-                       .first()
-                       .asCompletableFuture()
+        // Not every marker has a single position, so creating the condition is part of the best-effort lookup.
+        return CompletableFuture.completedFuture(condition.consistencyMarker())
+                       .thenApply(marker -> SourcingCondition.conditionFor(marker.position(), condition.criteria()))
+                       .thenCompose(sourcingCondition ->
+                                            delegate.source(sourcingCondition, context)
+                                                    .filter(entry -> !(entry.message() instanceof TerminalEventMessage))
+                                                    .first()
+                                                    .asCompletableFuture())
                        .handle((entry, sourcingError) -> sourcingError == null
                                 ? rejection.withConflictingEvent(entry == null ? null : entry.message())
                                 : rejection)
```

## Workaround

None, and none is needed (section Symptom). No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moves to `fixed-upstream` when an Axon Framework release gives
the rejection in both cases.

The first release with the fix is 5.5.0-RC1 of 2026-12-31; 5.4.4 does not contain it. The pull request
[AxonIQ/AxonFramework#5450](https://github.com/AxonIQ/AxonFramework/pull/5450) of the contributor `ducnt3` keeps the
original rejection when the marker has no single position, with a test for each of the two cases. `smcvb` merged it on
2026-12-30 as `d38c9eaba617611e37e41b562668e34041cd27ae`. The steps of the issue ran on 2027-01-01 against both releases,
with the JPA event store on H2: in 5.5.0-RC1 both cases end in the rejection, and 5.4.4 loses it as 5.4.3 does.

## How to verify removal

Run the steps of the issue on that release, with the class registered: both cases end in an
`AppendEventsTransactionRejectedException`.

## Prior reports

All searches ran on 2026-12-30. Before the publication, `gh search issues --include-prs` searched the issues and pull
requests of `AxonIQ/AxonFramework` for `ConflictDiagnosingEventStorageEngine`, `"contains multiple positions"`,
`AggregateBasedConsistencyMarker position` and `conflict diagnosing IllegalStateException`. The discussions were
searched for the class name, and the Axoniq forum for the class name and
`ConsistencyMarker contains multiple positions`. Right before the publication the first query ran again and gave the
same five issues and pull requests. None of the hits reports this defect:

- [AxonIQ/AxonFramework#5327](https://github.com/AxonIQ/AxonFramework/issues/5327) and its fix
  [#5423](https://github.com/AxonIQ/AxonFramework/pull/5423): the class did not find a wrapped rejection (UP-0002).
- [AxonIQ/AxonFramework#5326](https://github.com/AxonIQ/AxonFramework/issues/5326) and
  [#5338](https://github.com/AxonIQ/AxonFramework/pull/5338): an observer of appends, whose texts name the class
  (UP-0001).
- [AxonIQ/AxonFramework#4964](https://github.com/AxonIQ/AxonFramework/pull/4964): the pull request that added the class.
- [Forum topic 6872](https://discuss.axoniq.io/t/6872): the event behind a rejection can be unreadable right after it
  (UP-0015).

None of these queries named the exception of the first case. So the same places were searched again while this record
was written, for `"Not yet implemented"`, `InfinityConsistencyMarker` and `AggregateBasedConsistencyMarker`. Apart from
the published issue no hit reports this defect, but two issues bear on the two cases:

- [AxonIQ/AxonFramework#4828](https://github.com/AxonIQ/AxonFramework/issues/4828), closed as not planned: the JPA
  engine rejects an append without a condition. `smcvb`
  [answered on 2026-08-07](https://github.com/AxonIQ/AxonFramework/issues/4828#issuecomment-5218681283) that this is
  intended, because the store has to protect the boundary of an aggregate. So the rejection in the first case is right,
  and the defect is only that it gets lost.
- [AxonIQ/AxonFramework#4815](https://github.com/AxonIQ/AxonFramework/issues/4815), first reported in
  [forum topic 6760](https://discuss.axoniq.io/t/6760) and fixed in 5.3.1: a command that loads two entities failed on
  the JPA engine before its append. Since that fix it gets as far as the second case.

## Upstream issue draft

Published at 10:27:34Z on 2026-12-30 as
[AxonIQ/AxonFramework#5446](https://github.com/AxonIQ/AxonFramework/issues/5446) after the author's approval. The text
below is the published one, read from GitHub on that day, with spaces in place of the tabs before `at`. The issue type
Bug was sent with it through the API, and GitHub dropped it.

State read on 2026-12-31: closed as completed by the merge of #5450 (section Removal criteria). `smcvb` called it
["an edge case, but true nonetheless"](https://github.com/AxonIQ/AxonFramework/issues/5446#issuecomment-8223240025).

Title: `ConflictDiagnosingEventStorageEngine` can lose the append rejection

<!-- prettier-ignore -->
````markdown
I reported a problem with this class before, in #5327, and it has been fixed since. In the review of #5338 MateuszNaKodach mentioned the class again, so I took another careful look at it and noticed one more problem.

Its `diagnose` method calls `condition.consistencyMarker().position()`, which can throw an exception, and nothing handles it. The caller then gets that exception instead of the append rejection. Below are two cases in which this happens.

### Basic information

* Axon Framework version: 5.4.3 and `main` (5.5.0-SNAPSHOT)
* JDK version: 21
* Complete executable reproducer if available (e.g. GitHub Repo): N/A, the code is below

### Steps to reproduce

Use Spring Boot with the JPA event store, and register `ConflictDiagnosingEventStorageEngine` as a decorator of the `EventStorageEngine`. `Account` is an event-sourced entity, and all events below are tagged with the id of their account.

**Case 1: the command loads no entity**

```java
@CommandHandler
void handle(OpenAccount command, EventAppender appender) {
    appender.append(new AccountOpened(command.id()));
}
```

Send `OpenAccount` twice with the same id.

**Case 2: the command loads two entities**

```java
@CommandHandler
void handle(Transfer command,
            @InjectEntity(idProperty = "from") Account from,
            @InjectEntity(idProperty = "to") Account to,
            EventAppender appender) {
    appender.append(new Withdrawn(command.from()), new Deposited(command.to()));
}
```

Send a `Transfer` between two accounts that already have events. After the handler loaded both accounts, and before its events are appended, let another command append an event to one of them.

### Expected behaviour

In both cases the event store rejects the append, and the command fails with an `AppendEventsTransactionRejectedException`, as it does without `ConflictDiagnosingEventStorageEngine`. The comment on `diagnose` says that the original rejection is thrown when the conflicting event cannot be looked up.

### Actual behaviour

The command fails with the exception from `position()`, which does not mention a conflict. Code that catches the rejection, for example to send the command again, no longer recognises it.

Case 1, on `main`:

```
java.lang.UnsupportedOperationException: Not yet implemented
    at org.axonframework.eventsourcing.eventstore.ConsistencyMarkers$InfinityConsistencyMarker.position(ConsistencyMarkers.java:80)
    at org.axonframework.eventsourcing.eventstore.ConflictDiagnosingEventStorageEngine.diagnose(ConflictDiagnosingEventStorageEngine.java:114)
```

Case 2, on `main`:

```
java.lang.IllegalStateException: ConsistencyMarker contains multiple positions, unable to convert to single position: AggregateBasedConsistencyMarker{aggregatePositions={b=1, a=1}}
    at org.axonframework.eventsourcing.eventstore.AggregateBasedConsistencyMarker.position(AggregateBasedConsistencyMarker.java:121)
    at org.axonframework.eventsourcing.eventstore.ConflictDiagnosingEventStorageEngine.diagnose(ConflictDiagnosingEventStorageEngine.java:114)
```

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Reviews and approval

The reviews of 2026-12-30 read an earlier text. It showed the case with two entities and gave the other case one
paragraph.

- **Fact pass of a fresh Claude agent on Opus:** no HIGH finding, one MEDIUM on the affected engines and five LOW. The
  published text names only the JPA event store, which the test ran.
- **Fact pass of Codex:** one HIGH finding asked for the exact timing of the competing command. It was declined, because
  the steps say when the other command appends its event. Three MEDIUM findings asked for a narrower scope, for more on
  the case without an entity and for a title that covers both cases. The published text does all three. Three LOW
  findings asked to shorten the impact but keep the workaround, to label the excerpts, attach the full test and trim the
  closing, and to move the offer of a fix and the line on the approval out of Actual behaviour.
- **Reader pass of both:** each lost the thread at the paragraph on the case without an entity. That case is now case 1,
  with its own code and output.

The published text takes the LOW findings of both fact passes, with four exceptions, all from Codex:

- It does not name the workaround. Expected behaviour already says that the rejection arrives without the class.
- It does not label the code and the traces as excerpts. The steps say what the code leaves out, and the frames show the
  failing call.
- It attaches no full test. The steps and the code show both cases.
- The line on the approval still ends the text, because ADR-0030 asks for it there.

The published text is the author's rework of the reviewed one. No independent reviewer read it, which the author knew
when approving it.
