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
from Kotlin. Under `-Xjspecify-annotations=strict`, which this repository uses together with `allWarningsAsErrors`,
passing `null` as the cause is a compile error: the parameter is a non-null `Throwable`. The base class
`HandlerExecutionException` accepts a nullable cause, so the restriction belongs to the subclass alone.

The impact here is the typed overload of [ADR-0024](../adr/0024-bounded-conflict-retry-and-typed-overload.md). It must
carry no cause, because the Axon Server connector copies the message of every cause into the error it sends to the
caller and classifies the error by the cause chain (T-03-10). So the overload cannot be a `CommandExecutionException`.
The dispatcher still receives a `CommandExecutionException`, which the connector rebuilds from the error code and the
details, so a caller sees no difference.

Observed with Axon Framework 5.4.2.

## Minimal reproduction

```kotlin
class Overloaded : CommandExecutionException("Too busy", null, mapOf("attempts" to 2))
```

Compiled with `-Xjspecify-annotations=strict` and `allWarningsAsErrors`, the call reports that `null` cannot be a value
of the non-null type `Throwable`.

## Root cause

The package `org.axonframework.messaging.commandhandling` is `@NullMarked`, and all four constructors of
`CommandExecutionException` declare `Throwable cause` without `@Nullable`. The abstract base
`org.axonframework.messaging.core.HandlerExecutionException` declares `@Nullable Throwable cause` on every constructor
that takes one, and its `getDetails` methods do not depend on a cause, so the stricter annotation looks like an
oversight rather than a design choice.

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
