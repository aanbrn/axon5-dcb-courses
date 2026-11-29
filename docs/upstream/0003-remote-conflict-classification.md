---
id: "UP-0003"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: true
upstream: ["https://github.com/AxonIQ/axoniq-framework/issues/811"]
reported: "2026-11-23"
updated: "2026-11-29"
---

# UP-0003: A dispatch-side retry sees a DCB conflict from Axon Server only as message text

## Symptom

A command whose conditional append is rejected by the DCB check must run again on fresh events, so the conflict has to
be retried. With Axon's own retry placement it is never retried over Axon Server. The dispatcher receives a
`CommandExecutionException` whose cause is an `AxonServerNonTransientRemoteCommandHandlingException` with error code
AXONIQ-4005, carrying only the message text of the original failure. The type `AppendEventsTransactionRejectedException`
is gone, so a `FilteringRetryPolicy` that checks the exception type in the cause chain never matches, and the losing
command fails on its first attempt. Only the message text still names the original exception, so a dispatch-side policy
can recognise the conflict by matching that text, as the maintainers suggest (see Workaround), but not by type.

Observed with Axon Framework 5.4.2 and Axoniq Framework 5.4.2 against Axon Server 2026.1.8, even when the command
handler runs in the same JVM as the dispatcher, because command results and failures cross the wire in every case.

## Minimal reproduction

1. Build an application on the Axon Server connector with a DCB context and a command handler that sources a tag
   criterion and appends an event with that tag.
2. Register a `RetryScheduler` component whose policy retries a failure only when
   `generateSequence(failure) { it.cause }.any { it is AppendEventsTransactionRejectedException }` holds. Axon then
   decorates the command bus with `RetryingCommandBus` at its default order `Int.MIN_VALUE + 1000`, the dispatching
   side.
3. Send 12 commands concurrently from a thread pool against the same tag so that appends conflict.
4. A losing command fails without a retry. Its failure is `CommandExecutionException` with the cause
   `AxonServerNonTransientRemoteCommandHandlingException` (AXONIQ-4005), and no
   `AppendEventsTransactionRejectedException` in the cause chain.

## Root cause

The connector converts the error code of a failed remote command into an exception without the original type. A
non-transient command error becomes `CommandExecutionException(message, AxonServerNonTransientRemoteCommandHandlingException(code, message), details, ...)`
([lines 162-168][factory]), so only the message and the application-specific `details` survive. The retry decorator
sits at `DECORATION_ORDER = Integer.MIN_VALUE + 1000` ([line 57][retrying]), outside the distributed command bus, and
therefore sees only this converted failure. On the handling side, below the distributed bus, the same failure is still
the typed `AppendEventsTransactionRejectedException`, which extends `AxonNonTransientException` and is for that reason
never retried by a plain policy.

According to the maintainer response, both behaviours are deliberate. The connector keeps the original type out of the
dispatcher's failure because the exception class may be absent on the dispatching instance
([documentation](https://docs.axoniq.io/axon-framework-reference/5.4/messaging-concepts/exception-handling/#_exception_handling_in_distributed_scenarios)).
`AppendEventsTransactionRejectedException` is non-transient on purpose: a retry of the append with the same
`AppendCondition` cannot succeed, because the condition is bound to the old consistency marker. Only dispatching the
command again, which sources fresh events and builds a new condition, is retryable.

[factory]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionFactory.java#L162-L168
[retrying]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/retry/RetryingCommandBus.java#L57

## Workaround

A `RetryingCommandBus` registered as a `CommandBus` decorator at `Int.MIN_VALUE + 10`, below the distributed command
bus (`Int.MIN_VALUE + 50`), so that it wraps the local handling segment and sees the typed exception. Its policy is a
`FilteringRetryPolicy` over the cause chain, bounded by `MaxAttemptsPolicy` (`courses.command.retry.max-retries`) and
spaced by capped full-jitter back-off (`courses.command.retry.base` and `cap`), so that contenders of one race back off
apart. When the retries run out, an `OverloadTranslatingRetryScheduler` logs the store's
`AppendEventsTransactionRejectedException` and replaces it with a `CommandOverloadedException` that carries no cause and
whose details are `CommandOverloaded`, so that the dispatcher gets a typed, transient error and none of the store's
text. The class extends `HandlerExecutionException`, because `CommandExecutionException` requires a cause
([UP-0018](0018-command-execution-exception-nullable-cause.md)). [UP-0019](0019-remote-error-copies-cause-chain.md)
records why a cause would carry the store's text and the non-transient code. No `RetryScheduler` component is
registered, because that would add Axon's own dispatch-side retry on top.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`: the decoration
  order, the scheduler and the overload translation.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicy.kt` and
  `ConflictRetryProperties.kt`: the back-off and its settings.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`: the
  registration of the retrying command bus.

The maintainers suggest an alternative: a dispatch-side `RetryPolicy`, registered through the `RetryScheduler` component
at Axon's default placement, that retries a `CommandExecutionException` whose message contains
`AppendEventsTransactionRejectedException`. It re-dispatches the command, which is the retryable operation, but it
matches text rather than a type.

On 2026-11-28 an experiment tried it against Axon Server 2026.1.8 in the concurrent integration tests, five runs per
placement. The decorator was removed and a `RetryScheduler` component registered with the same bound, jitter and overload
translation, and a policy that retries a failure only when it is a `CommandExecutionException` whose message contains
`AppendEventsTransactionRejectedException`. Every conflict the policy saw matched, and every conflicting command was
dispatched again: the 40-way race still ended with exactly 10 `Subscribed` and 30 `course-full` and no exception in all
five runs, with a highest attempt of 7 against 7 or 8 on the handling side, and a similar attempt distribution. At a bound
of one retry no command was dispatched more than twice, as on the handling side. The text matched is the message
`org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException: CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.`
of the `CommandExecutionException`, and it appears there apparently because the handler fails with a wrapper whose
message is the text of the conflict, since the typed exception's own message does not contain the class name. Two
things differ. The overload that a caller receives when the retries run out carries the store's exception on its cause
chain, so `OverloadIntegrationTest`, which expects no store text anywhere in the chain, failed in all five runs, although
the details read `CommandOverloaded`. Axon's default placement also sends every retry through the interceptor chain and
over the wire again, which the handling-side placement avoids. The repository has not switched, and the handling-side
decorator above remains the workaround in the code.

## Removal criteria

An Axon or Axoniq Framework release in which a dispatch-side retry policy can recognise a DCB conflict that comes from
Axon Server without matching message text: for example the remote failure carries a classification of the original
exception, such as an enumeration of Axon's own exceptions in the `details` of `HandlerExecutionException` (the
maintainer sees merit in this, as an Axon Framework change rather than an Axoniq Framework one), or the framework
retries `AppendEventsTransactionRejectedException` on the handling side by default. The release notes or the changed
exception mapping show it.

The message-text match available on 5.4.2 does not meet the criterion, because it depends on the wording of a message.
The issue is on the Axoniq Framework 5.8.0 milestone (on 2026-11-24), but the proposed classification would land in
Axon Framework, so check the release notes of both.

## How to verify removal

Delete the `Int.MIN_VALUE + 10` decorator and both markers, register a `RetryScheduler` component whose policy filters
on the new classification, and run
`mise x -- ./gradlew :command-service:integrationTest --tests '*DecisionCaptureIntegrationTest*'`. The concurrent test
still ends with exactly one `Created` and 11 `Rejected(course-name-taken)`, and every attempt above 1 follows a
conflict of the same command.

## Upstream issue draft

Target: `AxonIQ/axoniq-framework`, where the connector converts the remote error, as an enhancement request. Published as https://github.com/AxonIQ/axoniq-framework/issues/811 on 2026-11-23.

Maintainer response on 2026-11-23 ([comment](https://github.com/AxonIQ/axoniq-framework/issues/811#issuecomment-7105790165)):
a direct type check is not possible on the dispatching side, but a `RetryPolicy` can check that the message of the
received `CommandExecutionException` contains `AppendEventsTransactionRejectedException`. The type is not sent, because
the exception class may be missing on the dispatching instance. The rejection is deliberately non-transient, and only
the dispatch of the command is retryable. A retry-oriented enumeration in the `details` of `HandlerExecutionException`
has merit, but it would be an Axon Framework pull request, not an Axoniq Framework concern.

Status on 2026-11-24: open, milestone "Release 5.8.0", label "Priority 3: Could".

Author reply on 2026-11-28 ([comment](https://github.com/AxonIQ/axoniq-framework/issues/811#issuecomment-7231919104)),
after the experiment described under Workaround: the message-validation approach works against Axon Server 2026.1.8
with Axon Framework and Axoniq Framework 5.4.2. Every conflict was recognised and retried, also in the 40-way race, and
the attempt counts matched the handling-side retry; the reply quotes the matched message verbatim. The author is
unblocked, still prefers not to depend on the wording, supports the retry-oriented classification in the `details` of
`HandlerExecutionException`, and offered to look into an Axon Framework pull request for it, asking whether to open an
Axon Framework issue first to agree on the shape of the enumeration.

Status on 2026-11-28: open, waiting for the maintainer's answer on the Axon Framework issue.

### A dispatch-side retry cannot recognise a DCB conflict that arrives from Axon Server

#### Environment and versions

- Product and version: Axoniq Framework 5.4.2 (`axon-server-connector`), Axon Framework 5.4.2
- Related products and versions: Axon Server 2026.1.8 (DCB context)
- JDK, operating system and build tool: Temurin 25, Linux and macOS, Gradle 9.9.2

#### Steps to reproduce

1. Use the Axon Server connector with a DCB context and a command handler that sources a tag criterion and appends an
   event with that tag.
2. Register a `RetryScheduler` whose policy retries only failures that have an `AppendEventsTransactionRejectedException`
   in their cause chain.
3. Send concurrent commands against the same tag so that appends conflict.

#### Expected behavior

The conflicting command is retried: a DCB conflict is the textbook case for running a decision again on fresh events.

#### Actual behavior

The losing command fails on its first attempt. The dispatcher sees
`CommandExecutionException` caused by `AxonServerNonTransientRemoteCommandHandlingException` (AXONIQ-4005) with the
message text of the original failure, and no `AppendEventsTransactionRejectedException` in the cause chain, so the
policy never matches.

#### Minimal reproduction

```kotlin
val policy = FilteringRetryPolicy(ExponentialBackOffRetryPolicy(5)) { failure ->
    generateSequence(failure) { it.cause }.any { it is AppendEventsTransactionRejectedException }
}
// Register AsyncRetryScheduler(MaxAttemptsPolicy(policy, 10), executor) as the RetryScheduler component, send
// concurrent commands that conflict, and print the failure of a loser: CommandExecutionException caused by
// AxonServerNonTransientRemoteCommandHandlingException, never the typed rejection.
```

#### Analysis

`ExceptionFactory` converts the error code to `CommandExecutionException` with an
`AxonServerNonTransientRemoteCommandHandlingException`
([source](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionFactory.java#L162-L168)),
which keeps no type information, and `RetryingCommandBus` is decorated at `Integer.MIN_VALUE + 1000`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/retry/RetryingCommandBus.java#L57)),
the dispatching side.

#### Proposed fix

Let a remote command failure carry the type or a classification of the original exception, so that a `RetryPolicy`
can filter on it on the dispatching side, or document handling-side placement of `RetryingCommandBus` as the way to
retry DCB conflicts. Either way, a short section in the reference guide on retrying DCB conflicts would help.
