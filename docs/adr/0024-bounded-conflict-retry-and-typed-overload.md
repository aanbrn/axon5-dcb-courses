---
status: "accepted"
date: "2026-12-01"
decision-makers: ["repository author (decisions D-33 and D-34 of phase 03)"]
---

# ADR-0024: Conflicts are retried on the handling side with capped full jitter, and exhaustion is a typed overload

## Context and Problem Statement

### Coming from aggregates

Forty students press Subscribe on the same course at the same moment, and only ten seats are left. When the dust
settles there must be exactly ten subscriptions. Each of the thirty who lost must get a clear answer, not a raw error
from the event store.

With aggregates, the course is one aggregate with one stream of events. All forty commands load it in the same state,
and each tries to add the next event after the same version number. The store accepts one and refuses the other
thirty-nine, which are retried, so the seat count is protected. The price is that the whole course is one unit of
locking: any other change to that course, such as correcting its title, collides in the same way even though it cannot
affect the seats. The rule that a student takes at most three courses is worse off. It lives in the student aggregate,
and a subscription changes the course's stream, not the student's, so nothing makes two subscriptions of one student
collide. A student who subscribes to two courses at the same moment can end up over the limit. Teams then add a saga
that checks afterwards and undoes the extra subscription, so the system shows for a while a state that breaks the rule.

Here a command is refused only when something it actually read has changed. Each subscription reads the facts that its
decision depends on: the seats taken in this course and the courses this student already holds. Two commands collide
only if one of them wrote a fact that the other read. The forty students for one course do collide, and so do two
subscriptions of one student at the same moment, but a subscription of another student to another course waits for
nobody. A command that loses the race is not failed at once. It reads the facts again and decides again, so the first
ten get their seats and the others now find the course full. Retrying has to stop somewhere. Each retry waits a short
random time that grows with the attempt number, so that the contenders do not collide again in step, and a command gives
up after a fixed number of attempts. When the attempts run out, the caller gets a clear "too busy, try again" answer. It
never gets an overbooked course and never a raw error of the event store.

### In this project

A DCB decision that loses a race to a concurrent decision on the same data is rejected by the event store, and the only
correct reaction is to decide again on fresh events. SUBS-07 and success criterion 2 of phase 3 ask that a burst of
concurrent subscriptions ends with exactly as many subscriptions as the course has seats and with no infrastructure
error reaching a caller. The concern WR-01 recorded in `STATE.md` named two defects of the spike code: a fixed number of
attempts and an exponential back-off with no cap and no jitter.

Two facts shape the design:

- A conflict from Axon Server is recognised by its type only on the handling side. After the Axon Server hop the
  dispatcher sees a `CommandExecutionException` that carries the error code AXONIQ-4005 and the text of the original
  failure, and the type `AppendEventsTransactionRejectedException` is gone
  ([UP-0003](../upstream/0003-remote-conflict-classification.md)). The maintainers made this deliberate, because the
  exception class may be missing on the dispatching instance. A dispatch-side policy can still recognise the conflict by
  that text, as the maintainers suggested: in an experiment on 2026-11-28 with Axon Framework and Axoniq Framework 5.4.2
  and Axon Server 2026.1.8, it recognised every conflict and retried it within the bound, with the same attempt
  behaviour as the handling-side retry.
- A retry has to dispatch the command again, which sources fresh events and builds a new append condition. Repeating the
  append with the old condition cannot succeed, because the condition is bound to the old consistency marker.

When the retries run out, the caller needs an answer that says "too busy, try again", and that is neither a business
rejection nor the raw error of the store.

## Decision Drivers

- The bound and the delays are configuration with defaults, and the defaults are derived and measured, not guessed.
- Contenders of one race back off apart instead of colliding again in lock step.
- No unbounded delay: the back-off has a cap, and the shift cannot overflow.
- Exhaustion is a typed, transient error that a caller can recognise after the Axon Server hop.
- Success criterion 1 of phase 3 reads that business rejections are typed results only, so overload must not be one.
- A break caused by an Axon update must fail loudly in a test.

## Considered Options

- A retry on the handling side, with capped full jitter within a configurable bound, and a typed
  `CommandOverloadedException` on exhaustion (chosen).
- Axon's retry on the dispatch side, through a `RetryScheduler` component, which decorates the command bus at
  `Int.MIN_VALUE + 1000`.
- The same dispatch-side retry with a policy that recognises a conflict by the text of the failure message, as the
  maintainers suggested.
- Axon's `ExponentialBackOffRetryPolicy` as the delay.
- The raw store exception for the caller.
- A business rejection for overload.

## Decision Outcome

Chosen option: "a handling-side retry with capped full jitter and a typed overload", because it is the only placement
that sees the typed conflict, and because it gives the callers a category of failure of its own.

- **Placement.** A `RetryingCommandBus` is registered as a decorator of the command bus at `Int.MIN_VALUE + 10`
  (`CONFLICT_RETRY_DECORATION_ORDER`). That is below the `DistributedCommandBus` (`Int.MIN_VALUE + 50`), so the retry
  wraps the local handling segment and sees the real `AppendEventsTransactionRejectedException`. No `RetryScheduler`
  component is registered, because Axon would then add its own dispatch-side retry on top. Retried dispatches carry the
  same command message, so a retry keeps the command id and the idempotency key of
  [ADR-0021](0021-idempotency-keys-inside-the-decision.md).
- **The delay.** `FullJitterRetryPolicy` draws the delay before retry n uniformly from `[0, min(cap, base * 2^n)]`
  milliseconds. The ceiling is computed with a division guard, so `base * 2^n` is never formed and cannot overflow. The
  random source can be replaced in tests, and the default looks up the `ThreadLocalRandom` of the current thread on
  every draw, because the retries run on executor threads.
- **The bound and its defaults (D-33).** `ConflictRetryProperties` binds `courses.command.retry.base`, `cap` and
  `max-retries` with the defaults 5 ms, 250 ms and 25. The policy is
  `MaxAttemptsPolicy(FilteringRetryPolicy( FullJitterRetryPolicy))`, so a command is dispatched at most 26 times and the
  filter retries only a failure that has a conflict in its cause chain. An invalid combination fails when the properties
  bind, so a misconfigured service stops at startup.
- **How the defaults were derived.** The conflicts of a command are bounded by the commits that land on its criteria
  while it retries. In a race for the last seats that is at most `min(contenders - 1, capacity)`, because a rejection
  appends nothing and so cannot conflict with anyone. 25 retries leave a wide margin over that bound for a 40-way race
  at a capacity of 10, and with the cap of 250 ms the worst-case wait stays near six seconds.
- **How they were measured.** Plan 03-17 ran the 40-way race on Axon Server 2026.1.8 five times at the default bound.
  The maximum attempt of any command was 7, 7, 8, 7 and 8 against the limit of 26, with 191 to 217 recorded conflicts
  per run and no exception in any result. The defaults leave more than a threefold margin over the slowest command seen.
- **The typed overload (D-34).** `OverloadTranslatingRetryScheduler` maps an exhausted conflict to
  `CommandOverloadedException`, built from the attempt count without a cause. It extends `HandlerExecutionException`,
  the base of `CommandExecutionException` that carries the details, because the constructors of
  `CommandExecutionException` require a cause ([UP-0018](../upstream/0018-command-execution-exception-nullable-cause.md)).
  The details are `CommandOverloaded(attempts)` with the constant code `command-overloaded`. On the dispatcher the
  connector rebuilds it as a `CommandExecutionException` with the same details, so a caller reads
  `getDetails(CommandOverloaded::class.java)`. Its message names the number of attempts only, and it is the only text
  that crosses the Axon Server hop. With nothing non-transient on its chain, and not being an `AxonNonTransientException`
  itself, Axon Server reports it as transient (AXONIQ-4002). The scheduler logs the store's exception at `WARNING`, and
  the decision record of the attempt records the conflict, so the store failure never leaves the service.
- **Shutdown lets scheduled retries run.** The retries run on a pool of four daemon threads that the Axon configuration
  owns and closes in its shutdown phase. Axon completes the result of a retried command only when the retry task runs,
  so a task that is dropped leaves the caller waiting for good. `close` therefore calls `shutdown` and waits up to ten
  seconds, far above the longest delay of 250 ms, so that the delayed retries that are already scheduled run, and only
  then drops what is left. A retry that conflicts again during that wait cannot schedule another one, and its caller
  gets the rejection of the pool as a failure instead of a hang.
- **Not a business rejection.** The code `command-overloaded` is not a `RejectionCode`: no result type declares it and
  no rule of the domain produces it, so business rejections stay typed results only. The BFF maps the overload to 503
  with `Retry-After` in Phase 5, and an idempotency key makes the client's own retry safe.
- **Relation to UP-0003.** The handling-side placement is the workaround for UP-0003, and a marker
  `// UPSTREAM: UP-0003` sits in `ConflictRetry.kt` and in the registration of the enhancer. It refines the retry
  sketched in [ADR-0006](0006-decision-record-capture.md), which had a fixed number of attempts and exponential
  back-off. The experiment of 2026-11-28 showed that the dispatch-side retry with a text-matching policy works too, and
  the decorator stays for the two reasons given under the options below: that policy depends on the wording of a
  message, and an overload translated on the dispatching side carries the store's text to the caller.

### Consequences

- Good, because the 40-way race ends with exactly `capacity` subscriptions and no infrastructure error, with a measured
  margin.
- Good, because contenders spread out by jitter, and no delay exceeds the cap.
- Good, because a caller sees a typed, transient overload that it can map and retry, never the store's own exception.
- Good, because the bound is configuration, validated at startup.
- Bad, because the placement depends on the order constant of the `DistributedCommandBus`, an implementation detail of
  Axon, and on the handling instance, not the dispatcher, doing the retry.
- Bad, because under extreme contention a command can wait for about six seconds before it reports overload.
- Bad, because the defaults rest on one load shape, a race for the last seats. A different shape, such as many
  contenders on a hot student, needs its own measurement; the load tests of Phase 9 are the place for it.

### Confirmation

- `FullJitterRetryPolicyTest` states as a property that the delay stays within zero and the capped ceiling for any base,
  cap and failure count, that the ceiling reaches the cap without a shift overflow, that equal seeds give equal delays,
  and that the defaults and the invalid combinations are as above.
- `ConflictRetryTest` drives the real retrying bus over a scripted command bus with a seeded random generator, never
  timing: a command that conflicts on every attempt is dispatched `maxRetries + 1` times and ends in the overload, a
  failure that is not a conflict reaches the caller untranslated after one dispatch, the overload has no cause, holds no
  store text and is not explicitly non-transient, and the enhancer registers the bus with the bound of its properties.
  `CommandOverloadedJsonTest` pins the round trip of the details. `ConflictRetryExecutorTest` pins that closing the
  executor runs a retry that is scheduled but not yet due, and that it then accepts no new one.
- `SubscribeRaceIntegrationTest` holds forty contenders for a capacity of ten at an arrival barrier on a real Axon
  Server and asserts exactly 10 `Subscribed`, 30 `course-full`, 10 stored events, at least one conflict and no
  exception. `OverloadIntegrationTest` repeats the race at a bound of one retry and asserts only results, `course-full`
  rejections and typed overloads after the hop. For every overload, the remote descriptions and the remote message carry
  only the overload message, with no Axon Server conflict text and no store class name on the chain, and the failure is
  transient. `NarrowBoundariesIntegrationTest` adds the absence of false conflicts
  between disjoint decisions.

## Pros and Cons of the Options

### A handling-side retry with capped full jitter and a typed overload (chosen)

- Good, because it sees the typed conflict and re-dispatches the one operation that can succeed.
- Bad, because of the dependency on the order constant and on the workaround status described above.

### Axon's retry on the dispatch side

- Good, because it is Axon's default placement and needs no order constant.
- Bad, because with a policy that checks the exception type it never retries on Axon Server: the conflict reaches the
  dispatcher without its type, so the filter never matches and the loser fails on its first attempt (UP-0003).

### The dispatch-side retry that matches the message text

- Good, because it is the alternative the maintainers suggested and it re-dispatches the command.
- Good, because it works on Axon Server. In the experiment of 2026-11-28 (quick task 261128-9ax, five runs per
  placement against Axon Server 2026.1.8), the policy recognised every conflict, the 40-way race still ended with
  exactly 10 `Subscribed`, 30 `course-full` and no exception, the highest attempt was 7 against 7 or 8 on the handling
  side, and at a bound of one retry no command was dispatched more than twice.
- Bad, because it depends on the wording of a message instead of a type. The matched text is the message of the
  `CommandExecutionException`, which names `AppendEventsTransactionRejectedException` apparently because the handling
  side fails with a wrapper whose message is the text of the conflict, since the typed exception's own message does not
  name the class. A change of that wording or of the wrapping stops the match.
- Bad, because an overload translated on the dispatching side carries the store's text to the caller on its cause
  chain. `OverloadIntegrationTest`, which requires that no cause or message after the hop names
  `AppendEventsTransactionRejectedException`, failed in all five runs, although the details read `CommandOverloaded`.
  These two drawbacks are why the handling-side decorator stays. The repository has not switched to this option, and
  the removal criteria of UP-0003 name the release in which a type or a classification makes it unnecessary.

### `ExponentialBackOffRetryPolicy`

- Good, because it ships with Axon.
- Bad, because it has no jitter and no cap, and it shifts its initial wait left on every failure without a bound, so it
  fails the requirement of D-33.

### The raw store exception for the caller

- Good, because nothing needs translating.
- Bad, because a caller would see an infrastructure type it cannot handle and that tells it nothing about whether to
  retry.

### A business rejection for overload

- Good, because every outcome would be one typed result.
- Bad, because overload is not a rule of the domain. It would blur the catalogue of rejection codes and make the BFF
  treat a transient condition as a refusal.

## More Information

- Decisions D-33 and D-34 of phase 3, and the concern WR-01 of `STATE.md` that they close.
- [UP-0003](../upstream/0003-remote-conflict-classification.md) carries the removal criteria: an Axon or Axoniq
  Framework release in which a dispatch-side retry policy can recognise a DCB conflict that comes from Axon Server
  without matching message text, or in which the framework retries the conflict on the handling side by default. On
  2026-11-24 the upstream issue was open on the 5.8.0 milestone of the Axoniq Framework. When it lands, the decorator
  and its markers go, a `RetryScheduler` component takes over, and the jitter policy and the overload translation move
  with it.
- Revisit the defaults when the load tests of Phase 9 show a contention shape that the last-seat race does not cover.
- The update of 2026-11-28 (quick task 261128-e19) changed no decision. It corrected the Context on where a conflict
  from Axon Server can be retried, after the experiment of quick task 261128-9ax, which UP-0003 describes, had shown
  that a dispatch-side policy that matches the message text retries it, and it recorded why the handling-side decorator
  stays. The author reported the result on AxonIQ/axoniq-framework#811 the same day.
- The update of 2026-11-29 (quick task 261129-ezd) changed no decision. Until then the overload kept the store's
  exception as its cause. The connector 5.4.2 copies the message of every cause into the error it sends and classifies
  the error by the cause chain, so a caller received Axon Server's conflict text. Contrary to the earlier wording of
  this ADR, it also received the non-transient AXONIQ-4005, because the store's exception is an
  `AxonNonTransientException`: `OverloadIntegrationTest`, extended to read the failure after the hop, showed the
  dispatcher-side failure as an `AxonServerNonTransientRemoteCommandHandlingException` whose description ended with
  `ConsistencyConditionException: Consistency condition is not met.`. The overload now has no cause, so it crosses as
  transient AXONIQ-4002 with its own message only. The update closes T-03-10 of the phase 3 security register. The
  decision (handling-side retry, typed transient overload) is unchanged.
- The update of 2026-11-30 (plan 03-26, UAT gap G-03-20) changed no decision. It added the subsection Coming from
  aggregates to the Context for readers who move from aggregates to DCB. The full comparison per scenario follows with
  DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-01 (plan 03-31, UAT gap G-03-116) changed no decision. It rewrote the subsection Coming from
  aggregates as a scenario for a reader who knows aggregates and not DCB, moved it to the start of the Context and put
  the rest of the Context, unchanged, under In this project. Diagrams, code and the comparison across scenarios follow
  with DOC-07 and DOC-08 in Phase 13.
