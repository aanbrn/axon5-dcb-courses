---
id: "UP-0019"
product: "axon"
product-version: "5.4.2"
status: "open"
workaround: true
upstream: []
reported: null
updated: "2026-11-29"
---

# UP-0019: The Axon Server connector builds a remote command error from every cause of the handler's exception

## Symptom

When a command handler fails, the Axon Server connector builds the error it sends to the dispatcher from the whole cause
chain of the thrown exception. It copies the message of the exception and of every cause into `ErrorMessage.details`,
and on the dispatching side those details become the description of the remote exception. It also picks the error code
by walking the chain: AXONIQ-4005 (non-transient) when any cause is an `AxonNonTransientException`, AXONIQ-4002
(transient) otherwise. A handler that wraps a failure in a typed exception therefore sends the text of the wrapped
failure and, if that failure is non-transient, a non-transient code, whatever the typed exception says about itself.
Queries take the same path.

The impact here is the typed overload of [ADR-0024](../adr/0024-bounded-conflict-retry-and-typed-overload.md), which
must be a transient error with no store text (T-03-10). Until quick task 261129-ezd the overload kept the store's
`AppendEventsTransactionRejectedException` as its cause. `OverloadIntegrationTest`, extended to read the failure after
the hop, observed against Axon Server 2026.1.8 that the dispatcher received an
`AxonServerNonTransientRemoteCommandHandlingException` with code AXONIQ-4005 whose description ended with
`ConsistencyConditionException: Consistency condition is not met.`, as the ADR-0024 update of 2026-11-29 records. The
overload now has no cause, so the Minimal reproduction shows both outcomes.

Observed with Axoniq Framework 5.4.2 (`axon-server-connector`) and Axon Framework 5.4.2. The product key `axon` is the
catalog key that versions both, so the dependency-update advisory matches this record through it.

## Minimal reproduction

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
`org.jspecify:jspecify:1.0.0` and `org.slf4j:slf4j-api:2.0.20`. The output, without the three SLF4J warnings that no
logging provider was found, reads:

```text
with cause:    code=AXONIQ-4005
with cause:    message=Too busy
with cause:    details=[Too busy, CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.]
without cause: code=AXONIQ-4002
without cause: message=Too busy
without cause: details=[Too busy]
dispatcher:    result=CommandExecutionException
dispatcher:    cause=AxonServerNonTransientRemoteCommandHandlingException
dispatcher:    causeMessage=An exception was thrown by the remote message handling component: Too busy
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
dispatcher:    isExplicitlyNonTransient=true
```

## Root cause

`ExceptionConverter.convertToErrorMessage` adds the message of the exception, or its class name when it has none, to the
details, then does the same for every cause ([lines 94-98][converter]). `ErrorCode.getCommandExecutionErrorCode`
selects AXONIQ-4005 when `ExceptionUtils.isExplicitlyNonTransient` finds an `AxonNonTransientException` anywhere in the
chain ([lines 117-123][error-code]; [`ExceptionUtils` lines 78-81][utils] in Axon Framework). `CommandConverter`
uses both when it builds the error response of a failed command ([lines 277 and 283][command-converter]).

On the dispatching side `ExceptionFactory` rebuilds a `CommandExecutionException` around an
`AxonServer(NonTransient)RemoteCommandHandlingException` by the error code ([lines 154-168][factory]), and that
exception takes the details list as its description ([`AxonServerRemoteCommandHandlingException` line 48][remote]).
Queries do the same: `ErrorCode.getQueryExecutionErrorCode` ([lines 103-109][error-code-query]) and `QueryConverter`
([lines 230-231][query-converter] and [line 364][query-converter-update]).

The reference guide's page on exception handling in distributed scenarios says that exception class names, stack
traces and detailed error information may not be meaningful to the receiving end. It does not say whether the
messages of the causes are sent, so whether the behaviour is intended is unknown. The message match that the maintainer
suggested on AxonIQ/axoniq-framework#811 for the dispatching side, as [UP-0003](0003-remote-conflict-classification.md)
records, works because this text crosses the wire, so a change here would remove it. The connector files are unchanged
on the `main` branch of `AxonIQ/axoniq-framework` as of 2026-11-24 (research of 2026-11-29).

[converter]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionConverter.java#L94-L98
[error-code]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ErrorCode.java#L117-L123
[error-code-query]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ErrorCode.java#L103-L109
[utils]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/common/src/main/java/org/axonframework/common/ExceptionUtils.java#L78-L81
[command-converter]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/command/CommandConverter.java#L277-L283
[factory]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionFactory.java#L154-L168
[remote]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/api/command/AxonServerRemoteCommandHandlingException.java#L48
[query-converter]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/query/QueryConverter.java#L230-L231
[query-converter-update]: https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/query/QueryConverter.java#L364

## Workaround

`CommandOverloadedException` has no cause, so the connector sends its own message only and a transient code. It extends
`HandlerExecutionException` instead of `CommandExecutionException` because of
[UP-0018](0018-command-execution-exception-nullable-cause.md). `OverloadTranslatingRetryScheduler` logs the store's
failure locally and builds the overload from the attempt count alone. [UP-0003](0003-remote-conflict-classification.md)
is the record of the dispatcher side of the same hop.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`: the
  causeless overload, carrying `UPSTREAM: UP-0019`.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`: the overload
  translation in `OverloadTranslatingRetryScheduler`, carrying `UPSTREAM: UP-0019`.

## Removal criteria

An Axoniq Framework release in which the connector builds the remote error from the thrown exception's own message and
transience, or lets the handler control it, or in which the reference guide documents that the whole chain crosses. The
release notes, or `ExceptionConverter` and `ErrorCode` in the source, show it. A documented whole-chain behaviour keeps
the workaround, which then becomes permanent: the status moves to `wont-fix` and the markers stay.

## How to verify removal

Give `CommandOverloadedException` the store failure as its cause again, remove both markers, and run
`mise x -- ./gradlew :command-service:integrationTest --tests '*OverloadIntegrationTest' --rerun --console=plain`. The
test must still find no store text on the dispatcher-side chain and a transient classification (AXONIQ-4002).
