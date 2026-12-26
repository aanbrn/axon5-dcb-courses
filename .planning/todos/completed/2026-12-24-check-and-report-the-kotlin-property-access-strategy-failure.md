---
created: 2026-12-24T05:50:48.839Z
title: Check and report the Kotlin property access strategy failure on Java classes
area: upstream
severity: minor
files:
  - "upstream AxonIQ/AxonFramework: extensions/kotlin/kotlin/src/main/kotlin/common/KotlinReflectPropertyAccessStrategy.kt (propertyFor)"
  - "upstream AxonIQ/AxonFramework: common/src/main/java/org/axonframework/common/property/PropertyAccessStrategy.java (getProperty)"
completed: 2026-12-26
status: completed
---

## Problem

`KotlinReflectPropertyAccessStrategy` of the Axon Framework Kotlin extension may break `idProperty` for Java classes.
In a local probe on the head of AxonIQ/AxonFramework#5387 (5.5.0-SNAPSHOT, 2026-12-24, while working out the reply on
AxonIQ/AxonFramework#5421), with the Kotlin extension on the classpath,
`PropertyAccessStrategy.getProperty(<Java record>, "courseId")` threw `NullPointerException`.

The cause in the code: the strategy is registered through `META-INF/services` with priority 1000, so it is asked first,
and its `propertyFor` ends in `kProperty(targetClass, property)!!`. For a Java class, and for a name that is not a
Kotlin property (such as the mangled getter name `courseId-eF-tuhE`), `kProperty` returns `null` and the strategy throws
instead of returning `null`, so the next strategy never answers.

Expected consequence, not yet observed end to end: in an application that mixes the Kotlin extension with commands
written in Java, `@InjectEntity(idProperty = ...)` fails for those commands. Only the direct `getProperty` call was
observed.

## Solution

1. Probe through public entry points: a Java command class (record), a handler with `@InjectEntity(idProperty = ...)`,
   the Kotlin extension on the classpath, a command sent through `CommandGateway`; compare with the same application
   after `PropertyAccessStrategy.unregister` of the Kotlin strategy, which stands for an application without the
   extension.
2. If the command fails: draft an upstream issue in the form of the `upstream-contribution` skill and ADR-0030
   (scenario first, steps, expected, actual), run the independent reviews, get the author's approval before posting,
   and add a UP record. The likely fix is that `propertyFor` returns `null` when no Kotlin property matches.
3. If it does not fail: close this todo with the probe result.

## Outcome

Completed in quick task 261226-k9m on 2026-12-26. Commands fail as expected above, and the fix is already merged upstream,
so nothing is reported.

- **The fix.** AxonIQ/AxonFramework#4995, merged into `main` on 2026-12-21 as `652735362f` for Release 5.5.0, makes
  `propertyFor` return `null` when no Kotlin property matches, so the next strategy is asked. That is the likely fix of
  step 2. Its tests cover a Java class and an unknown property name.
- **The scenario of step 1.** The description of #4995 shows it in a Spring Boot application: with the Kotlin extension
  on the classpath, `@InjectEntity(idProperty = "orderId")` on a Java record command fails with `NullPointerException` on
  every command before the change, and the entity is injected after it. That run was not repeated here.
- **Why the probe still failed on 2026-12-24.** It ran on the head `241723f188` of #5387, which does not contain that
  merge.
- **This repository.** Axon Framework 5.4.3, which it uses, still has the failure. It does not meet it, because it has no
  Java source and uses neither `idProperty` nor `PropertySequencingPolicy`. So it needs no workaround and no record.
