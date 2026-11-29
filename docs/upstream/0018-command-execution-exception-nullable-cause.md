---
id: "UP-0018"
product: "axon"
product-version: "5.4.2"
status: "open"
workaround: true
upstream: []
reported: null
updated: "2026-11-29"
---

# UP-0018: The constructors of CommandExecutionException require a cause, although its base class accepts none

## Symptom

A command handler that wants to fail with a `CommandExecutionException` that carries details but no cause cannot do it
from Kotlin. Kotlin 2.4.21 treats `JSpecify` annotations strictly by default, so passing `null` as the cause fails to
compile without any compiler flag: the parameter is a non-null `Throwable`. This repository also sets
`-Xjspecify-annotations=strict` and `allWarningsAsErrors`, which changes nothing here. The base class
`HandlerExecutionException` accepts a nullable cause, so the restriction belongs to the subclass alone.

The impact here is the typed overload of [ADR-0024](../adr/0024-bounded-conflict-retry-and-typed-overload.md). It must
carry no cause, because the Axon Server connector copies the message of every cause into the error it sends to the
caller and classifies the error by the cause chain (T-03-10, see
[UP-0003](0003-remote-conflict-classification.md)). So the overload cannot be a `CommandExecutionException`. The
dispatcher still receives a `CommandExecutionException`, which the connector rebuilds from the error code and the
details, so a caller sees no difference.

Observed with Axon Framework 5.4.2.

## Minimal reproduction

```kotlin
class Overloaded : CommandExecutionException("Too busy", null, mapOf("attempts" to 2))
```

Compiled with `kotlinc` 2.4.21 (JRE 25.0.5.1) on macOS against `axon-messaging`, `axon-common` and `axon-conversion`
5.4.2 and `jspecify` 1.0.0, with no compiler flag, the call reports the error below. With
`-Xjspecify-annotations=strict` the error is the same.

```text
error: null cannot be a value of a non-null type 'Throwable'.
```

## Root cause

The package `org.axonframework.messaging.commandhandling` is `@NullMarked`
([line 20][package-info]), and all four constructors of `CommandExecutionException` declare `Throwable cause` without
`@Nullable` ([lines 36-101][command-exception]). The abstract base
`org.axonframework.messaging.core.HandlerExecutionException` declares `@Nullable Throwable cause` on every constructor
that takes one ([lines 70-135][handler-exception]), and its `getDetails` methods do not depend on a cause.

The sibling `QueryExecutionException` is inconsistent: its two-argument constructor declares `@Nullable Throwable cause`
([line 41][query-exception-nullable]), but the other three do not ([lines 53, 68 and 94][query-exception-plain]). The
framework itself passes a possibly missing cause to the non-null parameter: `CommandResult` throws
`new CommandExecutionException("Checked exception while handling command.", executionException.getCause())`
([line 179][command-result]), and `Throwable.getCause()` documents that it may return `null`.

The annotations came with pull request #4251, titled `[#3816] Adopt JSpecify nullability annotations - Nullmarked`, merged on
2026-03-05, and issue #3816 says nothing about causes. The constructors are unchanged on `main` and on `axon-5.4.x` as
of 2026-11-29 (research).

[package-info]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/package-info.java#L20
[command-exception]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandExecutionException.java#L36-L101
[handler-exception]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/HandlerExecutionException.java#L70-L135
[query-exception-nullable]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L41
[query-exception-plain]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L53-L94
[command-result]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/gateway/CommandResult.java#L179

## Workaround

`CommandOverloadedException` extends `HandlerExecutionException` and passes `null` as the cause, instead of extending
`CommandExecutionException`. Nothing on the handling side checks for `CommandExecutionException` by type, and the
dispatcher always receives a `CommandExecutionException` that the connector rebuilds, so the behaviour is the same.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`: the
  class carrying `UPSTREAM: UP-0018`.

## Removal criteria

An Axon Framework release in which the constructors of `CommandExecutionException` accept a nullable cause. The release
notes or the `@Nullable` annotations in the source of the class show it.

## How to verify removal

Make `CommandOverloadedException` extend `CommandExecutionException` again, with a `null` cause, remove the marker, and
run
`mise x -- ./gradlew :command-service:test --tests '*ConflictRetryTest' :command-service:integrationTest --tests '*OverloadIntegrationTest'`.
The class compiles under the strict mode, the overload keeps no cause, and its details still read `CommandOverloaded`
after the Axon Server hop.

## Upstream issue draft

Target: `AxonIQ/AxonFramework`, as an enhancement request (upstream template `2_enhancement_request.md`) that asks
whether the non-null cause is intended and offers a pull request if a change is wanted.

Status on 2026-11-29: not published. The draft waits for the author's approval (ADR-0013, Publication).

Gate (author decision of 2026-11-29): no fork, no branch and no pull request before a maintainer has answered the issue.
The non-null cause may be deliberate, because it came with the blanket `@NullMarked` of the `JSpecify` pull request #4251
(for #3816, which says nothing about causes), not with a decision about causes. The answer decides whether a pull
request is wanted at all and what it changes, so the steps below start only after that answer.

Recorded pull request plan, one item per step of the ADR-0013 amendment of 2026-11-27, which applies only once the gate
above has opened:

1. **Fork.** Starts only after the maintainer's answer asks for or accepts a pull request. Clone the fork outside this
   repository and base a new branch on the upstream `main`. Sync it with upstream before every verification run and
   before publication.
2. **Search first.** Search `AxonIQ/AxonFramework` again for issues and for open and draft pull requests that touch
   `CommandExecutionException`, `QueryExecutionException` or `HandlerExecutionException`. On 2026-11-29 the only hit was
   #5208, which adds constructors to both exception classes for #4949 and is not a competing fix. Expect a textual
   conflict with it and keep the diff to the annotation lines.
3. **The change.** Add `@Nullable` to the `cause` parameter of the four `CommandExecutionException` constructors and of
   the three `QueryExecutionException` constructors that lack it, using the `org.jspecify.annotations.Nullable` imports
   that both files already have. There is no behaviour change, because the base class already handles a null cause.
   An annotation-only change has no test that fails without it, so the evidence is the Kotlin reproduction compiling
   after the change.
4. **Code style.** Run the IntelliJ command-line formatter in dry-run mode with `axon_code_style.xml` and a separate IDE
   configuration directory, and judge only the lines the change adds.
5. **Inspection.** Run Qodana JVM Community with the `qodana.recommended` profile in diff mode on a separate
   `git worktree` of the fork.
6. **Review rounds.** Run independent review rounds until none finds a major defect, then a control review of the whole
   branch. Finish with a final review after the last rebase that also checks the pull request text against the code.
7. **Publication.** Push, open the pull request and comment only after the author approves the final diff and text, and
   end the text with the footer. The CLA that the upstream `CONTRIBUTING.md` requires comes first. After a release that
   contains the change, run the How to verify removal steps above.

Title: Should the constructors of `CommandExecutionException` accept a missing cause, as those of `HandlerExecutionException` do?

````markdown
### Enhancement Description

Should the constructors of `CommandExecutionException` accept a `null` cause, as those of its base class
`HandlerExecutionException` do? A command handler that wants to fail with application-specific `details` and no cause
chain cannot do so from Kotlin today.

### Current Behaviour

Axon Framework 5.4.2. The package `org.axonframework.messaging.commandhandling` is `@NullMarked`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/package-info.java#L20)),
and all four constructors of `CommandExecutionException` declare `Throwable cause` without `@Nullable`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandExecutionException.java#L36-L101)).
`HandlerExecutionException` declares `@Nullable Throwable cause` on every constructor that takes one
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/HandlerExecutionException.java#L70-L135)).
`QueryExecutionException` has it on its two-argument constructor
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L41)),
which `SimpleQueryBus` calls with `null`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/SimpleQueryBus.java#L229-L230)),
but not on the other three
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L53-L94)).

These annotations came with #4251 (for #3816), which marked the packages `@NullMarked` and in the same change added
`@Nullable` to the `HandlerExecutionException` causes and to that one `QueryExecutionException` constructor. The open
#5208 continues the pattern: its new `CommandExecutionException` constructor takes a non-null cause, its new
`QueryExecutionException` constructor a nullable one. I could not find a stated reason for the difference.

Java callers are unaffected, since `javac` ignores the annotations. Kotlin 2.4.21 (JSpecify strict by default since
Kotlin 2.1), with `axon-messaging` and `axon-common` 5.4.2 on the classpath, rejects:

```kotlin
import org.axonframework.messaging.commandhandling.CommandExecutionException

class Overloaded : CommandExecutionException("Too busy", null, mapOf("attempts" to 2))
```

```text
error: null cannot be a value of a non-null type 'Throwable'.
```

### Wanted Behaviour

First, a question: is the non-null `cause` of these constructors intended?

If it is not, annotate the `cause` parameter of the `CommandExecutionException` constructors, and of the
`QueryExecutionException` constructors that lack it, with `@Nullable`. Annotations do not change constructor
descriptors, and widening a parameter to nullable breaks no Java or Kotlin caller, so the change is source and binary
compatible.

If it is intended, a Javadoc note on these constructors would tell handler authors that a cause is required.

I am happy to contribute a pull request if a change is wanted.

### Possible Workarounds

Pass a placeholder cause, or extend the abstract `HandlerExecutionException` directly, which accepts a `null` cause.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
