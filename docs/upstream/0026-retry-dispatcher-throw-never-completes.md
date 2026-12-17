---
id: "UP-0026"
product: "axon"
product-version: "5.4.2"
status: "fixed-upstream"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5379", "https://github.com/AxonIQ/AxonFramework/pull/5380"]
reported: "2026-12-06"
updated: "2026-12-17"
---

# UP-0026: `AsyncRetryScheduler` never completes a retry whose dispatcher throws, so the caller of `RetryingCommandBus` waits for good

## Symptom

On 2026-12-05, while debugging [UP-0021](0021-stacked-message-stream-lost-callback.md), a probe of the old retry chain
(Axon's `RetryingCommandBus` with an `AsyncRetryScheduler`, later replaced by the project's own decorator) showed a
second defect that has nothing to do with message streams: when the dispatch of a retry throws instead of returning a
failed result, the command's future never completes. The probe was not kept. The case "a conflict that the bus throws
instead of returning is retried like a returned one" of `ConflictRetryTest` records what it saw, and step 4 of the
removal steps of UP-0021 says that on that day a retry whose dispatch threw never completed the command, because the
`AsyncRetryScheduler` task ended without completing its result.

On 2026-12-06 a throwaway Gradle fixture reproduced it in isolation, with only `axon-messaging`, on every version that
it ran (details under Minimal reproduction):

- A retry whose dispatcher throws leaves the stream that `AsyncRetryScheduler.scheduleRetry` returned incomplete for
  good. The dispatcher ran once, and no further attempt was scheduled.
- A retry whose dispatcher returns `MessageStream.failed(...)` completes, after the policy has stopped, so the defect
  is the throw, not the retry.
- `RetryingCommandBus.dispatch` over a delegate whose first dispatch fails and whose second dispatch throws never
  completes. A delegate that throws on its first dispatch makes `RetryingCommandBus.dispatch` throw to its caller
  instead (an observation, see Root cause).
- Nothing reports the exception. `AsyncRetryScheduler` has no logger and no `try` or `catch`. With the
  `ScheduledThreadPoolExecutor` of the JDK (as `Executors.newScheduledThreadPool` and
  `newSingleThreadScheduledExecutor` return it) the one place that holds the exception is the `ScheduledFuture` that the
  scheduler discards; a custom executor, for example one that overrides `afterExecute`, can surface it. A check on
  2026-12-06 with a `newSingleThreadScheduledExecutor` that had an uncaught-exception handler on its thread and a
  default handler confirmed that a task that throws reaches neither handler: `isDone()` is true and `get()` on the
  returned future throws the exception as an `ExecutionException`, which nobody calls.

Observed with Axon Framework 5.4.2, 5.4.1, the head of `axon-5.4.x` (as `5.4.3-SNAPSHOT`) and `main` (as
`5.5.0-SNAPSHOT`) on JDK 25. Axon Framework 5.4.1 is affected too, so holding Axon at 5.4.1
([ADR-0027](../adr/0027-axon-held-at-5-4-1-until-5-4-3.md)) does not avoid it.

Impact on this repository: none while `ConflictRetryingCommandBus` stands, because it turns a thrown dispatch into a
failed attempt that the same policy judges. The service registers no `RetryScheduler` component, so Axon's own retry
decoration is not active. The defect matters at removal step 3 of UP-0021, which restores Axon's retry chain and with it
this hang only for a retried dispatch that throws between Axon's `InterceptingCommandBus` and the `RetryingCommandBus`;
an end-to-end check on 2026-12-07 settled which throws reach the retry (see Root cause).

## Minimal reproduction

Dependencies: `org.axonframework:axon-messaging` at the version under test, JUnit 6.1.3 (`junit-jupiter` with the
platform launcher) and, for the snapshots, the Central Portal snapshots repository
(`https://central.sonatype.com/repository/maven-snapshots/`, restricted to the group `org.axonframework`). The fixture
is a throwaway Gradle build with one Java test class. It was run with the repository's Gradle wrapper and
`java -version` printing `openjdk version "25.0.5.1" 2026-11-17 LTS` (Temurin), and it is not kept. The test class holds
the five cases of the table below:

```java
package repro;

import org.axonframework.common.infra.ComponentDescriptor;
import org.axonframework.messaging.commandhandling.CommandBus;
import org.axonframework.messaging.commandhandling.CommandHandler;
import org.axonframework.messaging.commandhandling.CommandMessage;
import org.axonframework.messaging.commandhandling.CommandResultMessage;
import org.axonframework.messaging.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.commandhandling.GenericCommandResultMessage;
import org.axonframework.messaging.commandhandling.retry.RetryingCommandBus;
import org.axonframework.messaging.core.MessageStream;
import org.axonframework.messaging.core.MessageType;
import org.axonframework.messaging.core.QualifiedName;
import org.axonframework.messaging.core.retry.AsyncRetryScheduler;
import org.axonframework.messaging.core.retry.ExponentialBackOffRetryPolicy;
import org.axonframework.messaging.core.retry.MaxAttemptsPolicy;
import org.axonframework.messaging.core.retry.RetryPolicy;
import org.axonframework.messaging.core.unitofwork.ProcessingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.fail;

class ThrowingRetryDispatchTest {

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final RetryPolicy policy = new MaxAttemptsPolicy(new ExponentialBackOffRetryPolicy(1), 3);
    private final CommandMessage command = new GenericCommandMessage(new MessageType("test.Command"), "payload");
    private final AtomicInteger calls = new AtomicInteger();

    @AfterEach
    void shutDown() {
        executor.shutdownNow();
    }

    /** Case 1: the dispatcher that the scheduler calls for the retry throws. */
    @Test
    void resultOfARetryWhoseDispatcherThrowsCompletes() throws Exception {
        MessageStream<CommandResultMessage> result = new AsyncRetryScheduler(policy, executor)
                .<CommandMessage, CommandResultMessage>scheduleRetry(
                        command, null, new IllegalStateException("initial failure"),
                        (message, context) -> {
                            calls.incrementAndGet();
                            throw new IllegalStateException("dispatch threw");
                        });

        assertCompletes("result of a retry whose dispatcher throws", result.first().asCompletableFuture());
    }

    /** Case 2, control: the dispatcher returns a failed stream instead of throwing. */
    @Test
    void resultOfARetryWhoseDispatcherReturnsAFailedStreamCompletes() throws Exception {
        MessageStream<CommandResultMessage> result = new AsyncRetryScheduler(policy, executor)
                .<CommandMessage, CommandResultMessage>scheduleRetry(
                        command, null, new IllegalStateException("initial failure"),
                        (message, context) -> {
                            calls.incrementAndGet();
                            return MessageStream.failed(new IllegalStateException("dispatch failed"));
                        });

        assertCompletes("result of a retry whose dispatcher returns a failed stream",
                        result.first().asCompletableFuture());
    }

    /** Case 3, control: the dispatcher succeeds. */
    @Test
    void resultOfARetryWhoseDispatcherSucceedsCompletes() throws Exception {
        MessageStream<CommandResultMessage> result = new AsyncRetryScheduler(policy, executor)
                .<CommandMessage, CommandResultMessage>scheduleRetry(
                        command, null, new IllegalStateException("initial failure"),
                        (message, context) -> {
                            calls.incrementAndGet();
                            return MessageStream.just(
                                    new GenericCommandResultMessage(new MessageType("test.Result"), "ok"));
                        });

        assertCompletes("result of a retry whose dispatcher succeeds", result.first().asCompletableFuture());
    }

    /** Case 4: the first dispatch of the delegate fails, and the retried dispatch throws. */
    @Test
    void retryingCommandBusCompletesWhenTheRetriedDispatchOfItsDelegateThrows() throws Exception {
        CommandBus delegate = new ScriptedBus(n -> {
            calls.set(n);
            if (n == 1) {
                return CompletableFuture.failedFuture(new IllegalStateException("first dispatch failed"));
            }
            throw new IllegalStateException("dispatch " + n + " threw");
        });

        CompletableFuture<CommandResultMessage> result =
                new RetryingCommandBus(delegate, new AsyncRetryScheduler(policy, executor)).dispatch(command, null);

        assertCompletes("RetryingCommandBus.dispatch", result);
    }

    /** Case 5, observation only: the delegate throws on the first dispatch. */
    @Test
    void observationDelegateThatThrowsOnTheFirstDispatch() throws Exception {
        CommandBus delegate = new ScriptedBus(n -> {
            throw new IllegalStateException("dispatch " + n + " threw");
        });

        try {
            new RetryingCommandBus(delegate, new AsyncRetryScheduler(policy, executor)).dispatch(command, null);
            System.out.println("CASE 5 dispatch returned a future");
        } catch (IllegalStateException e) {
            System.out.println("CASE 5 dispatch threw synchronously: " + e.getMessage());
        }
    }

    private void assertCompletes(String what, CompletableFuture<?> future) throws InterruptedException {
        try {
            future.get(2, TimeUnit.SECONDS);
            System.out.println("COMPLETED " + what + " (dispatches: " + calls.get() + ")");
        } catch (ExecutionException e) {
            System.out.println("COMPLETED " + what + " exceptionally with " + e.getCause()
                                       + " (dispatches: " + calls.get() + ")");
        } catch (TimeoutException e) {
            fail(what + " did not complete within 2 seconds (dispatches: " + calls.get() + ")");
        }
    }

    /** A bus whose n-th dispatch (counting from 1) is decided by a script that may return a future or throw. */
    private record ScriptedBus(IntFunction<CompletableFuture<CommandResultMessage>> script, AtomicInteger dispatches)
            implements CommandBus {

        ScriptedBus(IntFunction<CompletableFuture<CommandResultMessage>> script) {
            this(script, new AtomicInteger());
        }

        @Override
        public CompletableFuture<CommandResultMessage> dispatch(CommandMessage command,
                                                                ProcessingContext processingContext) {
            return script.apply(dispatches.incrementAndGet());
        }

        @Override
        public CommandBus subscribe(QualifiedName name, CommandHandler commandHandler) {
            return this;
        }

        @Override
        public void describeTo(ComponentDescriptor descriptor) {
            // nothing to describe
        }
    }
}
```

The test task ran with `ignoreFailures = true` and full exception logging, so that every case reports on every version,
and the policy retries after 1 ms and stops after three retries. The cases and what each version did on 2026-12-06:

| Case | What it checks                                                     | Result on every version below                                     |
| ---- | ------------------------------------------------------------------ | ----------------------------------------------------------------- |
| 1    | A retry whose dispatcher throws completes within 2 seconds         | Fails: no completion, the dispatcher ran once                     |
| 2    | Control: the dispatcher returns `MessageStream.failed(...)`        | Passes: completes exceptionally after three dispatches            |
| 3    | Control: the dispatcher returns a successful single-entry stream   | Passes: completes normally after one dispatch                     |
| 4    | `RetryingCommandBus`, delegate fails first and throws on the retry | Fails: no completion after the delegate had been dispatched twice |
| 5    | Observation: delegate throws on the first dispatch                 | `RetryingCommandBus.dispatch` throws `IllegalStateException`      |

Per version, one line each (the JDK printed above; the artifacts are `axon-messaging` only):

- 5.4.2 (reproduced): cases 1 and 4 fail as in the table, cases 2, 3 and 5 as in the table.
- 5.4.1 (reproduced): the same result as 5.4.2, which is what this repository runs today.
- 5.4.3-SNAPSHOT (reproduced): resolved to `5.4.3-20261204.131655-16`, whose `maven-metadata.xml` carries
  `<lastUpdated>20261205040701</lastUpdated>`. The head of `axon-5.4.x` on 2026-12-06 is
  `93f5304a5f45e5640c94c19a0dbf80e09e70cb66` (a merge of 2026-12-04T13:08:39Z), the last commit under `messaging/` on
  that branch is `c8e86900ac9275f700730d71425f8f86670a861b` (2026-12-04T13:00:01Z), and the snapshot was built at
  13:16:55Z the same day, so it contains both and also contains pull request #5330, whose merge commit
  `1ae0e4dc9d0d6d70e7914fbfd8821be473ff6085` is contained in that head (`compare` reports the head as ahead by 15
  commits and behind by 0). The same result as 5.4.2.
- 5.5.0-SNAPSHOT (reproduced): resolved to `5.5.0-20261204.151205-63`, with `<lastUpdated>20261205040702</lastUpdated>`.
  The head of `main` on 2026-12-06 is `a43b1e85c1fc4683f4e9bf6423160c5e3d231847` (a dependency update of
  2026-12-06T03:19:41Z). The last commit under `messaging/` on `main` is `fc303ddc9b32670aae6c55e992c0835afcb2f8c1`
  (2026-12-04T15:05:08Z), and the snapshot was built at 15:12:05Z, so it contains it; the later commits on `main` do not
  touch `messaging/`. The same result as 5.4.2.

## Root cause

`AsyncRetryScheduler.scheduleRetry` schedules a `RetryTask` and returns a `DelayedMessageStream` over the task's
`finalResult` future ([lines 62 to 76][schedule-retry]; the task is scheduled at [line 73][schedule-call]). The task
completes that future in `run()` with `finalResult.complete(dispatcher.get().onNext(...).onErrorContinue(...))` ([lines
117 to 146][retry-task], the completing call at [lines 121 and 122][retry-complete]). `dispatcher.get()` is evaluated
before `complete` is called, and nothing around it catches a throw. When the dispatcher throws, `run()` ends with the
exception, `finalResult` stays incomplete, and the stream behind `first().asCompletableFuture()` never gets a value or
an error. Every later attempt runs the same `run()` in a new `RetryTask`, which `run()` schedules at [lines 138 to
140][retry-next] from inside the failure continuation, so a dispatcher that throws on any attempt, not only the first
retry, leaves the `finalResult` of that attempt incomplete. A check on 2026-12-06 with a dispatcher that returned a
failed stream on the first retry and threw on the second showed it: the result never completed, and the dispatcher ran
twice. That variant is not part of the reproduction. The throw in question is the one of the dispatcher; a throw of
`executor.schedule` itself is a different matter and not examined here.

The exception is not reported anywhere. The class has no logger, `scheduleRetry` and `run()` discard the
`ScheduledFuture` that `executor.schedule` returns, and the `ScheduledThreadPoolExecutor` of the JDK (as
`Executors.newScheduledThreadPool` and `newSingleThreadScheduledExecutor` return it) returns a future that holds the
exception ([ScheduledExecutorService][jdk-schedule], [FutureTask][jdk-future-task]: a failing `run` is recorded with
`setException` and `get` throws an `ExecutionException`). A `newSingleThreadScheduledExecutor` with an
uncaught-exception handler on its thread and a default handler behaves the same: neither handler sees the exception,
`isDone()` is true and `get()` on the returned future throws it. A custom executor, for example one that overrides
`afterExecute`, can surface the exception, so the claim is about the executors of the JDK.

The documented contract does not say what a dispatcher may do. The Javadoc of `RetryScheduler.Dispatcher` ([lines 58 to
73][dispatcher-javadoc]) describes it as the logic "to dispatch a message and attempt to retrieve the result" and says
nothing about exceptions. `CommandBus.dispatch`, on the other hand, documents a throw (`@throws
NoHandlerForCommandException`, [lines 55 and 56][command-bus]), so the delegate of `RetryingCommandBus` may throw by its
own contract. Axon already turns a throw into a failure elsewhere. `DefaultMessageDispatchInterceptorChain` returns
`MessageStream.failed(e)` for a `RuntimeException` of an interceptor ([lines 101 to 110][dispatch-chain]), and
`UnitOfWork.safe` catches `Throwable` and returns a failed future, which pull request
[#4697](https://github.com/AxonIQ/AxonFramework/pull/4697) (merged on 2026-07-01, milestone "Release 5.2.0") made it do
instead of catching only `Exception`, so that an `Error` no longer leaves the unit of work hung (the Javadoc at [lines
171 to 182][unit-of-work-safe]).

A user of `RetryingCommandBus` reaches the hang through the `Dispatcher` that the bus passes. `dispatch` returns the
future of `dispatchToDelegate` and, on failure, `performRetry`, which reads
`scheduleRetry(...).first().asCompletableFuture()` ([lines 82 to 105][rcb]). The `Dispatcher` is `redispatch`, which
wraps `dispatchToDelegate` in `MessageStream.fromFuture(...)`, and `dispatchToDelegate` calls `delegate.dispatch`
directly. A delegate that throws from `dispatch` instead of returning a failed future therefore makes the `Dispatcher`
throw, and the retry hangs. Case 5 is the related observation: when the delegate throws on the first dispatch, nothing
guards `dispatchToDelegate` there either, so `RetryingCommandBus.dispatch` throws to its caller instead of returning a
failed future, and the retry policy never sees that failure.

The source is the same on every version. `AsyncRetryScheduler.java`, `RetryScheduler.java` and `RetryingCommandBus.java`
are byte-identical on tags `axon-5.4.2` and `axon-5.4.1` and on the heads of `axon-5.4.x`
(`93f5304a5f45e5640c94c19a0dbf80e09e70cb66`) and `main` (`a43b1e85c1fc4683f4e9bf6423160c5e3d231847`): the blob SHA that
the GitHub contents API returns for each of the three files is one and the same on all four refs (read on 2026-12-06).
So `scheduleRetry` and `run()` are the same: the `run()` body is [lines 117 to 146][retry-task-5.4.x] on the
`axon-5.4.x` head and [lines 117 to 146][retry-task-main] on the `main` head. The last change to
`AsyncRetryScheduler.java` on both branches is `fe22bc9995`, the nullability annotations of 2026-03-05.

Pull requests #5322 and #5330 (UP-0021) change `AbstractMessageStream`, not `RetryTask`, so neither covers this defect,
and the 5.4.3-SNAPSHOT run, which contains #5330, shows it.

Impact on this repository, bounded to a read of the sources, because nothing was run in the service. The decoration is
in `CommandServiceConfigurationEnhancer.kt`: the registration at `CONFLICT_RETRY_DECORATION_ORDER`, which is
`Int.MIN_VALUE + 10`. A lower order is applied closer to the bus that handles the command. Below the retry sits only the
local handling bus. `SimpleCommandBus.dispatch` ([lines 83 to 91][simple-bus]) looks the handler up and runs it through
`handle`, which executes the handler inside a unit of work whose `executeWithResult` wraps the action in `safe`, which
catches `Throwable` and returns a failed future ([lines 165 to 199][unit-of-work]), so a failing handler comes back as a
failed future and not as a throw.
The source read does not show a synchronous throw from that segment other than a failure to create the unit of work. The
buses that sit above the retry decorator here, the `InterceptingCommandBus` at `Int.MIN_VALUE + 100` and the distributed
bus of the Axon Server connector at `Int.MIN_VALUE + 50`, matter only for the Axon chain that removal step 3 of UP-0021
restores: that chain puts `RetryingCommandBus` at `Int.MIN_VALUE + 1000`, above both, so its delegate is the
`InterceptingCommandBus` and then the connector's bus. An end-to-end check on 2026-12-07 (below) shows that a throw
from inside the `InterceptingCommandBus` cannot reach the retry, so the restored chain has no such path as long as no
decorator is registered between the two.

What an application has to do to hit the hang was settled on 2026-12-07 by a throwaway Java probe on the 5.4.2 jars
(not kept): `MessagingConfigurer.create()` with a `RetryScheduler` component and a scripted `CommandBus` that fails its
first dispatch and throws on the next, sent through `CommandGateway.send(..).getResultMessage()` with a timeout of 2
seconds. A scripted base bus and a decorator at order `Integer.MIN_VALUE + 50` completed exceptionally after four
dispatches; a decorator at `Integer.MIN_VALUE + 500` hung after two; the same decorator throwing on the first dispatch
made `send` throw; a decorator at order 0 sits outside the retry and completed with the first failure. The reason is
that `MessagingConfigurationDefaults` registers a `MessageOriginProvider` by default ([line 250][correlation-default])
and with it a `CorrelationDataInterceptor` for dispatch ([lines 257 to 300][dispatch-registry]), so the `CommandBus` is
always wrapped in an `InterceptingCommandBus` (`Integer.MIN_VALUE + 100`), and `DefaultMessageDispatchInterceptorChain`
turns every `RuntimeException` of the rest of the chain, the terminal dispatch to the inner bus included, into a failed
result ([lines 101 to 110][dispatch-chain]). Only a decorator ordered between `Integer.MIN_VALUE + 100` and
`Integer.MIN_VALUE + 1000` that throws on a retry hangs, in the default configuration. The five classes involved are
byte-identical on 5.4.2 and on `main` (read on 2026-12-07).

Two fixes in Axon would cover the defect. A patched copy of each ran against 5.4.2 on 2026-12-06, and neither copy is
kept. In the scheduler, `run()` evaluates `dispatcher.get()` inside a `try` with a `catch (Exception e)` that uses
`MessageStream.failed(e)`: case 1 then completes exceptionally after three dispatches and case 4 after four, the
controls keep their results, and a dispatcher that throws once and then succeeds completes normally after two
dispatches. Case 5 does not change, because the first dispatch does not go through the scheduler. In
`RetryingCommandBus`, wrapping the call of `delegate.dispatch` in `dispatchToDelegate` with `FutureUtils.runFailing`
([lines 142 to 148][run-failing]) completes case 4 after four dispatches and makes case 5 return a future instead of
throwing; case 1 still fails, because it does not go through the bus, and other users of `RetryScheduler` stay
unprotected. The scheduler fix covers every attempt, since every attempt runs the same `run()`. The precedents in Axon
differ in what they catch, and the fix has to pick one:

| Precedent                                                                     | Catches                          |
| ----------------------------------------------------------------------------- | -------------------------------- |
| `FutureUtils.runFailing` ([lines 142 to 148][run-failing])                    | `Exception`                      |
| `DefaultMessageDispatchInterceptorChain` ([lines 101 to 110][dispatch-chain]) | `RuntimeException`               |
| `UnitOfWork.safe` ([lines 183 to 199][unit-of-work])                          | `Throwable`, and logs an `Error` |

[schedule-retry]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L62-L76
[schedule-call]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L73
[retry-task]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L117-L146
[retry-complete]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L121-L122
[retry-next]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L138-L140
[retry-task-5.4.x]: https://github.com/AxonIQ/AxonFramework/blob/93f5304a5f45e5640c94c19a0dbf80e09e70cb66/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L117-L146
[retry-task-main]: https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L117-L146
[dispatcher-javadoc]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/RetryScheduler.java#L58-L73
[rcb]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/retry/RetryingCommandBus.java#L82-L105
[simple-bus]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/SimpleCommandBus.java#L83-L91
[unit-of-work]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/unitofwork/UnitOfWork.java#L165-L199
[unit-of-work-safe]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/unitofwork/UnitOfWork.java#L171-L182
[command-bus]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandBus.java#L55-L56
[dispatch-chain]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/DefaultMessageDispatchInterceptorChain.java#L101-L110
[correlation-default]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/configuration/MessagingConfigurationDefaults.java#L250
[dispatch-registry]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/configuration/MessagingConfigurationDefaults.java#L257-L300
[run-failing]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/common/src/main/java/org/axonframework/common/FutureUtils.java#L142-L148
[jdk-schedule]: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ScheduledExecutorService.html
[jdk-future-task]: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/FutureTask.html

## Workaround

`ConflictRetryingCommandBus`, the project's own retry decorator, exists for
[UP-0021](0021-stacked-message-stream-lost-callback.md) and carries that record's markers on the class and on its
registration. Its `attempt` function also covers this defect: it wraps the dispatch in `FutureUtils.runFailing`, so a
delegate that throws instead of returning a failed future becomes a failed future, and the same policy that judges any
other failed attempt judges it, the retry is scheduled or the command fails, and the caller's future always completes.
The case "a conflict that the bus throws instead of returning is retried like a returned one" of `ConflictRetryTest`
pins that guarantee.

The UP-0021 markers say why the decorator composes futures instead of message streams, and nothing marks the conversion
of a thrown dispatch into a failed attempt, so the one marker of this record is not a duplicate of them: it sits on
`attempt` only. Removal of the decorator is gated by both records (see UP-0021, removal step 3).

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`: the function
  `attempt` of `ConflictRetryingCommandBus`, carrying `UPSTREAM: UP-0026`.

## Removal criteria

An Axon Framework release in which case 4 of the reproduction passes: either `AsyncRetryScheduler` completes the result
of a retry whose dispatcher throws (case 1 passes), or `RetryingCommandBus` no longer lets a synchronous throw of its
delegate reach the scheduler. The marker then goes with the decorator in removal step 3 of UP-0021, which waits for this
record as well.

State on 2026-12-09: a maintainer merged [#5380](https://github.com/AxonIQ/AxonFramework/pull/5380), a pull request
that another contributor opened, into `main` on 2026-12-08, as merge commit `723ad2c2fb`, in the milestone "Release
5.5.0" (open, due 2027-01-14). The merge closed #5379 as completed. The fix is in the scheduler: `RetryTask.run` now
evaluates `dispatcher.get()` inside a `try` whose `catch (Exception e)` uses `MessageStream.failed(e)`, which is the
conversion of the patched copy described under Root cause. By reading, a release that contains it passes cases 1 and 4
and keeps the results of the controls. An `Error` that the dispatcher throws is still not caught. This was checked by
reading the diff with `gh pr diff`, and the fix was not run here.

Axon Framework 5.4.3, released the same day (tag `axon-5.4.3`, published 2026-12-08T13:55:54Z), does not contain the
fix. Its release notes mention neither #5379 nor #5380. The last commit to `AsyncRetryScheduler.java` at that tag is
still `fe22bc9995` of 2026-03-05, and no pull request against `axon-5.4.x` references #5379. The first release expected
to meet these criteria is therefore 5.5.0, unless the fix is backported to 5.4.x. Until that release the marker on
`attempt` and the decorator stay. 5.4.3, which lets [UP-0021](0021-stacked-message-stream-lost-callback.md) lift the
5.4.1 pin of ADR-0027, removes neither.

State on 2026-12-17: the `axon` key is at 5.4.3 and the pin of ADR-0027 is lifted (quick task 261217-e8o). The fresh
check found #5380 still only on `main` (merge commit `723ad2c2fb`, which the tag `axon-5.4.3` does not contain), in the
milestone "Release 5.5.0" (due 2027-01-14), and `AsyncRetryScheduler.java` unchanged at that tag. The marker and the
decorator stay.

## How to verify removal

1. Run the test class of the reproduction against `axon-messaging` of the new release. Case 4 must pass, and case 1
   too when the fix is in the scheduler. The controls, cases 2 and 3, must pass.
2. Follow steps 3 and 4 of UP-0021, which restore the Axon retry chain and run `:command-service:check`, including the
   case "a conflict that the bus throws instead of returning is retried like a returned one" of `ConflictRetryTest`
   against the restored chain.
3. Set the status of this record to `workaround-removed` once no `UPSTREAM: UP-0026` marker is left.

## Prior reports

Search of 2026-12-06, before anything was drafted, with read-only calls only (`gh search`, `gh issue view`,
`gh pr view`, `gh pr list`, `gh release view`, `gh api` GET and GraphQL queries, `curl` GET). Nothing was published,
commented on, reacted to or opened upstream.

Issues and pull requests of every state of `AxonIQ/AxonFramework` (`gh search issues --include-prs`, limit 100). The
hit counts are `AsyncRetryScheduler` 0, `RetryTask` 0, `retry never completes` 0, `retry hang` 0, `retry dispatcher
exception` 0, `retry exception swallowed` 0, `RetryingCommandBus hang` 0, `retry ScheduledFuture` 0, `retry never` 0,
`scheduleRetry` 2, `RetryingCommandBus` 3, `DelayedMessageStream` 9, `retry scheduler` 7, `RetryPolicy` 7 and
`RetryScheduler` 15. The bodies of the hits that their titles do not settle were read. None reports or fixes the
defect:

- The retry hits from the Axon Framework 4 era (#1692 open, #1199, #1203, #1293, #1723, #1910, #2554, #313, #736, #768,
  #1126, #1337, #1494) concern the classes of Axon Framework 4 or other topics, not `AsyncRetryScheduler`; their titles
  settle them.
- [#4652](https://github.com/AxonIQ/AxonFramework/issues/4652) (closed) and its pull request
  [#4662](https://github.com/AxonIQ/AxonFramework/pull/4662) (merged on 2026-06-19, released in 5.2.0) decorate the
  `CommandBus` with a `RetryingCommandBus` when a `RetryScheduler` is present. They add the decorator and its order and
  say nothing about a throwing dispatch.
- [#4123](https://github.com/AxonIQ/AxonFramework/issues/4123) (closed) asks how to retry a duplicate key exception of
  the event store; it is a question about guidance and does not mention a hang.
- The `DelayedMessageStream` hits are [#4411](https://github.com/AxonIQ/AxonFramework/issues/4411) (open, safety of
  terminal operations on unbounded streams; no retry content),
  [#4863](https://github.com/AxonIQ/AxonFramework/pull/4863) (merged, changes `AbstractMessageStream` only) and
  unrelated stream and processor fixes (#4526, #4521, #4516, #4455, #4173, #3766, #3845).

The independent review of the draft added queries, and they were run on 2026-12-06 with the same read-only calls
(`gh search issues --include-prs`, limit 100, every state; GraphQL `search` of type `DISCUSSION`). The hit counts as
observed are `never completes` 11, `exception swallowed` 3, `retry dispatcher throws` 0, `retry hangs` 0,
`dispatch throws synchronously` 0, `CommandBus dispatch throws` 0 and `finalResult` 0, and the discussions search for
`RetryScheduler` found 0 discussions. The titles settle most hits as unrelated to the retry classes. For #4173, #4396,
#5318 and #5322 they do not, and the `files` of those pull requests list no file of the retry packages. One hit bears on
this defect: [#4697](https://github.com/AxonIQ/AxonFramework/pull/4697). The first search missed it because it searched
`retry never completes`, not `never completes`:

- [#4697](https://github.com/AxonIQ/AxonFramework/pull/4697), "Surface `Errors` from `UnitOfWork` actions instead of
  hanging silently" (merged on 2026-07-01 into `main`, milestone "Release 5.2.0"), is related and not a report of this
  defect. It removed the same kind of silent hang from `UnitOfWork`, where an `Error` thrown by an action left the unit
  of work incomplete, by making `safe` catch `Throwable` instead of `Exception`. It changes `UnitOfWork.java` and
  `UnitOfWorkTest.java` only, so it does not touch the retry classes, and it is the precedent that the draft cites.

Discussions of `AxonIQ/AxonFramework` (GraphQL `search` of type `DISCUSSION`): `AsyncRetryScheduler`,
`RetryingCommandBus` and `retry hang` found 0 discussions each.

The Axoniq forum (`https://discuss.axoniq.io/search.json?q=...`): `AsyncRetryScheduler` found 0 topics,
`RetryingCommandBus` 1 (the release announcement of 5.2.0, which lists #4662) and `retry scheduler` 50, all from the
Axon Framework 4 era or unrelated topics.

Release notes and milestones: the notes of every 5.x release listed by `gh release list` (the latest is 5.4.2, of
2026-11-16) mention retry only in 5.2.0 and 5.2.0-RC1 (#4662). The page of the 5.4 release notes of the reference guide
has no retry entry. The milestones "Release 5.4.3" (open, 24 items on 2026-12-06) and "Release 5.5.0" (open, 168 items)
hold no item about retry, scheduling or a hang: the only matches of a title search are #5354 and #5353 (message stream
callbacks in a test suite).

Source: the commit history of `AsyncRetryScheduler.java` on `axon-5.4.x` and on `main` has no change after the
nullability annotations of 2026-03-05 (`fe22bc9995`), and `RetryingCommandBus.java` none after the decoration change of
2026-06-18 and 2026-06-19 (the last commit is `eb6d98e28a`). Of the 28 open pull requests, one changes a file of the
retry packages: [#5305](https://github.com/AxonIQ/AxonFramework/pull/5305), which deprecates
`RetryingCommandBus.DECORATION_ORDER` in favour of `DecoratorOrder.RETRYING`, and nothing else in the two files. Pull
request #5330 is contained in the head of `axon-5.4.x` (see Minimal reproduction).

No existing report of this defect was found.

## Upstream issue draft

Target: `AxonIQ/AxonFramework`, as a bug report that follows the headings of the upstream template `3_bug_report.md`
(Basic information, Steps to reproduce, Expected behaviour, Actual behaviour; type `Bug`), read with `gh api` on
2026-12-06 and unchanged against the planning-time reading. The behaviour is a hang of a documented public method with a
reproducible trigger, so the bug template fits better than the enhancement template.

Status on 2026-12-06: posted as [AxonIQ/AxonFramework#5379](https://github.com/AxonIQ/AxonFramework/issues/5379)
with `gh issue create`, after one independent fresh-agent review (every finding applied by quick task 261206-mwp) and
the author's approval of the text. The title is the `Title:` line below and the body is the block below, unchanged, read
back with `gh issue view 5379 -R AxonIQ/AxonFramework --json title,body` on 2026-12-06. The template sets the issue type
`Bug`, which `gh issue create` does not apply, so the type is left to the maintainers; read back the same day, the issue
carried no labels and no type.

Author decisions of 2026-12-06: report this upstream; end the draft, just before the footer, with the line that offers a
fix pull request; mention in one sentence, as an observation, that `RetryingCommandBus.dispatch` throws to its caller
when its delegate throws on the first dispatch (case 5 of the reproduction), without a test of its own. The draft
answers whether a dispatcher may throw with the contract of `CommandBus.dispatch`, which documents a throw, with the
conversion that `DefaultMessageDispatchInterceptorChain` applies and with the precedent of #4697.

Maintainer exchange of 2026-12-07. The maintainer asked for an example of where an application hits this instead of a
unit-level reproduction, asked for a shorter text, labelled the issue "Priority 4: Would" and "Status: Information
Required", and judged that it hits only an application that provides its own `CommandBus` or a decoration of it. The
end-to-end check under Root cause showed it is narrower still. After an independent fresh-agent review (its two major
findings, the too-wide scenario, were applied) and the author's approval, the author's account posted a comment that
apologises for the long, unit-test-first text and states the narrower scenario, and replaced the issue body: a short
section "Where a user hits this" on top, the body below this paragraph folded into a `<details>` block with one sentence
added after its `RetryingCommandBus` paragraph, and the closing offer of a fix pull request replaced by a reference to
[#5380](https://github.com/AxonIQ/AxonFramework/pull/5380). That pull request, opened on 2026-12-06 by another
contributor, makes the same change in `RetryTask.run`; the maintainer asked its author to wait for the Axoniq team
before picking up an issue of another contributor. The issue stays assigned to the author's account; no pull request of
ours is offered.

Fixed upstream on 2026-12-08: [#5380](https://github.com/AxonIQ/AxonFramework/pull/5380), the pull request of the other
contributor that the paragraph above names, was merged into `main` by a maintainer, and the merge closed #5379. Read
live on 2026-12-09, the issue still has its one assignee, the author's account, and that account posted nothing on
#5379 or #5380 after 2026-12-07; its last comment is of 2026-12-07T12:13:56Z. The body below is the text as first
posted.

Title: `AsyncRetryScheduler` never completes a retry whose dispatcher throws, so `RetryingCommandBus.dispatch` hangs

<!-- prettier-ignore -->
````markdown
### Basic information

* Axon Framework version: 5.4.2. The same behaviour with 5.4.1, with `5.4.3-SNAPSHOT` (resolved to `5.4.3-20261204.131655-16`, built from the head of `axon-5.4.x` on 2026-12-04) and with `5.5.0-SNAPSHOT` (resolved to `5.5.0-20261204.151205-63`, built from `main` on 2026-12-04, after the last commit that touches `messaging/`).
* JDK version: Temurin, `openjdk version "25.0.5.1" 2026-11-17 LTS`
* Complete executable reproducer if available (e.g. GitHub Repo): inline below, a JUnit test class that needs only `org.axonframework:axon-messaging` and JUnit 6.1.3.

### Steps to reproduce

1. Create a Gradle build that depends on `org.axonframework:axon-messaging` (5.4.2 or one of the versions above) and on `org.junit.jupiter:junit-jupiter` 6.1.3, with `org.junit.platform:junit-platform-launcher` at runtime. The snapshots come from `https://central.sonatype.com/repository/maven-snapshots/`.
2. Add the test class below as `ThrowingRetryDispatchTest` and run the tests.
3. The first test hands `AsyncRetryScheduler.scheduleRetry` a dispatcher that throws, as a retry attempt does when the code that it calls throws instead of returning a failed `MessageStream`, and waits for `first().asCompletableFuture()` of the returned stream for 2 seconds.
4. The second test is the control: its dispatcher returns `MessageStream.failed(...)` instead of throwing.
5. The third test dispatches a command through `RetryingCommandBus` over a delegate `CommandBus` whose first dispatch returns a failed future and whose second dispatch throws.

```java
package repro;

import org.axonframework.common.infra.ComponentDescriptor;
import org.axonframework.messaging.commandhandling.CommandBus;
import org.axonframework.messaging.commandhandling.CommandHandler;
import org.axonframework.messaging.commandhandling.CommandMessage;
import org.axonframework.messaging.commandhandling.CommandResultMessage;
import org.axonframework.messaging.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.commandhandling.retry.RetryingCommandBus;
import org.axonframework.messaging.core.MessageStream;
import org.axonframework.messaging.core.MessageType;
import org.axonframework.messaging.core.QualifiedName;
import org.axonframework.messaging.core.retry.AsyncRetryScheduler;
import org.axonframework.messaging.core.retry.ExponentialBackOffRetryPolicy;
import org.axonframework.messaging.core.retry.MaxAttemptsPolicy;
import org.axonframework.messaging.core.retry.RetryPolicy;
import org.axonframework.messaging.core.unitofwork.ProcessingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.fail;

class ThrowingRetryDispatchTest {

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final RetryPolicy policy = new MaxAttemptsPolicy(new ExponentialBackOffRetryPolicy(1), 3);
    private final CommandMessage command = new GenericCommandMessage(new MessageType("test.Command"), "payload");
    private final AtomicInteger dispatches = new AtomicInteger();

    @AfterEach
    void shutDown() {
        executor.shutdownNow();
    }

    @Test
    void resultOfARetryWhoseDispatcherThrowsCompletes() throws Exception {
        MessageStream<CommandResultMessage> result = new AsyncRetryScheduler(policy, executor)
                .<CommandMessage, CommandResultMessage>scheduleRetry(
                        command, null, new IllegalStateException("initial failure"),
                        (message, context) -> {
                            dispatches.incrementAndGet();
                            throw new IllegalStateException("dispatch threw");
                        });

        assertCompletes("result of a retry whose dispatcher throws", result.first().asCompletableFuture());
    }

    @Test
    void resultOfARetryWhoseDispatcherReturnsAFailedStreamCompletes() throws Exception {
        MessageStream<CommandResultMessage> result = new AsyncRetryScheduler(policy, executor)
                .<CommandMessage, CommandResultMessage>scheduleRetry(
                        command, null, new IllegalStateException("initial failure"),
                        (message, context) -> {
                            dispatches.incrementAndGet();
                            return MessageStream.failed(new IllegalStateException("dispatch failed"));
                        });

        assertCompletes("result of a retry whose dispatcher returns a failed stream",
                        result.first().asCompletableFuture());
    }

    @Test
    void retryingCommandBusCompletesWhenTheRetriedDispatchOfItsDelegateThrows() throws Exception {
        CommandBus delegate = new ScriptedBus(n -> {
            dispatches.set(n);
            if (n == 1) {
                return CompletableFuture.failedFuture(new IllegalStateException("first dispatch failed"));
            }
            throw new IllegalStateException("dispatch " + n + " threw");
        });

        CompletableFuture<CommandResultMessage> result =
                new RetryingCommandBus(delegate, new AsyncRetryScheduler(policy, executor)).dispatch(command, null);

        assertCompletes("RetryingCommandBus.dispatch", result);
    }

    private void assertCompletes(String what, CompletableFuture<?> future) throws InterruptedException {
        try {
            future.get(2, TimeUnit.SECONDS);
            System.out.println("COMPLETED " + what + " (dispatches: " + dispatches.get() + ")");
        } catch (ExecutionException e) {
            System.out.println("COMPLETED " + what + " exceptionally with " + e.getCause()
                                       + " (dispatches: " + dispatches.get() + ")");
        } catch (TimeoutException e) {
            fail(what + " did not complete within 2 seconds (dispatches: " + dispatches.get() + ")");
        }
    }

    /** A bus whose n-th dispatch (counting from 1) is decided by a script that may return a future or throw. */
    private record ScriptedBus(IntFunction<CompletableFuture<CommandResultMessage>> script, AtomicInteger counter)
            implements CommandBus {

        ScriptedBus(IntFunction<CompletableFuture<CommandResultMessage>> script) {
            this(script, new AtomicInteger());
        }

        @Override
        public CompletableFuture<CommandResultMessage> dispatch(CommandMessage command,
                                                                ProcessingContext processingContext) {
            return script.apply(counter.incrementAndGet());
        }

        @Override
        public CommandBus subscribe(QualifiedName name, CommandHandler commandHandler) {
            return this;
        }

        @Override
        public void describeTo(ComponentDescriptor descriptor) {
            // nothing to describe
        }
    }
}
```

### Expected behaviour

The result of the retry completes in the first and in the third test, as it does in the second test, where the dispatcher returns a failed stream: the retry policy judges a failure that the dispatcher throws like any other failure of the attempt, so it either schedules another attempt or the result completes exceptionally with the failure. For `RetryingCommandBus`, the future that `dispatch` returns completes.

### Actual behaviour

The first and the third test fail on 5.4.2, 5.4.1, `5.4.3-SNAPSHOT` and `5.5.0-SNAPSHOT` alike, and the second test passes on all four. These are the test lines of Gradle's output on 5.4.2, with the stack traces and the SLF4J notice left out:

```
ThrowingRetryDispatchTest > resultOfARetryWhoseDispatcherThrowsCompletes() FAILED
    org.opentest4j.AssertionFailedError: result of a retry whose dispatcher throws did not complete within 2 seconds (dispatches: 1)

ThrowingRetryDispatchTest > resultOfARetryWhoseDispatcherReturnsAFailedStreamCompletes() STANDARD_OUT
    COMPLETED result of a retry whose dispatcher returns a failed stream exceptionally with java.lang.IllegalStateException: dispatch failed (dispatches: 3)

ThrowingRetryDispatchTest > resultOfARetryWhoseDispatcherReturnsAFailedStreamCompletes() PASSED

ThrowingRetryDispatchTest > retryingCommandBusCompletesWhenTheRetriedDispatchOfItsDelegateThrows() FAILED
    org.opentest4j.AssertionFailedError: RetryingCommandBus.dispatch did not complete within 2 seconds (dispatches: 2)

3 tests completed, 2 failed
```

In the first test the dispatcher ran once and no further attempt was scheduled; in the third the delegate ran twice (the failed first dispatch and the retry that threw). Nothing reports the exception.

`AsyncRetryScheduler.scheduleRetry` schedules a `RetryTask` and returns a `DelayedMessageStream` over the task's `finalResult` future ([5.4.2, lines 62 to 76](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L62-L76)). `RetryTask.run` completes that future with `finalResult.complete(dispatcher.get().onNext(...).onErrorContinue(...))` ([5.4.2, lines 117 to 146](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L117-L146)). `dispatcher.get()` is evaluated before `complete` is called, and nothing catches a throw, so `run` ends with the exception and `finalResult` stays incomplete for good. The same code is on the head of `axon-5.4.x` ([`93f5304`, lines 117 to 146](https://github.com/AxonIQ/AxonFramework/blob/93f5304a5f45e5640c94c19a0dbf80e09e70cb66/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L117-L146)) and on the head of `main` ([`a43b1e8`, lines 117 to 146](https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L117-L146)). Every later attempt runs the same `run` in a new `RetryTask` (scheduled at lines 138 to 140), so a dispatcher that throws on any attempt, not only the first retry, leaves the result incomplete.

The exception is not reported anywhere. `AsyncRetryScheduler` has no logger and discards the `ScheduledFuture` that `executor.schedule` returns, and with the JDK's `ScheduledThreadPoolExecutor` (as returned by `Executors.newScheduledThreadPool` and `newSingleThreadScheduledExecutor`) that future is the only place that holds the exception: a task that throws completes its [`ScheduledFuture`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ScheduledExecutorService.html) exceptionally (see [`FutureTask`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/FutureTask.html)) and does not reach the uncaught-exception handler of the thread. A check with a `newSingleThreadScheduledExecutor` that had an uncaught-exception handler on its thread and a default handler confirmed both: neither handler fired, `isDone()` was true and `get()` threw an `ExecutionException`.

The contract does not say what a dispatcher may do. The Javadoc of `RetryScheduler.Dispatcher` ([5.4.2, lines 58 to 73](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/RetryScheduler.java#L58-L73)) says nothing about exceptions, while `CommandBus.dispatch` documents that it may throw (`@throws NoHandlerForCommandException`, [lines 55 to 56](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandBus.java#L55-L56)), so the delegate of `RetryingCommandBus` is allowed to throw.

A user of `RetryingCommandBus` reaches this through the `Dispatcher` that the bus passes to the scheduler. `performRetry` reads `scheduleRetry(...).first().asCompletableFuture()`, and the `Dispatcher` is `redispatch`, which wraps `dispatchToDelegate` in `MessageStream.fromFuture(...)`, and `dispatchToDelegate` calls `delegate.dispatch` directly ([5.4.2, lines 82 to 105](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/retry/RetryingCommandBus.java#L82-L105)). A delegate that throws from `dispatch` on a retry instead of returning a failed future therefore makes the `Dispatcher` throw, and the future that `RetryingCommandBus.dispatch` returned never completes, as the third test shows.

Related observation: when the delegate throws on the first dispatch, nothing guards `dispatchToDelegate` there either, so `RetryingCommandBus.dispatch` throws to its caller instead of returning a failed future, and the retry policy never sees that failure.

A possible fix: evaluate `dispatcher.get()` in `RetryTask.run` inside a `try` and `catch` and use `MessageStream.failed(e)` for a thrown exception, so that the existing `onErrorContinue` continuation judges it with the retry policy like any other failure, catching at least `RuntimeException`, or `Throwable` as `UnitOfWork` does since #4697, so that an `Error` does not hang either. This is the same conversion that `DefaultMessageDispatchInterceptorChain` already applies to a throwing interceptor ([lines 101 to 110](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/DefaultMessageDispatchInterceptorChain.java#L101-L110)), and the same kind of silent hang that #4697 removed from `UnitOfWork`. A patched copy of `AsyncRetryScheduler` that catches `Exception` there passes all three tests (the first now completes exceptionally after three dispatches), and a dispatcher that throws once and then succeeds completes normally. `RetryingCommandBus.dispatchToDelegate` could instead turn a throw of `delegate.dispatch` into a failed future (for example with `FutureUtils.runFailing`), which covers both the first dispatch and the retries of this bus, but not other users of `RetryScheduler`. If a dispatcher is not allowed to throw, the Javadoc of `RetryScheduler.Dispatcher` could say so, though the retry would still hang silently for a caller that breaks that rule.

Happy to send a fix PR with a regression test once this is confirmed.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
