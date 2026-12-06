---
id: "UP-0003"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: true
upstream: ["https://github.com/AxonIQ/axoniq-framework/issues/811"]
reported: "2026-11-23"
updated: "2026-12-06"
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

## The handler side: the connector sends the whole cause chain

When a command handler fails, the Axon Server connector builds the error it sends to the dispatcher from the whole cause
chain of the thrown exception. It copies the message of the exception and of every cause into `ErrorMessage.details`,
and on the dispatching side those details become the description of the remote exception. It also picks the error code
by walking the chain: AXONIQ-4005 (non-transient) when any cause is an `AxonNonTransientException`, AXONIQ-4002
(transient) otherwise. A handler that wraps a failure in a typed exception therefore sends the text of the wrapped
failure and, if that failure is non-transient, a non-transient code, whatever the typed exception says about itself.
Query responses take the same path, and subscription-query updates copy the cause messages the same way. This is the
handling side of the same hop: #811 shows the same AXONIQ-4005 with the original message text. The message match
described under Workaround reads the top-level message of the dispatched `CommandExecutionException`, which the
connector takes from the handler's own top exception, so it depends on the connector sending exception text across the
hop, not on the copying of cause messages into the details.

The impact here is the typed overload of [ADR-0024](../adr/0024-bounded-conflict-retry-and-typed-overload.md), which
must be a transient error with no store text (T-03-10). Until quick task 261129-ezd the overload kept the store's
`AppendEventsTransactionRejectedException` as its cause. `OverloadIntegrationTest`, extended to read the failure after
the hop, observed against Axon Server 2026.1.8 that the dispatcher received an
`AxonServerNonTransientRemoteCommandHandlingException` with code AXONIQ-4005 whose description ended with
`ConsistencyConditionException: Consistency condition is not met.`, as the ADR-0024 update of 2026-11-29 records. The
overload now has no cause, so the probe below shows both outcomes. Observed with Axoniq Framework 5.4.2
(`axon-server-connector`) and Axon Framework 5.4.2.

The probe calls the connector's own conversion on both sides of the hop without a server. `CommandConverter` and
`ExceptionConverter` are `@Internal` and are called directly only to show the conversion without a server. The handler's
exception is a `HandlerExecutionException` subclass with the details `CommandOverloaded`, once with the store's
`AppendEventsTransactionRejectedException` as its cause and once without a cause. The store message is the one the store
exception carried against Axon Server 2026.1.8.

```java
import io.axoniq.axonserver.grpc.command.CommandResponse;
import io.axoniq.framework.axonserver.connector.command.CommandConverter;
import io.axoniq.framework.axonserver.connector.shared.ExceptionConverter;
import org.axonframework.common.ExceptionUtils;
import org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException;
import org.axonframework.messaging.core.HandlerExecutionException;

public class CauseChainProbe {

    static class Typed extends HandlerExecutionException {

        Typed(String message, Throwable cause) {
            super(message, cause, "CommandOverloaded");
        }
    }

    public static void main(String[] args) {
        var store = new AppendEventsTransactionRejectedException(
                "CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: "
                        + "Consistency condition is not met.");

        CommandResponse withCause = CommandConverter.convertErrorResponse(
                "handler", "request-1", new Typed("Too busy", store), null);
        System.out.println("with cause:    code=" + withCause.getErrorCode());
        System.out.println("with cause:    message=" + withCause.getErrorMessage().getMessage());
        System.out.println("with cause:    details=" + withCause.getErrorMessage().getDetailsList());

        CommandResponse withoutCause = CommandConverter.convertErrorResponse(
                "handler", "request-2", new Typed("Too busy", null), null);
        System.out.println("without cause: code=" + withoutCause.getErrorCode());
        System.out.println("without cause: message=" + withoutCause.getErrorMessage().getMessage());
        System.out.println("without cause: details=" + withoutCause.getErrorMessage().getDetailsList());

        var dispatched = ExceptionConverter.convertToAxonException(
                withCause.getErrorCode(), withCause.getErrorMessage(), withCause.getPayload(), null);
        System.out.println("dispatcher:    result=" + dispatched.getClass().getSimpleName());
        System.out.println("dispatcher:    message=" + dispatched.getMessage());
        System.out.println("dispatcher:    cause=" + dispatched.getCause().getClass().getSimpleName());
        System.out.println("dispatcher:    causeMessage=" + dispatched.getCause().getMessage());
        System.out.println("dispatcher:    isExplicitlyNonTransient=" + ExceptionUtils.isExplicitlyNonTransient(dispatched));
    }
}
```

The probe ran on 2026-11-29 with Temurin 25.0.5.1 on macOS (arm64), as a single source file with the JDK source
launcher (`java -cp <jars> CauseChainProbe.java`) and no build tool. The classpath held the binary jars
`io.axoniq.framework:axon-server-connector:5.4.2`, `org.axonframework:axon-messaging:5.4.2`,
`org.axonframework:axon-common:5.4.2`, `org.axonframework:axon-conversion:5.4.2`,
`org.axonframework:axon-eventsourcing:5.4.2`, `org.axonframework:axon-modelling:5.4.2`,
`io.axoniq:axonserver-connector-java:2026.1.1`, `com.google.protobuf:protobuf-java:4.36.2`,
`org.jspecify:jspecify:1.0.0` and `org.slf4j:slf4j-api:2.0.20`. The output of the latest run, described after the block
and without the three SLF4J warnings that no logging provider was found, reads:

```text
with cause:    code=AXONIQ-4005
with cause:    message=Too busy
with cause:    details=[Too busy, CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.]
without cause: code=AXONIQ-4002
without cause: message=Too busy
without cause: details=[Too busy]
dispatcher:    result=CommandExecutionException
dispatcher:    message=Too busy
dispatcher:    cause=AxonServerNonTransientRemoteCommandHandlingException
dispatcher:    causeMessage=An exception was thrown by the remote message handling component: Too busy
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
dispatcher:    isExplicitlyNonTransient=true
```

The probe ran again on 2026-11-30 with Temurin 25.0.5.1 on macOS (arm64), on the same ten jars from the local Gradle
cache and the source file of 2026-11-29; its output, without the three SLF4J warnings, was identical to that of
2026-11-29. Later on 2026-11-30 the probe gained the line that prints the message of the dispatched
`CommandExecutionException` (`dispatched.getMessage()`), which is the message that the match under Workaround reads. It
ran once more with the same JDK and jars, from the source extracted byte for byte from the block above, and the block
above is the output of that run: the new line follows the `result=` line, and every other line is identical to the
earlier runs.

`ExceptionConverter.convertToErrorMessage` takes the error message from the message of the thrown exception, or from its
class name when it has none ([line 90][chain-converter-message]). It adds the message of the exception, or its class
name when it has none, to the details, then does the same for every cause ([lines 94-98][chain-converter]).
`ErrorCode.getCommandExecutionErrorCode` selects AXONIQ-4005 when `ExceptionUtils.isExplicitlyNonTransient` finds an
`AxonNonTransientException` anywhere in the chain ([lines 117-123][chain-error-code];
[`ExceptionUtils` lines 78-81][chain-utils] in Axon Framework). `CommandConverter` uses both when it builds the error
response of a failed command ([lines 277 and 283][chain-command-converter]).

On the dispatching side `ExceptionFactory` rebuilds a `CommandExecutionException` around an
`AxonServer(NonTransient)RemoteCommandHandlingException` by the error code ([lines 154-168][chain-factory]), and that
exception takes the details list as its description ([`AxonServerRemoteCommandHandlingException` line 48][chain-remote]).
Query responses do the same: `ErrorCode.getQueryExecutionErrorCode` ([lines 103-109][chain-error-code-query]) and
`QueryConverter` ([lines 230-231][chain-query-converter]), and subscription-query updates copy the cause messages the
same way (`QueryConverter` [line 364][chain-query-converter-update]), with an error code that the caller passes in.

The reference guide's page on exception handling says that exception class names, stack traces and detailed error
information may not be meaningful to the receiving end. It does not say whether the messages of the causes are sent, so
whether the behaviour is intended is unknown. The message match that the maintainer suggested on #811 for the
dispatching side, as the Workaround section below records, reads the top-level message of the dispatched
`CommandExecutionException`. `ExceptionFactory` takes that message from the error message
([lines 162-168][factory]), and `ExceptionConverter` takes the error message from the handler's top exception (see
above). In the experiment of 2026-11-28 the top-level message carried the conflict's class name and text, apparently
because the handler's top exception is a wrapper whose message is its cause's `toString()`, that is, the class name
followed by the message (an inference, not a measurement; the wrapper was not identified). The same text also reached the message of the remote cause and the exception descriptions, which come
from the copied cause messages. So a connector change that stops sending exception text would remove what the suggested
match reads, while a change limited to the copying of cause messages would affect a match on the remote cause or on the
descriptions, not the match on the top-level message. All the connector and Axon Framework files anchored in this record
are identical on the `main` branches to the tags, as checked on 2026-11-30.

Because the connector sends the chain, `CommandOverloadedException` has no cause, so the connector sends its own message
only and a transient code. It extends `HandlerExecutionException` instead of `CommandExecutionException` because of
[UP-0018](0018-command-execution-exception-nullable-cause.md). `ConflictRetryingCommandBus` logs the store's failure
locally and builds the overload from the attempt count alone; until 2026-12-05 an `OverloadTranslatingRetryScheduler`
did, see [UP-0021](0021-stacked-message-stream-lost-callback.md). The marker sites are listed under Workaround.

The status of 2026-11-30 under Upstream issue draft records that the publication gate of these findings is met. They
were drafted as a comment on #811 at the end of this record and posted there on 2026-11-30; the heading of the draft
names the comment.

[chain-converter-message]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionConverter.java#L90
[chain-converter]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionConverter.java#L94-L98
[chain-error-code]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ErrorCode.java#L117-L123
[chain-error-code-query]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ErrorCode.java#L103-L109
[chain-utils]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/common/src/main/java/org/axonframework/common/ExceptionUtils.java#L78-L81
[chain-command-converter]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/command/CommandConverter.java#L277-L283
[chain-factory]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionFactory.java#L154-L168
[chain-remote]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/api/command/AxonServerRemoteCommandHandlingException.java#L48
[chain-query-converter]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/query/QueryConverter.java#L230-L231
[chain-query-converter-update]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/query/QueryConverter.java#L364

## Workaround

A retrying decorator registered on the `CommandBus` at `Int.MIN_VALUE + 10`, below the distributed command bus
(`Int.MIN_VALUE + 50`), so that it wraps the local handling segment and sees the typed exception. Since 2026-12-05 the
decorator is the project's `ConflictRetryingCommandBus` instead of Axon's `RetryingCommandBus`, which can lose the
result of a retry in Axon Framework 5.4.2 ([UP-0021](0021-stacked-message-stream-lost-callback.md)); the placement, the
policy and the overload are unchanged. Its policy is a `FilteringRetryPolicy` over the cause chain, bounded by
`MaxAttemptsPolicy` (`courses.command.retry.max-retries`) and spaced by capped full-jitter back-off
(`courses.command.retry.base` and `cap`), so that contenders of one race back off apart. When the retries run out, the
decorator logs the store's `AppendEventsTransactionRejectedException` and replaces it with a
`CommandOverloadedException` that carries no cause and whose details are `CommandOverloaded`, so that the dispatcher
gets a typed, transient error and none of the store's text. The class extends `HandlerExecutionException`, because
`CommandExecutionException` requires a cause ([UP-0018](0018-command-execution-exception-nullable-cause.md)). The
section "The handler side: the connector sends the whole cause chain" above records why a cause would carry the store's
text and the non-transient code. No `RetryScheduler` component is registered, because that would add Axon's own
dispatch-side retry on top.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`: the decoration
  order, the policy and the decorator with its overload translation, with two markers: `UPSTREAM: UP-0003` on
  `CONFLICT_RETRY_DECORATION_ORDER` for the retry placement, and `UPSTREAM: UP-0003` on the overload translation of
  `ConflictRetryingCommandBus` (`finalFailure`) for the cause chain.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`: the
  causeless overload, marked for the cause chain, with the `UPSTREAM: UP-0018` marker on the same class covering its
  base class.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicy.kt` and
  `ConflictRetryProperties.kt`: the back-off and its settings.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`: the
  registration of the retrying decorator, with the `UPSTREAM: UP-0003` marker for the retry placement.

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
message is its cause's `toString()`, that is, the class name followed by the message (an inference; the wrapper was not
identified), since the typed exception's own message does not contain the class name. Two things differ. The overload that a caller receives when the retries run out carries the store's exception on its cause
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
The issue is on the Axoniq Framework 5.8.0 milestone (on 2026-11-24, confirmed by the maintainer on 2026-11-30), but the
proposed classification would land in Axon Framework, so check the release notes of both.

That criterion covers the handling-side retry and its two markers. The two cause-chain markers have their own
criterion: an Axoniq Framework release in which the connector builds the remote error from the thrown exception's own
message and transience, or lets the handler control it, shown by the release notes or by `ExceptionConverter` and
`ErrorCode` in the source. The retry-oriented classification named above would also cover the classification half (the
dispatcher could judge a retry from the classification instead of the error code), but not the message half, because
the store's text would still cross the hop (T-03-10). If the reference guide documents instead that the whole chain
crosses, the causeless overload becomes permanent, those two markers stay (ADR-0013, D-45), and the record cannot reach
`workaround-removed` while they remain.

## How to verify removal

Delete the `Int.MIN_VALUE + 10` decorator and its two markers (on `CONFLICT_RETRY_DECORATION_ORDER` in `ConflictRetry.kt`
and in `CommandServiceConfigurationEnhancer.kt`), register a `RetryScheduler` component whose policy filters on the new
classification, and run `mise x -- ./gradlew :command-service:integrationTest --tests '*DecisionCaptureIntegrationTest*'`.
The concurrent test still ends with exactly one `Created` and 11 `Rejected(course-name-taken)`, and every attempt above
1 follows a conflict of the same command.

For the two cause-chain markers, give `CommandOverloadedException` the store failure as its cause again, remove those two
markers, and run
`mise x -- ./gradlew :command-service:integrationTest --tests '*OverloadIntegrationTest' --rerun --console=plain`. The
test must still find no store text on the dispatcher-side chain and a transient classification (AXONIQ-4002).

## Prior reports

The issue [AxonIQ/axoniq-framework#811](https://github.com/AxonIQ/axoniq-framework/issues/811) was published on
2026-11-23. No search for an existing report was recorded at the time: where it ran, with which queries and with which
result are not recorded.

The handler-side findings of the section "The handler side: the connector sends the whole cause chain" were searched for
twice before they went into #811 as a comment on 2026-11-30, instead of into a new issue. The record logs both searches
in the section Upstream issue draft:

- 2026-11-29, on `AxonIQ/axoniq-framework`, issues and pull requests, with the queries `ExceptionConverter`,
  `ErrorMessage details`, `AXONIQ-4005`, `non-transient`, `NonTransient cause`, `error details message cause`,
  `convertToErrorMessage`, `exception message leak` and `CommandExecutionException`, and the list of open pull requests.
  The record lists these queries as the ones to re-run; the results of the first run are not recorded. A separate issue
  drafted on the strength of that day's findings was withdrawn unpublished.
- 2026-11-30, the same repository, issues and pull requests including merged and closed ones, one search per term. Only
  #811 itself matched `AXONIQ-4005`. #326 (merged, the carrying over of the details of `HandlerExecutionException`),
  #323 (closed, fixed by #326), #637 (merged) and #568 (merged) do not change the copying of cause messages or the
  error code selection, and `non-transient` found no relevant hit. `ErrorMessage details`, `NonTransient cause`,
  `error details message cause`, `convertToErrorMessage` and `exception message leak` found nothing, and none of the 22
  open pull requests concerns error conversion. On `AxonIQ/AxonFramework`, `retry classification` found nothing,
  `HandlerExecutionException details` found #4867 and #2796 (both merged) and `RetryPolicy` found #4662 (merged) and
  dependency bumps, none of which adds a retry classification. No issue or pull request for the retry-oriented
  classification exists in either repository, and the timeline of #811 shows no cross-reference.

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

Status on 2026-11-29: still open and waiting for the maintainer's answer on the Axon Framework issue. By author decision
of 2026-11-29 the handler-side findings of the section "The handler side: the connector sends the whole cause chain"
belong to this topic: #811 shows the same AXONIQ-4005 with the original message text, the maintainer's message match
depends on the copied cause text, and the retry-oriented classification that the maintainer sees merit in and the author
supports would also cover the classification half. They are to be raised in the planned Axon Framework issue on the
retry-oriented classification, or on #811, only after the maintainer has answered the question of 2026-11-28, and no
text is drafted for posting until then. A separate `AxonIQ/axoniq-framework` issue drafted for them on 2026-11-29 was
withdrawn unpublished. Before they are raised, re-run the searches of 2026-11-29 on `AxonIQ/axoniq-framework` (issues
and pull requests for `ExceptionConverter`, `ErrorMessage details`, `AXONIQ-4005`, `non-transient`, `NonTransient cause`,
`error details message cause`, `convertToErrorMessage`, `exception message leak` and `CommandExecutionException`, and
the list of open pull requests), re-read #811 with its comments, and re-check the line anchors against the tags.

Maintainer response on 2026-11-30
([comment](https://github.com/AxonIQ/axoniq-framework/issues/811#issuecomment-7275051216)): thanks for circling back,
it is great to hear that the suggested workaround does as planned. The issue stays under 5.8.0, and the Framework team
is hoped to have time to pick it up by then. The question of 2026-11-28, whether to open an Axon Framework issue first
to agree on the shape of the enumeration, was not answered directly; the reply indicates that the Framework team will
pick the issue up.

Status on 2026-11-30: open, milestone "Release 5.8.0", label "Priority 3: Could", no assignee, and three comments, of
which the response above is the newest. Besides the author's own commit of 2026-11-23 no other issue or pull request
refers to it. Author decision of 2026-11-30: no standalone thank-you reply. The handler-side findings of the section
"The handler side: the connector sends the whole cause chain" go to #811 as one comment, not as a new issue, because the
Framework team takes #811 for 5.8.0 and the findings help it design the fix. The publication gate of 2026-11-29 is met
by this reply (author decision), and the re-verification that the gate required is recorded in the two paragraphs below.
The author decision words the dependency of the maintainer's message match as the copied cause text. The connector
source and the experiment of 2026-11-28 show a narrower dependency: the suggested match reads the top-level message of
the dispatched `CommandExecutionException`, which the connector takes from the handler's own top exception, and the
copying of cause messages into the details feeds only the remote cause and the exception descriptions. The record and
the draft state this narrower form. The draft sits under the heading at the end of this record. Before posting on
2026-11-30 it went through an independent review and the author's approval, and it was posted the same day (see the
heading of the draft).

Searches of 2026-11-30 on `AxonIQ/axoniq-framework` (issues and pull requests, merged and closed ones included), one
per term. `ExceptionConverter`: #326, "`HandlerExecutionException` details are carried over", merged on 2026-08-05
before 5.4.2, whose description concerns the carrying over of the details, not the copying of cause messages or the
error code selection, and #568, which by its title splits the Spring Cloud connector into packages, merged, not
relevant. `ErrorMessage details`: no hit. `AXONIQ-4005`: #811 only. `non-transient`: no relevant hit (by their titles,
#792 and merged pull requests that bump dependencies or touch unrelated components). `NonTransient cause`: no hit.
`error details message cause`: no hit. `convertToErrorMessage`: no hit. `exception message leak`: no hit.
`CommandExecutionException`: #811, #323 (closed, "`HandlerExecutionException` details lost for command and query in Axon
Server", fixed by #326) and #637 (merged, empty command results), none of which changes the cause copying or the error
code selection. Of the 22 open pull requests none has a title about error conversion, and the file lists of #542, #656,
#683, #753 and #799 contain none of `ExceptionConverter`, `ErrorCode`, `ExceptionFactory`, `CommandConverter` and
`QueryConverter`. On `AxonIQ/AxonFramework`: `retry classification`: no hit; `HandlerExecutionException details`: #4867
and #2796, both merged, neither of which adds a retry classification by its title; `RetryPolicy`: #4662 (merged, the
decoration of `RetryingCommandBus` when a `RetryScheduler` is present) and dependency bumps;
`axoniq-framework/issues/811`: no hit. No issue or pull request for the retry-oriented classification exists in either
repository, and the timeline of #811 shows no cross-reference.

Line anchors re-checked on 2026-11-30: for each of the eleven link labels that point at a source file and for the new
label `[chain-converter-message]`, the file was fetched at its tag (`axoniq-5.4.2` or `axon-5.4.2`) and the anchored
lines show what this record says of them; `ExceptionConverter` line 90 sets the error message from the message of the
thrown exception, or its class name. The same files were fetched from `main` and are identical to the tags, so the line
numbers are unchanged. The reference guide's page on exception handling (fetched on 2026-11-30) still says nothing on
whether the messages of the causes are sent. Its section "Results or exceptions" carries the sentence on class names,
stack traces and detailed error information, and its section on distributed scenarios says, among other things, that
Axon wraps an exception from a handler in a `CommandExecutionException` or `QueryExecutionException` that can be
transmitted safely.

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

### Comment draft for AxonIQ/axoniq-framework#811 (2026-11-30)

Target: one comment on AxonIQ/axoniq-framework#811 that carries the handler-side findings. Published as
https://github.com/AxonIQ/axoniq-framework/issues/811#issuecomment-7280460310 on 2026-11-30, after two independent
reviews and the author's approval, with each prose paragraph joined into one line; the posted body was read back and
matches the approved text.

Revised on 2026-11-30 after an independent review, which the author accepted in full. The draft now corrects the
explanation in the author's comment of 2026-11-28
(https://github.com/AxonIQ/axoniq-framework/issues/811#issuecomment-7231919104), read live on 2026-11-30, which says
that the class name "only appears in the remote message because the class name is prepended there". The connector
prepends nothing: `ExceptionConverter` line 90 takes the error message from the top exception's own message, and
`ExceptionFactory` lines 162-168 build the `CommandExecutionException` from that message. The other changes: the wrapper
is explained as its cause's `toString()` and marked as an inference, the maintainer's intent is worded as he wrote it,
internal jargon is gone, the query sentence is narrowed to what the code shows, the probe with the message line is
folded into a `<details>` block, and the offer to test is shorter.

Publication note: the draft is hand-wrapped like the rest of the record so that diffs stay small. GitHub renders every
single newline in a comment as a line break (`<br>`), so each prose paragraph is joined into one line when the comment is
posted; the fenced blocks and the `<details>` lines stay as they are.

````markdown
Since this stays on the 5.8.0 milestone for the Framework team, here are two findings from the handling side of a
command sent through Axon Server that may matter for the design.

**The text of the causes reaches the dispatcher.** `ExceptionConverter.convertToErrorMessage` sets the error message from the
message of the thrown exception ([source](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionConverter.java#L90)) and adds the message of the
exception and of every cause to `ErrorMessage.details`
([source](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionConverter.java#L94-L98)). On the dispatching side `ExceptionFactory` rebuilds a
`CommandExecutionException` with that error message and a cause of type `AxonServerRemoteCommandHandlingException` or
`AxonServerNonTransientRemoteCommandHandlingException`
([source](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionFactory.java#L154-L168)), and that cause takes the details as its description
([source](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/api/command/AxonServerRemoteCommandHandlingException.java#L48)). So the text of a cause, such as the
`ConsistencyConditionException` text of the store, reaches the dispatcher.

This relates to the message match suggested earlier in this issue. That match reads the top-level message of the
`CommandExecutionException`, which the connector takes from the handler's top exception. A correction to my earlier
comment: I wrote that the class name is "prepended there", but the connector prepends nothing; the top-level message is
simply the message of the handler's top exception. In my runs that message carried the class name and the text of the
conflict, apparently because the handler's top
exception is a wrapper whose message is its cause's `toString()`, that is, the class name followed by the message (an
inference; I did not identify the wrapper). The same text also arrived in the message of the remote cause and in the
exception descriptions, which come from the copied cause messages. So a change that stops sending exception text across
Axon Server would remove what that match reads, while a change limited to the copying of cause messages would not
affect a match on the top-level message.

**The error code follows the whole cause chain.** `ErrorCode.getCommandExecutionErrorCode` selects AXONIQ-4005
(non-transient) when `ExceptionUtils.isExplicitlyNonTransient` finds an `AxonNonTransientException` anywhere in the
chain, and AXONIQ-4002 otherwise
([`ErrorCode`](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ErrorCode.java#L117-L123),
[`ExceptionUtils`](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/common/src/main/java/org/axonframework/common/ExceptionUtils.java#L78-L81),
[`CommandConverter`](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/command/CommandConverter.java#L277-L283)). A typed exception that is not itself
non-transient, wrapped around a non-transient cause, therefore arrives as non-transient. For the retry-oriented
classification you mentioned, this raises the question whether a classification should follow the thrown exception or
its cause chain. Query responses take the same path
([`ErrorCode`](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ErrorCode.java#L103-L109),
[`QueryConverter`](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/query/QueryConverter.java#L230-L231)),
and subscription-query updates copy the cause messages the same way
([line 364](https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/query/QueryConverter.java#L364)).

To see this without a server, the probe below calls the `@Internal` `CommandConverter` and `ExceptionConverter` directly
on the handling and the dispatching side of a call across Axon Server. The handler's exception has the exception of the
store as its cause once and no cause once.
It ran as a single source file with the JDK source launcher against Axoniq Framework 5.4.2 (`axon-server-connector`),
Axon Framework 5.4.2, `axonserver-connector-java` 2026.1.1 and JDK 25. The store message is the one observed against
Axon Server 2026.1.8. The output, without the SLF4J warnings, follows the code.

<details><summary>Probe without a server (JDK 25 source launcher)</summary>

```java
import io.axoniq.axonserver.grpc.command.CommandResponse;
import io.axoniq.framework.axonserver.connector.command.CommandConverter;
import io.axoniq.framework.axonserver.connector.shared.ExceptionConverter;
import org.axonframework.common.ExceptionUtils;
import org.axonframework.eventsourcing.eventstore.AppendEventsTransactionRejectedException;
import org.axonframework.messaging.core.HandlerExecutionException;

public class CauseChainProbe {

    static class Typed extends HandlerExecutionException {

        Typed(String message, Throwable cause) {
            super(message, cause, "CommandOverloaded");
        }
    }

    public static void main(String[] args) {
        var store = new AppendEventsTransactionRejectedException(
                "CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: "
                        + "Consistency condition is not met.");

        CommandResponse withCause = CommandConverter.convertErrorResponse(
                "handler", "request-1", new Typed("Too busy", store), null);
        System.out.println("with cause:    code=" + withCause.getErrorCode());
        System.out.println("with cause:    message=" + withCause.getErrorMessage().getMessage());
        System.out.println("with cause:    details=" + withCause.getErrorMessage().getDetailsList());

        CommandResponse withoutCause = CommandConverter.convertErrorResponse(
                "handler", "request-2", new Typed("Too busy", null), null);
        System.out.println("without cause: code=" + withoutCause.getErrorCode());
        System.out.println("without cause: message=" + withoutCause.getErrorMessage().getMessage());
        System.out.println("without cause: details=" + withoutCause.getErrorMessage().getDetailsList());

        var dispatched = ExceptionConverter.convertToAxonException(
                withCause.getErrorCode(), withCause.getErrorMessage(), withCause.getPayload(), null);
        System.out.println("dispatcher:    result=" + dispatched.getClass().getSimpleName());
        System.out.println("dispatcher:    message=" + dispatched.getMessage());
        System.out.println("dispatcher:    cause=" + dispatched.getCause().getClass().getSimpleName());
        System.out.println("dispatcher:    causeMessage=" + dispatched.getCause().getMessage());
        System.out.println("dispatcher:    isExplicitlyNonTransient=" + ExceptionUtils.isExplicitlyNonTransient(dispatched));
    }
}
```

```text
with cause:    code=AXONIQ-4005
with cause:    message=Too busy
with cause:    details=[Too busy, CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.]
without cause: code=AXONIQ-4002
without cause: message=Too busy
without cause: details=[Too busy]
dispatcher:    result=CommandExecutionException
dispatcher:    message=Too busy
dispatcher:    cause=AxonServerNonTransientRemoteCommandHandlingException
dispatcher:    causeMessage=An exception was thrown by the remote message handling component: Too busy
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
dispatcher:    isExplicitlyNonTransient=true
```

</details>

Is sending the messages of the causes across the service boundary intended? The reference guide's page on
[exception handling](https://docs.axoniq.io/axon-framework-reference/5.4/messaging-concepts/exception-handling/) says
that class names, stack traces and detailed error information may not be meaningful to the receiving end, but I could
not find whether the messages of the causes are sent.

This does not block me: my handler, when its own conflict retries run out, now throws a custom
`HandlerExecutionException` subclass with no cause, so no store text reaches the dispatcher and the error code is
transient.

I am happy to test a fix against the 40-way race I mentioned earlier.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
